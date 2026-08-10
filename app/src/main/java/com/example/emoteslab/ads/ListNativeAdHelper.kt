package com.example.emoteslab.ads

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.addsdemo.mysdk.ADPrefrences.NativeAds_Class
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.R

/**
 * ff_071 / SkinLab sequential listing natives — one AdMob load at a time.
 */
object ListNativeAdHelper {

    private val pendingAds = mutableListOf<LinearLayout>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var nextLoadRunnable: Runnable? = null

    const val DEFAULT_AD_INTERVAL = 2
    const val TRENDING_AD_INTERVAL = 4
    const val TABLET_GRID_AD_INTERVAL = 3
    const val PHONE_GRID_ROW_SIZE = 2

    /** 1-col lists (tips): first ad after 1 row, then every 2 rows. */
    const val LIST_FIRST_AD_AFTER = 1
    const val LIST_AD_INTERVAL = 2

    fun gridAdInterval(screenWidthDp: Int): Int =
        if (screenWidthDp >= 600) TABLET_GRID_AD_INTERVAL else TRENDING_AD_INTERVAL

    fun gridFirstAdAfter(screenWidthDp: Int): Int =
        if (screenWidthDp >= 600) TABLET_GRID_AD_INTERVAL else PHONE_GRID_ROW_SIZE

    fun shouldInsertAfterCard(
        cardIndex: Int,
        totalCards: Int,
        interval: Int = DEFAULT_AD_INTERVAL,
        firstAdAfter: Int = interval
    ): Boolean {
        if (interval <= 0 || firstAdAfter <= 0) return false
        if (cardIndex >= totalCards - 1) return false
        val n = cardIndex + 1
        if (n == firstAdAfter) return true
        if (n < firstAdAfter) return false
        return (n - firstAdAfter) % interval == 0
    }

    fun insertInLinearList(
        parent: LinearLayout,
        inflater: LayoutInflater,
        topGapPx: Int,
        horizontalMarginPx: Int = 0
    ): LinearLayout {
        val adContainer = inflater.inflate(
            R.layout.include_native_ad_container,
            parent,
            false
        ) as LinearLayout
        adContainer.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = topGapPx
            bottomMargin = topGapPx
            marginStart = horizontalMarginPx
            marginEnd = horizontalMarginPx
        }
        showNativePlaceholder(adContainer)
        parent.addView(adContainer)
        pendingAds.add(adContainer)
        return adContainer
    }

    fun enqueueExisting(container: LinearLayout?) {
        if (container == null) return
        if (!NativeAdHelper.isNativeEnabled()) {
            container.visibility = View.GONE
            return
        }
        showNativePlaceholder(container)
        pendingAds.add(container)
    }

    fun finishInsertions(activity: Activity) {
        if (pendingAds.isEmpty()) return
        if (!NativeAdHelper.isNativeEnabled()) {
            pendingAds.forEach { it.visibility = View.GONE }
            pendingAds.clear()
            return
        }
        nextLoadRunnable?.let { mainHandler.removeCallbacks(it) }
        nextLoadRunnable = null
        val containers = pendingAds.toList()
        pendingAds.clear()
        NativeAds_Class.loading_check = true
        loadAdsSequentially(activity, containers, 0)
    }

    private fun loadAdsSequentially(
        activity: Activity,
        containers: List<LinearLayout>,
        index: Int
    ) {
        if (index >= containers.size || activity.isFinishing || activity.isDestroyed) return
        prepareNativePageGate()
        showNativeAd(activity, containers[index], "large", index)
        if (index + 1 >= containers.size) return
        scheduleNextAdLoad(activity, containers, index)
    }

    private fun scheduleNextAdLoad(
        activity: Activity,
        containers: List<LinearLayout>,
        index: Int
    ) {
        val container = containers[index]
        val shimmer = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llline_full)
        val nativeSlot = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llnative_full)

        var finished = false
        fun loadNext() {
            if (finished) return
            finished = true
            nextLoadRunnable?.let { mainHandler.removeCallbacks(it) }
            nextLoadRunnable = null
            NativeAds_Class.loading_check = true
            loadAdsSequentially(activity, containers, index + 1)
        }

        if (shimmer != null && nativeSlot != null && isSlotReady(shimmer, nativeSlot)) {
            mainHandler.post { loadNext() }
            return
        }

        val observer = object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (shimmer == null || nativeSlot == null) return
                if (isSlotReady(shimmer, nativeSlot)) {
                    container.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    loadNext()
                }
            }
        }
        container.viewTreeObserver.addOnGlobalLayoutListener(observer)

        val timeout = Runnable {
            container.viewTreeObserver.removeOnGlobalLayoutListener(observer)
            loadNext()
        }
        nextLoadRunnable = timeout
        mainHandler.postDelayed(timeout, MAX_AD_WAIT_MS)
    }

    private fun isSlotReady(shimmer: LinearLayout, nativeSlot: LinearLayout): Boolean =
        shimmer.visibility == View.GONE || nativeSlot.childCount > 0

    private fun prepareNativePageGate() {
        UtilsClass.syncRemoteConfigModel()
        MyApp.ad_preferences?.getRemoteConfig()?.nativeByPage?.toIntOrNull()?.let {
            NativeAds_Class.native_by_page = it
        }
    }

    private fun showNativePlaceholder(container: LinearLayout) {
        val lllineFull = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llline_full)
            ?: return
        val llnativeFull = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llnative_full)
            ?: return
        container.visibility = View.VISIBLE
        lllineFull.visibility = View.VISIBLE
        llnativeFull.visibility = View.GONE
    }

    private fun showNativeAd(
        activity: Activity,
        container: LinearLayout,
        adType: String,
        placementIndex: Int
    ) {
        prepareNativePageGate()
        val lllineFull = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llline_full)
            ?: return
        val llnativeFull = container.findViewById<LinearLayout>(com.addsdemo.mysdk.R.id.llnative_full)
            ?: return
        NativeAds_Class.NativeFull_Show(
            activity,
            llnativeFull,
            lllineFull,
            container,
            adType,
            placementIndex
        )
    }

    private const val MAX_AD_WAIT_MS = 8000L
}
