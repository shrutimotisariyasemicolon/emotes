package com.addsdemo.mysdk.ADPrefrences;

import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
//import static com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial.adFlowModel;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
//import com.facebook.ads.AdSize;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

public class NativeBanner_Ads {

    public static Context contexts;
    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
    public static AdView admob_adView;


    private static final int MAX_RETRY = 3;
    private static int admobRetryCount = 0;

    public static void loadInlineAdaptiveBanner(Activity activity, LinearLayout adContainer) {

        adContainer.removeAllViews();

        AdView adView = new AdView(activity);
        adView.setAdUnitId("ca-app-pub-3940256099942544/9214589741");
        adView.setAdSize(getInlineAdaptiveAdSize(activity, adContainer));

        adContainer.addView(adView);

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    private static AdSize getInlineAdaptiveAdSize(Activity activity, View container) {
        DisplayMetrics dm = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(dm);

        float density = dm.density;
        int adWidthPixels = container.getWidth() > 0 ? container.getWidth() : dm.widthPixels;
        int adWidth = (int) (adWidthPixels / density);

        return AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(activity, adWidth);
    }




    public static void NativeBanner_Show(Context context, LinearLayout adView, LinearLayout label) {

        contexts = context;
        UtilsClass.syncRemoteConfigModel();

        if (remoteConfigModel == null
                || !Boolean.TRUE.equals(remoteConfigModel.isBannerShow())
                || !isAdShow) {
            adView.setVisibility(View.GONE);
            label.setVisibility(View.GONE);
            return;
        }

        array_pos_BannerId = 0;
        Adx_array_pos_BannerId = 0;
        fb_array_pos_BannerId = 0;

        switch (remoteConfigModel.getBannerAdsType()) {
            case "Admob":
                Admob_banner_show(context, adView, label);
                break;

            case "Adx":
                Adx_banner_show(context, adView, label);
                break;

            case "Facebook":
                Facebook_Banner_Ads(context, adView, label);
                break;

            case "Custom":
                showCustomSmallNative(context, adView, label);
                break;

            default:
                adView.setVisibility(View.GONE);
                label.setVisibility(View.GONE);
        }
    }

    private static int bannerIndex = 0;

    public static void showCustomSmallNative(final Context activity, final LinearLayout linearLayout, final LinearLayout lnr_view) {

        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (remoteConfigModel == null) {
            if (lnr_view != null) lnr_view.setVisibility(View.GONE);
            if (linearLayout != null) linearLayout.setVisibility(View.GONE);
            return;
        }
        if (UtilsClass.isCustomAdsType("Open")) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }
        if (!remoteConfigModel.isBannerShow()) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }

        lnr_view.setVisibility(View.GONE);
        linearLayout.setVisibility(View.VISIBLE);

        CustomAdsConfig bannerAds = remoteConfigModel.getCustomAdsConfig();
        if (bannerAds == null || bannerAds.getBannerImage() == null || bannerAds.getBannerImage().isEmpty()) {
            lnr_view.setVisibility(View.GONE);
            linearLayout.setVisibility(View.GONE);
            return;
        }

        // Ensure index is within bounds
        if (bannerIndex >= bannerAds.getBannerImage().size()) {
            bannerIndex = 0;
        }

        int i1 = bannerIndex; // Use sequential index
        bannerIndex++;        // Increment for next call

        if (remoteConfigModel.getCustomBannerAdType().equalsIgnoreCase("Layout")) {
            View view = LayoutInflater.from(activity).inflate(R.layout.custom_native_banner, null, false);
            AdFontUtils.applyRajdhani(view);

            Glide.with(activity).load(bannerAds.getBannerImage().get(i1)).into((ImageView) view.findViewById(R.id.img_banner));

            ((TextView) view.findViewById(R.id.tv_appname)).setText(bannerAds.getHeadline().get(i1));
            ((TextView) view.findViewById(R.id.tv_desc)).setText(bannerAds.getDescription().get(i1));

            RelativeLayout rlt_main = view.findViewById(R.id.rlt_main);
            TextView btn_install = view.findViewById(R.id.btn_install);

            int[] colors = {
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()),
                    Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())
            };

            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(activity));
            btn_install.setBackground(gd);
            btn_install.setText(bannerAds.getButtonText().get(i1));
            btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            ((TextView) view.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            ((TextView) view.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            Glide.with(activity).load(bannerAds.getRoundImage().get(i1)).into((ImageView) view.findViewById(R.id.img_logo));

            rlt_main.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor())));
            ((TextView) view.findViewById(R.id.tv_appname)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) view.findViewById(R.id.tv_desc)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));

            view.findViewById(R.id.btn_install).setOnClickListener(v ->
                    CustomTabLinkOpen.openLink(activity,
                            UtilsClass.getRandomRedirectLink(remoteConfigModel.getCustomLinks().getBannerRedirectLink()),
                            "Banner_click")
            );

            if (linearLayout != null) {
                linearLayout.removeAllViews();
            }
            linearLayout.addView(view);

        } else {
            View view = LayoutInflater.from(activity).inflate(R.layout.custom_native_banner_image, null, false);
            AdFontUtils.applyRajdhani(view);

            ((TextView) view.findViewById(R.id.tv_adlabel)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor())));
            ((TextView) view.findViewById(R.id.tv_adlabel)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));

            Glide.with(activity).load(bannerAds.getBannerImage().get(i1)).centerCrop().into((ImageView) view.findViewById(R.id.iv_banner_image));

            ((ImageView) view.findViewById(R.id.iv_banner_image)).setOnClickListener(v ->
                    CustomTabLinkOpen.openLink(activity,
                            UtilsClass.getRandomRedirectLink(remoteConfigModel.getCustomLinks().getBannerRedirectLink()),
                            "Banner_click")
            );

            if (linearLayout != null) {
                linearLayout.removeAllViews();
            }
            linearLayout.addView(view);
        }
    }

    public static int array_pos_BannerId = 0;
    public static boolean fail_array_id_BannerId = false;

    public static void Admob_banner_show(Context context, LinearLayout adContainer, LinearLayout label) {

        if (!remoteConfigModel.isBannerShow()) {
            adContainer.setVisibility(View.GONE);
            label.setVisibility(View.GONE);
            return;
        }

        try {
            if (remoteConfigModel.getAdmobIds().getBannerAdIds() != null &&
                    array_pos_BannerId < remoteConfigModel.getAdmobIds().getBannerAdIds().size()) {

                fail_array_id_BannerId = true;
                Ai_Preference.setAdmob_BannerAd_id(
                        remoteConfigModel.getAdmobIds().getBannerAdIds().get(array_pos_BannerId)
                );
                array_pos_BannerId++;

            } else {
                fail_array_id_BannerId = false;
            }
        } catch (Exception e) {
            fail_array_id_BannerId = false;
        }

        if (!fail_array_id_BannerId) {
            handleBannerFail(context, adContainer, label);
            return;
        }

        adContainer.removeAllViews();

        admob_adView = new AdView(context);
        admob_adView.setAdUnitId(Ai_Preference.getAdmob_BannerAd_id());
        admob_adView.setAdSize(getAdSize((Activity) context));

        admob_adView.setAdListener(new AdListener() {

            @Override
            public void onAdLoaded() {
                admobRetryCount = 0;
                adContainer.setVisibility(View.VISIBLE);
                label.setVisibility(View.GONE);
                array_pos_BannerId = 0;
            }

            @Override
            public void onAdFailedToLoad(LoadAdError error) {

                if (admobRetryCount < MAX_RETRY) {
                    admobRetryCount++;
                    new Handler(Looper.getMainLooper()).postDelayed(
                            () -> admob_adView.loadAd(new AdRequest.Builder().build()),
                            1500
                    );
                } else {
                    admobRetryCount = 0;
                    handleBannerFail(context, adContainer, label);
                }
            }
        });

        adContainer.addView(admob_adView);
        admob_adView.loadAd(new AdRequest.Builder().build());
    }


    private static void handleBannerFail(Context context, LinearLayout ad, LinearLayout label) {

        switch (remoteConfigModel.getFailAdsType()) {
            case "Facebook":
                Facebook_Banner_Ads(context, ad, label);
                break;

            case "Adx":
                Adx_banner_show(context, ad, label);
                break;

            case "Custom":
                showCustomSmallNative(context, ad, label);
                break;

            default:
                ad.setVisibility(View.GONE);
                label.setVisibility(View.GONE);
        }
    }

    /* -------------------------------- AD SIZE -------------------------------- */

    public static AdSize getAdSize(Activity activity) {
        DisplayMetrics dm = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int adWidth = (int) (dm.widthPixels / dm.density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }

//    public static int Adx_array_pos_BannerId = 0;
//    public static boolean Adx_fail_array_id_BannerId = false;
//
//
//    public static void Adx_banner_show(Context context, LinearLayout lnr_adview, LinearLayout ll_label) {
//
//        if (remoteConfigModel.isBannerShow()){
//            try {
//                if ((MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds() != null)
//                        && !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().isEmpty() &&
//                        MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().size() != Adx_array_pos_BannerId) {
//                    Adx_fail_array_id_BannerId = true;
//                    Ai_Preference.setAdmob_BannerAd_id(MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().get(Adx_array_pos_BannerId));
//                    Adx_array_pos_BannerId = Adx_array_pos_BannerId + 1;
//                } else {
//                    Adx_fail_array_id_BannerId = false;
//                }
//            } catch (NullPointerException n) {
//                n.printStackTrace();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            if (!Adx_fail_array_id_BannerId) {
//                if (remoteConfigModel.getBannerAdsType().equalsIgnoreCase("Adx")) {
//                    if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//                        Facebook_Banner_Ads(context, lnr_adview, ll_label);
//                    } /*else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
//                    YAN_Banner_Ads(context, lnr_adview, ll_label);
//                } */else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
//                        showCustomSmallNative(context, lnr_adview, ll_label);
//                    } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
//                        Admob_banner_show(context, lnr_adview, ll_label);
//                    }
//                } else {
//                    if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//                        showCustomSmallNative(context, lnr_adview, ll_label);
//                    }
//                }
//                return;
//            }
//            lnr_adview.removeAllViews();
//            admob_adView = new AdView(context);
//            admob_adView.setAdUnitId(Ai_Preference.getAdmob_BannerAd_id());
//            lnr_adview.addView(admob_adView);
//            com.google.android.gms.ads.AdSize adSize = getAdSize((Activity) context);
//            admob_adView.setAdSize(adSize);
//            AdRequest adRequest = new AdRequest.Builder().build();
//            admob_adView.loadAd(adRequest);
//
//            admob_adView.setAdListener(new AdListener() {
//
//                @Override
//                public void onAdLoaded() {
//                    Log.d("Admob_banner_show", "onAdLoaded = ");
//                    lnr_adview.setVisibility(View.VISIBLE);
//                    ll_label.setVisibility(View.GONE);
//
//                    Adx_array_pos_BannerId = 0;
//                }
//
//                @Override
//                public void onAdFailedToLoad(LoadAdError adError) {
//                    Log.d("Admob_banner_show", "onAdFailedToLoad = " + adError.getMessage());
//                    Adx_banner_show(context, lnr_adview, ll_label);
//                }
//
//                @Override
//                public void onAdOpened() {
//
//                }
//
//                @Override
//                public void onAdClicked() {
//                }
//
//                @Override
//                public void onAdClosed() {
//
//                }
//            });
//        }else {
//            lnr_adview.setVisibility(View.GONE);
//            ll_label.setVisibility(View.GONE);
//        }
//
//    }

    public static int Adx_array_pos_BannerId = 0;
    public static boolean Adx_fail_array_id_BannerId = false;
    private static int adxRetryCount = 0;
    private static final int ADX_MAX_RETRY = 3;

    public static void Adx_banner_show(Context context, LinearLayout lnr_adview, LinearLayout ll_label) {

        if (!remoteConfigModel.isBannerShow()) {
            lnr_adview.setVisibility(View.GONE);
            ll_label.setVisibility(View.GONE);
            return;
        }

        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds() != null
                    && !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().isEmpty()
                    && Adx_array_pos_BannerId < MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().size()) {

                Adx_fail_array_id_BannerId = true;
                Ai_Preference.setAdmob_BannerAd_id(
                        MyApp.ad_preferences.getRemoteConfig().getAdxIds().getBannerAdIds().get(Adx_array_pos_BannerId)
                );
                Adx_array_pos_BannerId++;

            } else {
                Adx_fail_array_id_BannerId = false;
            }
        } catch (Exception e) {
            Adx_fail_array_id_BannerId = false;
        }

        /* ---------------- FAILOVER ---------------- */

        if (!Adx_fail_array_id_BannerId) {
            if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                Facebook_Banner_Ads(context, lnr_adview, ll_label);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
                showCustomSmallNative(context, lnr_adview, ll_label);
            } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                Admob_banner_show(context, lnr_adview, ll_label);
            } else {
                lnr_adview.setVisibility(View.GONE);
                ll_label.setVisibility(View.GONE);
            }
            return;
        }

        /* ---------------- LOAD ADX ---------------- */

        lnr_adview.removeAllViews();

        admob_adView = new AdView(context);
        admob_adView.setAdUnitId(Ai_Preference.getAdmob_BannerAd_id());
        admob_adView.setAdSize(getAdSize((Activity) context));

        admob_adView.setAdListener(new AdListener() {

            @Override
            public void onAdLoaded() {
                Log.d("Adx_banner_show", "AdX Loaded");

                adxRetryCount = 0;
                Adx_array_pos_BannerId = 0;

                lnr_adview.setVisibility(View.VISIBLE);
                ll_label.setVisibility(View.GONE);
            }

            @Override
            public void onAdFailedToLoad(LoadAdError error) {
                Log.d("Adx_banner_show", "Failed: " + error.getMessage());

                if (adxRetryCount < ADX_MAX_RETRY) {
                    adxRetryCount++;

                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        admob_adView.loadAd(new AdRequest.Builder().build());
                    }, 1500);

                } else {
                    adxRetryCount = 0;
                    Adx_banner_show(context, lnr_adview, ll_label);
                }
            }
        });

        lnr_adview.addView(admob_adView);
        admob_adView.loadAd(new AdRequest.Builder().build());
    }



    public static int fb_array_pos_BannerId = 0;
    public static boolean fb_fail_array_id_BannerId = false;


    public static void Facebook_Banner_Ads(Context context, LinearLayout lnr_adview, LinearLayout ll_label) {

        if (remoteConfigModel.isBannerShow()){
            try {
                if (remoteConfigModel.getFacebookIds().getBannerAdIds() != null && remoteConfigModel.getFacebookIds().getBannerAdIds().size() != 0 && remoteConfigModel.getFacebookIds().getBannerAdIds().size() != fb_array_pos_BannerId) {
                    fb_fail_array_id_BannerId = true;
                    Ai_Preference.setFB_BannerAd_id(remoteConfigModel.getFacebookIds().getBannerAdIds().get(fb_array_pos_BannerId));
                    fb_array_pos_BannerId = fb_array_pos_BannerId + 1;
                } else {
                    fb_array_pos_BannerId = 0;
                    fb_fail_array_id_BannerId = false;
                }
            } catch (NullPointerException n) {
                n.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (!fb_fail_array_id_BannerId) {
                if (remoteConfigModel.getBannerAdsType().equalsIgnoreCase("Facebook")) {
                    if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                        Admob_banner_show(context, lnr_adview, ll_label);
                    } /*else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Yandex")) {
                    YAN_Banner_Ads(context, lnr_adview, ll_label);
                } */else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
                        showCustomSmallNative(context, lnr_adview, ll_label);
                    } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                        Adx_banner_show(context, lnr_adview, ll_label);
                    }
                } else {
                    if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                        showCustomSmallNative(context, lnr_adview, ll_label);
                    }
                }
                return;
            }

//            com.facebook.ads.AdView adView = new com.facebook.ads.AdView(context, Ai_Preference.getFB_BannerAd_id(), AdSize.BANNER_HEIGHT_50);
//            lnr_adview.addView(adView);

            com.facebook.ads.AdListener adListener = new com.facebook.ads.AdListener() {
                @Override
                public void onError(Ad ad, AdError adError) {
                    Facebook_Banner_Ads(context, lnr_adview, ll_label);

                }

                @Override
                public void onAdLoaded(Ad ad) {
// Ad loaded callback
                    lnr_adview.setVisibility(View.VISIBLE);
                    ll_label.setVisibility(View.GONE);
                    fb_array_pos_BannerId = 0;
                }

                @Override
                public void onAdClicked(Ad ad) {
// Ad clicked callback
                }

                @Override
                public void onLoggingImpression(Ad ad) {
// Ad impression logged callback
                }
            };
//            adView.loadAd(adView.buildLoadAdConfig().withAdListener(adListener).build());
        }else {
            lnr_adview.setVisibility(View.GONE);
            ll_label.setVisibility(View.GONE);
        }

    }


    public static int yan_array_pos_BannerId = 0;
    public static boolean yan_fail_array_id_BannerId = false;


//    public static void YAN_Banner_Ads(Context context, LinearLayout lnr_adview, LinearLayout ll_label) {
//
//        try {
//            if (remoteConfigModel.getYandexAdIds().getBannerAdIds() != null && remoteConfigModel.getYandexAdIds().getBannerAdIds().size() != 0 && remoteConfigModel.getYandexAdIds().getBannerAdIds().size() != yan_array_pos_BannerId) {
//                yan_fail_array_id_BannerId = true;
//                Ai_Preference.setYan_BannerAd_id(remoteConfigModel.getYandexAdIds().getBannerAdIds().get(yan_array_pos_BannerId));
//                yan_array_pos_BannerId = yan_array_pos_BannerId + 1;
//            } else {
//                yan_array_pos_BannerId = 0;
//                yan_fail_array_id_BannerId = false;
//            }
//        } catch (NullPointerException n) {
//            n.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        if (!yan_fail_array_id_BannerId) {
//            if (remoteConfigModel.getBannerAdsType().equalsIgnoreCase("Yandex")) {
//                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
//                    Admob_banner_show(context, lnr_adview, ll_label);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
//                    Facebook_Banner_Ads(context, lnr_adview, ll_label);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
//                    showCustomSmallNative(context, lnr_adview, ll_label);
//                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
//                    Adx_banner_show(context, lnr_adview, ll_label);
//                }
//            } else {
//                if (remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
//                    showCustomSmallNative(context, lnr_adview, ll_label);
//                }
//            }
//            return;
//        }
//        // Create BannerAdView instance
//
//
//
//    }


}
