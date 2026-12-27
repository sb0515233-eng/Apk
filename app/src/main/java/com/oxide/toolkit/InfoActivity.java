package com.oxide.toolkit;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

/** Package version and declared permissions with their granted state. */
public class InfoActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("App info and permissions");
        try {
            android.content.pm.PackageInfo p = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_PERMISSIONS);
            card("Package: " + p.packageName + "\nVersion: " + p.versionName);
            if (p.requestedPermissions != null) {
                for (String name : p.requestedPermissions) {
                    boolean ok = checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED;
                    card(name.replace("android.permission.", "") + ": " + (ok ? "granted" : "not granted"));
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            card("App information unavailable");
        }
        button("Open system app settings", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "Settings screen not available", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
