# Fiqih Quest

**Aplikasi pembelajaran Fiqih offline untuk siswa Madrasah Tsanawiyah (MTs) kelas VII–IX.**

Fiqih Quest adalah proyek pengembangan aplikasi Android yang bertujuan membantu siswa mempelajari materi Fiqih secara mandiri melalui materi bertahap, latihan, evaluasi, simulasi, dan pencatatan progres belajar. Aplikasi dirancang dengan pendekatan **offline-first** agar fitur inti dapat digunakan tanpa koneksi internet.

> **Status proyek:** versi 0.1.0. Struktur konten telah disiapkan untuk 24 bab dan 79 unit. Konten pembelajaran masih berstatus draf dan harus ditinjau serta disetujui guru Fiqih sebelum digunakan sebagai materi final.

## Fitur aplikasi

- Onboarding dan profil siswa lokal.
- Pemilihan kelas VII, VIII, dan IX serta navigasi semester dan bab.
- Materi pembelajaran berbasis unit.
- Latihan/kuis dengan hasil dan pembahasan.
- Simulasi pembelajaran.
- Ringkasan progres, XP, level, streak, dan pencapaian.
- Pengaturan tema Light dan Dark.
- Penyimpanan data siswa secara lokal.

Fitur dan kelengkapan materi dapat berubah selama pengembangan. Jangan menganggap seluruh 79 unit sudah berisi materi final: pada snapshot ini lima soal contoh tersedia dan satu simulasi tercantum dalam data konten.

## Teknologi

| Area | Teknologi |
|---|---|
| Platform | Android |
| Bahasa | Kotlin |
| UI | Android View System dan AndroidX Fragments (UI dibangun melalui kode Kotlin) |
| Penyimpanan progres | Room / SQLite |
| Konten belajar | JSON lokal di `src/main/assets/content.json` |
| Preferensi sederhana | Android SharedPreferences |
| Build | Gradle Wrapper |
| Minimum SDK yang dikonfigurasi | API 23 (Android 6.0) |
| Compile / Target SDK | API 34 / API 34 |
| Java target | Java 17 |

## Arsitektur penyimpanan

Fiqih Quest memisahkan konten pembelajaran dari data siswa:

- **JSON lokal** menyimpan struktur kelas, semester, bab, unit, soal, opsi jawaban, pembahasan, dan simulasi.
- **Room / SQLite** menyimpan progres unit, percobaan, jawaban per soal, aktivitas harian, dan pencapaian.
- **SharedPreferences** menyimpan preferensi ringan seperti nama/profil lokal, kelas pilihan, tema, target harian, dan unit terakhir.

ID konten dari JSON disimpan sebagai string pada catatan progres/percobaan. Konten JSON tidak dimodelkan sebagai tabel Room.

## Struktur project

```text
FiqihQuest/
├── gradle/                       # Gradle Wrapper
├── src/main/
│   ├── assets/content.json       # Konten pembelajaran lokal
│   ├── java/com/fiqihquest/app/
│   │   ├── data/                 # Content loader, Room, preferensi, aturan, store
│   │   ├── ui/                   # Fragment dan komponen antarmuka
│   │   ├── FiqihApp.kt
│   │   └── MainActivity.kt
│   └── res/                      # Resource Android, tema, ikon
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── gradlew.bat
```

## Menjalankan project

1. Clone repository:

   ```bash
   git clone https://github.com/techvance-dev/Fiqih-Quest-Android.git
   ```

2. Buka folder project `FiqihQuest` melalui Android Studio.
3. Pastikan Android SDK 34 dan JDK 17 tersedia.
4. Lakukan Gradle Sync. Koneksi internet diperlukan saat pertama kali mengunduh Gradle dan dependensi.
5. Jalankan aplikasi pada emulator atau perangkat Android yang sesuai.

Build melalui terminal:

```bash
# Windows
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

APK debug akan dihasilkan pada `build/outputs/apk/debug/` setelah build berhasil.

## Konten dan validasi

Konten dalam `src/main/assets/content.json` adalah data draf untuk pengembangan. Ringkasan materi, pertanyaan, kunci jawaban, pembahasan, istilah, dan kesesuaian dengan buku/LKS sekolah harus diverifikasi guru Fiqih. Jangan gunakan label konten `approved` sebelum proses peninjauan benar-benar dilakukan.

Konten harus ditulis sebagai ringkasan orisinal dengan mencantumkan sumber rujukannya; jangan menyalin isi buku berhak cipta secara utuh.

## Keamanan repository

Jangan commit file `local.properties`, folder `.gradle/`, folder `build/`, APK/AAB hasil build, keystore, atau informasi rahasia. Keystore untuk rilis harus disimpan secara privat dan dicadangkan dengan aman.

## Kontributor

**Muhammad Haidar Akhsa Dinaka**  
Pengembang tunggal · Teknik Informatika

## Catatan

Fiqih Quest merupakan proyek pengembangan mandiri. Proyek ini bukan aplikasi resmi Universitas Muria Kudus maupun program resmi madrasah. Penggunaan untuk pembelajaran memerlukan peninjauan dan persetujuan guru Fiqih.
