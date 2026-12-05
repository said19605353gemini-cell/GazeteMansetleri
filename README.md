# Gazete Manşetleri (Android)

Son kullanıcıya yönelik sade, hızlı ve reklamsız bir **Türkçe ve Yabancı Gazete Manşetleri** Android (Kotlin + Jetpack Compose) uygulamasıdır.

## Özellikler

- **Türkçe ve Yabancı Gazeteler:** İki sade sekmeden Türkiye gazetelerine (Hürriyet, Sabah, Sözcü, Cumhuriyet, Milliyet, Türkiye, Yeni Şafak, Karar, Akşam, Takvim, Fanatik, Fotomaç vb.) ve yabancı gazetelere (New York Times, Wall Street Journal, Washington Post, The Independent, Daily Telegraph, Die Welt, Der Spiegel, El País, Corriere della Sera, L'Equipe vb.) tek dokunuşla ulaşın.
- **Sade Arayüz:** Karmaşık menüler veya haber makaleleri olmadan doğrudan gazete manşet butonları ve tam ekran 1. sayfa görünümü.
- **Açılışta Arka Plan Güncellemesi ve Eski Verilerin Silinmesi:** Uygulama her açıldığında arka planda güncel manşetleri alır; gün değiştiğinde veya manşet görselleri yenilendiğinde eski önbellek görsellerini otomatik olarak siler.
- **Yakınlaştırma ve Gezinme:** Çift dokunuş veya iki parmakla yakınlaştırma, sağa/sola kaydırarak diğer gazeteye geçme ve alttaki butonlardan hızlı seçim.

## Kurulum (APK)

GitHub **Releases** sayfasından en güncel `GazeteMansetleri.apk` dosyasını indirip Android cihazınıza kurabilirsiniz.

## Derleme (Build)

```bash
./gradlew testDebugUnitTest assembleDebug
```
