package com.ff.aim;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private LinearLayout menu;
    private boolean aimOn = false;
    private TextView status;
    private Button toggleBtn;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable aimLoop;

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(1, notification());
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        buildMenu();
        startAimLoop();
    }

    private GradientDrawable roundBg(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(24f);
        return g;
    }

    private void buildMenu() {
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setBackground(roundBg(Color.argb(240, 18, 18, 28)));
        menu.setPadding(28, 22, 28, 22);
        menu.setElevation(12f);

        TextView title = new TextView(this);
        title.setText("FF AIM MENU");
        title.setTextColor(Color.parseColor("#00E5FF"));
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 16);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("STATUS: OFF");
        status.setTextColor(Color.parseColor("#FF5252"));
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 0, 0, 18);

        toggleBtn = new Button(this);
        toggleBtn.setText("TURN ON");
        toggleBtn.setTextColor(Color.WHITE);
        toggleBtn.setBackground(roundBg(Color.parseColor("#00C853")));
        toggleBtn.setOnClickListener(v -> toggleAim());

        Button hideBtn = new Button(this);
        hideBtn.setText("HIDE MENU");
        hideBtn.setTextColor(Color.WHITE);
        hideBtn.setBackground(roundBg(Color.parseColor("#37474F")));
        hideBtn.setOnClickListener(v -> menu.setVisibility(View.GONE));

        TextView hint = new TextView(this);
        hint.setText("Drag menu · Tap notification to reopen");
        hint.setTextColor(Color.parseColor("#78909C"));
        hint.setTextSize(11);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, 12, 0, 0);

        menu.addView(title);
        menu.addView(status);
        menu.addView(toggleBtn);
        menu.addView(hideBtn);
        menu.addView(hint);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= 26 ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = 60;
        p.y = 280;

        menu.setOnTouchListener(new View.OnTouchListener() {
            int ox, oy;
            float tx, ty;
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ox = p.x; oy = p.y;
                        tx = e.getRawX(); ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        p.x = ox + (int) (e.getRawX() - tx);
                        p.y = oy + (int) (e.getRawY() - ty);
                        wm.updateViewLayout(menu, p);
                        return true;
                }
                return false;
            }
        });

        wm.addView(menu, p);
    }

    private void toggleAim() {
        aimOn = !aimOn;
        if (aimOn) {
            status.setText("STATUS: ON");
            status.setTextColor(Color.parseColor("#00E676"));
            toggleBtn.setText("TURN OFF");
            toggleBtn.setBackground(roundBg(Color.parseColor("#FF1744")));
        } else {
            status.setText("STATUS: OFF");
            status.setTextColor(Color.parseColor("#FF5252"));
            toggleBtn.setText("TURN ON");
            toggleBtn.setBackground(roundBg(Color.parseColor("#00C853")));
        }
    }

    private void startAimLoop() {
        aimLoop = new Runnable() {
            @Override
            public void run() {
                if (aimOn) {
                    AssistService svc = AssistService.get();
                    if (svc != null) {
                        svc.softSwipe(540, 1100, 540, 780, 26);
                    }
                }
                handler.postDelayed(this, 45);
            }
        };
        handler.post(aimLoop);
    }

    private Notification notification() {
        String id = "ff_aim";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(id, "FF Aim",
                    NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        return new Notification.Builder(this, id)
                .setContentTitle("FF Aim running")
                .setContentText("Tap to open menu")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(aimLoop);
        if (menu != null && wm != null) wm.removeView(menu);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) { return null; }
}
