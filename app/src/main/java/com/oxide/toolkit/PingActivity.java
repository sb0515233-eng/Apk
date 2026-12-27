package com.oxide.toolkit;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** ICMP ping through the system binary, with a TCP port 443 timing fallback. */
public class PingActivity extends BaseActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Ping test");
        EditText host = field(new EditText(this));
        host.setSingleLine();
        host.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        host.setHint("Host name or IP");
        host.setText(getSharedPreferences("history", MODE_PRIVATE).getString("host", "1.1.1.1"));
        Button[] run = new Button[1];
        TextView[] out = new TextView[1];
        run[0] = button("Run ping", v -> {
            String h = host.getText().toString().trim();
            // Must start with a letter or digit so it can never be read as a ping option.
            if (!h.matches("[A-Za-z0-9][A-Za-z0-9.:-]{0,252}")) { host.setError("Invalid host"); return; }
            run[0].setEnabled(false);
            out[0].setText("Testing " + h + "…");
            getSharedPreferences("history", MODE_PRIVATE).edit().putString("host", h).apply();
            worker.execute(() -> {
                String result = ping(h);
                ui.post(() -> { out[0].setText(result); run[0].setEnabled(true); });
            });
        });
        out[0] = card("Enter a server and press Run ping.");
    }

    private static String ping(String host) {
        try {
            Process p = new ProcessBuilder("/system/bin/ping", "-c", "4", "-W", "2", host).redirectErrorStream(true).start();
            StringBuilder s = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                for (String line; (line = r.readLine()) != null; ) s.append(line).append('\n');
            }
            if (p.waitFor() == 0) return s.toString();
            return s + "\nICMP failed.\n" + tcp(host);
        } catch (IOException | SecurityException e) {
            return tcp(host);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Cancelled";
        }
    }

    private static String tcp(String host) {
        try (Socket s = new Socket()) {
            InetSocketAddress address = new InetSocketAddress(host, 443);
            long t = System.nanoTime();
            s.connect(address, 3000);
            return "TCP connect (port 443): " + (System.nanoTime() - t) / 1_000_000 + " ms";
        } catch (IOException | SecurityException e) {
            return "Unreachable: " + e.getMessage();
        }
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
