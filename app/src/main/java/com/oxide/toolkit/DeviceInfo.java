package com.oxide.toolkit;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.text.format.Formatter;
import android.util.DisplayMetrics;
import android.view.Display;

/** Read-only device facts from public Android APIs. No permissions required. */
final class DeviceInfo {
    private DeviceInfo() { }

    static String model() {
        return Build.MANUFACTURER + " " + Build.MODEL + "\nAndroid " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }

    static String memory(Context c) {
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m);
        return "RAM: " + Formatter.formatFileSize(c, m.availMem) + " free of " + Formatter.formatFileSize(c, m.totalMem)
                + (m.lowMemory ? " (LOW)" : "");
    }

    static String storage(Context c) {
        try {
            StatFs s = new StatFs(Environment.getDataDirectory().getPath());
            return "Storage: " + Formatter.formatFileSize(c, s.getAvailableBytes()) + " free of "
                    + Formatter.formatFileSize(c, s.getTotalBytes());
        } catch (IllegalArgumentException e) {
            return "Storage: unavailable";
        }
    }

    static String battery(Context c) {
        Intent i = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return "Battery: unavailable";
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) return "Battery: unavailable";
        return "Battery: " + (level * 100 / scale) + "%, " + i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f + " °C";
    }

    static String screen(Context c) {
        Display d = ((DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE)).getDisplay(Display.DEFAULT_DISPLAY);
        if (d == null) return "Screen: unavailable";
        DisplayMetrics m = new DisplayMetrics();
        d.getRealMetrics(m);
        return "Screen: " + m.widthPixels + " × " + m.heightPixels + " @ " + Math.round(d.getRefreshRate()) + " Hz";
    }
}
