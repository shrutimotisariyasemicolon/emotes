package com.addsdemo.mysdk.ADPrefrences;//package com.musicplayer.audioplayer.audiocutter.All_Advertise_Class;

import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
//import static com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial.adFlowModel;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.StartUtils;
import com.facebook.ads.Ad;
import com.facebook.ads.RewardedVideoAd;
import com.facebook.ads.RewardedVideoAdListener;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;
import com.unity3d.ads.metadata.MediationMetaData;


public class Premium_Advertise_AdsReward {
    public static OnFinishAds onFinishAds;
    public static int check_status = 0;
    public static boolean Complete_watch_video = false;
    public static RewardedAd mRewardedAd;
    public static Activity activity;
    public static String Unity_key = "Rewarded_Android";
    public static int reward_array_pos_Id = 0;
    public static boolean reward_fail_array_id_Id = false;
    public static com.facebook.ads.InterstitialAd fb_interstitialAd;
    public static InterstitialAd Admob_mInterstitialAd;
    public static Dialog dialog;
    public static String Reward_type = "admob";
    static Dialog dialog_simple;
    private static int ordinal = 1;
    private static Boolean testmodecheck = false;
    private static boolean isAdmobLoading = false;


    public static void Show_Reward_Ads(Activity context, String rewarded_type, OnFinishAds onFinishAd, boolean... doShowAds) {
        onFinishAds = onFinishAd;
        activity = context;
        Reward_type = rewarded_type;

//        if (BuildConfig.DEBUG) {
//            Unity_key = "rewardedVideo";
//        } else {
//        }

        Unity_key = "Rewarded_Android";
        ProgressDialog_loading(context);
        AdmobAndUnityAndFB_Reward_Load(context);

    }

    private static void AdmobAndUnityAndFB_Reward_Load(Activity context) {

        if (!isAdShow) {
            onFinishAds.onFinishAds(1);
            return;
        }

        Log.d("TAG", "AdmobAndUnityAndFB_Reward_Load: " + MyApp.ad_preferences.getRemoteConfig().getRewardAd().getGoogleRewardAdId());

        if (Reward_type.equalsIgnoreCase("admob")) {
            Admob_RewardAds_Load(context);
        } else if (Reward_type.equalsIgnoreCase("facebook")) {
            facebook_RewardAds_Load(context);
        } else if (Reward_type.equalsIgnoreCase("unity")) {
            Log.e("TAG", "AdmobAndUnityAndFB_Reward_Load: " + "unity Initialized");
            UnityInitialized(context);
        } else {
            Show_Big_Interstitial_Ads(context);
        }
    }

    public static void Preload_Admob_Reward(Activity context) {

        if (mRewardedAd != null || isAdmobLoading) return;

        isAdmobLoading = true;

        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(
                context,
                MyApp.ad_preferences.getRemoteConfig().getRewardAd().getGoogleRewardAdId(),
                adRequest,
                new RewardedAdLoadCallback() {

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        mRewardedAd = rewardedAd;
                        isAdmobLoading = false;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mRewardedAd = null;
                        isAdmobLoading = false;
                    }
                }
        );
    }


    private static void facebook_RewardAds_Load(Activity context) {

        final RewardedVideoAd rewardedVideoAd = new RewardedVideoAd(context, MyApp.ad_preferences.getRemoteConfig().getRewardAd().getFacebookAdId());
        RewardedVideoAdListener rewardedVideoAdListener = new RewardedVideoAdListener() {
            @Override
            public void onError(Ad ad, com.facebook.ads.AdError adError) {

                Show_Big_Interstitial_Ads(context);
//                if (Reward_type.matches("admob")) {
//                    UnityInitialized(context);
//                } else if (Reward_type.matches("facebook")) {
//                    Admob_RewardAds_Load(context);
//                } else if (Reward_type.matches("unity")) {
//                    Show_Big_Interstitial_Ads(context);
//                }
            }

            @Override
            public void onAdLoaded(Ad ad) {
                dis_progressDialog();
                rewardedVideoAd.show();
            }

            @Override
            public void onAdClicked(Ad ad) {

            }

            @Override
            public void onLoggingImpression(Ad ad) {

            }

            @Override
            public void onRewardedVideoCompleted() {

                Complete_watch_video = true;
                check_status = 1;
            }

            @Override
            public void onRewardedVideoClosed() {
                onFinishAds.onFinishAds(1);
            }
        };
        rewardedVideoAd.loadAd(rewardedVideoAd.buildLoadAdConfig().withAdListener(rewardedVideoAdListener).build());


    }

    public static void UnityInitialized(Activity context) {

        if (UnityAds.isInitialized()) {
            loadAd(context);
        } else {
//            if (BuildConfig.DEBUG) {
//                testmodecheck = true;
//            } else {
//                testmodecheck = false;
//            }


            UnityAds.initialize(activity, MyApp.ad_preferences.getRemoteConfig().getRewardAd().getUnityAdId(), testmodecheck, new IUnityAdsInitializationListener() {
                @Override
                public void onInitializationComplete() {
                    loadAd(context);
                }

                @Override
                public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                    Log.e("UnityInitialized", "Unity Ads initialization failed: [" + error + "] " + message);

                    Show_Big_Interstitial_Ads(context);

                }
            });
        }
    }

    public static void Admob_RewardAds_Load(Activity context) {

        // 🔹 USE PRELOADED AD IF AVAILABLE
        if (mRewardedAd != null) {

            dis_progressDialog();

            mRewardedAd.show(context, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    Complete_watch_video = true;
                    check_status = 1;
                }
            });

            Reward_Ads_Listner();
            return;
        }

        // 🔹 OTHERWISE LOAD AS BEFORE
        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(context,
                MyApp.ad_preferences.getRemoteConfig().getRewardAd().getGoogleRewardAdId(),
                adRequest,
                new RewardedAdLoadCallback() {

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        Show_Big_Interstitial_Ads(context);
                    }

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {

                        dis_progressDialog();
                        mRewardedAd = rewardedAd;

                        mRewardedAd.show(context, new OnUserEarnedRewardListener() {
                            @Override
                            public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                                Complete_watch_video = true;
                                check_status = 1;
                            }
                        });

                        Reward_Ads_Listner();
                    }
                });
    }

    private static void Reward_Ads_Listner() {

        mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {

            @Override
            public void onAdDismissedFullScreenContent() {
                mRewardedAd = null;
                Preload_Admob_Reward(activity); // 🔹 PRELOAD NEXT
                Complete_watch_video = true;
                onFinishAds.onFinishAds(1);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                mRewardedAd = null;
                Preload_Admob_Reward(activity);
                onFinishAds.onFinishAds(3);
            }

            @Override
            public void onAdShowedFullScreenContent() {
            }
        });
    }


    private static void loadAd(Activity context) {
        String placementToLoad = Unity_key;

        MediationMetaData ordinalMetaData = new MediationMetaData(activity);
        ordinalMetaData.setOrdinal(ordinal++);
        ordinalMetaData.commit();

        UnityAds.load(placementToLoad, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                showAd();
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {

                Show_Big_Interstitial_Ads(context);

            }
        });
    }

    private static void showAd() {
        String placementToShow = Unity_key;

        UnityAds.show(activity, placementToShow, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                dis_progressDialog();
                onFinishAds.onFinishAds(3);
            }

            @Override
            public void onUnityAdsShowStart(String placementId) {
                dis_progressDialog();
            }

            @Override
            public void onUnityAdsShowClick(String placementId) {
            }

            @Override
            public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {

                if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                    Complete_watch_video = true;
                    check_status = 1;
                    onFinishAds.onFinishAds(1);
                } else {
                    Complete_watch_video = false;
                    onFinishAds.onFinishAds(1);
                }
            }
        });
    }

    public static void dis_progressDialog() {
        try {
            if (dialog_simple != null && dialog_simple.isShowing()) {
                dialog_simple.dismiss();
                dialog_simple = null;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void ProgressDialog_loading(Context context) {

        try {
            if (dialog_simple == null) {
                dialog_simple = StartUtils.INSTANCE.createDialog(activity, R.layout.loader_progressbar);
                dialog_simple.show();
            }
//            dialog_simple = new Dialog(context);
//            dialog_simple.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
//
////            Window window = dialog_simple.getWindow();
////            window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
////            window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
//            Window window = dialog_simple.getWindow();
//            if (window != null) {
//                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
//                window.setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
//
//                WindowManager.LayoutParams params = window.getAttributes();
//                params.width = WindowManager.LayoutParams.MATCH_PARENT;
//                params.height = WindowManager.LayoutParams.MATCH_PARENT;
//                window.setAttributes(params);
//            }
//
//            LayoutInflater inflater = (LayoutInflater) dialog_simple.getLayoutInflater();
//            View customView = inflater.inflate(R.layout.loading_dialog, null);
//            dialog_simple.setContentView(customView);
//            dialog_simple.setCancelable(false);
//            dialog_simple.setCanceledOnTouchOutside(false);
//            dialog_simple.show();
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void Show_Big_Interstitial_Ads(Activity context) {
        dis_progressDialog();
        onFinishAds.onFinishAds(3);
//        Interstitial_Ads.quiz_Interstitial_click(context);

        //TODO:  SHOW QUIZ CUSTOM ADS
    }

    public interface OnFinishAds {
        void onFinishAds(int b);
    }

}