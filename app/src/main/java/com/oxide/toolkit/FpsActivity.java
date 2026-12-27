package com.oxide.toolkit;

import android.os.Bundle;
import android.view.Choreographer;
import android.widget.TextView;

/**
 * Measures the frame callback rate of this screen only. Android does not let a
 * normal app read the frame rate of another app such as a game.
 */
public class FpsActivity extends BaseActivity implements Choreographer.FrameCallback {
    private TextView value;
    private long start;
    private int frames;
    private boolean running;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("FPS monitor");
        value = card("Press Start");
        value.setTextSize(28);
        button("Start / Stop", v -> { if (running) stop(); else start(); });
        card("This shows the frame rate of this toolkit screen, not of a game. "
                + "For in-game FPS use your phone's built-in game tools, if it has them.");
    }

    private void start() {
        running = true;
        start = 0;
        value.setText("Measuring…");
        Choreographer.getInstance().postFrameCallback(this);
    }

    private void stop() {
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
        value.setText("Stopped");
    }

    @Override public void doFrame(long now) {
        if (!running) return;
        if (start == 0) { start = now; frames = 0; }
        else {
            frames++;
            if (now - start >= 500_000_000L) {
                value.setText(Math.round(frames * 1e9 / (now - start)) + " FPS");
                start = now;
                frames = 0;
            }
        }
        // Redraw so that the display keeps producing frames while measuring.
        value.invalidate();
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override protected void onPause() {
        if (running) stop();
        super.onPause();
    }
}
