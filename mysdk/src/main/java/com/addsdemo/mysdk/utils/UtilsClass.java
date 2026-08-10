package com.addsdemo.mysdk.utils;

import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
import static com.addsdemo.mysdk.ADPrefrences.NativeAds_Class.remoteConfigModel;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.CountDownTimer;
import android.util.Log;

import com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial;
import com.addsdemo.mysdk.ADPrefrences.Ads_Listing_Adapter;
import com.addsdemo.mysdk.ADPrefrences.MyApp;
import com.addsdemo.mysdk.ADPrefrences.NativeAds_Class;
import com.addsdemo.mysdk.ADPrefrences.NativeBanner_Ads;
import com.addsdemo.mysdk.ADPrefrences.OnBoarding_NativeAds_Class;
import com.addsdemo.mysdk.ADPrefrences.ShowBannerDirect;
import com.addsdemo.mysdk.ADPrefrences.ShowNativeDirect;
import com.addsdemo.mysdk.model.RemoteConfigModel;

import java.util.List;

public class UtilsClass {
    public static int isTimeCompleted = 0;

    public static String refrel_string;

    public static void startTimer() {
        // Reset before starting a new timer
        new CountDownTimer(remoteConfigModel.getIntestitialTimer() * 1000L, 1000) { // Timer duration from remote config

            public void onTick(long millisUntilFinished) {
                isTimeCompleted = 2;
                Log.d("Timer", "Seconds remaining: " + millisUntilFinished / 1000);
            }

            public void onFinish() {
                isTimeCompleted = 1;
                Log.d("Timer", "30 seconds completed.");
            }
        }.start();
    }

    public static void startSpecialActivity(Activity context, Intent intent, boolean shouldFinish) {
        // Onboarding/Intro/GetStarted interstitial should use placement index 0.
        startSpecialActivity(context, intent, shouldFinish, 0);
    }

    public static void startSpecialActivity(Activity context, Intent intent, boolean shouldFinish, int interPlacementIndex) {
        remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (remoteConfigModel.isInterstitialTimer()) {
            if (isTimeCompleted == 1) {
                Log.d("Timer", "30 seconds completed. Showing ad and starting activity.");
                Ads_Interstitial.showAds_full(context, b -> navigateAfterAd(context, intent, shouldFinish, b));
            } else {
                Log.d("Timer", "Time not completed. Skipping ad, starting activity.");

                if (isTimeCompleted == 0) {
                    Ads_Interstitial.showAds_full(context, b -> navigateAfterAd(context, intent, shouldFinish, b));
                } else {
                    navigateAfterAd(context, intent, shouldFinish, false);
                }

            }
        } else {
            Log.d("Timer", "Interstitial timer is off. Showing ad and starting activity.");
            Ads_Interstitial.showAds_full(context, b -> navigateAfterAd(context, intent, shouldFinish, b));
        }
    }

    /** Safe post-inter navigation — never start/finish a dead activity (multi-screen crash). */
    private static void navigateAfterAd(Activity context, Intent intent, boolean shouldFinish, boolean adShown) {
        if (isActivityDead(context) || intent == null) {
            return;
        }
        try {
            startTimer();
            context.startActivity(intent);
            if (shouldFinish && !isActivityDead(context)) {
                context.finish();
            }
            handleAdRedirect(context, adShown);
        } catch (Exception e) {
            Log.e("UtilsClass", "navigateAfterAd failed", e);
        }
    }

    private static boolean isActivityDead(Activity activity) {
        if (activity == null) return true;
        if (activity.isFinishing()) return true;
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed();
    }

    // Handles ad redirection if enabled in remote config
    private static void handleAdRedirect(Activity context, boolean adShown) {
        if (adShown && remoteConfigModel.isOnAdRedirect() && isAdShow) {
            if (isActivityDead(context)) return;
            Log.e("KLKLKLKLKLKLK", "handleAdRedirect: "+ "isonredirerect" );
            CustomTabLinkOpen.openLink(
                    context,
                    UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink()),
                    "inter_click"
            );
        }

    }


    private static int redirectLinkIndex = 0;

    /** Parses remote-config click counters; null/blank/invalid values use [defaultValue]. */
    public static int parseClickCount(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** App CTA pill radius (90dp). GradientDrawable.setCornerRadius expects px — raw 90 ≈ 30dp on xxhdpi. */
    public static float buttonCornerRadiusPx(Context context) {
        if (context == null) {
            return 90f;
        }
        return 90f * context.getResources().getDisplayMetrics().density;
    }

    public static String getRandomRedirectLink(List<String> links) {

        if (links == null || links.isEmpty()) {
            return "No links available";
        }
        if (redirectLinkIndex >= links.size()) {
            redirectLinkIndex = 0; // Reset to loop from beginning
        }

        return links.get(redirectLinkIndex++);

    }

    public static String getRandomRedirectLink2(List<String> links) {

        if (links == null || links.isEmpty()) {
            return "No links available";
        }
        if (redirectLinkIndex >= links.size()) {
            redirectLinkIndex = 0; // Reset to loop from beginning
        }

        return links.get(redirectLinkIndex++);

    }

    public static boolean isCustomAdsType(String type) {
        if (type == null || MyApp.ad_preferences == null) {
            return false;
        }
        RemoteConfigModel rc = MyApp.ad_preferences.getRemoteConfig();
        if (rc == null) {
            return false;
        }
        String customAdsType = rc.getCustomAdsType();
        return customAdsType != null && customAdsType.equalsIgnoreCase(type);
    }

    /** Refresh cached remote config used by ad classes (static fields are set at class load). */
    public static void syncRemoteConfigModel(RemoteConfigModel rc) {
        MyApp.remoteConfigModel = rc;
        NativeAds_Class.remoteConfigModel = rc;
        NativeBanner_Ads.remoteConfigModel = rc;
        Ads_Interstitial.remoteConfigModel = rc;
        Ads_Listing_Adapter.remoteConfigModel = rc;
        ShowBannerDirect.remoteConfigModel = rc;
        ShowNativeDirect.remoteConfigModel = rc;
        OnBoarding_NativeAds_Class.remoteConfigModel = rc;
    }

    public static void syncRemoteConfigModel() {
        if (MyApp.ad_preferences == null) {
            syncRemoteConfigModel(null);
            return;
        }
        syncRemoteConfigModel(MyApp.ad_preferences.getRemoteConfig());
    }

}

