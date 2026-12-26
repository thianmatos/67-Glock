package com.christian.glock67;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Tile do painel rápido (Samsung): liga/desliga a mira. */
public class GlockTileService extends TileService {

    public static void requestUpdate(Context c) {
        try {
            TileService.requestListeningState(c, new ComponentName(c, GlockTileService.class));
        } catch (Exception ignored) {}
    }

    /** Painel abriu: o tile mostra o servico real, nao a preferencia
     *  salva. App fechado pelos recentes/processo morto = desligado,
     *  sem ressuscitar a mira so por abrir o painel. */
    @Override public void onStartListening() { super.onStartListening(); OverlayService.syncState(this); refresh(); }
    @Override public void onTileAdded() { super.onTileAdded(); OverlayService.syncState(this); refresh(); }

    @Override public void onClick() {
        super.onClick();
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("pedir_permissao", true);
            if (Build.VERSION.SDK_INT >= 34) {
                android.app.PendingIntent pi = android.app.PendingIntent.getActivity(this, 0, i,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT
                                | android.app.PendingIntent.FLAG_IMMUTABLE);
                try {
                    getClass().getMethod("startActivityAndCollapse",
                            android.app.PendingIntent.class).invoke(this, pi);
                } catch (Exception e) { startActivity(i); }
            } else {
                startActivityAndCollapse(i);
            }
            return;
        }
        OverlayService.syncState(this);
        OverlayService.toggle(this);
        refresh();
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(this::refresh, 400);
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        boolean on = OverlayService.isOn(this);
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setLabel("67 Glock");
        if (Build.VERSION.SDK_INT >= 29) t.setSubtitle("");
        t.setIcon(Icon.createWithResource(this, on ? R.drawable.ic_tile_on : R.drawable.ic_tile_off));
        t.updateTile();
    }
}
