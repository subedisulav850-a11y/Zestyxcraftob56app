package com.zesty.craft.core;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent counters shown on floating panel.
 */
public final class StatsStore {
    private static final String PREF = "zc_stats";
    private static final String K_LIKES = "likes_sent";
    private static final String K_MATCHES = "matches_played";
    private static final String K_JOINS = "joins_ok";
    private static final String K_FAILS = "joins_fail";
    private static final String K_RUNTIME = "runtime_sec";

    private final SharedPreferences p;

    public StatsStore(Context ctx) {
        p = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public long getLikes() { return p.getLong(K_LIKES, 0); }
    public long getMatches() { return p.getLong(K_MATCHES, 0); }
    public long getJoins() { return p.getLong(K_JOINS, 0); }
    public long getFails() { return p.getLong(K_FAILS, 0); }
    public long getRuntime() { return p.getLong(K_RUNTIME, 0); }

    public void addLikes(long n) {
        p.edit().putLong(K_LIKES, getLikes() + n).apply();
    }
    public void addMatch() {
        p.edit().putLong(K_MATCHES, getMatches() + 1).apply();
    }
    public void addJoinOk() {
        p.edit().putLong(K_JOINS, getJoins() + 1).apply();
    }
    public void addJoinFail() {
        p.edit().putLong(K_FAILS, getFails() + 1).apply();
    }
    public void addRuntime(long sec) {
        p.edit().putLong(K_RUNTIME, getRuntime() + sec).apply();
    }

    public void reset() {
        p.edit().clear().apply();
    }
}
