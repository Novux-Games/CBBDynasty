# Gradle omits shared dependencies from the test APK. R8 shrinks the target
# independently and cannot see references made only by the Compose test runner.
# Applied only to the instrumented target, never to the universal APK or AAB.
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class androidx.concurrent.futures.** { *; }
-keep class com.google.common.util.concurrent.ListenableFuture { *; }
