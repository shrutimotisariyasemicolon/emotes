package com.example.emoteslab

import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.addsdemo.mysdk.utils.CustomTabLinkOpen
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.ads.NativeAdHelper

/**
 * Shared activity base — SkinLab / SS-055 MySDK ad contracts.
 * Back interstitial via [Ads_Interstitial.BackshowAds_full] when [enableBackInterstitial].
 * Settings (if added) must set [enableBackInterstitial] = false.
 */
open class BaseActivity : AppCompatActivity() {

    /** Home exit / Settings override this. */
    protected open val enableBackInterstitial: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!enableBackInterstitial) {
                        finish()
                        return
                    }
                    val remoteConfig = MyApp.ad_preferences?.getRemoteConfig()
                    if (MyApp.isAdShow && remoteConfig?.isInterShow == true) {
                        Ads_Interstitial.BackshowAds_full(
                            this@BaseActivity,
                            Ads_Interstitial.OnFinishAds { shown ->
                                if (!isFinishing && !isDestroyed) finish()
                                if (shown &&
                                    remoteConfig.isOnAdRedirect &&
                                    MyApp.isAdShow &&
                                    !isFinishing &&
                                    !isDestroyed
                                ) {
                                    CustomTabLinkOpen.openLink(
                                        this@BaseActivity,
                                        UtilsClass.getRandomRedirectLink(
                                            MyApp.ad_preferences
                                                ?.getRemoteConfig()
                                                ?.customLinks
                                                ?.interRedirectLink
                                        ),
                                        "inter_click"
                                    )
                                }
                            }
                        )
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    protected fun showNativeAd(container: LinearLayout?, adsType: String = "large") {
        NativeAdHelper.show(this, container, adsType)
    }

    protected fun showNativeAd(
        container: LinearLayout?,
        placementIndex: Int,
        adsType: String = "large"
    ) {
        NativeAdHelper.show(this, container, adsType, placementIndex)
    }
}
