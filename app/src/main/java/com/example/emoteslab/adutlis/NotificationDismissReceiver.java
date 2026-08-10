package com.example.emoteslab.adutlis;


import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class NotificationDismissReceiver extends BroadcastReceiver {
    private static final String TAG = "NotifDismissReceiver";
    static final String EXTRA_NOTIFICATION_ID = "notification_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            int id = intent != null ? intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1) : -1;
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null && id != -1) {
                notificationManager.cancel(id);
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to dismiss notification", e);
        }
    }
}