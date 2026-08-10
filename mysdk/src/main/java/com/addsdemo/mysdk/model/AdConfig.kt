package com.addsdemo.mysdk.model

import com.google.gson.annotations.SerializedName

data class RemoteConfigModel(

    @SerializedName("PackageName")
    val packageName: String?,

//    @SerializedName("isAdShow")
//    var isAdShow: Boolean = false,
    @SerializedName("isWithdrawShow")
    val isWithdrawShow: Boolean? = false,
//
    @SerializedName("isOnAdRedirect")
    var isOnAdRedirect: Boolean = false,

    @SerializedName("isOptionRedirect")
    var isOptionRedirect: Boolean = false,

    @SerializedName("NativeByPage")
    val nativeByPage: String?,

    @SerializedName("AdsType")
    val adsType: String?,

    @SerializedName("FailAdsType")
    val failAdsType: String?,

    @SerializedName("isSecondAd")
    val isSecondAd: Boolean?,

    @SerializedName("defaultPlacemet")
    val defaultPlacemet: Boolean?,

    @SerializedName("secondAdType")
    val secondAdType: String?,

    @SerializedName("AdsLoadType")
    val adsLoadType: String?,

    @SerializedName("NativeLoadType")
    val nativeLoadType: String?,
//
//    @SerializedName("splashAdType")
//    val splashAdType: String?,

    @SerializedName("customAdsType")
    val customAdsType: String?,

//    @SerializedName("openAdType")
//    val openAdType: String?,

    @SerializedName("customBannerAdType")
    val customBannerAdType: String?,

//    @SerializedName("ResumeAdType")
//    val resumeAdType: String?,

    @SerializedName("NativeAdsType")
    val nativeAdsType: String?,

    @SerializedName("BannerAdsType")
    val bannerAdsType: String?,

    @SerializedName("InterAdsType")
    val interAdsType: String?,

    @SerializedName("AdsClick")
    val adsClick: String?,

    @SerializedName("BackClick")
    val backClick: String?,

    @SerializedName("isCloseShow")
    val isCloseShow: Boolean?,

    @SerializedName("izootoIsEnable")
    val izootoIsEnable: Boolean?,

//    @SerializedName("isResumeShow")
//    val isResumeShow: Boolean?,

    @SerializedName("isInterShow")
    val isInterShow: Boolean?,

    @SerializedName("isNativeShow")
    val isNativeShow: Boolean?,

    @SerializedName("isBannerShow")
    val isBannerShow: Boolean?,

 @SerializedName("isHeroBannerShow")
    val isHeroBannerShow: Boolean?,

    @SerializedName("Headergif")
    val headerGif: Boolean?,

    @SerializedName("showGetDiamond")
    val showGetDiamond: Boolean?,

    @SerializedName("isCountryScreen")
    val isCountryScreen: Boolean?,

    @SerializedName("isExtraScreen")
    val isExtraScreen: Boolean?,

    @SerializedName("isOnboardingShow")
    val isOnboardingShow: Boolean?,

    @SerializedName("isOnboardingAdShow")
    var isOnboardingAdShow: Boolean = false,

    @SerializedName("isOnboardingAlways")
    val isOnboardingAlways: Boolean?,

    @SerializedName("isGetStartedScreen")
    val isGetStartedScreen: Boolean?,

    @SerializedName("privacyPolicy")
    val privacyPolicy: String?,

    @SerializedName("termsOfService")
    val termsOfService: String?,

    @SerializedName("versionName")
    val versionName: String?,

    @SerializedName("moreApps")
    val moreApps: String?,

    @SerializedName("baseUrl")
    val baseUrl: String?,

    @SerializedName("heroBannerIMage")
    val heroBannerIMage: String?,
    @SerializedName("baseUrlEndPoint")
    val baseUrlEndPoint: String?,

    @SerializedName("imageUrl")
    val imageUrl: String?,

    @SerializedName("intestitialTimer")
    val intestitialTimer: Int?,

    @SerializedName("isInterstitialTimer")
    val isInterstitialTimer: Boolean?,

    @SerializedName("admobIds")
    val admobIds: AdIds?,

    @SerializedName("adxIds")
    val adxIds: AdIds?,

    @SerializedName("facebookIds")
    val facebookIds: AdIds?,

    @SerializedName("customLinks")
    val customLinks: CustomLinks?,

    @SerializedName("customAdsConfig")
    val customAdsConfig: CustomAdsConfig?,

    @SerializedName("rewardAd")
    val rewardAd: RewardAd?,

    @SerializedName("nativeAdConfig")
    val nativeAdConfig: NativeAdConfig?,

//    @SerializedName("notification")
//    val notification: NotificationConfig?,

    @SerializedName("facebookSDK")
    val facebookSDK: FacebookSDK?,

    @SerializedName("isAppLive")
    val isAppLive: AppLive?,

    @SerializedName("CountryList")
    val countryList: List<Country>?,

    @SerializedName("installApiCount")
    val installApiCount: String = "https://dashboardapi.uniqcrafts.com/user/",
)

data class AdIds(
    val resumeAdIds: List<String>?,
    val interAdIds: List<String>?,
    val nativeAdIds: List<String>?,
    val bannerAdIds: List<String>?
)


data class AdOtherIds(
    @SerializedName("openAdIds")
    val openAdIds: List<String>?,

    @SerializedName("interAdIds")
    val interAdIds: List<String>?,

    @SerializedName("nativeAdIds")
    val nativeAdIds: List<String>?,

    @SerializedName("bannerAdIds")
    val bannerAdIds: List<String>?,
)


data class CustomLinks(

    @SerializedName("isAdTagShow")
    var isAdTagShow: Boolean = false,

    @SerializedName("linkColor")
    val linkColor: String?,

    @SerializedName("resumeRedirectLink")
    var resumeRedirectLink: List<String>? = emptyList(),

    @SerializedName("interRedirectLink")
    var interRedirectLink: List<String>? = emptyList(),

    @SerializedName("nativeRedirectLink")
    var nativeRedirectLink: List<String>? = emptyList(),

    @SerializedName("bannerRedirectLink")
    var bannerRedirectLink: List<String>? = emptyList()
)

data class CustomAdsConfig(
    val mainHeadline: List<String>?,
    val headline: List<String>?,
    val description: List<String>?,
    val buttonText: List<String>?,
    val nativeImageLarge: List<String>?,
    val nativeImageMedium: List<String>?,
    val nativeImageSmall: List<String>?,
    val roundImage: List<String>?,
    val bannerImage: List<String>?
)

data class RewardAd(
    val isRewardShow: Boolean?,
    val rewardAdType: String?,
    /** RC may send `gettype` (e.g. Preload); unused by app reward show path — keep for Gson. */
    @SerializedName("gettype")
    val gettype: String? = null,
    val googleRewardAdId: String?,
    val facebookAdId: String?,
    val unityAdId: String?,
    val customRewardLink: List<String>? = null,
    val watch_ad_time: Int?,
    val watch_count: Int?,
    val auto_watch_ad_time: Int?
)


data class NativeAdConfig(
    @SerializedName("nativeTypeList")
    val nativeTypeList: String?,

    @SerializedName("nativeTypeOther")
    val nativeTypeOther: String?,
    val backgroundColor: String?,
    val fontColor: String?,
    val buttonColor: String?,
    val buttonColor2: String?,
    val buttonFontColor: String?
)

data class FacebookSDK(
    val clientToken: String?,
    val appId: String?
)

data class AppLive(
    val isAppLive: Boolean?,
    val appName: String?,
    val appIcon: String?,
    val appLink: String?,
    val appDescription: String?
)

data class Country(
    val name: String?,
    val native_link: List<String>?,
    val banner_link: List<String>?,
    val inter_link: List<String>?,
    val appopen_link: List<String>?
)
