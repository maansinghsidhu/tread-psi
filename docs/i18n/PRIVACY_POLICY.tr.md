# Gizlilik Politikası — TreadPsi

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, United Kingdom  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Paket Kimliği:** `com.northfield.treadpsi`

## 1. Çevrimdışı Öncelikli Temel Gizlilik Sözü
TreadPsi; lastik basınç hesaplayıcısı, dişli kadans matrisi ve sıcak wax zincir kilometre sayacı için %100 çevrimdışı çalışacak şekilde tasarlanmıştır.
- **Sıfır Reklam ve Sıfır Üçüncü Taraf Analitik SDK'sı:** TreadPsi hiçbir reklam SDK'sı, davranışsal takipçi veya telemetri işaretçisi içermez.
- **Sıfır Hassas Çalışma Zamanı İzni:** TreadPsi hiçbir konum, kişi, mikrofon, kamera veya geniş depolama izni istemez. İsteğe bağlı Pro Yapay Zeka Lastik Yanağı Tarayıcısı için fotoğraf içe aktarırken, Android'in sıfır izinli Fotoğraf Seçicisini kullanır; böylece yalnızca seçtiğiniz tek bir görsele erişim sağlarsınız.

## 2. Cihazınızda Yerel Olarak Depolanan Veriler
Bisiklet profilleriniz, sürücü/bisiklet ağırlıklarınız, jant ve lastik geometriniz, aktarma organı dişlileriniz, zincir wax günlükleriniz ve tercihleriniz, cihaz üzerindeki bir Room SQLite veritabanında ve Jetpack DataStore'da yerel olarak depolanır. Verilerinizi istediğiniz zaman CSV veya JSON yedeği olarak dışa aktarabilir ya da uygulama içinden bisikletleri ve günlükleri silebilirsiniz.

## 3. İsteğe Bağlı Pro Hizmetleri
İsteğe bağlı TreadPsi Pro özelliklerini kullanmayı seçerseniz:
- **Google Play Faturalandırma:** Abonelikler ve ömür boyu kilit açma işlemleri doğrudan Google Play tarafından gerçekleştirilir. TreadPsi asla ödeme kartı numaralarını görmez veya saklamaz.
- **Yapay Zeka Lastik Yanağı ve Aktarma Tarayıcısı (Pro):** Seçilen fotoğraflar, yalnızca lastik ve aktarma özelliklerini aktif bisiklet profilinize çıkarmak amacıyla doğrudan Firebase AI Logic'e (`gemini-2.5-flash`) gönderilir.
- **İsteğe Bağlı Bulut Senkronizasyonu (Pro):** Ayarlar'da Google Credential Manager ile isteğe bağlı olarak oturum açarsanız, garaj profilleriniz ve wax günlükleriniz aktarım sırasında şifrelenir ve yalnızca kimliği doğrulanmış kullanıcı kimliğinize (`/users/{uid}/...`) göre kapsamlandırılmış, kiracı yalıtımlı bir Cloud Firestore veritabanında (`fleet-03-maani` / `tread-psi`) saklanır. İstediğiniz zaman oturumu kapatabilir veya senkronizasyonu durdurabilirsiniz.

## 4. Veri Silme ve Destek
İsteğe bağlı bulut senkronizasyonlu kayıtların silinmesini istemek veya herhangi bir gizlilik sorusu sormak için **maanindersinghsidhu@gmail.com** adresine e-posta gönderin veya Northfield Software LTD, 89 Queens Head Road, Birmingham, UK adresine yazın.
