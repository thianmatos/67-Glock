package com.christian.glock67;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

public class OverlayService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    public static final String ACTION_TOGGLE = "com.christian.glock67.TOGGLE";
    public static volatile boolean running = false;

    private WindowManager wm;
    private CrosshairView crosshair;
    private WindowManager.LayoutParams crossParams;
    private TextView miniBtn;
    private WindowManager.LayoutParams miniParams;
    private boolean crossVisible = true;

    public static void toggle(Context c) {
        if (running) {
            c.stopService(new Intent(c, OverlayService.class));
            Prefs.setEnabled(c, false);
        } else if (Settings.canDrawOverlays(c)) {
            Prefs.setEnabled(c, true);
            Intent i = new Intent(c, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        }
        GlockTileService.requestUpdate(c);
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        running = true;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForeground(67, buildNotification());
        Prefs.get(this).registerOnSharedPreferenceChangeListener(this);
        showCrosshair();
        if (Prefs.mini(this)) showMini();
        GlockTileService.requestUpdate(this);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_TOGGLE.equals(intent.getAction())) {
            toggle(this);
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override public void onDestroy() {
        running = false;
        Prefs.get(this).unregisterOnSharedPreferenceChangeListener(this);
        removeView(crosshair); crosshair = null;
        removeView(miniBtn); miniBtn = null;
        GlockTileService.requestUpdate(this);
        super.onDestroy();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
        if ("mini".equals(key)) {
            if (Prefs.mini(this) && miniBtn == null) showMini();
            if (!Prefs.mini(this) && miniBtn != null) { removeView(miniBtn); miniBtn = null; }
        }
        applyCrosshair();
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    private void showCrosshair() {
        crosshair = new CrosshairView(this);
        int size = (int) dp(Prefs.sizeDp(this) * 2);
        crossParams = new WindowManager.LayoutParams(size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        crossParams.gravity = Gravity.CENTER;
        crossParams.x = (int) dp(Prefs.dx(this));
        crossParams.y = (int) dp(Prefs.dy(this));
        try { wm.addView(crosshair, crossParams); } catch (Exception ignored) {}
        applyCrosshair();
    }

    private void applyCrosshair() {
        if (crosshair == null) return;
        int size = (int) dp(Prefs.sizeDp(this) * 2);
        crossParams.width = size; crossParams.height = size;
        crossParams.x = (int) dp(Prefs.dx(this));
        crossParams.y = (int) dp(Prefs.dy(this));
        try { wm.updateViewLayout(crosshair, crossParams); } catch (Exception ignored) {}
        crosshair.configure(Prefs.style(this), Prefs.color(this), dp(Prefs.sizeDp(this)),
                dp(Prefs.thickDp(this)), Prefs.rotation(this), Prefs.opacity(this), Prefs.png(this));
        crosshair.setVisibility(crossVisible ? View.VISIBLE : View.INVISIBLE);
    }

    private void showMini() {
        miniBtn = new TextView(this);
        miniBtn.setText("◎");
        miniBtn.setTextColor(Color.WHITE);
        miniBtn.setTextSize(20);
        miniBtn.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.argb(200, 17, 24, 39));
        bg.setStroke((int) dp(1.5f), Color.rgb(34, 197, 94));
        miniBtn.setBackground(bg);
        int s = (int) dp(46);
        miniParams = new WindowManager.LayoutParams(s, s,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        miniParams.gravity = Gravity.TOP | Gravity.START;
        miniParams.x = (int) dp(16);
        miniParams.y = (int) dp(120);
        miniBtn.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY; long downAt;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX(); downY = e.getRawY();
                        startX = miniParams.x; startY = miniParams.y;
                        downAt = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        miniParams.x = startX + (int) (e.getRawX() - downX);
                        miniParams.y = startY + (int) (e.getRawY() - downY);
                        try { wm.updateViewLayout(miniBtn, miniParams); } catch (Exception ignored) {}
                        return true;
                    case MotionEvent.ACTION_UP:
                        float moved = Math.abs(e.getRawX() - downX) + Math.abs(e.getRawY() - downY);
                        if (moved < dp(10)) {
                            if (System.currentTimeMillis() - downAt > 600) {
                                Intent i = new Intent(OverlayService.this, MainActivity.class);
                                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(i);
                            } else {
                                crossVisible = !crossVisible;
                                applyCrosshair();
                            }
                        }
                        return true;
                }
                return false;
            }
        });
        try { wm.addView(miniBtn, miniParams); } catch (Exception ignored) {}
    }

    private void removeView(View v) {
        if (v != null) { try { wm.removeView(v); } catch (Exception ignored) {} }
    }

    private Notification buildNotification() {
        String ch = "glock67";
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(ch, "67 Glock",
                    NotificationManager.IMPORTANCE_LOW));
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent tog = new Intent(this, OverlayService.class).setAction(ACTION_TOGGLE);
        PendingIntent togPi = PendingIntent.getService(this, 1, tog,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, ch) : new Notification.Builder(this);
        return b.setContentTitle("67 Glock ligada")
                .setContentText("Mira flutuante ativa · toque pra abrir")
                .setSmallIcon(R.drawable.ic_tile)
                .setContentIntent(openPi)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Desligar", togPi).build())
                .build();
    }
}
