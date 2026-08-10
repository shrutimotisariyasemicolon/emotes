package com.example.emoteslab.adutlis;


import android.app.ActivityManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.emoteslab.R;
import com.example.emoteslab.adutlis.NotificationClickTrackingActivity;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "MyFirebaseMsgService";
    private static final String DEFAULT_REDIRECT_LINK = "https://google.com";
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // Debug Toast
//            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
//                android.widget.Toast.makeText(getApplicationContext(), "🚀 FCM RECEIVED", android.widget.Toast.LENGTH_SHORT).show();
//            });
        Log.d(TAG, "🚀 === MESSAGE RECEIVED STARTS ===");
        Log.d(TAG, "From: " + remoteMessage.getFrom());
        Map<String, String> data = remoteMessage.getData();
        Log.d(TAG, "Data payload: " + data);
        String title = null;
        String body = null;
        if (!data.isEmpty()) {
            title = data.get("title");
            body = data.get("body");
            Log.d(TAG, "Got from data - Title: " + title + ", Body: " + body);
        }
        if ((title == null || body == null) && remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
            Log.d(TAG, "Got from notification - Title: " + title + ", Body: " + body);
        }
        if (title == null) title = "Notification";
        if (body == null) body = "You have a new notification";

        // Track send only if notifications are enabled
        try {
            String notificationId = data.get("notification_id");
            if (notificationId != null) {
                boolean isEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled();
                if (isEnabled) {
                    Log.d(TAG, "Tracking send for ID: " + notificationId);
                    NotificationStatsHelper.incrementSend(this, notificationId);
                } else {
                    Log.d(TAG, "Notifications disabled; skipping send tracking for ID: " + notificationId);
                }
            } else {
                Log.d(TAG, "No notification_id in payload, skipping send tracking");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in send tracking", e);
        }

        showNotification(title, body, data);
    }
    private void showNotification(String title, String messageBody, Map<String, String> data) {
        NotificationHelper.createNotificationChannel(this);
        Log.d(TAG, "=== SHOWING NOTIFICATION ===");
        String redirectLink = DEFAULT_REDIRECT_LINK;
        boolean shouldRedirect = false;
        String payloadRedirect = null;
        try {
            if (data != null && !data.isEmpty()) {
                payloadRedirect = firstNonEmpty(
                        data.get("redirect"),
                        data.get("redirect_url"),
                        data.get("redirectUrl"),
                        data.get("link"),
                        data.get("url")
                );
                Boolean payloadEnabled = parseBooleanOrNull(firstNonEmpty(
                        data.get("shouldRedirect"),
                        data.get("isNotificationRedirect"),
                        data.get("redirectEnabled")
                ));
                if (payloadRedirect != null) {
                    redirectLink = payloadRedirect;
                    shouldRedirect = payloadEnabled != null ? payloadEnabled : true;
                    Log.d(TAG, "✓ Using payload redirect link: " + redirectLink + " enabled=" + shouldRedirect);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to read redirect info from payload", e);
        }
        if (payloadRedirect == null) {
            shouldRedirect = false;
            redirectLink = DEFAULT_REDIRECT_LINK;
            Log.d(TAG, "Payload has no redirect link; will resume/launch app");
        }
        Log.d(TAG, "🎯 FINAL DECISION -> shouldRedirect: " + shouldRedirect + ", link: " + redirectLink);
        String imageUrl = null;
        try {
            if (data != null && !data.isEmpty()) {
                imageUrl = firstNonEmpty(
                        data.get("imageUrl"),
                        data.get("image_url"),
                        data.get("image"),
                        data.get("picture")
                );
                if (imageUrl != null) {
                    imageUrl = normalizeUrl(imageUrl);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to read imageUrl from payload", e);
        }
        int requestCode = (int) System.currentTimeMillis();
        Intent intent;
        if (shouldRedirect) {
            redirectLink = normalizeUrl(redirectLink);
            Log.d(TAG, "✅ Creating REDIRECT intent to: " + redirectLink);
            intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(redirectLink));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        } else {
            Log.d(TAG, "❌ Creating APP RESUME/LAUNCH intent (no URL)");
            intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (intent == null) {
                Log.w(TAG, "⚠ Launch intent is null, creating fallback");
                intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setPackage(getPackageName());
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            Log.d(TAG, "Intent flags set for resuming/launching app");
        }
        PendingIntent pendingIntent = null;
        if (intent != null) {
            String notificationId = data.get("notification_id");

            // Track click via a transparent Activity proxy.
            // FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK lets the activity start
            // even when the app is killed, and ensures it always gets a fresh instance.
            Intent trackingIntent = new Intent(this, NotificationClickTrackingActivity.class);
            trackingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            trackingIntent.putExtra(NotificationStatsHelper.EXTRA_NOTIFICATION_ID, notificationId);
            trackingIntent.putExtra(NotificationStatsHelper.EXTRA_SHOULD_REDIRECT, shouldRedirect);
            if (shouldRedirect) {
                trackingIntent.putExtra(NotificationStatsHelper.EXTRA_REDIRECT_URL, redirectLink);
            }

            // FLAG_CANCEL_CURRENT ensures the extras on the new intent are always
            // used, rather than reusing a cached PendingIntent from a previous notification.
            pendingIntent = PendingIntent.getActivity(
                    this,
                    requestCode,
                    trackingIntent,
                    PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        }
        final int notificationId = requestCode;
        final PendingIntent finalPendingIntent = pendingIntent;
        final String finalTitle = title;
        final String finalMessageBody = messageBody;
        if (imageUrl != null && !imageUrl.isEmpty()) {
            final String finalImageUrl = imageUrl;
            new Thread(() -> {
                Bitmap bmp = null;
                try {
                    bmp = downloadBitmap(finalImageUrl);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to download notification image: " + finalImageUrl, e);
                }
                RemoteViews collapsedView = null;
                RemoteViews expandedView = null;
                try {
                    if (bmp != null) {
                        // Create thumbnail - square crop
                        Bitmap thumb = cropCenterSquare(bmp, 128);
                        // Create 16:9 image - CRITICAL: Calculate proper dimensions
                        Bitmap big = createOptimal16x9Image(bmp);
                        collapsedView = new RemoteViews(getPackageName(), R.layout.notification_collapsed);
                        collapsedView.setTextViewText(R.id.txt_title, finalTitle);
                        collapsedView.setTextViewText(R.id.txt_body, finalMessageBody);
                        collapsedView.setImageViewBitmap(R.id.img_thumb, thumb);
                        expandedView = new RemoteViews(getPackageName(), R.layout.notification_expanded);
                        expandedView.setTextViewText(R.id.txt_title, finalTitle);
                        expandedView.setTextViewText(R.id.txt_body, finalMessageBody);
                        expandedView.setImageViewBitmap(R.id.img_big, big);
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Failed to build custom notification views", e);
                    collapsedView = null;
                    expandedView = null;
                }
                NotificationCompat.Builder notificationBuilder =
                        new NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
                                .setSmallIcon(R.mipmap.ic_launcher)
                                .setContentTitle(finalTitle)
                                .setContentText(finalMessageBody)
                                .setAutoCancel(true)
                                .setPriority(NotificationCompat.PRIORITY_HIGH);
                if (finalPendingIntent != null) {
                    notificationBuilder.setContentIntent(finalPendingIntent);
                }
                if (bmp != null) {
                    if (collapsedView != null && expandedView != null) {
                        notificationBuilder
                                .setCustomContentView(collapsedView)
                                .setCustomBigContentView(expandedView)
                                .setStyle(new NotificationCompat.DecoratedCustomViewStyle());
                    } else {
                        Bitmap safeBigPicture = bmp;
                        try {
                            Bitmap copied = bmp.copy(bmp.getConfig() != null ? bmp.getConfig() : Bitmap.Config.ARGB_8888, false);
                            if (copied != null) {
                                safeBigPicture = copied;
                            }
                        } catch (Exception e) {
                            Log.w(TAG, "Failed to copy bitmap for BigPictureStyle; using original", e);
                        }
                        notificationBuilder.setStyle(
                                new NotificationCompat.BigPictureStyle()
                                        .bigPicture(safeBigPicture)
                        );
                    }
                } else {
                    notificationBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(finalMessageBody));
                }
                NotificationManager notificationManager =
                        (NotificationManager) this.getSystemService(Context.NOTIFICATION_SERVICE);
                if (notificationManager != null) {
                    notificationManager.notify(notificationId, notificationBuilder.build());
                    Log.d(TAG, "📲 Notification shown successfully with ID: " + notificationId + " (image=" + (bmp != null) + ")");
                    Log.d(TAG, "🚀 === MESSAGE RECEIVED ENDS ===");
                } else {
                    Log.e(TAG, "❌ NotificationManager is null; cannot display notification");
                }
            }).start();
        } else {
            NotificationCompat.Builder notificationBuilder =
                    new NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
                            .setSmallIcon(R.mipmap.ic_launcher)
                            .setContentTitle(finalTitle)
                            .setContentText(finalMessageBody)
                            .setAutoCancel(true)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setStyle(new NotificationCompat.BigTextStyle().bigText(finalMessageBody));
            if (finalPendingIntent != null) {
                notificationBuilder.setContentIntent(finalPendingIntent);
            }
            NotificationManager notificationManager =
                    (NotificationManager) this.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.notify(notificationId, notificationBuilder.build());
                Log.d(TAG, "📲 Notification shown successfully with ID: " + notificationId);
            } else {
                Log.e(TAG, "❌ NotificationManager is null; cannot display notification");
            }
        }
    }
    /**
     * Creates an optimal 16:9 image for notifications
     * Works across all Android OS versions and screen sizes
     */
    private Bitmap createOptimal16x9Image(Bitmap source) {
        if (source == null) return null;
        try {
            // Get screen width
            WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            DisplayMetrics metrics = new DisplayMetrics();
            if (wm != null) {
                wm.getDefaultDisplay().getMetrics(metrics);
            }
            // Calculate notification content width (screen width minus system padding)
            // Different Android versions have different notification padding
            int screenWidth = metrics.widthPixels;
            int notificationPadding = (int) (32 * metrics.density); // Approximate padding
            int targetWidth = screenWidth - notificationPadding;
            // Cap at reasonable maximum for performance
            if (targetWidth > 1080) {
                targetWidth = 1080;
            }
            // Calculate 16:9 height
            int targetHeight = (int) (targetWidth / 16f * 9f);
            Log.d(TAG, "Target dimensions: " + targetWidth + "x" + targetHeight);
            // First crop to 16:9 aspect ratio
            Bitmap cropped = cropCenterToAspect(source, 16f / 9f, 0);
            // Then scale to target dimensions
            if (cropped.getWidth() != targetWidth || cropped.getHeight() != targetHeight) {
                Bitmap scaled = Bitmap.createScaledBitmap(cropped, targetWidth, targetHeight, true);
                return scaled;
            }
            return cropped;
        } catch (Exception e) {
            Log.e(TAG, "Error creating optimal 16:9 image", e);
            // Fallback to basic crop
            return cropCenterToAspect(source, 16f / 9f, 1024);
        }
    }
    private static Bitmap downloadBitmap(String urlString) {
        HttpURLConnection connection = null;
        InputStream input = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setInstanceFollowRedirects(true);
            connection.connect();
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new RuntimeException("HTTP " + code);
            }
            input = connection.getInputStream();
            Bitmap bmp = BitmapFactory.decodeStream(input);
            if (bmp == null) {
                throw new RuntimeException("Bitmap decode failed");
            }
            return bmp;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (input != null) input.close();
            } catch (Exception ignored) {
            }
            if (connection != null) {
                try {
                    connection.disconnect();
                } catch (Exception ignored) {
                }
            }
        }
    }
    private static Boolean parseBooleanOrNull(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        if ("1".equals(v)) return true;
        if ("0".equals(v)) return false;
        if ("true".equalsIgnoreCase(v)) return true;
        if ("false".equalsIgnoreCase(v)) return false;
        return null;
    }
    private static String firstNonEmpty(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (v != null) {
                String t = v.trim();
                if (!t.isEmpty()) return t;
            }
        }
        return null;
    }
    private static String normalizeUrl(String url) {
        if (url == null) return DEFAULT_REDIRECT_LINK;
        String u = url.trim();
        if (u.isEmpty()) return DEFAULT_REDIRECT_LINK;
        if (!u.startsWith("http://") && !u.startsWith("https://")) {
            u = "https://" + u;
        }
        return u;
    }
    private static Bitmap cropCenterSquare(Bitmap src, int targetSizePx) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        int size = Math.min(w, h);
        int x = (w - size) / 2;
        int y = (h - size) / 2;
        Bitmap cropped = Bitmap.createBitmap(src, x, y, size, size);
        if (targetSizePx > 0 && (cropped.getWidth() != targetSizePx || cropped.getHeight() != targetSizePx)) {
            Bitmap scaled = Bitmap.createScaledBitmap(cropped, targetSizePx, targetSizePx, true);
            return scaled;
        }
        return cropped;
    }
    private static Bitmap cropCenterToAspect(Bitmap src, float targetAspect, int maxWidthPx) {
        if (src == null) return null;
        if (targetAspect <= 0f) return src;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 0 || h <= 0) return src;
        float srcAspect = (float) w / (float) h;
        int cropW = w;
        int cropH = h;
        if (srcAspect > targetAspect) {
            cropW = Math.round(h * targetAspect);
            cropH = h;
        } else {
            cropW = w;
            cropH = Math.round(w / targetAspect);
        }
        cropW = Math.min(cropW, w);
        cropH = Math.min(cropH, h);
        int x = (w - cropW) / 2;
        int y = (h - cropH) / 2;
        Bitmap cropped = Bitmap.createBitmap(src, x, y, cropW, cropH);
        if (maxWidthPx > 0 && cropped.getWidth() > maxWidthPx) {
            int newW = maxWidthPx;
            int newH = Math.round(((float) cropped.getHeight() / (float) cropped.getWidth()) * newW);
            Bitmap scaled = Bitmap.createScaledBitmap(cropped, newW, newH, true);
            return scaled;
        }
        return cropped;
    }
    private boolean isAppInForeground() {
        try {
            ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            if (activityManager == null) return false;
            java.util.List<ActivityManager.RunningAppProcessInfo> processes = activityManager.getRunningAppProcesses();
            if (processes == null) return false;
            String myPackage = getPackageName();
            for (ActivityManager.RunningAppProcessInfo process : processes) {
                if (process != null
                        && process.processName != null
                        && process.processName.equals(myPackage)) {
                    int importance = process.importance;
                    return importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                            || importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to detect app foreground state", e);
        }
        return false;
    }
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "🔑 New FCM Token: " + token);
    }
}
