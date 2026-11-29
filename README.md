# SkyTune 🎵

<div align="justify">

**SkyTune** adalah aplikasi Android sosial berbagi musik bergaya retro pixel yang dibangun menggunakan **Kotlin** dan **Jetpack Compose**, dengan **iTunes Search API** sebagai sumber data lagu. Dilengkapi pemutar audio persisten, status mendengarkan (*Now Listening*), *mini player*, *Glance AppWidget*, serta dukungan pengaturan bahasa dan mode *light/dark*.

</div>

## 📝 Deskripsi Aplikasi

<div align="justify">

**SkyTune** dirancang sebagai ruang berbagi musik interaktif antar teman dengan nuansa visual retro pixel. Pengguna dapat masuk ke akun, memperbarui aktivitas musik yang sedang diputar (*Now Listening*), mengirimkan lagu ke teman, mendengarkan audio tanpa terputus saat berpindah layar, serta menyesuaikan tampilan antarmuka sesuai preferensi.

</div>

## 🎯 Tujuan

<div align="justify">

Aplikasi ini dikembangkan untuk memudahkan pengguna membagikan lagu dan menampilkan status musik yang sedang didengarkan, menjaga pemutaran audio tetap berjalan mulus saat berpindah halaman atau kembali ke layar daftar/pemutar melalui *mini player* persisten, serta menghadirkan pengalaman antarmuka Android modern lengkap dengan tema terang/gelap, pengaturan bahasa, dan widget layar beranda.

</div>

| Sasaran Tujuan | Penjelasan |
| :--- | :--- |
| **Berbagi Sosial** | Memperbarui status *Now Listening* dan mengirim lagu ke teman. |
| **Audio Berlanjut Lintas Halaman** | Menjaga lagu tetap diputar saat berpindah layar dan menampilkan *mini player* saat kembali. |
| **Personalisasi & Aksesibilitas** | Menyediakan pengaturan bahasa, mode *light/dark*, serta *Glance AppWidget*. |

## ✨ Fitur Utama

<div align="justify">

Setiap fitur utama pada **SkyTune** dirancang untuk mendukung interaksi sosial berbasis musik, pemutaran media yang stabil, serta penyesuaian tampilan aplikasi.

</div>

| Fitur Utama | Deskripsi Fungsi |
| :--- | :--- |
| **Halaman Masuk** | Tampilan login untuk masuk ke aplikasi. |
| **Berbagi Lagu & *Now Listening*** | Memperbarui status lagu yang sedang didengarkan dan berbagi lagu dengan teman. |
| **Pemutar Musik & *Mini Player*** | Audio tetap berlanjut saat berpindah halaman, dengan *mini player* di bawah layar saat kembali yang memuat info lagu, tombol putar/jeda, dan akses ke tampilan pemutar penuh/detail. |
| **Pengaturan Bahasa** | Mendukung pemilihan bahasa antarmuka (Indonesia / English). |
| **Mode *Light* & *Dark*** | Mendukung tampilan mode terang (*Light Mode*) dan mode gelap (*Dark Mode*) pada antarmuka aplikasi. |
| **Widget & Notifikasi** | Menyediakan *Glance AppWidget* di layar beranda serta notifikasi di dalam aplikasi. |

<img src="docs/SkyTune_Banner.png" alt="SkyTune banner" width="100%"/>

## 📱 Tampilan Aplikasi

| Layar | Fungsi |
|---|---|
| 🔍 **Cari** | Cari lagu lewat judul, artis, atau mood |
| ▶️ **Pemutar** | Dengar preview 30 detik sebelum mengirim |
| 📬 **Kotak Masuk** | Lagu yang dikirim teman dekat |
| 👥 **Teman** | Tambah teman, terima atau tolak undangan |
| 🙋 **Profil** | Statistik, kode undangan, bahasa, dan mode gelap |

## 🛠️ Teknologi

<div align="justify">

Proyek ini dibangun memakai ekosistem pengembangan Android modern berbasis Kotlin dan Gradle Kotlin DSL agar struktur kode modular, responsif, dan mudah dipelihara.

</div>

| Kategori | Teknologi / Library |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin |
| **UI & Navigasi** | Jetpack Compose, Material 3 |
| **Jaringan** | Retrofit, kotlinx-serialization |
| **Audio & Media** | AndroidX Media3, Coil Compose |
| ***State* & Penyimpanan** | DataStore Preferences |
| **Widget** | Glance AppWidget (`glance-appwidget` & `glance-material3`) |
| **Build System** | Gradle Kotlin DSL (`build.gradle.kts`) & Version Catalog (`gradle/libs.versions.toml`) |

## 🌐 API Eksternal

<div align="justify">

**SkyTune** menggunakan **iTunes Search API** sebagai sumber pencarian katalog musik, metadata lagu/artis, sampul album, serta *preview* audio untuk mendukung fitur pencarian, berbagi lagu, dan pemutar musik di aplikasi. API ini gratis dan tidak memerlukan API key.

</div>

| Layanan / API | Fungsi dalam Aplikasi |
| :--- | :--- |
| **iTunes Search API** | Menyediakan data pencarian lagu, informasi judul/artis, sampul album, dan *preview* audio untuk pemutaran serta berbagi lagu. |

## 🌍 Pengaturan Bahasa & Mode Light / Dark

<div align="justify">

Pengguna dapat menyesuaikan bahasa antarmuka aplikasi melalui menu pengaturan (resource bahasa `res/values` untuk English dan `res/values-in` untuk Indonesia) agar label dan navigasi tampil sesuai bahasa pilihan. Selain itu, aplikasi mendukung peralihan antara **Mode *Light*** dan **Mode *Dark*** agar kenyamanan visual tetap terjaga pada kondisi terang maupun gelap.

</div>

| Pengaturan | Opsi yang Didukung | Tujuan Penggunaan |
| :--- | :--- | :--- |
| **Bahasa** | Indonesia / English | Menyesuaikan teks antarmuka dengan preferensi bahasa pengguna. |
| **Mode Tampilan** | *Light Mode* & *Dark Mode* | Menjaga kenyamanan mata saat digunakan di berbagai pencahayaan. |

## 🚀 Cara Instalasi & Menjalankan

<div align="justify">

Ikuti langkah-langkah berikut untuk menyinkronkan dependensi Gradle dan menjalankan **SkyTune** pada emulator maupun perangkat Android fisik.

</div>

| Tahap | Langkah Instalasi |
| :--- | :--- |
| **1. Buka Proyek** | Buka folder proyek **SkyTune** di **Android Studio**, lalu klik **Trust Project** jika muncul konfirmasi keamanan. |
| **2. Sinkronisasi Gradle** | Periksa `gradle/libs.versions.toml` dan `app/build.gradle.kts`, lalu klik **Sync Project with Gradle Files**. |
| **3. Jalankan Aplikasi** | Hubungkan HP Android dengan **USB debugging** aktif (dan izinkan *Allow USB debugging* di layar HP) atau nyalakan emulator, lalu klik **Run** (`Shift + F10`) di Android Studio. Pastikan perangkat terhubung ke internet untuk pencarian lagu. |

## 📌 Catatan

<div align="justify">

Setiap perubahan kode atau konfigurasi pada proyek **SkyTune** perlu di-*build* dan di-*install* ulang ke perangkat Android atau emulator agar pembaruan fitur dan tampilan terlihat pada aplikasi. Periksa pesan *error* atau *Logcat* apabila terjadi kendala sinkronisasi Gradle maupun *runtime* saat pengujian.

</div>

| Aspek | Catatan Penting |
| :--- | :--- |
| **Pembaruan Aplikasi di Perangkat** | Perubahan file proyek tidak langsung masuk ke HP/emulator; jalankan **Run** ulang dari Android Studio untuk meng-*install* versi terbaru. |
| **Data Teman** | Data teman dan lagu yang dikirim saat ini masih disimpan di perangkat. Sinkronisasi antar perangkat memerlukan layanan *backend* yang direncanakan untuk tahap berikutnya. |
| **Debugging & Troubleshooting** | Jika *build* gagal atau aplikasi keluar sendiri saat dijalankan, cek tab **Build** dan **Logcat** di Android Studio untuk melihat detail pesan *error*-nya. |
