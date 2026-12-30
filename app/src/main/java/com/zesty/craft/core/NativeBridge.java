package com.zesty.craft.core;

import android.content.Context;
import android.content.res.AssetManager;

public final class NativeBridge {
    static {
        System.loadLibrary("zesty_core");
    }

    private NativeBridge() {}

    public static native byte[] decodeModule(AssetManager am, String name);
    public static native String getGuardToken();
    public static native boolean isSafeEnv(Context ctx);
}
