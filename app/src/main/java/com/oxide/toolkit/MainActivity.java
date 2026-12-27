package com.oxide.toolkit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

/** Dashboard: live summary and navigation. */
public class MainActivity extends BaseActivity {
    private TextView summary;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("OXIDE TOOLKIT");
        summary = card("");
        open("Device information", DeviceActivity.class);
        open("FPS monitor", FpsActivity.class);
        open("Network information", NetworkActivity.class);
        open("Ping test", PingActivity.class);
        open("Performance tips", TipsActivity.class);
        open("Interface settings", SettingsActivity.class);
        open("App info and permissions", InfoActivity.class);
        open("About and support", AboutActivity.class);
    }

    private void open(String label, Class<?> target) {
        button(label, v -> startActivity(new Intent(this, target)));
    }

    @Override protected void refresh() {
        summary.setText("Status: running\n" + DeviceInfo.model() + "\n" + DeviceInfo.memory(this) + "\n"
                + DeviceInfo.storage(this) + "\n" + DeviceInfo.battery(this) + "\n" + DeviceInfo.screen(this));
    }
}
