package com.addsdemo.mysdk.ADPrefrences

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.addsdemo.mysdk.model.AdConfigModel
import com.addsdemo.mysdk.model.RemoteConfigModel
import com.addsdemo.mysdk.utils.QuestionModel
import com.addsdemo.mysdk.utils.QuizModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ADPref private constructor(context: Context) {
companion object {
    @Volatile
    private var instance: ADPref? = null
    private lateinit var sharedPreferences: SharedPreferences
    private const val OnboardinON = "OnboardinON"
    private const val LanguageCode = "LanguageCode"
    private const val LangugugaeScreen = "LangugugaeScreen"
    private const val IsAppopenShow = "IsAppopenShow"
    private const val DateCheck = "DateCheck"
    private const val DiamondTotal = "DiamondTotal"


    private const val CONFIG_KEY = "AdsDATAConfig"
    private const val QUIZ_KEY = "QUIZ_KEY"
    private const val ORGANIC_USER_AD_FLOW = "organicUser_AdFlow"

    fun getInstance(context: Context): ADPref {
        return instance ?: synchronized(this) {
            instance ?: ADPref(context).also {
                instance = it
            }
        }
    }
}

    init {
        sharedPreferences = context.getSharedPreferences("FunnyVideoApp", Context.MODE_PRIVATE)
    }


    fun saveDate(value: String) {
        val editor = sharedPreferences.edit()
        editor.putString(DateCheck, value)
        editor.apply()
    }

    fun getDate(): String? {
        return sharedPreferences.getString(DateCheck, "")
    }


    fun saveIsAppopenShow(value: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean(IsAppopenShow, value)
        editor.apply()
    }

    fun getIsAppopenShow(): Boolean {
        return sharedPreferences.getBoolean(IsAppopenShow, false)
    }

    /** RC adflow_validation.organicUser_AdFlow — "marketing" or "organic". */
    fun saveOrganicUserAdFlow(value: String?) {
        sharedPreferences.edit()
            .putString(ORGANIC_USER_AD_FLOW, value?.trim().orEmpty())
            .apply()
    }

    fun getOrganicUserAdFlow(): String {
        return sharedPreferences.getString(ORGANIC_USER_AD_FLOW, "").orEmpty()
    }

    fun saveQuestionModel(quizList: List<QuizModel>) {
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(quizList)
        editor.putString("quiz_list", json)
        editor.apply()
    }

    fun getQuestionModel(): List<QuizModel> {
        val gson = Gson()
        val json = sharedPreferences.getString("quiz_list", null)
        val type = object : TypeToken<List<QuizModel>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    fun saveIntroQuestionModel(questioList: List<QuestionModel>) {
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(questioList)
        editor.putString("question_list", json)
        editor.apply()
    }

    fun getIntroQuestionModel(): List<QuestionModel> {
        val gson = Gson()
        val json = sharedPreferences.getString("question_list", null)
        val type = object : TypeToken<List<QuestionModel>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveQuestModel(questioList: List<QuizModel>) {
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(questioList)
        editor.putString("questionaire_list", json)
        editor.apply()
    }

    fun getQuestModel(): List<QuizModel> {
        val gson = Gson()
        val json = sharedPreferences.getString("questionaire_list", null)
        val type = object : TypeToken<List<QuizModel>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
  /*  fun saveRemoteConfig(remoteConfigModel: RemoteConfigModel) {
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(remoteConfigModel)
        editor.putString(CONFIG_KEY, json)
        Log.d("ADPref=","getRemoteConfig set json="+json)
        editor.apply()
    }*/

    fun saveRemoteConfig(remoteConfigModel: RemoteConfigModel?) {
        if (remoteConfigModel == null) return

        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(remoteConfigModel)
        editor.putString(CONFIG_KEY, json)
        editor.apply()
        com.addsdemo.mysdk.utils.UtilsClass.syncRemoteConfigModel()
    }

    fun saveRemoteConfig1(adConfigModel: AdConfigModel) {
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(adConfigModel)
        editor.putString(CONFIG_KEY, json)
        Log.d("ADPref=","getRemoteConfig set json="+json)
        editor.apply()
    }

    fun getRemoteConfig(): RemoteConfigModel? {
        val gson = Gson()
        val json = sharedPreferences.getString(CONFIG_KEY, null)
        Log.d("ADPref=","getRemoteConfig json="+json)
        return gson.fromJson(json, RemoteConfigModel::class.java)
    }
    fun getRemoteConfig1(): AdConfigModel? {
        val gson = Gson()
        val json = sharedPreferences.getString(CONFIG_KEY, null)
        Log.d("ADPref=","getRemoteConfig json="+json)
        return gson.fromJson(json, AdConfigModel::class.java)
    }

    fun saveOnboardingShow(value: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean(OnboardinON, value)
        editor.apply()
    }

    fun getOnboardingShow(): Boolean {
        return sharedPreferences.getBoolean(OnboardinON, true)
    }
    fun saveDiamond(value: Int) {
        val editor = sharedPreferences.edit()
        editor.putInt(DiamondTotal, value)
        editor.apply()
    }

    fun getDiamond(): Int {
        return sharedPreferences.getInt(DiamondTotal, 0)
    }

}
