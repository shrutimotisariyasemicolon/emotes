package com.addsdemo.mysdk.model

import com.google.gson.annotations.SerializedName

data class AdConfigModel(

    @SerializedName("isOpenShow")
    val isOpenShow: Boolean? = false,



    @SerializedName("isResumeShow")
    val isResumeShow: Boolean? = false,

    @SerializedName("RandomResumeClick")
    var RandomResumeClick: String? = "",

    @SerializedName("ResumeLoadType")
    var ResumeLoadType: String? = "",

    @SerializedName("openAdType")
    val openAdType: String? = "",

    @SerializedName("failOpenAdType")
    val failOpenAdType: String? = "",

    @SerializedName("splashAdType")
    val splashAdType: String? = "",
    @SerializedName("ResumeAdType")
    val ResumeAdType: String? = "",

    @SerializedName("admobIds")
    val admobIds: AdIds1? = null,

    @SerializedName("adxIds")
    val adxIds: AdIds1? = null,

    @SerializedName("customLinks")
    val customLinks: CustomLinks1? = null
)

data class AdIds1(
    @SerializedName("openAdIds")
    val openAdIds: List<String>? = emptyList(),
    @SerializedName("resumeAdIds")
    val resumeAdIds: List<String>? = emptyList(),
    @SerializedName("interAdIds")
    val interAdIds: List<String>? = emptyList()
)
data class CustomLinks1(
    val openRedirectLink: List<String>,
    val resumeopenRedirectLink: List<String>,
    val interRedirectLink: List<String>
)