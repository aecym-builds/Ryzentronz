package com.example.classtimetable;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

import java.util.Set;

/** Fires when an in-app update download finishes: posts a tap-to-install notification. */
public class DownloadCompleteReceiver extends BroadcastReceiver {
    static final String PREFS = "pending_update";

    static void savePending(Context ctx, long downloadId, String version) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong("id", downloadId)
                .putString("version", version)
                .apply();
    }

    static void clearPending(Context ctx) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            long id = intent.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (id < 0 || id != prefs.getLong("id", -1)) return;
            String version = prefs.getString("version", "");

            android.app.DownloadManager dm = (android.app.DownloadManager)
                    context.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) return;
            android.app.DownloadManager.Query q = new android.app.DownloadManager.Query().setFilterById(id);
            Cursor c = dm.query(q);
            if (c == null) return;
            String uri = null;
            int status = -1;
            try {
                if (c.moveToFirst()) {
                    status = c.getInt(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS));
                    uri = c.getString(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_LOCAL_URI));
                }
            } finally {
                c.close();
            }
            if (status != android.app.DownloadManager.STATUS_SUCCESSFUL || uri == null) {
                clearPending(context);
                return;
            }

            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            Uri sound = Uri.parse("android.resource://" + context.getPackageName() + "/" + R.raw.notification_tone);
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel ch = new NotificationChannel("updates_v2", "App Updates", NotificationManager.IMPORTANCE_HIGH);
                ch.setSound(sound, new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                nm.createNotificationChannel(ch);
                b = new Notification.Builder(context, "updates_v2");
            } else {
                b = new Notification.Builder(context);
            }
            b.setSound(sound);
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(Uri.parse(uri), "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(context, 9902, install, flags);
            Notification n = b.setSmallIcon(R.drawable.app_icon)
                    .setContentTitle("Update downloaded")
                    .setContentText(version + " ready — tap to install")
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(9902, n);
        } catch (Exception ignored) {}
    }
}
