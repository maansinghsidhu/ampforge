# AmpForge (`com.northfield.ampforge`) — Indonesian (Bahasa Indonesia)

**AmpForge** adalah companion perdagangan kelistrikan profesional offline-first yang direkayasa khusus untuk teknisi listrik komersial, estimator, dan inspektur. Dibangun secara ketat sesuai standar **National Electrical Code (NEC 2023 & 2026)**, AmpForge menghilangkan tabel referensi yang rumit dan kekacauan tombol dengan antarmuka cetak biru industri kontras tinggi dan kanvas pengepakan konduit penampang interaktif.

---

## 🌟 Fitur Utama

1. **Deterministic NEC Chapter 9 Engine**: Perhitungan tepat persentase pengisian penampang konduktor campuran (40% untuk 3+ kabel, 31% untuk 2 kabel, 53% untuk 1 kabel) mengacu pada Tabel 1, Tabel 4, Tabel 5, Tabel 8, dan Lampiran C.
2. **Live Jam-Ratio Hazard Alert**: Deteksi segera dan penandaan rasio kemacetan raceway ($D/d$ antara 2,8 dan 3,2).
3. **Ambient & Bundling Derating**: Kalkulator faktor koreksi suhu dan pengelompokan per NEC Tabel 310.15.
4. **Precision Feeder Voltage Drop Calculator**: Komputasi penurunan tegangan AC/DC fase tunggal dan tiga fase menggunakan parameter impedansi Chapter 9 Table 9 yang tepat ($R\cos\theta + X\sin\theta$) untuk konduktor Tembaga dan Aluminium di seluruh raceway PVC, EMT, dan baja kaku.
5. **Interactive Conduit Packing Canvas (`Canvas`)**: Render penampang berskala dari lingkaran konduktor THHN/XHHW di dalam dinding raceway.
6. **Native Android Superpowers**: Quick Settings Tile untuk pemeriksaan pengisian konduit sekali ketuk dan Glance Home Widget yang menampilkan status raceway yang disematkan.
7. **Two-Tier Monetization & Privacy**:
   - **Free Tier**: 100% mampu offline, tanpa dinding login, tanpa iklan, kalkulator konduit & penurunan tegangan NEC lengkap.
   - **Pro Tier**: Ekstraksi jadwal panel Firebase AI Logic, submittal PDF klien/inspektur, dan sinkronisasi Cloud Firestore multi-perangkat yang aman.

---

## 📋 Ringkasan Cakupan NEC

| Bagian / Tabel NEC | Lingkup & Standar Teknik |
|--------------------|---------------------------|
| **Chapter 9 Table 1** | Persentase maksimum penampang konduit dan tubing untuk pengisian konduktor (1 kabel 53%, 2 kabel 31%, 3+ kabel 40%). |
| **Chapter 9 Table 4** | Dimensi dan persentase pengisian untuk raceway EMT, IMC, RMC, dan PVC. |
| **Chapter 9 Table 5** | Dimensi konduktor berisolasi dan kawat fixture (THHN, THWN-2, XHHW-2). |
| **Chapter 9 Table 8** | Properti konduktor (resistansi DC pada 75°C untuk tembaga/aluminium telanjang dan berlapis). |
| **Chapter 9 Table 9** | Resistansi dan reaktansi AC untuk kabel 600V di raceway. |
| **Table 310.15(C)(1)** | Faktor penyesuaian untuk lebih dari tiga konduktor pembawa arus dalam raceway atau kabel. |

---

## 🛠️ Perintah Build & Kontribusi

AmpForge dibangun dengan **Kotlin, Jetpack Compose, Material 3, dan Room**, menargetkan `compileSdk 35` dan `minSdk 26`.

- **Menjalankan Uji Unit JVM & Robolectric**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Assemble FOSS Debug APK**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Assemble Google Play Release AAB**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Jaminan Privasi

AmpForge memerlukan **nol izin runtime sensitif**. Semua perhitungan konduit lokal dan lembar kerja database Room tetap berada di perangkat Anda. Pencadangan cloud dan fitur Firebase AI bersifat opsional di bawah Pengaturan.

---

## 📄 Lisensi

Dilisensikan di bawah **Apache License 2.0**. Hak Cipta © 2026 Northfield Software LTD. Lihat [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) untuk detailnya.
