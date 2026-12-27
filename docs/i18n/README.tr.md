# TreadPsi — Çevrimdışı Bisiklet Lastik Basıncı, Dişli Matrisi ve Wax Günlüğü

**TreadPsi** (`com.northfield.treadpsi`), saf Kotlin, Jetpack Compose ve Material 3 ile geliştirilmiş hassas bir bisiklet telemetri aracıdır. Temel araçlarda zorunlu hesaplar, reklamlar veya abonelik kilidi olmaksızın doğru lastik basınç fiziği, kesin dişli inçi/kadans tabloları ve sıcak wax takibi isteyen yol, gravel, MTB ve şehir bisikletçileri için tasarlanmıştır.

## Temel Özellikler

### Ücretsiz Sürüm (%100 Çevrimdışı, Sıfır Reklam, Sıfır Zorunlu Oturum Açma)
- **Lastik Basınç Fiziği Tezgahı**: Ön/arka ağırlık dağılımını, jant iç genişliği karkas genleşmesini, tekerlek çapı temas yaması geometrisini (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), karkas sertliğini ve ETRTO hookless `72.5 PSI / 5.0 Bar` güvenlik sınırlandırmasını modeller.
- **Dişli ve Kadans Hız Matrisi**: Oran, dişli inçi, Sheldon Brown kazanç oranı, kadansta hız ve çapraz zincir uyarılarını gösteren interaktif `1x` ve `2x` ayna kol/ruble tabloları.
- **Sıcak Wax ve Zincir Kilometre Sayacı**: Çevresel aşınma çarpanları (`Dry`, `Dusty`, `Wet`, `Mud`), zincir aşınma ölçer kaydı ve formül güvenli CSV dışa aktarımı ile tek dokunuşla sürüş mesafe günlüğü.
- **Jetpack Glance Ana Ekran Bileşeni & Hızlı Sürüş Kısayolu**: Doğrudan ana ekranınızda canlı aktif bisiklet ön/arka hedef PSI/Bar ve yeniden wax geri sayımı.

### TreadPsi Pro (Google Play Billing v8)
- **Yapay Zeka Lastik Yanağı ve Ruble Tarayıcı** (`Gemini 2.5 Flash`): ETRTO genişliklerini, hookless güvenliğini ve dişli sayılarını otomatik doldurmak için sıfır izinli Android Fotoğraf Seçicisi aracılığıyla bir lastik yanağı veya ruble fotoğrafı içe aktarın.
- **Sınırsız Çoklu Bisiklet Garajı ve Çift Zincir Wax Rotasyonu** (`Chain A` ↔ `Chain B`).
- **Yazdırılabilir Üst Boru Kopya Kağıdı PDF'i**: Zemin basıncı ve dişli oranı telemetri etiketlerini dışa aktarın.
- **İsteğe Bağlı Çoklu Cihaz Bulut Senkronizasyonu**: Kiracı yalıtımlı Google ile Oturum Açma ve Cloud Firestore garaj yedeği.

## Gizlilik ve Mimari
- **Sıfır Hassas İzin**: Sıfır izinli Android Fotoğraf Seçicisi kullanır.
- **Çevrimdışı Öncelikli Yerel Depolama**: Room SQLite + Jetpack DataStore.
- **13 Desteklenen Dil**: İngilizce, İspanyolca, Portekizce (Brezilya), Fransızca, Almanca, İtalyanca, Japonca, Korece, Basitleştirilmiş Çince, Hintçe, Endonezyaca, Türkçe ve Arapça (RTL).

## Lisans ve Geliştirici
Apache-2.0 altında lisanslanmıştır — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Tam gizlilik ayrıntıları için [PRIVACY_POLICY.tr.md](PRIVACY_POLICY.tr.md) dosyasına bakın.
