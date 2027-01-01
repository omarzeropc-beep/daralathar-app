package com.daralathar.store;

import android.app.Activity;
import org.json.JSONObject;
import java.util.ArrayList;
import android.speech.RecognizerIntent;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.view.animation.DecelerateInterpolator;
import android.view.Gravity;
import android.graphics.drawable.GradientDrawable;
import android.animation.ValueAnimator;
import android.animation.ObjectAnimator;
import java.util.Scanner;
import java.io.InputStream;
import java.io.IOException;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.graphics.Typeface;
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
import android.widget.ProgressBar;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String HOME = "https://www.daralathar.com/";
    private static final int PICK_FILE = 1;
    private static final int VOICE = 3;

    private WebView web;
    private ProgressBar progress;
    private View offline;
    private ValueCallback<Uri[]> fileCallback;
    private String failedUrl;
    private View splash;
    private LinearLayout bar;
    private ObjectAnimator floating;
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
        animateSplash();
        splashStart = SystemClock.uptimeMillis();
        getWindow().setStatusBarColor(0xFF00532A);
        splash.postDelayed(this::hideSplash, 8000);
        setupWeb();
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void cartCount(int n) {
                web.post(() -> {
                    badge.setText(n > 99 ? "99+" : String.valueOf(n));
                    badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
                });
            }

            @JavascriptInterface
            public void tap(float x, float y) {
                web.post(() -> {
                    String url = web.getUrl();
                    if (url == null || !url.startsWith(HOME)) return;
                    float scale = getResources().getDisplayMetrics().density;
                    long now = SystemClock.uptimeMillis();
                    MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x * scale, y * scale, 0);
                    MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, x * scale, y * scale, 0);
                    web.dispatchTouchEvent(down);
                    web.postDelayed(() -> {
                        web.dispatchTouchEvent(up);
                        down.recycle();
                        up.recycle();
                    }, 60);
                });
            }

            @JavascriptInterface
            public void voice() {
                web.post(() -> startVoice());
            }

            @JavascriptInterface
            public boolean canUpdate() {
                return Updater.enabled(MainActivity.this);
            }

            @JavascriptInterface
            public void update() {
                web.post(() -> Updater.check(MainActivity.this, true));
            }

            @JavascriptInterface
            public void sheetClosed() {
                web.post(() -> highlight(current(web.getUrl())));
            }

            @JavascriptInterface
            public void showKeyboard() {
                web.postDelayed(() -> {
                    web.requestFocus();
                    ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                        .showSoftInput(web, InputMethodManager.SHOW_IMPLICIT);
                }, 150);
            }
        }, "AndroidApp");
        buildBar();
        font(R.id.slogan, "amiri.ttf");
        for (int id : new int[]{R.id.founded, R.id.developer, R.id.name}) font(id, "tajawal.ttf");

        findViewById(R.id.retry).setOnClickListener(v -> open(failedUrl != null ? failedUrl : HOME));

        String link = link(getIntent());
        if (link != null) open(link);
        else if (state == null || web.restoreState(state) == null) open(HOME);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
        }
        Notify.schedule(this);
        new Thread(() -> Notify.refresh(getApplicationContext())).start();
    }

    private static final String[] TABS = {"home", "cats", "search", "cart", "contact"};
    private static final String[] LABELS = {"الرئيسية", "الأقسام", "البحث", "السلة", "تواصل"};
    private static final int[] ICONS = {R.drawable.ic_home, R.drawable.ic_cats,
        R.drawable.ic_search, R.drawable.ic_cart, R.drawable.ic_contact};
    private static final int[] ICONS_ON = {R.drawable.ic_home_on, R.drawable.ic_cats_on,
        R.drawable.ic_search_on, R.drawable.ic_cart_on, R.drawable.ic_contact_on};
    private final ImageView[] icons = new ImageView[5];
    private final TextView[] labels = new TextView[5];
    private TextView badge;
    private static final int GOLD = 0xFFE0AE58;
    private static final int CREAM = 0xD9F7F3E8;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void buildBar() {
        bar = findViewById(R.id.bar);
        bar.setBackground(new BarBackground(getResources().getDisplayMetrics().density,
            getColor(R.color.royal), GOLD));
        Typeface face = Typeface.createFromAsset(getAssets(), "tajawal.ttf");
        for (int i = 0; i < TABS.length; i++) {
            String tab = TABS[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            item.setPadding(0, 0, 0, dp(7));
            boolean search = tab.equals("search");
            FrameLayout holder = new FrameLayout(this);
            ImageView icon = new ImageView(this);
            int size = search ? 52 : 34;
            int inner = dp(search ? 11 : 3);
            icon.setPadding(inner, inner, inner, inner);
            if (search) {
                GradientDrawable coin = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFFF5D590, 0xFFC8913A});
                coin.setShape(GradientDrawable.OVAL);
                icon.setBackground(coin);
                icon.setElevation(dp(4));
            }
            holder.addView(icon, new FrameLayout.LayoutParams(dp(size), dp(size), Gravity.CENTER));
            if (tab.equals("cart")) {
                badge = new TextView(this);
                badge.setTextSize(10);
                badge.setTextColor(0xFFFFFFFF);
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setGravity(Gravity.CENTER);
                badge.setMinWidth(dp(17));
                badge.setPadding(dp(4), 0, dp(4), 0);
                GradientDrawable red = new GradientDrawable();
                red.setColor(0xFFD93A2B);
                red.setCornerRadius(dp(9));
                red.setStroke(dp(1), 0xFFF7F3E8);
                badge.setBackground(red);
                badge.setVisibility(View.GONE);
                FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, dp(17), Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                at.leftMargin = dp(26);
                holder.addView(badge, at);
            }
            item.addView(holder, new LinearLayout.LayoutParams(dp(68), dp(size)));
            TextView label = new TextView(this);
            label.setText(LABELS[i]);
            label.setTextSize(11.5f);
            label.setGravity(Gravity.CENTER);
            label.setIncludeFontPadding(false);
            label.setPadding(0, dp(3), 0, 0);
            item.addView(label);
            icons[i] = icon;
            labels[i] = label;
            label.setTypeface(face);
            TypedValue ripple = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
            item.setBackgroundResource(ripple.resourceId);
            item.setOnClickListener(v -> {
                highlight(tab);
                tapSite(tab);
            });
            bar.addView(item, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
        highlight("home");
    }

    private void tapSite(String tab) {
        web.evaluateJavascript("window.daTap?(daTap('" + tab + "'),1):0", done -> {
            if (!"1".equals(done)) open(HOME);
        });
    }

    // البحث بالصوت: خدمة التعرف على الكلام في الهاتف
    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "قل اسم الكتاب أو المؤلف");
        try {
            startActivityForResult(i, VOICE);
        } catch (Exception e) {
            toast("البحث الصوتي غير متاح على هذا الهاتف");
            tapSite("type");
        }
    }

    private String current(String url) {
        if (url == null) return "";
        if (url.equals(HOME)) return "home";
        if (url.startsWith(HOME + "cart")) return "cart";
        return url.startsWith(HOME + "collections") ? "cats" : "";
    }

    private void highlight(String tab) {
        for (int i = 0; i < TABS.length; i++) {
            boolean on = TABS[i].equals(tab);
            ImageView icon = icons[i];
            icon.setImageResource(on && i != 2 ? ICONS_ON[i] : ICONS[i]);
            icon.setColorFilter(i == 2 ? 0xFF06331F : on ? GOLD : CREAM);
            labels[i].setTextColor(on ? GOLD : CREAM);
        }
    }

    private void animateSplash() {
        View logo = findViewById(R.id.logo), book = findViewById(R.id.book),
            slogan = findViewById(R.id.slogan);
        logo.setAlpha(0f);
        logo.setScaleX(0.8f);
        logo.setScaleY(0.8f);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(900)
            .setInterpolator(new DecelerateInterpolator());
        book.setAlpha(0f);
        book.setTranslationY(dp(30));
        book.animate().alpha(1f).translationY(0).setStartDelay(400).setDuration(700)
            .withEndAction(() -> {
                ObjectAnimator a = ObjectAnimator.ofFloat(book, View.TRANSLATION_Y, 0, -dp(7));
                a.setDuration(900);
                a.setRepeatCount(ValueAnimator.INFINITE);
                a.setRepeatMode(ValueAnimator.REVERSE);
                a.start();
                floating = a;
            });
        slogan.setAlpha(0f);
        slogan.setTranslationY(dp(14));
        slogan.animate().alpha(1f).translationY(0).setStartDelay(900).setDuration(700);
    }

    private void font(int id, String file) {
        try {
            ((TextView) findViewById(id)).setTypeface(Typeface.createFromAsset(getAssets(), file));
        } catch (RuntimeException e) {
            // الخط غير موجود: يبقى خط الجهاز
        }
    }

    private String barScript() {
        try (InputStream in = getAssets().open("inject.js");
             Scanner sc = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
            return sc.next();
        } catch (IOException e) {
            return "";
        }
    }

    private void hideSplash() {
        if (splash == null) return;
        View s = splash;
        splash = null;
        s.animate().alpha(0f).setDuration(350).withEndAction(() -> {
            s.setVisibility(View.GONE);
            if (floating != null) floating.cancel();
            getWindow().setStatusBarColor(getColor(R.color.brand));
            Updater.check(this, false);
        });
    }

    // رابط الإشعار: نفتحه فقط إن كان من موقع الدار
    private String link(Intent intent) {
        String url = intent.getStringExtra("url");
        return url != null && url.startsWith(HOME) ? url : null;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String url = link(intent);
        if (url != null) open(url);
    }

    private void applyInsets(View root) {
        root.setOnApplyWindowInsetsListener((v, in) -> {
            int left, top, right, bottom;
            boolean typing;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = in.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                left = i.left;
                top = i.top;
                right = i.right;
                bottom = i.bottom;
                typing = in.isVisible(WindowInsets.Type.ime());
            } else {
                left = in.getSystemWindowInsetLeft();
                top = in.getSystemWindowInsetTop();
                right = in.getSystemWindowInsetRight();
                bottom = in.getSystemWindowInsetBottom();
                typing = bottom > dp(200);
            }
            // المساحة السفلية تأخذ لون الشريط نفسه
            v.setPadding(left, top, right, typing ? bottom : 0);
            View nav = findViewById(R.id.bar);
            nav.setVisibility(typing ? View.GONE : View.VISIBLE);
            nav.setPadding(0, 0, 0, typing ? 0 : bottom);
            nav.getLayoutParams().height = dp(84) + (typing ? 0 : bottom);
            nav.requestLayout();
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
                highlight(current(url));
                offline.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                // تبقى شاشة الافتتاح ثانيتين على الأقل
                long wait = 2800 - (SystemClock.uptimeMillis() - splashStart);
                view.postDelayed(MainActivity.this::hideSplash, Math.max(0, wait));
                if (url.startsWith(HOME)) view.evaluateJavascript(barScript(), null);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean reload) {
                highlight(current(url));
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
        if (request == VOICE) {
            ArrayList<String> said = result == RESULT_OK && data != null
                ? data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) : null;
            // ننتظر عودة الصفحة ثم نكتب الكلام، أو نفتح الكتابة عند الإلغاء
            web.postDelayed(() -> {
                if (said == null || said.isEmpty()) tapSite("type");
                else web.evaluateJavascript(
                    "window.daQuery&&daQuery(" + JSONObject.quote(said.get(0)) + ")", null);
            }, 300);
            return;
        }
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
