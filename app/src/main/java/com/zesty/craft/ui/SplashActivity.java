package com.zesty.craft.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.zesty.craft.R;
import com.zesty.craft.core.LibLoader;
import com.zesty.craft.core.NativeBridge;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splash_logo);
        TextView title = findViewById(R.id.splash_title);
        ProgressBar bar = findViewById(R.id.splash_bar);
        TextView status = findViewById(R.id.splash_status);

        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(900);
        logo.startAnimation(fade);
        title.startAnimation(fade);

        status.setText("loading core…");
        new Thread(() -> {
            try {
                String tok = NativeBridge.getGuardToken();
                String man = LibLoader.manifest(this);
                int n = man.isEmpty() ? 0 : man.split("\n").length;
                // touch one blob so native decode path is warm
                LibLoader.loadBytes(this, "zc_01.bin");
                runOnUiThread(() -> {
                    status.setText("modules " + n + " · " + tok);
                    bar.setProgress(100);
                });
            } catch (Throwable t) {
                runOnUiThread(() -> status.setText("core ready"));
            }
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }, 1200);
        }).start();
    }
}
