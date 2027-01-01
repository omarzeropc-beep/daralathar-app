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

/** إشعارات العروض والكتب الجديدة والأذكار وترشيح الكتاب، من ملف content/notifications.json */
final class Notify {
    private static final String FEED =
        "https://raw.githubusercontent.com/omarzeropc-beep/daralathar-app/main/content/notifications.json";
    private static final int JOB = 1;
    // المواعيد: أذكار الصباح، ترشيح كتاب، أذكار المساء، ثم إشعارا الجمعة
    private static final int[][] TIMES = {{9, 0}, {13, 0}, {16, 30}, {11, 0}, {15, 0}};
    private static final int FRIDAY_PRAYER = 3, FRIDAY_DUA = 4;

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
        for (int slot = 0; slot < TIMES.length; slot++) {
            Calendar next = Calendar.getInstance();
            next.set(Calendar.HOUR_OF_DAY, TIMES[slot][0]);
            next.set(Calendar.MINUTE, TIMES[slot][1]);
            next.set(Calendar.SECOND, 0);
            // إن تأخر المنبه أقل من ساعة ولم يظهر بعد لا نؤجله للغد
            boolean done = prefs(c).getLong("shown" + slot, -1) == today();
            if (done || System.currentTimeMillis() > next.getTimeInMillis() + 60 * 60 * 1000L) {
                next.add(Calendar.DAY_OF_MONTH, 1);
            }
            while (slot >= FRIDAY_PRAYER && next.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) {
                next.add(Calendar.DAY_OF_MONTH, 1);
            }
            PendingIntent alarm = PendingIntent.getBroadcast(c, slot,
                new Intent(c, AlarmReceiver.class).putExtra("slot", slot),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE))
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), alarm);
        }
    }

    private static long today() {
        long now = System.currentTimeMillis();
        return (now + java.util.TimeZone.getDefault().getOffset(now)) / 86400000L;
    }

    private static boolean isFriday() {
        return Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY;
    }

    static void onAlarm(Context c, int slot) {
        if (prefs(c).getLong("shown" + slot, -1) == today()) return;
        prefs(c).edit().putLong("shown" + slot, today()).apply();
        if (slot == 0) {
            show(c, "adhkar", "أذكار الصباح والمساء", 2, "🌤️ أذكار الصباح",
                "لا تنسَ أذكار الصباح ﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾", "");
        } else if (slot == 2) {
            show(c, "adhkar", "أذكار الصباح والمساء", 3, "🌙 أذكار المساء",
                "لا تنسَ أذكار المساء، وحصّن نفسك قبل أن ينقضي نهارك", "");
        } else if (slot == FRIDAY_PRAYER) {
            if (isFriday()) show(c, "friday", "تذكير الجمعة", 4, "🕌 فضل صلاة الجمعة",
                "قال ﷺ: «الصلوات الخمس، والجمعة إلى الجمعة، ورمضان إلى رمضان، مكفرات ما بينهن إذا اجتنب الكبائر» رواه مسلم. فبكِّر إليها.", "");
        } else if (slot == FRIDAY_DUA) {
            if (isFriday()) show(c, "friday", "تذكير الجمعة", 5, "🤲 ساعة الإجابة يوم الجمعة",
                "قال ﷺ: «فيه ساعة لا يوافقها عبد مسلم وهو قائم يصلي يسأل الله تعالى شيئًا إلا أعطاه إياه» متفق عليه. فأكثر من الدعاء، وتحرَّها آخر ساعة بعد العصر.", "");
        } else if (isFriday()) {
            // الجمعة: تذكير بالكهف بدل ترشيح الكتاب
            show(c, "friday", "تذكير الجمعة", 6, "📖 سورة الكهف",
                "لا تنسَ قراءة سورة الكهف. قال ﷺ: «من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين» رواه الحاكم والبيهقي، وصححه الألباني.", "");
        } else {
            showBook(c);
        }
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

    private static void showBook(Context c) {
        try {
            JSONArray books = new JSONArray(prefs(c).getString("quotes", "[]"));
            if (books.length() == 0) return;
            JSONObject b = books.getJSONObject((int) (today() % books.length()));
            show(c, "quotes", "ترشيح كتاب", 1, "📚 نرشح لكم: " + b.optString("book"),
                b.optString("text"), b.optString("url"));
        } catch (Exception e) {
            // عنصر غير صالح: نتجاهله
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
