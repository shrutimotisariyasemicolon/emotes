package com.example.emoteslab.adutlis;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;


public class NotificationClickTrackingActivity extends Activity {
    private static final String TAG = "NotifClickTracker";
    // Delay before finishing, to give the Firestore background thread time to complete.
    private static final int FINISH_DELAY_MS = 600;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // IMPORTANT: always use getIntent() from the real launch intent.
        // We must NOT use savedInstanceState because on cold start Android may
        // restore the activity with stale state from a previous task.
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // If Android routes a new notification click to this already-running activity,
        // we must call setIntent + re-handle. Otherwise onCreate won't be called again.
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent == null) {
            Log.e(TAG, "Intent is null, cannot handle click");
            finishAfterDelay();
            return;
        }

        String notificationId = intent.getStringExtra(NotificationStatsHelper.EXTRA_NOTIFICATION_ID);
        String redirectUrl    = intent.getStringExtra(NotificationStatsHelper.EXTRA_REDIRECT_URL);
        boolean shouldRedirect = intent.getBooleanExtra(NotificationStatsHelper.EXTRA_SHOULD_REDIRECT, false);

        Log.d(TAG, "Notification clicked! ID=" + notificationId
                + " redirect=" + shouldRedirect + " url=" + redirectUrl);

        // Track click (runs on a background thread internally; finish is delayed to let it complete)
        if (notificationId != null && !notificationId.isEmpty()) {
            NotificationStatsHelper.incrementClick(this, notificationId);
        } else {
            Log.w(TAG, "notification_id missing from click intent — click not tracked");
        }

        // Build the next intent
        Intent nextIntent;
        if (shouldRedirect && redirectUrl != null && !redirectUrl.isEmpty()) {
            Log.d(TAG, "Redirecting to: " + redirectUrl);
            nextIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(redirectUrl));
            nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        } else {
            Log.d(TAG, "Launching/resuming app");
            nextIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (nextIntent == null) {
                nextIntent = new Intent(Intent.ACTION_MAIN);
                nextIntent.addCategory(Intent.CATEGORY_LAUNCHER);
                nextIntent.setPackage(getPackageName());
            }
            nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }

        startActivity(nextIntent);

        // Delay finish so the background Firestore thread has time to fire before the
        // process is eligible to be killed.
        finishAfterDelay();
    }

    private void finishAfterDelay() {
        new Handler(Looper.getMainLooper()).postDelayed(this::finish, FINISH_DELAY_MS);
    }
}
