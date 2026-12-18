package com.example.classtimetable;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** Small playful widget: current time + the class synced to it, at any size. */
public class ClassWidget extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.example.classtimetable.REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        updateAll(context, manager, appWidgetIds);
        scheduleAlarm(context);
        fetchRemote(context, manager, appWidgetIds);
    }

    @Override
    public void onEnabled(Context context) {
        scheduleAlarm(context);
    }

    @Override
    public void onDisabled(Context context) {
        cancelAlarm(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName cn = new ComponentName(context, ClassWidget.class);

        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || ACTION_REFRESH.equals(action)) {
            scheduleAlarm(context);
            int[] ids = manager.getAppWidgetIds(cn);
            updateAll(context, manager, ids);
            fetchRemote(context, manager, ids);
        }
    }

    private static void updateAll(Context context, AppWidgetManager manager, int[] ids) {
        if (ids == null) return;
        for (int id : ids) {
            Bundle opts = manager.getAppWidgetOptions(id);
            int w = opts == null ? 250 : opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
            int h = opts == null ? 110 : opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110);
            manager.updateAppWidget(id, buildViews(context, w, h));
        }
    }

    private static RemoteViews buildViews(Context context, int widthDp, int heightDp) {
        String pkg = context.getPackageName();
        RemoteViews views = new RemoteViews(pkg,
                heightDp < 90 ? R.layout.widget_tiny
                        : (heightDp < 120 ? R.layout.widget_short : R.layout.widget));

        Calendar now = Calendar.getInstance();
        int day = now.get(Calendar.DAY_OF_WEEK);
        int minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        Schedule.ClassItem[] items = loadItems(context, day);

        // Time is drawn by TextClock — the system keeps it accurate every minute
        // without waking this app or firing an alarm.

        int current = -1, next = -1;
        for (int i = 0; i < items.length; i++) {
            if (minutes >= items[i].start && minutes < items[i].end) current = i;
            if (minutes < items[i].start && next == -1) next = i;
        }

        String classLine, nextLine;
        int bg;
        Schedule.Leisure ls;
        if (day == Calendar.SUNDAY) {
            // Sunday daytime specials first; from 10 PM (and before 9:30 AM)
            // Sunday follows the regular leisure cycle like other days.
            ls = Schedule.sundayLine(minutes);
            if (ls == null && (minutes >= 1320 || minutes < 570)) {
                ls = Schedule.leisure(minutes);
            }
        } else {
            ls = Schedule.leisure(minutes);
        }
        Schedule.Leisure custom = ls == null ? Schedule.custom(day, minutes) : null;
        if (ls != null) {
            classLine = ls.text;
            bg = bgFor(ls.key);
        } else if (custom != null) {
            classLine = custom.text;
            bg = R.drawable.grad_neutral;
        } else if (current >= 0) {
            classLine = "Now · " + items[current].subject;
            bg = bgFor(items[current]);
        } else if (next >= 0) {
            classLine = "Next " + items[next].shortTime() + " · " + items[next].subject;
            bg = bgFor(items[next]);
        } else {
            classLine = items.length == 0 ? "No classes today" : "Classes over for today";
            bg = R.drawable.grad_neutral;
        }
        views.setTextViewText(R.id.classText, classLine);
        views.setTextColor(R.id.classText, 0xFFFFFFFF);
        views.setImageViewResource(R.id.bg, bg);

        if (day == Calendar.SUNDAY) {
            String window = Schedule.sundayWindow(minutes);
            nextLine = window == null ? "No classes today" : window;
        } else if (next >= 0) nextLine = "Next " + items[next].shortTime() + " · " + items[next].subject;
        else if (current >= 0) nextLine = "No more classes today";
        else nextLine = "Tap for full timetable";
        views.setTextViewText(R.id.nextText, nextLine);

        // Adaptive typography so short widgets never clip their content.
        if (heightDp < 90) {
            views.setTextViewTextSize(R.id.classText, TypedValue.COMPLEX_UNIT_SP, 15f);
            views.setViewVisibility(R.id.header_row, View.GONE);
        } else if (heightDp < 120) {
            views.setTextViewTextSize(R.id.classText, TypedValue.COMPLEX_UNIT_SP, 17f);
            views.setViewVisibility(R.id.header_row, View.VISIBLE);
        } else {
            views.setTextViewTextSize(R.id.classText, TypedValue.COMPLEX_UNIT_SP, 22f);
            views.setViewVisibility(R.id.header_row, View.VISIBLE);
        }
        views.setViewVisibility(R.id.nextText,
                heightDp >= 150 ? View.VISIBLE : View.GONE);

        // Tap anywhere to open the full weekly timetable.
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(context, 0, openApp,
                piFlags());
        views.setOnClickPendingIntent(R.id.widget_root, openPi);

        // Tap ↻ to force an immediate re-sync.
        Intent refresh = new Intent(context, ClassWidget.class).setAction(ACTION_REFRESH);
        PendingIntent refreshPi = PendingIntent.getBroadcast(context, 1, refresh,
                piFlags());
        views.setOnClickPendingIntent(R.id.refreshText, refreshPi);

        return views;
    }

    private static int bgFor(String key) {
        // Slot-wise varied leisure gradients (match app GRAD + grad_*.xml).
        if ("rest".equals(key)) return R.drawable.grad_rest;
        if ("chadukondi".equals(key)) return R.drawable.grad_chadukondi;
        if ("paduko".equals(key)) return R.drawable.grad_paduko;
        if ("topper".equals(key)) return R.drawable.grad_topper;
        if ("proxy".equals(key)) return R.drawable.grad_proxy;
        if ("nidra".equals(key)) return R.drawable.grad_nidra;
        if ("padukunta".equals(key)) return R.drawable.grad_padukunta;
        if ("sunday".equals(key)) return R.drawable.grad_sunday;
        return R.drawable.grad_neutral;
    }

    private static int bgFor(Schedule.ClassItem item) {
        String t = item.teachers;
        String[] female = {"Dr. Sahithi","Dr. Priyanka","Dr. Cithanjali","Dr. Jayanthi",
                "Dr. Suchithra","Dr. Sreeshamna","Dr. Thiyaga Priya","Dr. Rahena"};
        String[] male = {"Dr. Naik","Dr. Pradeep","Dr. Veerendranth"};
        for (String f : female) if (t.startsWith(f)) return R.drawable.grad_female;
        for (String m : male) if (t.startsWith(m)) return R.drawable.grad_male;
        return R.drawable.grad_neutral;
    }

    /** Mutability flag is required on Android 12+, but doesn't exist before API 23. */
    private static int piFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }

    private static String dayName(int day) {
        switch (day) {
            case Calendar.SUNDAY: return "SUNDAY";
            case Calendar.MONDAY: return "MONDAY";
            case Calendar.TUESDAY: return "TUESDAY";
            case Calendar.WEDNESDAY: return "WEDNESDAY";
            case Calendar.THURSDAY: return "THURSDAY";
            case Calendar.FRIDAY: return "FRIDAY";
            default: return "SATURDAY";
        }
    }

    private static int[] parseHM(String hm) {
        String[] p = hm.split(":");
        return new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1])};
    }

    /** Remote timetable (timetable.json on Pages) with bundled fallback, plus Dec-2026-style clinical roster by login batch. */
    private static Schedule.ClassItem[] loadItems(Context ctx, int day) {
        Schedule.ClassItem[] base = null;
        JSONObject root = null;
        try {
            String json = ctx.getSharedPreferences("remote_tt", Context.MODE_PRIVATE).getString("json", null);
            if (json != null) {
                root = new JSONObject(json);
                JSONObject days = root.optJSONObject("days");
                JSONArray arr = days != null ? days.optJSONArray(dayName(day)) : null;
                if (arr != null) {
                    ArrayList<Schedule.ClassItem> list = new ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o == null) continue;
                        int[] sm = parseHM(o.optString("s", "09:30")), em = parseHM(o.optString("e", "10:30"));
                        list.add(new Schedule.ClassItem(sm[0], sm[1], em[0], em[1],
                                o.optString("sub", ""), o.optString("t", "")));
                    }
                    base = list.toArray(new Schedule.ClassItem[0]);
                }
            }
        } catch (Exception ignored) {}
        if (base == null) base = Schedule.forDay(day);
        try {
            if (root == null) {
                String json = ctx.getSharedPreferences("remote_tt", Context.MODE_PRIVATE).getString("json", null);
                if (json != null) root = new JSONObject(json);
            }
            if (root != null) {
                JSONObject rosAll = root != null ? root.optJSONObject("clinicalRoster") : null;
                if (rosAll == null) {
                    rosAll = new JSONObject();
                    String[][] rows = {
                        {"2026-12-18", "Praveen Sir", "Priyanka Mam", "Rahena Mam", "Jayanthi Mam"},
                        {"2026-12-21", "Nagasree Mam", "Jayanthi Mam", "CAMP", "CAMP"},
                        {"2026-12-22", "Sahithi Mam", "Suchitra Mam", "Veerendra Sir", "Priyanka Mam"},
                        {"2026-12-28", "CAMP", "CAMP", "Jayanthi Mam", "Nagasree Mam"},
                        {"2026-12-29", "Priyanka Mam", "Sahithi Mam", "Suchitra Mam", "Veerendra Sir"},
                        {"2026-12-31", "Shamna Mam", "Suchitra Mam", "Rahena Mam", "Sravya Mam"}
                    };
                    String[] keys = {"A", "B", "C", "D"};
                    for (String[] r : rows) {
                        JSONObject dayObj = new JSONObject();
                        for (int k = 0; k < 4; k++) dayObj.put(keys[k], r[k + 1]);
                        rosAll.put(r[0], dayObj);
                    }
                }
                String batch = ctx.getSharedPreferences("user_prefs", Context.MODE_PRIVATE).getString("batch", "");
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
                JSONObject ros = rosAll != null ? rosAll.optJSONObject(today) : null;
                String cell = (ros != null && !batch.isEmpty()) ? ros.optString(batch, "") : "";
                if (!cell.isEmpty()) {
                    for (int i = 0; i < base.length; i++) {
                        String subj = base[i].subject.toLowerCase(Locale.US);
                        if (subj.contains("clinical") || subj.contains("camp")) {
                            if (cell.equals("CAMP")) {
                                base[i] = new Schedule.ClassItem(9, 30, 12, 45, "Camp", "");
                            } else {
                                base[i] = new Schedule.ClassItem(base[i].start / 60, base[i].start % 60, 11, 30, base[i].subject, cell);
                            }
                            break;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return base;
    }

    private static void fetchRemote(final Context ctx, final AppWidgetManager manager, final int[] ids) {
        new Thread(new Runnable() {
            @Override public void run() {
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL("https://aecym-builds.github.io/Ryzentronz/timetable.json").openConnection();
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setUseCaches(false);
                    if (conn.getResponseCode() != 200) return;
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    String json = sb.toString();
                    new JSONObject(json); // validate before caching
                    ctx.getSharedPreferences("remote_tt", Context.MODE_PRIVATE).edit().putString("json", json).apply();
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                        @Override public void run() { updateAll(ctx, manager, ids); }
                    });
                } catch (Exception ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }).start();
    }

    private static void scheduleAlarm(Context context) {
        Intent intent = new Intent(context, ClassWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(context, 2, intent,
                piFlags());
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) {
            // TextClock handles the minute-by-minute time by itself. This
            // one-shot alarm fires exactly at the next moment the word
            // (class / leisure / custom slot) changes, then re-arms itself
            // in onReceive. No polling, no fixed delay.
            Calendar now = Calendar.getInstance();
            int day = now.get(Calendar.DAY_OF_WEEK);
            int minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
            int delta = Schedule.minutesToNextChange(day, minutes);
            Calendar trigger = (Calendar) now.clone();
            trigger.add(Calendar.MINUTE, delta);
            trigger.set(Calendar.SECOND, 0);
            trigger.set(Calendar.MILLISECOND, 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC, trigger.getTimeInMillis(), pi);
            } else {
                alarm.set(AlarmManager.RTC, trigger.getTimeInMillis(), pi);
            }
        }
    }

    private static void cancelAlarm(Context context) {
        Intent intent = new Intent(context, ClassWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(context, 2, intent,
                piFlags());
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) alarm.cancel(pi);
    }
}
