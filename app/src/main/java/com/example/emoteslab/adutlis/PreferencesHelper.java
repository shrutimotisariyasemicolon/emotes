package com.example.emoteslab.adutlis;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesHelper {

    private static final String PREF_NAME = "Scary_Teacher";
    private static final String ONBOARDING = "onboarding";
    private static final String COUNTRY = "country";

    private SharedPreferences sharedPreferences;

    public PreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isOnboardingShow() {
        return sharedPreferences.getBoolean(ONBOARDING, false);
    }

    public boolean isCountryShow() {
        return sharedPreferences.getBoolean(COUNTRY, false);
    }

    public void setOnboardingShow() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(ONBOARDING, true);
        editor.apply();
    }

    public void setCountryShow() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(COUNTRY, true);
        editor.apply();
    }
}