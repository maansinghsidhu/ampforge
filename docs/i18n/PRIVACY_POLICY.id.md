# Kebijakan Privasi — AmpForge (Bahasa Indonesia)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** `maanindersinghsidhu@gmail.com`  
**ID Aplikasi:** `com.northfield.ampforge`

---

## 1. Arsitektur Privasi Lokal-Pertama

AmpForge dirancang sebagai pendamping teknik kelistrikan **offline-first** untuk perhitungan pengisian konduit dan penurunan tegangan feeder NEC 2023 dan NEC 2026:

- **Tanpa Akun Wajib:** Semua kalkulator inti, preset kabel kustom, ekspor CSV/take-off, dan arsip database Room bekerja secara lokal di perangkat Anda tanpa membuat akun.
- **Tanpa Iklan Perilaku atau Pelacak:** AmpForge berisi nol SDK iklan, nol jaringan iklan pihak ketiga, dan nol pelacakan lintas aplikasi.
- **Tanpa Izin Runtime Sensitif:** AmpForge tidak meminta lokasi, kontak, mikrofon, catatan panggilan, atau sensor latar belakang berkelanjutan.

---

## 2. Fitur Opsional & Pemrosesan Data

### A. Sinkronisasi Cloud Kru Opsional (Google Sign-In & Cloud Firestore)
Jika Anda memilih untuk masuk melalui **Pengaturan & Sinkronisasi Cloud Kru**:
- Otentikasi menggunakan **Google Credential Manager** dan **Firebase Authentication** (workspace Identity Platform terisolasi tenant `ampforge-xeet9`).
- Pekerjaan konduit, jalur feeder, dan preset yang Anda sinkronkan secara eksplisit disimpan di jalur pengguna pribadi Anda di dalam Cloud Firestore (database `ampforge`).
- **Penghapusan Dalam Aplikasi:** Anda dapat menghapus secara permanen dokumen cloud yang disinkronkan dan akun Firebase Auth Anda kapan saja menggunakan **Hapus Akun Cloud & Data Tersinkronisasi** di dalam Pengaturan. File database Room lokal pada perangkat Anda tetap utuh kecuali Anda menghapus instalan aplikasi atau menghapus penyimpanan aplikasi.

### B. Ekstraktor Panel & Spesifikasi AI Opsional (Firebase AI Logic)
Saat Anda mengetuk **Ekstrak & Audit NEC 2026**:
- Hanya teks jadwal panel dan foto lembar estimator opsional yang Anda lampirkan secara eksplisit yang dikirimkan ke **Firebase AI Logic** (`gemini-2.5-flash`) untuk menguraikan ukuran kawat, ukuran raceway, dan catatan derating NEC.
- Jika offline atau tidak dikonfigurasi, AmpForge langsung kembali ke parser deterministik lokal pada perangkat dengan nol panggilan jaringan.

### C. Penagihan Google Play
Langganan dalam aplikasi (`ampforge_pro_monthly`, `ampforge_pro_yearly`) dan pembukaan seumur hidup (`ampforge_pro_lifetime`) diproses secara eksklusif oleh **Google Play**. Northfield Software LTD tidak pernah menerima atau menyimpan kartu pembayaran atau detail rekening bank Anda.

---

## 3. Retensi Data & Kontak
Catatan lokasi kerja lokal tetap ada di perangkat Anda di bawah kendali Anda. Catatan sinkronisasi cloud tetap ada sampai Anda menghapusnya di Pengaturan atau menghubungi `maanindersinghsidhu@gmail.com` untuk mendapatkan dukungan.
