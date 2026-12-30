-keep class com.zesty.craft.core.** { *; }
-keep class com.zesty.craft.service.** { *; }
-keepclassmembers class * {
    native <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
