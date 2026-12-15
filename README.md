# PaketAsrama (Kotlin + Jetpack Compose + Room)

Aplikasi Android offline untuk mencatat paket masuk asrama.

## Cara menjalankan
1. Buka folder `PaketAsrama` di Android Studio (Ladybug / 2024.2 atau lebih baru).
2. Tunggu Gradle Sync selesai (butuh internet pertama kali, JDK 17 bawaan Android Studio).
3. Pilih emulator/perangkat (Android 7.0+), lalu Run.
4. Buka tab Pengaturan > "Tambah Data Contoh" untuk mengisi data demo.
5. Build APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

## Struktur (sesuai ERD & PRD)
- data/       : Entity (couriers 1-N packages), DAO, AppDatabase (Room), Repository
- domain/     : status turunan (Belum Diambil / Sudah Diambil / Menumpuk > 3 hari)
- viewmodel/  : PackageViewModel (StateFlow, validasi, search + filter satu state)
- ui/         : theme (light/dark), components, screens (6 layar), navigation (bottom nav)
