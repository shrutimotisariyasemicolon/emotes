package com.addsdemo.mysdk.ADPrefrences;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.addsdemo.mysdk.model.RemoteConfigModel;

import java.util.Random;

public final class PreloadManager {

    private static final String TAG = "PRELOAD_MANAGER";

    private static volatile PreloadManager instance;

    private final Context appContext;
    private final Handler mainHandler;
    private final Random random;

    private boolean started;

    private int interRetryCount;
    private int nativeRetryCount;
    private int rewardRetryCount;

    private boolean interScheduled;
    private boolean nativeScheduled;
    private boolean rewardScheduled;

    private PreloadManager(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.random = new Random();
    }

    public static PreloadManager getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (PreloadManager.class) {
                if (instance == null) {
                    instance = new PreloadManager(context);
                }
            }
        }
        return instance;
    }

    public void startIfEligible(Activity activity) {
        startIfEligible(activity, null);
    }

    public void startIfEligible(Activity activity, RemoteConfigModel providedRc) {
        if (started) {
            Log.d(TAG, "startIfEligible: already started");
            return;
        }

        RemoteConfigModel rc = (providedRc != null) ? providedRc : (MyApp.ad_preferences != null ? MyApp.ad_preferences.getRemoteConfig() : null);
        
        if (rc == null) {
            Log.w(TAG, "startIfEligible: remoteConfig is null, skipping");
            return;
        }

        if (!MyApp.isAdShow) {
            Log.d(TAG, "startIfEligible: isAdShow=false, skipping");
            return;
        }

        started = true;
        Log.d(TAG, "startIfEligible: scheduling sequential preload");

        // Reset pointers to ensure we start from the first ID in the config
        Ads_Interstitial.array_pos_InterstitialId = 0;
        Ads_Interstitial.adx_array_pos_InterstitialId = 0;
        Ads_Interstitial.fb_array_pos_InterstitialId = 0;

        NativeAds_Class.array_pos = 0;
        NativeAds_Class.adx_array_pos = 0;
        NativeAds_Class.fb_array_pos_native_Id = 0;

        final RemoteConfigModel finalRc = rc;
        ensureMobileAdsInitialized(() -> {
            Log.d(TAG, "MobileAds initialized -> begin preload waterfall");
            scheduleSequentialPreload(finalRc, activity);
        });
    }

    public void refillInterstitial() {
        refillInterstitial(0);
    }

    public void refillInterstitial(int index) {
        RemoteConfigModel rc = null;
        try {
            if (MyApp.ad_preferences != null) rc = MyApp.ad_preferences.getRemoteConfig();
        } catch (Exception ignored) {}
        if (rc == null) return;
        final RemoteConfigModel finalRc = rc;
        ensureMobileAdsInitialized(() -> preloadInterstitial(finalRc, null, index));
    }

    public void refillNative() {
        refillNative(0);
        refillNative(1);
    }
    
    public void refillNative(int index) {
        RemoteConfigModel rc = null;
        try {
            if (MyApp.ad_preferences != null) rc = MyApp.ad_preferences.getRemoteConfig();
        } catch (Exception ignored) {}
        if (rc == null) return;
        final RemoteConfigModel finalRc = rc;
        ensureMobileAdsInitialized(() -> preloadNative(finalRc, null, index));
    }

    public void refillReward() {
        RemoteConfigModel rc = null;
        try {
            if (MyApp.ad_preferences != null) rc = MyApp.ad_preferences.getRemoteConfig();
        } catch (Exception ignored) {}
        if (rc == null) return;
        final RemoteConfigModel finalRc = rc;
        ensureMobileAdsInitialized(() -> preloadReward(finalRc, null));
    }

    private void ensureMobileAdsInitialized(@NonNull Runnable runnable) {
        MyApp.runWhenMobileAdsInitialized(runnable);
    }

    private void scheduleSequentialPreload(@NonNull RemoteConfigModel rc, Activity activity) {
        // 0ms: reward first
        mainHandler.post(() -> {
            Log.d(TAG, "waterfall: reward -> start");
            preloadReward(rc, activity);
        });

        // Reduced delay between blocks to ensure ads are ready for cold start
        mainHandler.postDelayed(() -> {
            Log.d(TAG, "waterfall: native -> start");
            preloadNative(rc, activity, 0);
            mainHandler.postDelayed(() -> preloadNative(rc, activity, 1), 200);
        }, 300);

        mainHandler.postDelayed(() -> {
            Log.d(TAG, "waterfall: interstitial -> start");
            preloadInterstitial(rc, activity, 0);
            mainHandler.postDelayed(() -> preloadInterstitial(rc, activity, 1), 200);
        }, 800);
    }

    private void preloadInterstitial(@NonNull RemoteConfigModel rc, Activity activity, int index) {
        try {
            Ads_Interstitial.remoteConfigModel = rc;
            if (rc.isInterShow() != null && !rc.isInterShow()) {
                Log.d(TAG, "preloadInterstitial: isInterShow is false");
                return;
            }

            String getType = rc.getAdsLoadType();
            if (getType == null || (!getType.equalsIgnoreCase("Preload") && !getType.equalsIgnoreCase("Always"))) {
                return;
            }

            Activity targetActivity = (activity != null) ? activity : MyApp.getActivity();

            String type = rc.getInterAdsType();
            if (type != null && (type.equalsIgnoreCase("Facebook") || type.equalsIgnoreCase("Unity"))) type = "Admob";

            // Fix: If primary is not Admob/Adx, check if SecondAdType requires preloading
            if (type == null || (!type.equalsIgnoreCase("Admob") && !type.equalsIgnoreCase("Adx"))) {
                if (rc.isSecondAd() != null && rc.isSecondAd()) {
                    type = rc.getSecondAdType();
                    if (type != null && (type.equalsIgnoreCase("Facebook") || type.equalsIgnoreCase("Unity"))) type = "Admob";
                }
            }

            if (type == null) return;

            if (type.equalsIgnoreCase("Admob")) {
                Ads_Interstitial.Admob_InterstitialAd(targetActivity != null ? targetActivity : MyApp.getActivity());
            } else if (type.equalsIgnoreCase("Adx")) {
                Ads_Interstitial.Adx_InterstitialAd(targetActivity != null ? targetActivity : MyApp.getActivity());
            }
        } catch (Exception e) {
            Log.e(TAG, "preloadInterstitial: exception", e);
            scheduleRetry(AdType.INTERSTITIAL, rc, e.getMessage());
        }
    }

    private void preloadNative(@NonNull RemoteConfigModel rc, Activity activity, int index) {
        try {
            NativeAds_Class.remoteConfigModel = rc;
            if (rc.isNativeShow() != null && !rc.isNativeShow()) {
                Log.d(TAG, "preloadNative: isNativeShow is false");
                return;
            }

            String getType = rc.getNativeLoadType();
            if (getType == null || (!getType.equalsIgnoreCase("Preload") && !getType.equalsIgnoreCase("Always"))) {
                return;
            }

            String type = rc.getNativeAdsType();
            if (type != null && (type.equalsIgnoreCase("Facebook") || type.equalsIgnoreCase("Unity"))) type = "Admob";

            if (type == null) return;

            Activity targetActivity = (activity != null) ? activity : MyApp.getActivity();

            if (type.equalsIgnoreCase("Admob")) {
                NativeAds_Class.AdmobNativeFull(targetActivity != null ? targetActivity : MyApp.getActivity(), null, null, null);
            } else if (type.equalsIgnoreCase("Adx")) {
                NativeAds_Class.AdxNativeFull(targetActivity != null ? targetActivity : MyApp.getActivity(), null, null, null);
            }
        } catch (Exception e) {
            Log.e(TAG, "preloadNative: exception", e);
            scheduleRetry(AdType.NATIVE, rc, e.getMessage());
        }
    }

    private void preloadReward(@NonNull RemoteConfigModel rc, Activity activity) {
        try {
            if (rc.getRewardAd() == null || (rc.getRewardAd().isRewardShow() != null && !rc.getRewardAd().isRewardShow())) {
                return;
            }

            // Using global adsLoadType for reward as well
            String getType = rc.getAdsLoadType();
            if (getType == null || (!getType.equalsIgnoreCase("Preload") && !getType.equalsIgnoreCase("Always"))) {
                return;
            }

            String rewardType = rc.getRewardAd().getRewardAdType();
            if (rewardType == null || rewardType.equalsIgnoreCase("Custom") || rewardType.equalsIgnoreCase("None")) {
                rewardType = rc.getAdsType();
            }

            if (rewardType != null && (rewardType.equalsIgnoreCase("unity") || rewardType.equalsIgnoreCase("facebook"))) {
                rewardType = "Admob";
            }

            if (rewardType == null || !rewardType.equalsIgnoreCase("Admob")) {
                return;
            }

            Activity targetActivity = (activity != null) ? activity : MyApp.getActivity();

            if (targetActivity != null) {
                Premium_Advertise_AdsReward.Preload_Admob_Reward(targetActivity);
            } else {
                Premium_Advertise_AdsReward.Preload_Admob_Reward(targetActivity != null ? targetActivity : MyApp.getActivity());
            }
        } catch (Exception e) {
            Log.e(TAG, "preloadReward: exception", e);
            scheduleRetry(AdType.REWARD, rc, e.getMessage());
        }
    }

    private enum AdType { INTERSTITIAL, NATIVE, REWARD }

    private void scheduleRetry(@NonNull AdType type, @NonNull RemoteConfigModel rc, String reason) {
        int attempt;
        boolean alreadyScheduled;

        if (type == AdType.INTERSTITIAL) {
            attempt = ++interRetryCount;
            alreadyScheduled = interScheduled;
            interScheduled = true;
        } else if (type == AdType.NATIVE) {
            attempt = ++nativeRetryCount;
            alreadyScheduled = nativeScheduled;
            nativeScheduled = true;
        } else {
            attempt = ++rewardRetryCount;
            alreadyScheduled = rewardScheduled;
            rewardScheduled = true;
        }

        if (alreadyScheduled) return;

        if (attempt > 4) return;

        long baseDelayMs = (long) Math.pow(2, attempt) * 1000L; 
        long jitterMs = random.nextInt(450);
        long delayMs = baseDelayMs + jitterMs;

        mainHandler.postDelayed(() -> {
            if (type == AdType.INTERSTITIAL) {
                interScheduled = false;
                preloadInterstitial(rc, null, 0);
            } else if (type == AdType.NATIVE) {
                nativeScheduled = false;
                preloadNative(rc, null, 0);
            } else {
                rewardScheduled = false;
                preloadReward(rc, null);
            }
        }, delayMs);
    }
}
