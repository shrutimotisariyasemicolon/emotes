package com.addsdemo.mysdk.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import androidx.browser.customtabs.CustomTabsIntent;

import com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial;
import com.addsdemo.mysdk.ADPrefrences.MyApp;
import com.addsdemo.mysdk.ADPrefrences.Premium_Utils;
import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.AdConfigModel;
import com.addsdemo.mysdk.model.RemoteConfigModel;

import java.util.Random;


public class CustomTabLinkOpen {
    public static void openLinkForResult(Activity activity, String url, String source, int requestCode) {
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        CustomTabsIntent customTabsIntent = builder.build();

        Intent intent = customTabsIntent.intent;
        intent.setData(Uri.parse(url));
        activity.startActivityForResult(intent, requestCode);
    }



    public static void openLink(Context context, String url, String url_redirectionType) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

        try {

            Log.d("openLinkConfig", "adFlow :-  13.5"+url);
            Log.d("TAG12345789", "openLink: " + url);

            if (url.equals("No links available") || url.isEmpty()) {
                if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                }
                Ads_Interstitial.abortPendingCustomTabRedirect();
                return;
            }

            MyApp.dontShowAppOpen = true;
            MyApp.interstitial_show = true;

            Intent intent = new Intent("android.intent.action.VIEW");
            Bundle bundle = new Bundle();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                bundle.putBinder("android.support.customtabs.extra.SESSION", (IBinder) null);
            }
            Log.d("linkColor123",remoteConfigModel.getCustomLinks().getLinkColor());
            int toolbarColor = Color.parseColor(remoteConfigModel.getCustomLinks().getLinkColor());
            intent.putExtras(bundle);
            intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", toolbarColor);
            intent.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", true);
            intent.setPackage("com.android.chrome");
            intent.setData(Uri.parse(url));
            context.startActivity(intent, (Bundle) null);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                        Premium_Utils.DismissFullScreenDialog();
                    }
                }
            }, 500);
        } catch (Exception e) {
            e.printStackTrace();
            Ads_Interstitial.abortPendingCustomTabRedirect();

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                        Premium_Utils.DismissFullScreenDialog();
                    }
                }
            }, 500);
        }
    }

    public static void openLink1(Context context, String url, String url_redirectionType) {
        RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

        try {
            Log.d("openLink1", "adFlow :-  13.5"+url);
            Log.d("TAG12345789", "openLink1: " + url);

            if (url.equals("No links available") || url.isEmpty()) {
                if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                    Premium_Utils.DismissFullScreenDialog();
                }
                return;
            }



            Intent intent = new Intent("android.intent.action.VIEW");
            Bundle bundle = new Bundle();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                bundle.putBinder("android.support.customtabs.extra.SESSION", (IBinder) null);
            }
            int toolbarColor = Color.parseColor(remoteConfigModel.getCustomLinks().getLinkColor());
            intent.putExtras(bundle);
            intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", toolbarColor);
            intent.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", true);
            intent.setPackage("com.android.chrome");
            intent.setData(Uri.parse(url));
            context.startActivity(intent, (Bundle) null);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                        Premium_Utils.DismissFullScreenDialog();
                    }
                }
            }, 500);
        } catch (Exception e) {
            e.printStackTrace();
//            Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//            context.startActivity(fallbackIntent);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (remoteConfigModel.getAdsLoadType().equals("Load")) {
                        Premium_Utils.DismissFullScreenDialog();
                    }
                }
            }, 500);
        }
    }


    private static String getAvailableBrowserPackage(Context context, String preferredBrowserPackage) {
        PackageManager packageManager = context.getPackageManager();

        // Check for the preferred browser package first (e.g., Chrome)
        if (isPackageInstalled(preferredBrowserPackage, packageManager)) {
            return preferredBrowserPackage;
        }

        // If Chrome is not installed, check for other popular browsers
        String[] otherBrowsers = {
                "org.mozilla.firefox",          // Firefox
                "com.microsoft.emmx",           // Microsoft Edge
                "com.opera.browser",            // Opera
                "com.sec.android.app.sbrowser" // Samsung Internet
        };

        for (String browser : otherBrowsers) {
            if (isPackageInstalled(browser, packageManager)) {
                return browser;
            }
        }

        // Return null if no browser package is found
        return null;
    }

    // Utility method to check if a package is installed
    private static boolean isPackageInstalled(String packageName, PackageManager packageManager) {
        try {
            packageManager.getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }


    private static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        // Create a bitmap with the same size as the drawable
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }
}
