package com.christian.glock67;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    public static final String ACTION_TOGGLE = "com.christian.glock67.TOGGLE";
    public static volatile boolean running = false;

    private WindowManager wm;
    private CrosshairView crosshair;
    private WindowManager.LayoutParams crossParams;

    /** Fonte da verdade do estado: preferencia gravada de forma sincrona.
     *  O ciclo de vida do servico e assincrono; ler "running" logo apos
     *  ligar/desligar mostrava o estado anterior (status invertido). */
    public static boolean isOn(Context c) { return Prefs.enabled(c); }

    public static void setOn(Context c, boolean on) {
        Prefs.setEnabled(c, on);
        if (on) {
            if (Settings.canDrawOverlays(c) && !running) {
                Intent i = new Intent(c, OverlayService.class);
                if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
                else c.startService(i);
            }
        } else {
            c.stopService(new Intent(c, OverlayService.class));
        }
        GlockTileService.requestUpdate(c);
    }

    public static void toggle(Context c) { setOn(c, !isOn(c)); }

    /** Reconcilia servico real com o estado desejado (ex.: processo morto). */
    public static void ensureState(Context c) {
        if (isOn(c) && !running && Settings.canDrawOverlays(c)) setOn(c, true);
        else if (!isOn(c) && running) setOn(c, false);
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        running = true;
        Prefs.setEnabled(this, true);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(67, buildNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(67, buildNotification());
        }
        Prefs.get(this).registerOnSharedPreferenceChangeListener(this);
        showCrosshair();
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
        GlockTileService.requestUpdate(this);
        super.onDestroy();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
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
                .setSmallIcon(R.drawable.ic_tile_on)
                .setContentIntent(openPi)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Desligar", togPi).build())
                .build();
    }
}
