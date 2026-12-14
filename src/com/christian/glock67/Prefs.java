package com.christian.glock67;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class Prefs {
    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences("glock67", Context.MODE_PRIVATE);
    }
    public static boolean enabled(Context c) { return get(c).getBoolean("enabled", false); }
    public static void setEnabled(Context c, boolean v) {
        get(c).edit().putBoolean("enabled", v).apply();
    }
    public static int style(Context c) { return get(c).getInt("style", 3); }
    public static int color(Context c) { return get(c).getInt("color", Color.rgb(34, 197, 94)); }
    public static int sizeDp(Context c) { return get(c).getInt("size", 56); }
    public static int thickDp(Context c) { return get(c).getInt("thick", 3); }
    public static int rotation(Context c) { return get(c).getInt("rotation", 0); }
    public static int opacity(Context c) { return get(c).getInt("opacity", 255); }
    public static int dx(Context c) { return get(c).getInt("dx", 0); }
    public static int dy(Context c) { return get(c).getInt("dy", 0); }
    public static boolean mini(Context c) { return get(c).getBoolean("mini", true); }
    public static String png(Context c) { return get(c).getString("png", ""); }
}
