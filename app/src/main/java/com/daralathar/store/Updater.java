package com.daralathar.store;

import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.net.HttpURLConnection;
import java.net.URL;

/** تحديث نسخة الرابط المباشر من آخر إصدار على GitHub */
final class Updater {
    private static final String LATEST = "https://github.com/omarzeropc-beep/daralathar-app/releases/latest";
    private static boolean busy;

    /** نسخة جوجل بلاي لا تحمل الإذن فلا تعرض التحديث */
    static boolean enabled(Context c) {
        try {
            String[] all = c.getPackageManager().getPackageInfo(
                c.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
            for (String p : all) {
                if (p.equals("android.permission.REQUEST_INSTALL_PACKAGES")) return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /** asked: المستخدم ضغط الزر بنفسه فنخبره بالنتيجة */
    static void check(Activity a, boolean asked) {
        if (!enabled(a)) return;
        new Thread(() -> {
            int latest = 0, mine = 0;
            try {
                HttpURLConnection http = (HttpURLConnection) new URL(LATEST).openConnection();
                http.setInstanceFollowRedirects(false);
                http.setConnectTimeout(10000);
                http.setReadTimeout(10000);
                String to = http.getHeaderField("Location");
                latest = Integer.parseInt(to.substring(to.lastIndexOf("/v") + 2));
                mine = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionCode;
            } catch (Exception e) {
                latest = 0;
            }
            int l = latest, m = mine;
            a.runOnUiThread(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                if (l > m) {
                    prompt(a);
                } else if (asked) {
                    toast(a, l == 0 ? "تعذر التحقق، تأكد من الإنترنت" : "لديك أحدث إصدار");
                }
            });
        }).start();
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable round(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    private static TextView text(Context c, Typeface face, String s, int size, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(face);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private static void add(LinearLayout to, View v, int width, int height, int topMargin) {
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(width, height);
        at.gravity = Gravity.CENTER_HORIZONTAL;
        at.topMargin = dp(to.getContext(), topMargin);
        to.addView(v, at);
    }

    /** بطاقة التحديث: شعار، وزر ذهبي يتحول إلى شريط تقدم */
    private static void prompt(Activity a) {
        Typeface face = Typeface.createFromAsset(a.getAssets(), "tajawal.ttf");
        int wide = LinearLayout.LayoutParams.MATCH_PARENT, wrap = LinearLayout.LayoutParams.WRAP_CONTENT;
        Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        GradientDrawable back = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFF0F5A3F, 0xFF06331F});
        back.setCornerRadius(dp(a, 28));
        back.setStroke(dp(a, 1), 0xFFE0AE58);
        card.setBackground(back);
        card.setPadding(dp(a, 24), dp(a, 24), dp(a, 24), dp(a, 14));

        ImageView logo = new ImageView(a);
        logo.setImageResource(R.drawable.logo_white);
        add(card, logo, dp(a, 160), dp(a, 90), 0);
        add(card, text(a, face, "✨ نسخة جديدة جاهزة", 20, 0xFFF7F3E8), wide, wrap, 14);
        TextView info = text(a, face, "حدّث التطبيق لتحصل على أحدث المزايا والتحسينات.", 14, 0xFFE9DFC4);
        add(card, info, wide, wrap, 8);

        ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(ColorStateList.valueOf(0xFFE0AE58));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0x55FFFFFF));
        bar.setVisibility(View.GONE);
        add(card, bar, wide, dp(a, 10), 18);

        TextView go = text(a, face, "تحديث الآن", 17, 0xFF06331F);
        go.setBackground(round(a, 0xFFE0AE58, 26));
        add(card, go, wide, dp(a, 52), 18);
        TextView later = text(a, face, "لاحقًا", 14, 0xFFE9DFC4);
        add(card, later, wide, dp(a, 44), 4);

        go.setOnClickListener(v -> {
            if (busy) return;
            go.setVisibility(View.GONE);
            bar.setVisibility(View.VISIBLE);
            info.setText("جارٍ تنزيل التحديث...");
            later.setText("إخفاء");
            download(a, dialog, bar, info);
        });
        later.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(card);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        dialog.show();
        window.setLayout(Math.min(dp(a, 340), a.getResources().getDisplayMetrics().widthPixels - dp(a, 40)),
            wrap);
    }

    private static void download(Activity a, Dialog dialog, ProgressBar bar, TextView info) {
        busy = true;
        DownloadManager dm = (DownloadManager) a.getSystemService(Context.DOWNLOAD_SERVICE);
        long id = dm.enqueue(new DownloadManager.Request(Uri.parse(LATEST + "/download/daralathar.apk"))
            .setTitle("تحديث دار الآثار")
            .setMimeType("application/vnd.android.package-archive")
            .setDestinationInExternalFilesDir(a, Environment.DIRECTORY_DOWNLOADS,
                "update-" + System.currentTimeMillis() + ".apk"));
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int status = DownloadManager.STATUS_FAILED;
                try (Cursor c = dm.query(new DownloadManager.Query().setFilterById(id))) {
                    if (c.moveToFirst()) {
                        status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                        long got = c.getLong(c.getColumnIndexOrThrow(
                            DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        long all = c.getLong(c.getColumnIndexOrThrow(
                            DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                        if (all > 0) bar.setProgress((int) (got * 100 / all));
                    }
                }
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    busy = false;
                    if (dialog.isShowing() && !a.isDestroyed()) dialog.dismiss();
                    install(a, dm.getUriForDownloadedFile(id));
                } else if (status == DownloadManager.STATUS_FAILED) {
                    busy = false;
                    info.setText("فشل التنزيل، تأكد من الإنترنت ثم حاول مرة أخرى.");
                    toast(a, "فشل تنزيل التحديث");
                } else {
                    handler.postDelayed(this, 500);
                }
            }
        }, 500);
    }

    private static void install(Activity a, Uri apk) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW)
                .setDataAndType(apk, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            toast(a, "افتح ملف التحديث من التنزيلات");
        }
    }

    private static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_LONG).show();
    }
}
