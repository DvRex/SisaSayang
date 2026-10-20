# Desain Basis Data SisaSayang v1.0

> **Dokumen Teknis:** Spesifikasi Skema Basis Data Relasional Lokal (Room / SQLite)  
> **Status Dokumen:** Siap Ditinjau (*Ready for Technical Review*)  
> **Versi:** 1.0.2  
> **Tanggal Rilis:** 15 Oktober 2026  
> **Aplikasi Referensi:** SisaSayang v1.0 (Android Asli - Kotlin & Room)  
> **Dokumen Induk:** [`docs/01-product/PRD.md`](../01-product/PRD.md) | [`docs/02-technical/ARCHITECTURE.md`](ARCHITECTURE.md)

---

## 1. Gambaran Umum Sistem Basis Data

Basis data aplikasi **SisaSayang** dirancang menggunakan **Room Persistence Library (berbasis SQLite)** bawaan platform Android. Seluruh struktur tabel, relasi, dan kueri dioptimalkan untuk berjalan **100% luring (*offline-first*)** di ruang penyimpanan privat internal perangkat pengguna (*internal app sandbox storage*).

### Karakteristik Utama:
- **Nama Berkas Basis Data**: `sisasayang_database.db`
- **Tingkat Kompatibilitas**: SQLite 3.x (Didukung Android SDK 24 s.d. 37+)
- **Sifat Transaksional**: ACID (*Atomicity, Consistency, Isolation, Durability*) penuh menggunakan `database.withTransaction` atau `@Transaction` untuk menjamin konsistensi stok dan buku log riwayat transaksi.
- **Kemandirian**: Tidak memiliki ketergantungan pada koneksi jaringan, Firebase Firestore, maupun sinkronisasi awan eksternal pada versi 1.0.

---

## 2. Diagram Relasi Entitas (*Entity-Relationship Diagram*)

```mermaid
erDiagram
    FOODS ||--o{ ACTION_LOGS : "mencatat mutasi / riwayat (CASCADE on manual delete)"
    RECIPES ||--|{ RECIPE_INGREDIENTS : "memiliki daftar bahan (CASCADE on recipe delete)"
    RECIPES ||--o{ ACTION_LOGS : "dijadikan rujukan masak (SET NULL on recipe delete)"

    FOODS {
        INTEGER id PK "Auto Increment"
        TEXT name "Nama bahan (2-50 char)"
        TEXT category "Enum kategori bahan"
        REAL initial_quantity "Kuantitas awal saat pertama dicatat"
        REAL quantity "Jumlah kuantitas saat ini (desimal >= 0)"
        TEXT unit "Satuan baku"
        TEXT storage_location "Enum lokasi simpan"
        INTEGER entry_date "Epoch millis tanggal beli"
        INTEGER expiry_date "Epoch millis tanggal exp (nullable)"
        INTEGER purchase_price "Nominal Rupiah awal (nullable, NULL vs 0L dibedakan)"
        INTEGER allocated_price "Akumulasi rupiah teralokasi (default 0)"
        TEXT notes "Catatan tambahan (nullable)"
        INTEGER is_archived "0 = Aktif, 1 = Terarsip / Stok Habis"
        INTEGER created_at "Epoch millis pembuatan data"
        INTEGER updated_at "Epoch millis perubahan data"
    }

    ACTION_LOGS {
        INTEGER id PK "Auto Increment"
        INTEGER food_id FK "Referensi ke foods.id (CASCADE)"
        TEXT food_name "Snapshot nama makanan saat aksi"
        TEXT action_type "Tipe aksi (CONSUME, WASTE, DONATE, RECIPE)"
        REAL quantity "Jumlah kuantitas yang dipotong"
        TEXT unit "Satuan aksi"
        INTEGER financial_impact "Nominal rupiah terpengaruh (nullable: NULL jika tanpa harga, 0L jika gratis)"
        TEXT reason "Alasan aksi (nullable)"
        INTEGER recipe_id FK "Referensi ke recipes.id (SET NULL)"
        INTEGER timestamp "Epoch millis waktu aksi"
    }

    RECIPES {
        INTEGER id PK "Auto Increment"
        TEXT title "Nama masakan"
        TEXT description "Penjelasan ringkas masakan kos"
        INTEGER servings "Porsi standar"
        INTEGER prep_time_minutes "Estimasi waktu masak (menit)"
        TEXT instructions_json "Langkah memasak dalam format JSON"
    }

    RECIPE_INGREDIENTS {
        INTEGER id PK "Auto Increment"
        INTEGER recipe_id FK "Referensi ke recipes.id (CASCADE)"
        TEXT ingredient_name "Nama bahan untuk pencocokan"
        REAL required_quantity "Kuantitas kebutuhan resep"
        TEXT unit "Satuan kebutuhan resep"
        INTEGER is_primary "1 = Bahan Utama, 0 = Bahan Pelengkap"
    }
```

---

## 3. Spesifikasi Rinci Entitas Room (*Table Schema*)

### 3.1 Tabel `foods` (Entitas Bahan Makanan)
Menyimpan seluruh catatan persediaan bahan makanan, baik yang masih aktif dalam inventaris maupun yang sudah terarsip karena stok habis (BR-05).

| Kolom Database | Tipe Data SQLite | Tipe Data Kotlin | Keterangan & Batasan Validasi |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Long` | **Primary Key**, `autoGenerate = true`. |
| `name` | `TEXT` | `String` | **NOT NULL**. Nama bahan makanan (2–50 karakter). |
| `category` | `TEXT` | `String` / Enum | **NOT NULL**. Kategori bahan baku (lihat Bagian 4.1). |
| `initial_quantity` | `REAL` | `Double` | **NOT NULL**. Kuantitas awal saat pertama kali dicatat ($\gt 0$). Dijadikan penyebut basis pembagian proporsional finansial (BR-03, BR-11). |
| `quantity` | `REAL` | `Double` | **NOT NULL**. Kuantitas persediaan saat ini ($\ge 0$, presisi 2 desimal, tidak boleh negatif). |
| `unit` | `TEXT` | `String` / Enum | **NOT NULL**. Satuan baku (lihat Bagian 4.2). |
| `storage_location` | `TEXT` | `String` / Enum | **NOT NULL**. Lokasi penyimpanan (lihat Bagian 4.3). |
| `entry_date` | `INTEGER` | `Long` | **NOT NULL**. Tanggal masuk/beli dalam milidetik (Epoch millis). Tidak boleh di masa depan. |
| `expiry_date` | `INTEGER` | `Long?` | **NULLABLE**. Tanggal kedaluwarsa resmi jika diketahui. Disimpan `NULL` jika tidak disetel. |
| `purchase_price` | `INTEGER` | `Long?` | **NULLABLE**. Estimasi harga beli total dalam Rupiah.<br>- Disimpan `NULL` jika dikosongkan/tidak diisi (BR-02).<br>- Disimpan `0L` jika diisi Rp0 (misal: makanan gratis/hadiah/pemberian).<br>**Perbedaan antara `NULL` dan `0L` dijaga ketat di seluruh sistem.** |
| `allocated_price` | `INTEGER` | `Long` | **NOT NULL**, Default `0`. Akumulasi nominal rupiah yang sudah dialokasikan ke entri log transaksi dari item ini. Untuk item dengan `purchase_price == 0L` atau `NULL`, nilainya tetap `0L`. |
| `notes` | `TEXT` | `String?` | **NULLABLE**. Catatan tambahan (maksimal 150 karakter). |
| `is_archived` | `INTEGER` | `Boolean` | **NOT NULL**, Default `0` (`false`). Bernilai `1` (`true`) jika kuantitas mencapai 0 (BR-05). |
| `created_at` | `INTEGER` | `Long` | **NOT NULL**. Waktu pencatatan awal (Epoch millis). |
| `updated_at` | `INTEGER` | `Long` | **NOT NULL**. Waktu perubahan data terakhir (Epoch millis). |

- **Indeks Database**:
  - `CREATE INDEX index_foods_is_archived ON foods(is_archived);` (Mempercepat kueri filter bahan aktif).
  - `CREATE INDEX index_foods_storage_location ON foods(storage_location);` (Mempercepat filter tab lokasi simpan).

---

### 3.2 Tabel `action_logs` (Entitas Log Riwayat Transaksi)
Menyimpan jejak permanen seluruh tindakan konsumsi, pembuangan, donasi, atau pemakaian bahan untuk resep masakan. Log ini menjadi sumber kebenaran (*Single Source of Truth*) untuk dasbor wawasan dan perhitungan finansial (BR-10, BR-11).

| Kolom Database | Tipe Data SQLite | Tipe Data Kotlin | Keterangan & Batasan Validasi |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Long` | **Primary Key**, `autoGenerate = true`. |
| `food_id` | `INTEGER` | `Long?` | **NULLABLE**. Kunci asing merujuk ke `foods.id`. Diberi aturan `ForeignKey.CASCADE` (lihat analisis Bagian 6.3). |
| `food_name` | `TEXT` | `String` | **NOT NULL**. Salinan (*snapshot*) teks nama bahan makanan saat aksi dilakukan. |
| `action_type` | `TEXT` | `String` / Enum | **NOT NULL**. Jenis aksi (lihat Bagian 4.4). |
| `quantity` | `REAL` | `Double` | **NOT NULL**. Jumlah kuantitas yang dipotong pada transaksi ini ($\gt 0$). |
| `unit` | `TEXT` | `String` | **NOT NULL**. Satuan kuantitas saat transaksi. |
| `financial_impact` | `INTEGER` | `Long?` | **NULLABLE**. Estimasi nominal Rupiah proporsional yang terselamatkan atau terbuang:<br>- Bernilai `NULL` jika item asalnya tidak memiliki data harga (`purchase_price == null`).<br>- Bernilai `0L` jika item asalnya berharga Rp0 (`purchase_price == 0L`).<br>- Bernilai $\gt 0L$ jika item asalnya memiliki harga positif proporsional. |
| `reason` | `TEXT` | `String?` | **NULLABLE**. Keterangan tambahan (misal: "Basi berjamur", "Diberikan ke teman kos sebelah"). |
| `recipe_id` | `INTEGER` | `Long?` | **NULLABLE**. Kunci asing merujuk ke `recipes.id` dengan aturan `ForeignKey.SET_NULL` jika aksi dilakukan melalui Rescue Meal. |
| `timestamp` | `INTEGER` | `Long` | **NOT NULL**. Waktu pencatatan transaksi (Epoch millis). |

- **Indeks Database**:
  - `CREATE INDEX index_action_logs_timestamp ON action_logs(timestamp DESC);` (Mempercepat pemuatan riwayat kronologis).
  - `CREATE INDEX index_action_logs_action_type ON action_logs(action_type);` (Mempercepat kalkulasi agregasi statistik).
  - `CREATE INDEX index_action_logs_food_id ON action_logs(food_id);` (Mempercepat kaskade dan kueri terkait item).

---

### 3.3 Tabel `recipes` (Entitas Katalog Resep Lokal)
Menyimpan direktori resep masakan penyelamat khas anak kos yang tertanam langsung (*pre-populated*) pada perangkat pengguna.

| Kolom Database | Tipe Data SQLite | Tipe Data Kotlin | Keterangan & Batasan Validasi |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Long` | **Primary Key**, `autoGenerate = true`. |
| `title` | `TEXT` | `String` | **NOT NULL**. Nama resep masakan (misal: "Nasi Goreng Penyelamat"). |
| `description` | `TEXT` | `String` | **NOT NULL**. Penjelasan singkat resep dan tips memasak hemat kos. |
| `servings` | `INTEGER` | `Int` | **NOT NULL**. Jumlah porsi standar (misal: 1 atau 2 porsi). |
| `prep_time_minutes`| `INTEGER` | `Int` | **NOT NULL**. Perkiraan durasi masak dalam menit (misal: 15 menit). |
| `instructions_json` | `TEXT` | `String` | **NOT NULL**. Rangkaian langkah-langkah memasak yang disimpan dalam format JSON Array string. |

---

### 3.4 Tabel `recipe_ingredients` (Entitas Bahan Kebutuhan Resep)
Menyimpan relasi bahan-bahan yang dibutuhkan oleh setiap resep masakan untuk keperluan algoritma pencocokan (*matching engine*).

| Kolom Database | Tipe Data SQLite | Tipe Data Kotlin | Keterangan & Batasan Validasi |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Long` | **Primary Key**, `autoGenerate = true`. |
| `recipe_id` | `INTEGER` | `Long` | **NOT NULL**. Kunci asing ke `recipes.id` dengan konfigurasi `ForeignKey.CASCADE`. |
| `ingredient_name` | `TEXT` | `String` | **NOT NULL**. Nama baku bahan makanan yang digunakan untuk pencocokan teks bebas (*case-insensitive*) terhadap inventaris. |
| `required_quantity`| `REAL` | `Double` | **NOT NULL**. Takaran bahan yang dibutuhkan untuk porsi resep terkait. |
| `unit` | `TEXT` | `String` | **NOT NULL**. Satuan bahan kebutuhan resep. |
| `is_primary` | `INTEGER` | `Boolean` | **NOT NULL**, Default `1` (`true`). Penanda apakah bahan tersebut merupakan bahan utama masakan (`1`) atau sekadar bumbu/bahan pelengkap (`0`). |

- **Indeks Database**:
  - `CREATE INDEX index_recipe_ingredients_recipe_id ON recipe_ingredients(recipe_id);`

---

## 4. Definisi Nilai Baku dan Enumerasi (*Enumeration Types*)

### 4.1 Kategori Bahan Makanan (`FoodCategory`)
Sesuai PRD FR-INV-001 dan BR-01:
1. `VEGETABLES` ("Sayuran")
2. `FRUITS` ("Buah")
3. `FRESH_PROTEIN` ("Protein Segar - Telur, Daging, Ikan, Tahu, Tempe")
4. `PROCESSED_FOOD` ("Makanan Olahan / Kemasan")
5. `STAPLE_SEASONING` ("Bumbu & Bahan Pokok")
6. `DAIRY` ("Susu & Produk Olahan")
7. `COOKED_LEFTOVER` ("Makanan Matang / Sisa Masak")

### 4.2 Satuan Baku Kuantitas (`FoodUnit`)
Sesuai PRD FR-INV-001 dan OQ-06:
1. `BUTIR` ("butir")
2. `BUAH` ("buah")
3. `IKAT` ("ikat")
4. `BUNGKUS` ("bungkus/pack")
5. `KG` ("kg")
6. `GRAM` ("gram")
7. `LITER` ("liter")
8. `ML` ("ml")
9. `PORSI` ("porsi")

### 4.3 Lokasi Penyimpanan (`StorageLocation`)
Sesuai PRD FR-INV-001:
1. `CHILLER` ("Kulkas Bawah / Chiller")
2. `FREEZER` ("Freezer / Pembeku")
3. `ROOM_TEMP` ("Rak / Suhu Ruang")
4. `AIRTIGHT_CONTAINER` ("Wadah Kedap Udara")

### 4.4 Jenis Tindakan Transaksi (`ActionType`)
Sesuai PRD FR-ACT-001:
1. `CONSUME_FULL` ("Habis Dikonsumsi")
2. `CONSUME_PARTIAL` ("Konsumsi Sebagian")
3. `WASTE_FULL` ("Buang Penuh / Basi")
4. `WASTE_PARTIAL` ("Buang Sebagian Rusak")
5. `DONATE` ("Donasikan / Diberikan ke Teman")
6. `RECIPE_COOK` ("Dimasak Melalui Rescue Meal")

---

## 5. Rincian Data Access Objects (DAO)

### 5.1 `FoodDao`
```kotlin
@Dao
interface FoodDao {
    @Query("SELECT * FROM foods WHERE is_archived = 0 ORDER BY CASE WHEN expiry_date IS NULL THEN 1 ELSE 0 END, expiry_date ASC, entry_date ASC")
    fun getActiveFoodsFlow(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE is_archived = 0 AND storage_location = :location ORDER BY CASE WHEN expiry_date IS NULL THEN 1 ELSE 0 END, expiry_date ASC")
    fun getActiveFoodsByLocationFlow(location: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    suspend fun getFoodById(id: Long): FoodEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFood(food: FoodEntity): Long

    @Update
    suspend fun updateFood(food: FoodEntity)

    // Memperbarui kuantitas, nilai teralokasi, dan status arsip secara atomik
    @Query("UPDATE foods SET quantity = :newQuantity, allocated_price = :allocatedPrice, is_archived = :isArchived, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStockAndArchive(id: Long, newQuantity: Double, allocatedPrice: Long, isArchived: Boolean, updatedAt: Long)

    // Menghapus bahan makanan secara permanen (hanya untuk koreksi kesalahan input manual US-INV-04)
    @Query("DELETE FROM foods WHERE id = :id")
    suspend fun deleteFoodById(id: Long)
}
```

### 5.2 `ActionLogDao`
```kotlin
@Dao
interface ActionLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActionLog(log: ActionLogEntity): Long

    @Query("SELECT * FROM action_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<ActionLogEntity>>

    @Query("SELECT COUNT(*) FROM action_logs WHERE action_type IN ('CONSUME_FULL', 'CONSUME_PARTIAL', 'DONATE', 'RECIPE_COOK')")
    suspend fun countRescuedActions(): Int

    @Query("SELECT COUNT(*) FROM action_logs WHERE action_type IN ('WASTE_FULL', 'WASTE_PARTIAL')")
    suspend fun countWastedActions(): Int

    // Menghitung akumulasi nominal rupiah terselamatkan (hanya dari log dengan nilai non-null)
    @Query("SELECT COALESCE(SUM(financial_impact), 0) FROM action_logs WHERE action_type IN ('CONSUME_FULL', 'CONSUME_PARTIAL', 'DONATE', 'RECIPE_COOK') AND financial_impact IS NOT NULL")
    suspend fun sumRescuedFinancialValue(): Long

    // Menghitung akumulasi nominal rupiah terbuang
    @Query("SELECT COALESCE(SUM(financial_impact), 0) FROM action_logs WHERE action_type IN ('WASTE_FULL', 'WASTE_PARTIAL') AND financial_impact IS NOT NULL")
    suspend fun sumWastedFinancialValue(): Long

    // Menghitung jumlah transaksi yang memiliki data harga
    // PENTING: Transaksi dengan financial_impact = 0L DIHITUNG (karena 0L IS NOT NULL),
    // sedangkan transaksi dengan financial_impact = NULL DIKECUALIKAN.
    @Query("SELECT COUNT(*) FROM action_logs WHERE financial_impact IS NOT NULL")
    suspend fun countLogsWithFinancialData(): Int
}
```

### 5.3 `RecipeDao`
```kotlin
data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recipe_id"
    )
    val ingredients: List<RecipeIngredientEntity>
)

@Dao
interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipes")
    fun getAllRecipesWithIngredientsFlow(): Flow<List<RecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    suspend fun getRecipeWithIngredientsById(recipeId: Long): RecipeWithIngredients?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<RecipeIngredientEntity>)
}
```

---

## 6. Protokol Konsistensi Mutasi Stok dan Audit Nilai Finansial

### 6.1 Audit Penanganan Nilai Finansial (BR-02, BR-03, BR-11)
Untuk mencegah distorsi data dan memenuhi aturan PRD secara presisi, sistem membedakan secara tegas tiga kondisi harga:

1. **Harga Tidak Diisi (`purchase_price == null`)**:
   - Kolom `purchase_price` bernilai `NULL`.
   - Kolom `financial_impact` pada `action_logs` **wajib bernilai `NULL`**.
   - Transaksi ini **dikecualikan** dari kueri `countLogsWithFinancialData()` (`WHERE financial_impact IS NOT NULL`).
   - Tidak mencemari perhitungan persentase atau rata-rata uang.
2. **Harga Diisi Nol (`purchase_price == 0L`)**:
   - Contoh kasus nyata: Makanan gratis pemberian teman kos, kiriman orang tua, atau jatah konsumsi kepanitiaan kampus.
   - Kolom `purchase_price` bernilai `0L`.
   - Kolom `financial_impact` pada `action_logs` **wajib bernilai `0L` (BUKAN `NULL`)**.
   - Transaksi ini **dihitung** sebagai transaksi berharga valid pada `countLogsWithFinancialData()` karena pengguna secara sadar mengisi angka 0.
   - Nilai finansial akumulasi tetap bertambah Rp0 tanpa menimbulkan galat matematika.
3. **Harga Positif (`purchase_price > 0L`)**:
   - Dihitung secara proporsional berbasis `initial_quantity` ($K_{awal}$):
     $$\text{rawImpact} = \text{round}\left( \frac{K_{aksi}}{K_{awal}} \times \text{purchase\_price} \right)$$
   - Dibatasi oleh plafon alokasi: $\text{sisa\_harga} = \text{purchase\_price} - \text{allocated\_price}$.
   - Transaksi terakhir saat stok mencapai 0 ($K_{sisa} = 0$) mengalokasikan **seluruh sisa harga**, memastikan total nilai transaksi $\equiv \text{purchase\_price}$ tanpa kebocoran pembulatan desimal.

---

### 6.2 Prosedur Mutasi Transaksi Atomik Terpadu
Kode pada lapisan `FoodRepositoryImpl` menggunakan transaksi database:

```kotlin
suspend fun executeStockAction(
    foodId: Long,
    deductedQuantity: Double,
    actionType: ActionType,
    reason: String? = null,
    recipeId: Long? = null
) {
    database.withTransaction {
        // 1. Ambil data item makanan terkini dari SQLite
        val food = foodDao.getFoodById(foodId)
            ?: throw IllegalArgumentException("Bahan makanan dengan ID $foodId tidak ditemukan.")

        // 2. Validasi pencegahan stok negatif secara mutlak
        require(deductedQuantity > 0.0) { "Kuantitas yang dikurangkan harus lebih dari 0." }
        require(deductedQuantity <= food.quantity) { 
            "Kuantitas aksi ($deductedQuantity) melebihi stok yang tersedia (${food.quantity}). Transaksi dibatalkan." 
        }

        // 3. Hitung kuantitas baru dan status pengarsipan
        val remainingQuantity = (food.quantity - deductedQuantity).coerceAtLeast(0.0)
        val isArchived = (remainingQuantity == 0.0)
        val now = System.currentTimeMillis()

        // 4. Hitung alokasi dampak finansial proporsional transparan (BR-02, BR-03, BR-11)
        val financialImpact: Long? = if (food.purchasePrice != null) {
            val sisaHarga = (food.purchasePrice - food.allocatedPrice).coerceAtLeast(0L)
            if (food.purchasePrice == 0L) {
                // Kasus harga Rp0: bernilai 0L (bukan null)
                0L
            } else if (isArchived) {
                // Transaksi terakhir yang menghabiskan stok mengalokasikan seluruh sisa harga
                sisaHarga
            } else {
                // Transaksi parsial dihitung berbasis initial_quantity
                val rawImpact = Math.round((deductedQuantity / food.initialQuantity) * food.purchasePrice)
                rawImpact.coerceAtMost(sisaHarga).coerceAtLeast(0L)
            }
        } else {
            // Kasus harga tidak diisi: bernilai null (BR-02)
            null
        }

        val newAllocatedPrice = food.allocatedPrice + (financialImpact ?: 0L)

        // 5. Perbarui baris tabel foods
        foodDao.updateStockAndArchive(
            id = food.id,
            newQuantity = remainingQuantity,
            allocatedPrice = newAllocatedPrice,
            isArchived = isArchived,
            updatedAt = now
        )

        // 6. Tulis entri log transaksi baru ke tabel action_logs
        val log = ActionLogEntity(
            foodId = food.id,
            foodName = food.name, // Snapshot nama bahan
            actionType = actionType.name,
            quantity = deductedQuantity,
            unit = food.unit,
            financialImpact = financialImpact,
            reason = reason,
            recipeId = recipeId,
            timestamp = now
        )
        actionLogDao.insertActionLog(log)
    }
}
```

---

### 6.3 Analisis Konflik Aturan: Penghapusan Manual vs Pengarsipan Otomatis
Terdapat perbedaan penting antara kebutuhan produk di PRD dan implementasi kunci asing database yang harus dijelaskan secara transparan:

- **Ketentuan PRD**:
  - **US-INV-04 (AC-INV-04 Skenario 2)**: *"item dihapus dari basis data dan tidak lagi muncul di layar inventaris maupun riwayat statistik."*
  - **BR-06 Poin 3**: *"Transaksi riwayat yang sudah terjadi di masa lalu tidak diubah (immutable history), kecuali item tersebut dihapus total oleh pengguna (maka seluruh transaksi terkait ikut dihapus sesuai konfirmasi pengguna)."*
- **Resolusi Desain Teknis**:
  - **Penghapusan Manual (US-INV-04)**: Bertujuan membersihkan data duplikat atau data uji coba yang salah dimasukkan. Kunci asing pada tabel `action_logs` dikonfigurasi dengan `ForeignKey.CASCADE`. Ketika pengguna menghapus item makanan secara manual, seluruh catatan transaksi terkait pada tabel `action_logs` **ikut terhapus otomatis**. Hal ini menjamin riwayat statistik kembali bersih tanpa mencemari metrik bulanan pengguna.
  - **Pengarsipan Otomatis (BR-05)**: Terjadi saat bahan habis dikonsumsi secara wajar ($K_{sisa} = 0$). Baris data di tabel `foods` **tidak dihapus**, melainkan diberi tanda `is_archived = 1`. Baris di `action_logs` tetap utuh. Item tidak muncul di inventaris aktif, namun seluruh statistik konsumsi, penghematan, dan penyelamatan makanan tetap tercatat permanen.

---

### 6.4 Penanganan Koreksi Stok Fisik Manual (BR-06 & US-INV-03)
Ketika pengguna mengedit persediaan bahan makanan melalui formulir Edit (US-INV-03):
1. **Koreksi Kuantitas Sebelum Terjadi Transaksi (`allocated_price == 0L`)**:
   - Jika item belum pernah mengalami transaksi aksi konsumsi/pembuangan, pengubahan kuantitas dianggap sebagai perbaikan kesalahan ketik saat input awal.
   - Nilai `quantity` diperbarui ke nilai baru.
   - Nilai `initial_quantity` **ikut diperbarui** menjadi nilai baru yang sama.
   - Jika `purchase_price` ikut diedit, nilai baru disimpan (tetap mengikuti aturan: `null` jika dikosongkan, `0L` jika Rp0, atau nominal positif).
2. **Koreksi Kuantitas Setelah Terjadi Transaksi Parsial (`allocated_price > 0L`)**:
   - Jika pengguna menemukan selisih fisik di kulkas (misal: telur pecah di luar pencatatan aplikasi) dan mengoreksi stok saat ini:
   - Nilai `quantity` diperbarui menjadi stok fisik terkini.
   - Nilai `initial_quantity` **tidak diubah** agar catatan proporsional transaksi masa lalu tidak terdistorsi (*immutable history* sesuai BR-06 Poin 3).
   - Nilai `allocated_price` tetap mempertahankan total rupiah yang telah dibukukan sebelumnya.
   - Sisa kuantitas fisik yang baru akan menyerap sisa plafon harga ($\text{purchase\_price} - \text{allocated\_price}$) pada transaksi mendatang.
3. **Peniadaan Log Transaksi Fiktif**:
   - Sesuai PRD BR-06 Poin 2, koreksi stok fisik melalui formulir edit murni memperbarui tabel `foods` dan **tidak menghasilkan entri aksi fiktif** pada tabel `action_logs`.

---

## 7. Data Awal Bawaan (*Seed Data* 8 Resep Rescue Meal)

Saat berkas basis data pertama kali dibuat pada perangkat pengguna (`RoomDatabase.Callback.onCreate`), sistem secara otomatis menyuntikkan 8 resep masakan lokal terkurasi khas anak kos:

### Rincian 8 Resep Bawaan:
1. **Nasi Goreng Penyelamat Kos**
   - *Porsi*: 1 porsi | *Waktu*: 15 menit
   - *Bahan Utama*: Nasi Putih (1 porsi), Telur Ayam (1 butir), Bawang Merah (2 buah)
   - *Bahan Pelengkap*: Minyak Goreng (20 ml), Kecap Manis (15 ml), Cabai Rawit (3 buah)
2. **Telur Dadar Sayur Campur**
   - *Porsi*: 1 porsi | *Waktu*: 10 menit
   - *Bahan Utama*: Telur Ayam (2 butir), Kol / Sawi (1 porsi)
   - *Bahan Pelengkap*: Bawang Merah (1 buah), Daun Bawang (1 buah), Garam (1 gram)
3. **Tumis Tahu Tauge Saus Tiram**
   - *Porsi*: 2 porsi | *Waktu*: 15 menit
   - *Bahan Utama*: Tahu Putih (3 buah), Tauge (1 bungkus)
   - *Bahan Pelengkap*: Bawang Putih (2 buah), Saus Tiram (15 ml), Cabai Merah (2 buah)
4. **Omelet Mi Instan Sayur**
   - *Porsi*: 1 porsi | *Waktu*: 12 menit
   - *Bahan Utama*: Mi Instan (1 bungkus), Telur Ayam (1 butir), Sawi Hijau (1 ikat)
   - *Bahan Pelengkap*: Minyak Goreng (15 ml)
5. **Sup Telur Tomat Sederhana**
   - *Porsi*: 1 porsi | *Waktu*: 15 menit
   - *Bahan Utama*: Telur Ayam (2 butir), Tomat (2 buah)
   - *Bahan Pelengkap*: Bawang Putih (2 buah), Daun Bawang (1 buah), Garam (1 gram)
6. **Tahu Tempe Orek Kecap Manis**
   - *Porsi*: 2 porsi | *Waktu*: 20 menit
   - *Bahan Utama*: Tempe (1 bungkus), Tahu Putih (2 buah)
   - *Bahan Pelengkap*: Kecap Manis (30 ml), Bawang Merah (3 buah), Cabai Rawit (5 buah)
7. **Tumis Sawi Putih Bakso**
   - *Porsi*: 2 porsi | *Waktu*: 15 menit
   - *Bahan Utama*: Sawi Putih (1 ikat), Bakso / Sosis (4 buah)
   - *Bahan Pelengkap*: Bawang Putih (2 buah), Garam (1 gram), Minyak Goreng (15 ml)
8. **Nasi Gila Sosis Telur Anak Kos**
   - *Porsi*: 1 porsi | *Waktu*: 15 menit
   - *Bahan Utama*: Nasi Putih (1 porsi), Sosis (2 buah), Telur Ayam (1 butir)
   - *Bahan Pelengkap*: Saus Sambal (15 ml), Bawang Merah (2 buah), Minyak Goreng (15 ml)

---

## 8. Strategi Migrasi Basis Data (*Database Migration Strategy*)

- **Versi 1.0 (Rilis Perdana Perkuliahan)**: Skema awal tabel `foods`, `action_logs`, `recipes`, dan `recipe_ingredients` diinisialisasi sebagai Basis Data Versi 1 (`version = 1`).
- **Prinsip Migrasi Aman**:
  - Dilarang keras menggunakan `fallbackToDestructiveMigration()` pada lingkungan produksi/pengujian penilaian, karena akan menghapus seluruh data catatan pengguna saat skema dinaikkan.
  - Untuk versi selanjutnya (v1.1 atau penambahan fitur foto/catatan baru), pengembang diwajibkan menuliskan objek `Migration(1, 2)` eksplisit yang memuat pernyataan SQL `ALTER TABLE`.

---
*Dokumen Desain Basis Data ini menjadi panduan tunggal implementasi entitas, DAO, dan callback SQLite pada SisaSayang v1.0.*
