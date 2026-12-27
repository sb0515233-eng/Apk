package com.oxide.toolkit;

import android.os.Bundle;
import android.widget.CheckBox;

/** Accent color, animations, screen-awake and refresh interval. */
public class SettingsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Interface settings");
        String[] colors = {"Red", "Crimson", "Orange"};
        int color = prefs().getInt("accent", 0);
        button("Accent: " + colors[color], v -> {
            prefs().edit().putInt("accent", (color + 1) % 3).apply();
            recreate();
        });
        toggle("Animations", "animations", true);
        toggle("Keep screen on", "awake", false);
        int seconds = prefs().getInt("interval", 2);
        button("Refresh every " + seconds + " s", v -> {
            prefs().edit().putInt("interval", seconds >= 5 ? 1 : seconds + 1).apply();
            recreate();
        });
        button("Reset to defaults", v -> {
            prefs().edit().clear().apply();
            recreate();
        });
    }

    private void toggle(String label, String key, boolean fallback) {
        CheckBox box = field(new CheckBox(this));
        box.setText(label);
        box.setChecked(prefs().getBoolean(key, fallback));
        box.setOnCheckedChangeListener((b, on) -> {
            prefs().edit().putBoolean(key, on).apply();
            recreate();
        });
    }
}
