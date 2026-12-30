package com.zesty.craft.core;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads encoded modules from assets/lib via native XOR+inflate.
 * Modules never sit as plain text on disk after first decode.
 */
public final class LibLoader {
    private static final String TAG = "LibLoader";
    private static final Map<String, byte[]> CACHE = new HashMap<>();

    private LibLoader() {}

    public static synchronized String loadText(Context ctx, String binName) {
        byte[] raw = loadBytes(ctx, binName);
        if (raw == null) return null;
        return new String(raw, StandardCharsets.UTF_8);
    }

    public static synchronized byte[] loadBytes(Context ctx, String binName) {
        if (CACHE.containsKey(binName)) {
            return CACHE.get(binName);
        }
        try {
            if (!NativeBridge.isSafeEnv(ctx)) {
                Log.w(TAG, "env check soft-fail");
            }
            AssetManager am = ctx.getAssets();
            byte[] decoded = NativeBridge.decodeModule(am, binName);
            if (decoded != null && decoded.length > 0) {
                CACHE.put(binName, decoded);
                return decoded;
            }
            // fallback: read encrypted blob without inflate (should not happen)
            InputStream is = am.open("lib/" + binName);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            is.close();
            return bos.toByteArray();
        } catch (Throwable t) {
            Log.e(TAG, "load fail " + binName, t);
            return null;
        }
    }

    public static String manifest(Context ctx) {
        try {
            InputStream is = ctx.getAssets().open("lib/manifest.zc");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            is.close();
            return bos.toString(StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return "";
        }
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
