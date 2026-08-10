package com.addsdemo.mysdk.ADPrefrences;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.AdConfigModel;
import com.addsdemo.mysdk.model.RemoteConfigModel;
import com.facebook.ads.AudienceNetworkAds;
import com.google.android.gms.ads.MobileAds;
//import com.google.firebase.FirebaseApp;
//import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
//import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.gson.Gson;

import java.util.Objects;

public class MyApp extends Application {
    public static int adIndex = 0;
    public static boolean isAdShow;

    public static ADPref ad_preferences;
    public static boolean dontShowAppOpen = false;
    /**
     * Extra resume-App-Open skips after Custom interstitial Redirect (Custom Tab).
     * Race: deliver navigates → destination onStart consumes {@link #dontShowAppOpen},
     * then Chrome opens; return would show resume App Open = blink.
     * Arm to 2 = destination start + return from Custom Tab.
     */
    public static int skipAppOpenCount = 0;
    public static boolean shouldShowResumeAd = false;
    public static boolean isResumeAdTypeAllowed = false;
    public static boolean interstitial_show = false;
    public static boolean resumeTriggeredByRedirect = false;
    public static boolean ResumeShow = false;

    /** Call before Custom Tab Redirect interstitial (survive next Activity onStart + tab return). */
    public static void armSkipAppOpenForCustomTab() {
        if (skipAppOpenCount < 2) {
            skipAppOpenCount = 2;
        }
        dontShowAppOpen = true;
    }

    /** Call from CustomTabLinkOpen after launching Chrome — keep at least one skip for tab return. */
    public static void ensureSkipAppOpenAfterCustomTabLaunch() {
        if (skipAppOpenCount < 1) {
            skipAppOpenCount = 1;
        }
        dontShowAppOpen = true;
    }

    /** @return true if this resume/start must not show App Open. */
    public static boolean consumeSkipAppOpen() {
        if (skipAppOpenCount > 0) {
            skipAppOpenCount--;
            dontShowAppOpen = false;
            return true;
        }
        if (dontShowAppOpen) {
            dontShowAppOpen = false;
            return true;
        }
        return false;
    }
    static Activity myactivity = null;
    static Activity resumedActivity = null;
    public static int resumeClickCount = 0; //

    static MyApp myApp = null;
    private static int activityReferences = 0;
    private static boolean isActivityChangingConfigurations = false;
    private static volatile boolean isAppInForeground = false;
    private AppOpenAdManager appOpenAdManager;

    // ✅ NEW: Background Remote Config Objects
    public static AdConfigModel adConfigModel;
    public static RemoteConfigModel remoteConfigModel;

    private static boolean isMobileAdsInitialized = false;
    private static final java.util.List<Runnable> pendingActions = new java.util.ArrayList<>();

//    private static FirebaseRemoteConfig remoteConfig;

    public static MyApp getInstance() {
        return myApp;
    }

    public AppOpenAdManager getAppOpenAdManager() {
        return appOpenAdManager;
    }

    public static Activity getActivity() {
        return myactivity;
    }

    public static Activity getResumedActivity() {
        return resumedActivity;
    }

    public static boolean isAppInForeground() {
        return isAppInForeground;
    }

    public static void runWhenMobileAdsInitialized(Runnable action) {
        synchronized (pendingActions) {
            if (isMobileAdsInitialized) {
                new Handler(Looper.getMainLooper()).post(action);
            } else {
                pendingActions.add(action);
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        myApp = this;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            String process = getProcessName();
            if (!Objects.equals(getPackageName(), process))
                WebView.setDataDirectorySuffix(process);
        }

        ad_preferences = ADPref.Companion.getInstance(this);

        AudienceNetworkAds.initialize(this);

        new Thread(() -> {
            MobileAds.initialize(this, initializationStatus -> {
                synchronized (pendingActions) {
                    isMobileAdsInitialized = true;
                    Handler mainHandler = new Handler(Looper.getMainLooper());
                    for (Runnable action : pendingActions) {
                        mainHandler.post(action);
                    }
                    pendingActions.clear();
                }
            });
        }).start();

        registerActivityLifecycleCallbacks(new MyActivityLifecycleCallbacks());

        appOpenAdManager = new AppOpenAdManager();
    }


    @Override
    public void onTerminate() {
        super.onTerminate();
        myApp = null;
    }

    // =====================================================
    // ACTIVITY LIFECYCLE CALLBACKS (UNCHANGED)
    // =====================================================
    private static class MyActivityLifecycleCallbacks implements ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            myactivity = activity;
        }

        @Override
        public void onActivityStarted(@NonNull Activity activity) {
            myactivity = activity;
            if (++activityReferences == 1 && !isActivityChangingConfigurations) {
                isAppInForeground = true;

                // Custom Redirect first: navigate after tab return (must run before interstitial_show clear).
                if (Ads_Interstitial.completePendingCustomTabRedirect()) {
                    return;
                }

                if (interstitial_show) {
                    // Consume once on real foreground return (fullscreen inter / dialog).
                    interstitial_show = false;
                    dontShowAppOpen = false;
                    skipAppOpenCount = 0;
                    return;
                }

                if (consumeSkipAppOpen()) return;

                String className = activity.getLocalClassName();
                boolean containsSplash = className.toLowerCase().contains("splash");

                boolean containsBrowser = className.toLowerCase().contains("browser");

                if (!containsSplash && !containsBrowser) {
                    if (adConfigModel == null) {
                        Log.e("AppOpenAd", "adConfigModel is null, skipping AppOpenAd show");
                        return;
                    }

                    if (shouldShowResumeAd) return;

                    if (!adConfigModel.isResumeShow()) return;

                    String resumeAdType = adConfigModel.getResumeAdType() == null ? "" : adConfigModel.getResumeAdType().trim();
                    boolean isResumeAdTypeAllowed = resumeAdType.equalsIgnoreCase("Open")
                            || resumeAdType.equalsIgnoreCase("Admob")
                            || resumeAdType.equalsIgnoreCase("Adx")
                            || resumeAdType.equalsIgnoreCase("Custom")
                            || resumeAdType.equalsIgnoreCase("Redirect");
                    if (!isResumeAdTypeAllowed) return;

                    MyApp.getInstance()
                            .getAppOpenAdManager()
                            .showAdIfAvailable2(
                                    activity,
                                    value -> {
                                    },
                                    false,
                                    adConfigModel.isResumeShow()  // safe now
                            );
                }
            }
        }

        @Override
        public void onActivityResumed(@NonNull Activity activity) {
            myactivity = activity;
            resumedActivity = activity;

            Log.d("TAG", "onActivityResumed:shouldShowResumeAd " + shouldShowResumeAd);

            if (shouldShowResumeAd) {

                shouldShowResumeAd = false;

                // Same gates as onActivityStarted — do not stack resume open after interstitial.
                if (Ads_Interstitial.completePendingCustomTabRedirect()) {
                    return;
                }
                if (interstitial_show) {
                    interstitial_show = false;
                    dontShowAppOpen = false;
                    skipAppOpenCount = 0;
                    return;
                }
                if (consumeSkipAppOpen()) return;

                if (adConfigModel == null) return;

                String className = activity.getLocalClassName();
                boolean containsSplash = className.toLowerCase().contains("splash");
                boolean containsBrowser = className.toLowerCase().contains("browser");
                if (containsSplash || containsBrowser) return;

                String resumeAdType = adConfigModel.getResumeAdType() == null ? "" : adConfigModel.getResumeAdType().trim();
                boolean isResumeAdTypeAllowed = resumeAdType.equalsIgnoreCase("Open")
                        || resumeAdType.equalsIgnoreCase("Admob")
                        || resumeAdType.equalsIgnoreCase("Adx")
                        || resumeAdType.equalsIgnoreCase("Custom")
                        || resumeAdType.equalsIgnoreCase("Redirect");
                if (!isResumeAdTypeAllowed) return;

                MyApp.getInstance()
                        .getAppOpenAdManager()
                        .showAdIfAvailable2(
                                activity,
                                value -> {
                                },
                                false,
                                adConfigModel.isResumeShow()  // safe now
                        );
            }
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {
        }

        @Override
        public void onActivityStopped(@NonNull Activity activity) {
            if (--activityReferences == 0 && !isActivityChangingConfigurations) {
                isAppInForeground = false;
            }
        }

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {
        }
    }
}