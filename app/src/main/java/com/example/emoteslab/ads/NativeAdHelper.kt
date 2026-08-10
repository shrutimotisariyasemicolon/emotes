package com.example.emoteslab.ads

import android.app.Activity
import android.view.View
import android.widget.LinearLayout
import com.addsdemo.mysdk.ADPrefrences.Ads_Listing_Adapter
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.addsdemo.mysdk.ADPrefrences.NativeAds_Class
import com.addsdemo.mysdk.utils.UtilsClass
import com.addsdemo.mysdk.R as MysdkR

/**
 * SS-055 / SkinLab ShowNativeAd pattern —
 * [NativeAds_Class.NativeFull_Show](activity, llnative_full, llline_full, container, adsType)
 */
object NativeAdHelper {

    @JvmStatic
    fun prepareNativePageGate() {
        UtilsClass.syncRemoteConfigModel()
        MyApp.ad_preferences?.getRemoteConfig()?.nativeByPage?.toIntOrNull()?.let {
            NativeAds_Class.native_by_page = it
        }
    }

    @JvmStatic
    fun isNativeEnabled(): Boolean {
        val rc = MyApp.ad_preferences?.getRemoteConfig() ?: return false
        return MyApp.isAdShow && rc.isNativeShow == true
    }

    @JvmStatic
    @JvmOverloads
    fun show(
        activity: Activity,
        container: LinearLayout?,
        adsType: String = "large"
    ) {
        if (container == null) return
        if (!isNativeEnabled()) {
            container.visibility = View.GONE
            return
        }
        prepareNativePageGate()
        val nativeFull = container.findViewById<LinearLayout>(MysdkR.id.llnative_full) ?: return
        val lineFull = container.findViewById<LinearLayout>(MysdkR.id.llline_full) ?: return
        lineFull.visibility = View.VISIBLE
        nativeFull.visibility = View.GONE
        container.visibility = View.VISIBLE
        NativeAds_Class.NativeFull_Show(activity, nativeFull, lineFull, container, adsType)
    }

    /** SS-080 multi-slot: [placementIndex] → nativeAdIds[index]. */
    @JvmStatic
    fun show(
        activity: Activity,
        container: LinearLayout?,
        adsType: String,
        placementIndex: Int
    ) {
        if (container == null) return
        if (!isNativeEnabled()) {
            container.visibility = View.GONE
            return
        }
        prepareNativePageGate()
        val nativeFull = container.findViewById<LinearLayout>(MysdkR.id.llnative_full) ?: return
        val lineFull = container.findViewById<LinearLayout>(MysdkR.id.llline_full) ?: return
        lineFull.visibility = View.VISIBLE
        nativeFull.visibility = View.GONE
        container.visibility = View.VISIBLE
        NativeAds_Class.NativeFull_Show(
            activity,
            nativeFull,
            lineFull,
            container,
            adsType,
            placementIndex
        )
    }

    @JvmStatic
    @JvmOverloads
    fun showListing(
        activity: Activity,
        container: LinearLayout?,
        adsType: String = "large",
        position: Int
    ) {
        if (container == null) return
        if (!isNativeEnabled()) {
            container.visibility = View.GONE
            container.layoutParams = container.layoutParams?.apply { height = 0 }
            return
        }
        UtilsClass.syncRemoteConfigModel()
        val rc = MyApp.ad_preferences?.getRemoteConfig() ?: return
        Ads_Listing_Adapter.remoteConfigModel = rc
        val nativeFull = container.findViewById<LinearLayout>(MysdkR.id.llnative_full) ?: return
        val lineFull = container.findViewById<LinearLayout>(MysdkR.id.llline_full) ?: return
        Ads_Listing_Adapter.NativeFull_Show(
            activity,
            nativeFull,
            lineFull,
            container,
            adsType,
            position
        )
    }
}
