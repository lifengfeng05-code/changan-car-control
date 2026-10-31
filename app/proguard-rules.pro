# Keep models
-keep class com.changancar.control.model.** { *; }

# Keep OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }

# Keep encryption
-keep class org.apache.commons.codec.** { *; }
