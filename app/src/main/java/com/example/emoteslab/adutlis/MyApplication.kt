package com.example.emoteslab.adutlis

import android.util.Log
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.google.firebase.FirebaseApp
import com.izooto.OneTapCallback
import com.izooto.TokenReceivedListener
import com.izooto.iZooto

class MyApplication : MyApp() {

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)

        iZooto.initialize(this).setNotificationReceiveListener(ExampleNotificationHandler())
            .setLandingURLListener(ExampleNotificationWebViewHandler())
            .setTokenReceivedListener(TokenReceivedListener {
                Log.d("TAG", "onCreate: Token------->" + it)
            })
            .build()

        iZooto.setFirebaseAnalytics(true)

        iZooto.requestOneTapActivity(this, OneTapCallback { _, _, _ -> })

        PushNotificationsManager.initFirebaseToken()
        val pushManager = PushNotificationsManager(this)
        pushManager.initializeTopicSubscription()
    }
}
