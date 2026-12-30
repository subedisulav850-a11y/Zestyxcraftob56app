package com.zesty.craft.core;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionConfig {
    private static final String PREF = "zc_session";

    private final SharedPreferences p;

    public SessionConfig(Context ctx) {
        p = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveCreds(String uid, String pw) {
        p.edit().putString("uid", uid).putString("pw", pw).apply();
    }
    public String getUid() { return p.getString("uid", ""); }
    public String getPw() { return p.getString("pw", ""); }

    public void setMapId(String mapId) {
        p.edit().putString("map_id", mapId).apply();
    }
    public String getMapId() { return p.getString("map_id", "03421"); }

    public void setIdsList(String csv) {
        p.edit().putString("ids_csv", csv).apply();
    }
    public String getIdsList() { return p.getString("ids_csv", ""); }

    public void setFloatingOn(boolean on) {
        p.edit().putBoolean("float_on", on).apply();
    }
    public boolean isFloatingOn() { return p.getBoolean("float_on", true); }

    public void setBgRun(boolean on) {
        p.edit().putBoolean("bg_run", on).apply();
    }
    public boolean isBgRun() { return p.getBoolean("bg_run", true); }

    public void setAutoLike(boolean on) {
        p.edit().putBoolean("auto_like", on).apply();
    }
    public boolean isAutoLike() { return p.getBoolean("auto_like", false); }
}
