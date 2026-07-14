# Default optimizations are fine for this app; keep line numbers for crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Play Services Location
-keep class com.google.android.gms.location.** { *; }
