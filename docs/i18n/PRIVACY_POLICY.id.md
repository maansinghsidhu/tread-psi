# Kebijakan Privasi — TreadPsi

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, United Kingdom  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**ID Paket:** `com.northfield.treadpsi`

## 1. Janji Privasi Offline-First Utama
TreadPsi direkayasa untuk bekerja 100% offline untuk kalkulator tekanan ban, matriks cadence inch-gir, dan odometer wax rantai hot-melt.
- **Tanpa Iklan &amp; Tanpa SDK Analitik Pihak Ketiga:** TreadPsi tidak berisi SDK periklanan, pelacak perilaku, atau suar telemetri.
- **Tanpa Izin Runtime Sensitif:** TreadPsi tidak meminta izin lokasi, kontak, mikrofon, kamera, atau penyimpanan luas. Saat mengimpor foto untuk Pemindai Dinding Ban AI Pro opsional, TreadPsi menggunakan Pemilih Foto Android tanpa izin sehingga Anda hanya memberikan akses ke satu gambar yang Anda pilih.

## 2. Data yang Disimpan Secara Lokal di Perangkat Anda
Profil sepeda Anda, berat pengendara/sepeda, geometri velg dan ban, gigi drivetrain, log wax rantai, dan preferensi disimpan secara lokal dalam database Room SQLite pada perangkat dan Jetpack DataStore. Anda dapat mengekspor data sebagai cadangan CSV atau JSON atau menghapus sepeda dan log kapan saja di dalam aplikasi.

## 3. Layanan Pro Opsional
Jika Anda memilih untuk menggunakan fitur TreadPsi Pro opsional:
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses langsung oleh Google Play. TreadPsi tidak pernah melihat atau menyimpan nomor kartu pembayaran.
- **Pemindai Dinding Ban &amp; Drivetrain AI (Pro):** Foto yang dipilih dikirim langsung ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak spesifikasi ban dan drivetrain ke dalam profil sepeda aktif Anda.
- **Sinkronisasi Cloud Opsional (Pro):** Jika Anda memilih untuk masuk dengan Google Credential Manager di Pengaturan, profil garasi dan log wax Anda dienkripsi saat transit dan disimpan dalam database Cloud Firestore yang diisolasi tenant (`fleet-03-maani` / `tread-psi`) yang dicakup secara eksklusif untuk ID pengguna yang diautentikasi (`/users/{uid}/...`). Anda dapat keluar atau berhenti menyinkronkan kapan saja.

## 4. Penghapusan Data &amp; Dukungan
Untuk meminta penghapusan catatan yang disinkronkan cloud opsional atau mengajukan pertanyaan privasi apa pun, hubungi **maanindersinghsidhu@gmail.com** atau tulis ke Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
