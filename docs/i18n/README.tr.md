# AmpForge (`com.northfield.ampforge`)

**AmpForge**, ticari elektrikçiler, keşifçiler ve müfettişler için özel olarak geliştirilmiş, çevrimdışı öncelikli profesyonel bir elektrik tesisatı yardımcı uygulamasıdır. Kesinlikle **Ulusal Elektrik Kodu (NEC 2023 & 2026)** standartlarına göre inşa edilen AmpForge; yüksek kontrastlı endüstriyel taslak arayüzü ve interaktif kesitsel boru doluluk paketleme tuvali ile hantal başvuru tablolarını ve klavye karmaşasını ortadan kaldırır.

---

## 🌟 Temel Özellikler

1. **Deterministik NEC Bölüm 9 Motoru**: Tablo 1, Tablo 4, Tablo 5, Tablo 8 ve Ek C referans alınarak karışık iletken kesitsel doluluk yüzdelerinin tam hesaplanması (3+ tel için %40, 2 tel için %31, 1 tel için %53).
2. **Canlı Sıkışma Oranı Tehlike Uyarısı**: Kanal sıkışma oranlarının ($D/d$ 2.8 ile 3.2 arasında) anında tespiti ve işaretlenmesi.
3. **Ortam ve Demet Azaltma Faktörü**: NEC Tablo 310.15'e göre sıcaklık ve demetleme düzeltme faktörü hesaplayıcısı.
4. **Hassas Besleyici Gerilim Düşümü Hesaplayıcısı**: PVC, EMT ve sert çelik kanallardaki bakır ve alüminyum iletkenler için kesin Bölüm 9 Tablo 9 empedans parametrelerini ($R\cos\theta + X\sin\theta$) kullanan tek fazlı ve üç fazlı AC/DC gerilim düşümü hesaplaması.
5. **İnteraktif Boru Paketleme Tuvali (`Canvas`)**: Boru duvarları içinde THHN/XHHW iletken dairelerinin ölçeklendirilmiş kesitsel çizimi.
6. **Yerel Android Süper Güçleri**: Tek dokunuşla boru doluluğu kontrolleri için Hızlı Ayarlar Kutucuğu (Quick Settings Tile) ve sabitlenmiş boru durumunu gösteren Glance Ana Ekran Widget'ı.
7. **İki Katmanlı Monetizasyon ve Gizlilik**:
   - **Ücretsiz Katman**: %100 çevrimdışı uyumlu, zorunlu oturum açma duvarı yok, reklam yok, tam NEC boru ve gerilim düşümü hesaplayıcıları.
   - **Pro Katman**: Firebase AI Logic pano şeması çıkarma, müşteri/müfettiş PDF onayları ve güvenli çok cihazlı Cloud Firestore senkronizasyonu.

---

## 📋 NEC Kapsam Özeti

| NEC Bölümü / Tablosu | Kapsam ve Mühendislik Standardı |
|--------------------|--------------------------------|
| **Bölüm 9 Tablo 1** | İletkenlerle doldurmak için boru ve tüplerin kesit alanının maksimum yüzdesi (1 tel %53, 2 tel %31, 3+ tel %40). |
| **Bölüm 9 Tablo 4** | EMT, IMC, RMC ve PVC kanallar için boyutlar ve yüzde doluluk. |
| **Bölüm 9 Tablo 5** | Yalıtılmış iletkenlerin ve cihaz kablolarının boyutları (THHN, THWN-2, XHHW-2). |
| **Bölüm 9 Tablo 8** | İletken özellikleri (çıplak ve kaplı bakır/alüminyum için 75°C'de DC direnci). |
| **Bölüm 9 Tablo 9** | Kanallardaki 600V kablolar için AC direnci ve reaktansı. |
| **Tablo 310.15(C)(1)** | Bir boru veya kablodaki üçten fazla akım taşıyan iletken için düzeltme faktörleri. |

---

## 🛠️ Derleme ve Katkı Komutları

AmpForge, `compileSdk 35` ve `minSdk 26` hedefleyen **Kotlin, Jetpack Compose, Material 3 ve Room** ile oluşturulmuştur.

- **JVM Birim ve Robolectric Testlerini Çalıştırın**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **FOSS Hata Ayıklama APK'sını Derleyin**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Google Play Dağıtım AAB'sini Derleyin**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Gizlilik Garantisi
AmpForge **sıfır hassas çalışma zamanı izni** gerektirir. Tüm yerel boru hesaplamaları ve Room veritabanı çalışma sayfaları kesinlikle cihazınızda kalır. Bulut yedekleme ve Firebase AI özellikleri, Ayarlar altında kesinlikle isteğe bağlıdır.

---

## 📄 Lisans
**Apache Lisansı 2.0** altında lisanslanmıştır. Telif Hakkı © 2026 Northfield Software LTD. Ayrıntılar için [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) dosyasına bakın.
