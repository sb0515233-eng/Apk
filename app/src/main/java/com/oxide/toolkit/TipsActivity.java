package com.oxide.toolkit;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

/** General graphics and performance advice. */
public class TipsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Performance tips");
        String[] tips = {
            "Lower shadows and view distance first if the game stutters.",
            "A stable frame rate feels better than a high but unsteady one.",
            "Close heavy background apps before a long session.",
            "Heat causes throttling: remove a thick case and avoid playing while charging.",
            "Keep a few GB of storage free.",
            "Check ping before a raid; prefer stable Wi-Fi.",
            "Battery saver can limit performance and refresh rate."
        };
        for (String t : tips) card("• " + t);
        open("Display settings", Settings.ACTION_DISPLAY_SETTINGS);
        open("Battery saver settings", Settings.ACTION_BATTERY_SAVER_SETTINGS);
    }

    private void open(String label, String action) {
        button(label, v -> {
            try {
                startActivity(new Intent(action));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "Not available on this device", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
