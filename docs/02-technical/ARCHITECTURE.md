# Arsitektur Perangkat Lunak SisaSayang v1.0

> **Dokumen Teknis:** Petunjuk dan Spesifikasi Arsitektur Aplikasi Android  
> **Status Dokumen:** Siap Ditinjau (*Ready for Technical Review*)  
> **Versi:** 1.0.1  
> **Tanggal Rilis:** 15 Oktober 2026  
> **Aplikasi Referensi:** SisaSayang v1.0 (Android Asli - Kotlin & Jetpack Compose)  
> **Dokumen Induk:** [`docs/01-product/PRD.md`](../01-product/PRD.md) | [`docs/02-technical/DATABASE_DESIGN.md`](DATABASE_DESIGN.md)

---

## 1. Ringkasan Eksekutif dan Filosofi Arsitektur

### 1.1 Prinsip Desain Utama
Aplikasi **SisaSayang** dirancang sebagai aplikasi Android asli (*native*) yang mengedepankan **kemudahan pemahaman, modularitas bersih, keandalan luring penuh (*100% offline-first*)**, dan **kesesuaian kapasitas mahasiswa tingkat awal**.

Arsitektur aplikasi ini dibangun di atas empat pilar filosofis:
1. **Sederhana dan Tidak Berlebihan (*KISS - Keep It Simple, Stupid*)**: Menghindari abstraksi berlebihan (seperti pembagian multi-modul Gradle yang rumit atau *clean architecture* 7-layer) yang membingungkan mahasiswa semester 2 STI.
2. **Kesesuaian dengan Rekomendasi Resmi Google (*Android Modern Architecture*)**: Mengadopsi pola **MVVM (Model-View-ViewModel)** dengan **Repository Pattern** dan **Unidirectional Data Flow (UDF)** menggunakan Jetpack Compose dan Kotlin Coroutines `StateFlow`.
3. **Kemandirian Luring Murni (*Zero External Dependency for Core Loop*)**: Tidak bergantung pada server backend, Firebase, Google Sign-In, maupun API eksternal (seperti OpenAI/Gemini) untuk seluruh fungsionalitas inti v1.0.
4. **Keamanan Data dan Konsistensi Transaksi**: Seluruh mutasi persediaan, riwayat transaksi konsumsi/pembuangan, dan pemotongan bahan resep dijalankan secara atomik (*ACID*) pada basis data lokal SQLite melalui pustaka Room di lapisan Repository.

---

## 2. Gambaran Umum Arsitektur Sistem

Sistem SisaSayang mengadopsi arsitektur berlapis tunggal-modul (*single-module layered architecture*) yang terdiri dari tiga lapisan utama:

```mermaid
flowchart TD
    subgraph UI_Layer ["1. UI Layer (Jetpack Compose)"]
        Screens["Composable Screens\n(Home, Inventory, Rescue, History)"]
        Components["Reused Components\n(PriorityBadge, FoodCard, ConfirmDialog)"]
    end

    subgraph ViewModel_Layer ["2. ViewModel Layer"]
        VM["Android ViewModel\n(InventoryViewModel, RescueViewModel, etc.)"]
        State["UiState (Immutable Data Class)\n+ Channel/SharedFlow (One-Off Events)"]
    end

    subgraph Domain_Logic_Layer ["3. Business & Domain Logic (Kotlin Pure)"]
        PriorityEngine["PriorityEngine\n(Kalkulasi Status Kritis/Perhatian/Aman)"]
        RecipeMatcher["RecipeMatcher\n(Pencocokan Bahan Inventaris vs Resep)"]
        ImpactCalc["ImpactCalculator\n(Kalkulasi Rasio Penyelamatan & Finansial)"]
    end

    subgraph Data_Layer ["4. Data Layer (Room / SQLite Local)"]
        Repo["Repositories\n(FoodRepository, RecipeRepository, HistoryRepository)"]
        DAO["Room DAOs\n(FoodDao, RecipeDao, ActionLogDao)"]
        RoomDB["Room Database\n(SQLite Local Sandbox Storage)"]
    end

    Screens -->|User Event / Action| VM
    VM -->|Expose StateFlow| Screens
    VM -->|Call Business Action| PriorityEngine
    VM -->|Call Matching Logic| RecipeMatcher
    VM -->|Call Aggregation| ImpactCalc
    VM -->|Call Data Operations| Repo
    Repo -->|Execute Atomic Transactions| DAO
    DAO -->|Read / Write SQL| RoomDB
    DAO -.->|Emit Reactive Stream Flow| Repo
    Repo -.->|Emit Flow to Domain Model| VM
```

### 2.1 Alur Data Satu Arah (*Unidirectional Data Flow / UDF*)
- **State mengalir ke bawah (*State Flows Down*)**: ViewModel mengekspos objek kondisi antarmuka yang tidak dapat diubah (*immutable* `UiState`) menggunakan `StateFlow<T>`. Layar Compose hanya bertindak sebagai pemroses murni (*pure renderer*) yang menerima state tersebut.
- **Event mengalir ke atas (*Events Flow Up*)**: Ketika pengguna berinteraksi (menekan tombol simpan, memilih filter lokasi, mengetuk tombol konfirmasi masak), antarmuka memicu pemanggilan fungsi *callback* atau mengirim event ke ViewModel.
- **Transparansi Reaktif (*Reactive DB-to-UI Pipeline*)**: Room DAO mengekspos kueri dalam bentuk Kotlin `Flow<List<T>>`. Setiap kali terjadi mutasi data di SQLite, Room secara otomatis memancarkan data terbaru ke Repository, diteruskan ke ViewModel, dan antarmuka Compose diperbarui secara otomatis (*recomposition*) tanpa perlu pemanggilan manual `refresh()`.

---

## 3. Pembagian dan Tanggung Jawab Lapisan (*Layer Breakdown*)

### 3.1 Lapisan Antarmuka (*UI Layer - Jetpack Compose*)
- **Teknologi**: Jetpack Compose, Material Design 3 (`androidx.compose.material3`).
- **Tanggung Jawab**:
  - Merender tata letak visual (*layout*), warna tema, tipografi, dan animasi transisi.
  - Menampilkan kondisi layar (*Loading*, *Success / Content*, *Empty State*, *Error*).
  - Menangkap interaksi sentuhan pengguna dan meneruskannya ke ViewModel.
- **Aturan Arsitektur**:
  - Dilarang keras melakukan kalkulasi bisnis, operasi database, atau operasi I/O langsung di dalam fungsi `@Composable`.
  - Fungsi composable diutamakan berstatus *stateless* (menerima state melalui parameter dan mengirimkan event melalui lambda parameter).

### 3.2 Lapisan ViewModel (*State Holder Layer*)
- **Teknologi**: `androidx.lifecycle.ViewModel`, Kotlin Coroutines (`viewModelScope`), `StateFlow`, `asStateFlow()`.
- **Tanggung Jawab**:
  - Mengelola siklus hidup data layar agar tetap bertahan saat konfigurasi perangkat berubah (misal: rotasi layar).
  - Melakukan validasi awal terhadap input pengguna (FR-INV-001, BR-09) sebelum diteruskan ke Repository.
  - Memetakan entitas data lokal ke bentuk presentasi UI (*UI Models* / *Display Models*).
  - Menangani pesan satu kali (*one-off events*) seperti menampilkan pesan Snackbar atau navigasi balik.
- **Contoh Pola State**:
  ```kotlin
  data class InventoryUiState(
      val isLoading: Boolean = false,
      val foodList: List<FoodItemDisplay> = emptyList(),
      val selectedLocation: StorageLocationFilter = StorageLocationFilter.ALL,
      val errorMessage: String? = null
  )
  ```

### 3.3 Lapisan Logika Bisnis & Domain (*Domain Logic Components*)
Untuk menjaga kesederhanaan bagi mahasiswa semester 2, kode domain tidak dipecah ke dalam *Use Case classes* terpisah yang berlebihan, melainkan dikelompokkan ke dalam objek penolong (*Pure Kotlin Utility/Engines*) yang independen dari Android Framework sehingga sangat mudah diuji (*100% Unit Testable*):
1. **`PriorityEngine`**: Mengimplementasikan aturan penentuan status prioritas bahan (BR-01, FR-PRI-001 s.d. 003). Menghitung hari relatif terhadap tanggal kedaluwarsa atau menerapkan estimasi umur simpan berbasis kategori jika tanggal tidak diisi.
2. **`RecipeMatcher`**: Mengimplementasikan aturan pencocokan bahan resep dengan stok inventaris aktif (BR-07, FR-RES-003 s.d. 005) ke dalam 3 tier kesiapan masakan.
3. **`ImpactCalculator`**: Mengimplementasikan formula statistik persentase penyelamatan dan akumulasi finansial proporsional transparan (BR-02, BR-10, BR-11, FR-DSH-002). Membedakan secara tegas antara transaksi tanpa data harga (`financial_impact == null`, dikecualikan dari penghitungan transparansi harga) dan transaksi bernilai Rp0 (`financial_impact == 0L`, dihitung sebagai transaksi berharga valid dengan penambahan nominal Rp0).

### 3.4 Lapisan Data (*Data Layer*)
- **Teknologi**: Room Persistence Library, SQLite, Kotlin Coroutines `suspend fun` & `Flow`.
- **Komponen**:
  1. **Entity**: Representasi skema tabel SQLite (tabel `foods`, `action_logs`, `recipes`, `recipe_ingredients`).
  2. **DAO (*Data Access Object*)**: Antarmuka SQL murni untuk membaca, menyisipkan, memperbarui, dan menghapus baris tabel.
  3. **Repository**: Titik akses tunggal bagi ViewModel untuk mengakses data. Lapisan ini memegang **tanggung jawab tunggal mengorkestrasi transaksi atomik Room** menggunakan `database.withTransaction`. Contoh: saat konsumsi atau masak resep terjadi, pemotongan stok `foods`, kalkulasi alokasi finansial berbasis `initial_quantity`, pengarsipan item jika stok habis, dan pencatatan log riwayat di `action_logs` dieksekusi dalam satu transaksi tak terpisahkan.

---

## 4. Peran Room, Entity, DAO, dan Manajemen Database

### 4.1 Mengapa Room dan SQLite Lokal?
- **Penyimpanan Sandbox Privat**: Seluruh data aplikasi tersimpan di `/data/data/com.sisasayang.app/databases/` yang terlindungi dari akses aplikasi lain pada perangkat Android.
- **Kepatuhan ACID Penuh**: Menjamin konsistensi pengurangan stok parsial, pencatatan log transaksi, dan pengarsipan item habis tanpa risiko korupsi data (*data corruption*).
- **Kesesuaian Akademik**: Memenuhi syarat wajib perkuliahan STI mengenai implementasi operasi CRUD menggunakan basis data relasional.

### 4.2 Manajemen Dependensi dan Pembuatan Database (*Manual Dependency Injection*)
Untuk mahasiswa semester 2, kerangka kerja DI yang kompleks seperti Dagger/Hilt dapat menambah beban kurva belajar dan kerumitan konfigurasi Gradle ksp/kapt. Oleh karena itu, aplikasi mengadopsi pola **Manual Dependency Injection / AppContainer** bawaan Android yang eksplisit dan transparan:

```kotlin
// AppContainer.kt
interface AppContainer {
    val foodRepository: FoodRepository
    val recipeRepository: RecipeRepository
    val historyRepository: HistoryRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    override val foodRepository: FoodRepository by lazy {
        FoodRepositoryImpl(database, database.foodDao(), database.actionLogDao())
    }

    override val recipeRepository: RecipeRepository by lazy {
        RecipeRepositoryImpl(database, database.recipeDao(), database.foodDao(), database.actionLogDao())
    }

    override val historyRepository: HistoryRepository by lazy {
        HistoryRepositoryImpl(database.actionLogDao())
    }
}
```

Kelas `Application` utama (`SisaSayangApplication`) menginisialisasi `AppContainer` sekali saat aplikasi pertama kali berjalan, dan meneruskannya ke ViewModel melalui `ViewModelProvider.Factory`.

---

## 5. Strategi Navigasi Jetpack Compose

Aplikasi menggunakan pustaka resmi `androidx.navigation:navigation-compose`.

### 5.1 Struktur Rute Antarmuka (*Navigation Graph*)
Struktur rute didefinisikan secara tegas menggunakan objek bertipe (*type-safe sealed class / enum*):

```
                       [ NavHost: Root ]
                               │
            ┌──────────────────┴──────────────────┐
            ▼                                     ▼
   [ MainBottomBarScaffold ]             [ Fullscreen Dialogs / Form ]
   ├── Screen.Home (Dashboard)           ├── Screen.AddEditFood(foodId?)
   ├── Screen.Inventory                  └── Screen.RecipeDetail(recipeId)
   ├── Screen.RescueMeal
   └── Screen.History
```

### 5.2 Daftar Rute Terdefinisi
| Rute Navigasi | Deskripsi | Argumen Parameter |
| :--- | :--- | :--- |
| `home` | Dasbor ringkasan status bahan dan dampak finansial | Tidak ada |
| `inventory` | Daftar seluruh inventaris aktif dengan filter lokasi | Tidak ada |
| `add_food` | Formulir penambahan bahan makanan baru | Tidak ada |
| `edit_food/{foodId}` | Formulir pengubahan data bahan yang sudah ada | `foodId: Long` (Wajib) |
| `food_detail/{foodId}` | Tampilan detail lengkap bahan makanan beserta tombol aksi | `foodId: Long` (Wajib) |
| `rescue_meal` | Katalog resep lokal dengan lencana kesiapan masak | Tidak ada |
| `recipe_detail/{recipeId}`| Detail resep, daftar bahan, dan tombol konfirmasi masak | `recipeId: Long` (Wajib) |
| `history` | Buku log riwayat seluruh aksi konsumsi, buang, dan donasi | Tidak ada |

---

## 6. Pengelolaan State dan Validasi Input

### 6.1 Validasi Input Berlapis
Validasi input dilakukan secara ketat pada ViewModel sebelum menyentuh data layer, memastikan basis data bersih dari anomali data:

| Input Kolom | Batasan Validasi Teknis | Penanganan Error UI |
| :--- | :--- | :--- |
| **Nama Bahan** | Teks tidak kosong, panjang 2–50 karakter setelah di-*trim*. | Menampilkan pesan error di bawah textfield: *"Nama bahan minimal 2 dan maksimal 50 karakter."* |
| **Kategori Bahan** | Wajib memilih salah satu dari 7 enum kategori baku. | Nilai awal kosong mewajibkan pemilihan sebelum tombol Simpan aktif. |
| **Kuantitas** | Angka desimal positif > 0, maksimal 2 desimal, nilai $\le 99.999$. | Pesan: *"Masukkan jumlah yang valid (lebih dari 0, maksimal 2 angka di belakang koma)."* |
| **Satuan** | Wajib memilih salah satu dari daftar satuan baku yang telah ditetapkan. | Dropdown pemilihan kaku untuk menjamin kompatibilitas resep. |
| **Lokasi Simpan** | Wajib memilih salah satu dari 4 lokasi simpan baku. | Radio/Filter chip pemilihan baku. |
| **Tanggal Masuk** | Format tanggal valid, nilai epoch millis $\le$ hari ini (tidak boleh masa depan). | DatePicker Android dibatasi maksimal tanggal hari ini. |
| **Tanggal Kedaluwarsa**| Bersifat opsional. Jika diisi, format tanggal valid. | DatePicker opsional dengan tombol "Kosongkan/Tidak Tahu". |
| **Harga Pembelian** | Bersifat opsional. Jika diisi, bilangan bulat non-negatif $\ge 0$. Disimpan `NULL` jika dikosongkan (tidak diisi), atau `0L` jika diisi 0 (makanan gratis). | Pesan: *"Masukkan nominal rupiah yang valid (angka non-negatif)."* |

---

## 7. Penanganan Kesalahan (*Error Handling Strategy*)

Aplikasi menerapkan penanganan kesalahan secara defensif untuk menjamin stabilitas tanpa gangguan penutupan paksa (*no force close*):

1. **Kesalahan Validasi Form Pengguna**: Ditangani pada tingkat UI secara inline dengan pesan visual merah pada field yang belum valid. Tombol submit dinonaktifkan atau memicu getar halus/fokus ke field yang salah.
2. **Kesalahan Mutasi Stok Database**:
   - Jika kuantitas yang dipotong melebihi stok saat ini ($K_{aksi} > K_{saat\_ini}$), operasi ditolak pada level Repository dengan melempar pengecualian bertipe (`IllegalStateException("Stok tidak mencukupi")`).
   - ViewModel menangkap pengecualian ini di blok `try-catch` coroutine dan mengirimkan pesan kesalahan ke saluran UI Snackbar.
3. **Kondisi Tanpa Data (*Empty States*)**:
   - Jika kueri mengembalikan daftar kosong, antarmuka tidak menampilkan layar putih hampa atau spinner tanpa akhir, melainkan komponen `EmptyStateView` dengan ilustrasi teks penyemangat yang ramah (BR-08).

---

## 8. Strategi Pengujian Perangkat Lunak (*Testing Strategy*)

Untuk memastikan aplikasi lulus uji akademik STI dan dapat dibuktikan kebenarannya, arsitektur memfasilitasi pengujian bertingkat:

```mermaid
flowchart TD
    subgraph Unit_Tests ["1. Unit Tests (Local JVM / Fast - JUnit 4)"]
        UT1["PriorityEngineTest\n(Menguji 4 status prioritas & umur simpan kategori)"]
        UT2["RecipeMatcherTest\n(Menguji pencocokan 100%, kurang bahan, & prioritas bahan kritis)"]
        UT3["ImpactCalculatorTest\n(Menguji perhitungan rasio & finansial proporsional)"]
        UT4["InputValidatorTest\n(Menguji validasi angka desimal, teks kosong, batas tanggal)"]
    end

    subgraph Instrument_Tests ["2. Instrumented Tests (Android Emulator / Room)"]
        IT1["FoodDaoTest\n(Kueri CRUD, filter lokasi, pengarsipan stok 0)"]
        IT2["ActionLogDaoTest\n(Pencatatan riwayat transaksi atomik)"]
        IT3["RecipeDaoTest\n(Kueri resep beserta bahan relasional 1-ke-N)"]
        IT4["RepositoryTransactionTest\n(Simulasi pemotongan stok & pencatatan log bersamaan)"]
    end

    subgraph Manual_QA ["3. Verification & Demo Checklist"]
        QA1["Uji Mode Pesawat (100% Offline Operational)"]
        QA2["Uji Siklus Hidup Proses (Rotasi Layar & Process Death)"]
        QA3["Skenario End-to-End Penyelamatan Makanan (5-10 Menit)"]
    end
```

---

## 9. Struktur Paket Kotlin yang Direkomendasikan

Struktur paket di bawah namespace `com.sisasayang.app` dirancang bersih, terfokus pada fitur (*feature-focused grouping*), dan mudah dijelajahi oleh mahasiswa:

```
com.sisasayang.app/
│
├── SisaSayangApplication.kt            # Application class, inisialisasi AppContainer
├── MainActivity.kt                     # Single Activity, host NavHost Compose
│
├── di/                                 # Manajemen Dependensi Manual
│   └── AppContainer.kt                 # Container singleton database & repository
│
├── data/                               # Lapisan Data & Persistensi
│   ├── local/
│   │   ├── database/
│   │   │   ├── AppDatabase.kt          # RoomDatabase abstract class & Callbacks
│   │   │   └── Converters.kt           # TypeConverters (Date/Epoch, Enum)
│   │   ├── entity/
│   │   │   ├── FoodEntity.kt           # Tabel 'foods' (termasuk initial_quantity & allocated_price)
│   │   │   ├── ActionLogEntity.kt      # Tabel 'action_logs'
│   │   │   ├── RecipeEntity.kt         # Tabel 'recipes'
│   │   │   ├── RecipeIngredientEntity.kt # Tabel 'recipe_ingredients'
│   │   │   └── relation/
│   │   │       └── RecipeWithIngredients.kt # Relasi 1-to-N Resep dan Bahan
│   │   └── dao/
│   │       ├── FoodDao.kt              # Operasi CRUD inventaris
│   │       ├── ActionLogDao.kt         # Operasi log riwayat transaksi
│   │       └── RecipeDao.kt            # Operasi baca resep & bahan
│   └── repository/
│       ├── FoodRepository.kt           # Interface repository makanan
│       ├── FoodRepositoryImpl.kt       # Implementasi FoodRepository + database.withTransaction
│       ├── RecipeRepository.kt         # Interface repository resep
│       ├── RecipeRepositoryImpl.kt     # Implementasi RecipeRepository + matching
│       ├── HistoryRepository.kt        # Interface repository riwayat aksi
│       └── HistoryRepositoryImpl.kt    # Implementasi HistoryRepository
│
├── domain/                             # Logika Bisnis Murni (Plain Kotlin)
│   ├── model/
│   │   ├── FoodItem.kt                 # Model representasi inventaris
│   │   ├── PriorityStatus.kt           # Enum status prioritas (CRITICAL, WARNING, SAFE, LONG_LASTING)
│   │   ├── StorageLocation.kt          # Enum lokasi penyimpanan
│   │   ├── FoodCategory.kt             # Enum 7 kategori makanan baku
│   │   ├── FoodUnit.kt                 # Enum 9 satuan baku
│   │   ├── ActionType.kt               # Enum tipe tindakan konsumsi/buang/donasi
│   │   ├── Recipe.kt                   # Model resep domain
│   │   └── RecipeMatchStatus.kt        # Enum kesiapan resep (CAN_COOK, MISSING_SOME, INSPIRATION)
│   └── logic/
│       ├── PriorityEngine.kt           # Mesin penentu prioritas bahan (BR-01)
│       ├── RecipeMatcher.kt            # Mesin pencocokan resep (BR-07)
│       └── ImpactCalculator.kt         # Kalkulator statistik & finansial (BR-10, BR-11)
│
└── ui/                                 # Lapisan Antarmuka Jetpack Compose
    ├── theme/
    │   ├── Color.kt                    # Definisi palet warna Material 3
    │   ├── Theme.kt                    # SisaSayangTheme (Dukungan Light/Dark Mode)
    │   └── Type.kt                     # Tipografi teks
    ├── navigation/
    │   ├── Screen.kt                   # Definisi rute sealed class
    │   └── NavGraph.kt                 # NavHost dan composable route mapping
    ├── components/                     # Komponen UI yang Digunakan Ulang
    │   ├── PriorityBadge.kt            # Lencana visual Kritis/Perhatian/Aman
    │   ├── FoodCard.kt                 # Kartu item makanan dalam daftar
    │   ├── ConfirmActionDialog.kt      # Dialog konfirmasi konsumsi/buang/donasi
    │   ├── PartialQuantityDialog.kt    # Dialog input kuantitas parsial
    │   └── EmptyStateView.kt           # Tampilan saat data kosong
    └── screens/                        # Layar Antarmuka Utama
        ├── home/
        │   ├── HomeScreen.kt           # Layar dasbor ringkasan
        │   └── HomeViewModel.kt        # ViewModel data dasbor
        ├── inventory/
        │   ├── InventoryScreen.kt      # Layar daftar inventaris aktif
        │   └── InventoryViewModel.kt   # ViewModel inventaris & filter
        ├── addedit/
        │   ├── AddEditFoodScreen.kt    # Layar formulir tambah/edit bahan
        │   └── AddEditFoodViewModel.kt # ViewModel validasi & simpan bahan
        ├── detail/
        │   ├── FoodDetailScreen.kt     # Layar rincian bahan makanan
        │   └── FoodDetailViewModel.kt  # ViewModel aksi bahan tunggal
        ├── rescue/
        │   ├── RescueMealScreen.kt     # Layar daftar resep penyelamat
        │   ├── RecipeDetailScreen.kt   # Layar detail resep & langkah memasak
        │   └── RescueViewModel.kt      # ViewModel pencocokan & eksekusi masak
        └── history/
            ├── HistoryScreen.kt        # Layar buku log riwayat
            └── HistoryViewModel.kt     # ViewModel riwayat konsumsi/pembuangan
```

---

## 10. Batasan Arsitektur dan Panduan Masa Depan

1. **Ketiadaan Firebase & Gemini API di Versi Awal**:
   Arsitektur sengaja **tidak menyediakan** kelas sinkronisasi awan, listener Firestore, atau pemanggil API generatif daring. Seluruh data layer bersifat luring penuh. Jika di masa mendatang (v2.0) dosen atau pemangku kepentingan mewajibkan fitur tersebut:
   - Firebase Firestore dapat ditambahkan sebagai `RemoteDataSource` baru di bawah `data/remote/`.
   - `FoodRepositoryImpl` dapat diubah untuk mengoordinasikan sinkronisasi antara Room (sebagai *Single Source of Truth*) dan Firestore.
2. **Ketiadaan Konversi Satuan Otomatis**:
   Sistem tidak melakukan tebakan otomatis antara satuan berat ('gram'/'kg') dan satuan hitung ('butir'/'buah'). Semua operasi penyesuaian porsi pada resep dilakukan melalui dialog konfirmasi manual pengguna sebelum stok dipotong.

---
*Dokumen Arsitektur ini menjadi rujukan teknis resmi bagi penyusunan skema basis data dan rencana implementasi.*
