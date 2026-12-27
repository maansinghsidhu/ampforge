# Gizlilik Politikası — AmpForge

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (89 Queens Head Road, Birmingham, İngiltere)  
**İletişim:** `maanindersinghsidhu@gmail.com`  
**Uygulama Kimliği:** `com.northfield.ampforge`

---

## 1. Yerel Öncelikli Gizlilik Mimarisi

AmpForge, NEC 2023 ve NEC 2026 boru doluluğu ve besleyici gerilim düşümü hesaplamaları için **çevrimdışı öncelikli** bir elektrik mühendisliği yardımcısı olarak tasarlanmıştır:

- **Zorunlu Hesap Yok:** Tüm temel hesaplayıcılar, özel kablo ön ayarları, CSV/metraj dışa aktarımları ve Room veritabanı arşivleri, bir hesap oluşturmanıza gerek kalmadan cihazınızda yerel olarak çalışır.
- **Davranışsal Reklam veya İzleyici Yok:** AmpForge sıfır reklam SDK'sı, sıfır üçüncü taraf reklam ağı ve sıfır uygulamalar arası izleme içerir.
- **Hassas Çalışma Zamanı İzni Yok:** AmpForge konum, rehber, mikrofon, çağrı günlüğü veya sürekli arka plan sensörleri talep etmez.

---

## 2. İsteğe Bağlı Özellikler ve Veri İşleme

### A. İsteğe Bağlı Ekip Bulut Senkronizasyonu (Google ile Oturum Açma ve Cloud Firestore)
**Ayarlar ve Ekip Bulut Senkronizasyonu** aracılığıyla oturum açmayı seçerseniz:
- Kimlik doğrulama, **Google Credential Manager** ve **Firebase Authentication** (kiracı izoleli Identity Platform çalışma alanı `ampforge-xeet9`) kullanır.
- Açıkça senkronize ettiğiniz boru işleri, besleyici hatları ve ön ayarlarınız Cloud Firestore (`ampforge` veritabanı) içindeki özel kullanıcı yolunuzda saklanır.
- **Uygulama İçi Silme:** Ayarlar içerisindeki **Bulut Hesabını ve Senkronize Verileri Sil** seçeneğini kullanarak hem senkronize edilmiş bulut belgelerinizi hem de Firebase Kimlik Doğrulama hesabınızı istediğiniz zaman kalıcı olarak silebilirsiniz. Cihazınızdaki yerel Room veritabanı dosyaları, uygulamayı kaldırmadığınız veya uygulama depolama alanını temizlemediğiniz sürece sağlam kalır.

### B. İsteğe Bağlı YSA Pano ve Şartname Çıkarıcı (Firebase AI Logic)
**NEC 2026\'yı Çıkar & Denetle** seçeneğine dokunduğunuzda:
- Kablo kesitlerini, kanal boyutlarını ve NEC derating notlarını ayrıştırmak için yalnızca pano şeması metni ve açıkça eklediğiniz isteğe bağlı keşif sayfası fotoğrafı **Firebase AI Logic** (`gemini-2.5-flash`) servisine iletilir.
- Çevrimdışıysanız veya yapılandırılmamışsa, AmpForge hiçbir ağ çağrısı yapmadan cihaz üzerinde anında yerel bir deterministik ayrıştırıcıya geri döner.

### C. Google Play Faturalandırma
Uygulama içi abonelikler (`ampforge_pro_monthly`, `ampforge_pro_yearly`) ve ömür boyu kilit açma (`ampforge_pro_lifetime`) işlemleri yalnızca **Google Play** tarafından gerçekleştirilir. Northfield Software LTD, ödeme kartı veya banka hesabı detaylarınızı asla almaz veya saklamaz.

---

## 3. Veri Saklama ve İletişim
Yerel şantiye kayıtları sizin kontrolünüz altında cihazınızda kalır. Bulut senkronizasyon kayıtları, siz bunları Ayarlardan silene kadar veya destek için `maanindersinghsidhu@gmail.com` adresine başvurana kadar saklanır.
