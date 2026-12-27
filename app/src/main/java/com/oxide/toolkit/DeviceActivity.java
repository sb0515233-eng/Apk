package com.oxide.toolkit;

import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import java.util.Arrays;

/** Detailed hardware and software information. */
public class DeviceActivity extends BaseActivity {
    private TextView live;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Device information");
        card(DeviceInfo.model() + "\nBrand: " + Build.BRAND + "\nBoard: " + Build.BOARD + "\nHardware: " + Build.HARDWARE
                + "\nABIs: " + Arrays.toString(Build.SUPPORTED_ABIS)
                + "\nCPU cores: " + Runtime.getRuntime().availableProcessors()
                + "\nSecurity patch: " + Build.VERSION.SECURITY_PATCH);
        live = card("");
    }

    @Override protected void refresh() {
        live.setText(DeviceInfo.memory(this) + "\n" + DeviceInfo.storage(this) + "\n"
                + DeviceInfo.battery(this) + "\n" + DeviceInfo.screen(this));
    }
}
