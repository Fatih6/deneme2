caliskanviptv — Android TV APK Projesi
=====================================

Bu paket ile "caliskanviptv.apk" dosyasını İKİ farklı yöntemle üretebilirsiniz:

YÖNTEM 1: GitHub Actions ile Android Studio OLMADAN Otomatik APK (Önerilen)
1. GitHub'da yeni bir depo oluşturun ve bu klasörün içindeki tüm dosyaları (.github klasörü dahil) yükleyin.
2. GitHub'da "Actions" sekmesine girin -> "Build Android TV APK" iş akışını çalıştırın (Run workflow).
3. Yaklaşık 2 dakika sonra Artifacts bölümünden "caliskanviptv-debug-apk" (.apk) dosyasını indirin.

YÖNTEM 2: Android Studio ile Yerel APK Derleme
1. Bu klasörü Android Studio (File -> Open) ile açın.
2. Gradle senkronizasyonunun (gradle/wrapper/gradle-wrapper.properties) bitmesini bekleyin.
3. Menüden: Build -> Build Bundle(s) / APK(s) -> Build APK(s) seçin.
4. Oluşan APK dosyasını (app/build/outputs/apk/debug/app-debug.apk) Android TV cihazınıza USB veya Send Files to TV ile yükleyin.

Proje Yapısı:
- .github/workflows/build-apk.yml         Otomatik APK derleme iş akışı
- gradle/wrapper/gradle-wrapper.properties Gradle 8.9 yapılandırması
- gradle.properties, settings.gradle.kts, build.gradle.kts
- app/build.gradle.kts & app/proguard-rules.pro
- app/src/main/AndroidManifest.xml
- app/src/main/java/com/caliskanviptv/tv/MainActivity.kt
- app/src/main/res/ (values, xml, drawable, mipmap-anydpi-v26)

Özellikler:
- Android TV Leanback Launcher ve 320x180 TV Banner desteği
- Tam D-Pad, Kanal +/-, Medya, Sayısal Tuş ve Geri (Back) tuşu köprüsü
- WebView içi tam ekran HTML5 video desteği (onShowCustomView)
- HTTP & HTTPS IPTV yayın desteği (network_security_config + usesCleartextTraffic)
