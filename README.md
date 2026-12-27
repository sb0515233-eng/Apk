# OXIDE TOOLKIT

## روش ۱: ساخت آنلاین با GitHub (ساده‌تر)
1. یک مخزن در GitHub بساز و همه‌ی محتوای این پوشه (با پوشه‌ی .github) را در آن بگذار.
2. در تب Actions کار "Build APK" را باز کن.
3. بعد از موفقیت، فایل app-debug را از بخش Artifacts دانلود و از حالت فشرده خارج کن.

## روش ۲: Termux
نیاز به JDK 17، Android SDK (platform 33 و build-tools) و یک aapt2 مخصوص ARM64 دارد، چون
aapt2 که Gradle دانلود می‌کند روی گوشی اجرا نمی‌شود.

    pkg install openjdk-17 aapt2
    echo "sdk.dir=/path/to/android-sdk" > local.properties
    ./gradlew assembleDebug --no-daemon -Pandroid.aapt2FromMavenOverride=$PREFIX/bin/aapt2

خروجی: app/build/outputs/apk/debug/app-debug.apk
