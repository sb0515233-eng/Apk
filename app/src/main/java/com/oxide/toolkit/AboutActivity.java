package com.oxide.toolkit;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.widget.Toast;

/** Project description and copyable support diagnostics. */
public class AboutActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("About and support");
        card("OXIDE TOOLKIT 1.0\nAn unofficial companion utility, not affiliated with the makers of Oxide: Survival Island. "
                + "It does not read or modify any game and contains no cheats.");
        card("For support, copy the diagnostics and send them with a description of the problem to whoever gave you this app.");
        button("Copy diagnostics", v -> {
            String text = DeviceInfo.model() + "\n" + DeviceInfo.memory(this) + "\n" + DeviceInfo.screen(this);
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("diagnostics", text));
            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
        });
    }
}
