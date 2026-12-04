package com.mentalmath.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.view.WindowInsets;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

public class MainActivity extends Activity {
    private WebView web;
    private boolean inSet;
    private OnBackInvokedCallback closeSet; // API 33+

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(new Bridge(this), "Android");

        FrameLayout root = new FrameLayout(this);
        root.addView(web);
        // targetSdk 35 draws edge-to-edge; pad the page clear of the status and navigation bars.
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets i = insets.getInsets(WindowInsets.Type.systemBars());
                v.setPadding(i.left, i.top, i.right, i.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);

        if (saved == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(saved);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Reminder.schedule(this);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    /** While a practice set is open, back closes the set instead of the app. */
    void setInSet(boolean on) {
        inSet = on;
        if (Build.VERSION.SDK_INT >= 33) {
            if (closeSet == null) closeSet = () -> web.evaluateJavascript("closeSet()", null);
            OnBackInvokedDispatcher d = getOnBackInvokedDispatcher();
            if (on) d.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, closeSet);
            else d.unregisterOnBackInvokedCallback(closeSet);
        }
    }

    @Override
    public void onBackPressed() { // API 32 and below; 33+ uses the callback above
        if (inSet) web.evaluateJavascript("closeSet()", null);
        else super.onBackPressed();
    }

    /** The page's link to native code: storage (the whole state is one JSON string) and the back button. */
    static class Bridge {
        private final MainActivity act;
        private final Context ctx;

        Bridge(MainActivity act) { this.act = act; this.ctx = act.getApplicationContext(); }

        @JavascriptInterface
        public void inSet(boolean on) { act.runOnUiThread(() -> act.setInSet(on)); }

        @JavascriptInterface
        public String load() { return Reminder.prefs(ctx).getString("state", null); }

        @JavascriptInterface
        public void save(String json) {
            Reminder.prefs(ctx).edit().putString("state", json).apply();
            Reminder.schedule(ctx); // the reminder time may have changed
        }
    }
}
