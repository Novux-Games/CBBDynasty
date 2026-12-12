# AndroidX Test uses these compile-time annotations only for static analysis.
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.MustBeClosed

# AndroidJUnitRunner loads the selected test by its fully qualified name.
-keep class dev.novux.dynasty.cbb.ReleaseR8FamiliesSmokeTest { *; }
