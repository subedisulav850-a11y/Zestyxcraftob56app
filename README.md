# Zesty Craft — com.zesty.craft

## Features
- Package: `com.zesty.craft`
- Logo: your Luffy / Zesty Craft art (mipmap + drawable)
- Core modules from zestyxcraft.zip **encoded + zlib + XOR** into `assets/lib/*.bin`
- Native decode via `libzesty_core.so` (hidden, visibility=hidden)
- Splash with progressive load + guard token
- Map ID input, multi-ID list upload/save
- Background foreground service (CraftEngineService)
- Floating overlay: live **likes sent · matches played · joins · fails · runtime**
- Toggles: floating on/off, background run, auto-like
- Stats persisted across restarts
- R8 minify + resource shrink on release

## Build
```bash
cd ZestyCraft
# set sdk.dir in local.properties
./gradlew assembleRelease
```
APK: `app/build/outputs/apk/release/app-release.apk`

## Structure
```
app/src/main/
  assets/lib/     <- encoded craftland core (zc_00.bin …)
  assets/anime/   <- anime images
  cpp/            <- native protect + decode
  java/com/zesty/craft/
    core/         <- NativeBridge, LibLoader, Stats, Session
    service/      <- Engine + Floating
    ui/           <- Splash + Main
```

## Protection
- No plain Python on device after install
- Native XOR stream + inflate only in memory
- ProGuard / R8 full mode
- Soft anti-debug (TracerPid)
- extractNativeLibs + hidden symbols
