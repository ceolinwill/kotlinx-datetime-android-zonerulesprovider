# kotlinx-datetime 0.9.0 on Android: `TimeZone.toString()` needs `java.time.zone.ZoneRulesProvider`

`JvmTimeZone.toString()` in kotlinx-datetime 0.9.0 calls `ZoneRulesProvider.getVersions(...)`. Android's SDK has no `java.time.zone.ZoneRulesProvider`, so any Android app that depends on 0.9.0 and enables R8 fails to build. Without R8 the app builds, but calling `toString()` on a `TimeZone` crashes: the class is in Android's runtime, `getVersions` is a blocked hidden API, and ART throws `NoSuchMethodError`.

## Reproduction

Needs JDK 17+ and the Android SDK (`ANDROID_HOME` set, platform 36 installed).

```sh
./gradlew assembleRelease
```

```text
> Task :app:minifyReleaseWithR8 FAILED
ERROR: Missing classes detected while running R8. Please add the missing classes or apply additional keep rules that are generated in .../app/build/outputs/mapping/release/missing_rules.txt.
ERROR: R8: Missing class java.time.zone.ZoneRulesProvider (referenced from: java.lang.String kotlinx.datetime.JvmTimeZone.toString())
```

The Debug build has no R8, so it builds. Install it and launch it on an emulator:

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n repro.datetime/repro.MainActivity
adb logcat -d | grep -E "Repro|hiddenapi|AndroidRuntime"
```

```text
E repro.datetime: hiddenapi: Accessing hidden method Ljava/time/zone/ZoneRulesProvider;->getVersions(Ljava/lang/String;)Ljava/util/NavigableMap; (runtime_flags=0, domain=core-platform, api=blocked) from /data/app/.../base.apk (domain=app, TargetSdkVersion=36) using linking: denied
I Repro   : id: Europe/Berlin
E AndroidRuntime: FATAL EXCEPTION: main
E AndroidRuntime: java.lang.NoSuchMethodError: No static method getVersions(Ljava/lang/String;)Ljava/util/NavigableMap; in class Ljava/time/zone/ZoneRulesProvider; or its super classes (declaration of 'java.time.zone.ZoneRulesProvider' appears in /apex/com.android.art/javalib/core-oj.jar)
E AndroidRuntime: 	at kotlinx.datetime.JvmTimeZone.toString(TimeZoneJvm.kt:107)
```

## Expected

The release build succeeds, and `TimeZone.toString()` returns a string on Android, as it did in 0.8.0.

## Actual

`core/jvm/src/TimeZoneJvm.kt` at v0.9.0:

```kotlin
override fun toString(): String =
    "$actualZoneId[JVM, version ${ZoneRulesProvider.getVersions(actualZoneId.id).keys.lastOrNull()}]"
```

Android apps use the JVM artifact, and its `META-INF/proguard/datetime.pro` has no rule for this class. A `-dontwarn java.time.zone.ZoneRulesProvider` lets R8 finish, but the call still crashes at runtime. The library's own messages put a `TimeZone` in a string too, for example the `require` messages in `LocalDateTime.toInstant(timeZone, onTransition, utcOffset)` in `core/common/src/TimeZone.kt`, so an app can reach `toString()` without calling it.

## Environment

- kotlinx-datetime 0.9.0
- Android Gradle Plugin 9.5.3 (and its R8), Gradle 9.9.4
- Android 17 (API 37) emulator, arm64; app targets API 36, minSdk 26
- macOS, JDK 25

Reported upstream: https://github.com/Kotlin/kotlinx-datetime/issues/700
