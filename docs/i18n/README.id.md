# TreadPsi — Tekanan Ban Sepeda Offline, Matriks Gir &amp; Log Wax

**TreadPsi** (`com.northfield.treadpsi`) adalah instrumen telemetri balap sepeda presisi yang dibangun dengan Kotlin asli, Jetpack Compose, dan Material 3. Dirancang untuk pesepeda road, gravel, MTB, dan commuter yang menginginkan fisika tekanan ban yang akurat, tabel inch-gir/cadence yang tepat, serta pelacakan wax rantai hot-melt tanpa akun paksa, iklan, atau penguncian langganan pada alat inti.

## Kemampuan Utama

### Tingkat Gratis (100% Offline, Tanpa Iklan, Tanpa Masuk Akun Paksa)
- **Workbench Fisika Tekanan Ban**: Memodelkan pembagian berat depan/belakang, ekspansi casing lebar internal velg, geometri tapak kontak diameter roda (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), kekakuan casing, dan penjepitan keamanan hookless ETRTO `72.5 PSI / 5.0 Bar`.
- **Matriks Kecepatan Inch-Gir &amp; Cadence**: Tabel chainring/kaset `1x` dan `2x` interaktif yang menunjukkan rasio, inch-gir, rasio gain Sheldon Brown, kecepatan pada cadence, dan peringatan cross-chaining.
- **Odometer Wax Hot-Melt &amp; Jarak Tempuh Rantai**: Pencatatan jarak tempuh ride sekali ketuk dengan pengali keausan lingkungan (`Dry`, `Dusty`, `Wet`, `Mud`), pencatatan keausan chain checker, dan ekspor CSV yang aman untuk formula.
- **Widget Layar Beranda Jetpack Glance &amp; Pintasan Quick Ride**: Target PSI/Bar depan/belakang sepeda aktif langsung dan hitung mundur re-wax di layar beranda Anda.

### TreadPsi Pro (Google Play Billing v8)
- **Pemindai Dinding Ban &amp; Kaset AI** (`Gemini 2.5 Flash`): Impor foto dinding ban atau kaset melalui Pemilih Foto Android tanpa izin untuk mengisi otomatis lebar ETRTO, keamanan hookless, dan jumlah gigi gir.
- **Garasi Multi-Sepeda Tak Terbatas &amp; Rotasi Wax Rantai Ganda** (`Chain A` ↔ `Chain B`).
- **PDF Cheat-Sheet Top-Tube yang Dapat Dicetak**: Ekspor stiker telemetri tekanan permukaan &amp; rasio gir.
- **Sinkronisasi Cloud Multi-Perangkat Opsional**: Masuk Google yang diisolasi tenant &amp; cadangan garasi Cloud Firestore.

## Privasi &amp; Arsitektur
- **Tanpa Izin Sensitif**: Menggunakan Pemilih Foto Android tanpa izin.
- **Penyimpanan Lokal Offline-First**: Room SQLite + Jetpack DataStore.
- **13 Bahasa Didukung**: Inggris, Spanyol, Portugis (Brasil), Prancis, Jerman, Italia, Jepang, Korea, Cina Sederhana, Hindi, Indonesia, Turki, dan Arab (RTL).

## Lisensi &amp; Pengembang
Dilisensikan di bawah Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Lihat [PRIVACY_POLICY.id.md](PRIVACY_POLICY.id.md) untuk detail privasi lengkap.
