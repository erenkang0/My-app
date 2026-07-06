# Momentum 🔥

Minimal, modern bir **alışkanlık takip** uygulaması. Jetpack Compose + Material 3 ile yazıldı; Material You dinamik renkleri, GitHub tarzı ısı haritası ve fizik tabanlı animasyonlarıyla alışkanlık kazanmayı keyifli hale getirir.

> **Gereksinim:** Android 15 (API 35) veya üzeri

## Özellikler

- ✅ **Tek dokunuşla işaretleme** — bugünkü alışkanlığını anında tamamla
- 🔥 **Seri (streak) takibi** — mevcut seri, en iyi seri, toplam ve başarı oranı
- 🗓️ **GitHub tarzı ısı haritası** — son 16 haftayı gör, geçmiş günleri dokunarak düzelt
- 📊 **Günlük ilerleme halkası** — bugün kaç alışkanlık tamamlandı, tek bakışta
- 🎉 **Konfeti kutlaması** — günün tüm alışkanlıkları tamamlanınca
- 🎨 **Material You** — duvar kağıdına uyum sağlayan dinamik renkler, açık/koyu tema
- 📳 **Zengin haptikler** — ToggleOn/Off, Confirm, SegmentTick ile dokunsal geri bildirim
- 🌊 **M3 Expressive hareket fiziği** — yay (spring) tabanlı animasyonlar
- 💾 **Yedekleme** — verilerini JSON olarak dışa/içe aktar
- 🌍 **Türkçe + İngilizce** — sistem diline ve uygulama başına dil ayarına uyar
- 📱 **Temalı simge, öngörülü geri hareketi, kenardan kenara tasarım**

## Kurulum

En güncel APK'yı [Releases](../../releases) sayfasından indirip yükleyin.

## Geliştirme

```bash
# Derleme (release, imzalı)
./gradlew assembleRelease

# Birim testleri
./gradlew testReleaseUnitTest

# Lint
./gradlew lintRelease
```

### Teknoloji

| Katman | Teknoloji |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Durum | ViewModel + StateFlow |
| Kalıcılık | Preferences DataStore + kotlinx.serialization |
| Derleme | AGP 8.10, Kotlin 2.1, R8 (minify + resource shrink) |
| CI/CD | GitHub Actions — her push'ta test + lint + APK, `v*` etiketinde otomatik Release |

### İmzalama hakkında not

Bu hobi projesinde `keystore/release.keystore` bilinçli olarak repo içinde tutulur ve parolası derleme betiğinde açıktır: böylece CI, kararlı imzalı ve cihazlar arasında güncellenebilir APK üretebilir. Google Play'e yayınlanacak bir uygulamada anahtar deposu **asla** repoya konmaz.

## Lisans

MIT
