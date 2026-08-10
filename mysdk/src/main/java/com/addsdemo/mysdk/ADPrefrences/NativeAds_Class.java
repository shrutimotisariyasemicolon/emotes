package com.addsdemo.mysdk.ADPrefrences;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class NativeAds_Class {

    public static Context contexts;
    public static int native_by_page = 1;
    public static com.facebook.ads.NativeAd fb_native_adpater;
    public static NativeAdListener nativeAdListener;
    public static NativeAdLayout nativeAdLayout;
    public static boolean loading_check = true;
    public static String adviewnative = "";
    public static NativeAd admobnativeAd;
    public static String ads_type_show = "";
    public static Boolean button_type = false;

    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

    public static void NativeFull_Show(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview, String ads_type) {
        UtilsClass.syncRemoteConfigModel();
        if (remoteConfigModel == null) {
            lnr_view.setVisibility(GONE);
            ln_mainview.setVisibility(GONE);
            linearLayout.setVisibility(GONE);
            return;
        }
        if (Boolean.TRUE.equals(remoteConfigModel.isNativeShow())) {
            button_type = false;
            ads_type_show = ads_type;
            contexts = context;
            array_pos = 0;
            if (!isAdShow || Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
                lnr_view.setVisibility(GONE);
                ln_mainview.setVisibility(GONE);
                linearLayout.setVisibility(GONE);
                return;
            }

            if (native_by_page == Integer.parseInt(remoteConfigModel.getNativeByPage())) {
                native_by_page = 1;
                NativeAds_Class.array_pos = 0;
                NativeAds_Class.adx_array_pos = 0;
                NativeAds_Class.fb_array_pos_native_Id = 0;
                if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
                    Big_FB_Show(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
                    Big_Admob_Show(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Custom")) {
                    showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                } else {
                    lnr_view.setVisibility(GONE);
                    ln_mainview.setVisibility(GONE);
                    linearLayout.setVisibility(GONE);
                }

            } else {
                native_by_page++;
                lnr_view.setVisibility(GONE);
                ln_mainview.setVisibility(GONE);
                linearLayout.setVisibility(GONE);
            }
        } else {
            native_by_page++;
            lnr_view.setVisibility(GONE);
            ln_mainview.setVisibility(GONE);
            linearLayout.setVisibility(GONE);
        }
    }

    /**
     * SS-080 multi-slot natives (RobloxActivity): each {@code placementIndex} maps to
     * {@code nativeAdIds[index]} and loads/binds independently — bypasses shared
     * {@code native_by_page} and the single static {@code admobnativeAd} cache that
     * breaks dual {@code ll_ad}/{@code ll_ad1} under NativeLoadType=Preload.
     */
    public static void NativeFull_Show(final Context context, final LinearLayout linearLayout,
                                       final LinearLayout lnr_view, LinearLayout ln_mainview,
                                       String ads_type, int placementIndex) {
        UtilsClass.syncRemoteConfigModel();
        try {
            if (MyApp.ad_preferences != null) {
                remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
            }
        } catch (Exception ignored) {
        }

        if (remoteConfigModel == null
                || !Boolean.TRUE.equals(remoteConfigModel.isNativeShow())
                || !isAdShow) {
            hideNativeSlot(linearLayout, lnr_view, ln_mainview);
            return;
        }
        try {
            if (Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
                hideNativeSlot(linearLayout, lnr_view, ln_mainview);
                return;
            }
        } catch (Exception e) {
            hideNativeSlot(linearLayout, lnr_view, ln_mainview);
            return;
        }

        button_type = false;
        contexts = context;
        final String type = (ads_type == null || ads_type.isEmpty()) ? "large" : ads_type;
        ads_type_show = type;

        String nativeType = remoteConfigModel.getNativeAdsType();
        if (nativeType == null) {
            hideNativeSlot(linearLayout, lnr_view, ln_mainview);
            return;
        }

        if (nativeType.equalsIgnoreCase("Custom")) {
            showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
            return;
        }
        if (nativeType.equalsIgnoreCase("Admob") || nativeType.equalsIgnoreCase("Adx")) {
            boolean useAdx = nativeType.equalsIgnoreCase("Adx");
            String unitId = useAdx
                    ? getAdxNativeIdForPlacementIndex(placementIndex)
                    : getAdmobNativeIdForPlacementIndex(placementIndex);
            Log.d("PLACEMENT_AD_ID", "index=" + placementIndex + " type=" + nativeType + " id=" + unitId);
            if (unitId == null || unitId.trim().isEmpty()) {
                hideNativeSlot(linearLayout, lnr_view, ln_mainview);
                return;
            }
            loadAndBindPlacementNative(context, linearLayout, lnr_view, ln_mainview, type, placementIndex, unitId);
            return;
        }
        if (nativeType.equalsIgnoreCase("Facebook")) {
            Big_FB_Show(context, linearLayout, lnr_view, ln_mainview);
            return;
        }
        hideNativeSlot(linearLayout, lnr_view, ln_mainview);
    }

    private static void hideNativeSlot(LinearLayout linearLayout, LinearLayout lnr_view, LinearLayout ln_mainview) {
        if (lnr_view != null) lnr_view.setVisibility(GONE);
        if (ln_mainview != null) ln_mainview.setVisibility(GONE);
        if (linearLayout != null) linearLayout.setVisibility(GONE);
    }

    /** SS-080: pick native unit id by placement index (clamp to last when out of range). */
    private static String getAdmobNativeIdForPlacementIndex(int placementIndex) {
        try {
            if (MyApp.ad_preferences == null || MyApp.ad_preferences.getRemoteConfig() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds() == null) return "";
            List<String> ids = MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds();
            if (ids == null || ids.isEmpty()) return "";
            int safeIndex = Math.max(0, placementIndex);
            if (safeIndex >= ids.size()) safeIndex = ids.size() - 1;
            return ids.get(safeIndex);
        } catch (Exception e) {
            return "";
        }
    }

    private static String getAdxNativeIdForPlacementIndex(int placementIndex) {
        try {
            if (MyApp.ad_preferences == null || MyApp.ad_preferences.getRemoteConfig() == null) return "";
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds() == null) return "";
            List<String> ids = MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds();
            if (ids == null || ids.isEmpty()) return "";
            int safeIndex = Math.max(0, placementIndex);
            if (safeIndex >= ids.size()) safeIndex = ids.size() - 1;
            return ids.get(safeIndex);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Always load + bind into the given container (works for both Load and Preload RC modes).
     * Does not write {@link #admobnativeAd} so parallel placements stay independent.
     */
    private static void loadAndBindPlacementNative(final Context context,
                                                   final LinearLayout linearLayout,
                                                   final LinearLayout lnr_view,
                                                   final LinearLayout ln_mainview,
                                                   final String adsType,
                                                   final int placementIndex,
                                                   final String unitId) {
        if (ln_mainview != null) ln_mainview.setVisibility(VISIBLE);
        if (lnr_view != null) lnr_view.setVisibility(VISIBLE);
        if (linearLayout != null) linearLayout.setVisibility(GONE);

        AdLoader.Builder builder = new AdLoader.Builder(context, unitId)
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(NativeAd nativeAd) {
                        if (linearLayout == null) {
                            try {
                                nativeAd.destroy();
                            } catch (Exception ignored) {
                            }
                            return;
                        }
                        try {
                            NativeAdView adView = getDynamicLayoutByType(context, nativeAd, adsType);
                            if (lnr_view != null) lnr_view.setVisibility(GONE);
                            if (ln_mainview != null) ln_mainview.setVisibility(VISIBLE);
                            linearLayout.setVisibility(VISIBLE);
                            populateUnifiedNativeAdView_full(nativeAd, adView, false);
                            linearLayout.removeAllViews();
                            linearLayout.addView(adView);
                            Log.d("PLACEMENT_AD_ID", "shown index=" + placementIndex + " id=" + unitId);
                        } catch (Exception e) {
                            Log.e("PLACEMENT_AD_ID", "bind fail index=" + placementIndex, e);
                            hideNativeSlot(linearLayout, lnr_view, ln_mainview);
                        }
                    }
                });

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError adError) {
                Log.e("PLACEMENT_AD_ID", "fail index=" + placementIndex + " msg=" + adError.getMessage());
                if (remoteConfigModel != null
                        && remoteConfigModel.getFailAdsType() != null
                        && remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom")) {
                    ads_type_show = adsType;
                    showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                } else {
                    hideNativeSlot(linearLayout, lnr_view, ln_mainview);
                }
            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void ShowDirectCustom(Context context, LinearLayout linearLayout, LinearLayout lnr_view, LinearLayout ln_mainview) {
        showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
    }

    /**
     * Binds a native ad into a pre-inflated {@code admob_*_image_only} {@link NativeAdView}
     * (e.g. home {@code ll_ad1}). Uses its own load so {@code ll_ad} can keep using {@link #NativeFull_Show}.
     */
    public static void NativeImageOnly_ShowInPlace(final Context context, final NativeAdView adView, String adsType) {
        UtilsClass.syncRemoteConfigModel();
        remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (remoteConfigModel == null) {
            adView.setVisibility(GONE);
            return;
        }
        if (!Boolean.TRUE.equals(remoteConfigModel.isNativeShow()) || !isAdShow) {
            adView.setVisibility(GONE);
            return;
        }
        try {
            if (Integer.parseInt(remoteConfigModel.getAdsClick()) == 0) {
                adView.setVisibility(GONE);
                return;
            }
        } catch (Exception e) {
            adView.setVisibility(GONE);
            return;
        }

        ads_type_show = adsType == null ? "large" : adsType;
        contexts = context;

        if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
            AdmobNativeInPlace(context, adView);
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
            AdxNativeInPlace(context, adView);
        } else {
            adView.setVisibility(GONE);
        }
    }

    private static void bindNativeAdToExistingView(NativeAd nativeAd, NativeAdView adView) {
        adView.setVisibility(VISIBLE);
        populateUnifiedNativeAdView_full(nativeAd, adView, false);
    }

    private static void AdmobNativeInPlace(final Context context, final NativeAdView adView) {
        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds() != null
                    && !MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().isEmpty()
                    && MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().size() != array_pos) {
                fail_array_id = true;
                Ai_Preference.setAdmob_native_id(
                        MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().get(array_pos)
                );
                array_pos = array_pos + 1;
            } else {
                fail_array_id = false;
            }
        } catch (Exception e) {
            fail_array_id = false;
        }

        if (!fail_array_id) {
            adView.setVisibility(GONE);
            return;
        }

        adviewnative = Ai_Preference.getAdmob_native_id();

        AdLoader adLoader = new AdLoader.Builder(context, adviewnative)
                .forNativeAd(nativeAd -> {
                    array_pos = 0;
                    bindNativeAdToExistingView(nativeAd, adView);
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        adView.setVisibility(GONE);
                        AdmobNativeInPlace(context, adView);
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    private static void AdxNativeInPlace(final Context context, final NativeAdView adView) {
        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds() != null
                    && !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().isEmpty()
                    && MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().size() != adx_array_pos) {
                adx_fail_array_id = true;
                Ai_Preference.setAdx_native_id(
                        MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().get(adx_array_pos)
                );
                adx_array_pos = adx_array_pos + 1;
            } else {
                adx_fail_array_id = false;
            }
        } catch (Exception e) {
            adx_fail_array_id = false;
        }

        if (!adx_fail_array_id) {
            adView.setVisibility(GONE);
            return;
        }

        adviewnative = Ai_Preference.getAdx_native_id();

        AdLoader adLoader = new AdLoader.Builder(context, adviewnative)
                .forNativeAd(nativeAd -> {
                    adx_array_pos = 0;
                    bindNativeAdToExistingView(nativeAd, adView);
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        adView.setVisibility(GONE);
                        AdxNativeInPlace(context, adView);
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void Big_FB_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            FB_NativeAd(context, linearLayout, lnr_view, ln_mainview);
            return;
        }
        if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
            Log.d("NativeFull_Show", "fb loaded ");
            linearLayout.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(context);
            LinearLayout adView;
            if (ads_type_show.equalsIgnoreCase("large")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large, nativeAdLayout, false);
            } else if (ads_type_show.equalsIgnoreCase("large2")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large2, nativeAdLayout, false);
            } else if (ads_type_show.equalsIgnoreCase("medium")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium, nativeAdLayout, false);
            } else if (ads_type_show.equalsIgnoreCase("medium2")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium2, nativeAdLayout, false);
            } else if (ads_type_show.equalsIgnoreCase("mid_medium")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_mid_medium, nativeAdLayout, false);
            }else if (ads_type_show.equalsIgnoreCase("small2")) {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_small, nativeAdLayout, false);
            } else {
                adView = (LinearLayout) inflater.inflate(R.layout.fb_native_small, nativeAdLayout, false);
            }
            linearLayout.addView(adView);
            fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
            if (admobnativeAd != null) {
                NativeAdView adView = getDynamicLayoutByType(context, admobnativeAd, ads_type_show);
                lnr_view.setVisibility(GONE);
                ln_mainview.setVisibility(VISIBLE);
                linearLayout.setVisibility(VISIBLE);
                populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                linearLayout.removeAllViews();
                linearLayout.addView(adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view, ln_mainview);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view, ln_mainview);
        }
        FB_NativeAd(context, linearLayout, lnr_view, ln_mainview);
    }

    public static NativeAdView getDynamicLayoutByType(Context context, NativeAd nativeAd, String adsType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        boolean hasVideo = nativeAd.getMediaContent() != null && nativeAd.getMediaContent().hasVideoContent();
        boolean hasIcon = nativeAd.getIcon() != null;
        boolean hasBody = nativeAd.getBody() != null && !nativeAd.getBody().trim().isEmpty();
        boolean hasCta = nativeAd.getCallToAction() != null && !nativeAd.getCallToAction().trim().isEmpty();

        adsType = adsType == null ? "small" : adsType.toLowerCase();

        int layoutRes;
        float aspectRatio = 0f;
        if (nativeAd.getMediaContent() != null) {
            aspectRatio = nativeAd.getMediaContent().getAspectRatio();
        }

        if (hasVideo) {
            layoutRes = resolveVideoLayoutByAspectRatio(adsType, aspectRatio);
        } else if (hasIcon) {
            // Image-only layouts should be used ONLY for minimal ads (no body and no CTA).
            // If ad has body/cta, use the normal native layouts by requested type.
            if (!hasBody && !hasCta) {
                layoutRes = getImageLayout(adsType);
            } else {
                layoutRes = getVideoLayout(adsType, true);
            }
        } else {
            layoutRes = R.layout.admob_native_small;
        }

        return (NativeAdView) inflater.inflate(layoutRes, null, false);
    }

    private static int resolveVideoLayoutByAspectRatio(String adsType, float aspectRatio) {
        if (aspectRatio > 0f && !Float.isNaN(aspectRatio) && !Float.isInfinite(aspectRatio)) {
            if (aspectRatio < 0.85f) {
                return getVideoLayout(adsType, false);
            }
            if (aspectRatio <= 1.15f) {
                return getImageLayout(adsType);
            }
            return getVideoLayout(adsType, true);
        }
        return getVideoLayout(adsType, true);
    }

    private static int getVideoLayout(String adsType, boolean isAdLandscape) {
        if (isAdLandscape) {
            switch (adsType) {
                case "large":   return R.layout.admob_native_big;
                case "large2":  return R.layout.admob_native_big2;
                case "medium":  return R.layout.admob_native_medium;
                case "medium2": return R.layout.admob_native_medium2;
                default:        return R.layout.admob_native_small;
            }
        } else {
            switch (adsType) {
                case "large":   return R.layout.admob_large_side;
                case "large2":  return R.layout.admob_large_side2;
                case "medium":  return R.layout.admob_medium_side;
                case "medium2": return R.layout.admob_medium_side2;
                default:        return R.layout.admob_small_side;
            }
        }
    }

    private static int getImageLayout(String adsType) {
        switch (adsType) {
            case "large":   return R.layout.admob_large_image_only;
            case "large2":  return R.layout.admob_large_image_only2;
            case "medium":  return R.layout.admob_medium_image_only;
            case "medium2": return R.layout.admob_medium_image_only2;
            default:        return R.layout.admob_small_image_only;
        }
    }

    public static void Big_Admob_Show(Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
        if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
            if (loading_check) {
                loading_check = false;
                if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                    AdmobNativeFull(context, linearLayout, lnr_view, ln_mainview);
                } else {
                    AdxNativeFull(context, linearLayout, lnr_view, ln_mainview);
                }
            }
            return;
        }

        if (admobnativeAd != null) {
            NativeAdView adView = getDynamicLayoutByType(context, admobnativeAd, ads_type_show);
            lnr_view.setVisibility(GONE);
            ln_mainview.setVisibility(VISIBLE);
            linearLayout.setVisibility(VISIBLE);
            populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
            linearLayout.removeAllViews();
            linearLayout.addView(adView);
            Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
        } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
            if (fb_native_adpater != null && fb_native_adpater.isAdLoaded()) {
                LayoutInflater inflater = LayoutInflater.from(context);
                linearLayout.removeAllViews();
                LinearLayout adView;
                if (ads_type_show.equalsIgnoreCase("large")) {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large, nativeAdLayout, false);
                } else if (ads_type_show.equalsIgnoreCase("large2")) {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large2, nativeAdLayout, false);
                } else if (ads_type_show.equalsIgnoreCase("medium")) {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium, nativeAdLayout, false);
                } else if (ads_type_show.equalsIgnoreCase("medium2")) {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium2, nativeAdLayout, false);
                } else if (ads_type_show.equalsIgnoreCase("mid_medium")) {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_mid_medium, nativeAdLayout, false);
                } else {
                    adView = (LinearLayout) inflater.inflate(R.layout.fb_native_small, nativeAdLayout, false);
                }
                linearLayout.addView(adView);
                fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
                Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
            } else {
                ShowDirectCustom(context, linearLayout, lnr_view, ln_mainview);
            }
        } else {
            ShowDirectCustom(context, linearLayout, lnr_view, ln_mainview);
        }
        if (loading_check) {
            loading_check = false;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                AdmobNativeFull(context, linearLayout, lnr_view, ln_mainview);
            } else {
                AdxNativeFull(context, linearLayout, lnr_view, ln_mainview);
            }
        }
    }

    public static boolean fb_fail_array_id_native_Id = false;
    public static int fb_array_pos_native_Id = 0;

    public static void FB_NativeAd(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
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
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                    AdmobNativeFull(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                    AdxNativeFull(context, linearLayout, lnr_view, ln_mainview);
                }
            } else {
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (loading_check) {
                        loading_check = false;
                        showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                    }
                }
            }
            return;
        }

        fb_native_adpater = new com.facebook.ads.NativeAd(context, Ai_Preference.getFb_native_id());
        nativeAdListener = new NativeAdListener() {
            @Override
            public void onMediaDownloaded(Ad ad) {}

            @Override
            public void onError(Ad ad, AdError adError) {
                Log.d("NativeFull_Show", "fb error = " + adError.getErrorMessage());
                loading_check = true;
                FB_NativeAd(context, linearLayout, lnr_view, ln_mainview);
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
                        if (ads_type_show.equalsIgnoreCase("large")) {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large, nativeAdLayout, false);
                        } else if (ads_type_show.equalsIgnoreCase("large2")) {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_large2, nativeAdLayout, false);
                        } else if (ads_type_show.equalsIgnoreCase("medium")) {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium, nativeAdLayout, false);
                        } else if (ads_type_show.equalsIgnoreCase("medium2")) {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_medium2, nativeAdLayout, false);
                        } else if (ads_type_show.equalsIgnoreCase("mid_medium")) {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_mid_medium, nativeAdLayout, false);
                        } else {
                            adView = (LinearLayout) inflater.inflate(R.layout.fb_native_small, nativeAdLayout, false);
                        }
                        linearLayout.addView(adView);
                        fb_inflateAd_full(context, fb_native_adpater, linearLayout, lnr_view, adView);
                        Ads_Listing_Adapter.admob_nativehashmap.put(Ads_Listing_Adapter.pos, adView);
                    }
                }
            }

            @Override
            public void onAdClicked(Ad ad) {}

            @Override
            public void onLoggingImpression(Ad ad) {}
        };

        if (!fb_native_adpater.isAdLoaded()) {
            Log.d("NativeFull_Show", "fb  Loadding..");
            fb_native_adpater.loadAd(fb_native_adpater.buildLoadAdConfig().withAdListener(nativeAdListener).build());
        }
    }

    public static void fb_inflateAd_full(Context context, com.facebook.ads.NativeAd nativeAd, LinearLayout adViewContainer, LinearLayout load, LinearLayout adView) {
        load.setVisibility(GONE);
        adViewContainer.setVisibility(VISIBLE);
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
            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()), Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(context));
            nativeAdCallToAction.setBackground(gd);
            nativeAdCallToAction.setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
            ((View) adView.findViewById(R.id.ln_main_view)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor())));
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
        nativeAdCallToAction.setVisibility(nativeAd.hasCallToAction() ? VISIBLE : View.INVISIBLE);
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

    public static void AdmobNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds() != null && !MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().isEmpty() && MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().size() != array_pos) {
                fail_array_id = true;
                Ai_Preference.setAdmob_native_id(MyApp.ad_preferences.getRemoteConfig().getAdmobIds().getNativeAdIds().get(array_pos));
                array_pos = array_pos + 1;
            } else {
                fail_array_id = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!fail_array_id) {
            loading_check = true;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                    FB_NativeAd(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Adx")) {
                    AdxNativeFull(context, linearLayout, lnr_view, ln_mainview);
                }
            } else {
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (loading_check) {
                        loading_check = false;
                        showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                    }
                }
            }
            return;
        }

        adviewnative = "";
        adviewnative = Ai_Preference.getAdmob_native_id();

        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative).forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
            @Override
            public void onNativeAdLoaded(NativeAd nativeAd) {
                Log.e("NativeFull_Show11", "admob Native ad to load: ");
                loading_check = true;
                if (admobnativeAd != null) {
                    admobnativeAd = null;
                }
                admobnativeAd = nativeAd;
                array_pos = 0;
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (admobnativeAd != null) {
                        NativeAdView adView = getDynamicLayoutByType(context, admobnativeAd, ads_type_show);
                        lnr_view.setVisibility(GONE);
                        ln_mainview.setVisibility(VISIBLE);
                        linearLayout.setVisibility(VISIBLE);
                        populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                        Log.e("NativeFull_Show", "admob Native ad show : ");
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
                AdmobNativeFull(context, linearLayout, lnr_view, ln_mainview);
            }

            @Override
            public void onAdClicked() {}
        }).build();

        Log.e("NativeFull_Show", "admob Native ad to loading: ");
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static boolean adx_fail_array_id = false;
    public static int adx_array_pos = 0;

    public static void AdxNativeFull(final Context context, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
        try {
            if (MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds() != null && !MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().isEmpty() && MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().size() != adx_array_pos) {
                adx_fail_array_id = true;
                Ai_Preference.setAdx_native_id(MyApp.ad_preferences.getRemoteConfig().getAdxIds().getNativeAdIds().get(adx_array_pos));
                adx_array_pos = adx_array_pos + 1;
            } else {
                adx_fail_array_id = false;
            }
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!adx_fail_array_id) {
            loading_check = true;
            if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
                if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Facebook")) {
                    FB_NativeAd(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Custom") && remoteConfigModel.getAdsLoadType().equalsIgnoreCase("Load")) {
                    showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                } else if (remoteConfigModel.getFailAdsType().equalsIgnoreCase("Admob")) {
                    AdmobNativeFull(context, linearLayout, lnr_view, ln_mainview);
                }
            } else {
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (loading_check) {
                        loading_check = false;
                        showCustomBigNative(context, linearLayout, lnr_view, ln_mainview);
                    }
                }
            }
            return;
        }

        adviewnative = "";
        adviewnative = Ai_Preference.getAdx_native_id();

        AdLoader.Builder builder = new AdLoader.Builder(context, adviewnative).forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
            @Override
            public void onNativeAdLoaded(NativeAd nativeAd) {
                Log.e("NativeFull_Show11", "admob Native ad to load: ");
                loading_check = true;
                if (admobnativeAd != null) {
                    admobnativeAd = null;
                }
                admobnativeAd = nativeAd;
                adx_array_pos = 0;
                if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                    if (admobnativeAd != null) {
                        Log.d("NativeFull_Show1", "admobNativeIds_array show");
                        NativeAdView adView = getDynamicLayoutByType(context, admobnativeAd, ads_type_show);
                        lnr_view.setVisibility(GONE);
                        ln_mainview.setVisibility(VISIBLE);
                        linearLayout.setVisibility(VISIBLE);
                        populateUnifiedNativeAdView_full(admobnativeAd, adView, false);
                        Log.e("NativeFull_Show", "admob Native ad show : ");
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
                AdxNativeFull(context, linearLayout, lnr_view, ln_mainview);
            }

            @Override
            public void onAdClicked() {}
        }).build();

        Log.e("NativeFull_Show", "admob Native ad to loading: ");
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void populateUnifiedNativeAdView_full(NativeAd nativeAd, NativeAdView adView, boolean flag) {
        com.google.android.gms.ads.nativead.MediaView mediaView = adView.findViewById(R.id.ad_media);

        adView.setMediaView(mediaView);
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        if (button_type) {
            adView.findViewById(R.id.ad_call_to_action_top).setVisibility(VISIBLE);
            adView.findViewById(R.id.ad_call_to_action).setVisibility(GONE);
            adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action_top));
        } else {
            adView.findViewById(R.id.ad_call_to_action_top).setVisibility(GONE);
            adView.findViewById(R.id.ad_call_to_action).setVisibility(VISIBLE);
            adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        }

        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());

        try {
            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()), Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(adView.getContext()));
            ((TextView) adView.getCallToActionView()).setBackground(gd);
            ((TextView) adView.getCallToActionView()).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
            ((View) adView.findViewById(R.id.ln_main_view)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor())));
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
            adView.getBodyView().setVisibility(VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(VISIBLE);
            ((TextView) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (adView.getIconView() != null) {
            if (nativeAd.getIcon() == null) {
                adView.getIconView().setVisibility(GONE);
            } else {
                ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
                adView.getIconView().setVisibility(VISIBLE);
            }
        }

        if (nativeAd.getPrice() == null) {
            adView.getPriceView().setVisibility(GONE);
        } else {
            adView.getPriceView().setVisibility(VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }

        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.INVISIBLE);
        } else {
            adView.getStoreView().setVisibility(VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

        if (nativeAd.getStarRating() == null) {
            if (flag) {
                adView.getStarRatingView().setVisibility(GONE);
            } else {
                adView.getStarRatingView().setVisibility(GONE);
            }
        } else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            if (flag) {
                adView.getStarRatingView().setVisibility(GONE);
            } else {
                adView.getStarRatingView().setVisibility(VISIBLE);
            }
        }

        if (nativeAd.getAdvertiser() == null) {
            if (flag) {
                adView.getAdvertiserView().setVisibility(GONE);
            } else {
                adView.getAdvertiserView().setVisibility(GONE);
            }
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            if (flag) {
                adView.getAdvertiserView().setVisibility(GONE);
            } else {
                adView.getAdvertiserView().setVisibility(VISIBLE);
            }
        }

        adView.setNativeAd(nativeAd);
        AdFontUtils.applyRajdhani(adView);

        MediaContent vc = nativeAd.getMediaContent();
        View mediaContainer = adView.findViewById(R.id.media_container);
        if (mediaView != null) {
            // MediaView default bg is solid black — never leave an empty reserved strip.
            mediaView.setBackgroundColor(Color.TRANSPARENT);
            final boolean hasMainImage = vc != null && vc.getMainImage() != null;
            final boolean hasVideo = vc != null && vc.hasVideoContent();

            if (!hasMainImage && !hasVideo) {
                if (mediaContainer != null) {
                    mediaContainer.setVisibility(GONE);
                } else {
                    mediaView.setVisibility(GONE);
                }
            } else {
                mediaView.setVisibility(VISIBLE);
                if (mediaContainer != null) mediaContainer.setVisibility(VISIBLE);
                mediaView.setImageScaleType(ImageView.ScaleType.CENTER_CROP);
                mediaView.post(() -> forceFillMediaView(mediaView));
                if (hasVideo
                        && nativeAd.getMediaContent() != null
                        && nativeAd.getMediaContent().getVideoController() != null) {
                    nativeAd.getMediaContent().getVideoController().setVideoLifecycleCallbacks(
                            new VideoController.VideoLifecycleCallbacks() {
                                @Override
                                public void onVideoEnd() {
                                    super.onVideoEnd();
                                }
                            });
                }
                // Some creatives claim media but never paint → collapse black hole.
                mediaView.postDelayed(() -> {
                    if (hasMainImage) return;
                    if (mediaView.getChildCount() == 0) {
                        if (mediaContainer != null) {
                            mediaContainer.setVisibility(GONE);
                        } else {
                            mediaView.setVisibility(GONE);
                        }
                        return;
                    }
                    View child = mediaView.getChildAt(0);
                    if (child instanceof ImageView) {
                        android.graphics.drawable.Drawable d = ((ImageView) child).getDrawable();
                        if (d == null) {
                            if (mediaContainer != null) {
                                mediaContainer.setVisibility(GONE);
                            } else {
                                mediaView.setVisibility(GONE);
                            }
                        }
                    }
                }, 450);
            }
        }
    }

    private static void forceFillMediaView(com.google.android.gms.ads.nativead.MediaView mediaView) {
        try {
            if (mediaView == null) {
                return;
            }

            ViewGroup.LayoutParams rootLp = mediaView.getLayoutParams();
            if (rootLp != null) {
                if (rootLp.width == ViewGroup.LayoutParams.WRAP_CONTENT) {
                    rootLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                }
                mediaView.setLayoutParams(rootLp);
            }

            mediaView.setImageScaleType(ImageView.ScaleType.CENTER_CROP);

            if (mediaView.getChildCount() > 0) {
                View child = mediaView.getChildAt(0);
                if (child != null) {
                    ViewGroup.LayoutParams childLp = child.getLayoutParams();
                    if (childLp != null) {
                        childLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                        childLp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                        child.setLayoutParams(childLp);
                    }
                    if (child instanceof ImageView) {
                        ((ImageView) child).setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                }
            }

            mediaView.requestLayout();
            mediaView.invalidate();
        } catch (Exception ignored) {}
    }

    private static int currentNativeAdIndex = 0;

    public static void showCustomBigNative(final Context activity, final LinearLayout linearLayout, final LinearLayout lnr_view, LinearLayout ln_mainview) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        if (remoteConfigModel == null) {
            if (lnr_view != null) lnr_view.setVisibility(GONE);
            if (linearLayout != null) linearLayout.setVisibility(GONE);
            if (ln_mainview != null) ln_mainview.setVisibility(GONE);
            return;
        }
        if (UtilsClass.isCustomAdsType("Open")) {
            lnr_view.setVisibility(GONE);
            linearLayout.setVisibility(GONE);
            ln_mainview.setVisibility(GONE);
            return;
        }
        if (!Boolean.TRUE.equals(remoteConfigModel.isNativeShow())) {
            lnr_view.setVisibility(GONE);
            linearLayout.setVisibility(GONE);
            ln_mainview.setVisibility(GONE);
            return;
        }
        lnr_view.setVisibility(GONE);
        ln_mainview.setVisibility(VISIBLE);
        linearLayout.setVisibility(VISIBLE);

        View view;
        if (ads_type_show.equalsIgnoreCase("large")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_big, null, false);
        } else if (ads_type_show.equalsIgnoreCase("large2")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_big2, null, false);
        } else if (ads_type_show.equalsIgnoreCase("medium")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_medium, null, false);
        } else if (ads_type_show.equalsIgnoreCase("medium2")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_medium2, null, false);
        } else if (ads_type_show.equalsIgnoreCase("mid_medium")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_mid_medium, null, false);
        } else if (ads_type_show.equalsIgnoreCase("small2")) {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_small_2, null, false);
        } else {
            view = LayoutInflater.from(activity).inflate(R.layout.custom_native_small, null, false);
        }
        AdFontUtils.applyRajdhani(view);

        try {
            assert remoteConfigModel != null;
            int[] colors = {Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor()), Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonColor2())};
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
            gd.setCornerRadius(UtilsClass.buttonCornerRadiusPx(activity));
            ((TextView) view.findViewById(R.id.btn_install_top)).setBackground(gd);
            ((TextView) view.findViewById(R.id.btn_install_top)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
            ((TextView) view.findViewById(R.id.btn_install)).setBackground(gd);
            ((TextView) view.findViewById(R.id.btn_install)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getButtonFontColor()));
            ((LinearLayout) view.findViewById(R.id.ln_mainview)).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(remoteConfigModel.getNativeAdConfig().getBackgroundColor())));
            ((TextView) view.findViewById(R.id.tv_appname)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
            ((TextView) view.findViewById(R.id.tv_desc)).setTextColor(Color.parseColor(remoteConfigModel.getNativeAdConfig().getFontColor()));
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        CustomAdsConfig nativeAds = remoteConfigModel.getCustomAdsConfig();
        int adListSize;

        if (ads_type_show.equalsIgnoreCase("large")) {
            adListSize = nativeAds.getNativeImageLarge().size();
        } else if (ads_type_show.equalsIgnoreCase("large2")) {
            adListSize = nativeAds.getNativeImageLarge().size();
        } else if (ads_type_show.equalsIgnoreCase("medium")) {
            adListSize = nativeAds.getNativeImageMedium().size();
        } else if (ads_type_show.equalsIgnoreCase("medium2")) {
            adListSize = nativeAds.getNativeImageMedium().size();
        } else {
            adListSize = nativeAds.getNativeImageSmall().size();
        }

        if (currentNativeAdIndex >= adListSize) {
            currentNativeAdIndex = 0;
        }
        int i1 = currentNativeAdIndex;
        currentNativeAdIndex++;
        String imageUrl;
        if (ads_type_show.equalsIgnoreCase("large")) {
            imageUrl = nativeAds.getNativeImageLarge().get(i1);
        } else if (ads_type_show.equalsIgnoreCase("large2")) {
            imageUrl = nativeAds.getNativeImageLarge().get(i1);
        } else if (ads_type_show.equalsIgnoreCase("medium")) {
            imageUrl = nativeAds.getNativeImageMedium().get(i1);
        } else if (ads_type_show.equalsIgnoreCase("medium2")) {
            imageUrl = nativeAds.getNativeImageMedium().get(i1);
        } else {
            imageUrl = nativeAds.getNativeImageSmall().get(i1);
        }

        imageLoading(imageUrl, view.findViewById(R.id.img_banner));
        ((TextView) view.findViewById(R.id.btn_install_top)).setText(nativeAds.getButtonText().get(i1));
        ((TextView) view.findViewById(R.id.btn_install)).setText(nativeAds.getButtonText().get(i1));
        Glide.with(activity).load(nativeAds.getRoundImage().get(i1)).into((ImageView) view.findViewById(R.id.img_logo));
        ((TextView) view.findViewById(R.id.tv_appname)).setText(nativeAds.getHeadline().get(i1));
        ((TextView) view.findViewById(R.id.tv_desc)).setText(nativeAds.getDescription().get(i1));

        ((LinearLayout) view.findViewById(R.id.ln_mainview)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click");
            }
        });

        if (button_type) {
            view.findViewById(R.id.btn_install_top).setVisibility(VISIBLE);
            view.findViewById(R.id.btn_install).setVisibility(GONE);
            view.findViewById(R.id.btn_install_top).setOnClickListener(v -> CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click"));
        } else {
            view.findViewById(R.id.btn_install_top).setVisibility(GONE);
            view.findViewById(R.id.btn_install).setVisibility(VISIBLE);
            view.findViewById(R.id.btn_install).setOnClickListener(v -> CustomTabLinkOpen.openLink(activity, UtilsClass.getRandomRedirectLink(MyApp.ad_preferences.getRemoteConfig().getCustomLinks().getNativeRedirectLink()), "Native_click"));
        }

        if (linearLayout != null) {
            linearLayout.removeAllViews();
        }
        linearLayout.addView(view);
    }

    public static void imageLoading(String imageUrl, ImageView imageView) {
        if (imageUrl != null && imageUrl.toLowerCase().endsWith(".gif")) {
            Glide.with(imageView.getContext()).asGif().load(imageUrl).into(imageView);
        } else {
            imageView.setScaleType(ImageView.ScaleType.FIT_XY);
            Glide.with(imageView.getContext()).load(imageUrl).into(imageView);
        }
    }
}