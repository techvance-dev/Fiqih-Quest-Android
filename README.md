# Fiqih Quest

**Aplikasi pembelajaran Fiqih berbasis Android untuk siswa Madrasah Tsanawiyah (MTs) kelas VII–IX.**

Fiqih Quest dirancang sebagai aplikasi belajar mandiri dengan pendekatan **offline-first**. Siswa dapat menelusuri materi, mengerjakan latihan, mencoba simulasi, serta melihat perkembangan belajar tanpa perlu membuat akun daring.

> **Status proyek — v0.1.0 / tahap pengembangan awal.** Source code Android dan struktur konten sudah tersedia. Konten Fiqih masih berupa draf dan placeholder, sehingga belum boleh dianggap sebagai materi final atau digunakan sebagai rujukan pembelajaran sebelum diperiksa dan disetujui guru Fiqih.

---

## Daftar isi

- [Gambaran aplikasi](#gambaran-aplikasi)
- [Preview tampilan](#preview-tampilan)
- [Fitur yang tersedia di source code](#fitur-yang-tersedia-di-source-code)
- [Teknologi](#teknologi)
- [Arsitektur penyimpanan data](#arsitektur-penyimpanan-data)
- [Struktur project](#struktur-project)
- [Menjalankan project](#menjalankan-project)
- [Status konten pembelajaran](#status-konten-pembelajaran)
- [Pengembangan selanjutnya](#pengembangan-selanjutnya)
- [Keamanan dan privasi](#keamanan-dan-privasi)
- [Pengembang dan lisensi](#pengembang-dan-lisensi)

## Gambaran aplikasi

Fiqih Quest adalah proyek pengembangan aplikasi Android mandiri untuk membantu siswa MTs kelas VII, VIII, dan IX mempelajari materi Fiqih secara bertahap. Aplikasi menggunakan penyimpanan lokal agar fungsi inti dapat digunakan tanpa koneksi internet.

**Sasaran pengguna:** siswa MTs kelas VII–IX  
**Platform:** Android  
**Paket aplikasi:** `com.fiqihquest.app`  
**Versi saat ini:** `0.1.0`

## Preview tampilan

Gambar berikut merupakan preview visual yang disertakan dalam repository. Gambar preview tidak dengan sendirinya membuktikan bahwa seluruh alur atau fitur pada layar telah selesai diimplementasikan dan diuji pada perangkat.

<table>
  <tr>
    <td align="center" width="50%">
      <strong>Onboarding</strong><br>
      <img src="docs/screenshots/01%20-%20Onboarding.jpeg" alt="Preview onboarding Fiqih Quest" width="230">
    </td>
    <td align="center" width="50%">
      <strong>Dashboard — Light Mode</strong><br>
      <img src="docs/screenshots/02%20-%20Dashboard%20Light%20Mode.jpeg" alt="Preview dashboard light mode Fiqih Quest" width="230">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Dashboard — Dark Mode</strong><br>
      <img src="docs/screenshots/03%20-%20Dashboard%20Dark%20Mode.jpeg" alt="Preview dashboard dark mode Fiqih Quest" width="230">
    </td>
    <td align="center">
      <strong>Progres belajar</strong><br>
      <img src="docs/screenshots/04%20-%20Progress.jpeg" alt="Preview progres belajar Fiqih Quest" width="230">
    </td>
  </tr>
</table>

**Arsip konsep tambahan:** [Preview Ranking](docs/screenshots/05%20-%20Ranking.jpeg). Tampilan ranking disimpan sebagai arsip visual dan **bukan bagian dari ruang lingkup MVP saat ini**.

## Fitur yang tersedia di source code

- Onboarding dan profil siswa yang disimpan secara lokal.
- Pemilihan kelas VII, VIII, dan IX serta penelusuran semester dan bab.
- Pemanggilan konten pembelajaran dari file JSON lokal.
- Latihan pilihan ganda dengan pemeriksaan jawaban dan pembahasan.
- Simulasi interaktif untuk menyusun urutan langkah praktik wudu.
- Ringkasan progres, XP, level, streak, dan badge pencapaian.
- Pengaturan tema Light dan Dark.
- Reset profil dan progres lokal melalui pengaturan aplikasi.

Kelengkapan materi, jumlah soal, dan kesiapan tiap fitur masih berkembang. Aplikasi ini belum menyediakan akun daring, sinkronisasi cloud, atau leaderboard pada MVP.

## Teknologi

| Area | Teknologi |
|---|---|
| Platform | Android |
| Bahasa pemrograman | Kotlin |
| Antarmuka | Android View System, AndroidX Fragments, Material Components |
| Database lokal | Room / SQLite |
| Konten pembelajaran | JSON lokal |
| Preferensi | Android SharedPreferences |
| Build system | Gradle Wrapper |
| Android Gradle Plugin | 8.5.0 |
| Kotlin | 1.9.24 |
| Minimum SDK terkonfigurasi | API 23 — Android 6.0 |
| Compile SDK / Target SDK | API 34 / API 34 |
| Java / Kotlin JVM target | 17 |

## Arsitektur penyimpanan data

Fiqih Quest memisahkan konten pembelajaran statis dari data aktivitas siswa.

- **JSON lokal** menyimpan struktur kelas, semester, bab, unit, soal, opsi jawaban, pembahasan, dan data simulasi.
- **Room / SQLite** menyimpan progres unit, percobaan latihan, jawaban, aktivitas harian, dan pencapaian.
- **SharedPreferences** menyimpan preferensi ringan seperti nama profil, kelas yang dipilih, tema, target harian, dan unit terakhir.

ID konten dari JSON digunakan sebagai referensi berbentuk string dalam data progres. Konten pembelajaran tidak disimpan sebagai tabel Room.

## Struktur project

Repository ini menggunakan satu modul aplikasi Android pada direktori root.

```text
Fiqih-Quest-Android/
├── gradle/
│   └── wrapper/                  # Gradle Wrapper
├── docs/
│   └── screenshots/              # Preview tampilan aplikasi
├── src/main/
│   ├── assets/
│   │   └── content.json           # Struktur dan konten Fiqih lokal
│   ├── java/com/fiqihquest/app/
│   │   ├── data/                  # Content loader, Room, preferensi, aturan
│   │   ├── ui/                    # Activity, Fragment, dan komponen UI
│   │   ├── FiqihApp.kt
│   │   └── MainActivity.kt
│   └── res/                       # Ikon, warna, dan tema Android
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── proguard-rules.pro
```

## Menjalankan project

### Persyaratan

- Android Studio yang mendukung Android Gradle Plugin 8.5.0.
- JDK 17.
- Android SDK 34.
- Koneksi internet pada proses pertama untuk mengunduh Gradle dan dependensi.

### Clone repository

```bash
git clone https://github.com/techvance-dev/Fiqih-Quest-Android.git
cd Fiqih-Quest-Android
```

Buka **folder root `Fiqih-Quest-Android`** melalui Android Studio, lalu tunggu Gradle Sync selesai. Folder root tersebut adalah lokasi file `settings.gradle.kts` dan `build.gradle.kts`.

### Build APK debug

Jalankan dari folder root project:

**Windows PowerShell**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux**

```bash
./gradlew assembleDebug
```

Apabila build berhasil, APK debug tersedia di:

```text
build/outputs/apk/debug/
```

Build belum dianggap berhasil sebelum proses Gradle selesai tanpa error. APK debug bukan rilis produksi.

## Status konten pembelajaran

File konten utama berada di `src/main/assets/content.json`. Struktur data saat ini mencakup:

| Kelas | Jumlah bab | Jumlah unit |
|---|---:|---:|
| VII | 9 | 31 |
| VIII | 7 | 25 |
| IX | 8 | 23 |
| **Total** | **24** | **79** |

**Penting:** angka tersebut menunjukkan struktur bab dan unit, bukan jumlah materi yang sudah selesai. Pada snapshot repository ini, sebagian besar isi unit masih berupa placeholder, ringkasan unit belum diisi, terdapat lima soal contoh, dan satu simulasi wudu. Status konten ditandai sebagai draf.

Sebelum aplikasi digunakan untuk pembelajaran, setiap ringkasan materi, istilah, hukum Fiqih, pertanyaan, kunci jawaban, pembahasan, dan sumber rujukan harus diperiksa serta disetujui guru Fiqih. Jangan mengubah status konten menjadi `approved` sebelum validasi benar-benar dilakukan.

Materi perlu ditulis sebagai ringkasan orisinal dengan mencantumkan sumber rujukan. Hindari menyalin isi buku atau bahan ajar berhak cipta secara utuh.

## Pengembangan selanjutnya

Prioritas pengembangan yang disarankan:

1. Melengkapi materi, ringkasan, dan latihan pada bab prioritas.
2. Meminta guru Fiqih meninjau isi materi dan kunci jawaban.
3. Menguji alur belajar, kuis, simulasi, penyimpanan progres, dan reset data.
4. Menguji kompatibilitas pada perangkat Android dengan spesifikasi rendah.
5. Menyiapkan APK rilis setelah pengujian dan validasi selesai.

## Keamanan dan privasi

- Data profil dan progres disimpan secara lokal di perangkat.
- Jangan memasukkan data pribadi siswa ke screenshot atau contoh data repository.
- Jangan commit `local.properties`, folder `.gradle/`, folder `build/`, APK/AAB, keystore, atau kredensial.
- Simpan keystore rilis dan kata sandinya secara privat serta buat cadangan yang aman.

## Pengembang dan lisensi

**Pengembang:** Muhammad Haidar Akhsa Dinaka  
**Peran:** Pengembang tunggal  
**Bidang:** Teknik Informatika

Fiqih Quest merupakan proyek pengembangan mandiri, bukan aplikasi resmi Universitas Muria Kudus atau program resmi madrasah.

Repository ini saat ini **belum menyertakan file LICENSE**. Dengan demikian, jangan menganggap kode atau kontennya telah diberikan dengan lisensi open-source tertentu. Ketentuan penggunaan dan distribusi perlu ditetapkan oleh pemilik repository.
