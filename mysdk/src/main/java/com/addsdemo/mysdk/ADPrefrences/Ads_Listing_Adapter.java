package com.addsdemo.mysdk.ADPrefrences;

import static com.addsdemo.mysdk.ADPrefrences.MyApp.isAdShow;
import static com.addsdemo.mysdk.ADPrefrences.OnBoarding_NativeAds_Class.Big_FB_Show;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.addsdemo.mysdk.model.RemoteConfigModel;
import com.google.android.gms.ads.nativead.NativeAdView;

import java.util.HashMap;

public class Ads_Listing_Adapter {
    public static int pos = 0;
    public static HashMap<Integer, View> admob_nativehashmap = new HashMap();
    public static NativeAdView adView;
    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

    public Ads_Listing_Adapter() {
    }

    public static void NativeFull_Show(Context context, LinearLayout lnr_view, LinearLayout lnr_load,LinearLayout llview, String ads_type_show, int position) {
        pos = position;
        NativeAds_Class. ads_type_show = ads_type_show;
        if (remoteConfigModel == null) {
            remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();
        }
        boolean nativeOff = remoteConfigModel == null
                || !Boolean.TRUE.equals(remoteConfigModel.isNativeShow())
                || !isAdShow;
        int adsClick = 0;
        try {
            adsClick = Integer.parseInt(remoteConfigModel != null ? remoteConfigModel.getAdsClick() : "0");
        } catch (Exception ignored) {
            adsClick = 0;
        }
        if (nativeOff || adsClick == 0) {
            lnr_view.setVisibility(View.GONE);
            lnr_load.setVisibility(View.GONE);
            llview.setVisibility(View.GONE);
            return;
        } else if (admob_nativehashmap != null && admob_nativehashmap.get(position) != null) {
            try {
                if (((View) admob_nativehashmap.get(position)).getParent() != null) {
                    ((ViewGroup) ((View) admob_nativehashmap.get(position)).getParent()).removeView((View) admob_nativehashmap.get(position));
                }
            } catch (Exception var6) {
                var6.printStackTrace();
            }

            try {
                Store_NativeFull_Show(context, lnr_view, lnr_load,llview, position);
            } catch (Exception var5) {
                var5.printStackTrace();
            }
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Admob") || remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Adx")) {
            if (remoteConfigModel.getNativeLoadType().equalsIgnoreCase("Load")) {
                if (NativeAds_Class.loading_check) {
                    NativeAds_Class.loading_check = false;
                    NativeAds_Class.ads_type_show = ads_type_show;
                    NativeAds_Class.AdmobNativeFull(context, lnr_view, lnr_load,llview);
                }
            } else {
                NativeAds_Class.ads_type_show = ads_type_show;
                NativeAds_Class.Big_Admob_Show(context, lnr_view, lnr_load,llview);
            }
        } else if (remoteConfigModel.getNativeAdsType().equalsIgnoreCase("Facebook")) {
            Big_FB_Show(context, lnr_view, lnr_load);
        } else {
            NativeAds_Class.ShowDirectCustom(context, lnr_view, lnr_load,llview);
        }

    }

    public static void Store_NativeFull_Show(Context context, LinearLayout lnr_view, LinearLayout lnr_load,LinearLayout llview, int position) {
        if (admob_nativehashmap.get(position) != null) {
            lnr_view.removeAllViews();
            lnr_load.setVisibility(View.GONE);
            llview.setVisibility(View.GONE);
            lnr_view.setVisibility(View.VISIBLE);
            Log.e("NativeFull_Show", "admob Native ad show : ");
            lnr_view.addView((View) admob_nativehashmap.get(position));
        } else {
            lnr_load.setVisibility(View.GONE);
            llview.setVisibility(View.GONE);
            lnr_view.setVisibility(View.GONE);
        }

    }
}
