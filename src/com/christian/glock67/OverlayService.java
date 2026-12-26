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
    /** Servico criado neste processo, com a mira na tela. */
    public static volatile boolean running = false;
    /** Ligar pedido neste processo, aguardando o onCreate do servico. */
    private static volatile boolean starting = false;
    /** Geracao do ultimo comando ligar/desligar: o onDestroy de uma
     *  instancia velha nao pode apagar um ligar novo feito logo depois. */
    private static final java.util.concurrent.atomic.AtomicInteger gen =
            new java.util.concurrent.atomic.AtomicInteger();
    private int myGen = -1;

    private WindowManager wm;
    private CrosshairView crosshair;
    private WindowManager.LayoutParams crossParams;

    /** Fonte da verdade do estado: o servico real neste processo.
     *  A preferencia salva NAO manda: se o app foi fechado pelos recentes
     *  ou o processo morreu, ela fica "ligada" sem mira nenhuma na tela e
     *  o tile mostrava ativado a toa (e o primeiro toque so desligava o
     *  fantasma). "starting" cobre o intervalo assincrono entre pedir pra
     *  ligar e o onCreate, pra nao mostrar o estado anterior invertido. */
    public static boolean isOn(Context c) { return running || starting; }

    public static boolean setOn(Context c, boolean on) {
        gen.incrementAndGet();
        if (on) {
            if (running || starting) {
                Prefs.setEnabled(c, true);
                GlockTileService.requestUpdate(c);
                return true;
            }
            if (!Settings.canDrawOverlays(c)) {
                Prefs.setEnabled(c, false);
                GlockTileService.requestUpdate(c);
                return false;
            }
            starting = true;
            Prefs.setEnabled(c, true);
            try {
                Intent i = new Intent(c, OverlayService.class);
                if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
                else c.startService(i);
            } catch (Exception e) {
                // Sistema recusou subir o servico (ex.: segundo plano):
                // estado honesto e desligado, nao "ligado" na preferencia.
                starting = false;
                Prefs.setEnabled(c, false);
                GlockTileService.requestUpdate(c);
                return false;
            }
        } else {
            starting = false;
            Prefs.setEnabled(c, false);
            c.stopService(new Intent(c, OverlayService.class));
        }
        GlockTileService.requestUpdate(c);
        return on;
    }

    /** Alterna a partir do estado real: com preferencia velha "ligada" e
     *  servico morto, o toque LIGA de verdade (nao desliga o fantasma). */
    public static void toggle(Context c) { setOn(c, !isOn(c)); }

    /** Reconcilia a preferencia salva com o servico real, sem ressuscitar
     *  nada: preferencia "ligada" sem servico neste processo e resto de
     *  app fechado pelos recentes/processo morto, entao limpa pra
     *  desligado. Chamado ao abrir o painel (tile) e ao abrir o app. */
    public static void syncState(Context c) {
        if (!isOn(c) && Prefs.enabled(c)) Prefs.setEnabled(c, false);
        else if (isOn(c) && !Prefs.enabled(c)) Prefs.setEnabled(c, true);
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(67, buildNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(67, buildNotification());
        }
        Prefs.get(this).registerOnSharedPreferenceChangeListener(this);
        if (!showCrosshair()) {
            // Sem permissao de sobreposicao ou janela recusada: nao finge
            // ligado sem mira na tela.
            starting = false;
            Prefs.setEnabled(this, false);
            GlockTileService.requestUpdate(this);
            stopSelf();
            return;
        }
        running = true;
        starting = false;
        myGen = gen.get();
        Prefs.setEnabled(this, true);
        GlockTileService.requestUpdate(this);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        myGen = gen.get();
        if (intent != null && ACTION_TOGGLE.equals(intent.getAction())) {
            toggle(this);
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    /** Fechou o app pelos recentes com a mira ligada: isso e desligar.
     *  Limpa o estado salvo e para o servico, pra nao ressuscitar nem
     *  deixar o tile mostrando ativado sem mira na tela. */
    @Override public void onTaskRemoved(Intent rootIntent) {
        gen.incrementAndGet();
        starting = false;
        Prefs.setEnabled(this, false);
        GlockTileService.requestUpdate(this);
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    @Override public void onDestroy() {
        running = false;
        // Servico acabou = mira fora da tela = desligado, venha de onde
        // vier (desligar, recentes, sistema). Se o sistema reiniciar o
        // servico (START_STICKY), o onCreate marca ligado de novo. So nao
        // apaga se ja houve comando mais novo que esta instancia.
        if (myGen == gen.get()) {
            starting = false;
            Prefs.setEnabled(this, false);
        }
        Prefs.get(this).unregisterOnSharedPreferenceChangeListener(this);
        removeView(crosshair); crosshair = null;
        GlockTileService.requestUpdate(this);
        super.onDestroy();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
        applyCrosshair();
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    private boolean showCrosshair() {
        if (!Settings.canDrawOverlays(this)) return false;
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
        try { wm.addView(crosshair, crossParams); }
        catch (Exception e) { crosshair = null; return false; }
        applyCrosshair();
        return true;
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
