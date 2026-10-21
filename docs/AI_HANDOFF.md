# SisaSayang — AI Development Handoff & Continuity Guide

> **Tujuan Dokumen:**  
> Dokumen ini disusun sebagai panduan transfer konteks (*handoff*) komprehensif bagi AI Assistant (Google Antigravity / Coding Agent) yang akan melanjutkan pengembangan proyek **SisaSayang** di perangkat lain (laptop kampus maupun workstation berbeda), tanpa bergantung pada riwayat percakapan sesi sebelumnya.
> 
> **Prinsip Utama AI:**  
> **JANGAN PERNAH** membuat ulang arsitektur, fitur, atau kode yang sudah selesai. Selalu baca dokumen ini, periksa kode sumber aktual, dan lanjutkan pekerjaan secara presisi dari kondisi terakhir.

---

## 1. Identitas Proyek

- **Nama Aplikasi:** SisaSayang
- **Tagline:** *"Jangan sampai makanan terbuang sia-sia."*
- **Konteks:** Proyek Tugas Perkuliahan Sistem dan Teknologi Informasi (STI).
- **Tujuan Utama:** Membantu mahasiswa kos dan rumah tangga kecil mengelola persediaan bahan makanan, mengetahui prioritas makanan yang hampir kedaluwarsa, menemukan ide masakan (*Rescue Meal*) dari bahan yang tersedia, serta mencatat kebiasaan konsumsi dan pemborosan makanan beserta dampak finansialnya.
- **Platform:** Native Android (100% Offline-First)
- **Bahasa:** Kotlin (`2.2.10`)
- **UI Framework:** Jetpack Compose (BOM `2026.02.01`) dengan Material Design 3
- **Basis Data:** Android Room Persistence Library (`2.6.1`) di atas SQLite Engine
- **Arsitektur:** Offline-First MVVM (Model-View-ViewModel) + Reactive Streams (`StateFlow` & `Flow`) + Manual Container-based Dependency Injection
- **Application ID / Namespace:** `com.sisasayang.app`
- **Target SDK:** `minSdk = 24` (Android 7.0 Nougat), `targetSdk = 37`, `compileSdk = 37`
- **Repositori GitHub:** `https://github.com/DvRex/SisaSayang.git` (Branch utama: `main`)

---

## 2. Teknologi & Dependensi Aktual

Kode aktual **TIDAK** menggunakan library pihak ketiga yang berlebihan demi menjaga keandalan luring penuh dan ukuran aplikasi yang ramping:

| Kategori | Teknologi / Library | Versi Aktual | Keterangan & Catatan Implementasi |
| :--- | :--- | :--- | :--- |
| **Build System** | Gradle (Kotlin DSL) | `8.x` / AGP `9.4.1` | Menggunakan Version Catalog di [`gradle/libs.versions.toml`](file:///e:/Project%20Android%20Studio/SisaSayang/gradle/libs.versions.toml). |
| **Bahasa** | Kotlin | `2.2.10` | Coroutines, Flow, StateFlow, Kotlinx Serialization. |
| **Annotation Processing** | KSP (Kotlin Symbol Processing) | `2.2.10-2.0.2` | Menjalankan Room KSP Compiler dengan opsi `room.generateKotlin = true`. |
| **UI Toolkit** | Jetpack Compose BOM | `2026.02.01` | Compose Foundation, Material 3, Animation, Tooling Preview. |
| **Design System** | Material Design 3 | Latest via BOM | Custom Color Tokens, Material Icons Extended. |
| **Navigasi** | Navigation Compose | `2.8.5` | `NavHost`, `composable`, arguments parsing, single-activity (`MainActivity`). |
| **Lifecycle** | Lifecycle Runtime & ViewModel | `2.6.1` | `viewModelScope`, `collectAsState`, `ViewModelProvider.Factory`. |
| **Database** | Android Room | `2.6.1` | `room-runtime`, `room-ktx`, `room-compiler` (KSP). Skema DB Versi 3. |
| **Dependency Injection** | Manual DI (`AppContainer`) | Bawaan | **TIDAK menggunakan Hilt/Koin**. DI dikelola oleh [`DefaultAppContainer`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/di/AppContainer.kt) di [`SisaSayangApplication`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/SisaSayangApplication.kt). |
| **Image Handling** | Vector Drawables & Canvas | Android Native | **TIDAK menggunakan Coil/Glide**. Seluruh stiker makanan dan ilustrasi dibuat secara prosedural melalui vektor bawaan Compose. |
| **Unit Testing** | JUnit 4, Coroutines Test, Room Test | JUnit `4.13.2`, Coroutines `1.8.1` | Suite 131 pengujian unit lokal tanpa dependensi emulator. |

---

## 3. Struktur Direktori & Peran File Penting

```text
SisaSayang/
├── app/
│   ├── src/main/java/com/sisasayang/app/
│   │   ├── SisaSayangApplication.kt          # Application class, inisialisasi DefaultAppContainer
│   │   ├── MainActivity.kt                  # Single Activity penampung SisaSayangTheme & NavGraph
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── AppDatabase.kt           # Room DB v3, migrasi MIGRATION_1_2 & MIGRATION_2_3
│   │   │   │   ├── ThemePreferencesRepository.kt # Penyimpanan SharedPreferences untuk tema
│   │   │   │   ├── dao/
│   │   │   │   │   ├── FoodDao.kt           # CRUD & Flow kueri tabel 'foods'
│   │   │   │   │   ├── CustomStorageLocationDao.kt # CRUD tabel 'custom_storage_locations'
│   │   │   │   │   └── FoodActionDao.kt     # Log riwayat mutasi tabel 'food_actions'
│   │   │   │   └── entity/
│   │   │   │       ├── FoodEntity.kt        # Entitas Room bahan makanan + toDomain() mapper
│   │   │   │       ├── CustomStorageLocationEntity.kt # Entitas Room lokasi penyimpanan kustom
│   │   │   │       └── FoodActionEntity.kt  # Entitas Room log aksi (FK CASCADE ke foods.id)
│   │   │   └── repository/
│   │   │       └── FoodRepositoryImpl.kt    # Logika bisnis transaksi, matematika alokasi finansial,
│   │   │                                    # absorpsi sisa pembulatan, dan eksekusi resep atomik
│   │   ├── di/
│   │   │   └── AppContainer.kt              # Service locator interface & DefaultAppContainer
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── FoodItem.kt              # Data class murni domain untuk makanan
│   │   │   │   ├── FoodCategory.kt          # Enum 8 kategori makanan dengan parser teks
│   │   │   │   ├── FoodUnit.kt              # Enum satuan baku (GRAM, KG, ML, LITER, BUAH, dll.)
│   │   │   │   ├── StorageLocation.kt       # Enum lokasi simpan (KULKAS, FREEZER, SUHU_RUANG, OTHER)
│   │   │   │   ├── FoodAction.kt            # Model log mutasi (CONSUMED, WASTED, DONATED, RESCUED)
│   │   │   │   ├── FoodActionResult.kt      # Sealed class hasil mutasi (Success vs Failure)
│   │   │   │   ├── RecipeExecution.kt       # Model request/result pemotongan multi-bahan resep
│   │   │   │   └── InventoryFilterOptions.kt # Parameter filter, pencarian, dan sorting inventaris
│   │   │   ├── repository/
│   │   │   │   └── FoodRepository.kt        # Interface abstraksi domain repository
│   │   │   └── validator/
│   │   │       └── FoodInputValidator.kt    # Validasi input form (panjang nama, kuantitas, harga, tanggal)
│   │   └── ui/
│   │       ├── AppViewModelProvider.kt      # Factory penyedia ViewModel dengan injeksi AppContainer
│   │       ├── animation/
│   │       │   ├── MotionTokens.kt          # Token durasi & spring physics animasi
│   │       │   └── MotionModifiers.kt       # Modifier Compose: tactile bounce, staggered entrance
│   │       ├── components/
│   │       │   ├── AppConfirmDialog.kt      # Dialog konfirmasi aksi destruktif/penting
│   │       │   ├── AppEmptyState.kt         # Tampilan kosong edukatif saat list kosong/hasil cari nihil
│   │       │   ├── FoodCard.kt              # Komponen kartu makanan di daftar inventaris
│   │       │   ├── FoodIllustration.kt      # Komponen render vektor ikon bahan makanan
│   │       │   ├── FoodIllustrationResolver.kt # Resolver ikon makanan berbasis nama & kategori
│   │       │   ├── FoodCategorySticker.kt   # Stiker visual kategori bergaya jurnal kos
│   │       │   ├── JournalSectionHeader.kt  # Header section bergaris estetis
│   │       │   ├── ThemeSelectionDialog.kt  # Dialog pemilih tema (Terang, Gelap, Ikuti Sistem)
│   │       │   └── WashiBadge.kt            # Pita washi tape penanda status prioritas masa simpan
│   │       ├── history/
│   │       │   ├── HistoryScreen.kt         # Layar Riwayat & Bento Dashboard Keuangan
│   │       │   ├── HistoryViewModel.kt      # Agregasi statistik finansial & filtering tipe aksi
│   │       │   └── HowHistoryWorksDialog.kt # Dialog edukasi cara kerja perhitungan riwayat
│   │       ├── home/
│   │       │   └── HomeScreen.kt            # Layar Beranda: ringkasan stok, alert prioritas, rescue cepat
│   │       ├── inventory/
│   │       │   ├── InventoryScreen.kt       # Layar utama daftar persediaan makanan
│   │       │   ├── InventoryViewModel.kt    # StateFlow inventaris, search debounce, filter & sort
│   │       │   ├── AddEditFoodScreen.kt     # Form tambah dan ubah data makanan
│   │       │   ├── AddEditFoodViewModel.kt  # Validasi & penyimpanan form bahan makanan
│   │       │   ├── FoodDetailScreen.kt      # Layar detail bahan, aksi konsumsi/buang/donasi sebagian
│   │       │   ├── FoodDetailViewModel.kt   # Estimasi nilai langsung dan eksekusi aksi parsial
│   │       │   └── components/              # Search bar, filter chip kategori, chip lokasi
│   │       ├── navigation/
│   │       │   ├── NavGraph.kt              # Scaffold utama, BottomNavigationBar 4 tab, NavHost
│   │       │   └── Screen.kt                # Sealed class rute navigasi aplikasi
│   │       ├── rescuemeal/
│   │       │   ├── RescueMealScreen.kt      # Layar katalog resep kos, token matcher, modal eksekusi
│   │       │   └── RescueMealViewModel.kt   # Eksekusi resep atomik multi-bahan dengan debounce lock
│   │       ├── splash/
│   │       │   └── SplashScreen.kt          # Layar splash Compose transisi halus ke Beranda
│   │       ├── theme/
│   │       │   ├── Color.kt                 # Token warna brand (Fresh Green, Warm Cream, dll.)
│   │       │   ├── Theme.kt                 # SisaSayangTheme (Light & Dark Color Schemes)
│   │       │   ├── Type.kt                  # Konfigurasi tipografi Material 3
│   │       │   └── ThemeViewModel.kt        # StateFlow pengatur tema aktif
│   │       └── util/
│   │           ├── DateUtils.kt             # Formatter tanggal Indonesia & kalkulator hari kedaluwarsa
│   │           └── RupiahVisualTransformation.kt # Formatter visual input harga Rp di TextField
│   └── build.gradle.kts                     # Konfigurasi Gradle modul app
├── docs/
│   ├── 01-product/PRD.md                    # PRD lengkap (690 baris, kebutuhan fungsional & aturan bisnis)
│   ├── 02-technical/
│   │   ├── ARCHITECTURE.md                  # Arsitektur teknis lengkap & diagram alir
│   │   ├── DATABASE_DESIGN.md               # Spesifikasi skema database relasional Room v3
│   │   └── IMPLEMENTATION_PLAN.md           # Rencana implementasi & fase pengerjaan
│   ├── 04-testing/
│   │   ├── FINAL_QA_RELEASE_REPORT.md       # Laporan QA rilis v1.0, 131 unit test & emulator test
│   │   └── XML_DRAWABLE_AUDIT_REPORT.md     # Audit kebersihan aset grafis drawable
│   ├── PC_LAPTOP_WORKFLOW.md                # SOP sinkronisasi Git multi-perangkat PC ↔ Laptop
│   └── AI_HANDOFF.md                        # DOKUMEN INI (Panduan serah terima AI)
├── logo/                                    # Aset logo SVG, PNG resolusi tinggi (badge, square, round)
├── presentation/                            # Slide presentasi PowerPoint (.pptx) & PDF untuk dosen
└── README.md                                # README utama repositori GitHub
```

---

## 4. Fitur yang Sudah Selesai & Terverifikasi

Seluruh fitur inti di bawah ini **telah selesai 100% dan lolos pengujian**:

1. **Navigasi & Kerangka Aplikasi:**
   - Single-Activity (`MainActivity`) dengan 4 Tab Bottom Navigation: Beranda, Inventaris, Rescue Meal, dan Riwayat.
   - Transisi layar halus menggunakan animasi spring dan fade.
   - Penanganan back-stack yang konsisten tanpa layar putih (*blank screen*).
2. **Manajemen Inventaris (CRUD Lengkap):**
   - **Create:** Tambah bahan dengan nama, kategori (8 pilihan), kuantitas, satuan baku, lokasi simpan, tanggal beli, tanggal kedaluwarsa (opsional), tanggal buka kemasan (opsional), harga beli (opsional), dan catatan.
   - **Read:** Menampilkan daftar bahan aktif secara reaktif via `Flow<List<FoodEntity>>`.
   - **Update:** Mengubah seluruh atribut bahan makanan.
   - **Delete:** Menghapus bahan dengan konfirmasi pengguna (cascade menghapus riwayat aksi terkait).
   - **Auto-Archive (Habis):** Makanan yang kuantitasnya mencapai 0 otomatis diarsipkan (`is_archived = 1`) agar tidak mengotori daftar aktif, namun riwayat transaksinya tetap tersimpan di database.
   - **Penyimpanan Kustom:** Mendukung Kulkas Bawah, Freezer, Suhu Ruang, dan lokasi kustom buatan pengguna dengan auto-suggest.
   - **Pencarian & Penyaringan:** Pencarian teks *real-time* dengan debounce, filter multi-kategori, filter lokasi simpan, dan pengurutan (*Urgent Expiry, Newest, Name*).
3. **Pencatatan Aksi Makanan & Integritas Finansial (PRD BR-02, BR-03, BR-04, BR-11):**
   - Mendukung 4 jenis aksi: **Dikonsumsi** (`CONSUMED`), **Dibuang** (`WASTED`), **Didonasikan** (`DONATED`), dan **Penyelamatan Resep** (`RESCUED`).
   - Mendukung pengurangan sebagian kuantitas (*partial reduction*).
   - **Proteksi Stok Negatif:** Validasi ketat melarang aksi jika kuantitas diminta $\gt$ kuantitas tersedia.
   - **Kalkulasi Proporsional Harga:** Dihitung dengan rumus:
     $$\text{Nilai Aksi} = \text{round}\left(\frac{\text{kuantitas aksi}}{\text{kuantitas awal}} \times \text{harga beli total}\right)$$
   - **Absorpsi Sisa Pembulatan (*Remainder Absorption*):** Pada aksi terakhir saat stok habis, sistem secara otomatis mengambil sisa harga yang belum teralokasi (`purchasePrice - allocatedPrice`), menjamin total nilai riwayat tepat sama dengan harga beli tanpa selisih pembulatan rupiah.
   - **Pembedaan Ketat Null vs Nol:** `purchasePrice = null` (harga tidak dicatat/tidak tahu) dibedakan secara tegas dari `purchasePrice = 0L` (makanan gratis/hadiah/pemberian kos).
4. **Rescue Meal (Ide Masakan Bahan Tersedia):**
   - Katalog resep lokal ramah anak kos terkurasi (Nasi Goreng Penyelamat, Omelet Sayur Kos, Tumis Sayur Campur, Sup Ayam/Tahu Sederhana, Sambal Bawang Telur, dll.).
   - **Pencocokan Cerdas (Token Boundary Matcher):** Menghindari *false positive* teks (misalnya kata `"Bayam"` tidak akan mencocokkan resep `"Ayam"`).
   - **Dialog Konfirmasi "Masak Menu Ini":** Menampilkan daftar bahan yang akan dipotong dengan kontrol kuantitas interaktif.
   - **Eksekusi Atomik Multi-Bahan:** Pemotongan stok bahan makanan di Room dilakukan secara atomik; mencatat satu baris aksi gabungan berlabel `RESCUED` pada tabel `food_actions`.
   - **Proteksi Debounce:** Menggunakan `AtomicBoolean` guard untuk mencegah eksekusi ganda jika tombol ditekan berkali-kali secara cepat.
5. **Riwayat & Dashboard Keuangan:**
   - Bento cards ringkasan metrik: **Nilai Terhemat** (Konsumsi + Donasi + Rescue Meal) vs **Nilai Terbuang**.
   - **Banner Transparansi Keuangan:** Jika terdapat transaksi dari bahan tanpa catatan harga, sistem secara jujur menampilkan: `"Dihitung dari X dari Y aksi dengan harga tercatat"`, mencegah penipuan data statistik.
   - Filter riwayat berdasarkan tipe aksi (`SEMUA`, `DIKONSUMSI`, `DIBUANG`, `DIDONASIKAN`, `RESCUE MEAL`).
6. **Preferensi Tema (Dark & Light Mode):**
   - Mendukung tema Terang (*Warm Cream*), Gelap (*Deep Olive / Dark Green*), dan Mengikuti Sistem.
   - Tersimpan persisten di `SharedPreferences` via [`ThemePreferencesRepository`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/data/local/ThemePreferencesRepository.kt).
   - `dynamicColor = false` secara sengaja untuk melindungi identitas visual palet brand SisaSayang.

---

## 5. Fitur yang Belum Selesai, TODO, & Batasan Scope

Saat melanjutkan pekerjaan di laptop, perhatikan hal-hal berikut:

### TODO & Rencana Pengembangan Lanjutan (v1.1):
- [ ] **Kamus Sinonim / Alias Bahan Resep:** Saat ini matcher menggunakan token eksak (case-insensitive). Belum ada pemetaan sinonim bahasa Indonesia sehari-hari (misal: `"cabe"` $\leftrightarrow$ `"cabai"`, `"telur"` $\leftrightarrow$ `"telor"`, `"bamer"` $\leftrightarrow$ `"bawang merah"`).
- [ ] **Katalog Resep Dinamis:** Saat ini resep didefinisikan secara statis di [`RescueMealScreen.kt`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/ui/rescuemeal/RescueMealScreen.kt) (`CuratedRescueRecipes`). Di masa mendatang dapat dibuat tabel Room `recipes` agar pengguna bisa menambahkan resep sendiri.
- [ ] **Notifikasi Lokal Pengingat Kedaluwarsa:** Fitur pengingat H-1 / H-3 sebelum makanan rusak menggunakan `WorkManager` atau `AlarmManager` lokal (belum diimplementasikan karena v1.0 fokus pada kestabilan database internal).
- [ ] **Ekspor / Impor Data Cadangan Lokal:** Fitur ekspor basis data ke file JSON / CSV untuk memudahkan pencadangan manual oleh pengguna tanpa cloud.

### Batasan Ruang Lingkup yang Sengaja Ditiadakan (Out of Scope v1.0):
- **JANGAN menambahkan server, Firebase, atau Cloud Backend.** Aplikasi ini wajib 100% luring sesuai batasan proyek perkuliahan.
- **JANGAN menambahkan sistem akun/login.** Pengguna langsung masuk ke aplikasi tanpa registrasi.
- **JANGAN menambahkan OCR / Pemindaian Struk Belanja.** Kompleksitas berlebih yang tidak relevan dengan kebutuhan inti perkuliahan saat ini.

---

## 6. Desain UI & Design System

Aplikasi menggunakan tema **"Playful Food Journal & Sticker Collage"**:

### Palet Warna Utama ([`Color.kt`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/ui/theme/Color.kt)):
- **Fresh Green (Primer):** `#6EAA78` | Container: `#E8F4EB` | OnContainer: `#1E3D24`  
  *Digunakan untuk tombol utama, aksi positif, dan status bahan aman.*
- **Warm Cream (Background & Surface):** `#FFF9EF` | Surface: `#FFFDF8` | Container: `#F7EFE1`  
  *Warna latar belakang hangat menyerupai kertas jurnal dapur kos.*
- **Butter Yellow (Sekunder):** `#FFD972` | Container: `#FFF5D6` | OnContainer: `#4D3B00`  
  *Digunakan untuk aksen sorotan dan status bahan perlu perhatian (2-3 hari lagi).*
- **Tomato Coral (Tersier & Alert):** `#F47C68` | Dark: `#D35541` | Container: `#FDECE8`  
  *Digunakan untuk status kritis (<= 1 hari / lewat kedaluwarsa), dan tombol aksi pembuangan.*
- **Deep Olive (Teks & Outline):** `#293D32` | Muted: `#5A6F62` | Subtle: `#8EA196` | Outline: `#D6DEC9`  
  *Warna teks berkontras tinggi dan garis tepi elemen.*
- **Dark Mode Variants:**  
  Background: `#1A2620` | Surface: `#213028` | SurfaceVariant: `#2B3D34` | OnSurface: `#F2F7F3`.

### Visual Components:
- **`FoodIllustration` & `FoodIllustrationResolver`:** Render grafis ikon makanan berdasarkan nama & kategori tanpa aset bitmap eksternal.
- **`WashiBadge`:** Elemen UI bergaya pita perekat washi tape untuk status urgensi.
- **`RupiahVisualTransformation`:** Format visual otomatis teks mata uang Indonesia (`Rp 15.000`) pada kolom harga.

---

## 7. Arsitektur Basis Data (Room / SQLite)

- **Nama File Database:** `sisasayang.db`
- **Versi Database Saat Ini:** `3`
- **Export Schema:** `false`

### Skema Tabel Aktif:
1. **`foods` ([`FoodEntity`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/data/local/entity/FoodEntity.kt)):**
   - `id`: `INTEGER PRIMARY KEY AUTOINCREMENT`
   - `name`: `TEXT NOT NULL` (Panjang 2–50 karakter)
   - `category`: `TEXT NOT NULL` (Enum `FoodCategory`)
   - `initial_quantity`: `REAL NOT NULL` (Kuantitas awal saat pertama dicatat, $\gt 0$)
   - `quantity`: `REAL NOT NULL` (Kuantitas aktif saat ini, $\ge 0$)
   - `unit`: `TEXT NOT NULL` (Enum `FoodUnit`)
   - `storage_location`: `TEXT NOT NULL` (Enum `StorageLocation`)
   - `entry_date`: `INTEGER NOT NULL` (Epoch millis tanggal beli)
   - `expiry_date`: `INTEGER NULLABLE` (Epoch millis kedaluwarsa)
   - `purchase_price`: `INTEGER NULLABLE` (Rupiah, `null` = tidak tahu, `0L` = gratis)
   - `allocated_price`: `INTEGER NOT NULL DEFAULT 0` (Akumulasi alokasi rupiah yang sudah tercatat di aksi)
   - `notes`: `TEXT NULLABLE`
   - `is_archived`: `INTEGER NOT NULL DEFAULT 0` (`1` jika stok habis / diarsipkan)
   - `is_opened`: `INTEGER NOT NULL DEFAULT 0` (`1` jika kemasan sudah dibuka)
   - `opened_date`: `INTEGER NULLABLE`
   - `opened_expiry_date`: `INTEGER NULLABLE`
   - `custom_storage_location`: `TEXT NULLABLE`
   - `created_at` & `updated_at`: `INTEGER NOT NULL`
2. **`custom_storage_locations` ([`CustomStorageLocationEntity`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/data/local/entity/CustomStorageLocationEntity.kt)):**
   - `id`: `INTEGER PRIMARY KEY AUTOINCREMENT`
   - `name`: `TEXT NOT NULL UNIQUE` (Nama lokasi kustom, misal: "Rak Bumbu Atas")
   - `created_at`: `INTEGER NOT NULL`
3. **`food_actions` ([`FoodActionEntity`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/data/local/entity/FoodActionEntity.kt)):**
   - `id`: `INTEGER PRIMARY KEY AUTOINCREMENT`
   - `food_id`: `INTEGER NULLABLE` (Foreign Key mengarah ke `foods.id` dengan aturan `ON DELETE CASCADE`)
   - `food_name`: `TEXT NOT NULL` (Snapshot nama makanan saat aksi terjadi)
   - `action_type`: `TEXT NOT NULL` (`CONSUMED`, `WASTED`, `DONATED`, `RESCUED`)
   - `quantity`: `REAL NOT NULL` (Jumlah yang dipotong pada aksi ini)
   - `unit`: `TEXT NOT NULL`
   - `financial_value`: `INTEGER NULLABLE` (Nilai rupiah proporsional)
   - `notes`: `TEXT NULLABLE`
   - `timestamp`: `INTEGER NOT NULL`

### Migrasi Terdaftar ([`AppDatabase.kt`](file:///e:/Project%20Android%20Studio/SisaSayang/app/src/main/java/com/sisasayang/app/data/local/AppDatabase.kt)):
- `MIGRATION_1_2`: Penambahan kolom `is_opened`, `opened_date`, `opened_expiry_date`, `custom_storage_location` ke tabel `foods`, serta pembuatan tabel `custom_storage_locations`.
- `MIGRATION_2_3`: Pembuatan tabel `food_actions` dengan Foreign Key cascade ke `foods.id` dan indeks performa kueri.
- **PERINGATAN:** Jangan mengubah versi skema atau struktur kolom tabel tanpa membuat migrasi resmi `MIGRATION_X_Y` dan memperbarui `MigrationTest.kt`!

---

## 8. Status Build & Pengujian Aktual

> [!IMPORTANT]
> **Data ini telah diverifikasi langsung pada sistem per 21 Oktober 2026.**

- **Hasil Unit Test:**  
  Perintah: `./gradlew.bat testDebugUnitTest`  
  Status: **`BUILD SUCCESSFUL in 34s`** (26 tasks, 0 error).  
  Cakupan: **131 unit test** lulus 100% tanpa kegagalan (`0 failures, 0 skipped`).
- **Kompilasi APK:**
  - `app-debug.apk`: Berhasil dibuat di `app/build/outputs/apk/debug/SisaSayang.apk` (~20.1 MB).
  - `app-release-unsigned.apk`: Berhasil dibuat di `app/build/outputs/apk/release/app-release-unsigned.apk` (~2.22 MB, teroptimasi R8 minification & resource shrinking).
- **Hasil Lint & Static Analysis:**
  - Lulus pemeriksaan `lintDebug` dan `lintVitalRelease`. Tidak ada *fatal lint error*.
- **Smoke Test Emulator:**
  - Telah diuji pada Android Emulator (API 34/35). Navigasi 4 tab, input makanan baru, eksekusi resep, filter pencarian, dan pergantian mode gelap berjalan stabil tanpa *crash* atau *memory leak*.

---

## 9. Lingkungan Pengembangan & Panduan Multi-Perangkat

### Prasyarat Software di Laptop Kampus:
1. **Android Studio:** Ladybug / Koala / Hedgehog atau yang lebih baru.
2. **JDK:** Disarankan menggunakan JDK bawaan Android Studio (`jbr` Java 17, 21, atau 25).
3. **Android SDK:** Platform API 34 atau API 35 terinstal.
4. **Git for Windows:** Terinstal dan terdaftar di terminal.

### Catatan Khusus `local.properties`:
- File `local.properties` **sengaja tidak di-commit ke Git** karena path SDK pada PC rumah (`E:\AndroidSDK`) dan Laptop kampus berbeda (umumnya `C:\Users\<User>\AppData\Local\Android\Sdk`).
- Saat pertama kali membuka folder proyek di Android Studio laptop, Android Studio akan **otomatis membuat file `local.properties`** yang sesuai dengan direktori SDK laptop Anda.

### Menghadapi Internet Kampus yang Lemot / Putus-putus:
1. **Lakukan Initial Sync di Rumah / Tethering Kuat:** Sebelum berangkat ke kampus, pastikan Android Studio di laptop sudah menyelesaikan Gradle Sync dan dependensi tersimpan di cache lokal (`~/.gradle/caches`).
2. **Aktifkan Gradle Offline Mode:** Di Android Studio, klik ikon panah/gembok (*Toggle Offline Mode*) pada tab panel **Gradle** di sisi kanan layar. Build akan berjalan instan (hitungan detik) tanpa pernah mengakses jaringan internet.
3. **SOP Sinkronisasi Harian Git:**
   - Sebelum mulai coding di laptop: `git pull origin main`
   - Setelah selesai coding di laptop: `git add .` $\rightarrow$ `git commit -m "..."` $\rightarrow$ `git push origin main`
   - Panduan detail resolusi konflik dan penanganan darurat tersedia di [`docs/PC_LAPTOP_WORKFLOW.md`](file:///e:/Project%20Android%20Studio/SisaSayang/docs/PC_LAPTOP_WORKFLOW.md).

---

## 10. Riwayat Keputusan Penting (Jangan Diubah Tanpa Alasan Kuat)

1. **Prinsip 100% Offline-First:**  
   Keputusan dosen mewajibkan penggunaan database lokal Android (Room/SQLite). Jangan pernah mengganti persistensi data ke Firebase, Supabase, atau REST API eksternal.
2. **Integritas Nilai Rupiah:**  
   Sistem tidak boleh mengarang harga jika pengguna tidak menginputnya. Makanan tanpa harga diberi nilai `null` dan ditransparansikan di dashboard riwayat.
3. **Absorpsi Pembulatan Finansial:**  
   Metode alokasi proporsional pembulatan Rupiah wajib menyerap sisa pecahan pada saat stok habis, agar total uang tercatat di log transaksi selalu sama persis dengan harga beli awal item.
4. **Manual DI (`AppContainer`):**  
   Penggunaan manual container dipilih agar proyek tetap bersih, mudah dipelajari mahasiswa, dan tidak terbebani *build time* berat dari library Hilt/Kagger.
5. **Brand Color Preservation:**  
   Parameter `dynamicColor` pada `SisaSayangTheme` diatur `false` secara default agar identitas visual ramah anak kos (Fresh Green, Warm Cream, Butter Yellow) tidak berubah menjadi warna acak bawaan wallpaper pengguna Android 12+.

---

## 11. Urutan Rekomendasi Pekerjaan Berikutnya

Bagi AI Assistant atau pengembang yang membuka proyek ini di laptop, berikut urutan kerja yang paling disarankan:

1. **Langkah 1 — Verifikasi Lingkungan Laptop:**
   - Buka proyek di Android Studio laptop.
   - Pastikan Gradle Sync selesai tanpa error.
   - Jalankan verifikasi pengujian unit:
     ```powershell
     ./gradlew.bat testDebugUnitTest
     ```
   - Pastikan seluruh 131 test bertuliskan `BUILD SUCCESSFUL`.
2. **Langkah 2 — Demonstrasi & Persiapan Presentasi Kuliah:**
   - Folder [`presentation/`](file:///e:/Project%20Android%20Studio/SisaSayang/presentation/) berisi presentasi lengkap:
     - `SisaSayang_Presentation_Final.pptx` (Slide PowerPoint teranimasi).
     - `SisaSayang_Presentation_Final.pdf` (Versi PDF siap cetak/tayang).
   - Pastikan aplikasi dapat dijalankan di emulator laptop untuk keperluan demo 4 ketentuan dosen (Ide/Tujuan, Fitur Utama, Desain Tampilan, dan Gambaran Database Lokal).
3. **Langkah 3 — Peningkatan Fitur Opsional (Jika Diminta User):**
   - Implementasikan kamus sinonim pencocokan bahan resep (*alias token matcher*) di `RescueMealScreen.kt`.
   - Implementasikan notifikasi pengingat kedaluwarsa lokal menggunakan Android `WorkManager`.

---

## 12. Instruksi Khusus untuk AI Berikutnya

Jika Anda adalah AI Assistant yang menerima percakapan ini di laptop atau sesi baru:

> 1. **BACA DOKUMEN INI SEBAGAI RUJUKAN UTAMA.** Jangan menanyakan kembali hal-hal dasar yang sudah tercatat di sini.
> 2. **PERIKSA KODE AKTUAL TERLEBIH DAHULU.** Sebelum mengusulkan perubahan, gunakan tool pembaca file untuk membaca file yang akan disentuh.
> 3. **JANGAN MERUSAK 131 UNIT TEST YANG SUDAH ADA.** Setiap kali Anda memodifikasi ViewModel, Repository, atau DAO, jalankan selalu `./gradlew.bat testDebugUnitTest` untuk menjamin tidak ada regresi kode.
> 4. **JANGAN PERNAH MENJALANKAN PERINTAH GIT DESTRUKTIF.** Jangan jalankan `git clean -fd`, `git reset --hard`, atau `git push --force`.
> 5. **JAGA INTEGRITAS DOKUMENTASI.** Jika Anda menambahkan fitur atau mengubah skema, perbarui file dokumentasi terkait di folder `docs/`.

---
*Dokumen ini disusun dan diverifikasi pada 21 Oktober 2026 sebagai standar handoff resmi proyek SisaSayang.*
