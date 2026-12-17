package com.example.classtimetable;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import java.util.Map;

/** Re-arms reminder alarms after reboot from the bridge's SharedPreferences mirror. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("reminders", Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            try {
                String[] parts = String.valueOf(e.getValue()).split("\\|", 2);
                long at = Long.parseLong(parts[0]);
                if (at > now) {
                    ReminderReceiver.schedule(context, Integer.parseInt(e.getKey()), Uri.decode(parts[1]), at);
                }
            } catch (Exception ignored) {
            }
        }
    }

    static void save(Context ctx, int id, String title, long atMs) {
        ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE).edit()
                .putString(String.valueOf(id), atMs + "|" + Uri.encode(title)).apply();
    }

    static void remove(Context ctx, int id) {
        ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE).edit()
                .remove(String.valueOf(id)).apply();
    }
}
