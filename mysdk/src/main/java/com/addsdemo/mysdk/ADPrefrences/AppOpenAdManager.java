package com.addsdemo.mysdk.ADPrefrences;

import static com.addsdemo.mysdk.ADPrefrences.MyApp.adConfigModel;
import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
import static com.addsdemo.mysdk.ADPrefrences.NativeAds_Class.imageLoading;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.CustomAdsConfig;
import com.addsdemo.mysdk.model.RemoteConfigModel;
import com.addsdemo.mysdk.utils.AdFontUtils;
import com.addsdemo.mysdk.utils.CustomTabLinkOpen;
import com.addsdemo.mysdk.utils.UtilsClass;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.util.List;
import java.util.Random;

public class AppOpenAdManager {
    public static boolean isAppOpenShowing = false;
    public static Dialog dialogfull_ad;
    public static Boolean ads_clicked_quiz = true;
    public static int secondsLeft = 0;
    private static InterstitialAd Admob_mInterstitialAd;
    private boolean isOpenLoading = false;
    private boolean isResumeLoading = false;
    private AppOpenAd openAppOpenAd;
    private AppOpenAd resumeAppOpenAd;

    private boolean openTriedFailover = false;
    private boolean resumeTriedFailover = false;

    public void preloadResumeAd(Activity activity) {
        if (activity == null || MyApp.ad_preferences == null || adConfigModel == null) return;
        if (!isAdShow || !adConfigModel.isResumeShow()) return;

        String resumeType = adConfigModel.getResumeAdType() == null ? "" : adConfigModel.getResumeAdType();
        if (!resumeType.equalsIgnoreCase("Admob") && !resumeType.equalsIgnoreCase("Adx")) return;

        String resumeLoadType = adConfigModel.getResumeLoadType() == null ? "" : adConfigModel.getResumeLoadType();
        if (!resumeLoadType.equalsIgnoreCase("Preload")) return;

        if (isResumeLoading || resumeAppOpenAd != null) return;

        loadAppOpenAd2(activity, value -> {
        }, false, false, adConfigModel.isResumeShow());
    }

    public AppOpenAdManager() {

    }

    public static void showCustomAppOpen(Activity context, MyAdCallBack onFinishAds, boolean isOpenLoadingType, boolean adsShow) {

        if (context == null || context.isFinishing()) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        if (!adsShow) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        if (MyApp.ad_preferences == null) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (remoteConfigModel == null || adConfigModel == null) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        CustomAdsConfig appOpenAds = remoteConfigModel.getCustomAdsConfig();
        if (!hasCustomAppOpenAssets(appOpenAds)) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        if (isOpenLoadingType) {
            if ("Redirect".equals(adConfigModel.getSplashAdType())) {
                Log.e("KKKK", "showCustomAppOpen: " + adConfigModel.getSplashAdType());
                if (onFinishAds != null) {
                    onFinishAds.onAdClose(false);
                }
                return;
            }
        } else {
            if ("Redirect".equals(adConfigModel.getResumeAdType())) {
                Log.e("KKKK", "showCustomAppOpen:222 " + adConfigModel.getResumeAdType());
                if (adConfigModel.getCustomLinks() != null) {
                    CustomTabLinkOpen.openLink(context, UtilsClass.getRandomRedirectLink(adConfigModel.getCustomLinks().getResumeopenRedirectLink()), "appOpen_click");
                }
                if (onFinishAds != null) {
                    onFinishAds.onAdClose(false);
                }
                return;
            }
        }

        if (isAppOpenShowing) {
            if (onFinishAds != null) {
                onFinishAds.onAdClose(false);
            }
            return;
        }

        dialogfull_ad = new Dialog(context);
        dialogfull_ad.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogfull_ad.setContentView(R.layout.custom_appopen);
        AdFontUtils.applyRajdhani(dialogfull_ad.findViewById(android.R.id.content));
        dialogfull_ad.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogfull_ad.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        dialogfull_ad.setCancelable(false);
        dialogfull_ad.setCanceledOnTouchOutside(false);


        ImageView iv_arrow = (ImageView) dialogfull_ad.findViewById(R.id.iv_arrow);
        TextView tv_durationn = (TextView) dialogfull_ad.findViewById(R.id.tv_durationn);

        Random r = new Random();
        int size = appOpenAds.getNativeImageLarge().size();
        int i1 = r.nextInt(size);

        imageLoading(appOpenAds.getNativeImageLarge().get(i1), dialogfull_ad.findViewById(R.id.img_banner));

        String roundImage = safeListGet(appOpenAds.getRoundImage(), i1, null);
        if (roundImage != null) {
            Glide.with(context).load(roundImage).into(((ImageView) dialogfull_ad.findViewById(R.id.img_icon)));
        }

        ((TextView) dialogfull_ad.findViewById(R.id.txt_main_title)).setText(safeListGet(appOpenAds.getMainHeadline(), i1, ""));
        ((TextView) dialogfull_ad.findViewById(R.id.txt_title)).setText(safeListGet(appOpenAds.getHeadline(), i1, ""));
        ((TextView) dialogfull_ad.findViewById(R.id.txt_description)).setText(safeListGet(appOpenAds.getDescription(), i1, ""));

        ((TextView) dialogfull_ad.findViewById(R.id.btn_install)).setText(safeListGet(appOpenAds.getButtonText(), i1, ""));

        TextView btn_install = dialogfull_ad.findViewById(R.id.btn_install);

        try {
            if (remoteConfigModel.getNativeAdConfig() != null) {
                int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()), Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};

                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT, colors);
                gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(context));

                btn_install.setBackground(gd);
                btn_install.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
            }
        } catch (Exception ignored) {
        }

        dialogfull_ad.findViewById(R.id.btn_install).setOnClickListener(v -> {
            if (adConfigModel.getCustomLinks() != null) {
                CustomTabLinkOpen.openLink(context, UtilsClass.getRandomRedirectLink(adConfigModel.getCustomLinks().getOpenRedirectLink()), "appOpen_click");
            }
        });

        LinearLayout ln_timerr = dialogfull_ad.findViewById(R.id.ln_timerr);
        LinearLayout contine = dialogfull_ad.findViewById(R.id.contine);
        contine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (iv_arrow.getVisibility() == View.VISIBLE) {
                    dialogfull_ad.dismiss();
                    isAppOpenShowing = false;

                    onFinishAds.onAdClose(false);
                }

            }
        });

        new CountDownTimer(5 * 1000, 100) {
            public void onTick(long ms) {
                if (Math.round((float) ms / 1000.0f) != secondsLeft) {
                    secondsLeft = Math.round((float) ms / 1000.0f);
                    tv_durationn.setText(String.valueOf(secondsLeft));
                }
            }

            public void onFinish() {
                tv_durationn.setText("0");
                ln_timerr.setVisibility(View.GONE);
                iv_arrow.setVisibility(View.VISIBLE);
            }
        }.start();

        iv_arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ads_clicked_quiz = true;
                dialogfull_ad.dismiss();
                isAppOpenShowing = false;

                onFinishAds.onAdClose(false);
            }
        });


        dialogfull_ad.setOnKeyListener(new Dialog.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface arg0, int keyCode, KeyEvent event) {

                if (keyCode == KeyEvent.KEYCODE_BACK && tv_durationn.getText().toString().equals("0")) {
                    ads_clicked_quiz = true;
                    dialogfull_ad.dismiss();
                    isAppOpenShowing = false;
                    onFinishAds.onAdClose(false);
                }
                return true;
            }
        });

        if (!context.isFinishing()) {
            dialogfull_ad.show();
            isAppOpenShowing = true;
        }

    }

    private static void Admob_Show_Ads(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {

        AdRequest adRequest = new AdRequest.Builder().build();
        Admob_mInterstitialAd = null;

        List<String> arrayList = adConfigModel.getOpenAdType().equals("Admob")
                ? adConfigModel.getAdmobIds().getInterAdIds()
                : adConfigModel.getAdxIds().getInterAdIds();

        Log.e("KKKK", "showCustomAppOpen:333 " + adConfigModel.getOpenAdType());

        if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_OpenAppOpenId) {
            fail_array_id_OpenAppOpenId = true;
            String appOpenId = arrayList.get(array_pos_OpenAppOpenId);
            Ai_Preference.setApp_open_id(appOpenId);
            array_pos_OpenAppOpenId = array_pos_OpenAppOpenId + 1;
//            return appOpenId;
        } else {
            array_pos_OpenAppOpenId = 0;
            fail_array_id_OpenAppOpenId = false;
        }

        InterstitialAd.load(activity, Ai_Preference.getApp_open_id(), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        Admob_mInterstitialAd = interstitialAd;
                        Admob_mInterstitialAd.show((Activity) activity);
                        onAdsLoadAdListener(activity, myAdCallBack);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

                        if (adsShow) {
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }
                    }
                });
    }

    private static void Admob_Show_Ads2(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {

        AdRequest adRequest = new AdRequest.Builder().build();
        Admob_mInterstitialAd = null;

        List<String> arrayList = adConfigModel.getOpenAdType().equals("Admob")
                ? adConfigModel.getAdmobIds().getInterAdIds()
                : adConfigModel.getAdxIds().getInterAdIds();

        Log.e("KKKK", "showCustomAppOpen:333 " + adConfigModel.getOpenAdType());

        if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_ResumeAppOpenId) {
            fail_array_id_ResumeAppOpenId = true;
            String appOpenId = arrayList.get(array_pos_ResumeAppOpenId);
            Ai_Preference.setApp_open_id2(appOpenId);
            array_pos_ResumeAppOpenId = array_pos_ResumeAppOpenId + 1;
//            return appOpenId;
        } else {
            array_pos_ResumeAppOpenId = 0;
            fail_array_id_ResumeAppOpenId = false;
        }

        InterstitialAd.load(activity, Ai_Preference.getApp_open_id2(), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        Admob_mInterstitialAd = interstitialAd;
                        Admob_mInterstitialAd.show((Activity) activity);
                        onAdsLoadAdListener(activity, myAdCallBack);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

                        if (adsShow) {
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }
                    }
                });
    }

    public static void onAdsLoadAdListener(Context context, MyAdCallBack myAdCallBack) {
        Admob_mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {

            }

            @Override
            public void onAdDismissedFullScreenContent() {
//                onFinishAds.onFinishAds(true);
                myAdCallBack.onAdClose(true);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                myAdCallBack.onAdClose(false);
            }

            @Override
            public void onAdImpression() {
            }

            @Override
            public void onAdShowedFullScreenContent() {
            }
        });
    }

    public static int array_pos_OpenAppOpenId = 0;
    public static int array_pos_ResumeAppOpenId = 0;
    public static boolean fail_array_id_OpenAppOpenId = false;
    public static boolean fail_array_id_ResumeAppOpenId = false;

    public void loadAppOpenAd(Activity activity, MyAdCallBack myAdCallBack, boolean shouldShow, boolean isOpenLoadingType, boolean adsShow) {

//        AdConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig1();

        AdRequest adRequest = new AdRequest.Builder().build();

        if (isAdShow && adConfigModel.isOpenShow()) {
            if (adConfigModel.getOpenAdType().equals("Admob") || adConfigModel.getOpenAdType().equals("Adx")) {
                if (adConfigModel.getSplashAdType().equals("Open")) {
                    if (openAppOpenAd != null) {
                        if (shouldShow) {
                            showAdIfAvailable(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        }
                        return;
                    }
                    if (isOpenLoading) {
                        return;
                    }

                    isOpenLoading = true;

                    List<String> arrayList = adConfigModel.getOpenAdType().equalsIgnoreCase("Admob")
                            ? adConfigModel.getAdmobIds().getOpenAdIds()
                            : adConfigModel.getAdxIds().getOpenAdIds();

                    if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_OpenAppOpenId) {
                        fail_array_id_OpenAppOpenId = true;
                        String appOpenId = arrayList.get(array_pos_OpenAppOpenId);
                        Ai_Preference.setApp_open_id(appOpenId);
                        array_pos_OpenAppOpenId = array_pos_OpenAppOpenId + 1;
                    } else {
                        array_pos_OpenAppOpenId = 0;
                        fail_array_id_OpenAppOpenId = false;
                    }
                    AppOpenAd.load(activity, Ai_Preference.getApp_open_id(), adRequest, new AppOpenAdLoadCallback() {
                        @Override
                        public void onAdLoaded(@NonNull AppOpenAd ad) {

                            isOpenLoading = false;
                            openAppOpenAd = ad;

                            if (shouldShow) {
                                showAdIfAvailable(activity, myAdCallBack, isOpenLoadingType, adsShow);
                            }
                        }

                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            isOpenLoading = false;
                            openAppOpenAd = null;
                            if (shouldShow && adConfigModel != null) {
                                if (!openTriedFailover) {
                                    openTriedFailover = true;
                                    retryOpenWithFailType(activity, myAdCallBack, shouldShow, isOpenLoadingType, adsShow);
                                    return;
                                }
                                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                            } else {
                                myAdCallBack.onAdClose(false);
                            }
                        }
                    });
//                    }

                } else {
                    Admob_Show_Ads(activity, myAdCallBack, isOpenLoadingType, adsShow);
                }
            } else {
                if (shouldShow && adConfigModel != null && adsShow) {
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                } else {
                    myAdCallBack.onAdClose(false);
                }
            }
        } else {
            myAdCallBack.onAdClose(false);
        }
    }


    public void loadAppOpenAd22(Activity activity, MyAdCallBack myAdCallBack, boolean shouldShow, boolean isOpenLoadingType, boolean adsShow) {

        if (MyApp.ad_preferences != null) {
            if (myAdCallBack != null) myAdCallBack.onAdClose(false);
            return;
        }

//        AdConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig1();

        AdRequest adRequest = new AdRequest.Builder().build();

        if (adConfigModel == null) {
            myAdCallBack.onAdClose(false);
            return;
        }

        if (isAdShow && adConfigModel.isResumeShow()) {
            String resumeType = adConfigModel.getResumeAdType();
            if (resumeType != null && (resumeType.equalsIgnoreCase("Facebook") || resumeType.equalsIgnoreCase("Unity"))) {
                resumeType = "Admob";
            }

            if (resumeType != null && resumeType.equalsIgnoreCase("Open")) {
                resumeType = adConfigModel.getOpenAdType();
            }

            if (resumeType == null || resumeType.trim().isEmpty()) {
                resumeType = adConfigModel.getOpenAdType();
            }

            if (resumeType.equalsIgnoreCase("Redirect") || resumeType.equalsIgnoreCase("Custom")) {
                if (shouldShow && adConfigModel != null && adsShow) {
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                } else {
                    myAdCallBack.onAdClose(false);
                }
                return;
            }


            if (resumeType != null && (resumeType.equalsIgnoreCase("Admob") || resumeType.equalsIgnoreCase("Adx"))) {

                if (isResumeLoading || resumeAppOpenAd != null) {
                    if (shouldShow) {
                        showAdIfAvailable2(activity, myAdCallBack, isOpenLoadingType, adsShow);
                    }
                    return;
                }

                isResumeLoading = true;

                List<String> arrayList = resumeType.equalsIgnoreCase("Admob")
                        ? adConfigModel.getAdmobIds().getResumeAdIds()
                        : adConfigModel.getAdxIds().getResumeAdIds();

                Log.e("KLKLOPEN", "loadAppOpenAd2: " + adConfigModel.getAdmobIds().getResumeAdIds());

                if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_ResumeAppOpenId) {
                    fail_array_id_ResumeAppOpenId = true;
                    String appOpenId = arrayList.get(array_pos_ResumeAppOpenId);
                    Ai_Preference.setApp_open_id2(appOpenId);
                    array_pos_ResumeAppOpenId = array_pos_ResumeAppOpenId + 1;
                } else {
                    array_pos_ResumeAppOpenId = 0;
                    fail_array_id_ResumeAppOpenId = false;
                }
                AppOpenAd.load(activity, Ai_Preference.getApp_open_id2(), adRequest, new AppOpenAdLoadCallback() {

                    @Override
                    public void onAdLoaded(@NonNull AppOpenAd ad) {

                        isResumeLoading = false;
                        resumeAppOpenAd = ad;

                        if (shouldShow) {
                            showAdmobAd2(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        isResumeLoading = false;
                        resumeAppOpenAd = null;
                        if (shouldShow && adConfigModel != null) {
                            if (!resumeTriedFailover) {
                                resumeTriedFailover = true;
                                retryResumeWithFailType(activity, myAdCallBack, shouldShow, isOpenLoadingType, adsShow);
                                return;
                            }
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }
                    }
                });
//                    }

            } else {
                if (shouldShow && adConfigModel != null && adsShow) {
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                } else {
                    myAdCallBack.onAdClose(false);
                }
            }
        } else {
            myAdCallBack.onAdClose(false);
        }
    }

    public void loadAppOpenAd2(Activity activity, MyAdCallBack myAdCallBack, boolean shouldShow, boolean isOpenLoadingType, boolean adsShow) {

        if (MyApp.ad_preferences == null || adConfigModel == null) {
            if (myAdCallBack != null) myAdCallBack.onAdClose(false);
            return;
        }

//        AdConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig1();

        AdRequest adRequest = new AdRequest.Builder().build();

        Log.d("ResumeAd", "loadAppOpenAd2: shouldShow=" + shouldShow + ", isAdShow=" + isAdShow + ", isResumeShow=" + adConfigModel.isResumeShow() + ", isResumeLoading=" + isResumeLoading + ", cachedResumeAd=" + (resumeAppOpenAd != null));
        if (isAdShow && adConfigModel.isResumeShow()) {
            String resumeType = adConfigModel.getResumeAdType() == null ? "" : adConfigModel.getResumeAdType();
            String resumeLoadType = adConfigModel.getResumeLoadType() == null ? "" : adConfigModel.getResumeLoadType();

            Log.d("ResumeAd", "Resume types: ResumeAdType=" + resumeType + ", ResumeLoadType=" + resumeLoadType);

            if (resumeType.equalsIgnoreCase("Redirect") || resumeType.equalsIgnoreCase("Custom")) {
                if (shouldShow && adConfigModel != null && adsShow) {
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                } else {
                    myAdCallBack.onAdClose(false);
                }
                return;
            }

            if (resumeType != null && resumeType.equalsIgnoreCase("Open")) {
                resumeType = adConfigModel.getOpenAdType();
            }

            if (resumeType.equalsIgnoreCase("Admob") || resumeType.equalsIgnoreCase("Adx")) {
                // If configured as Preload, don't block resume flow for loading here. Just ensure cached ad is available.
                if (resumeLoadType.equalsIgnoreCase("Preload") && !shouldShow) {
                    // Preload request (startup/refill)
                    if (isResumeLoading || resumeAppOpenAd != null) return;
                }
                if (resumeAppOpenAd != null) {
                    if (shouldShow) {
                        showAdIfAvailable2(activity, myAdCallBack, isOpenLoadingType, adsShow);
                    }
                    return;
                }
                if (isResumeLoading) {
                    return;
                }

                isResumeLoading = true;

                List<String> arrayList = resumeType.equalsIgnoreCase("Admob")
                        ? adConfigModel.getAdmobIds().getResumeAdIds()
                        : adConfigModel.getAdxIds().getResumeAdIds();

                Log.e("KLKLOPEN", "loadAppOpenAd2: " + arrayList);
                Log.d("ResumeAd", "Resume ids size=" + (arrayList == null ? -1 : arrayList.size()));

                if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_ResumeAppOpenId) {
                    fail_array_id_ResumeAppOpenId = true;
                    String appOpenId = arrayList.get(array_pos_ResumeAppOpenId);
                    Ai_Preference.setApp_open_id2(appOpenId);
                    array_pos_ResumeAppOpenId = array_pos_ResumeAppOpenId + 1;
                } else {
                    array_pos_ResumeAppOpenId = 0;
                    fail_array_id_ResumeAppOpenId = false;
                }
                AppOpenAd.load(activity, Ai_Preference.getApp_open_id2(), adRequest, new AppOpenAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull AppOpenAd ad) {

                        isResumeLoading = false;
                        resumeTriedFailover = false;
                        resumeAppOpenAd = ad;

                        if (shouldShow) {
                            showAdIfAvailable2(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        isResumeLoading = false;
                        resumeAppOpenAd = null;
                        if (shouldShow && adConfigModel != null) {
                            if (!resumeTriedFailover) {
                                resumeTriedFailover = true;
                                retryResumeWithFailType(activity, myAdCallBack, shouldShow, isOpenLoadingType, adsShow);
                                return;
                            }
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }
                    }
                });
                return;
            }

            if (shouldShow && adConfigModel != null && adsShow) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
            } else {
                myAdCallBack.onAdClose(false);
            }
        } else {
            myAdCallBack.onAdClose(false);
        }
    }

    /**
     * Shows an app-open ad when remote config customAdsType is "Open" (e.g. from Custom interstitial path).
     * Uses cached splash/resume open ads when available, otherwise loads a fresh AppOpenAd.
     */
    public void showForCustomAdsType(Activity activity, MyAdCallBack myAdCallBack) {
        if (activity == null || activity.isFinishing()) {
            if (myAdCallBack != null) {
                myAdCallBack.onAdClose(false);
            }
            return;
        }
        if (MyApp.ad_preferences == null || adConfigModel == null) {
            if (myAdCallBack != null) {
                myAdCallBack.onAdClose(false);
            }
            return;
        }
        if (!isAdShow) {
            if (myAdCallBack != null) {
                myAdCallBack.onAdClose(false);
            }
            return;
        }
        if (openAppOpenAd != null) {
            showAdmobAd(activity, myAdCallBack, false, true);
            return;
        }
        if (resumeAppOpenAd != null) {
            showAdmobAd2(activity, myAdCallBack, false, true);
            return;
        }
        loadAppOpenAdForCustomType(activity, myAdCallBack);
    }

    private void loadAppOpenAdForCustomType(Activity activity, MyAdCallBack myAdCallBack) {
        if (activity == null || activity.isFinishing() || adConfigModel == null) {
            if (myAdCallBack != null) {
                myAdCallBack.onAdClose(false);
            }
            return;
        }

        String openType = adConfigModel.getOpenAdType() == null ? "" : adConfigModel.getOpenAdType();
        if (!openType.equalsIgnoreCase("Admob") && !openType.equalsIgnoreCase("Adx")) {
            showCustomAppOpen(activity, myAdCallBack, false, true);
            return;
        }

        if (isOpenLoading) {
            return;
        }

        isOpenLoading = true;
        AdRequest adRequest = new AdRequest.Builder().build();

        List<String> arrayList = openType.equalsIgnoreCase("Admob")
                ? (adConfigModel.getAdmobIds() != null ? adConfigModel.getAdmobIds().getOpenAdIds() : null)
                : (adConfigModel.getAdxIds() != null ? adConfigModel.getAdxIds().getOpenAdIds() : null);

        if (arrayList != null && !arrayList.isEmpty() && arrayList.size() != array_pos_OpenAppOpenId) {
            fail_array_id_OpenAppOpenId = true;
            Ai_Preference.setApp_open_id(arrayList.get(array_pos_OpenAppOpenId));
            array_pos_OpenAppOpenId = array_pos_OpenAppOpenId + 1;
        } else {
            array_pos_OpenAppOpenId = 0;
            fail_array_id_OpenAppOpenId = false;
        }

        if (!fail_array_id_OpenAppOpenId) {
            isOpenLoading = false;
            showCustomAppOpen(activity, myAdCallBack, false, true);
            return;
        }

        AppOpenAd.load(activity, Ai_Preference.getApp_open_id(), adRequest, new AppOpenAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull AppOpenAd ad) {
                isOpenLoading = false;
                openAppOpenAd = ad;
                showAdmobAd(activity, myAdCallBack, false, true);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                isOpenLoading = false;
                openAppOpenAd = null;
                if (!openTriedFailover) {
                    openTriedFailover = true;
                    retryOpenWithFailType(activity, myAdCallBack, true, false, true);
                    return;
                }
                showCustomAppOpen(activity, myAdCallBack, false, true);
            }
        });
    }

    public void showAdIfAvailable(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        showAdmobAd(activity, myAdCallBack, isOpenLoadingType, adsShow);
    }

    public void showAdIfAvailable2(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        showAdmobAd2(activity, myAdCallBack, isOpenLoadingType, adsShow);
    }

    private void showAdmobAd(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {
        if (openAppOpenAd != null) {

            if (!isAppOpenShowing && activity != null) {
                openAppOpenAd.show(activity);
                isAppOpenShowing = true;
                openAppOpenAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        isAppOpenShowing = false;

                        openAppOpenAd = null;

                        if (myAdCallBack != null) {
                            myAdCallBack.onAdClose(true);
                        }
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {

                        isAppOpenShowing = false;

                        openAppOpenAd = null;
                        if (adsShow) {
                            if (!openTriedFailover) {
                                openTriedFailover = true;
                                retryOpenWithFailType(activity, myAdCallBack, true, isOpenLoadingType, adsShow);
                                return;
                            }
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {

                    }
                });

            } else {
                if (myAdCallBack != null) {
                    myAdCallBack.onAdClose(false);
                }
            }
        } else {
            loadAppOpenAd(activity, myAdCallBack, true, isOpenLoadingType, adsShow);
        }
    }

    private void showAdmobAd2(Activity activity, MyAdCallBack myAdCallBack, boolean isOpenLoadingType, boolean adsShow) {
        if (resumeAppOpenAd != null) {

            if (!isAppOpenShowing && activity != null) {
                resumeAppOpenAd.show(activity);
                isAppOpenShowing = true;
                resumeAppOpenAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        isAppOpenShowing = false;

                        resumeAppOpenAd = null;

                        // Keep the resume ad filled if Preload mode is enabled.
                        preloadResumeAd(activity);

                        if (myAdCallBack != null) {
                            myAdCallBack.onAdClose(true);
                        }
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {

                        isAppOpenShowing = false;

                        resumeAppOpenAd = null;
                        if (adsShow) {
                            if (!resumeTriedFailover) {
                                resumeTriedFailover = true;
                                retryResumeWithFailType(activity, myAdCallBack, true, isOpenLoadingType, adsShow);
                                return;
                            }
                            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                        } else {
                            myAdCallBack.onAdClose(false);
                        }

                        // Try to refill for next time if Preload mode is enabled.
                        preloadResumeAd(activity);
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {

                    }
                });

            } else {
                if (myAdCallBack != null) {
                    myAdCallBack.onAdClose(false);
                }
            }
        } else {
            loadAppOpenAd2(activity, myAdCallBack, true, isOpenLoadingType, adsShow);
        }
    }

    public interface MyAdCallBack {
        void onAdClose(boolean value);
    }

    private void retryOpenWithFailType(Activity activity, MyAdCallBack myAdCallBack, boolean shouldShow, boolean isOpenLoadingType, boolean adsShow) {
        try {
            if (adConfigModel == null) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            String failType = adConfigModel.getFailOpenAdType();
            if (failType != null && failType.equalsIgnoreCase("Facebook")) {
                failType = "Admob";
            }

            if (failType == null || failType.trim().isEmpty()) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            if (failType.equalsIgnoreCase("Custom")) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            List<String> ids = failType.equalsIgnoreCase("Adx")
                    ? (adConfigModel.getAdxIds() != null ? adConfigModel.getAdxIds().getOpenAdIds() : null)
                    : (adConfigModel.getAdmobIds() != null ? adConfigModel.getAdmobIds().getOpenAdIds() : null);

            if (ids == null || ids.isEmpty()) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            String id = ids.get(0);
            Ai_Preference.setApp_open_id(id);

            isOpenLoading = true;
            AdRequest adRequest = new AdRequest.Builder().build();
            AppOpenAd.load(activity, id, adRequest, new AppOpenAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull AppOpenAd ad) {
                    isOpenLoading = false;
                    openAppOpenAd = ad;
                    if (shouldShow) {
                        showAdIfAvailable(activity, myAdCallBack, isOpenLoadingType, adsShow);
                    }
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    isOpenLoading = false;
                    openAppOpenAd = null;
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                }
            });
        } catch (Exception e) {
            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
        }
    }


    private void retryResumeWithFailType(Activity activity, MyAdCallBack myAdCallBack, boolean shouldShow, boolean isOpenLoadingType, boolean adsShow) {
        try {
            if (adConfigModel == null) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            // For RESUME flow, use the resume-specific failover/load type (Remote config: "ResumeLoadType").
            // Using failOpenAdType here causes wrong fallback (often to Custom) even when ResumeAdType is Admob.
            String failType = adConfigModel.getFailOpenAdType();
            if (failType == null || failType.trim().isEmpty()
                    || failType.equalsIgnoreCase("Preload")
                    || failType.equalsIgnoreCase("Normal")) {
                failType = adConfigModel.getResumeAdType();
            }
            if (failType != null && failType.equalsIgnoreCase("Facebook")) {
                failType = "Admob";
            }

            if (failType == null || failType.trim().isEmpty()) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            if (failType.equalsIgnoreCase("Custom")) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            List<String> ids = failType.equalsIgnoreCase("Adx")
                    ? (adConfigModel.getAdxIds() != null ? adConfigModel.getAdxIds().getResumeAdIds() : null)
                    : (adConfigModel.getAdmobIds() != null ? adConfigModel.getAdmobIds().getResumeAdIds() : null);

            if (ids == null || ids.isEmpty()) {
                showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                return;
            }

            String id = ids.get(0);
            Ai_Preference.setApp_open_id2(id);

            isResumeLoading = true;
            AdRequest adRequest = new AdRequest.Builder().build();
            AppOpenAd.load(activity, id, adRequest, new AppOpenAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull AppOpenAd ad) {
                    isResumeLoading = false;
                    resumeTriedFailover = false;
                    resumeAppOpenAd = ad;
                    if (shouldShow) {
                        showAdmobAd2(activity, myAdCallBack, isOpenLoadingType, adsShow);
                    }
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    isResumeLoading = false;
                    resumeAppOpenAd = null;
                    showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
                }
            });
        } catch (Exception e) {
            showCustomAppOpen(activity, myAdCallBack, isOpenLoadingType, adsShow);
        }
    }

    private static boolean hasCustomAppOpenAssets(CustomAdsConfig appOpenAds) {
        return appOpenAds != null
                && appOpenAds.getNativeImageLarge() != null
                && !appOpenAds.getNativeImageLarge().isEmpty();
    }

    private static String safeListGet(List<String> list, int index, String fallback) {
        if (list == null || list.isEmpty()) {
            return fallback;
        }
        int safeIndex = index >= list.size() ? 0 : index;
        String value = list.get(safeIndex);
        return value != null ? value : fallback;
    }

}
