# Momentum 🔥

Minimal, modern bir **alışkanlık takip** uygulaması. Jetpack Compose + Material 3 ile yazıldı; Material You dinamik renkleri, GitHub tarzı ısı haritası ve fizik tabanlı animasyonlarıyla alışkanlık kazanmayı keyifli hale getirir.

> **Gereksinim:** Android 15 (API 35) veya üzeri

## Özellikler

- ✅ **Tek dokunuşla işaretleme** — bugünkü alışkanlığını anında tamamla
- 🔥 **Seri (streak) takibi** — mevcut seri, en iyi seri, toplam ve başarı oranı
- 🗓️ **GitHub tarzı ısı haritası** — son 15 haftayı gör, geçmiş günleri dokunarak düzelt
- 🎯 **Haftalık hedef** — alışkanlık başına haftada 1–7 gün hedefi ve ilerleme çubuğu
- 📊 **İstatistik ekranı** — son 7 gün ve haftanın günleri grafikleri, en iyi seriler
- 🏅 **Rozetler** — seri ve tamamlama kilometre taşlarıyla başarılar vitrini
- 🔔 **Günlük hatırlatıcı** — seçtiğin saatte, yalnızca eksik alışkanlık varsa bildirim
- 🖼️ **Ana ekran widget'ı** — bugünkü ilerleme ve alışkanlık listesi (Glance)
- 🎉 **Konfeti kutlaması** — günün tüm alışkanlıkları tamamlanınca
- 🎨 **Material You** — dinamik renkler; Sistem/Açık/Koyu/AMOLED Siyah tema seçimi
- 📳 **Zengin haptikler** — ToggleOn/Off, Confirm, SegmentTick (ayarlardan kapatılabilir)
- 🌊 **M3 Expressive hareket fiziği** — yay (spring) tabanlı animasyonlar
- 🔍 **Arama ve sıralama** — ada/seriye/eklenmeye göre sırala, anında filtrele
- 📦 **Arşivleme** — alışkanlığı geçmişiyle birlikte sakla, listeden kaldır
- 📝 **Notlar** — alışkanlık başına serbest not alanı
- ↩️ **Geri al** — yanlışlıkla silmeleri tek dokunuşla kurtar
- 💬 **Günün sözü** — her gün değişen motivasyon cümlesi
- 📤 **Paylaşım** — istatistik özetini tek dokunuşla paylaş
- 💾 **Yedekleme** — JSON dışa/içe aktarım + CSV dışa aktarım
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
