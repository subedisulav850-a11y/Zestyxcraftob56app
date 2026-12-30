package com.zesty.craft.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.zesty.craft.R;
import com.zesty.craft.core.SessionConfig;
import com.zesty.craft.core.StatsStore;
import com.zesty.craft.service.CraftEngineService;
import com.zesty.craft.service.FloatingService;

public class MainActivity extends AppCompatActivity {
    private EditText etUid, etPw, etMap, etIds;
    private Switch swFloat, swBg, swLike;
    private TextView tvLikes, tvMatches, tvJoins;
    private SessionConfig cfg;
    private StatsStore stats;
    private boolean engineOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cfg = new SessionConfig(this);
        stats = new StatsStore(this);

        ImageView logo = findViewById(R.id.logo);
        logo.setImageResource(R.drawable.logo_zesty);

        etUid = findViewById(R.id.et_uid);
        etPw = findViewById(R.id.et_pw);
        etMap = findViewById(R.id.et_map);
        etIds = findViewById(R.id.et_ids);
        swFloat = findViewById(R.id.sw_float);
        swBg = findViewById(R.id.sw_bg);
        swLike = findViewById(R.id.sw_like);
        tvLikes = findViewById(R.id.tv_likes_main);
        tvMatches = findViewById(R.id.tv_matches_main);
        tvJoins = findViewById(R.id.tv_joins_main);

        Button btnStart = findViewById(R.id.btn_start);
        Button btnStop = findViewById(R.id.btn_stop);
        Button btnUpload = findViewById(R.id.btn_upload_ids);
        Button btnReset = findViewById(R.id.btn_reset_stats);

        // restore
        etUid.setText(cfg.getUid());
        etPw.setText(cfg.getPw());
        etMap.setText(cfg.getMapId());
        etIds.setText(cfg.getIdsList());
        swFloat.setChecked(cfg.isFloatingOn());
        swBg.setChecked(cfg.isBgRun());
        swLike.setChecked(cfg.isAutoLike());
        refreshStats();

        swFloat.setOnCheckedChangeListener((b, on) -> {
            cfg.setFloatingOn(on);
            if (on) ensureOverlayAndShow();
            else stopService(new Intent(this, FloatingService.class));
        });
        swBg.setOnCheckedChangeListener((b, on) -> cfg.setBgRun(on));
        swLike.setOnCheckedChangeListener((b, on) -> cfg.setAutoLike(on));

        btnStart.setOnClickListener(v -> startAll());
        btnStop.setOnClickListener(v -> stopAll());
        btnUpload.setOnClickListener(v -> {
            String ids = etIds.getText().toString().trim();
            cfg.setIdsList(ids);
            Toast.makeText(this, "IDs saved · " + ids.split("[,\\s]+").length + " entries", Toast.LENGTH_SHORT).show();
        });
        btnReset.setOnClickListener(v -> {
            stats.reset();
            refreshStats();
            Toast.makeText(this, "stats cleared", Toast.LENGTH_SHORT).show();
        });

        if (cfg.isFloatingOn()) ensureOverlayAndShow();
    }

    private void refreshStats() {
        tvLikes.setText("Likes sent: " + stats.getLikes());
        tvMatches.setText("Matches: " + stats.getMatches());
        tvJoins.setText("Joins OK: " + stats.getJoins() + "  ·  Fail: " + stats.getFails());
    }

    private void startAll() {
        String uid = etUid.getText().toString().trim();
        String pw = etPw.getText().toString().trim();
        String map = etMap.getText().toString().trim();
        String ids = etIds.getText().toString().trim();
        if (uid.isEmpty() || map.isEmpty()) {
            Toast.makeText(this, "UID + Map ID required", Toast.LENGTH_SHORT).show();
            return;
        }
        cfg.saveCreds(uid, pw);
        cfg.setMapId(map);
        cfg.setIdsList(ids);

        Intent eng = new Intent(this, CraftEngineService.class);
        eng.setAction(CraftEngineService.ACTION_START);
        eng.putExtra(CraftEngineService.EXTRA_UID, uid);
        eng.putExtra(CraftEngineService.EXTRA_PW, pw);
        eng.putExtra(CraftEngineService.EXTRA_MAP, map);
        eng.putExtra(CraftEngineService.EXTRA_IDS, ids);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(eng);
        else startService(eng);

        if (cfg.isFloatingOn()) ensureOverlayAndShow();
        engineOn = true;
        Toast.makeText(this, "engine live", Toast.LENGTH_SHORT).show();
    }

    private void stopAll() {
        Intent eng = new Intent(this, CraftEngineService.class);
        eng.setAction(CraftEngineService.ACTION_STOP);
        startService(eng);
        stopService(new Intent(this, FloatingService.class));
        engineOn = false;
        refreshStats();
        Toast.makeText(this, "engine stopped", Toast.LENGTH_SHORT).show();
    }

    private void ensureOverlayAndShow() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            Toast.makeText(this, "grant overlay permission", Toast.LENGTH_LONG).show();
            return;
        }
        startService(new Intent(this, FloatingService.class).setAction(FloatingService.ACTION_SHOW));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStats();
    }
}
