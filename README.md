# SisaSayang

<p align="center">
  <img src="logo/sisasayang_logo_badge_512.png" alt="SisaSayang Logo" width="160" />
</p>

<p align="center">
  <strong>"Jangan sampai makanan terbuang sia-sia."</strong><br>
  <em>Aplikasi Android Manajemen Persediaan Bahan Makanan & Penyelamat Makanan Berbasis Lokal</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Platform Android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Database-Room%20(SQLite)-00599C?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room SQLite" />
  <img src="https://img.shields.io/badge/Min_SDK-26%20(Android%208.0)-brightgreen?style=for-the-badge" alt="Min SDK" />
  <img src="https://img.shields.io/badge/Target_SDK-35%20(Android%2015)-green?style=for-the-badge" alt="Target SDK" />
</p>

---

## 📌 Latar Belakang & Masalah

*Food waste* atau pemborosan makanan sering terjadi bukan karena disengaja, melainkan karena **makanan terlupakan di sudut kulkas atau lemari** hingga melewati masa kedaluwarsa atau membusuk. Masalah ini sangat lekat dengan kehidupan anak kos, mahasiswa, dan rumah tangga kecil yang berbelanja tanpa pemantauan stok yang rapi.

**SisaSayang** hadir sebagai solusi praktis di genggaman Anda:
1. **Mencatat & Mengingatkan:** Memantau stok makanan dan masa simpan secara proaktif.
2. **Rescue Meal:** Mengubah bahan yang hampir kedaluwarsa menjadi menu masakan lezat melalui pencocokan resep lokal.
3. **Privasi & Keandalan Penuh:** Berjalan **100% luring (offline-first)** dengan basis data lokal Android Room/SQLite tanpa mewajibkan akun atau koneksi internet.

---

## ✨ Fitur Utama

| Fitur | Deskripsi |
| :--- | :--- |
| 🏠 **Beranda (Dashboard)** | Ringkasan kondisi stok secara sekilas, indikator bahan kritis/segera kedaluwarsa, dan rekomendasi menu cepat. |
| 📦 **Inventaris Makanan (CRUD)** | Tambah, cari, saring (*filter*), perbarui (*edit*), dan hapus bahan makanan. Dilengkapi kategori bahan, satuan, harga opsional, serta lokasi penyimpanan (Kulkas, Freezer, Suhu Ruang, atau Kustom). |
| 🍳 **Rescue Meal** | Pencocokan cerdas bahan yang tersedia dengan resep lokal untuk menyelamatkan stok makanan. Dilengkapi dialog konfirmasi pemotongan kuantitas bahan otomatis setelah memasak. |
| 📜 **Riwayat & Catatan Aksi** | Pencatatan riwayat konsumsi, pembuangan, dan pemanfaatan via resep lengkap dengan nilai rupiah terhemat maupun terbuang. |
| 🌓 **Tema Gelap & Terang** | Antarmuka adaptif yang mendukung mode gelap (*Dark Mode*) dan terang (*Light Mode*) dengan palet warna ramah mata. |

---

## 📱 Desain Tampilan Antarmuka

Antarmuka SisaSayang dirancang modern, responsif, dan konsisten menggunakan prinsip **Material Design 3**:

<p align="center">
  <img src="presentation/assets/mockups/screen_home.png" width="22%" alt="Beranda" />
  &nbsp;&nbsp;
  <img src="presentation/assets/mockups/screen_inventory.png" width="22%" alt="Inventaris" />
  &nbsp;&nbsp;
  <img src="presentation/assets/mockups/screen_rescue_dialog.png" width="22%" alt="Rescue Meal" />
  &nbsp;&nbsp;
  <img src="presentation/assets/mockups/screen_history.png" width="22%" alt="Riwayat" />
</p>

<p align="center">
  <em>(Dari kiri ke kanan: Beranda, Inventaris Makanan, Dialog Konfirmasi Rescue Meal, dan Riwayat Aksi)</em>
</p>

---

## 🏗️ Arsitektur & Teknologi

Aplikasi ini dibangun menggunakan arsitektur modern Android (*Modern Android Development*):

```
┌─────────────────────────────────────────────────────────────┐
│                       UI Layer (View)                       │
│    Jetpack Compose UI • Material 3 • Navigation Component   │
└──────────────────────────────▲──────────────────────────────┘
                               │ Observes State (StateFlow)
                               │ Sends Events (User Actions)
┌──────────────────────────────▼──────────────────────────────┐
│                      ViewModel Layer                        │
│             HomeViewModel • InventoryViewModel              │
│               RescueViewModel • HistoryViewModel            │
└──────────────────────────────▲──────────────────────────────┘
                               │ Calls Use Cases / Repository
┌──────────────────────────────▼──────────────────────────────┐
│                      Repository Layer                       │
│           FoodRepositoryImpl • ThemePreferences             │
└──────────────────────────────▲──────────────────────────────┘
                               │ Room Queries
┌──────────────────────────────▼──────────────────────────────┐
│                    Data Layer (Local Room)                  │
│       AppDatabase • FoodDao • FoodActionDao • LocationDao   │
│             SQLite Engine on Local Device Storage           │
└─────────────────────────────────────────────────────────────┘
```

### Tech Stack
- **Bahasa:** Kotlin (Coroutines, StateFlow, Serialization)
- **UI Toolkit:** Jetpack Compose (Declarative UI)
- **Design System:** Material Design 3 (Dynamic Color, Typography)
- **Database Lokal:** Room Database (Abstraction over SQLite)
- **Image Loading:** Coil Compose
- **Build System:** Gradle (Kotlin DSL, Version Catalog `libs.versions.toml`)

---

## 🗄️ Gambaran Database Lokal (Room / SQLite)

Data tersimpan secara lokal dan persisten di memori perangkat pengguna melalui SQLite dengan alur CRUD berikut:

1. **Create:** Pengguna menambahkan bahan makanan $\rightarrow$ `FoodDao.insertFood(entity)` menyimpan rekaman baru ke tabel `foods`.
2. **Read:** Antarmuka membaca data secara reaktif via `Flow<List<FoodEntity>>` $\rightarrow$ UI ter-update secara otomatis saat ada perubahan data.
3. **Update:** Pengguna mengedit data atau memotong stok setelah memasak $\rightarrow$ `FoodDao.updateFood(entity)` memperbarui kuantitas dan tanggal perbaruan.
4. **Delete:** Pengguna menghapus item $\rightarrow$ `FoodDao.deleteFood(entity)` menghapus rekaman terkait secara aman.

---

## 📁 Struktur Direktori Proyek

```text
SisaSayang/
├── app/
│   ├── src/main/java/com/sisasayang/app/
│   │   ├── data/            # Database Room, DAO, Entity, dan Repository Impl
│   │   ├── domain/          # Model data bisnis (Food, Recipe, FoodAction)
│   │   └── ui/              # Screen Compose, Komponen, Tema, dan ViewModel
│   └── build.gradle.kts     # Dependensi dan build script modul aplikasi
├── docs/
│   ├── 01-product/          # Product Requirement Document (PRD)
│   ├── 02-technical/        # Arsitektur & Spesifikasi Teknis
│   ├── 04-testing/          # Laporan QA & Rencana Pengujian
│   └── PC_LAPTOP_WORKFLOW.md # SOP Sinkronisasi Git PC ↔ Laptop Kampus
├── logo/                    # Aset logo vektor & resolusi tinggi (PNG/JPG)
├── presentation/            # Materi slide presentasi kuliah (.pptx & .pdf)
├── gradle/                  # Gradle wrapper & version catalogs
└── README.md                # Dokumentasi utama repositori
```

---

## 🚀 Memulai Proyek (Getting Started)

### Prasyarat
- **Android Studio:** Versi Ladybug / Koala / Iguana atau yang lebih baru.
- **JDK:** Java 17 atau Java 21 (bawaan Android Studio).
- **Android SDK:** Platform API 34 atau API 35.

### Cara Menjalankan Aplikasi
1. **Clone repository:**
   ```bash
   git clone https://github.com/DvRex/SisaSayang.git
   cd SisaSayang
   ```
2. **Buka di Android Studio:**
   - Jalankan Android Studio, pilih **File > Open**, lalu pilih folder `SisaSayang`.
   - Tunggu Gradle Sync menyelesaikan pengunduhan dependensi.
3. **Jalankan Aplikasi:**
   - Pilih perangkat target (Emulator Android atau HP fisik dengan mode *USB Debugging* aktif).
   - Klik tombol **Run (Shift + F10)**.

---

## 🔄 Sinkronisasi Multi-Perangkat (PC Rumah ↔ Laptop Kampus)

Untuk melanjutkan pengerjaan proyek secara aman antara komputer rumah dan laptop kampus (terutama saat Wi-Fi kampus tidak stabil):
- Baca panduan operasional lengkap di [**`docs/PC_LAPTOP_WORKFLOW.md`**](docs/PC_LAPTOP_WORKFLOW.md).
- Dilengkapi trik **Gradle Offline Mode**, penyesuaian otomatis path SDK, dan strategi penanganan konflik.

---

## 👥 Pengembang

- **DvRex** ([@DvRex](https://github.com/DvRex)) — *akbarsptraaa@gmail.com*  
Proyek Perkuliahan Sistem dan Teknologi Informasi.

---
*Dibuat dengan ❤️ untuk mengurangi pemborosan makanan.*
