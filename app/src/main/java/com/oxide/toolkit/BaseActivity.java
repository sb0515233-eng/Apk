package com.oxide.toolkit;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shared theme, settings, UI builders and periodic refresh for every screen. */
public abstract class BaseActivity extends Activity {
    protected final Handler ui = new Handler(Looper.getMainLooper());
    protected LinearLayout content;
    private String appliedSettings;
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            refresh();
            ui.postDelayed(this, prefs().getInt("interval", 2) * 1000L);
        }
    };

    protected SharedPreferences prefs() { return getSharedPreferences("settings", MODE_PRIVATE); }

    @Override protected void onCreate(Bundle state) {
        int accent = prefs().getInt("accent", 0);
        setTheme(accent == 1 ? R.style.AppTheme_Crimson : accent == 2 ? R.style.AppTheme_Orange : R.style.AppTheme);
        super.onCreate(state);
        appliedSettings = prefs().getAll().toString();
        setContentView(R.layout.screen);
        content = findViewById(R.id.content);
        if (prefs().getBoolean("animations", true))
            content.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rise));
        if (prefs().getBoolean("awake", false))
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override protected void onResume() {
        super.onResume();
        if (!appliedSettings.equals(prefs().getAll().toString())) { recreate(); return; }
        ui.post(ticker);
    }

    @Override protected void onPause() {
        ui.removeCallbacks(ticker);
        super.onPause();
    }

    /** Called while the screen is visible; override to update live values. */
    protected void refresh() { }

    protected int accent() {
        TypedValue v = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.colorAccent, v, true);
        return v.data;
    }

    protected int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private <T extends View> T add(T view) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        content.addView(view, p);
        return view;
    }

    protected TextView title(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(24);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setTextColor(accent());
        return add(t);
    }

    protected TextView card(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(15);
        t.setTextColor(getColor(R.color.text));
        t.setBackgroundResource(R.drawable.card);
        t.setPadding(dp(16), dp(14), dp(16), dp(14));
        return add(t);
    }

    protected Button button(String s, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(getColor(R.color.text));
        b.setBackgroundTintList(ColorStateList.valueOf(accent()));
        b.setOnClickListener(click);
        return add(b);
    }

    protected <T extends View> T field(T view) { return add(view); }
}
