# R8 optimization & keep rules for Cuaca

# Keep Retrofit API interface & model classes for Moshi codegen + Retrofit reflection
-keep interface com.example.data.network.NekoApiService { *; }
-keep class com.example.data.model.** { *; }

# Keep custom Moshi @FromJson / @ToJson adapters
-keepclassmembers class com.example.data.model.FlexibleGenreAdapter {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}

# Keep Moshi generated JsonAdapter constructors
-keepclassmembers class * extends com.squareup.moshi.JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# Strip verbose debug logs in minified builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
