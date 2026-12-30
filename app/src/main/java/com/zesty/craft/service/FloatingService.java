package com.zesty.craft.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.zesty.craft.R;
import com.zesty.craft.core.SessionConfig;
import com.zesty.craft.core.StatsStore;

/**
 * Draggable floating panel — likes / matches / joins / runtime live.
 */
public class FloatingService extends Service {
    public static final String ACTION_SHOW = "com.zesty.craft.FLOAT_SHOW";
    public static final String ACTION_HIDE = "com.zesty.craft.FLOAT_HIDE";

    private WindowManager wm;
    private View bubble;
    private WindowManager.LayoutParams lp;
    private TextView tvLikes, tvMatches, tvJoins, tvFails, tvRun, tvStatus;
    private ImageView logo;
    private SessionConfig cfg;
    private StatsStore stats;

    private final BroadcastReceiver statsRx = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || bubble == null) return;
            long likes = intent.getLongExtra("likes", 0);
            long matches = intent.getLongExtra("matches", 0);
            long joins = intent.getLongExtra("joins", 0);
            long fails = intent.getLongExtra("fails", 0);
            long runtime = intent.getLongExtra("runtime", 0);
            boolean running = intent.getBooleanExtra("running", false);
            updateUi(likes, matches, joins, fails, runtime, running);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        cfg = new SessionConfig(this);
        stats = new StatsStore(this);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        IntentFilter f = new IntentFilter(CraftEngineService.ACTION_STATS);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(statsRx, f, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(statsRx, f);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_HIDE.equals(intent.getAction())) {
            removeBubble();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (bubble == null) showBubble();
        // seed with stored stats
        updateUi(stats.getLikes(), stats.getMatches(), stats.getJoins(),
                stats.getFails(), stats.getRuntime(), false);
        return START_STICKY;
    }

    private void showBubble() {
        bubble = LayoutInflater.from(this).inflate(R.layout.float_panel, null);
        tvLikes = bubble.findViewById(R.id.tv_likes);
        tvMatches = bubble.findViewById(R.id.tv_matches);
        tvJoins = bubble.findViewById(R.id.tv_joins);
        tvFails = bubble.findViewById(R.id.tv_fails);
        tvRun = bubble.findViewById(R.id.tv_runtime);
        tvStatus = bubble.findViewById(R.id.tv_status);
        logo = bubble.findViewById(R.id.iv_logo);

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 40;
        lp.y = 200;

        bubble.setOnTouchListener(new View.OnTouchListener() {
            private int ix, iy;
            private float tx, ty;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ix = lp.x; iy = lp.y;
                        tx = e.getRawX(); ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = ix + (int)(e.getRawX() - tx);
                        lp.y = iy + (int)(e.getRawY() - ty);
                        wm.updateViewLayout(bubble, lp);
                        return true;
                }
                return false;
            }
        });

        wm.addView(bubble, lp);
    }

    private void updateUi(long likes, long matches, long joins, long fails, long runtime, boolean running) {
        if (tvLikes == null) return;
        tvLikes.setText("❤ " + likes);
        tvMatches.setText("⚔ " + matches);
        tvJoins.setText("✓ " + joins);
        tvFails.setText("✗ " + fails);
        long m = runtime / 60;
        long s = runtime % 60;
        tvRun.setText(String.format("%02d:%02d", m, s));
        tvStatus.setText(running ? "LIVE" : "IDLE");
        tvStatus.setTextColor(running ? 0xFF4ADE80 : 0xFFFB7185);
    }

    private void removeBubble() {
        if (bubble != null && wm != null) {
            try { wm.removeView(bubble); } catch (Exception ignored) {}
            bubble = null;
        }
    }

    @Override
    public void onDestroy() {
        try { unregisterReceiver(statsRx); } catch (Exception ignored) {}
        removeBubble();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
