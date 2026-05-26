## Product Requirements Document (PRD) - CMusicVibes (Android Native)
1. Ringkasan Eksekutif
CMusicVibes adalah aplikasi music streaming Android pihak ketiga yang dirancang untuk memberikan pengalaman mendengarkan musik tanpa gangguan dengan antarmuka yang modern, dinamis, dan intuitif (mengambil inspirasi dari Metrolist). Mengingat keterbatasan menjalankan library Python secara langsung di sistem operasi Android, proyek ini menggunakan arsitektur terpisah (decoupled): sebuah REST API Backend berbasis Python yang mengelola data dari ekosistem YouTube Music, dan aplikasi klien Android native yang menyajikan UI serta menangani pemutaran audio.

2. Tujuan Produk

Menyediakan pengalaman music streaming di perangkat Android yang mulus, termasuk pemutaran di latar belakang (background playback) yang persisten.

Menyajikan antarmuka pengguna yang bersih dan responsif menggunakan komponen UI Android modern.

Menjembatani kapabilitas data dari ytmusicapi (seperti lirik, metadata, dan playlist) ke dalam ekosistem aplikasi Android yang ringan dan hemat daya.

3. Ruang Lingkup & Fitur Utama

Arsitektur Client-Server: * Klien Android tidak langsung memanggil ytmusicapi. Klien hanya bertugas mengkonsumsi REST API yang disediakan oleh Backend buatan sendiri.

Pemutar Musik (Background & Foreground):

Pemutaran audio harus menggunakan AndroidX Media3 (ExoPlayer) yang dibungkus dalam MediaSession dan Foreground Service.

Memunculkan notifikasi kontrol media persisten di lock screen dan status bar.

Penanganan Audio Focus: Otomatis menjeda (pause) saat ada panggilan telepon masuk, atau mengecilkan volume (ducking) saat ada notifikasi pesan.

Eksplorasi & Navigasi:

Pencarian artis, lagu, dan album.

Persistent mini-player di bagian bawah layar yang bisa diusap (swipe/expand) menjadi tampilan Now Playing (seperti bottom sheet).

Integrasi Lirik: Menampilkan lirik tersinkronisasi atau lirik statis yang diambil dari Backend.

4. Arsitektur Teknis & Tech Stack

A. Backend (API Server)

Bahasa & Framework: Python 3.11+, menggunakan FastAPI (atau Flask) untuk membangun REST API.

Core Libraries: ytmusicapi (untuk metadata, pencarian, lirik) dan yt-dlp (hanya untuk mengekstrak URL audio stream aktual dari Video ID).

Manajemen & Deployment: Source code dikelola via GitHub dan API ini akan di-deploy ke layanan cloud seperti Vercel (karena ringan dan mendukung serverless functions Python) atau VPS Linux.

B. Frontend (Aplikasi Android Client)

Bahasa Pemrograman: Kotlin.

UI Toolkit: Jetpack Compose (Material 3). Sangat disarankan untuk membuat UI edge-to-edge dan transisi animasi yang smooth.

Media Engine: AndroidX Media3 / ExoPlayer.

Networking & API Handling: Retrofit + OkHttp untuk melakukan HTTP GET/POST ke Backend Python.

State Management & Concurrency: Kotlin Coroutines, StateFlow, dan pola arsitektur MVVM (Model-View-ViewModel).

5. Struktur Direktori Proyek (Saran)
Proyek harus dibagi menjadi dua repositori atau dua root folder yang terpisah secara logis:

/cmusicvibes-backend/ (Berisi kode Python, requirements.txt, dan konfigurasi Vercel/VPS).

/cmusicvibes-android/ (Berisi proyek Android Studio dengan Gradle, Kotlin, dan Jetpack Compose).

6. Panduan untuk AI Agent

Aturan Utama: Dilarang mencampuradukkan logika Python ke dalam kode Kotlin. Android bertindak MURNI sebagai penampil (viewer) dan pemutar (player). Semua logika ekstraksi ytmusicapi harus diletakkan di Backend.

Prioritas Tahapan: 1. Bangun dan tes endpoint API Python terlebih dahulu (misal: /api/search, /api/stream/{video_id}, /api/lyrics/{video_id}).
2. Susun layout dasar Android menggunakan Jetpack Compose.
3. Implementasikan MediaLibraryService dari Media3 agar pemutar latar belakang berfungsi dengan benar sebelum mengurus animasi UI yang rumit.

## Additional Sources
Library : https://github.com/sigma67/ytmusicapi
APK Reference : https://github.com/MetrolistGroup/Metrolist