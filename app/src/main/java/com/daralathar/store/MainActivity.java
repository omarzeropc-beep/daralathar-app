package com.daralathar.store;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String HOME = "https://www.daralathar.com/";
    private static final String COLLECTIONS = HOME + "collections";
    private static final String CART = HOME + "cart";
    private static final String PAGES = HOME + "pages";
    private static final String SEARCH = HOME + "search?q=";
    // ضع رابط تتبع الطلب هنا
    private static final String TRACKING = "";
    private static final int PICK_FILE = 1;

    // يخفي الشريط السفلي الخاص بالموقع (إن وجد) حتى لا يتكرر
    private static final String HIDE_SITE_BAR =
        "(function(){function h(){document.querySelectorAll('body *').forEach(function(e){"
        + "var s=getComputedStyle(e);if(s.position!=='fixed')return;"
        + "var r=e.getBoundingClientRect();if(r.height>130||r.bottom<innerHeight-30)return;"
        + "var t=e.innerText||'';if(t.indexOf('الرئيسية')>-1&&t.indexOf('الأقسام')>-1)"
        + "e.style.setProperty('display','none','important');});}"
        + "h();if(!window.__da){window.__da=1;var w;new MutationObserver(function(){"
        + "clearTimeout(w);w=setTimeout(h,300);}).observe(document.body,{childList:true,subtree:true});}})()";

    private WebView web;
    private ProgressBar progress;
    private View offline;
    private ValueCallback<Uri[]> fileCallback;
    private String failedUrl;
    private View splash;
    private long splashStart;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTheme(R.style.AppTheme);
        setContentView(R.layout.activity_main);
        web = findViewById(R.id.web);
        progress = findViewById(R.id.progress);
        offline = findViewById(R.id.offline);
        applyInsets(findViewById(R.id.root));
        splash = findViewById(R.id.splash);
        splashStart = SystemClock.uptimeMillis();
        getWindow().setStatusBarColor(0xFF00532A);
        splash.postDelayed(this::hideSplash, 8000);
        setupWeb();

        bind(R.id.navHome, R.drawable.ic_home, "الرئيسية", v -> open(HOME));
        bind(R.id.navCats, R.drawable.ic_grid, "الأقسام", v -> open(COLLECTIONS));
        bind(R.id.navCart, R.drawable.ic_cart, "سلة التسوق", v -> open(CART));
        bind(R.id.navMore, R.drawable.ic_more, "المزيد", v -> showMore());
        findViewById(R.id.retry).setOnClickListener(v -> open(failedUrl != null ? failedUrl : HOME));

        if (state == null || web.restoreState(state) == null) open(HOME);
    }

    private void hideSplash() {
        if (splash == null) return;
        View s = splash;
        splash = null;
        s.animate().alpha(0f).setDuration(350).withEndAction(() -> {
            s.setVisibility(View.GONE);
            getWindow().setStatusBarColor(getColor(R.color.brand));
        });
    }

    private void applyInsets(View root) {
        root.setOnApplyWindowInsetsListener((v, in) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = in.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            } else {
                v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                    in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            }
            return in;
        });
    }

    private void setupWeb() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                String scheme = u.getScheme();
                String host = u.getHost() == null ? "" : u.getHost();
                boolean isWeb = "http".equals(scheme) || "https".equals(scheme);
                // صفحات الدفع تبقى داخل التطبيق، وتطبيقات التواصل تفتح خارجه
                if (isWeb && !host.equals("wa.me") && !host.endsWith("whatsapp.com")
                        && !host.endsWith("facebook.com") && !host.equals("t.me")) return false;
                openExternal(u.toString());
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap icon) {
                offline.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
                highlight(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                highlight(url);
                // تبقى شاشة الافتتاح ثانيتين على الأقل
                long wait = 2000 - (SystemClock.uptimeMillis() - splashStart);
                view.postDelayed(MainActivity.this::hideSplash, Math.max(0, wait));
                if (url.startsWith(HOME)) view.evaluateJavascript(HIDE_SITE_BAR, null);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean reload) {
                highlight(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    failedUrl = req.getUrl().toString();
                    offline.setVisibility(View.VISIBLE);
                }
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int p) {
                progress.setProgress(p);
            }

            // رفع إيصال التحويل
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try {
                    startActivityForResult(params.createIntent(), PICK_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    toast("لا يوجد تطبيق لاختيار الملفات");
                    return false;
                }
                return true;
            }
        });
    }

    private void openExternal(String url) {
        try {
            Intent i;
            if (url.startsWith("intent:")) {
                i = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                i.setComponent(null);
                i.setSelector(null);
            } else {
                i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            }
            startActivity(i);
        } catch (Exception e) {
            toast("التطبيق المطلوب غير مثبت");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request == PICK_FILE && fileCallback != null) {
            fileCallback.onReceiveValue(
                WebChromeClient.FileChooserParams.parseResult(result, data));
            fileCallback = null;
        }
    }

    private void open(String url) {
        offline.setVisibility(View.GONE);
        web.loadUrl(url);
    }

    private void showMore() {
        String[] items = {"تابع طلبي", "بحث", "صفحات المتجر", "مشاركة المتجر"};
        new AlertDialog.Builder(this).setTitle("المزيد").setItems(items, (d, which) -> {
            if (which == 0) {
                if (TRACKING.isEmpty()) toast("رابط التتبع لم يُضف بعد");
                else open(TRACKING);
            } else if (which == 1) {
                open(SEARCH);
            } else if (which == 2) {
                open(PAGES);
            } else {
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, HOME);
                startActivity(Intent.createChooser(i, "مشاركة"));
            }
        }).show();
    }

    private void bind(int id, int icon, String label, View.OnClickListener click) {
        View item = findViewById(id);
        ((ImageView) item.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) item.findViewById(R.id.label)).setText(label);
        item.setOnClickListener(click);
    }

    private void highlight(String url) {
        int active = url.startsWith(CART) ? R.id.navCart
            : url.startsWith(COLLECTIONS) ? R.id.navCats
            : url.equals(HOME) ? R.id.navHome : 0;
        for (int id : new int[]{R.id.navHome, R.id.navCats, R.id.navCart, R.id.navMore}) {
            View item = findViewById(id);
            int color = getColor(id == active ? R.color.brand : R.color.muted);
            ((ImageView) item.findViewById(R.id.icon)).setColorFilter(color);
            ((TextView) item.findViewById(R.id.label)).setTextColor(color);
        }
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }
}
