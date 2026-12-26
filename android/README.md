# ميم لود لأندرويد | MeemLoad for Android

نسخة تجريبية 0.3. تعمل على أندرويد 7 أو أحدث. | Beta 0.3, for Android 7 or later.

**التحميل | Download:** https://meem-code.github.io/meemload/android/

## الاستخدام | Use

1. من الفيديو اضغط **مشاركة** ثم **ميم لود**، واختر **فيديو** أو **صوت**.
   From a video, tap **Share**, then **MeemLoad**, and choose **Video** or **Audio**.
2. أو افتح التطبيق والصق الرابط. | Or open the app and paste the link.

الفيديو يُحفظ في `Movies/MeemLoad` والصوت في `Music/MeemLoad`.
Videos are saved in `Movies/MeemLoad` and audio in `Music/MeemLoad`.

حمّل فقط ما تملكه أو لديك إذن بحفظه. | Only download what you own or have permission to save.

## البناء | Build

Needs JDK 17 or later, the Android SDK (platform 36), Python 3.11 and Gradle 8.13 or later.

```
cd android
gradle assembleDebug              # phones
gradle assembleDebug -Pemulator   # adds x86_64 for the emulator
```

The published `MeemLoad.apk` is a release build signed by Meem Code. To sign your own, set `MEEMLOAD_KEYSTORE` to a properties file with `storeFile`, `keyAlias` and `password`, then run `gradle assembleRelease`. Never commit the key.

The app downloads with [yt-dlp](https://github.com/yt-dlp/yt-dlp) (Unlicense), run by [Chaquopy](https://chaquo.com/chaquopy/) (MIT). It checks PyPI for a newer yt-dlp once a day and verifies its checksum.

© 2026 Meem Code, MIT License
