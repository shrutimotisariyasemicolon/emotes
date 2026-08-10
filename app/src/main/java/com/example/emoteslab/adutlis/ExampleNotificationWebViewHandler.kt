package com.example.emoteslab.adutlis

import com.izooto.NotificationWebViewListener


class ExampleNotificationWebViewHandler : NotificationWebViewListener {
    override fun onWebView(landingUrl: String?) {
        if (landingUrl != null) {
//            val intent: Intent = Intent(getApplicationContext(), YOURACTIVITY::class.java)
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            intent.putExtra("openURL", landingUrl)
//            startActivity(intent)
        }
    }
}