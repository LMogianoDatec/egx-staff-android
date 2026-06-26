# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Kotlin metadata for Moshi reflection
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata { *; }
-keepattributes *Annotation*, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Moshi
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

# DTOs (keep class + field names = JSON keys)
-keep class com.datec.egx.staff.**.dto.** { *; }
-keepclassmembers class com.datec.egx.staff.**.dto.** { *; }

# Response wrapper (lives in core.networking, NOT in a dto package)
-keep class com.datec.egx.staff.core.networking.BaseResponse { *; }
-keepclassmembers class com.datec.egx.staff.core.networking.BaseResponse { *; }

# kotlin-reflect — required by moshi-kotlin reflective adapter
-keep class kotlin.reflect.** { *; }
-keep class kotlin.jvm.internal.** { *; }
-dontwarn kotlin.reflect.**

# Retrofit
-keepattributes Signature, Exceptions
-keep interface com.datec.egx.staff.**.datasource.*ApiService { *; }

# Kyant AndroidLiquidGlass (backdrop + shapes) — AGSL shader / graphics lib,
# breaks under R8 optimization (NPE in composition draw). Keep whole.
-keep class com.kyant.** { *; }
-keepclassmembers class com.kyant.** { *; }
-dontwarn com.kyant.**

# ML Kit barcode — components registered via reflection (MlKitComponentDiscoveryService
# + ComponentRegistrar). R8 strips the registry -> BarcodeScanning.getClient() NPEs.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_** { *; }
-keep class * extends com.google.mlkit.common.internal.MlKitComponentDiscoveryService { *; }
-keep interface com.google.firebase.components.ComponentRegistrar
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
-dontwarn com.google.mlkit.**
