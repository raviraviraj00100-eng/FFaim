package com.ff.aim;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 120, 40, 40);

        Button overlayBtn = new Button(this);
        overlayBtn.setText("1. Grant Overlay Permission");
        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } else {
                Toast.makeText(this, "Overlay already granted", Toast.LENGTH_SHORT).show();
            }
        });

        Button accessBtn = new Button(this);
        accessBtn.setText("2. Enable Accessibility");
        accessBtn.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button startBtn = new Button(this);
        startBtn.setText("3. Start Floating Menu");
        startBtn.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Grant overlay first", Toast.LENGTH_SHORT).show();
                return;
            }
            startForegroundService(new Intent(this, OverlayService.class));
            Toast.makeText(this, "Menu started", Toast.LENGTH_SHORT).show();
        });

        Button stopBtn = new Button(this);
        stopBtn.setText("Stop Service");
        stopBtn.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));

        root.addView(overlayBtn);
        root.addView(accessBtn);
        root.addView(startBtn);
        root.addView(stopBtn);
        setContentView(root);
    }
}
