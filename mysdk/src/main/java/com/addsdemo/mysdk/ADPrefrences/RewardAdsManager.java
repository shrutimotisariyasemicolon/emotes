package com.addsdemo.mysdk.ADPrefrences;

import android.app.Activity;
import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.StartUtils;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;


public class RewardAdsManager {

    private static RewardedAd admobRewardedAd;
    private static Activity activity;
    private static Dialog loadingDialog;
    private static OnFinishAds callback;
    private static boolean isLoading = false;

    public static String Reward_type = "admob";

    /* ================= SHOW REWARD ================= */

    public static void showReward(Activity context, String rewarded_type, OnFinishAds onFinishAd, boolean... doShowAds) {
        activity = context;
        callback =  onFinishAd;
        Reward_type = rewarded_type;

        String rewardType = MyApp.ad_preferences.getRemoteConfig().getRewardAd().getRewardAdType();

        if ("Admob".equalsIgnoreCase(rewardType)) {
            showAdmob();
        } else if ("unity".equalsIgnoreCase(rewardType)) {
            showUnity();
        } else {
            callback.onFinishAds(3);
        }


    }

    /* ================= ADMOB ================= */

    public static void preloadAdmob(Activity act) {
        if (admobRewardedAd != null || isLoading) return;

        isLoading = true;

        RewardedAd.load(
                act,
                MyApp.ad_preferences.getRemoteConfig().getRewardAd().getGoogleRewardAdId(),
                new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        admobRewardedAd = ad;
                        isLoading = false;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        admobRewardedAd = null;
                        isLoading = false;
                    }
                });
    }

    private static void showAdmob() {
        if (admobRewardedAd == null) {
            showLoading();
            preloadAdmob(activity);

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                dismissLoading();
                callback.onFinishAds(3);
            }, 3000);
            return;
        }

        showLoading();

        admobRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {

            @Override
            public void onAdDismissedFullScreenContent() {
                admobRewardedAd = null;
                preloadAdmob(activity);
                dismissLoading();
                callback.onFinishAds(1);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                dismissLoading();
                callback.onFinishAds(3);
            }
        });

        admobRewardedAd.show(activity, rewardItem -> {
            // Reward earned
        });
    }

    /* ================= UNITY ================= */

    private static void showUnity() {
        if (!UnityAds.isInitialized()) {
            UnityAds.initialize(
                    activity,
                    MyApp.ad_preferences.getRemoteConfig().getRewardAd().getUnityAdId(),
                    false,
                    new IUnityAdsInitializationListener() {
                        @Override
                        public void onInitializationComplete() {
                            loadUnity();
                        }

                        @Override
                        public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                            callback.onFinishAds(3);
                        }
                    });
        } else {
            loadUnity();
        }
    }

    private static void loadUnity() {
        showLoading();

        UnityAds.load("Rewarded_Android", new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                UnityAds.show(activity, placementId, new UnityAdsShowOptions(), new IUnityAdsShowListener() {

                    @Override
                    public void onUnityAdsShowComplete(String id, UnityAds.UnityAdsShowCompletionState state) {
                        dismissLoading();
                        callback.onFinishAds(1);
                    }

                    @Override public void onUnityAdsShowFailure(String id, UnityAds.UnityAdsShowError error, String message) {
                        dismissLoading();
                        callback.onFinishAds(3);
                    }

                    @Override public void onUnityAdsShowStart(String id) {}
                    @Override public void onUnityAdsShowClick(String id) {}
                });
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                dismissLoading();
                callback.onFinishAds(3);
            }
        });
    }

    /* ================= LOADING ================= */

    private static void showLoading() {
        if (loadingDialog == null) {
            loadingDialog = StartUtils.INSTANCE.createDialog(activity, R.layout.loader_progressbar);
            loadingDialog.setCancelable(false);
        }
        loadingDialog.show();
    }

    private static void dismissLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    /* ================= CALLBACK ================= */

    public interface OnFinishAds {
        void onFinishAds(int status);
        // 1 = success
        // 3 = failed
    }
}