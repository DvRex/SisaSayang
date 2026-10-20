# Rencana Implementasi Bertahap SisaSayang v1.0

> **Dokumen Teknis:** Panduan Eksekusi Pengembangan Perangkat Lunak Bertahap  
> **Status Dokumen:** Siap Ditinjau (*Ready for Technical Review*)  
> **Status Pekerjaan Implementasi:** **Tahap A Selesai (*Stage A Completed*) | Tahap B–E Belum Dimulai**  
> **Versi:** 1.0.1  
> **Tanggal Rilis:** 15 Oktober 2026  
> **Aplikasi Referensi:** SisaSayang v1.0 (Android Asli - Kotlin & Jetpack Compose)  
> **Dokumen Induk:** [`docs/01-product/PRD.md`](../01-product/PRD.md) | [`docs/02-technical/ARCHITECTURE.md`](ARCHITECTURE.md) | [`docs/02-technical/DATABASE_DESIGN.md`](DATABASE_DESIGN.md)

---

## 1. Pendekatan dan Strategi Eksekusi

Rencana implementasi ini dirancang agar mahasiswa pengembang dapat membangun aplikasi **SisaSayang v1.0** secara bertahap, terukur, dan aman dari kegagalan integrasi. Setiap tahapan menghasilkan keluaran yang dapat langsung diuji dan didemonstrasikan sebelum melangkah ke tahapan berikutnya.

> **Catatan Status:** Tahap A telah selesai diimplementasikan dan diverifikasi lulus pengujian unit serta proses build APK. Tahap B–E tetap berstatus `[ ]` (belum dimulai) sesuai prinsip implementasi bertahap.

```mermaid
flowchart LR
    A["Tahap A\nFondasi & CRUD\n[Selesai]"] --> B["Tahap B\nMesin Prioritas\n[Belum Dimulai]"]
    B --> C["Tahap C\nRescue Meal\n[Belum Dimulai]"]
    C --> D["Tahap D\nRiwayat & Aksi Stok\n[Belum Dimulai]"]
    D --> E["Tahap E\nDasbor & Penyelesaian\n[Belum Dimulai]"]
```

---

## 2. Tahap A — Fondasi Arsitektur & CRUD Inventaris
**Status Tahap:** `Selesai (Completed)`

### 2.1 Tujuan & Sasaran
Membangun kerangka dasar aplikasi Android, mengonfigurasi pustaka inti (Room, Navigation Compose, Coroutines), mendirikan struktur paket yang bersih, serta menyelesaikan fungsionalitas CRUD (*Create, Read, Update, Delete*) inventaris bahan makanan lokal dengan persistensi SQLite.

### 2.2 Dependensi Prasyarat
- Android Studio Ladybug / Koala atau versi lebih baru.
- JDK 17 atau JDK 21 terpasang.
- Modul `app/build.gradle.kts` dengan Compose diaktifkan.

### 2.3 Rincian Pekerjaan (*Breakdown Tasks*)
1. **Konfigurasi Dependensi Proyek**:
   - Menambahkan pustaka Room (`androidx.room:room-runtime`, `androidx.room:room-ktx`, `androidx.room:room-compiler`).
   - Menambahkan Navigation Compose (`androidx.navigation:navigation-compose`).
   - Menambahkan ViewModel Compose (`androidx.lifecycle:lifecycle-viewmodel-compose`).
2. **Pembuatan Struktur Paket**:
   - Membentuk hierarki direktori `data/`, `domain/`, `ui/`, dan `di/` sesuai spesifikasi `ARCHITECTURE.md`.
3. **Penyusunan Entitas & DAO Inventaris**:
   - Membuat `FoodEntity.kt` untuk tabel `foods` (termasuk kolom `initial_quantity` dan `allocated_price`).
   - Membuat `FoodDao.kt` dengan kueri CRUD dasar dan filter lokasi simpan.
   - Membuat `AppDatabase.kt` sebagai kelas turunan `RoomDatabase`.
4. **Implementasi Manual Dependency Injection**:
   - Membuat `AppContainer.kt` dan mengintegrasikannya dengan `SisaSayangApplication.kt`.
   - Membuat `FoodRepository.kt` dan `FoodRepositoryImpl.kt`.
5. **Navigasi Dasar & Kerangka Antarmuka**:
   - Menyusun `Screen.kt` (rute sealed class).
   - Menyusun `NavGraph.kt` dan Scaffold dengan Bottom Navigation Bar (Home, Inventory, Rescue Meal, History).
6. **Layar Formulir Tambah/Ubah & Daftar Inventaris**:
   - Membangun `AddEditFoodScreen.kt` dengan validasi input (FR-INV-001, BR-09).
   - Membangun `InventoryScreen.kt` dengan daftar kartu bahan dan filter tab lokasi simpan (FR-INV-002, FR-INV-006).
   - Membangun dialog konfirmasi penghapusan manual (FR-INV-005, US-INV-04).

### 2.4 Kriteria Penerimaan (*Acceptance Criteria*)
- [x] Pengguna dapat menyimpan bahan makanan baru ke dalam SQLite dengan mengisi hanya kolom wajib (Nama, Kategori, Jumlah, Satuan, Lokasi Simpan, Tanggal Masuk) dalam waktu singkat.
- [x] Input angka desimal (misal 2.5 kg) tersimpan secara presisi tanpa pembulatan integer paksa.
- [x] Kolom harga opsional tersimpan `NULL` jika dikosongkan (bukan 0), dan `0L` jika dipilih gratis.
- [x] Tab filter lokasi simpan (Semua, Chiller, Freezer, Suhu Ruang, Wadah Kedap) menyaring daftar inventaris seketika.
- [x] Menghapus item memunculkan dialog konfirmasi dan menghapus baris dari database secara bersih.
- [x] Data tetap utuh saat aplikasi ditutup paksa dan dibuka kembali (*persistence check* via SQLite Room).

### 2.5 Prosedur Pengujian & Verifikasi
- **Unit Test**: `FoodInputValidatorTest` (20 kasus uji validasi nama, kuantitas satuan diskrit vs metrik, tanggal masuk, tanggal exp, harga null vs 0L vs positif, catatan).
- **Unit Test**: `FoodItemTest` (6 kasus uji formatting kuantitas, format rupiah, dan pemetaan domain-entity).
- **Unit Test**: `FoodRepositoryTest` (5 kasus uji simpan, kueri aktif, filter lokasi, pembaruan, dan penghapusan).
- **Build Verification**: `compileDebugKotlin`, `testDebugUnitTest` (32 tes lulus, 0 gagal), dan `assembleDebug` (APK sukses dibentuk).

---

## 3. Tahap B — Mesin Prioritas Deterministik
**Status Tahap:** `Belum Dimulai (Not Started)`

### 3.1 Tujuan & Sasaran
Mengintegrasikan algoritma lokal penentu urgensi bahan makanan tanpa bergantung pada layanan eksternal, membedakan bahan bertanggal kedaluwarsa pasti versus estimasi umur simpan kategori, serta mengatur pengurutan baku daftar inventaris.

### 3.2 Dependensi Prasyarat
- Tahap A selesai dan diverifikasi lulus CRUD.

### 3.3 Rincian Pekerjaan (*Breakdown Tasks*)
1. **Model Domain Prioritas**:
   - Membuat enum `PriorityStatus` (`CRITICAL`, `WARNING`, `SAFE`, `LONG_LASTING`).
   - Membuat data class presentasi `FoodItemDisplay` yang menggabungkan entitas dengan status prioritasnya.
2. **Implementasi `PriorityEngine.kt`**:
   - Logika untuk tanggal kedaluwarsa terisi:
     - Sisa hari $\le 1$ atau lewat: `CRITICAL`.
     - Sisa hari 2–3: `WARNING`.
     - Sisa hari $> 3$: `SAFE`.
   - Logika untuk tanggal kedaluwarsa kosong (`null`) berdasarkan estimasi kategori (BR-01):
     - Makanan Matang: Hari 0–1 Aman, Hari 2 Perhatian, Hari 3+ Kritis.
     - Sayur & Buah: Hari 0–2 Aman, Hari 3–4 Perhatian, Hari 5+ Kritis.
     - Protein Segar Chiller: Hari 0–1 Aman, Hari 2 Perhatian, Hari 3+ Kritis.
     - Protein Segar Freezer: 14 hari aman default.
     - Bumbu & Pokok: `LONG_LASTING`.
3. **Komponen Visual UI `PriorityBadge.kt`**:
   - Lencana warna Merah (Kritis), Kuning (Perhatian), Hijau (Aman), dan Abu-abu Netral (Tahan Lama).
   - Menampilkan teks keterangan jelas: *"Tanggal exp tidak disetel — prioritas berdasarkan estimasi umur simpan kategori"* jika tanggal kosong (BR-01 poin 3).
4. **Penerapan Pengurutan Baku (*Default Sort*)**:
   - Memastikan kueri atau ViewModel mengurutkan bahan dengan urutan: Kritis $\rightarrow$ Perhatian $\rightarrow$ Aman $\rightarrow$ Tahan Lama (FR-PRI-003).

### 3.4 Kriteria Penerimaan (*Acceptance Criteria*)
- [ ] Setiap bahan aktif memiliki lencana prioritas yang tepat sesuai aturan BR-01.
- [ ] Bahan berstatus kritis selalu muncul di posisi paling atas pada daftar inventaris.
- [ ] Label pada antarmuka tidak memberikan klaim kepastian higienitas/medis dan memuat disclaimer panduan kasar.

### 3.5 Prosedur Pengujian & Verifikasi
- **Unit Test**: `PriorityEngineTest` dengan skenario tanggal batas:
  - H-1 dari kedaluwarsa $\rightarrow$ Harap Kritis.
  - H+0 dari kedaluwarsa $\rightarrow$ Harap Kritis.
  - H+2 dari kedaluwarsa $\rightarrow$ Harap Perhatian.
  - Sayuran disimpan 5 hari lalu tanpa exp $\rightarrow$ Harap Kritis.
  - Garam dapur tanpa exp $\rightarrow$ Harap Tahan Lama.

---

## 4. Tahap C — Katalog Resep Rescue Meal & Pencocokan Bahan
**Status Tahap:** `Belum Dimulai (Not Started)`

### 4.1 Tujuan & Sasaran
Membangun modul penyelamat makanan yang menampilkan ide resep lokal terkurasi khas anak kos, mencocokkan bahan yang tersedia di inventaris aktif, dan memandu pemotongan stok bahan saat resep dimasak.

### 4.2 Dependensi Prasyarat
- Tahap B selesai (inventaris dan status prioritas bahan telah berfungsi).

### 4.3 Rincian Pekerjaan (*Breakdown Tasks*)
1. **Entitas & DAO Resep**:
   - Membuat `RecipeEntity.kt`, `RecipeIngredientEntity.kt`, dan `RecipeDao.kt`.
   - Mendaftarkan entitas ke `AppDatabase.kt`.
2. **Penyemaian Data Awal (*Seed Data*)**:
   - Membuat callback `RoomDatabase.Callback` untuk menyuntikkan 8 resep anak kos saat database dibuat (Nasi Goreng, Telur Dadar, Tumis Tahu Tauge, Omelet Mie, Sup Telur Tomat, Orek Tempe, Tumis Sawi Bakso, Nasi Gila).
3. **Implementasi `RecipeMatcher.kt`**:
   - Algoritma pencocokan teks nama bahan (*case-insensitive*).
   - Pemilahan 3 tier kesiapan resep:
     - Tier 1: 100% bahan tersedia dalam jumlah cukup.
     - Tier 2: Sebagian besar bahan utama ada, kekurangan maksimal 2 bahan pelengkap.
     - Tier 3: Inspirasi menu (kekurangan lebih dari 2 bahan).
   - Penandaan khusus (*highlight*) untuk resep yang memanfaatkan bahan berstatus Kritis (FR-RES-005).
4. **Layar Antarmuka Rescue Meal**:
   - Membangun `RescueMealScreen.kt` dengan pengelompokan resep berdasarkan tier kesiapan.
   - Membangun `RecipeDetailScreen.kt` yang menampilkan rincian porsi, waktu, daftar bahan (status ada/kurang), dan langkah memasak.
5. **Dialog Konfirmasi Eksekusi Memasak (FR-RES-006)**:
   - Tombol "Masak Menu Ini" menampilkan dialog konfirmasi daftar bahan yang akan dipotong.
   - Pengguna dapat menyesuaikan takaran secara manual sebelum menyetujui pemotongan stok.

### 4.4 Kriteria Penerimaan (*Acceptance Criteria*)
- [ ] Seluruh 8 resep bawaan tampil lengkap beserta takaran dan langkah memasak.
- [ ] Resep dengan seluruh bahan lengkap otomatis berlabel hijau "Bisa Dimasak Sekarang".
- [ ] Resep yang menggunakan bahan kritis mendapat sorotan visual khusus.
- [ ] Stok bahan hanya terpotong setelah pengguna secara eksplisit menekan tombol konfirmasi pada dialog masak (FR-RES-006).

### 4.5 Prosedur Pengujian & Verifikasi
- **Unit Test**: `RecipeMatcherTest` (menguji skenario inventaris kosong, inventaris cocok sebagian, dan inventaris cocok penuh).
- **Instrumented Test**: `RecipeDaoQueryTest` (menguji kueri relasi 1-to-N resep dan bahan).

---

## 5. Tahap D — Pencatatan Aksi, Riwayat, & Konsistensi Stok
**Status Tahap:** `Belum Dimulai (Not Started)`

### 5.1 Tujuan & Sasaran
Menyediakan aksi cepat pada kartu bahan (konsumsi penuh/sebagian, buang penuh/sebagian, donasi), menerapkan aturan pengarsipan otomatis untuk stok yang habis ($K = 0$), menjaga stok tidak pernah bernilai negatif, dan mencatat seluruh mutasi ke dalam buku log riwayat transaksi.

### 5.2 Dependensi Prasyarat
- Tahap C selesai.

### 5.3 Rincian Pekerjaan (*Breakdown Tasks*)
1. **Entitas & DAO Log Riwayat**:
   - Membuat `ActionLogEntity.kt` dan `ActionLogDao.kt`.
   - Mengonfigurasi `AppDatabase.kt` (menambahkan entitas dan relasi foreign key kaskade).
2. **Transaksi Atomik di Repository**:
   - Mengimplementasikan `executeStockAction(...)` pada `FoodRepositoryImpl` dengan anotasi `@Transaction` (memastikan pembacaan, validasi stok cukup, pemotongan stok, pengarsipan jika nol, kalkulasi proporsi finansial aman akumulasi, dan pencatatan log terjadi dalam satu unit transaksi).
3. **Pencegahan Stok Negatif & Audit Nilai Finansial (BR-02, BR-03, BR-11)**:
   - Validasi $K_{aksi} \le K_{saat\_ini}$ (BR-03, BR-04).
   - Perlakuan stok 0: set `is_archived = true`, item otomatis hilang dari inventaris aktif namun tetap tersimpan untuk riwayat (BR-05).
   - Kalkulasi nilai finansial proporsional berbasis `initial_quantity` dan pelacakan `allocated_price` untuk mencegah penggelembungan finansial.
   - **Pembedaan Tegas Nilai Harga**:
     - Jika `purchasePrice == null` (tidak diisi), `financial_impact` disimpan `NULL` (BR-02).
     - Jika `purchasePrice == 0L` (diisi Rp0), `financial_impact` disimpan `0L` (bukan null) dan dihitung sebagai transaksi berharga valid.
4. **Antarmuka Aksi & Layar Riwayat**:
   - Membangun `ConfirmActionDialog.kt` untuk aksi penuh (Habis Dikonsumsi, Buang Makanan, Donasi).
   - Membangun `PartialQuantityDialog.kt` untuk aksi parsial dengan validasi batas maksimal kuantitas.
   - Membangun `HistoryScreen.kt` yang menampilkan daftar kronologis seluruh mutasi bahan beserta waktu, kuantitas, dan estimasi nominal finansial.

### 5.4 Kriteria Penerimaan (*Acceptance Criteria*)
- [ ] Aksi konsumsi sebagian (misal 2 dari 5 butir telur) memperbarui stok aktif menjadi 3 butir secara presisi.
- [ ] Pemotongan yang melebihi kuantitas yang ada ditolak oleh sistem dan memunculkan pesan kesalahan tanpa menghasilkan stok negatif.
- [ ] Akumulasi nilai finansial dari transaksi parsial berulang pada satu item terbukti tidak pernah melebihi harga pembelian awal item.
- [ ] Transaksi dari item dengan harga tidak diisi menghasilkan `financial_impact` bernilai `NULL`.
- [ ] Transaksi dari item dengan harga Rp0 menghasilkan `financial_impact` bernilai `0L` (bukan `NULL`).
- [ ] Bahan dengan sisa stok 0 otomatis terarsip dan tidak lagi muncul di daftar aktif inventaris maupun pencocokan Rescue Meal, namun log riwayatnya tetap utuh.
- [ ] Seluruh transaksi tercatat di layar Riwayat dengan salinan teks nama bahan.

### 5.5 Prosedur Pengujian & Verifikasi
- **Instrumented Test**: `StockMutationTransactionTest` (menguji konsumsi parsial bertahap: stok 10 $\rightarrow$ potong 3 $\rightarrow$ potong 7 $\rightarrow$ verifikasi `is_archived == true` dan `quantity == 0.0`).
- **Unit Test**: `FinancialProportionalTest` (menguji alokasi proporsional rupiah bertahap, akumulasi $\le$ harga total, serta memverifikasi pemisahan perlakuan `purchasePrice == null` menghasilkan `financial_impact == null` vs `purchasePrice == 0L` menghasilkan `financial_impact == 0L`).

---

## 6. Tahap E — Dasbor Refleksi, Pemolesan UI, & Finalisasi Demonstrasi
**Status Tahap:** `Belum Dimulai (Not Started)`

### 6.1 Tujuan & Sasaran
Menuntaskan pilar kelima produk berupa Dasbor Refleksi dan Ringkasan Dampak Finansial/Volume, melengkapi tampilan status kosong (*Empty State*), menerapkan pemolesan visual Material Design 3, serta melakukan pengujian menyeluruh untuk persiapan demonstrasi perkuliahan STI.

### 6.2 Dependensi Prasyarat
- Seluruh Tahap A, B, C, dan D telah selesai dan lulus uji.

### 6.3 Rincian Pekerjaan (*Breakdown Tasks*)
1. **Implementasi `ImpactCalculator.kt`**:
   - Perhitungan rasio penyelamatan: $\frac{N_{selamat}}{N_{selamat} + N_{buang}} \times 100\%$ (BR-10).
   - Perhitungan akumulasi nominal rupiah terselamatkan vs terbuang (BR-02, BR-11).
   - Penanganan pembagian nol / data kosong (menampilkan pesan motivasi, bukan `0%` atau `NaN`).
   - Pembedaan transparansi harga: transaksi dengan `financial_impact == 0L` dimasukkan ke dalam hitungan transaksi berharga, sedangkan transaksi dengan `financial_impact == null` dikecualikan (BR-02).
2. **Layar Dasbor Beranda (`HomeScreen.kt`)**:
   - Kartu ringkasan bahan aktif dan jumlah bahan berstatus kritis hari ini.
   - Tombol pintas cepat menuju daftar bahan kritis dan Rescue Meal.
   - Kartu rasio penyelamatan makanan dengan indikator persentase.
   - Kartu transparansi finansial disertai catatan kaki *"Dihitung dari n transaksi yang memiliki data harga"*.
3. **Komponen Status Kosong (*Empty State View*)**:
   - Menyediakan ilustrasi teks penyemangat yang ramah saat inventaris kosong, riwayat kosong, atau resep belum memiliki bahan (BR-08, NFR-USX-002).
4. **Pemeriksaan Nonfungsional & Pemolesan Antarmuka**:
   - Memastikan bidang sentuh tombol memenuhi minimal 48 x 48 dp (NFR-USX-003).
   - Memastikan aplikasi beroperasi 100% mulus saat mode pesawat aktif (NFR-REL-001).
   - Memastikan tidak ada crash saat rotasi layar atau pembukaan dialog.
5. **Penyusunan Skenario Demonstrasi Pengujian (5–10 Menit)**:
   - Skenario alur utuh: Buka aplikasi $\rightarrow$ Tambah bahan belanjaan $\rightarrow$ Pantau status prioritas $\rightarrow$ Temukan ide masakan $\rightarrow$ Masak resep & potong stok $\rightarrow$ Catat konsumsi/buang sebagian $\rightarrow$ Tinjau dasbor dampak.

### 6.4 Kriteria Penerimaan (*Acceptance Criteria*)
- [ ] Dasbor beranda menampilkan ringkasan bahan aktif dan kritis secara akurat sesuai data SQLite.
- [ ] Nilai rupiah terselamatkan dan terbuang terhitung secara presisi tanpa pembulatan ganda.
- [ ] Transaksi berharga Rp0 (`0L`) terhitung dalam jumlah transaksi berharga pada catatan transparansi dasbor, sedangkan transaksi tanpa harga (`NULL`) dikecualikan.
- [ ] Aplikasi lulus uji operasional 100% luring (mode pesawat tanpa sambungan internet).
- [ ] Seluruh skenario alur nilai utama dapat didemonstrasikan di emulator Android dalam waktu 5–10 menit tanpa kendala teknis.

### 6.5 Prosedur Pengujian & Verifikasi
- **Unit Test**: `ImpactCalculatorTest` (menguji perhitungan rasio dengan berbagai kombinasi log transaksi, serta memverifikasi pemilahan transaksi bernilai 0L vs NULL pada penghitungan jumlah transaksi berharga).
- **Manual Checklist**: Menjalankan skrip demonstrasi terpadu pada emulator Android API 34/35.

---

## 7. Matriks Ketertelusuran Kebutuhan (*Traceability Matrix*)

Tabel ini memetakan seluruh kode kebutuhan dari PRD v1.0.1 ke dalam tahapan teknis implementasi:

| Kode Kebutuhan PRD | Deskripsi Kebutuhan | Tahap Teknis | Komponen Kode Utama |
| :--- | :--- | :---: | :--- |
| **FR-INV-001 s.d. 006** | CRUD Inventaris & Filter Lokasi | **Tahap A** | `FoodEntity`, `FoodDao`, `AddEditFoodScreen`, `InventoryScreen` |
| **FR-PRI-001 s.d. 003** | Klasifikasi Prioritas & Urutan Baku | **Tahap B** | `PriorityEngine`, `PriorityBadge`, `FoodItemDisplay` |
| **FR-RES-001 s.d. 006** | Katalog Resep & Pencocokan Bahan | **Tahap C** | `RecipeEntity`, `RecipeIngredientEntity`, `RecipeMatcher`, `RescueMealScreen` |
| **FR-ACT-001 s.d. 004** | Aksi Konsumsi, Buang, Donasi & Log | **Tahap D** | `ActionLogEntity`, `ActionLogDao`, `FoodRepositoryImpl.@Transaction` |
| **FR-DSH-001 s.d. 003** | Dasbor Ringkasan & Transparansi Rupiah| **Tahap E** | `ImpactCalculator`, `HomeScreen`, `HomeViewModel` |
| **NFR-REL-001 s.d. 003** | Keandalan Luring Penuh & Room SQLite | **Tahap A - E** | `AppDatabase`, `DefaultAppContainer` |
| **BR-01** | Aturan Estimasi Umur Simpan Kategori | **Tahap B** | `PriorityEngine.kt` |
| **BR-02 & BR-11** | Transparansi & Pencegahan Duplikasi Rupiah | **Tahap D & E** | `FoodRepositoryImpl.kt`, `ImpactCalculator.kt` |
| **BR-03 & BR-04** | Validasi Kuantitas Negatif & Aksi Parsial | **Tahap D** | `PartialQuantityDialog`, `FoodRepositoryImpl.kt` |
| **BR-05** | Pengarsipan Otomatis Stok Habis (Stok 0) | **Tahap D** | `FoodDao.updateQuantityAndArchiveStatus` |
| **BR-07** | Pencocokan Resep 3-Tier Kesiapan | **Tahap C** | `RecipeMatcher.kt` |
| **BR-08** | Penanganan Tampilan Status Kosong | **Tahap E** | `EmptyStateView.kt` |
| **BR-09** | Validasi Input Kuantitas, Satuan, Tanggal | **Tahap A** | `AddEditFoodViewModel.kt` |
| **MT-01 s.d. MT-07** | Kriteria Keberhasilan Teknis Objektif | **Tahap A - E** | Rangkaian Unit Test & Instrumented Test |

---
*Rencana Implementasi ini menjadi peta jalan teknis eksekusi kode bagi tim pengembang SisaSayang.*
