package com.example.emoteslab.adutlis;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;

public class PushNotificationsManager {

    private static final String TAG = "TopicSubscriptionManager";
    private static final String PREF_NAME = "FCM_SUBSCRIPTIONS";
    private static final String KEY_ALL_USERS_SUBSCRIBED = "all_users_subscribed";
    private static final String ALL_USERS_TOPIC = "allDevices";

    private final Context context;

    public PushNotificationsManager(Context context) {
        this.context = context.getApplicationContext();
    }

    private SharedPreferences getSharedPreferences() {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private boolean isSubscribedToAllUsers() {
        return getSharedPreferences().getBoolean(KEY_ALL_USERS_SUBSCRIBED, false);
    }

    private void setSubscribedToAllUsers(boolean subscribed) {
        SharedPreferences.Editor editor = getSharedPreferences().edit();
        editor.putBoolean(KEY_ALL_USERS_SUBSCRIBED, subscribed);
        editor.apply();
    }


    public static void initFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("PushManager", "Fetching FCM token failed", task.getException());
                        return;
                    }

                    // Get new FCM registration token
                    String token = task.getResult();
                    Log.d("PushManager", "FCM Token: " + token);
                    // You can send token to server here if needed
                });
    }

    public void subscribeToAllUsersTopic() {
        if (!isSubscribedToAllUsers()) {
            Log.d(TAG, "Subscribing to " + ALL_USERS_TOPIC + " topic...");
            FirebaseMessaging.getInstance().subscribeToTopic(ALL_USERS_TOPIC)
                    .addOnCompleteListener(task -> {
                        String msg = "Subscribed to " + ALL_USERS_TOPIC + " topic";
                        if (!task.isSuccessful()) {
                            msg = "Failed to subscribe to " + ALL_USERS_TOPIC + " topic";
                        }
                        Log.d(TAG, msg);
                        setSubscribedToAllUsers(task.isSuccessful());
                        // Optionally, inform your server about the subscription status
                        if (task.isSuccessful()) {
//                            sendSubscriptionToServer(ALL_USERS_TOPIC, true);
                        }
                    });
        } else {
            Log.d(TAG, "Already subscribed to " + ALL_USERS_TOPIC + " topic.");
        }
    }

    public void initializeTopicSubscription() {
        subscribeToAllUsersTopic();
    }

    // Call this method if the user explicitly disables global notifications
    public void disableAllUsersNotifications() {
//        unsubscribeFromAllUsersTopic();
    }
}