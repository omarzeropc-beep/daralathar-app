package com.daralathar.store;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/** إشعارات العروض والكتب الجديدة واقتباس الصباح، من ملف content/notifications.json */
final class Notify {
    private static final String FEED =
        "https://raw.githubusercontent.com/omarzeropc-beep/daralathar-app/main/content/notifications.json";
    private static final int JOB = 1;
    private static final int HOUR = 10;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("notify", Context.MODE_PRIVATE);
    }

    static void schedule(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            // القناة التي تظهر فيها إشعارات Firebase
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE))
                .createNotificationChannel(new NotificationChannel(
                    "offers", "العروض والإصدارات الجديدة", NotificationManager.IMPORTANCE_DEFAULT));
        }
        JobScheduler jobs = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (jobs.getPendingJob(JOB) == null) {
            jobs.schedule(new JobInfo.Builder(JOB, new ComponentName(c, FeedJob.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(60 * 60 * 1000L)
                .setPersisted(true)
                .build());
        }
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, HOUR);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_MONTH, 1);
        PendingIntent quote = PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmReceiver.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE))
            .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), quote);
    }

    /** يُستدعى من خيط خلفي */
    static synchronized void refresh(Context c) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(FEED).openConnection();
            http.setConnectTimeout(15000);
            http.setReadTimeout(15000);
            if (http.getResponseCode() != 200) return;
            String body;
            try (InputStream in = http.getInputStream();
                 Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
                body = s.next();
            }
            JSONObject feed = new JSONObject(body);
            JSONArray quotes = feed.optJSONArray("quotes");
            SharedPreferences p = prefs(c);
            Set<String> seen = new HashSet<>(p.getStringSet("seen", new HashSet<>()));
            boolean first = !p.contains("seen");
            JSONArray news = feed.optJSONArray("announcements");
            for (int i = 0; news != null && i < news.length(); i++) {
                JSONObject n = news.getJSONObject(i);
                String id = n.getString("id");
                // أول تشغيل: لا نرسل العروض القديمة
                if (seen.add(id) && !first) {
                    show(c, "offers", "العروض والإصدارات الجديدة", id.hashCode(),
                        n.getString("title"), n.optString("body"), n.optString("url"));
                }
            }
            p.edit().putStringSet("seen", seen)
                .putString("quotes", quotes == null ? "[]" : quotes.toString()).apply();
        } catch (Exception e) {
            // لا إنترنت أو خطأ في الملف: نحاول لاحقًا
        }
    }

    static void showQuote(Context c) {
        try {
            JSONArray quotes = new JSONArray(prefs(c).getString("quotes", "[]"));
            if (quotes.length() == 0) return;
            long day = (System.currentTimeMillis()
                + java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis())) / 86400000L;
            JSONObject q = quotes.getJSONObject((int) (day % quotes.length()));
            show(c, "quotes", "اقتباس الصباح", 1, "📖 " + q.optString("book", "من إصدارات دار الآثار"),
                q.getString("text"), q.optString("url"));
        } catch (Exception e) {
            // اقتباس غير صالح: نتجاهله
        }
    }

    static void show(Context c, String channel, String channelName, int id,
                             String title, String text, String url) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                channel, channelName, NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(c, channel);
        } else {
            b = new Notification.Builder(c);
        }
        Intent open = new Intent(c, MainActivity.class).putExtra("url", url)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        b.setSmallIcon(R.drawable.ic_notify)
            .setColor(c.getColor(R.color.brand))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(c, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        nm.notify(id, b.build());
    }
}
