package com.example.emoteslab.adutlis;

import android.content.Context;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class NotificationStatsHelper {
    private static final String TAG = "NotificationStatsHelper";
    private static final String SECONDARY_APP_NAME = "dashboard_firestore";
    private static final String PROJECT_ID = "notification-dashboard-48623";
    private static final String API_KEY = "AIzaSyBqzRHbT70-OHrOiH-a3MQohvMsIMp6oHM";
    private static final String APP_ID = "1:214060924394:web:94fc8879fe041f488e4693";
    private static final String COLLECTION_NOTIFICATIONS = "notifications";

    public static final String EXTRA_NOTIFICATION_ID = "notification_id";
    public static final String EXTRA_REDIRECT_URL = "redirect_url";
    public static final String EXTRA_SHOULD_REDIRECT = "should_redirect";

    private static FirebaseApp secondaryApp;

    private static synchronized void init(Context context) {
        if (secondaryApp == null) {
            try {
                // Check if already initialized
                for (FirebaseApp app : FirebaseApp.getApps(context)) {
                    if (app.getName().equals(SECONDARY_APP_NAME)) {
                        secondaryApp = app;
                        return;
                    }
                }

                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setProjectId(PROJECT_ID)
                        .setApiKey(API_KEY)
                        .setApplicationId(APP_ID)
                        .build();

                secondaryApp = FirebaseApp.initializeApp(context, options, SECONDARY_APP_NAME);
                Log.d(TAG, "Dashboard Firestore initialized successfully");
            } catch (Exception e) {
                Log.e(TAG, "Failed to initialize Dashboard Firestore", e);
            }
        }
    }

    public static void incrementSend(Context context, String notificationId) {
        if (notificationId == null || notificationId.isEmpty()) return;
        new Thread(() -> {
            try {
                init(context.getApplicationContext());
                if (secondaryApp == null) return;
                FirebaseFirestore db = FirebaseFirestore.getInstance(secondaryApp);
                db.collection(COLLECTION_NOTIFICATIONS)
                        .document(notificationId)
                        .update("sends", FieldValue.increment(1))
                        .addOnSuccessListener(aVoid -> Log.d(TAG, "Successfully incremented sends for: " + notificationId))
                        .addOnFailureListener(e -> Log.e(TAG, "Failed to increment sends for: " + notificationId, e));
            } catch (Exception e) {
                Log.e(TAG, "Error updating sends in Firestore", e);
            }
        }).start();
    }

    public static void incrementClick(Context context, String notificationId) {
        if (notificationId == null || notificationId.isEmpty()) return;
        new Thread(() -> {
            try {
                init(context.getApplicationContext());
                if (secondaryApp == null) return;
                FirebaseFirestore db = FirebaseFirestore.getInstance(secondaryApp);
                db.collection(COLLECTION_NOTIFICATIONS)
                        .document(notificationId)
                        .update("clicks", FieldValue.increment(1))
                        .addOnSuccessListener(aVoid -> Log.d(TAG, "Successfully incremented clicks for: " + notificationId))
                        .addOnFailureListener(e -> Log.e(TAG, "Failed to increment clicks for: " + notificationId, e));
            } catch (Exception e) {
                Log.e(TAG, "Error updating clicks in Firestore", e);
            }
        }).start();
    }
}
