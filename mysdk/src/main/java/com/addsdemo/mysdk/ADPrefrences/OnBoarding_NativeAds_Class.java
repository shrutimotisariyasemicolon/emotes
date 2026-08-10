package com.addsdemo.mysdk.ADPrefrences;


import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.CustomAdsConfig;
import com.addsdemo.mysdk.model.RemoteConfigModel;
import com.addsdemo.mysdk.utils.AdFontUtils;
import com.addsdemo.mysdk.utils.CustomTabLinkOpen;
import com.addsdemo.mysdk.utils.UtilsClass;
import com.bumptech.glide.Glide;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.AdOptionsView;
import com.facebook.ads.MediaView;
import com.facebook.ads.NativeAdLayout;
import com.facebook.ads.NativeAdListener;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MediaContent;
import com.google.android.gms.ads.VideoController;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class OnBoarding_NativeAds_Class {

    public static Context contexts;
    public static int native_by_page = 1;
    public static com.facebook.ads.NativeAd fb_native_adpater;
    public static NativeAdListener nativeAdListener;
    public static NativeAdLayout nativeAdLayout;
    public static boolean loading_check = true;
    public static String adviewnative = "";
    public static NativeAd admobnativeAd;
    public static String ads_type_show = "small";

    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

    private static NativeAd getCachedNativeForPreload() {
        if (admobnativeAd != null) return admobnativeAd;
        try {
            return NativeAds_Class.admobnativeAd;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getAdmobNativeIdForPlacementIndex(int placementIndex) {
        try {
            if (MyApp.ad_preferences == null || MyApp.ad_preferences.getRemoteConfig() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds() == null) return "";
            List<String> ids = MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds();
            if (ids.isEmpty()) return "";

            int safeIndex = placementIndex;
            if (safeIndex < 0) safeIndex = 0;
            if (safeIndex >= ids.size()) safeIndex = 0;
            return ids.get(safeIndex);
        } catch (Exception e) {
            return "";
        }
    }

    private static String getAdxNativeIdForPlacementIndex(int placementIndex) {
        try {
            if (MyApp.ad_preferences == null || MyApp.ad_preferences.getRemoteConfig() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds() == null) return "";
            List<String> ids = MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds();
            if (ids.isEmpty()) return "";

            int safeIndex = placementIndex;
            if (safeIndex < 0) safeIndex = 0;
            if (safeIndex >= ids.size()) safeIndex = 0;
            return ids.get(safeIndex);
        } catch (Exception e) {
            return "";
        }
    }

    public static void NativeFull_Show(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, String ads_type, int nativePlacementIndex) {
        if (remoteConfigModel != null) {
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                Ai_Preference.setAdmob_native_id(getAdmobNativeIdForPlacementIndex(nativePlacementIndex));
            } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
                Ai_Preference.setAdx_native_id(getAdxNativeIdForPlacementIndex(nativePlacementIndex));
            }
        }
        NativeFull_Show(context, linearLayout, lnr_view, ads_type);
    }

    public static void NativeFull_Show(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, String ads_type) {
        ads_type_show = ads_type;
        contexts = context;
        array_pos = 0;
        if (!MyApp.isAdShow || Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }

        // "full" is a dedicated onboarding full-screen native.
        // It must use onboarding-specific layouts (not regular large/medium templates).
        if (ads_type_show != null && (ads_type_show.equalsIgnoreCase("full") || ads_type_show.equalsIgnoreCase("fullscreen"))) {
            Full_Onboarding_Show(context, linearLayout, lnr_view);
            return;
        }

        // Always attempt to show onboarding native when called.
        // The previous native_by_page gating caused the first onboarding page to randomly skip native loading
        // depending on call order, harming UX and making behavior unpredictable.
        native_by_page = 1;
        OnBoarding_NativeAds_Class.array_pos = 0;
        OnBoarding_NativeAds_Class.adx_array_pos = 0;
        OnBoarding_NativeAds_Class.fb_array_pos_native_Id = 0;
        if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
            Big_FB_Show(context, linearLayout, lnr_view);
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
            Big_Admob_Show(context, linearLayout, lnr_view);
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Custom")) {
            showCustomBigNative(context, linearLayout, lnr_view);
        } else {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
        }
    }

    private static void Full_Onboarding_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
        // For onboarding full native we intentionally render using the onboarding templates:
        // - Admob/Adx: admob_onboarding_native_big
        // - Facebook: fb_onboarding_native_large
        // - Custom: custom_onboarding_native_big
        if (!MyApp.isAdShow || Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }

        if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
            Full_FB_Show(context, linearLayout, lnr_view);
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
            Full_Admob_Show(context, linearLayout, lnr_view);
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Custom")) {
            showCustomBigNative(context, linearLayout, lnr_view);
        } else {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
        }
    }

    private static void Full_FB_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            FB_NativeAd(context, linearLayout, lnr_view);
            return;
        }

        if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
            linearLayout.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(context);
            LinearLayout adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);

            linearLayout.addView(adView);
            fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
            if (admobnativeAd != null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

                // CRITICAL FIX
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                );
                adView.setLayoutParams(params);

                lnr_view.setVisibility(View.GONE);
                linearLayout.setVisibility(View.VISIBLE);
                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                linearLayout.removeAllViews();
                linearLayout.addView(adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view);
        }
        FB_NativeAd(context, linearLayout, lnr_view);
    }

    private static void Full_Admob_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            if (loading_check) {
                loading_check = false;
                if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                    AdmobNativeFull(context, linearLayout, lnr_view);
                } else {
                    AdxNativeFull(context, linearLayout, lnr_view);
                }
            }
            return;
        }

        NativeAd cached = getCachedNativeForPreload();
        if (cached != null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

            // CRITICAL FIX
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
            );
            adView.setLayoutParams(params);

            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.VISIBLE);
            populateUnifiedNativeAdView_full(cached, adView, false);
            linearLayout.removeAllViews();
            linearLayout.addView(adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
                linearLayout.removeAllViews();
                LayoutInflater inflater = LayoutInflater.from(context);
                LinearLayout adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);

                linearLayout.addView(adView);
                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view);
        }

        if (loading_check) {
            loading_check = false;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                AdmobNativeFull(context, linearLayout, lnr_view);
            } else {
                AdxNativeFull(context, linearLayout, lnr_view);
            }
        }
    }

    private static void Big_YAN_Show(Context context, LinearLayout linearLayout, LinearLayout lnr_view) {
        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            YAN_NativeAd(context, linearLayout, lnr_view);
            return;
        }
        if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
            if (admobnativeAd != null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

                // CRITICAL FIX
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                );
                adView.setLayoutParams(params);

                lnr_view.setVisibility(View.GONE);
                linearLayout.setVisibility(View.VISIBLE);
                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                linearLayout.removeAllViews();
                linearLayout.addView(adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }

        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
                Log.d("NativeFull_Show", "fb loaded ");
                linearLayout.removeAllViews();
                LayoutInflater inflater = LayoutInflater.from(context);
                LinearLayout adView;

                adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);

                linearLayout.addView(adView);
                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view);
        }
        YAN_NativeAd(context, linearLayout, lnr_view);
    }

    public static void ShowDirectCustom(Context context, LinearLayout linearLayout, LinearLayout lnr_view) {
        showCustomBigNative(context, linearLayout, lnr_view);
    }

    public static void Big_FB_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            FB_NativeAd(context, linearLayout, lnr_view);
            return;
        }
        if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
            Log.d("NativeFull_Show", "fb loaded ");
            linearLayout.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(context);
            LinearLayout adView;

            adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);

            linearLayout.addView(adView);
            fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
            if (admobnativeAd != null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

                // CRITICAL FIX
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                );
                adView.setLayoutParams(params);

                lnr_view.setVisibility(View.GONE);
                linearLayout.setVisibility(View.VISIBLE);
                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                linearLayout.removeAllViews();
                linearLayout.addView(adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }

        } else {
            ShowDirectCustom(context, linearLayout, lnr_view);
        }
        FB_NativeAd(context, linearLayout, lnr_view);

    }

    public static void Big_Admob_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            if (loading_check) {
                loading_check = false;
                if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                    AdmobNativeFull(context, linearLayout, lnr_view);
                } else {
                    AdxNativeFull(context, linearLayout, lnr_view);
                }
            }
            return;
        }

        NativeAd cached = getCachedNativeForPreload();
        if (cached != null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

            // CRITICAL FIX
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
            );
            adView.setLayoutParams(params);

            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.VISIBLE);
            populateUnifiedNativeAdView_full(cached, adView, false);
            linearLayout.removeAllViews();
            linearLayout.addView(adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
                LayoutInflater inflater = LayoutInflater.from(context);
                linearLayout.removeAllViews();
                LinearLayout adView;
                adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
                linearLayout.addView(adView);
                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view);
        }
        if (loading_check) {
            loading_check = false;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                AdmobNativeFull(context, linearLayout, lnr_view);
            } else {
                AdxNativeFull(context, linearLayout, lnr_view);
            }
        }
    }

    public static boolean YAN_fail_array_id_native_Id = false;
    public static int YAN_array_pos_native_Id = 0;

    public static void YAN_NativeAd(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

//        try {
//            if (remoteConfigModel.getYandexAdIds().getNativeAdIds() != null && remoteConfigModel.getYandexAdIds().getNativeAdIds().size() != 0 && remoteConfigModel.getYandexAdIds().getNativeAdIds().size() != YAN_array_pos_native_Id) {
//                YAN_fail_array_id_native_Id = true;
//                Ai_Preference.setYan_native_id(remoteConfigModel.getYandexAdIds().getNativeAdIds().get(YAN_array_pos_native_Id));
//                YAN_array_pos_native_Id = YAN_array_pos_native_Id + 1;
//            } else {
//                YAN_array_pos_native_Id = 0;
//                YAN_fail_array_id_native_Id = false;
//            }
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        if (!YAN_fail_array_id_native_Id) {
//            loading_check = true;
//            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Yandex")) {
//                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") ) {
//                    AdmobNativeFull(context, linearLayout, lnr_view);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//                    FB_NativeAd(context, linearLayout, lnr_view);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//                    showCustomBigNative(context, linearLayout, lnr_view);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
//                    AdxNativeFull(context, linearLayout, lnr_view);
//                }
//            } else {
//                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                    if (loading_check) {
//                        loading_check = false;
//                        showCustomBigNative(context, linearLayout, lnr_view);
//                    }
//                }
//            }
//            return;
//        }

    }

    public static boolean fb_fail_array_id_native_Id = false;
    public static int fb_array_pos_native_Id = 0;

    public static void FB_NativeAd(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

//        FacebookNativeIdsRandomId();
        try {
            if (remoteConfigModel.getFacebookIds().getNativeAdIds() != null && remoteConfigModel.getFacebookIds().getNativeAdIds().size() != 0 && remoteConfigModel.getFacebookIds().getNativeAdIds().size() != fb_array_pos_native_Id) {
                fb_fail_array_id_native_Id = true;
                Ai_Preference.setFb_native_id(remoteConfigModel.getFacebookIds().getNativeAdIds().get(fb_array_pos_native_Id));
                fb_array_pos_native_Id = fb_array_pos_native_Id + 1;
            } else {
                fb_array_pos_native_Id = 0;
                fb_fail_array_id_native_Id = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!fb_fail_array_id_native_Id) {
            loading_check = true;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") ) {
                    AdmobNativeFull(context, linearLayout, lnr_view);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
                    YAN_NativeAd(context, linearLayout, lnr_view);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomBigNative(context, linearLayout, lnr_view);
                }else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                    AdxNativeFull(context, linearLayout, lnr_view);
                }
            } else {
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (loading_check) {
                        loading_check = false;
                        showCustomBigNative(context, linearLayout, lnr_view);
                    }
                }
            }
            return;
        }

        fb_native_adpater = new com.facebook.ads.NativeAd(context, Ai_Preference.getFb_native_id());
        nativeAdListener = new NativeAdListener() {
            @Override
            public void onMediaDownloaded(Ad ad) {

            }

            @Override
            public void onError(Ad ad, AdError adError) {
                Log.d("NativeFull_Show", "fb error = " + adError.getErrorMessage());

                loading_check = true;
                FB_NativeAd(context, linearLayout, lnr_view);
            }

            @Override
            public void onAdLoaded(Ad ad) {
                Log.d("NativeFull_Show", "fb load ad= ");

                fb_array_pos_native_Id = 0;

                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
                        Log.d("NativeFull_Show", "fb loaded ");
                        linearLayout.removeAllViews();
                        LayoutInflater inflater = LayoutInflater.from(context);
                        LinearLayout adView;
                        adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
                        linearLayout.addView(adView);
                        fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);

                        Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
                    }
                }
            }

            @Override
            public void onAdClicked(Ad ad) {
            }

            @Override
            public void onLoggingImpression(Ad ad) {

            }
        };

        if (!fb_native_adpater.isAdLoaded()) {
            Log.d("NativeFull_Show", "fb  Loadding..");
            fb_native_adpater.loadAd(fb_native_adpater.buildLoadAdConfig()
                    .withAdListener(nativeAdListener)
                    .build());
        }
    }

    public static void fb_inflateAd_full(Context context, com.facebook.ads.NativeAd nativeAd, LinearLayout adViewContainer, LinearLayout load, LinearLayout adView) {
        load.setVisibility(View.GONE);
        adViewContainer.setVisibility(View.VISIBLE);
        nativeAd.unregisterView();

        LinearLayout adChoicesContainer = adView.findViewById(R.id.ad_choices_container);
        AdOptionsView adOptionsView = new AdOptionsView(context, nativeAd, nativeAdLayout);
        adChoicesContainer.removeAllViews();
        adChoicesContainer.addView(adOptionsView, 0);

        MediaView nativeAdIcon = adView.findViewById(R.id.native_ad_icon);
        TextView nativeAdTitle = adView.findViewById(R.id.native_ad_title);
        MediaView nativeAdMedia = adView.findViewById(R.id.native_ad_media);
        TextView nativeAdSocialContext = adView.findViewById(R.id.native_ad_social_context);
        TextView nativeAdBody = adView.findViewById(R.id.native_ad_body);
        TextView sponsoredLabel = adView.findViewById(R.id.native_ad_sponsored_label);
        TextView nativeAdCallToAction = adView.findViewById(R.id.native_ad_call_to_action);

        try {
            assert remoteConfigModel != null;

            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};

            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(context));
            nativeAdCallToAction.setBackground(gd);
            nativeAdCallToAction.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));


//            ((TextView) adView.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativecolor().getNative_btn_color())));
//            ((TextView) adView.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativecolor().getNative_btn_text_color()));

            ((LinearLayout) adView.findViewById(R.id.ln_main_view)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));;
            nativeAdTitle.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            sponsoredLabel.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            nativeAdSocialContext.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            nativeAdBody.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));


        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        nativeAdTitle.setText(nativeAd.getAdvertiserName());
        nativeAdBody.setText(nativeAd.getAdBodyText());
        nativeAdSocialContext.setText(nativeAd.getAdSocialContext());
        nativeAdCallToAction.setVisibility(nativeAd.hasCallToAction() ? View.VISIBLE : View.INVISIBLE);
        nativeAdCallToAction.setText(nativeAd.getAdCallToAction());
        sponsoredLabel.setText(nativeAd.getSponsoredTranslation());

        List<View> clickableViews = new ArrayList<>();
        clickableViews.add(nativeAdTitle);
        clickableViews.add(nativeAdCallToAction);

        AdFontUtils.applyRajdhani(adView);
        nativeAd.registerViewForInteraction(adView, nativeAdMedia, nativeAdIcon, clickableViews);
    }

    public static boolean fail_array_id = false;
    public static int array_pos = 0;

    public static boolean adx_fail_array_id = false;
    public static int adx_array_pos = 0;

    public static void AdmobNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

        adviewnative = "";
        adviewnative = Ai_Preference.getAdmob_native_id();
        if (adviewnative == null || adviewnative.isEmpty()) {
            adviewnative = getAdmobNativeIdForPlacementIndex(0);
            Ai_Preference.setAdmob_native_id(adviewnative);
        }
        if (adviewnative == null || adviewnative.isEmpty()) {
            loading_check = true;
            if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                FB_NativeAd(context, linearLayout, lnr_view);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                showCustomBigNative(context, linearLayout, lnr_view);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                AdxNativeFull(context, linearLayout, lnr_view);
            }
            return;
        }

        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative)
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(NativeAd nativeAd) {
                        loading_check = true;
                        if (admobnativeAd != null) {
                            admobnativeAd = null;
                        }
                        admobnativeAd = nativeAd;
                        array_pos = 0;

                        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                            if (admobnativeAd != null) {
                                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

                                // CRITICAL FIX: Force the adView to have MATCH_PARENT for both dimensions
                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.MATCH_PARENT
                                );
                                adView.setLayoutParams(params);

                                lnr_view.setVisibility(View.GONE);
                                linearLayout.setVisibility(View.VISIBLE);
                                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);

                                linearLayout.removeAllViews();
                                linearLayout.addView(adView);
                                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
                            }
                        }
                    }
                });

        AdLoader adLoader = builder.withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        Log.e("NativeFull_Show", "admob Native ad failed to load: " + adError.getMessage());
                        if (admobnativeAd != null) {
                            admobnativeAd = null;
                        }
                        loading_check = true;
                        Ai_Preference.setAdmob_native_id(getAdmobNativeIdForPlacementIndex(0));
                        AdmobNativeFull(context, linearLayout, lnr_view);
                    }

                    @Override
                    public void onAdClicked() {
                    }
                })
                .build();

        Log.e("NativeFull_Show", "admob Native ad to loading: ");
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void AdxNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {

        adviewnative = "";
        adviewnative = Ai_Preference.getAdx_native_id();
        if (adviewnative == null || adviewnative.isEmpty()) {
            adviewnative = getAdxNativeIdForPlacementIndex(0);
            Ai_Preference.setAdx_native_id(adviewnative);
        }
        if (adviewnative == null || adviewnative.isEmpty()) {
            loading_check = true;
            if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                FB_NativeAd(context, linearLayout, lnr_view);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                showCustomBigNative(context, linearLayout, lnr_view);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                AdmobNativeFull(context, linearLayout, lnr_view);
            }
            return;
        }

        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative)
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(NativeAd nativeAd) {
                        loading_check = true;
                        if (admobnativeAd != null) {
                            admobnativeAd = null;
                        }
                        admobnativeAd = nativeAd;
                        adx_array_pos = 0;

                        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                            if (admobnativeAd != null) {
                                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);

                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.MATCH_PARENT
                                );
                                adView.setLayoutParams(params);

                                lnr_view.setVisibility(View.GONE);
                                linearLayout.setVisibility(View.VISIBLE);
                                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);

                                linearLayout.removeAllViews();
                                linearLayout.addView(adView);
                                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
                            }
                        }
                    }
                });

        AdLoader adLoader = builder.withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        Log.e("NativeFull_Show", "admob Native ad failed to load: " + adError.getMessage());
                        if (admobnativeAd != null) {
                            admobnativeAd = null;
                        }
                        loading_check = true;
                        Ai_Preference.setAdx_native_id(getAdxNativeIdForPlacementIndex(0));
                        AdxNativeFull(context, linearLayout, lnr_view);
                    }

                    @Override
                    public void onAdClicked() {
                    }
                })
                .build();

        Log.e("NativeFull_Show", "admob Native ad to loading: ");
        adLoader.loadAd(new AdRequest.Builder().build());
    }

// COMPLETE UPDATED populateUnifiedNativeAdView_full method
// Replace your existing method with this

    public static void populateUnifiedNativeAdView_full(NativeAd nativeAd, NativeAdView adView, boolean flag) {

        com.google.android.gms.ads.nativead.MediaView mediaView = adView.findViewById(R.id.ad_media);

        adView.setMediaView(mediaView);
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());

        try {
            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};

            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(adView.getContext()));

            ((TextView) adView.getCallToActionView()).setBackground(gd);
            ((TextView) adView.getCallToActionView()).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((TextView) adView.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            ((TextView) adView.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((LinearLayout) adView.findViewById(R.id.ln_main_view)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));
            ((TextView) adView.getHeadlineView()).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) Objects.requireNonNull(adView.getBodyView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) Objects.requireNonNull(adView.getPriceView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) Objects.requireNonNull(adView.getStoreView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));

        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.INVISIBLE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((TextView) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getPrice() == null) {
            adView.getPriceView().setVisibility(View.GONE);
        } else {
            adView.getPriceView().setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }

        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.INVISIBLE);
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

        if (nativeAd.getStarRating() == null) {
            adView.getStarRatingView().setVisibility(View.GONE);
        } else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(flag ? View.GONE : View.VISIBLE);
        }

        if (nativeAd.getAdvertiser() == null) {
            adView.getAdvertiserView().setVisibility(View.GONE);
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(flag ? View.GONE : View.VISIBLE);
        }

        adView.setNativeAd(nativeAd);
        AdFontUtils.applyRajdhani(adView);

        // ========== CRITICAL FIX: Force MediaView to FIT_CENTER and prevent auto-zooming ==========
        MediaContent mediaContent = nativeAd.getMediaContent();

        // FORCE FIT_CENTER for both video and image
        mediaView.setImageScaleType(ImageView.ScaleType.FIT_CENTER);

        // Set background to match your ad background
        try {
            int bgColor = Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor());
            mediaView.setBackgroundColor(bgColor);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (mediaContent != null && mediaContent.hasVideoContent()) {
            // For video content
            mediaContent.getVideoController().setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
                @Override
                public void onVideoEnd() {
                    super.onVideoEnd();
                }
            });
        }

        // FORCE FIXED SIZE - Prevent MediaView from resizing
        mediaView.post(new Runnable() {
            @Override
            public void run() {
                // Lock the MediaView dimensions
                android.view.ViewGroup.LayoutParams params = mediaView.getLayoutParams();
                if (params != null) {
                    // Keep current dimensions fixed
                    params.width = mediaView.getWidth();
                    params.height = mediaView.getHeight();
                    mediaView.setLayoutParams(params);
                }

                // Force FIT_CENTER again after layout
                mediaView.setImageScaleType(ImageView.ScaleType.FIT_CENTER);
            }
        });
    }

    public static void showCustomBigNative(final Context activity, final LinearLayout linearLayout, final LinearLayout lnr_view) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (!remoteConfigModel.isNativeShow()) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }
        lnr_view.setVisibility(View.GONE);
        linearLayout.setVisibility(View.VISIBLE);

        View view;
        view = LayoutInflater.from(activity).inflate(R.layout.custom_onboarding_native_big, null, false);
        AdFontUtils.applyRajdhani(view);

        TextView btn_install_bottom = view.findViewById(R.id.btn_install);

        try {
            assert remoteConfigModel != null;


            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};

            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(activity));

            btn_install_bottom.setBackground(gd);
            btn_install_bottom.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((TextView) view.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            ((TextView) view.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((LinearLayout) view.findViewById(R.id.ln_mainview)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));

            ((TextView) view.findViewById(R.id.tv_appname)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) view.findViewById(R.id.tv_desc)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));

        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        Random r = new Random();

        CustomAdsConfig nativeAds = remoteConfigModel.getCustomAdsConfig();
        int i1 = r.nextInt(nativeAds.getNativeImageLarge().size());
        Glide.with(activity).load(nativeAds.getNativeImageLarge().get(i1)).into((ImageView) view.findViewById(R.id.img_banner));


        Glide.with(activity).load(nativeAds.getRoundImage().get(i1)).into((ImageView) view.findViewById(R.id.img_logo));

        ((TextView) view.findViewById(R.id.tv_appname)).setText(nativeAds.getHeadline().get(i1));
        ((TextView) view.findViewById(R.id.tv_desc)).setText(nativeAds.getDescription().get(i1));

        ((LinearLayout) view.findViewById(R.id.ln_mainview)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click");
            }
        });

        view.findViewById(R.id.btn_install).setOnClickListener(v -> CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click"));
        if (linearLayout != null) {
            linearLayout.removeAllViews();
        }
        linearLayout.addView(view);

    }

}//package com.addsdemo.mysdk.ADPrefrences;
//
//
//import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
////import static com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial.adFlowModel;
//
//import android.content.Context;
//import android.content.res.ColorStateList;
//import android.graphics.Color;
//import android.graphics.drawable.GradientDrawable;
//import android.util.Log;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.RatingBar;
//import android.widget.TextView;
//
//import com.addsdemo.mysdk.R;
//import com.addsdemo.mysdk.model.CustomAdsConfig;
//import com.addsdemo.mysdk.model.RemoteConfigModel;
//import com.addsdemo.mysdk.utils.CustomTabLinkOpen;
//import com.addsdemo.mysdk.utils.UtilsClass;
//import com.bumptech.glide.Glide;
//import com.facebook.ads.Ad;
//import com.facebook.ads.AdError;
//import com.facebook.ads.AdOptionsView;
//import com.facebook.ads.MediaView;
//import com.facebook.ads.NativeAdLayout;
//import com.facebook.ads.NativeAdListener;
//import com.google.android.gms.ads.AdListener;
//import com.google.android.gms.ads.AdLoader;
//import com.google.android.gms.ads.AdRequest;
//import com.google.android.gms.ads.LoadAdError;
//import com.google.android.gms.ads.MediaContent;
//import com.google.android.gms.ads.VideoController;
//import com.google.android.gms.ads.nativead.NativeAd;
//import com.google.android.gms.ads.nativead.NativeAdView;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Objects;
//import java.util.Random;
//
//public class OnBoarding_NativeAds_Class {
//
//    public static Context contexts;
//    public static int native_by_page = 1;
//    public static com.facebook.ads.NativeAd fb_native_adpater;
//    public static NativeAdListener nativeAdListener;
//    public static NativeAdLayout nativeAdLayout;
//    public static boolean loading_check = true;
//    public static String adviewnative = "";
//    public static NativeAd admobnativeAd;
//    public static String ads_type_show = "small";
//
//
//
//    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
//
//    public static void NativeFull_Show(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, String ads_type) {
//        ads_type_show = ads_type;
//        contexts = context;
//        array_pos = 0;
//        if (!isAdShow || Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
//            lnr_view.setVisibility(View.GONE);
//            linearLayout.setVisibility(View.GONE);
//            return;
//        }
//
//        if (native_by_page == Integer.parseInt(remoteConfigModel.getNativeByPage())) {
//            native_by_page = 1;
//            OnBoarding_NativeAds_Class.array_pos = 0;
//            OnBoarding_NativeAds_Class.adx_array_pos = 0;
//            OnBoarding_NativeAds_Class.YAN_array_pos_native_Id = 0;
//            OnBoarding_NativeAds_Class.fb_array_pos_native_Id = 0;
//           /* if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Yandex")) {
//                Big_YAN_Show(context, linearLayout, lnr_view);
//            } else*/ if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
//                Big_FB_Show(context, linearLayout, lnr_view);
//            } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
//                Big_Admob_Show(context, linearLayout, lnr_view);
//            } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Custom")) {
//                showCustomBigNative(context, linearLayout, lnr_view);
//            } else {
//                lnr_view.setVisibility(View.GONE);
//                linearLayout.setVisibility(View.GONE);
//            }
//
//        } else {
//            native_by_page++;
//            lnr_view.setVisibility(View.GONE);
//            linearLayout.setVisibility(View.GONE);
//        }
//    }
//
////    private static void Big_YAN_Show(Context context, LinearLayout linearLayout, LinearLayout lnr_view) {
////        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
////            YAN_NativeAd(context, linearLayout, lnr_view);
////            return;
////        }
////        if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
////            if (admobnativeAd != null) {
////                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
////                NativeAdView adView;
////
////                adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);
////
////                lnr_view.setVisibility(View.GONE);
////                linearLayout.setVisibility(View.VISIBLE);
////                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
////                linearLayout.removeAllViews();
////                linearLayout.addView(adView);
////                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
////            } else {
////                ShowDirectCustom(context, linearLayout, lnr_view);
////            }
////
////        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
////            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
////                Log.d("NativeFull_Show", "fb loaded ");
////                linearLayout.removeAllViews();
////                LayoutInflater inflater = LayoutInflater.from(context);
////                LinearLayout adView;
////
////                adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
////
////                linearLayout.addView(adView);
////                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
////                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
////            } else {
////                ShowDirectCustom(context, linearLayout, lnr_view);
////            }
////        } else {
////            ShowDirectCustom(context, linearLayout, lnr_view);
////        }
////        YAN_NativeAd(context, linearLayout, lnr_view);
////    }
//
//    public static void ShowDirectCustom(Context context, LinearLayout linearLayout, LinearLayout lnr_view) {
//        showCustomBigNative(context, linearLayout, lnr_view);
//    }
//
//
//
//
//    public static void Big_FB_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//
//        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//            FB_NativeAd(context, linearLayout, lnr_view);
//            return;
//        }
//        if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
//            Log.d("NativeFull_Show", "fb loaded ");
//            linearLayout.removeAllViews();
//            LayoutInflater inflater = LayoutInflater.from(context);
//            LinearLayout adView;
//
//            adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
//
//            linearLayout.addView(adView);
//            fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
//            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
//            if ( admobnativeAd != null) {
//                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//                NativeAdView adView;
//                adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);
//
//                lnr_view.setVisibility(View.GONE);
//                linearLayout.setVisibility(View.VISIBLE);
//                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
//                linearLayout.removeAllViews();
//                linearLayout.addView(adView);
//                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//            } else {
//                ShowDirectCustom(context, linearLayout, lnr_view);
//            }
//
//        } else {
//            ShowDirectCustom(context, linearLayout, lnr_view);
//        }
//        FB_NativeAd(context, linearLayout, lnr_view);
//
//    }
//
//
//    public static void Big_Admob_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//
//        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//            if (loading_check) {
//                loading_check = false;
//                if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob"))  {
//                    AdmobNativeFull(context, linearLayout, lnr_view);
//                } else {
//                    AdxNativeFull(context, linearLayout, lnr_view);
//                }
//            }
//            return;
//        }
//
//        if (admobnativeAd != null) {
//
//            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//            NativeAdView adView;
//
//            adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);
//
//            lnr_view.setVisibility(View.GONE);
//            linearLayout.setVisibility(View.VISIBLE);
//            populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
//            linearLayout.removeAllViews();
//            linearLayout.addView(adView);
//            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
//                LayoutInflater inflater = LayoutInflater.from(context);
//                linearLayout.removeAllViews();
//                LinearLayout adView;
//                adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
//                linearLayout.addView(adView);
//                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
//                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//            } else {
//                ShowDirectCustom(context, linearLayout, lnr_view);
//            }
//        } else {
//            ShowDirectCustom(context, linearLayout, lnr_view);
//        }
//        if (loading_check) {
//            loading_check = false;
//            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob"))  {
//                AdmobNativeFull(context, linearLayout, lnr_view);
//            } else {
//                AdxNativeFull(context, linearLayout, lnr_view);
//            }
//        }
//    }
//
//
//    public static boolean YAN_fail_array_id_native_Id = false;
//    public static int YAN_array_pos_native_Id = 0;
//
//
//
////    public static void YAN_NativeAd(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
////
////        try {
////            if (remoteConfigModel.getYandexAdIds().getNativeAdIds() != null && remoteConfigModel.getYandexAdIds().getNativeAdIds().size() != 0 && remoteConfigModel.getYandexAdIds().getNativeAdIds().size() != YAN_array_pos_native_Id) {
////                YAN_fail_array_id_native_Id = true;
////                Ai_Preference.setYan_native_id(remoteConfigModel.getYandexAdIds().getNativeAdIds().get(YAN_array_pos_native_Id));
////                YAN_array_pos_native_Id = YAN_array_pos_native_Id + 1;
////            } else {
////                YAN_array_pos_native_Id = 0;
////                YAN_fail_array_id_native_Id = false;
////            }
////        } catch (NullPointerException n) {
////            n.printStackTrace();
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////        if (!YAN_fail_array_id_native_Id) {
////            loading_check = true;
////            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Yandex")) {
////                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") ) {
////                    AdmobNativeFull(context, linearLayout, lnr_view);
////                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
////                    FB_NativeAd(context, linearLayout, lnr_view);
////                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
////                    showCustomBigNative(context, linearLayout, lnr_view);
////                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
////                    AdxNativeFull(context, linearLayout, lnr_view);
////                }
////            } else {
////                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
////                    if (loading_check) {
////                        loading_check = false;
////                        showCustomBigNative(context, linearLayout, lnr_view);
////                    }
////                }
////            }
////            return;
////        }
////
////    }
//
//
//    public static boolean fb_fail_array_id_native_Id = false;
//    public static int fb_array_pos_native_Id = 0;
//
//    public static void FB_NativeAd(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//
////        FacebookNativeIdsRandomId();
//        try {
//            if (remoteConfigModel.getFacebookIds().getNativeAdIds() != null && remoteConfigModel.getFacebookIds().getNativeAdIds().size() != 0 && remoteConfigModel.getFacebookIds().getNativeAdIds().size() != fb_array_pos_native_Id) {
//                fb_fail_array_id_native_Id = true;
//                Ai_Preference.setFb_native_id(remoteConfigModel.getFacebookIds().getNativeAdIds().get(fb_array_pos_native_Id));
//                fb_array_pos_native_Id = fb_array_pos_native_Id + 1;
//            } else {
//                fb_array_pos_native_Id = 0;
//                fb_fail_array_id_native_Id = false;
//            }
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        if (!fb_fail_array_id_native_Id) {
//            loading_check = true;
//            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
//                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") ) {
//                    AdmobNativeFull(context, linearLayout, lnr_view);
//                } /*else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
//                    YAN_NativeAd(context, linearLayout, lnr_view);
//                } */else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//                    showCustomBigNative(context, linearLayout, lnr_view);
//                }else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
//                    AdxNativeFull(context, linearLayout, lnr_view);
//                }
//            } else {
//                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                    if (loading_check) {
//                        loading_check = false;
//                        showCustomBigNative(context, linearLayout, lnr_view);
//                    }
//                }
//            }
//            return;
//        }
//
//        fb_native_adpater = new com.facebook.ads.NativeAd(context, Ai_Preference.getFb_native_id());
//        nativeAdListener = new NativeAdListener() {
//            @Override
//            public void onMediaDownloaded(Ad ad) {
//
//            }
//
//            @Override
//            public void onError(Ad ad, AdError adError) {
//                Log.d("NativeFull_Show", "fb error = " + adError.getErrorMessage());
//
//                loading_check = true;
//                FB_NativeAd(context, linearLayout, lnr_view);
//            }
//
//            @Override
//            public void onAdLoaded(Ad ad) {
//                Log.d("NativeFull_Show", "fb load ad= ");
//
//                fb_array_pos_native_Id = 0;
//
//                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                    if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
//                        Log.d("NativeFull_Show", "fb loaded ");
//                        linearLayout.removeAllViews();
//                        LayoutInflater inflater = LayoutInflater.from(context);
//                        LinearLayout adView;
//                        adView = (LinearLayout) inflater.inflate(R.layout.fb_onboarding_native_large, nativeAdLayout, false);
//                        linearLayout.addView(adView);
//                        fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
//
//                        Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//                    }
//                }
//            }
//
//            @Override
//            public void onAdClicked(Ad ad) {
//            }
//
//            @Override
//            public void onLoggingImpression(Ad ad) {
//
//            }
//        };
//
//        if (!fb_native_adpater.isAdLoaded()) {
//            Log.d("NativeFull_Show", "fb  Loadding..");
//            fb_native_adpater.loadAd(fb_native_adpater.buildLoadAdConfig()
//                    .withAdListener(nativeAdListener)
//                    .build());
//        }
//    }
//
//    public static void fb_inflateAd_full(Context context, com.facebook.ads.NativeAd nativeAd, LinearLayout adViewContainer, LinearLayout load, LinearLayout adView) {
//        load.setVisibility(View.GONE);
//        adViewContainer.setVisibility(View.VISIBLE);
//        nativeAd.unregisterView();
//
//        LinearLayout adChoicesContainer = adView.findViewById(R.id.ad_choices_container);
//        AdOptionsView adOptionsView = new AdOptionsView(context, nativeAd, nativeAdLayout);
//        adChoicesContainer.removeAllViews();
//        adChoicesContainer.addView(adOptionsView, 0);
//
//        MediaView nativeAdIcon = adView.findViewById(R.id.native_ad_icon);
//        TextView nativeAdTitle = adView.findViewById(R.id.native_ad_title);
//        MediaView nativeAdMedia = adView.findViewById(R.id.native_ad_media);
//        TextView nativeAdSocialContext = adView.findViewById(R.id.native_ad_social_context);
//        TextView nativeAdBody = adView.findViewById(R.id.native_ad_body);
//        TextView sponsoredLabel = adView.findViewById(R.id.native_ad_sponsored_label);
//        TextView nativeAdCallToAction = adView.findViewById(R.id.native_ad_call_to_action);
//
//        try {
//            assert remoteConfigModel != null;
//
//            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
//
//            GradientDrawable gd = new GradientDrawable(
//                    GradientDrawable.Orientation.LEFT_RIGHT, colors);
//           gd.setCornerRadius(85);
//            nativeAdCallToAction.setBackground(gd);
//            nativeAdCallToAction.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
//
//
////            ((TextView) adView.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativecolor().getNative_btn_color())));
////            ((TextView) adView.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativecolor().getNative_btn_text_color()));
//
//            ((LinearLayout) adView.findViewById(R.id.ln_main_view)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));;
//            nativeAdTitle.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            sponsoredLabel.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            nativeAdSocialContext.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            nativeAdBody.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//
//
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        nativeAdTitle.setText(nativeAd.getAdvertiserName());
//        nativeAdBody.setText(nativeAd.getAdBodyText());
//        nativeAdSocialContext.setText(nativeAd.getAdSocialContext());
//        nativeAdCallToAction.setVisibility(nativeAd.hasCallToAction() ? View.VISIBLE : View.INVISIBLE);
//        nativeAdCallToAction.setText(nativeAd.getAdCallToAction());
//        sponsoredLabel.setText(nativeAd.getSponsoredTranslation());
//
//        List<View> clickableViews = new ArrayList<>();
//        clickableViews.add(nativeAdTitle);
//        clickableViews.add(nativeAdCallToAction);
//
//        nativeAd.registerViewForInteraction(adView, nativeAdMedia, nativeAdIcon, clickableViews);
//    }
//
//    public static boolean fail_array_id = false;
//    public static int array_pos = 0;
//
//
//
//    public static void AdmobNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//
//        try {
//            if (
//                    MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds() != null
//                            && !MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().isEmpty() && MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().size() != array_pos
//            ) {
//                fail_array_id = true;
//                Ai_Preference.setAdmob_native_id(MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().get(array_pos));
//                array_pos = array_pos + 1;
//            } else {
//                fail_array_id = false;
//            }
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        if (!fail_array_id) {
//            loading_check = true;
//            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
//                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//                    FB_NativeAd(context, linearLayout, lnr_view);
//                } /*else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
//                    YAN_NativeAd(context, linearLayout, lnr_view);
//                } */else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load") ) {
//                    showCustomBigNative(context, linearLayout, lnr_view);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
//                    AdxNativeFull(context, linearLayout, lnr_view);
//                }
//            } else {
//                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                    if (loading_check) {
//                        loading_check = false;
//                        showCustomBigNative(context, linearLayout, lnr_view);
//                    }
//                }
//            }
//            return;
//        }
//
//        adviewnative = "";
//        adviewnative = Ai_Preference.getAdmob_native_id();
//
//        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative)
//                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
//                    @Override
//                    public void onNativeAdLoaded(NativeAd nativeAd) {
//                        Log.e("NativeFull_Show11", "admob Native ad to load: ");
//                        loading_check = true;
//                        if (admobnativeAd != null) {
//                            admobnativeAd = null;
//                        }
//                        admobnativeAd = nativeAd;
//                        array_pos = 0;
//                        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                            if (admobnativeAd != null) {
//                                Log.d("NativeFull_Show1", "admobNativeIds_array show");
//
//                                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//
//                                NativeAdView adView;
//                                adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);
//                                lnr_view.setVisibility(View.GONE);
//                                linearLayout.setVisibility(View.VISIBLE);
//                                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
//                                Log.e("NativeFull_Show", "admob Native ad show : ");
//                                linearLayout.removeAllViews();
//                                linearLayout.addView(adView);
//                                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//                            }
//                        }
//                    }
//                });
//
//        AdLoader adLoader = builder.withAdListener(new AdListener() {
//                    @Override
//                    public void onAdFailedToLoad(LoadAdError adError) {
//                        Log.e("NativeFull_Show", "admob Native ad failed to load: " + adError.getMessage());
//                        if (admobnativeAd != null) {
//                            admobnativeAd = null;
//                        }
//                        loading_check = true;
//                        AdmobNativeFull(context, linearLayout, lnr_view);
//                    }
//
//                    @Override
//                    public void onAdClicked() {
//                    }
//                })
//                .build();
//
//        Log.e("NativeFull_Show", "admob Native ad to loading: ");
//        adLoader.loadAd(new AdRequest.Builder().build());
//    }
//
//
//    public static boolean adx_fail_array_id = false;
//    public static int adx_array_pos = 0;
//
//
//    public static void AdxNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//
//        try {
//            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds() != null && !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().isEmpty()
//                    && MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().size() != adx_array_pos) {
//                adx_fail_array_id = true;
//                Ai_Preference.setAdx_native_id(MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().get(adx_array_pos));
//                adx_array_pos = adx_array_pos + 1;
//            } else {
//                adx_fail_array_id = false;
//            }
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        if (!adx_fail_array_id) {
//            loading_check = true;
//            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
//                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//                    FB_NativeAd(context, linearLayout, lnr_view);
//                } /*else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
//                    YAN_NativeAd(context, linearLayout, lnr_view);
//                } */else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//                    showCustomBigNative(context, linearLayout, lnr_view);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
//                    AdmobNativeFull(context, linearLayout, lnr_view);
//                }
//            } else {
//                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                    if (loading_check) {
//                        loading_check = false;
//                        showCustomBigNative(context, linearLayout, lnr_view);
//                    }
//                }
//            }
//            return;
//        }
//
//        adviewnative = "";
//        adviewnative = Ai_Preference.getAdx_native_id();
//
//        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative)
//                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
//                    @Override
//                    public void onNativeAdLoaded(NativeAd nativeAd) {
//                        Log.e("NativeFull_Show11", "admob Native ad to load: ");
//                        loading_check = true;
//                        if (admobnativeAd != null) {
//                            admobnativeAd = null;
//                        }
//                        admobnativeAd = nativeAd;
//                        adx_array_pos = 0;
//                        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
//                            if (admobnativeAd != null) {
//                                Log.d("NativeFull_Show1", "admobNativeIds_array show");
//
//                                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//
//                                NativeAdView adView;
//                                adView = (NativeAdView) inflater.inflate(R.layout.admob_onboarding_native_big, null);
//
//                                lnr_view.setVisibility(View.GONE);
//                                linearLayout.setVisibility(View.VISIBLE);
//                                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
//                                Log.e("NativeFull_Show", "admob Native ad show : ");
//                                linearLayout.removeAllViews();
//                                linearLayout.addView(adView);
//                                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
//                            }
//                        }
//                    }
//                });
//
//        AdLoader adLoader = builder.withAdListener(new AdListener() {
//                    @Override
//                    public void onAdFailedToLoad(LoadAdError adError) {
//                        Log.e("NativeFull_Show", "admob Native ad failed to load: " + adError.getMessage());
//                        if (admobnativeAd != null) {
//                            admobnativeAd = null;
//                        }
//                        loading_check = true;
//                        AdxNativeFull(context, linearLayout, lnr_view);
//                    }
//
//                    @Override
//                    public void onAdClicked() {
//                    }
//                })
//                .build();
//
//        Log.e("NativeFull_Show", "admob Native ad to loading: ");
//        adLoader.loadAd(new AdRequest.Builder().build());
//    }
//
//
//
//
//    public static void populateUnifiedNativeAdView_full(NativeAd nativeAd, NativeAdView adView, boolean flag) {
//
//        com.google.android.gms.ads.nativead.MediaView mediaView = adView.findViewById(R.id.ad_media);
//
//        adView.setMediaView(mediaView);
//        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
//        adView.setBodyView(adView.findViewById(R.id.ad_body));
//        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
//        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
//        adView.setPriceView(adView.findViewById(R.id.ad_price));
//        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
//        adView.setStoreView(adView.findViewById(R.id.ad_store));
//        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));
//        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
//
//
//        try {
//
//            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
//
//            GradientDrawable gd = new GradientDrawable(
//                    GradientDrawable.Orientation.LEFT_RIGHT, colors);
//           gd.setCornerRadius(85);
//
//            ((TextView) adView.getCallToActionView()).setBackground(gd);
//            ((TextView) adView.getCallToActionView()).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
//
//
//            ((TextView) adView.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
//            ((TextView) adView.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
//
//            ((LinearLayout) adView.findViewById(R.id.ln_main_view)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));;
//            ((TextView) adView.getHeadlineView()).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            ((TextView) Objects.requireNonNull(adView.getBodyView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            ((TextView) Objects.requireNonNull(adView.getPriceView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            ((TextView) Objects.requireNonNull(adView.getStoreView())).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//
//
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        if (nativeAd.getBody() == null) {
//            adView.getBodyView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getBodyView().setVisibility(View.VISIBLE);
//            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
//        }
//
//        if (nativeAd.getCallToAction() == null) {
//            adView.getCallToActionView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getCallToActionView().setVisibility(View.VISIBLE);
//            //((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
//            ((TextView) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
//        }
//
//        if (nativeAd.getIcon() == null) {
//            adView.getIconView().setVisibility(View.GONE);
//        } else {
//            ((ImageView) adView.getIconView()).setImageDrawable(
//                    nativeAd.getIcon().getDrawable());
//            adView.getIconView().setVisibility(View.VISIBLE);
//        }
//
//        if (nativeAd.getPrice() == null) {
//            adView.getPriceView().setVisibility(View.GONE);
//        } else {
//            adView.getPriceView().setVisibility(View.VISIBLE);
//            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
//        }
//
//        if (nativeAd.getStore() == null) {
//            adView.getStoreView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getStoreView().setVisibility(View.VISIBLE);
//            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
//        }
//
//        if (nativeAd.getStarRating() == null) {
//            if (flag) {
//                adView.getStarRatingView().setVisibility(View.GONE);
//            } else {
//                adView.getStarRatingView().setVisibility(View.GONE);
//            }
//        } else {
//            ((RatingBar) adView.getStarRatingView())
//                    .setRating(nativeAd.getStarRating().floatValue());
//            if (flag) {
//                adView.getStarRatingView().setVisibility(View.GONE);
//            } else {
//                adView.getStarRatingView().setVisibility(View.VISIBLE);
//            }
//        }
//
//
//        if (nativeAd.getAdvertiser() == null) {
//            if (flag) {
//                adView.getAdvertiserView().setVisibility(View.GONE);
//            } else {
//                adView.getAdvertiserView().setVisibility(View.GONE);
//            }
//        } else {
//            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
//            if (flag) {
//                adView.getAdvertiserView().setVisibility(View.GONE);
//            } else {
//                adView.getAdvertiserView().setVisibility(View.VISIBLE);
//            }
//        }
//
//        adView.setNativeAd(nativeAd);
//
//        //VideoController vc = nativeAd.getVideoController();
//        MediaContent vc = nativeAd.getMediaContent();
//
//        // Updates the UI to say whether or not this ad has a video asset.
//        if (vc.hasVideoContent()) {
//            nativeAd.getMediaContent().getVideoController().setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
//                @Override
//                public void onVideoEnd() {
//                    super.onVideoEnd();
//                }
//            });
//        } else {
//            mediaView.setImageScaleType(ImageView.ScaleType.CENTER_CROP);
//        }
//    }
//
//    public static void showCustomBigNative(final Context activity, final LinearLayout linearLayout, final LinearLayout lnr_view) {
//        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
//        if (!remoteConfigModel.isNativeShow()) {
//            lnr_view.setVisibility(View.GONE);
//            linearLayout.setVisibility(View.GONE);
//            return;
//        }
//        lnr_view.setVisibility(View.GONE);
//        linearLayout.setVisibility(View.VISIBLE);
//
//        View view;
//        view = LayoutInflater.from(activity).inflate(R.layout.custom_onboarding_native_big, null, false);
//
//        TextView btn_install_bottom = view.findViewById(R.id.btn_install);
//
//        try {
//            assert remoteConfigModel != null;
//
//
//            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
//
//            GradientDrawable gd = new GradientDrawable(
//                    GradientDrawable.Orientation.LEFT_RIGHT, colors);
//           gd.setCornerRadius(85);
//
//            btn_install_bottom.setBackground(gd);
//            btn_install_bottom.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
//
//            ((TextView) view.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
//            ((TextView) view.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
//
//            ((LinearLayout) view.findViewById(R.id.ln_mainview)).setBackgroundColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor()));
//
//            ((TextView) view.findViewById(R.id.tv_appname)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//            ((TextView) view.findViewById(R.id.tv_desc)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
//
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        Random r = new Random();
//
//        CustomAdsConfig nativeAds = remoteConfigModel.getCustomAdsConfig();
//        int i1 = r.nextInt(nativeAds.getNativeImageLarge().size());
//        Glide.with(activity).load(nativeAds.getNativeImageLarge().get(i1)).into((ImageView) view.findViewById(R.id.img_banner));
//
//
//        Glide.with(activity).load(nativeAds.getRoundImage().get(i1)).into((ImageView) view.findViewById(R.id.img_logo));
//
//        ((TextView) view.findViewById(R.id.tv_appname)).setText(nativeAds.getHeadline().get(i1));
//        ((TextView) view.findViewById(R.id.tv_desc)).setText(nativeAds.getDescription().get(i1));
//
//        ((LinearLayout) view.findViewById(R.id.ln_mainview)).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click");
//            }
//        });
//
//        view.findViewById(R.id.btn_install).setOnClickListener(v -> CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click"));
//        if (linearLayout != null) {
//            linearLayout.removeAllViews();
//        }
//        linearLayout.addView(view);
//
//    }
//
//}
