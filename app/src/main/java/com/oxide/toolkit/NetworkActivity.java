package com.oxide.toolkit;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

/** Active network type, bandwidth estimate, addresses and DNS servers. */
public class NetworkActivity extends BaseActivity {
    private TextView info;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Network");
        info = card("");
        button("Open network settings", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "Settings screen not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override protected void refresh() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            NetworkCapabilities c = n == null ? null : cm.getNetworkCapabilities(n);
            if (c == null) { info.setText("Not connected"); return; }
            StringBuilder s = new StringBuilder("Type:");
            if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) s.append(" Wi-Fi");
            if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) s.append(" Mobile data");
            if (c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) s.append(" Ethernet");
            if (c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) s.append(" VPN");
            s.append("\nInternet validated: ").append(c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ? "yes" : "no");
            s.append("\nEstimated down: ").append(c.getLinkDownstreamBandwidthKbps() / 1000).append(" Mbps");
            s.append("\nEstimated up: ").append(c.getLinkUpstreamBandwidthKbps() / 1000).append(" Mbps");
            LinkProperties l = cm.getLinkProperties(n);
            if (l != null) s.append("\nAddresses: ").append(l.getLinkAddresses()).append("\nDNS: ").append(l.getDnsServers());
            info.setText(s);
        } catch (SecurityException e) {
            info.setText("Permission denied: network state cannot be read.");
        }
    }
}
