package com.example.emoteslab

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial
import com.addsdemo.mysdk.ADPrefrences.Ads_Interstitial.isInternetAvailable
import com.addsdemo.mysdk.ADPrefrences.AppOpenAdManager
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.addsdemo.mysdk.ADPrefrences.MyApp.adConfigModel
import com.addsdemo.mysdk.ADPrefrences.PreloadManager
import com.addsdemo.mysdk.model.AdConfigModel
import com.addsdemo.mysdk.model.AdFlowValidationModel
import com.addsdemo.mysdk.model.RemoteConfigModel
import com.addsdemo.mysdk.retrofit.MyReferrer
import com.addsdemo.mysdk.utils.CustomTabLinkOpen
import com.addsdemo.mysdk.utils.DialogUtil
import com.addsdemo.mysdk.utils.UtilsClass
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.example.emoteslab.databinding.ActivitySplashBinding
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.izooto.iZooto
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.addsdemo.mysdk.R as MysdkR

/**
 * Splash — SkinLab / SkinTool MySDK flow:
 * internet → RC fetch → organic/marketing config → preload → App Open → Home.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "SPLASH_PERF"
        private const val PROGRESS_MS = 3500L

        @JvmField
        var referrerUrl: String = ""

        @JvmField
        var organicScreenShow: Boolean = false

        @JvmField
        var adFlow: String = ""
    }

    private lateinit var binding: ActivitySplashBinding
    private lateinit var firebaseRemoteConfig: FirebaseRemoteConfig
    private lateinit var executorService: ExecutorService

    private var dialogInternet: Dialog? = null
    private var remoteConfigModel: RemoteConfigModel? = null
    private var tryAgain = 0
    private var progressAnimator: ValueAnimator? = null

    private val gson by lazy { Gson() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        executorService = Executors.newCachedThreadPool()
        handleInitialConnection()
    }

    private fun handleInitialConnection() {
        if (isInternetAvailable(this)) {
            FirebaseApp.initializeApp(this)
            fetchReferrerAsync()
            startLoader()
            initRemoteConfig()
        } else {
            showInternetDialog()
        }

        Ads_Interstitial.onFinishAds = null
        AppOpenAdManager.isAppOpenShowing = false
    }

    private fun startLoader() {
        binding.brandBlock.alpha = 0f
        ObjectAnimator.ofFloat(binding.brandBlock, View.ALPHA, 0f, 1f).apply {
            duration = 1000
            start()
        }
        binding.progressIndicator.max = 100
        binding.progressIndicator.progress = 0
        progressAnimator?.cancel()
        progressAnimator = ValueAnimator.ofInt(0, 100).apply {
            duration = PROGRESS_MS
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                binding.progressIndicator.progress = anim.animatedValue as Int
            }
            start()
        }
    }

    private fun fetchReferrerAsync() {
        executorService.execute {
            val client = InstallReferrerClient.newBuilder(this).build()
            client.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                        try {
                            client.installReferrer?.installReferrer?.let {
                                referrerUrl = it
                                UtilsClass.refrel_string = it
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Referrer Error", e)
                        } finally {
                            client.endConnection()
                        }
                    }
                }

                override fun onInstallReferrerServiceDisconnected() = Unit
            })
        }
    }

    private fun initRemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(0)
            .build()
        firebaseRemoteConfig.setConfigSettingsAsync(settings)
        fetchAndSetRemoteConfig()
    }

    private fun fetchAndSetRemoteConfig() {
        firebaseRemoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    processConfigData()
                } else {
                    if (++tryAgain > 2) showInternetDialog()
                    else fetchAndSetRemoteConfig()
                }
            }
    }

    private fun processConfigData() {
        val flowJson = firebaseRemoteConfig.getString("adflow_validation")
        val flowModel = try {
            gson.fromJson(flowJson, AdFlowValidationModel::class.java)
        } catch (e: Exception) {
            null
        } ?: AdFlowValidationModel().also { it.isAdShow = false }

        MyApp.isAdShow = flowModel.isAdShow
        organicScreenShow = flowModel.isOrganicUserScreenShow

        val isOrganic = referrerUrl.contains("organic") || referrerUrl.contains("not%20set")
        val prefix = if (isOrganic && flowModel.organicUserAdFlow == "organic") {
            "organic_"
        } else {
            "marketing_"
        }
        adFlow = prefix

        adConfigModel = gson.fromJson(
            firebaseRemoteConfig.getString("${prefix}openConfig"),
            AdConfigModel::class.java
        )
        val model = gson.fromJson(
            firebaseRemoteConfig.getString("${prefix}adConfig"),
            RemoteConfigModel::class.java
        )
        remoteConfigModel = model

        if (model != null) {
            UtilsClass.syncRemoteConfigModel(model)
            try {
                iZooto.setSubscription(model.izootoIsEnable == true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            validateVersion(flowModel)
            initFB()
            preloadAdsIfEnabled(model)
            MyApp.getInstance().appOpenAdManager.preloadResumeAd(this)

            MyReferrer.GetCountryDetails(model, object : MyReferrer.ApiIpCallback {
                override fun onSuccess(response: RemoteConfigModel) {
                    saveAndProceed(response, flowModel)
                }

                override fun onFailure(t: Throwable) {
                    saveAndProceed(model, flowModel)
                }
            })
        } else {
            goNext()
        }
    }

    private fun saveAndProceed(model: RemoteConfigModel?, flow: AdFlowValidationModel) {
        if (model == null) {
            goNext()
            return
        }

        MyApp.ad_preferences?.apply {
            saveRemoteConfig(model)
            saveIsAppopenShow(adConfigModel?.isResumeShow == true)
        }

        executorService.execute { MyReferrer().callRefrrerApi(this) }

        MyApp.getInstance().appOpenAdManager.showAdIfAvailable(
            this,
            AppOpenAdManager.MyAdCallBack { shown ->
                goNext()
                checkRedirect(shown, flow)
            },
            true,
            adConfigModel?.isOpenShow == true
        )
    }

    private fun checkRedirect(adShown: Boolean, flow: AdFlowValidationModel) {
        val shouldRedirect =
            (!adShown && adConfigModel?.splashAdType == "Redirect"
                && adConfigModel?.isOpenShow == true
                && flow.isAdShow) ||
                (adShown && remoteConfigModel?.isOnAdRedirect == true)

        if (shouldRedirect) {
            val link = UtilsClass.getRandomRedirectLink(
                adConfigModel?.customLinks?.openRedirectLink
            )
            CustomTabLinkOpen.openLink(this, link, "appOpen_click")
        }
    }

    private fun preloadAdsIfEnabled(model: RemoteConfigModel) {
        PreloadManager.getInstance(this).startIfEligible(this, model)
    }

    private fun goNext() {
        startActivity(Intent(this, HomeActivity::class.java))
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun showInternetDialog() {
        dialogInternet = DialogUtil.createDialog(this, MysdkR.layout.internet_dialogue).apply {
            setCancelable(false)
            findViewById<View>(MysdkR.id.ln_try_again)?.setOnClickListener {
                if (isInternetAvailable(this@SplashActivity)) {
                    dismiss()
                    FirebaseApp.initializeApp(this@SplashActivity)
                    fetchReferrerAsync()
                    startLoader()
                    initRemoteConfig()
                }
            }
            show()
        }
    }

    private fun initFB() {
        remoteConfigModel?.facebookSDK?.let { fb ->
            if (!fb.appId.isNullOrEmpty()) {
                executorService.execute {
                    FacebookSdk.setApplicationId(fb.appId!!)
                    FacebookSdk.setClientToken(fb.clientToken)
                    FacebookSdk.sdkInitialize(this) {
                        FacebookSdk.setAutoLogAppEventsEnabled(true)
                        AppEventsLogger.newLogger(this)
                    }
                }
            }
        }
    }

    private fun validateVersion(model: AdFlowValidationModel) {
        try {
            val currentVersion = packageManager.getPackageInfo(packageName, 0).versionName
            if (currentVersion == remoteConfigModel?.versionName) {
                model.isAdShow = false
                MyApp.isAdShow = false
                remoteConfigModel?.isOnAdRedirect = false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Version validation failed", e)
        }
    }

    override fun onDestroy() {
        progressAnimator?.cancel()
        progressAnimator = null
        if (::executorService.isInitialized) executorService.shutdown()
        dialogInternet?.dismiss()
        super.onDestroy()
    }
}
