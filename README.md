# Gazete Manşetleri (Android)

Türkiye'deki ulusal, spor ve ekonomi gazetelerinin günlük birinci sayfa manşetlerini sade, hızlı ve reklamsız şekilde görüntülemek için geliştirilmiş açık kaynak Android (Kotlin + Jetpack Compose) uygulamasıdır.

## Özellikler

- **Gazete Manşet Butonları:** Hürriyet, Sabah, Sözcü, Cumhuriyet, Milliyet, Türkiye, Yeni Şafak, Karar, Akşam, Posta, Takvim, Fanatik, Fotomaç, Dünya ve daha fazla gazete tek ekranda.
- **İki Görünüm Modu:** İster günlük kapak önizlemeli kartlar, ister tek tıkla açılan **Sadece Butonlar** görünümü.
- **Sadece Manşet Odaklı Okuma:** Haber makaleleri veya karmaşık menüler olmadan doğrudan yüksek çözünürlüklü 1. sayfa görünümü.
- **Yakınlaştırma ve Gezinme:** Çift dokunuş veya iki parmakla yakınlaştırma, sağa/sola kaydırarak sonraki gazeteye geçme ve alt kısımda hızlı gazete geçiş butonları.
- **Favoriler ve Arama:** Sevdiğiniz gazeteleri yıldızlayarak en üste sabitleyin, kategoriye veya ada göre filtreleyin.
- **Otomatik Yedek Kaynak:** Birincil kaynak yanıt vermezse otomatik olarak ikincil kaynaktan manşetleri getirir.

## Kurulum (APK)

GitHub **Releases** sayfasından en güncel `GazeteMansetleri.apk` dosyasını indirip Android cihazınıza kurabilirsiniz.

## Derleme (Build)

Proje Android Gradle Plugin `8.7.3`, Kotlin `2.0.21` ve JDK `17` kullanır:

```bash
./gradlew testDebugUnitTest assembleDebug
```

Çıktı APK dosyası `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşturulur.
