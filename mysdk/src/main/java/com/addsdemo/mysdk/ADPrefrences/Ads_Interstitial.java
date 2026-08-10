package com.addsdemo.mysdk.ADPrefrences;


import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
import static com.addsdemo.mysdk.ADPrefrences.NativeAds_Class.imageLoading;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.StartUtils;
import com.addsdemo.mysdk.model.CustomAdsConfig;
import com.addsdemo.mysdk.model.RemoteConfigModel;
import com.addsdemo.mysdk.utils.AdFontUtils;
import com.addsdemo.mysdk.utils.CustomTabLinkOpen;
import com.addsdemo.mysdk.utils.UtilsClass;
import com.bumptech.glide.Glide;
import com.facebook.ads.Ad;
import com.facebook.ads.InterstitialAdListener;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class Ads_Interstitial {

    public static int adsclick = 1;
    public static int Backadsclick = 1;

    public static OnFinishAds onFinishAds;
    public static com.facebook.ads.InterstitialAd fb_interstitialAd;
    public static boolean loading_check = true;
    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
    private static InterstitialAd Admob_mInterstitialAd;
    public static boolean forceShowNextLoad = false;

    private static Dialog dialogInternet;

    private static long mLastClickTime = 0;

    /** True while an interstitial is loading or visible — prevents overwriting onFinishAds. */
    private static boolean interFlowActive = false;

    private static boolean isActivityDead(@Nullable Activity activity) {
        if (activity == null) return true;
        if (activity.isFinishing()) return true;
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed();
    }

    /**
     * Single exit for interstitial completion.
     * Sets dontShowAppOpen so resume App Open cannot stack on the next screen start (blink fix).
     * Clears the static callback so a second navigation cannot steal this finish (crash fix).
     */
    private static void deliverOnFinishAds(boolean shown) {
        Premium_Utils.DismissFullScreenDialog();
        MyApp.dontShowAppOpen = true;
        OnFinishAds cb = onFinishAds;
        onFinishAds = null;
        interFlowActive = false;
        try {
            if (cb != null) {
                cb.onFinishAds(shown);
            }
        } catch (Exception e) {
            Log.e("Ads_Interstitial", "onFinishAds failed", e);
        } finally {
            MyApp.interstitial_show = false;
        }
    }

    private static void beginInterFlow() {
        interFlowActive = true;
    }

    public static void showAds_full(Activity context, OnFinishAds onFinishAd, boolean... doShowAds) {
        Log.d("InterstitialAds", "showads one");

        if (SystemClock.elapsedRealtime() - mLastClickTime < 500) {
            if (onFinishAd != null) {
                onFinishAd.onFinishAds(false);
            }
            return;
        }
        // Do not replace an in-flight interstitial callback (multi-screen crash).
        if (interFlowActive || MyApp.interstitial_show) {
            if (onFinishAd != null) {
                onFinishAd.onFinishAds(false);
            }
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        onFinishAds = onFinishAd;
        RemoteConfigModel rc = MyApp.ad_preferences.getRemoteConfig();
        remoteConfigModel = rc;

        if (rc == null) {
            deliverOnFinishAds(false);
            return;
        }

        if (remoteConfigModel == null) {
            deliverOnFinishAds(false);
            return;
        }

        int adsClickThreshold = UtilsClass.parseClickCount(rc.getAdsClick(), 0);
        if (!isAdShow || adsClickThreshold == 0) {
            Log.e("KKLKL", "showAds_full: " + rc.getAdsClick());
            deliverOnFinishAds(false);
            return;
        }

        if (isInternetAvailable(context)) {
            if (rc.isInterShow()){
                // Internet is available
                if (Ads_Interstitial.adsclick == adsClickThreshold) {
                    Log.e("KKLKL", "showAds_full:1111 " + rc.getAdsClick());
                    Ads_Interstitial.adsclick = 1;
                    Ads_Interstitial.array_pos_InterstitialId = 0;
                    Ads_Interstitial.adx_array_pos_InterstitialId = 0;

                    Ads_Interstitial.fb_array_pos_InterstitialId = 0;

                    beginInterFlow();
                    if (rc.getInterAdsType().equalsIgnoreCase("Admob") || rc.getInterAdsType().equalsIgnoreCase("Adx")) {
                        Admob_Show_Ads(context, rc.getInterAdsType());
                    } else if (rc.getInterAdsType().equalsIgnoreCase("Facebook")) {
                        Fb_Show_Ads(context);
                    } else if (rc.getInterAdsType().equalsIgnoreCase("Custom")) {
                        if (rc.getAdsLoadType().equalsIgnoreCase("Load")) {
                            Premium_Utils.getFullScreenDialog(context);
                        }
                        showCustomInterstitial(context);
                    } else {
                        deliverOnFinishAds(false);
                    }

                } else {
                    Ads_Interstitial.adsclick++;
                    if (rc.isSecondAd()) {
                        Ads_Interstitial.array_pos_InterstitialId = 0;
                        Ads_Interstitial.adx_array_pos_InterstitialId = 0;

                        Ads_Interstitial.fb_array_pos_InterstitialId = 0;

                        beginInterFlow();
                        if (rc.getSecondAdType().equalsIgnoreCase("Admob") || rc.getSecondAdType().equalsIgnoreCase("Adx")) {
                            Admob_Show_Ads(context, rc.getSecondAdType());
                        } else if (rc.getSecondAdType().equalsIgnoreCase("Facebook")) {
                            Fb_Show_Ads(context);
                        } else if (rc.getSecondAdType().equalsIgnoreCase("Custom")) {
                            if (rc.getAdsLoadType().equalsIgnoreCase("Load")) {
                                Premium_Utils.getFullScreenDialog(context);
                            }
                            showCustomInterstitial(context);
                        } else {
                            deliverOnFinishAds(false);
                        }
                    } else {
                        deliverOnFinishAds(false);
                    }

                }
            }else {
                deliverOnFinishAds(true);
            }

        } else {
            dialogInternet = StartUtils.createDialog(context, R.layout.internet_dialogue);
            dialogInternet.setCancelable(false);
            dialogInternet.findViewById(R.id.ln_try_again).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isInternetAvailable(context)) {
                        dialogInternet.dismiss();
                        RemoteConfigModel rc2 = MyApp.ad_preferences.getRemoteConfig();
                        remoteConfigModel = rc2;
                        if (rc2 == null) {
                            if (onFinishAds != null) {
                                onFinishAds.onFinishAds(false);
                            }
                            return;
                        }

                        int adsClickThreshold2 = UtilsClass.parseClickCount(rc2.getAdsClick(), 0);
                        if (Ads_Interstitial.adsclick == adsClickThreshold2) {
                            Log.e("KKLKL", "showAds_full:2222 " + rc2.getAdsClick());
                            Ads_Interstitial.adsclick = 1;

                            if (rc2.getInterAdsType().equalsIgnoreCase("Admob") || rc2.getInterAdsType().equalsIgnoreCase("Adx")) {
                                Admob_Show_Ads(context, rc2.getInterAdsType());
                            } else if (rc2.getInterAdsType().equalsIgnoreCase("Facebook")) {
                                Fb_Show_Ads(context);
                            } else if (rc2.getInterAdsType().equalsIgnoreCase("Custom")) {
                                showCustomInterstitial(context);
                            } else {
                                if (onFinishAds != null) {
                                    onFinishAds.onFinishAds(false);
                                }
                            }

                        } else {
                            Ads_Interstitial.adsclick++;
//                            onFinishAds.onFinishAds(true);
                            if (rc2.isSecondAd()) {
                                Ads_Interstitial.array_pos_InterstitialId = 0;
                                Ads_Interstitial.adx_array_pos_InterstitialId = 0;

                                Ads_Interstitial.fb_array_pos_InterstitialId = 0;

                                if (rc2.getSecondAdType().equalsIgnoreCase("Admob") || rc2.getSecondAdType().equalsIgnoreCase("Adx")) {
                                    Admob_Show_Ads(context, rc2.getSecondAdType());
                                } else if (rc2.getSecondAdType().equalsIgnoreCase("Facebook")) {
                                    Fb_Show_Ads(context);
                                } else if (rc2.getSecondAdType().equalsIgnoreCase("Custom")) {
                                    if (rc2.getAdsLoadType().equalsIgnoreCase("Load")) {
                                        Premium_Utils.getFullScreenDialog(context);
                                    }
                                    showCustomInterstitial(context);


                                } else {
                                    if (onFinishAds != null) {
                                        onFinishAds.onFinishAds(false);
                                    }
                                }
                            } else {
                                if (onFinishAds != null) {
                                    onFinishAds.onFinishAds(false);
                                }
                            }

                        }
                    }
                }
            });

            dialogInternet.show();
        }
    }

    public static void showAdsDirect(Activity context, OnFinishAds onFinishAd, boolean... doShowAds) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        onFinishAds = onFinishAd;

        if (!isAdShow) {
            if (onFinishAds != null) {
                onFinishAds.onFinishAds(false);
            }
            return;
        }
        Ads_Interstitial.array_pos_InterstitialId = 0;
        Ads_Interstitial.adx_array_pos_InterstitialId = 0;

        Ads_Interstitial.fb_array_pos_InterstitialId = 0;

        if (remoteConfigModel == null) {
            if (onFinishAds != null) {
                onFinishAds.onFinishAds(false);
            }
            return;
        }
        if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getInterAdsType().equalsIgnoreCase("Adx")) {
            Admob_Show_Ads(context, remoteConfigModel.getInterAdsType());
        } else if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Facebook")) {
            Fb_Show_Ads(context);
        }  else if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Custom")) {
            if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                Premium_Utils.getFullScreenDialog(context);
            }
            showCustomInterstitial(context);


        } else {
            if (onFinishAds != null) {
                onFinishAds.onFinishAds(false);
            }
        }
    }

    public static void BackshowAds_full(Activity context, OnFinishAds onFinishAd, boolean... doShowAds) {

        Log.d("InterstitialAds", "showads one");
        UtilsClass.syncRemoteConfigModel();
        RemoteConfigModel rc = remoteConfigModel;
        if (rc == null && MyApp.ad_preferences != null) {
            rc = MyApp.ad_preferences.getRemoteConfig();
            remoteConfigModel = rc;
        }
        if (interFlowActive || MyApp.interstitial_show) {
            if (onFinishAd != null) {
                onFinishAd.onFinishAds(false);
            }
            return;
        }
        onFinishAds = onFinishAd;
        if (rc == null) {
            deliverOnFinishAds(false);
            return;
        }
        int backClickThreshold = UtilsClass.parseClickCount(rc.getBackClick(), 0);
        if (!isAdShow || backClickThreshold == 0) {
            deliverOnFinishAds(false);
            return;
        }
        if (Boolean.TRUE.equals(rc.isInterShow())){
            if (Ads_Interstitial.Backadsclick == backClickThreshold) {
                Ads_Interstitial.Backadsclick = 1;

                Ads_Interstitial.array_pos_InterstitialId = 0;
                Ads_Interstitial.adx_array_pos_InterstitialId = 0;

                Ads_Interstitial.fb_array_pos_InterstitialId = 0;

                beginInterFlow();
                if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getInterAdsType().equalsIgnoreCase("Adx")) {
                    Admob_Show_Ads(context, remoteConfigModel.getInterAdsType());
                } else if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Facebook")) {
                    Fb_Show_Ads(context);
                } else if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Custom")) {

                    if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                        Premium_Utils.getFullScreenDialog(context);
                    }
                    showCustomInterstitial(context);

                } else {
                    deliverOnFinishAds(false);
                }
            } else {
                Ads_Interstitial.Backadsclick++;
//            onFinishAds.onFinishAds(true);
                if (remoteConfigModel.isSecondAd()) {
                    Ads_Interstitial.array_pos_InterstitialId = 0;
                    Ads_Interstitial.adx_array_pos_InterstitialId = 0;

                    Ads_Interstitial.fb_array_pos_InterstitialId = 0;

                    beginInterFlow();
                    if (remoteConfigModel.getSecondAdType().equalsIgnoreCase("Admob") || remoteConfigModel.getSecondAdType().equalsIgnoreCase("Adx")) {
                        Admob_Show_Ads(context, remoteConfigModel.getSecondAdType());
                    } else if (remoteConfigModel.getSecondAdType().equalsIgnoreCase("Facebook")) {
                        Fb_Show_Ads(context);
                    } else if (remoteConfigModel.getSecondAdType().equalsIgnoreCase("Custom")) {

                        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                            Premium_Utils.getFullScreenDialog(context);
                        }
                        showCustomInterstitial(context);

                    } else {
                        deliverOnFinishAds(false);
                    }
                } else {
                    deliverOnFinishAds(false);
                }
            }
        }else {
            deliverOnFinishAds(true);
        }


    }

    public static boolean isInternetAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                NetworkCapabilities capabilities =
                        connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
                if (capabilities != null) {
                    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                            && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                }
            } else {
                // For devices below Android M
                android.net.NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
                return activeNetwork != null && activeNetwork.isConnected();
            }
        }
        return false;
    }


    /*TODO : ALL GOOGLE INTERSTITIAL REQUEST AND LISTENER*/
    public static int array_pos_InterstitialId = 0;
    public static boolean fail_array_id_InterstitialId = false;


    public static void Admob_InterstitialAd(Activity context) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        if (remoteConfigModel == null) return;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//            Premium_Utils.pdialog(context);
            Premium_Utils.getFullScreenDialog(context);
        }

        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getInterAdIds() != null &&
                    MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getInterAdIds().size() != 0 &&
                    MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getInterAdIds().size() != array_pos_InterstitialId
            ) {
                fail_array_id_InterstitialId = true;
                Ai_Preference.setAdmob_interstitialAd_id(MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getInterAdIds().get(array_pos_InterstitialId));
                array_pos_InterstitialId = array_pos_InterstitialId + 1;
            } else {
                fail_array_id_InterstitialId = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!Ads_Interstitial.fail_array_id_InterstitialId) {
            loading_check = true;

            if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Admob")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                    Fb_InterstitialAd(context);
                }  else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomInterstitial(context);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                    Adx_InterstitialAd(context);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
                    showCustomInterstitial(context);
                } else {
                    deliverOnFinishAds(false);
                }
            } else {
                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                    showCustomInterstitial(context);
                } else {
                    deliverOnFinishAds(false);
                }
            }
            return;
        }


        String Interstitialad_ids = Ai_Preference.getAdmob_interstitialAd_id();

        AdRequest adRequest = new AdRequest.Builder().build();
        Admob_mInterstitialAd = null;

        InterstitialAd.load(context, Interstitialad_ids, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                        Log.d("Interstitialad12", "admob interstital load ");

                        loading_check = true;
                        array_pos_InterstitialId = 0;
                        Admob_mInterstitialAd = interstitialAd;
                        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load") || forceShowNextLoad) {
                            forceShowNextLoad = false;
                            Premium_Utils.DismissFullScreenDialog();
                            if (isActivityDead(context)) {
                                deliverOnFinishAds(false);
                                return;
                            }
                            // Navigate BEFORE show — destination inflates behind the ad (no black gap on close).
                            deliverOnFinishAds(true);
                            Admob_mInterstitialAd.show((Activity) context);
                        }
                        onAdsLoadAdListener(context);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        loading_check = true;
                        Log.d("Interstitialad12", "admob interstital load Failed");
                        Admob_InterstitialAd(context);
                    }
                });

    }

    public static void onAdsLoadAdListener(Context context) {
        Admob_mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                // Navigation already delivered before show(); this is an idempotent safety net —
                // re-arms dontShowAppOpen and clears interstitial_show (prevents resume App Open blink).
                deliverOnFinishAds(true);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                deliverOnFinishAds(false);
            }

            @Override
            public void onAdImpression() {
            }

            @Override
            public void onAdShowedFullScreenContent() {
                MyApp.interstitial_show = true;

            }
        });
    }

    public static void Admob_Show_Ads(Activity context, String Adstype) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        if (remoteConfigModel == null) {
            deliverOnFinishAds(false);
            return;
        }
        if (isActivityDead(context)) {
            deliverOnFinishAds(false);
            return;
        }

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
            if (loading_check) {
                loading_check = false;
                if (Adstype.equalsIgnoreCase("Admob")) {
                    Admob_InterstitialAd(context);
                } else {
                    Adx_InterstitialAd(context);
                }
            } else {
                // Already loading — do not hang the navigation callback
                deliverOnFinishAds(false);
            }
            return;
        }

        if (Admob_mInterstitialAd != null) {
            InterstitialAd adToShow = Admob_mInterstitialAd;
            // Navigate BEFORE show (same order as the Custom Redirect flow): the destination
            // activity launches first and the fullscreen AdActivity lands on top of it, so the
            // new screen inflates behind the ad. Closing the ad then reveals a fully drawn
            // screen instantly — no black windowBackground gap while the screen inflates.
            deliverOnFinishAds(true);
            adToShow.show(context);

            // Also preload the next one in background
            if (loading_check) {
                loading_check = false;
                if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Admob")) {
                    Admob_InterstitialAd(context);
                } else {
                    Adx_InterstitialAd(context);
                }
            }
        } else {
            // Cold start: No preloaded ad yet. Trigger a load and show it when ready.
            if (loading_check) {
                loading_check = false;
                forceShowNextLoad = true;
                if (Adstype.equalsIgnoreCase("Admob")) {
                    Admob_InterstitialAd(context);
                } else {
                    Adx_InterstitialAd(context);
                }
            } else {
                // Already loading... will show when ready due to forceShowNextLoad being checked in callbacks
                Log.d("InterstitialAds", "Ad already loading, waiting for it to show");
            }
        }
    }


    /*TODO : ALL ADX INTERSTITIAL REQUEST AND LISTENER*/
    public static int adx_array_pos_InterstitialId = 0;
    public static boolean adx_fail_array_id_InterstitialId = false;


    public static void Adx_InterstitialAd(Activity context) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        if (remoteConfigModel == null) return;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
            Premium_Utils.getFullScreenDialog(context);
        }

        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getInterAdIds() != null &&
                    !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getInterAdIds().isEmpty() && MyApp.ad_preferences.getRemoteConfig().getAdxIds().getInterAdIds().size() != adx_array_pos_InterstitialId) {
                adx_fail_array_id_InterstitialId = true;
                Ai_Preference.setAdx_interstitialAd_id(MyApp.ad_preferences.getRemoteConfig().getAdxIds().getInterAdIds().get(adx_array_pos_InterstitialId));
                adx_array_pos_InterstitialId = adx_array_pos_InterstitialId + 1;
            } else {
                adx_fail_array_id_InterstitialId = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!Ads_Interstitial.adx_fail_array_id_InterstitialId) {
            loading_check = true;

            if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Adx")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                    Fb_InterstitialAd(context);
                }else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomInterstitial(context);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                    Admob_InterstitialAd(context);
                }
            } else {
                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                    showCustomInterstitial(context);
                }
            }
            return;
        }


        String Interstitialad_ids = Ai_Preference.getAdx_interstitialAd_id();

        AdRequest adRequest = new AdRequest.Builder().build();
        Admob_mInterstitialAd = null;

        InterstitialAd.load(context, Interstitialad_ids, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                        Log.d("Interstitialad12", "admob interstital load ");

                        loading_check = true;
                        adx_array_pos_InterstitialId = 0;
                        Admob_mInterstitialAd = interstitialAd;
                        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load") || forceShowNextLoad) {
                            forceShowNextLoad = false;
                            Premium_Utils.DismissFullScreenDialog();
                            if (isActivityDead(context)) {
                                deliverOnFinishAds(false);
                                return;
                            }
                            // Navigate BEFORE show — destination inflates behind the ad (no black gap on close).
                            deliverOnFinishAds(true);
                            Admob_mInterstitialAd.show((Activity) context);
                        }
                        onAdsLoadAdListener(context);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        loading_check = true;

                        Adx_InterstitialAd(context);
                    }
                });

    }


    /*TODO : ALL FACEBOOK INTERSTITIAL REQUEST AND LISTENER*/
    public static int fb_array_pos_InterstitialId = 0;
    public static boolean fb_fail_array_id_InterstitialId = false;

    public static void Fb_InterstitialAd(Activity context) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        if (remoteConfigModel == null) return;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
            Premium_Utils.getFullScreenDialog(context);
        }

        try {
            if (remoteConfigModel.getFacebookIds().getInterAdIds() != null && remoteConfigModel.getFacebookIds().getInterAdIds().size() != 0 && remoteConfigModel.getFacebookIds().getInterAdIds().size() != fb_array_pos_InterstitialId) {
                fb_fail_array_id_InterstitialId = true;
                Ai_Preference.setFb_interstitialAd_id(remoteConfigModel.getFacebookIds().getInterAdIds().get(fb_array_pos_InterstitialId));
                fb_array_pos_InterstitialId = fb_array_pos_InterstitialId + 1;
            } else {
                fb_array_pos_InterstitialId = 0;
                fb_fail_array_id_InterstitialId = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!fb_fail_array_id_InterstitialId) {
            loading_check = true;
            if (remoteConfigModel.getInterAdsType().equalsIgnoreCase("Facebook")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                    Admob_InterstitialAd(context);
                }  else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomInterstitial(context);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                    Adx_InterstitialAd(context);
                }
            } else {
                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                    showCustomInterstitial(context);
                }
            }
            return;
        }

        fb_interstitialAd = null;
        fb_interstitialAd = new com.facebook.ads.InterstitialAd(context, Ai_Preference.getFb_interstitialAd_id());

        InterstitialAdListener interstitialAdListener = new InterstitialAdListener() {
            @Override
            public void onInterstitialDisplayed(Ad ad) {
                MyApp.interstitial_show = true;
                Log.d("Interstitialad12", "fb Interstitial ad displayed.");
            }

            @Override
            public void onInterstitialDismissed(Ad ad) {
                deliverOnFinishAds(true);
                Log.d("Interstitialad12", "fb Interstitial ad dismissed.");
            }


            @Override
            public void onError(Ad ad, com.facebook.ads.AdError adError) {
                Log.d("Interstitialad12", "fb Interstitial ad is onError = " + adError.getErrorMessage());

                Fb_InterstitialAd(context);
            }

            @Override
            public void onAdLoaded(Ad ad) {
                Log.d("Interstitialad12", "fb Interstitial ad is loaded and ready to be displayed!");
                fb_array_pos_InterstitialId = 0;
                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                    fb_interstitialAd.show();
                }
            }

            @Override
            public void onAdClicked(Ad ad) {
                Log.d("Interstitialad12", "fb Interstitial ad clicked!");
            }

            @Override
            public void onLoggingImpression(Ad ad) {
                Log.d("Interstitialad12", "fb Interstitial ad impression logged!");
            }
        };

        fb_interstitialAd.loadAd(
                fb_interstitialAd.buildLoadAdConfig()
                        .withAdListener(interstitialAdListener)
                        .build());

    }

    public static void Fb_Show_Ads(Activity context) {
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        if (remoteConfigModel == null) return;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
            Fb_InterstitialAd(context);
            return;
        }

        if (fb_interstitialAd != null && fb_interstitialAd.isAdLoaded()) {
            fb_interstitialAd.show();
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
            if (Admob_mInterstitialAd != null) {
                Admob_mInterstitialAd.show(context);
            } else {
                showCustomInterstitial(context);
            }
        } else {
            showCustomInterstitial(context);
        }

        Log.d("InterstitialAds23423", "showads 4");
        Fb_InterstitialAd(context);
    }

    public static void showCustomInterstitial(Activity source_class) {

        if (isActivityDead(source_class)) {
            deliverOnFinishAds(false);
            return;
        }

        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }

        if (handleCustomAdsTypeRouting(source_class)) {
            return;
        }

        CustomAdsConfig interAds = remoteConfigModel != null ? remoteConfigModel.getCustomAdsConfig() : null;
        if (interAds == null || interAds.getNativeImageLarge() == null || interAds.getNativeImageLarge().isEmpty()) {
            deliverOnFinishAds(false);
            return;
        }

        int totalAds = interAds.getNativeImageLarge().size();
        int i1 = MyApp.adIndex % totalAds;
        MyApp.adIndex++;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Preload")) {
            if (!remoteConfigModel.isInterShow()) {
                deliverOnFinishAds(true);
                return;
            }

            if (remoteConfigModel.getCustomAdsType() != null
                    && remoteConfigModel.getCustomAdsType().equalsIgnoreCase("Redirect")) {
                finishWithCustomRedirect(source_class);
                return;
            }

            if (UtilsClass.isCustomAdsType("Open")) {
                showCustomAdsTypeOpen(source_class);
                return;
            }

            if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                Premium_Utils.DismissFullScreenDialog();
            }

            final Dialog dialog = new Dialog(source_class, R.style.transparent_dialog);
            dialog.setContentView(R.layout.custom_interstitial);
            AdFontUtils.applyRajdhani(dialog.findViewById(android.R.id.content));
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));

            MyApp.interstitial_show = true;

            Glide.with(source_class).load(interAds.getNativeImageLarge().get(i1)).into((ImageView) dialog.findViewById(R.id.img_logo));
            Glide.with(source_class).load(interAds.getRoundImage().get(i1)).into((ImageView) dialog.findViewById(R.id.img_icon));

            TextView tv_label = dialog.findViewById(R.id.tv_label);
            TextView btn_install = dialog.findViewById(R.id.btn_install);

            int[] colors = {
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())
            };

            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(source_class));
            btn_install.setBackground(gd);
            btn_install.setText(interAds.getButtonText().get(i1));
            btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            tv_label.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            tv_label.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((TextView) dialog.findViewById(R.id.txt_main_title)).setText(interAds.getMainHeadline().get(i1));
            ((TextView) dialog.findViewById(R.id.txt_title)).setText(interAds.getHeadline().get(i1));
            ((TextView) dialog.findViewById(R.id.txt_description)).setText(interAds.getDescription().get(i1));

            dialog.findViewById(R.id.img_close).setOnClickListener(v -> {
                dialog.dismiss();
                deliverOnFinishAds(false);
            });

            dialog.findViewById(R.id.btn_install).setOnClickListener(v ->
                    CustomTabLinkOpen.openLink(source_class,
                            UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink()),
                            "inter_click"));

            dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss();
                    deliverOnFinishAds(false);
                }
                return true;
            });

            dialog.show();

        } else {
            final Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (isActivityDead(source_class)) {
                    deliverOnFinishAds(false);
                    return;
                }

                if (!remoteConfigModel.isInterShow()) {
                    if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                        Premium_Utils.DismissFullScreenDialog();
                    }
                    deliverOnFinishAds(false);
                    return;
                }

                if (remoteConfigModel.getCustomAdsType() != null
                        && remoteConfigModel.getCustomAdsType().equalsIgnoreCase("Redirect")) {
                    finishWithCustomRedirect(source_class);
                    return;
                }

                if (UtilsClass.isCustomAdsType("Open")) {
                    showCustomAdsTypeOpen(source_class);
                    return;
                }

                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                }

                final Dialog dialog = new Dialog(source_class, R.style.transparent_dialog);
                dialog.setContentView(R.layout.custom_interstitial);
            AdFontUtils.applyRajdhani(dialog.findViewById(android.R.id.content));
                dialog.setCancelable(false);
                dialog.setCanceledOnTouchOutside(false);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));

                MyApp.interstitial_show = true;

                Glide.with(source_class).load(interAds.getNativeImageLarge().get(i1)).into((ImageView) dialog.findViewById(R.id.img_logo));
                Glide.with(source_class).load(interAds.getRoundImage().get(i1)).into((ImageView) dialog.findViewById(R.id.img_icon));

                TextView tv_label = dialog.findViewById(R.id.tv_label);
                TextView btn_install = dialog.findViewById(R.id.btn_install);

                int[] colors = {
                        Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),
                        Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())
                };

                GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(source_class));
                btn_install.setBackground(gd);
                btn_install.setText(interAds.getButtonText().get(i1));
                btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

                tv_label.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
                tv_label.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

                ((TextView) dialog.findViewById(R.id.txt_main_title)).setText(interAds.getMainHeadline().get(i1));
                ((TextView) dialog.findViewById(R.id.txt_title)).setText(interAds.getHeadline().get(i1));
                ((TextView) dialog.findViewById(R.id.txt_description)).setText(interAds.getDescription().get(i1));

                dialog.findViewById(R.id.img_close).setOnClickListener(v -> {
                    dialog.dismiss();
                    deliverOnFinishAds(false);
                });

                dialog.findViewById(R.id.btn_install).setOnClickListener(v ->
                        CustomTabLinkOpen.openLink(source_class,
                                UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink()),
                                "inter_click"));

                dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
                    if (keyCode == KeyEvent.KEYCODE_BACK) {
                        dialog.dismiss();
                        deliverOnFinishAds(false);
                    }
                    return true;
                });

                dialog.show();

            }, 1000);
        }
    }

    public static void showCustomInterstitial1(Activity source_class) {

        if (isActivityDead(source_class)) {
            deliverOnFinishAds(false);
            return;
        }

        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }

        if (handleCustomAdsTypeRouting(source_class)) {
            return;
        }

        CustomAdsConfig interAds = remoteConfigModel != null ? remoteConfigModel.getCustomAdsConfig() : null;
        if (interAds == null || interAds.getNativeImageLarge() == null || interAds.getNativeImageLarge().isEmpty()) {
            deliverOnFinishAds(false);
            return;
        }

        int totalAds = interAds.getNativeImageLarge().size();
        int i1 = MyApp.adIndex % totalAds;
        MyApp.adIndex++;

        if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Preload")) {
            if (!remoteConfigModel.isInterShow()) {
                deliverOnFinishAds(true);
                return;
            }

            if (remoteConfigModel.getCustomAdsType() != null
                    && remoteConfigModel.getCustomAdsType().equalsIgnoreCase("Redirect")) {
                finishWithCustomRedirect(source_class);
                return;
            }

            if (UtilsClass.isCustomAdsType("Open")) {
                showCustomAdsTypeOpen(source_class);
                return;
            }

            if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                Premium_Utils.DismissFullScreenDialog();
            }

            final Dialog dialog = new Dialog(source_class, R.style.transparent_dialog);
            dialog.setContentView(R.layout.custom_interstitial);
            AdFontUtils.applyRajdhani(dialog.findViewById(android.R.id.content));
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));

            Glide.with(source_class).load(interAds.getNativeImageLarge().get(i1)).into((ImageView) dialog.findViewById(R.id.img_logo));
            Glide.with(source_class).load(interAds.getRoundImage().get(i1)).into((ImageView) dialog.findViewById(R.id.img_icon));

            TextView tv_label = dialog.findViewById(R.id.tv_label);
            TextView btn_install = dialog.findViewById(R.id.btn_install);

            int[] colors = {
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())
            };

            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(source_class));
            btn_install.setBackground(gd);
            btn_install.setText(interAds.getButtonText().get(i1));
            btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));


            tv_label.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            tv_label.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((TextView) dialog.findViewById(R.id.txt_main_title)).setText(interAds.getMainHeadline().get(i1));
            ((TextView) dialog.findViewById(R.id.txt_title)).setText(interAds.getHeadline().get(i1));
            ((TextView) dialog.findViewById(R.id.txt_description)).setText(interAds.getDescription().get(i1));

            dialog.findViewById(R.id.img_close).setOnClickListener(v -> {
                dialog.dismiss();
                deliverOnFinishAds(false);
            });

            dialog.findViewById(R.id.btn_install).setOnClickListener(v ->
                    CustomTabLinkOpen.openLink(source_class,
                            UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink()),
                            "inter_click"));

            dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss();
                    deliverOnFinishAds(false);
                }
                return true;
            });

            dialog.show();

        } else {
            final Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (isActivityDead(source_class)) {
                    deliverOnFinishAds(false);
                    return;
                }

                if (!remoteConfigModel.isInterShow()) {
                    deliverOnFinishAds(false);
                    return;
                }

                if (remoteConfigModel.getCustomAdsType() != null
                        && remoteConfigModel.getCustomAdsType().equalsIgnoreCase("Redirect")) {
                    finishWithCustomRedirect(source_class);
                    return;
                }

                if (UtilsClass.isCustomAdsType("Open")) {
                    showCustomAdsTypeOpen(source_class);
                    return;
                }

                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                }

                final Dialog dialog = new Dialog(source_class, R.style.transparent_dialog);
                dialog.setContentView(R.layout.custom_interstitial);
            AdFontUtils.applyRajdhani(dialog.findViewById(android.R.id.content));
                dialog.setCancelable(false);
                dialog.setCanceledOnTouchOutside(false);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));

                Glide.with(source_class).load(interAds.getNativeImageLarge().get(i1)).into((ImageView) dialog.findViewById(R.id.img_logo));
                Glide.with(source_class).load(interAds.getRoundImage().get(i1)).into((ImageView) dialog.findViewById(R.id.img_icon));

                TextView tv_label = dialog.findViewById(R.id.tv_label);
                TextView btn_install = dialog.findViewById(R.id.btn_install);

                int[] colors = {
                        Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),
                        Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())
                };

                GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(source_class));
                btn_install.setBackground(gd);
                btn_install.setText(interAds.getButtonText().get(i1));
                btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

                tv_label.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
                tv_label.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

                ((TextView) dialog.findViewById(R.id.txt_main_title)).setText(interAds.getMainHeadline().get(i1));
                ((TextView) dialog.findViewById(R.id.txt_title)).setText(interAds.getHeadline().get(i1));
                ((TextView) dialog.findViewById(R.id.txt_description)).setText(interAds.getDescription().get(i1));

                dialog.findViewById(R.id.img_close).setOnClickListener(v -> {
                    dialog.dismiss();
                    deliverOnFinishAds(false);
                });

                dialog.findViewById(R.id.btn_install).setOnClickListener(v ->
                        CustomTabLinkOpen.openLink(source_class,
                                UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink()),
                                "inter_click"));

                dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
                    if (keyCode == KeyEvent.KEYCODE_BACK) {
                        dialog.dismiss();
                        deliverOnFinishAds(false);
                    }
                    return true;
                });

                dialog.show();

            }, 1000);
        }
    }

    private static boolean pendingNavigateAfterCustomTab = false;
    private static final Handler customTabHandler = new Handler(Looper.getMainLooper());
    private static Runnable customTabFallbackRunnable;

    /**
     * Custom Redirect interstitial — match AdMob order:
     * show "ad" (Custom Tab) first, navigate/finish only after return.
     * Old order (navigate then tab) caused destination flash + resume App Open blink.
     * Reference SS-072/ff_071 still call showAdIfAvailable2 on custom dialog close (blink);
     * Redirect there also clears interstitial_show immediately after openLink (same bug).
     */
    private static void finishWithCustomRedirect(Activity source_class) {
        Premium_Utils.DismissFullScreenDialog();

        if (isActivityDead(source_class)) {
            pendingNavigateAfterCustomTab = false;
            deliverOnFinishAds(false);
            return;
        }

        String link = "No links available";
        try {
            if (MyApp.ad_preferences != null
                    && MyApp.ad_preferences.getRemoteConfig() != null
                    && MyApp.ad_preferences.getRemoteConfig().getCustomLinks() != null) {
                link = UtilsClass.getRandomRedirectLink(
                        MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getInterRedirectLink());
            }
        } catch (Exception e) {
            Log.e("Ads_Interstitial", "Redirect link resolve failed", e);
        }

        if (link == null || link.isEmpty() || "No links available".equals(link)) {
            pendingNavigateAfterCustomTab = false;
            deliverOnFinishAds(false);
            return;
        }

        pendingNavigateAfterCustomTab = true;
        MyApp.interstitial_show = true;
        MyApp.dontShowAppOpen = true;
        // Keep interFlowActive until navigation completes after tab return.
        interFlowActive = true;

        CustomTabLinkOpen.openLink(source_class, link, "inter_click");

        if (customTabFallbackRunnable != null) {
            customTabHandler.removeCallbacks(customTabFallbackRunnable);
        }
        customTabFallbackRunnable = () -> {
            // Tab failed to background the app (or Chrome missing) — continue navigation.
            if (pendingNavigateAfterCustomTab && MyApp.isAppInForeground()) {
                completePendingCustomTabRedirect();
            }
        };
        customTabHandler.postDelayed(customTabFallbackRunnable, 2000L);
    }

    /**
     * Called when app returns to foreground after Custom Tab Redirect interstitial.
     * @return true if this consumed a pending Redirect (caller must skip resume App Open).
     */
    public static boolean completePendingCustomTabRedirect() {
        if (!pendingNavigateAfterCustomTab) {
            return false;
        }
        pendingNavigateAfterCustomTab = false;
        if (customTabFallbackRunnable != null) {
            customTabHandler.removeCallbacks(customTabFallbackRunnable);
            customTabFallbackRunnable = null;
        }
        MyApp.interstitial_show = false;
        deliverOnFinishAds(false);
        return true;
    }

    /** openLink failed / empty URL while a Redirect interstitial was pending. */
    public static void abortPendingCustomTabRedirect() {
        if (!pendingNavigateAfterCustomTab) {
            return;
        }
        completePendingCustomTabRedirect();
    }

    private static boolean handleCustomAdsTypeRouting(Activity source_class) {
        if (remoteConfigModel == null || isActivityDead(source_class)) {
            return false;
        }

        String customAdsType = remoteConfigModel.getCustomAdsType();
        if (customAdsType == null) {
            return false;
        }

        if (customAdsType.equalsIgnoreCase("Redirect")) {
            finishWithCustomRedirect(source_class);
            return true;
        }

        if (customAdsType.equalsIgnoreCase("Open")) {
            showCustomAdsTypeOpen(source_class);
            return true;
        }

        return false;
    }

    private static void showCustomAdsTypeOpen(Activity source_class) {
        Premium_Utils.DismissFullScreenDialog();
        MyApp.interstitial_show = true;

        MyApp app = MyApp.getInstance();
        if (app == null || isActivityDead(source_class)) {
            deliverOnFinishAds(false);
            return;
        }

        app.getAppOpenAdManager().showForCustomAdsType(source_class, shown -> {
            deliverOnFinishAds(shown);
        });
    }


    /**
     * Count one forward AdsClick without showing an interstitial.
     * Used by game Play Again — counter carries to the next startSpecialActivity / showAds_full.
     * If already at threshold, leave it so the next real navigation can show the ad.
     */
    public static void countAdsClickOnly() {
        if (MyApp.ad_preferences == null) return;
        RemoteConfigModel rc = MyApp.ad_preferences.getRemoteConfig();
        if (rc == null || !isAdShow) return;
        int threshold = UtilsClass.parseClickCount(rc.getAdsClick(), 0);
        if (threshold <= 0) return;
        if (adsclick < threshold) {
            adsclick++;
        }
    }

    public interface OnFinishAds {
        void onFinishAds(boolean b);

    }

}
