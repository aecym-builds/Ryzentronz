package com.example.classtimetable;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.os.Environment;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.media.AudioAttributes;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;
import org.json.JSONArray;
import org.json.JSONObject;

/** Offline WebView wrapper for the Class Timetable app. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFF000000));
        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(false);
        s.setTextZoom(100);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setGeolocationEnabled(false);
        s.setSavePassword(false);
        s.setSaveFormData(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setRenderPriority(WebSettings.RenderPriority.HIGH);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
                    return true;
                }
                return !url.startsWith("file:///android_asset/");
            }
        });
        web.addJavascriptInterface(new RemindersBridge(), "AndroidReminders");
        web.loadUrl("file:///android_asset/index.html");
        checkForUpdate();
    }

    private void requestNotificationPermission() {
        // Asked once, on first resume after install (visible, not behind the splash).
        try {
            android.content.SharedPreferences pr = getSharedPreferences("app_prefs", MODE_PRIVATE);
            if (pr.getBoolean("perm_asked", false)) return;
            pr.edit().putBoolean("perm_asked", true).apply();
        } catch (Exception ignored) {}
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }

    private void checkForUpdate() {
        new Thread(new Runnable() {
            @Override public void run() {
                HttpURLConnection conn = null;
                try {
                    android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                    long installedAt = pi.lastUpdateTime;
                    final String installedVer = pi.versionName == null ? "" : pi.versionName;
                    URL url = new URL("https://api.github.com/repos/aecym-builds/Ryzentronz/releases/latest");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    if (conn.getResponseCode() != 200) return;
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject rel = new JSONObject(sb.toString());
                    JSONArray assets = rel.optJSONArray("assets");
                    if (assets == null) return;
                    String dlUrl = null;
                    long remoteMs = 0;
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                    fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        if (a.optString("name", "").endsWith(".apk")) {
                            dlUrl = a.optString("browser_download_url", "");
                            String upd = a.optString("updated_at", "");
                            if (!upd.isEmpty()) remoteMs = fmt.parse(upd).getTime();
                            break;
                        }
                    }
                    String tag = rel.optString("tag_name", "").replaceFirst("^v", "");
                    boolean newer = !tag.isEmpty() && isNewerVersion(tag, installedVer);
                    if (dlUrl == null || dlUrl.isEmpty() || !newer) {
                        // Already on (or ahead of) the latest release: clear any stale update notification.
                        cancelUpdateNotification();
                        return;
                    }
                    final String finalUrl = dlUrl;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (isFinishing()) return;
                            showUpdateNotification(finalUrl);
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Update available")
                                    .setMessage("A new Ryzentronz build is available. Download the APK now?")
                                    .setPositiveButton("Download", new DialogInterface.OnClickListener() {
                                        @Override public void onClick(DialogInterface d, int w) {
                                            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))); }
                                            catch (Exception ignored) {}
                                        }
                                    })
                                    .setNegativeButton("Later", null)
                                    .show();
                        }
                    });
                } catch (Exception ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }).start();
    }

    private static boolean isNewerVersion(String remote, String installed) {
        try {
            String[] a = remote.split("\\."), b = installed.split("\\.");
            for (int i = 0; i < Math.max(a.length, b.length); i++) {
                int x = i < a.length ? Integer.parseInt(a[i]) : 0;
                int y = i < b.length ? Integer.parseInt(b[i]) : 0;
                if (x != y) return x > y;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private void cancelUpdateNotification() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(9901);
        } catch (Exception ignored) {}
    }

    private void showUpdateNotification(String url) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm == null) return;
            Notification.Builder b;
            Uri sound = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.notification_tone);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel ch = new NotificationChannel("updates_v3", "App Updates", NotificationManager.IMPORTANCE_HIGH);
                ch.setSound(sound, new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                nm.createNotificationChannel(ch);
                b = new Notification.Builder(this, "updates_v3");
            } else {
                b = new Notification.Builder(this);
            }
            b.setSound(sound);
            Intent dl = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(this, 99, dl, flags);
            Notification n = b.setSmallIcon(R.drawable.app_icon)
                    .setContentTitle("Ryzentronz Update")
                    .setContentText("New version available — tap to download APK")
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(9901, n);
        } catch (Exception ignored) {}
    }

    /** JS bridge: schedule/cancel native reminder alarms that fire when the app is closed. */
    class RemindersBridge {
        @JavascriptInterface
        public void requestPermission() {
            try {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try {
                            if (Build.VERSION.SDK_INT >= 33
                                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                                    != PackageManager.PERMISSION_GRANTED) {
                                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
                            }
                        } catch (Exception ignored) {}
                    }
                });
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public void schedule(int id, String title, long atMs) {
            try {
                final MainActivity a = MainActivity.this;
                final int fid = id; final String ft = title; final long fat = atMs;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try {
                            if (Build.VERSION.SDK_INT >= 33
                                    && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                                    != PackageManager.PERMISSION_GRANTED) {
                                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
                            }
                            BootReceiver.save(a, fid, ft, fat);
                            ReminderReceiver.schedule(a, fid, ft, fat);
                        } catch (Exception ignored) {}
                    }
                });
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public void cancel(int id) {
            try {
                final MainActivity a = MainActivity.this; final int fid = id;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try { BootReceiver.remove(a, fid); ReminderReceiver.cancel(a, fid); }
                        catch (Exception ignored) {}
                    }
                });
            } catch (Exception ignored) {}
        }

        /** In-app APK download via DownloadManager: saves to Downloads and notifies when done. */
        @JavascriptInterface
        public boolean downloadUpdate(String url, String version) {
            try {
                final MainActivity a = MainActivity.this; final String fu = url; final String fv = version;
                final boolean[] ok = {false};
                final Object lock = new Object();
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try {
                            DownloadManager dm = (DownloadManager) a.getSystemService(DOWNLOAD_SERVICE);
                            if (dm != null) {
                                DownloadManager.Request req = new DownloadManager.Request(Uri.parse(fu));
                                req.setTitle("Ryzentronz update");
                                req.setDescription("New version APK");
                                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Ryzentronz-new.apk");
                                req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                                long id = dm.enqueue(req);
                                if (id >= 0) DownloadCompleteReceiver.savePending(a, id, fv);
                                if (id >= 0) {
                                    ok[0] = true;
                                    android.widget.Toast.makeText(a, "Downloading update…", android.widget.Toast.LENGTH_LONG).show();
                                }
                            }
                        } catch (Exception ignored) {}
                        synchronized (lock) { lock.notifyAll(); }
                    }
                });
                synchronized (lock) { lock.wait(4000); }
                return ok[0];
            } catch (Exception ignored) { return false; }
        }

        /** Returns "version|localUri" if a downloaded update is ready to install, "failed" if it failed, "" otherwise. */
        @JavascriptInterface
        public String getPendingUpdate() {
            try {
                android.content.SharedPreferences prefs = getSharedPreferences(DownloadCompleteReceiver.PREFS, MODE_PRIVATE);
                long id = prefs.getLong("id", -1);
                String version = prefs.getString("version", "");
                if (id < 0) return "";
                DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                if (dm == null) return "";
                Cursor c = dm.query(new DownloadManager.Query().setFilterById(id));
                if (c == null) return "";
                try {
                    if (!c.moveToFirst()) return "";
                    int status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        String uri = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI));
                        return uri == null ? "" : (version + "|" + uri);
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        DownloadCompleteReceiver.clearPending(MainActivity.this);
                        return "failed";
                    }
                    return "";
                } finally { c.close(); }
            } catch (Exception ignored) { return ""; }
        }

        /** Opens the Android installer for the downloaded update APK. */
        @JavascriptInterface
        public void installPending() {
            try {
                String pending = getPendingUpdate();
                if (pending.isEmpty() || pending.equals("failed")) return;
                String uri = pending.substring(pending.indexOf('|') + 1);
                Intent install = new Intent(Intent.ACTION_VIEW);
                install.setDataAndType(Uri.parse(uri), "application/vnd.android.package-archive");
                install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(install);
                DownloadCompleteReceiver.clearPending(MainActivity.this);
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public boolean notifGranted() {
            try {
                return Build.VERSION.SDK_INT < 33
                        || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            } catch (Exception ignored) { return true; }
        }

        @JavascriptInterface
        public boolean exactGranted() {
            try {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true;
                android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
                return am != null && am.canScheduleExactAlarms();
            } catch (Exception ignored) { return false; }
        }

        @JavascriptInterface
        public void openExactSettings() {
            try {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try {
                            Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:" + getPackageName()));
                            startActivity(i);
                        } catch (Exception ignored) {}
                    }
                });
            } catch (Exception ignored) {}
        }

        /** Mirror the login batch into native prefs so the widget can show batch clinicals/camp. */
        @JavascriptInterface
        public void setBatch(String b) {
            try { getSharedPreferences("user_prefs", MODE_PRIVATE).edit().putString("batch", b).apply(); }
            catch (Exception ignored) {}
        }

        /** Manual update-check notification (download-symbol tap): newer version -> notification whose tap downloads the APK. */
        @JavascriptInterface
        public void notifyUpdate(String version, String url) {
            try {
                final MainActivity a = MainActivity.this; final String fu = url;
                runOnUiThread(new Runnable() {
                    @Override public void run() { a.showUpdateNotification(fu); }
                });
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        if (web != null) web.onResume();
        super.onResume();
        requestNotificationPermission();
        if (web != null) web.loadUrl("javascript:render()");
    }
}
