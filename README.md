# SkyTune 🎵

<div align="justify">

**SkyTune** adalah aplikasi Android sosial berbagi musik bergaya retro pixel yang dibangun menggunakan **Kotlin**, **Jetpack Compose**, dan **Firebase**, dilengkapi pemutar audio persisten, status mendengarkan (*Now Listening*), *mini player*, *Glance AppWidget*, serta dukungan pengaturan bahasa dan mode *light/dark*.

</div>

## 📝 Deskripsi Aplikasi

<div align="justify">

**SkyTune** dirancang sebagai ruang berbagi musik interaktif antar teman dengan nuansa visual retro pixel. Pengguna dapat masuk atau mendaftar akun, memperbarui aktivitas musik yang sedang diputar (*Now Listening*), mengirimkan lagu ke teman, mendengarkan audio tanpa terputus saat berpindah layar, serta menyesuaikan tampilan antarmuka sesuai preferensi.

</div>

## 🎯 Tujuan

<div align="justify">

Aplikasi ini dikembangkan untuk memudahkan pengguna membagikan lagu dan menampilkan status musik yang sedang didengarkan secara *real-time*, menjaga pemutaran audio tetap berjalan mulus saat berpindah halaman atau kembali ke layar daftar/pemutar melalui *mini player* persisten, serta menghadirkan pengalaman antarmuka Android modern lengkap dengan tema terang/gelap, pengaturan bahasa, layanan *backend*, dan widget layar beranda.

</div>

| Sasaran Tujuan | Penjelasan |
| :--- | :--- |
| **Berbagi Sosial Real-Time** | Memperbarui status *Now Listening* dan mengirim lagu ke teman secara langsung. |
| **Audio Berlanjut Lintas Halaman** | Menjaga lagu tetap diputar saat berpindah layar dan menampilkan *mini player* saat kembali. |
| **Personalisasi & Aksesibilitas** | Menyediakan pengaturan bahasa, mode *light/dark*, serta *Glance AppWidget*. |

## ✨ Fitur Utama

<div align="justify">

Setiap fitur utama pada **SkyTune** dirancang untuk mendukung alur autentikasi, interaksi sosial berbasis musik, pemutaran media yang stabil, serta penyesuaian tampilan aplikasi.

</div>

| Fitur Utama | Deskripsi Fungsi |
| :--- | :--- |
| **Autentikasi Pengguna** | Masuk dan mendaftar akun memakai Email/Password atau Google Sign-In melalui Firebase Authentication dan Credential Manager. |
| **Berbagi Lagu & *Now Listening*** | Memperbarui status lagu yang sedang didengarkan dan berbagi lagu dengan teman secara *real-time*. |
| **Pemutar Musik & *Mini Player*** | Audio tetap berlanjut saat berpindah halaman, dengan *mini player* di bawah layar saat kembali yang memuat info lagu, tombol putar/jeda, dan akses ke tampilan pemutar penuh/detail. |
| **Pengaturan Bahasa** | Mendukung pemilihan atau penyesuaian bahasa antarmuka aplikasi sesuai kebutuhan pengguna. |
| **Mode *Light* & *Dark*** | Mendukung tampilan mode terang (*Light Mode*) dan mode gelap (*Dark Mode*) pada antarmuka aplikasi. |
| **Widget & Notifikasi** | Menyediakan *Glance AppWidget* di layar beranda serta dukungan notifikasi dan analitik aplikasi. |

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
| **UI & Navigasi** | Jetpack Compose, Material 3, Navigation Compose |
| **Audio & Media** | AndroidX Media3 ExoPlayer, Media3 UI, Coil Compose |
| **Autentikasi & *State*** | Credential Manager, Google ID, DataStore Preferences |
| **Widget** | Glance AppWidget (`glance-appwidget` & `glance-material3`) |
| **Build System** | Gradle Kotlin DSL (`build.gradle.kts`) & Version Catalog (`gradle/libs.versions.toml`) |

## 🌐 API & Layanan Eksternal

<div align="justify">

Selain layanan Firebase dan Google Identity untuk autentikasi, basis data *real-time*, notifikasi, dan analitik, **SkyTune** menggunakan **iTunes Search API** sebagai sumber pencarian katalog musik, metadata lagu/artis, sampul album, serta *preview* audio untuk mendukung fitur *Now Listening*, berbagi lagu, dan pemutar musik di aplikasi.

</div>

| Layanan / API | Fungsi dalam Aplikasi |
| :--- | :--- |
| **iTunes Search API** | Menyediakan data pencarian lagu, informasi judul/artis, sampul album, dan *preview* audio untuk pemutaran serta berbagi lagu. |
| **Firebase Authentication** | Mengelola pendaftaran akun, *login* Email/Password, dan *sign-in* akun Google. |
| **Firebase Realtime Database (`asia-southeast1`)** | Menyimpan dan menyinkronkan data pengguna, teman, serta status *Now Listening* secara *real-time*. |
| **Firebase Cloud Messaging (FCM)** | Mendukung pengiriman dan penerimaan notifikasi ke perangkat. |
| **Firebase Analytics** | Mencatat aktivitas penggunaan fitur aplikasi. |
| **Google Identity / Credential Manager API** | Menangani alur autentikasi akun Google di perangkat Android. |

## 🌍 Pengaturan Bahasa & Mode Light / Dark

<div align="justify">

Pengguna dapat menyesuaikan bahasa antarmuka aplikasi melalui menu pengaturan atau konfigurasi *resource* bahasa (`res/values` serta *qualifier* bahasa seperti `res/values-in` / `res/values-en` jika diterapkan) agar label dan navigasi tampil sesuai bahasa pilihan. Selain itu, aplikasi mendukung peralihan antara **Mode *Light*** dan **Mode *Dark*** melalui pengaturan tema atau *theme/resource qualifier* (`values` dan `values-night`) agar kenyamanan visual tetap terjaga pada kondisi terang maupun gelap.

</div>

| Pengaturan | Opsi yang Didukung | Tujuan Penggunaan |
| :--- | :--- | :--- |
| **Bahasa** | Bahasa pilihan pengguna / *resource* bahasa proyek | Menyesuaikan teks antarmuka dengan preferensi bahasa pengguna. |
| **Mode Tampilan** | *Light Mode* & *Dark Mode* | Menjaga kenyamanan mata saat digunakan di berbagai pencahayaan. |

## 🚀 Cara Instalasi & Menjalankan

<div align="justify">

Ikuti langkah-langkah berikut untuk menyiapkan konfigurasi proyek, menyinkronkan dependensi Gradle, dan menjalankan **SkyTune** pada emulator maupun perangkat Android fisik.

</div>

| Tahap | Langkah Instalasi |
| :--- | :--- |
| **1. Buka Proyek** | Buka folder proyek **SkyTune** di **Android Studio**, lalu klik **Trust Project** jika muncul konfirmasi keamanan. |
| **2. Pasang `google-services.json`** | Tempatkan file `google-services.json` dari Firebase Console untuk paket `com.rasti.skytune` ke dalam folder `app/`. |
| **3. Aktifkan Layanan Firebase** | Aktifkan metode **Email/Password** dan/atau **Google** di **Authentication > Sign-in method** (tambahkan SHA-1 *debug* bila memakai Google Sign-In), pastikan **Realtime Database** region `asia-southeast1` aktif dan *rules* JSON valid sudah di-*publish*, serta aktifkan **Messaging** bila menggunakan FCM. |
| **4. Sinkronisasi Gradle** | Periksa `gradle/libs.versions.toml` dan `app/build.gradle.kts` (gunakan modul utama `firebase-auth` dan `firebase-messaging` di bawah `firebase-bom`), lalu klik **Sync Project with Gradle Files**. |
| **5. Jalankan Aplikasi** | Hubungkan HP Android dengan **USB debugging** aktif (dan izinkan *Allow USB debugging* di layar HP) atau nyalakan emulator, lalu klik **Run** (`Shift + F10`) di Android Studio. |

## 📌 Catatan

<div align="justify">

Setiap perubahan kode atau konfigurasi pada proyek **SkyTune** perlu di-*build* dan di-*install* ulang ke perangkat Android atau emulator agar pembaruan fitur, tampilan, maupun integrasi layanan terlihat pada aplikasi. Pastikan aturan keamanan Realtime Database disesuaikan sebelum aplikasi digunakan untuk produksi, serta periksa pesan *error* atau *Logcat* apabila terjadi kendala autentikasi, sinkronisasi Gradle, maupun *runtime* saat pengujian.

</div>

| Aspek | Catatan Penting |
| :--- | :--- |
| **Pembaruan Aplikasi di Perangkat** | Perubahan file proyek tidak langsung masuk ke HP/emulator; jalankan **Run** ulang dari Android Studio untuk meng-*install* versi terbaru. |
| **Aturan Keamanan Database** | Aturan *read/write* berbasis batas waktu (`now < ...`) cocok untuk pengujian sementara dan sebaiknya diperketat sesuai kebutuhan autentikasi saat tahap produksi. |
| **Autentikasi & Konfigurasi Firebase** | Pastikan file `google-services.json` berada di folder `app/`, provider login sudah diaktifkan di Firebase Console, dan akun sudah terdaftar sebelum melakukan *sign in*. |
| **Debugging & Troubleshooting** | Jika *build* gagal atau aplikasi keluar sendiri saat dijalankan, cek tab **Build** dan **Logcat** di Android Studio untuk melihat detail pesan *error*-nya. |
