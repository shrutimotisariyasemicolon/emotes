package com.addsdemo.mysdk.ADPrefrences;

import android.content.Context;
import android.content.SharedPreferences;

public class Ai_Preference {

    private static final String admob_native_id =  "admob_native_id";
    private static final String adx_native_id =  "adx_native_id";
    private static final String fb_native_id =  "fb_native_id";
    private static final String yan_native_id =  "yan_native_id";

    private static final String admob_interstitialAd_id =  "admob_interstitialAd_id";
    private static final String adx_interstitialAd_id =  "adx_interstitialAd_id";
    private static final String fb_interstitialAd_id =  "fb_interstitialAd_id";
    private static final String yan_interstitialAd_id =  "yan_interstitialAd_id";

    private static final String admob_BannerAd_id =  "admob_BannerAd_id";
    private static final String fb_BannerAd_id =  "fb_BannerAd_id";
    private static final String yan_BannerAd_id =  "yan_BannerAd_id";

    private static SharedPreferences get() {
        return MyApp.getInstance().getSharedPreferences(
                "AppController", Context.MODE_PRIVATE);
    }


    public static void setAdmob_native_id(String value) {
        get().edit().putString(admob_native_id, value).apply();
    }

    public static String getAdmob_native_id() {
        return get().getString(admob_native_id, "");
    }


    public static void setAdx_native_id(String value) {
        get().edit().putString(adx_native_id, value).apply();
    }

    public static String getAdx_native_id() {
        return get().getString(adx_native_id, "");
    }


    public static void setFb_native_id(String value) {
        get().edit().putString(fb_native_id, value).apply();
    }
    public static String getFb_native_id() {
        return get().getString(fb_native_id, "");
    }


    public static void setYan_native_id(String value) {
        get().edit().putString(yan_native_id, value).apply();
    }
    public static String getYan_native_id() {
        return get().getString(yan_native_id, "");
    }


    public static void setAdmob_interstitialAd_id(String value) {
        get().edit().putString(admob_interstitialAd_id, value).apply();
    }

    public static String getAdmob_interstitialAd_id() {
        return get().getString(admob_interstitialAd_id, "");
    }

    public static void setAdx_interstitialAd_id(String value) {
        get().edit().putString(adx_interstitialAd_id, value).apply();
    }

    public static String getAdx_interstitialAd_id() {
        return get().getString(adx_interstitialAd_id, "");
    }


    public static void setFb_interstitialAd_id(String value) {
        get().edit().putString(fb_interstitialAd_id, value).apply();
    }

    public static String getFb_interstitialAd_id() {
        return get().getString(fb_interstitialAd_id, "");
    }

    public static void setYan_interstitialAd_id(String value) {
        get().edit().putString(yan_interstitialAd_id, value).apply();
    }

    public static String getYan_interstitialAd_id() {
        return get().getString(yan_interstitialAd_id, "");
    }



    public static void setAdmob_BannerAd_id(String value) {
        get().edit().putString(admob_BannerAd_id, value).apply();
    }

    public static String getAdmob_BannerAd_id() {
        return get().getString(admob_BannerAd_id, "");
    }


    public static void setFB_BannerAd_id(String value) {
        get().edit().putString(fb_BannerAd_id, value).apply();
    }

    public static String getFB_BannerAd_id() {
        return get().getString(fb_BannerAd_id, "");
    }

    public static void setYan_BannerAd_id(String value) {
        get().edit().putString(yan_BannerAd_id, value).apply();
    }

    public static String getYan_BannerAd_id() {
        return get().getString(yan_BannerAd_id, "");
    }

    private static final String app_open_id =  "app_open_id";
    private static final String app_open_id2 =  "app_open_id2";


    public static void setApp_open_id(String value) {
        get().edit().putString(app_open_id, value).apply();
    }
    public static void setApp_open_id2(String value) {
        get().edit().putString(app_open_id2, value).apply();
    }

    public static String getApp_open_id() {
        return get().getString(app_open_id, "");
    }
    public static String getApp_open_id2() {
        return get().getString(app_open_id2, "");
    }

}
