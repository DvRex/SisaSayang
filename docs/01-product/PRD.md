# Product Requirements Document (PRD)
# SisaSayang v1.0

> **Slogan:** *"Jangan sampai makanan terbuang sia-sia."*  
> **Kategori:** Mobile Application (Android Asli - Kotlin & Jetpack Compose)  
> **Status Dokumen:** Revisi Tinjauan (Under Review Revision)  
> **Versi:** 1.0.1  
> **Tanggal Rilis Dokumen:** 15 Oktober 2026  
> **Konteks Proyek:** Tugas Perkuliahan Rekayasa Perangkat Lunak / Pengembangan Aplikasi Mobile, Program Studi Sistem dan Teknologi Informasi (STI)

---

## 1. Informasi Dokumen

### 1.1 Riwayat Versi Dokumen
| Versi | Tanggal | Penulis | Deskripsi Perubahan |
| :--- | :--- | :--- | :--- |
| **0.1.0** | 15 Oktober 2026 | Tim Produk SisaSayang | Draf inisiasi analisis masalah, persona pengguna, dan ruang lingkup awal. |
| **0.9.0** | 15 Oktober 2026 | Manajer Produk Senior & Tim STI | Perumusan kebutuhan fungsional, nonfungsional, aturan produk detail, dan kriteria penerimaan. |
| **1.0.0** | 15 Oktober 2026 | Arsitek Produk & Tim STI | Finalisasi dokumen PRD v1.0 untuk acuan implementasi pengembangan v1.0 luring penuh. |
| **1.0.1** | 15 Oktober 2026 | Peninjau Produk Senior | Revisi tinjauan: perbaikan konsistensi, klarifikasi strategi penyimpanan, penajaman aturan prioritas dan estimasi umur simpan. |

### 1.2 Konvensi Kode Identifikasi
Untuk memastikan ketertelusuran (*traceability*) pengujian dan implementasi, dokumen ini menggunakan konvensi kode unik:
- **FR-xxx** : *Functional Requirement* (Kebutuhan Fungsional)
- **NFR-xxx** : *Non-Functional Requirement* (Kebutuhan Nonfungsional)
- **UR-xxx** : *User Requirement* (Kebutuhan Pengguna)
- **US-xxx** : *User Story* (Cerita Pengguna)
- **AC-xxx** : *Acceptance Criteria* (Kriteria Penerimaan)
- **BR-xxx** : *Business / Product Rule* (Aturan Produk & Logika Bisnis)
- **MT-xxx** : *Metric - Technical* (Indikator Keberhasilan Teknis)
- **MU-xxx** : *Metric - User* (Indikator Keberhasilan Pengguna)
- **R-xxx** : *Risk* (Risiko Teridentifikasi)
- **ASUMSI-xxx** : *Assumption* (Asumsi Produk)
- **OQ-xxx** : *Open Question* (Pertanyaan Terbuka / Keputusan Ditunda)

---

## 2. Ringkasan Produk

**SisaSayang** adalah aplikasi Android asli (*native*) berbasis Kotlin dan Jetpack Compose yang dirancang khusus untuk membantu mahasiswa kos dan individu mandiri dalam mengelola persediaan bahan makanan, mengenali prioritas bahan yang mendekati batas simpan, menemukan ide masakan penyelamat (*Rescue Meal*) dari bahan yang ada, serta mencatat kebiasaan konsumsi dan pembuangan makanan secara sadar (*mindful consumption*).

Aplikasi ini beroperasi secara **100% luring (*offline-first*)** tanpa memerlukan pendaftaran akun, autentikasi, server eksternal, maupun dependensi API awan (*cloud*). Seluruh data disimpan dan diproses secara aman di penyimpanan lokal perangkat pengguna.

### Siklus Alur Nilai Inti (*Core Value Loop*):
```
[ Kelola Inventaris ] ──> [ Pantau Prioritas ] ──> [ Temukan Rescue Meal ]
         ▲                                                     │
         │                                                     ▼
[ Refleksi & Wawasan ] <── [ Catat Status ] <── [ Eksekusi Masak/Konsumsi ]
```

---

## 3. Latar Belakang dan Pernyataan Masalah

### 3.1 Latar Belakang Masalah
Bagi mahasiswa perantau yang tinggal di rumah kos atau kontrakan di Indonesia, mengelola bahan makanan harian merupakan tantangan tersendiri:
1. **Fasilitas Penyimpanan Terbatas**: Kulkas bersama berkapasitas mini sering kali penuh sesak, gelap, atau bertumpuk dengan barang penghuni lain. Bahan makanan yang ditaruh di rak kamar atau wadah plastik sering terlupakan.
2. **Dinamika Kegiatan Kuliah**: Jadwal kuliah, praktikum laboratorium, kerja kelompok mendadak, serta ajakan makan di luar membuat rencana memasak yang sudah disusun kerap buyar.
3. **Porsi Belanja yang Tidak Ramah Anak Kos**: Banyak bahan segar di pasar tradisional atau swalayan dijual dalam kemasan atau ikat besar (misal 1 ikat sawi, 1 bungkus tahu isi 10 butir, 500 gram ayam), yang sulit dihabiskan oleh 1 orang dalam 1 kali masak.
4. **Beban Finansial (*Financial Leakage*)**: Makanan yang membusuk dan terpaksa dibuang secara langsung menggerus jatah uang bulanan kiriman orang tua atau hasil kerja paruh waktu.

### 3.2 Pernyataan Masalah (*Problem Statement*)
> *"Pengguna individu dan mahasiswa kos sering kali kehilangan kendali atas bahan makanan yang mereka miliki karena keterbatasan ruang simpan dan ketidakteraturan jadwal, sehingga bahan makanan rusak tanpa disadari, membingungkan saat ingin memasak sendiri, dan menimbulkan pemborosan finansial serta penyesalan emosional akibat makanan terbuang sia-sia."*

### 3.3 Analisis Akar Masalah (*Root Cause Analysis*)
- **Visibilitas Nol**: Pengguna tidak tahu apa saja yang ada di kulkas atau lemari tanpa membongkar fisiknya secara manual.
- **Ketiadaan Estimasi Umur Simpan**: Pengguna awam tidak hafal berapa lama tahu, tempe, atau sayur hijau bertahan di kulkas bawah tanpa tanggal kedaluwarsa tercetak.
- **Kelelahan Keputusan (*Decision Fatigue*)**: Saat lelah pulang kuliah, pengguna bingung: *"Bahan di kulkas cuma ada telur, kol layu, dan saus tiram, bisa dibikin apa?"* Akhirnya pengguna memilih pesan makanan online, sementara bahan di kulkas semakin membusuk.
- **Ketiadaan Umpan Balik Konsumsi**: Pengguna tidak pernah mencatat berapa nominal rupiah yang terbuang sia-sia setiap bulan dari makanan yang dibuang.

### 3.4 Solusi Alternatif yang Ada dan Keterbatasannya
| Solusi Alternatif | Cara Kerja | Keterbatasan untuk Mahasiswa Indonesia |
| :--- | :--- | :--- |
| **Ingatan Sendiri** | Mengandalkan ingatan kepala | Sangat rentan lupa saat tugas kuliah menumpuk; makanan baru disadari saat sudah berbau busuk. |
| **Catatan Teks / WhatsApp / Notion** | Menulis daftar belanja di notes HP | Pasif, tidak memiliki pemilahan prioritas otomatis, tidak menghubungkan bahan dengan ide resep, membosankan untuk diperbarui. |
| **Aplikasi Manajemen Dapur Global** | Aplikasi luar negeri (berbagai aplikasi manajemen dapur internasional) | Membutuhkan pendaftaran akun, sebagian berbayar/langganan, berbasis bahan Barat (misal: asparagus, kale, oat milk), dan antarmuka terlalu rumit. |

*Catatan: Perbandingan ini bersifat ilustratif berdasarkan karakteristik umum aplikasi sejenis, bukan hasil analisis kompetitif formal.*

### 3.5 Alasan Hambatan Adopsi (*Friction*) & Strategi Mitigasi
- **Hambatan 1: Malas input data (terlalu banyak field).**  
  *Mitigasi:* Hanya 3 kolom yang wajib diisi (Nama, Kategori, Jumlah). Kolom tanggal kedaluwarsa, harga, dan catatan bersifat opsional.
- **Hambatan 2: Malu atau tertekan saat membuang makanan.**  
  *Mitigasi:* Tidak ada nada menghakimi pada antarmuka. Bahasa aplikasi bersifat empatik dan membangun kesadaran (*mindfulness*).
- **Hambatan 3: Khawatir aplikasi lambat atau boros memori/kuota.**  
  *Mitigasi:* 100% luring, ukuran aplikasi sangat ringan (*compact*), tanpa pemindaian AI berat di v1.

---

## 4. Visi Produk

> **Visi:**  
> Menjadi sahabat digital harian yang paling praktis, ringan, dan menyenangkan bagi anak kos serta individu mandiri di Indonesia dalam mengelola bahan makanan, mencegah pemborosan pangan, dan menyajikan hidangan lezat hemat biaya dari bahan yang ada di tangan.

---

## 5. Tujuan dan Batasan Tujuan

### 5.1 Tujuan Utama Produk (v1.0)
1. **Pencatatan Persediaan yang Cepat**: Memungkinkan pengguna mencatat dan mengedit persediaan bahan makanan di kos dalam waktu kurang dari 30 detik per item.
2. **Keteraturan Prioritas Konsumsi**: Mengklasifikasikan bahan makanan secara otomatis ke dalam kategori visual yang jelas (*Kritis*, *Perlu Perhatian*, *Aman*, *Tahan Lama*) tanpa bergantung pada input tanggal yang rumit.
3. **Penyelamatan Bahan via Rescue Meal**: Memberikan saran hidangan lokal berbasis aturan (*rule-based*) menggunakan bahan-bahan yang mendekati masa kritis yang telah ada di inventaris pengguna.
4. **Pencatatan Aksi Bertanggung Jawab**: Mendukung pencatatan konsumsi penuh, konsumsi sebagian, donasi/berbagi, dan pembuangan dengan akurasi kuantitas yang konsisten.
5. **Transparansi Dampak Finansial & Kuantitas**: Menampilkan ringkasan yang jelas mengenai perbandingan makanan yang berhasil diselamatkan versus yang terbuang.

### 5.2 Batasan Tujuan (Hal yang Sengaja Tidak Diselesaikan di v1.0)
- **Tidak Memvalidasi Keamanan Biologis**: Aplikasi tidak bertindak sebagai alat sensor bakteri/pembusukan mikrobiologis. Tanggal kedaluwarsa dan umur simpan adalah panduan estimasi logistik, bukan garansi higienitas medis.
- **Tidak Menyediakan Sinkronisasi Multi-Perangkat / Cloud**: Fokus versi 1.0 murni pengalaman perangkat tunggal luring.
- **Tidak Menyediakan Fitur Belanja Daring (*E-Grocery*)**: Aplikasi bukan platform e-commerce.
- **Tidak Menggunakan Kecerdasan Buatan Generatif / LLM Daring**: Saran resep dikurasi secara statis-lokal untuk keandalan deterministik dan performa tanpa internet.
- **Tidak Menyediakan Pemindaian Struk Belanja / Barcode Produk Otomatis**: Menghindari kegagalan parsing OCR struk pasar tradisional/kertas buram yang berpotensi menimbulkan frustrasi pengguna pada rilis perdana.

---

## 6. Target Pengguna dan Profil Pengguna

### 6.1 Pengguna Utama (*Primary Persona*)
- **Target:** Mahasiswa kos yang mengurus makanannya sendiri (memasak sederhana atau menyimpan makanan jadi).

#### Kartu Persona Pengguna Utama
```
Nama Persona      : Bayu Pratama (20 tahun)
Status            : Mahasiswa S1 Teknik Informatika, Tingkat 2
Tempat Tinggal    : Kamar kos 3x4 m dengan fasilitas kulkas bersama di lorong
Karakteristik     : Praktis, melek teknologi, memiliki anggaran bulanan terbatas (ilustrasi: ~Rp1.500.000 untuk makan)
Kebiasaan Makan   : Belanja telur, mi instan, tempe, cabai, dan sayuran di warung sayur dekat kos tiap akhir pekan.
Frustrasi Utama   : Sering mendapati tempe dan sawinya membusuk di sudut kulkas karena lupa, 
                    uang bulanan sering menipis di akhir bulan karena makanan terbuang sia-sia.
Tujuan Penggunaan : Ingin aplikasi yang bisa dibuka cepat tanpa sinyal wifi kos, 
                    memberitahu apa yang harus dimasak malam ini sebelum busuk.
```

### 6.2 Pengguna Sekunder (*Secondary Persona*)
- **Pekerja Mandiri / Fresh Graduate**: Tinggal sendiri di kamar studio/kontrakan, sibuk bekerja kantoran, ingin efisiensi dapur.
- **Ibu/Bapak Rumah Tangga Kecil**: Keluarga muda tanpa anak/satu anak yang ingin mengurangi *food waste* di dapur rumah.

---

## 7. Kebutuhan serta Permasalahan Pengguna

| Kode | Kebutuhan Pengguna | Permasalahan Nyata yang Dihadapi |
| :--- | :--- | :--- |
| **UR-01** | Pengguna butuh melihat seluruh isi persediaan dalam satu layar terstruktur. | Bahan makanan tercecer di kulkas, rak, dan meja belajar sehingga sering terlupakan. |
| **UR-02** | Pengguna butuh penanda visual tegas bahan mana yang harus segera dihabiskan hari ini atau esok. | Menatap kulkas dan tidak tahu mana yang masih layak dan mana yang sudah darurat. |
| **UR-03** | Pengguna butuh ide masakan praktis tanpa harus membeli banyak bumbu mahal tambahan. | Punya bahan mentah tapi bingung mengolahnya; resep di internet sering terlalu rumit dan butuh bumbu aneh. |
| **UR-04** | Pengguna butuh fleksibilitas mencatat konsumsi sebagian (misal: masak 2 dari 4 telur). | Aplikasi pencatat stok lain sering kali hanya memiliki tombol "Hapus", membuat data kuantitas kacau. |
| **UR-05** | Pengguna butuh melihat rekap pengeluaran atau bahan yang terselamatkan. | Pengguna ingin merasakan kepuasan emosional saat berhasil berhemat dan tidak membuang makanan. |

---

## 8. Solusi yang Diusulkan

SisaSayang v1.0 menghadirkan sistem terpadu berbasis 5 pilar fungsional:
1. **Laci Pintar Inventaris**: Antarmuka kartu (*card list*) dengan pengelompokan lokasi simpan (Kulkas Bawah, Freezer, Rak/Suhu Ruang) dan kategori bahan (Sayur, Protein, Makanan Olahan, Pokok, dll).
2. **Mesin Prioritas Determinik (*Deterministic Priority Engine*)**: Algoritma lokal yang menghitung urgensi bahan berdasarkan hari kedaluwarsa atau estimasi ketahanan kategori bahan segar jika tanggal pasti tidak diketahui.
3. **Rescue Meal Catalog**: Direktori resep lokal khas kosan (Nasi Goreng Penyelamat, Tumis Sayur Campur, Omelet Sayur, Tahu Orek, dll.) yang secara cerdas mendeteksi bahan apa yang sudah ada di inventaris dan apa yang kurang.
4. **Aksi Stok Sekali Klik (*One-Tap Stock Action*)**: Aksi langsung "Konsumsi", "Buang Sebagian/Penuh", dan "Gunakan untuk Resep" yang langsung memperbarui kuantitas persediaan dan menyimpannya ke buku riwayat.
5. **Dasbor Refleksi & Dampak**: Indikator sederhana menampilkan persentase bahan terselamatkan dan perkiraan rupiah yang berhasil diselamatkan dari pemborosan.

---

## 9. Ruang Lingkup Versi Awal (Scope Categorization)

| Kategori Lingkup | Fitur-Fitur yang Tercakup | Alasan Keputusan Produk |
| :--- | :--- | :--- |
| **1. Wajib (Must Have - v1.0)** | - CRUD Lengkap Inventaris Makanan.<br>- Klasifikasi Prioritas (Kritis, Perhatian, Aman, Tahan Lama).<br>- Modul Resep Rescue Meal dengan pencocokan bahan lokal.<br>- Aksi Konsumsi & Pembuangan (Penuh & Sebagian).<br>- Pengurangan stok otomatis saat resep dimasak.<br>- Dasbor Ringkasan Statistik Bahan & Finansial.<br>- Persistensi Basis Data Lokal Luring Penuh. | Fondasi inti produk. Tanpa fitur ini, siklus nilai penyelamatan makanan tidak dapat berfungsi sama sekali. Memenuhi syarat wajib CRUD tugas STI. |
| **2. Prioritas Berikutnya (Should Have - v1.1)** | - Notifikasi Pengingat Lokal Android (*AlarmManager*).<br>- Penyaringan (*Filter*) & Pengurutan (*Sorting*) Multi-kriteria.<br>- Pencarian teks instan pada daftar inventaris & resep.<br>- Ekspor/Impor data cadangan lokal berkas JSON. | Sangat penting untuk penggunaan jangka panjang, namun implementasi awal difokuskan pada kebenaran logika data lokal. |
| **3. Tambahan (Could Have - v1.2)** | - Penambahan foto makanan dari galeri/kamera perangkat.<br>- Penambahan resep kustom oleh pengguna sendiri.<br>- Panduan tips penyimpanan bahan makanan ala kos. | Menambah daya tarik estetika dan fleksibilitas, tetapi bukan penentu kelayakan alur kerja inti. |
| **4. Di Luar Versi Awal (Won't Have - Out of Scope)** | - Akun Pengguna, Login, Cloud Sync, Backend API.<br>- Pemindaian OCR Struk Belanja Otomatis.<br>- Pemindaian Barcode Kemasan Komersial.<br>- Integrasi Marketplace / Belanja Online.<br>- AI / LLM Resep Generatif Daring. | Membutuhkan dependensi eksternal, biaya server, dan rawan titik kegagalan (*point of failure*) pada demonstrasi perkuliahan. |

---

## 10. Kebutuhan Fungsional (Functional Requirements)

### 10.1 Manajemen Inventaris Makanan (FR-INV)
- **FR-INV-001**: Sistem harus memungkinkan pengguna membuat catatan bahan makanan baru dengan data:
  - *Nama Bahan* (Wajib, Teks 2-50 karakter).
  - *Kategori Bahan* (Wajib, Pilihan tunggal: Sayuran, Buah, Protein Segar, Makanan Olahan/Kemasan, Bumbu & Bahan Pokok, Susu & Produk Olahan, Makanan Matang/Sisa).
  - *Jumlah / Kuantitas* (Wajib, Desimal positif > 0, misal: 1, 2.5, 500).
  - *Satuan Kuantitas* (Wajib, Pilihan: butir, buah, ikat, bungkus/pack, kg, gram, liter, ml, porsi).
  - *Lokasi Penyimpanan* (Wajib, Pilihan: Kulkas Bawah/Chiller, Freezer, Rak/Suhu Ruang, Wadah Kedap).
  - *Tanggal Masuk/Beli* (Wajib, Default: Hari ini).
  - *Tanggal Kedaluwarsa* (Opsional, Format Tanggal).
  - *Estimasi Harga Pembelian* (Opsional, Angka Rupiah non-negatif).
  - *Catatan Tambahan* (Opsional, Teks maksimal 150 karakter).
- **FR-INV-002**: Sistem harus menampilkan daftar seluruh bahan makanan aktif yang belum habis dalam bentuk kartu daftar (*card list*).
- **FR-INV-003**: Sistem harus menyediakan tampilan detail lengkap untuk setiap item inventaris yang dipilih.
- **FR-INV-004**: Sistem harus memungkinkan pengguna memperbarui data bahan makanan (nama, kategori, jumlah, lokasi simpan, tanggal exp, harga, catatan).
- **FR-INV-005**: Sistem harus memungkinkan pengguna menghapus item bahan makanan dari inventaris dengan dialog konfirmasi.
- **FR-INV-006**: Sistem harus mendukung pemfilteran cepat inventaris berdasarkan Lokasi Penyimpanan (Semua, Kulkas Bawah, Freezer, Rak/Suhu Ruang).

### 10.2 Sistem Klasifikasi Prioritas Bahan (FR-PRI)
- **FR-PRI-001**: Sistem harus mengkalkulasi dan menyematkan lencana status prioritas (*Priority Badge*) secara otomatis pada setiap item inventaris aktif.
- **FR-PRI-002**: Sistem harus membagi status prioritas ke dalam 4 tingkatan visual:
  1. **Kritis / Merah (*Critical*)**: Item yang memerlukan konsumsi segera.
  2. **Perlu Perhatian / Kuning (*Warning*)**: Item yang mendekati batas ketahanan.
  3. **Aman / Hijau (*Safe*)**: Item yang masih memiliki umur simpan panjang.
  4. **Tahan Lama / Netral (*Long-Lasting*)**: Item pokok/bumbu kering yang tidak rentan basi.
- **FR-PRI-003**: Sistem harus mengurutkan daftar inventaris secara baku (*default sort*) dengan menempatkan item berstatus *Kritis* di posisi paling atas, diikuti *Perlu Perhatian*, *Aman*, dan *Tahan Lama*.

### 10.3 Modul Resep Penyelamat (FR-RES)
- **FR-RES-001**: Sistem harus menyediakan katalog resep lokal terintegrasi (*pre-populated local recipes*) yang berfokus pada masakan anak kos Indonesia (minimal 8 resep variatif).
- **FR-RES-002**: Setiap resep harus memuat data: ID Resep, Nama Resep, Deskripsi Singkat, Porsi Standar, Estimasi Waktu Masak, Daftar Bahan Pokok yang Dibutuhkan (nama, takaran, satuan), dan Langkah-langkah Memasak (langkah 1 sampai n).
- **FR-RES-003**: Sistem harus mengevaluasi kecocokan (*matching engine*) antara bahan yang dibutuhkan resep dengan bahan yang tersedia di inventaris aktif pengguna.
- **FR-RES-004**: Sistem harus mengelompokkan dan menandai resep ke dalam 3 status kesiapan:
  - **Bisa Dimasak Sekarang (100% Bahan Tersedia)**: Semua bahan utama ada di inventaris aktif dalam jumlah yang mencukupi.
  - **Bisa Dimasak dengan Substitusi / Kurang 1-2 Bahan**: Bahan utama ada, tetapi ada bahan pelengkap yang tidak ada atau kurang kuantitasnya.
  - **Bahan Belum Mencukupi**: Sebagian besar bahan tidak tersedia.
- **FR-RES-005**: Resep yang menggunakan bahan berstatus *Kritis* harus diberikan penanda visual khusus (*Highlight "Gunakan Bahan Kritis Ini"*).
- **FR-RES-006**: Pada layar detail resep, sistem harus menyediakan tombol tindakan "Gunakan untuk Memasak", yang menampilkan dialog konfirmasi berisi daftar bahan yang akan dikurangi beserta kuantitasnya. Stok inventaris **hanya diperbarui setelah pengguna secara eksplisit mengonfirmasi** pemotongan bahan. Pengguna dapat menyesuaikan kuantitas pemotongan secara manual pada dialog konfirmasi sebelum menyetujui.

### 10.4 Pencatatan Aksi & Pengelolaan Riwayat (FR-ACT)
- **FR-ACT-001**: Sistem harus menyediakan aksi langsung pada kartu inventaris untuk mencatat penyelesaian stok:
  - *Konsumsi Penuh (Habis Dimakan)*
  - *Konsumsi Sebagian (Dimakan Sebagian, Masih Ada Sisa)*
  - *Buang Penuh (Basi/Rusak Seluruhnya)*
  - *Buang Sebagian (Dibersihkan bagian rusak, sisa disimpan)*
  - *Donasi / Diberikan ke Teman Kos*
- **FR-ACT-002**: Saat aksi konsumsi/pembuangan sebagian dipilih, sistem harus menampilkan dialog input kuantitas yang dikurangkan beserta validasi batas maksimal (tidak boleh melebihi stok yang ada).
- **FR-ACT-003**: Setiap tindakan konsumsi, pembuangan, atau donasi harus tercatat secara permanen di tabel riwayat log aksi (*Action History Log*) dengan data: ID Item, Nama Item saat aksi, Jenis Aksi, Kuantitas Aksi, Satuan, Estimasi Nilai Nominal yang Terpengaruh, dan Waktu Tindakan (*Timestamp*).
- **FR-ACT-004**: Jika kuantitas bahan menjadi 0 (nol), sistem harus secara otomatis mengubah status item menjadi tidak aktif (*depleted / archived*) sehingga tidak lagi tampil di daftar inventaris aktif maupun pencocokan Rescue Meal.

### 10.5 Dasbor Ringkasan & Wawasan (FR-DSH)
- **FR-DSH-001**: Sistem harus menampilkan ringkasan kondisi dapur saat ini pada layar Beranda (*Home Dashboard*):
  - Total item aktif yang tersimpan.
  - Jumlah item yang dalam kondisi *Kritis*.
  - Jumlah item yang dalam kondisi *Perlu Perhatian*.
- **FR-DSH-002**: Sistem harus menampilkan ringkasan riwayat konsumsi kumulatif:
  - Persentase Bahan Terselamatkan vs Terbuang: $\frac{\text{Item/Kuantitas Termakan + Didonasikan}}{\text{Total Item/Kuantitas yang Selesai}} \times 100\%$.
  - Estimasi Nominal Rupiah Terselamatkan vs Rupiah Terbuang (hanya dihitung dari item yang memiliki data harga).
- **FR-DSH-003**: Sistem harus memberikan catatan transparansi jika ada item yang tidak memiliki data harga agar tidak terjadi pembacaan data yang keliru.

---

## 11. Kebutuhan Nonfungsional (Non-Functional Requirements)

### 11.1 Performa & Efisiensi (NFR-PER)
- **NFR-PER-001**: Waktu buka aplikasi (*Cold App Launch*) pada perangkat spesifikasi acuan (RAM 3GB, Android 10+) tidak boleh melebihi 2.0 detik.
- **NFR-PER-002**: Waktu respon navigasi antar layar dan pembukaan dialog harus terasa responsif tanpa jeda yang terlihat oleh pengguna (target: di bawah 300 ms).
- **NFR-PER-003**: Operasi algoritma pencocokan Rescue Meal dengan maksimal 100 item inventaris lokal harus selesai dalam waktu kurang dari 50 ms (*main thread unblocked*).

### 11.2 Reliabilitas & Ketersediaan Luring (NFR-REL)
- **NFR-REL-001**: Aplikasi harus dapat dijalankan 100% tanpa sambungan internet (*Airplane mode operational*).
- **NFR-REL-002**: Setiap penulisan data (tambah, perbarui, hapus, catat aksi) harus bersifat atomik (*ACID transactions*) untuk menjamin tidak terjadi korupsi data saat aplikasi dimatikan paksa (*force-stop*).
- **NFR-REL-003**: Pendekatan awal yang diusulkan untuk persistensi data adalah **Room Database (berbasis SQLite)** sebagai basis data lokal. Pilihan ini dipilih karena dukungan bawaan Android, integrasi dengan arsitektur Jetpack, dan kesesuaian dengan kebutuhan luring penuh. Keputusan final mengenai teknologi penyimpanan bergantung pada persyaratan dosen dan belum dianggap terkunci hingga ada konfirmasi.

### 11.3 Antarmuka Pengguna & Pengalaman Pengguna (NFR-USX)
- **NFR-USX-001**: Desain antarmuka harus mengikuti pedoman Material Design 3 dengan skema warna yang membedakan status prioritas secara jelas (misal: hijau untuk aman, kuning untuk perhatian, merah untuk kritis), dengan palette yang ramah mata dan konsisten. Pemilihan warna spesifik ditentukan pada tahap desain UI.
- **NFR-USX-002**: Aplikasi harus menyediakan *Empty State* yang interaktif dan ramah dengan ilustrasi teks penyemangat ketika inventaris atau riwayat masih kosong.
- **NFR-USX-003**: Seluruh tombol interaksi harus memiliki bidang sentuh (*touch target*) minimal 48 x 48 dp sesuai pedoman aksesibilitas Android.

### 11.4 Integritas & Keamanan Data (NFR-DAT)
- **NFR-DAT-001**: Seluruh data aplikasi disimpan secara lokal di ruang penyimpanan privat aplikasi (*internal app sandbox storage*).
- **NFR-DAT-002**: Aplikasi tidak meminta izin perangkat yang tidak relevan (seperti Lokasi, Kontak, Panggilan, atau SMS).

---

## 12. Cerita Pengguna dan Kriteria Penerimaan

Setiap cerita pengguna dilengkapi kriteria penerimaan spesifik berformat **Given-When-Then** yang dapat langsung diuji pada tahap pengujian aplikasi.

### Modul A: Inventaris Makanan

#### US-INV-01: Menambah Bahan Makanan Baru
> **Sebagai** mahasiswa kos yang baru pulang belanja,  
> **Saya ingin** mencatat bahan makanan ke dalam aplikasi dengan cepat dan fleksibel,  
> **Agar** bahan tersebut terdata dan tidak terlupakan di pojok kulkas kos.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** Tidak ada

**Kriteria Penerimaan (AC-INV-01):**
1. **Skenario 1: Penambahan Berhasil dengan Data Wajib Saja**
   - **Given** pengguna berada di layar formulir tambah bahan makanan.
   - **When** pengguna memasukkan Nama Bahan "Tahu Putih", Kategori "Protein Segar", Jumlah "4", Satuan "buah", Lokasi "Kulkas Bawah/Chiller", mengosongkan Tanggal Kedaluwarsa dan Harga, lalu menekan tombol "Simpan".
   - **Then** sistem menyimpan item ke basis data lokal, menutup formulir, menampilkan notifikasi pesan singkat "Tahu Putih berhasil ditambahkan", dan item langsung muncul di daftar inventaris.
2. **Skenario 2: Validasi Kolom Wajib Kosong**
   - **Given** pengguna berada di layar formulir tambah bahan makanan.
   - **When** pengguna menekan tombol "Simpan" tanpa mengisi Nama Bahan atau Jumlah.
   - **Then** sistem tidak menyimpan data, menampilkan pesan kesalahan pada kolom terkait (misal: "Nama bahan tidak boleh kosong", "Jumlah harus lebih besar dari 0"), dan kursor diarahkan ke kolom yang belum valid.
3. **Skenario 3: Input Angka Desimal dan Satuan**
   - **Given** pengguna membeli beras 2.5 kg.
   - **When** pengguna menginput Jumlah "2.5" dan memilih satuan "kg".
   - **Then** sistem berhasil memvalidasi nilai desimal tersebut dan menyimpannya secara presisi tanpa pembulatan paksa ke integer.

---

#### US-INV-02: Melihat Daftar & Menyaring Inventaris
> **Sebagai** penghuni kos yang sedang membuka kulkas,  
> **Saya ingin** melihat daftar bahan makanan yang dikelompokkan atau disaring berdasarkan lokasi penyimpanan,  
> **Agar** saya tahu persis bahan apa yang ada di chiller vs rak kamar saya.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01

**Kriteria Penerimaan (AC-INV-02):**
1. **Skenario 1: Menampilkan Seluruh Bahan Aktif**
   - **Given** ada 5 item bahan makanan aktif tersimpan di basis data.
   - **When** pengguna membuka layar Inventaris.
   - **Then** sistem menampilkan ke-5 item dalam bentuk kartu yang memuat Nama, Jumlah + Satuan, Lokasi Simpan, dan Lencana Prioritas.
2. **Skenario 2: Penyaringan Berdasarkan Lokasi Simpan**
   - **Given** terdapat 3 item di "Kulkas Bawah" dan 2 item di "Rak/Suhu Ruang".
   - **When** pengguna mengetuk tab penyaring "Kulkas Bawah".
   - **Then** daftar seketika diperbarui hanya menampilkan 3 item yang tersimpan di Kulkas Bawah.
3. **Skenario 3: Kondisi Daftar Kosong (*Empty State*)**
   - **Given** tidak ada satupun item makanan yang tersimpan.
   - **When** pengguna membuka layar Inventaris.
   - **Then** sistem menampilkan ilustrasi dan pesan informatif "Inventaris Anda masih kosong. Yuk, catat bahan makanan pertamamu!" disertai tombol pintas "Tambah Makanan".

---

#### US-INV-03: Mengubah Data Bahan Makanan
> **Sebagai** pengguna yang salah memasukkan informasi,  
> **Saya ingin** memperbarui data bahan makanan yang sudah dicatat,  
> **Agar** data inventaris saya tetap akurat dengan kondisi riil.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-INV-02

**Kriteria Penerimaan (AC-INV-03):**
1. **Skenario 1: Memperbarui Informasi Item**
   - **Given** item "Telur Ayam" tercatat dengan jumlah "6 butir".
   - **When** pengguna membuka dialog edit, mengubah jumlah menjadi "10 butir", mengubah lokasi ke "Rak/Suhu Ruang", dan menekan "Perbarui".
   - **Then** informasi pada kartu inventaris seketika berubah menjadi "10 butir" dan lokasinya menjadi "Rak/Suhu Ruang".

---

#### US-INV-04: Menghapus Catatan Makanan
> **Sebagai** pengguna,  
> **Saya ingin** menghapus item yang salah dimasukkan secara permanen,  
> **Agar** daftar persediaan saya bersih dari data duplikat atau data uji coba.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01

**Kriteria Penerimaan (AC-INV-04):**
1. **Skenario 1: Konfirmasi Sebelum Hapus**
   - **Given** pengguna berada di layar detail bahan makanan.
   - **When** pengguna menekan tombol "Hapus".
   - **Then** sistem menampilkan dialog konfirmasi dialog: "Apakah Anda yakin ingin menghapus [Nama Bahan]? Tindakan ini tidak dapat dibatalkan."
2. **Skenario 2: Eksekusi Penghapusan**
   - **Given** dialog konfirmasi terbuka.
   - **When** pengguna menekan "Ya, Hapus".
   - **Then** item dihapus dari basis data dan tidak lagi muncul di layar inventaris maupun riwayat statistik.

---

### Modul B: Sistem Prioritas Makanan

#### US-PRI-01: Memantau Bahan yang Kritis dan Mendesak
> **Sebagai** anak kos yang tidak ingin membuang makanan,  
> **Saya ingin** melihat label prioritas kedaluwarsa pada setiap bahan makanan,  
> **Agar** saya mendahulukan memasak bahan yang sudah hampir basi.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-INV-02

**Kriteria Penerimaan (AC-PRI-01):**
1. **Skenario 1: Bahan dengan Tanggal Kedaluwarsa yang Jelas**
   - **Given** hari ini tanggal 15 Oktober 2026.
   - **When** sebuah item "Susu UHT" memiliki tanggal kedaluwarsa 16 Oktober 2026 (sisa 1 hari).
   - **Then** sistem menyematkan lencana status **Kritis** (Warna Merah) dengan teks "Sisa 1 hari lagi".
   - **When** item "Roti Tawar" memiliki tanggal kedaluwarsa 18 Oktober 2026 (sisa 3 hari).
   - **Then** sistem menyematkan lencana status **Perlu Perhatian** (Warna Kuning) dengan teks "Sisa 3 hari".
   - **When** item "Sarden Kaleng" memiliki tanggal kedaluwarsa 20 November 2026 (sisa > 3 hari).
   - **Then** sistem menyematkan lencana status **Aman** (Warna Hijau) dengan sisa jumlah hari.
2. **Skenario 2: Bahan yang Sudah Melewati Tanggal Kedaluwarsa**
   - **Given** item memiliki tanggal kedaluwarsa 14 Oktober 2026 (kemarin).
   - **When** sistem memuat daftar inventaris pada tanggal 15 Oktober 2026.
   - **Then** sistem menyematkan lencana **Kedaluwarsa / Kritis** (Merah Tua) dengan teks "Lewat 1 hari - Periksa kelayakan!".

---

#### US-PRI-02: Menentukan Prioritas Bahan Tanpa Tanggal Kedaluwarsa
> **Sebagai** mahasiswa yang membeli sayur kangkung atau tempe dari tukang sayur keliling tanpa label tanggal exp,  
> **Saya ingin** aplikasi memperkirakan prioritas bahan berdasarkan tanggal beli dan kategorinya,  
> **Agar** saya tetap mendapat peringatan dini sebelum bahan segar tersebut layu atau membusuk.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-PRI-01

**Kriteria Penerimaan (AC-PRI-02):**
1. **Skenario 1: Sayuran Segar Tanpa Tanggal Kedaluwarsa**
   - **Given** item "Sawi Hijau" kategori "Sayuran" dicatat pada tanggal 12 Oktober 2026 (3 hari lalu) tanpa mengisi tanggal kedaluwarsa.
   - **When** sistem melakukan kalkulasi status pada tanggal 15 Oktober 2026.
   - **Then** sistem menandai item sebagai **Kritis** (Merah) dengan keterangan "Disimpan 3 hari lalu - Sayuran segar rentan layu".
2. **Skenario 2: Bumbu & Bahan Kering Tanpa Tanggal Kedaluwarsa**
   - **Given** item "Garam Dapur" atau "Beras" kategori "Bumbu & Bahan Pokok" tanpa tanggal kedaluwarsa.
   - **When** sistem melakukan kalkulasi status.
   - **Then** sistem menandai item sebagai **Tahan Lama** (Netral/Abu-abu) dengan keterangan "Bahan awet / Simpan di tempat kering".

---

### Modul C: Resep Penyelamat (*Rescue Meal*)

#### US-RES-01: Melihat Rekomendasi Resep Berdasarkan Bahan Ada
> **Sebagai** anak kos yang bingung mau masak apa malam ini,  
> **Saya ingin** melihat resep masakan yang bisa dibuat dari bahan-bahan yang saat ini ada di kosan saya,  
> **Agar** saya tidak perlu belanja bahan baru dan makanan yang ada tidak tersisa sia-sia.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-PRI-01

**Kriteria Penerimaan (AC-RES-01):**
1. **Skenario 1: Menampilkan Resep 100% Siap Masak**
   - **Given** pengguna memiliki Beras, Telur, Bawang Merah, dan Minyak Goreng di inventaris.
   - **When** pengguna membuka tab "Rescue Meal".
   - **Then** resep "Nasi Goreng Sederhana" muncul di bagian teratas dengan tag hijau "Bisa Dimasak Sekarang (Semua Bahan Ada)".
2. **Skenario 2: Menampilkan Resep yang Menggunakan Bahan Kritis**
   - **Given** pengguna memiliki "Tahu Putih" yang berstatus *Kritis*.
   - **When** pengguna melihat daftar resep.
   - **Then** resep "Tahu Orek Kecap" atau "Tumis Tahu Tauge" diberikan lencana khusus "Menyelamatkan Tahu Putih (Kritis)".
3. **Skenario 3: Penjelasan Bahan Kurang (*Missing Ingredients*)**
   - **Given** resep "Sup Telur Tomat" membutuhkan Telur, Tomat, dan Daun Bawang. Pengguna hanya memiliki Telur.
   - **When** pengguna membuka detail resep tersebut.
   - **Then** sistem menampilkan centang hijau pada Telur (Tersedia), dan tanda silang abu-abu pada Tomat dan Daun Bawang dengan teks "Kurang 2 bahan".

---

#### US-RES-02: Memasak Resep dan Mengurangi Stok Inventaris
> **Sebagai** pengguna yang telah selesai memasak resep Rescue Meal,  
> **Saya ingin** aplikasi memotong jumlah persediaan bahan yang terpakai secara otomatis,  
> **Agar** saya tidak perlu menghitung dan mengurangi stok bahan satu per satu secara manual.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-RES-01, US-ACT-01

**Kriteria Penerimaan (AC-RES-02):**
1. **Skenario 1: Eksekusi Masak Memotong Stok Secara Akurat**
   - **Given** pengguna memiliki 5 butir Telur di inventaris. Resep "Telur Dadar Sayur 1 Porsi" membutuhkan 2 butir Telur.
   - **When** pengguna menekan tombol "Masak Menu Ini" dan menyetujui dialog konfirmasi pemakaian bahan.
   - **Then** stok Telur di inventaris berkurang dari 5 menjadi 3 butir, dan tercatat riwayat aksi konsumsi "2 butir Telur digunakan untuk Telur Dadar Sayur".
2. **Skenario 2: Bahan Habis Pasca Memasak**
   - **Given** pengguna memiliki 2 butir Telur. Resep membutuhkan 2 butir Telur.
   - **When** pengguna menyelesaikan proses masak.
   - **Then** stok Telur menjadi 0, status Telur beralih ke non-aktif (arsip riwayat), dan tidak lagi muncul di daftar aktif inventaris.

---

### Modul D: Pencatatan Aksi & Pengelolaan Riwayat

#### US-ACT-01: Mencatat Konsumsi Makanan (Penuh atau Sebagian)
> **Sebagai** anak kos yang menghabiskan atau memakan sebagian makanannya,  
> **Saya ingin** mencatat bahwa makanan tersebut telah dimakan,  
> **Agar** inventaris saya selalu sinkron dengan kenyataan dan progres makanan terselamatkan tercatat.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-INV-02

**Kriteria Penerimaan (AC-ACT-01):**
1. **Skenario 1: Konsumsi Penuh Sekaligus**
   - **Given** ada item "Roti Tawar" berjumlah 1 bungkus.
   - **When** pengguna memilih aksi "Habis Dikonsumsi".
   - **Then** stok menjadi 0, berpindah ke riwayat dengan status "Dikonsumsi", dan nilai rupiah item (jika ada) diakumulasikan ke total nominal terselamatkan.
2. **Skenario 2: Konsumsi Sebagian**
   - **Given** ada item "Telur Ayam" berjumlah 8 butir.
   - **When** pengguna memilih "Konsumsi Sebagian", menginput jumlah "3", dan mengonfirmasi.
   - **Then** stok di inventaris aktif menjadi 5 butir, dan sebuah entri riwayat baru tercipta: "3 butir Telur Ayam - Dikonsumsi".

---

#### US-ACT-02: Mencatat Makanan yang Terpaksa Dibuang atau Didonasikan
> **Sebagai** pengguna yang mendapati sebagian makanannya membusuk atau ingin berbagi ke teman,  
> **Saya ingin** mencatat aksi pembuangan atau donasi dengan jujur dan mudah,  
> **Agar** saya memiliki catatan evaluasi pemborosan tanpa rasa bersalah yang menghakimi.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** US-INV-01, US-INV-02

**Kriteria Penerimaan (AC-ACT-02):**
1. **Skenario 1: Membuang Makanan Basi**
   - **Given** item "Sawi Hijau" 1 ikat berharga Rp4.000 membusuk.
   - **When** pengguna memilih aksi "Buang Makanan", memilih opsi "Penuh", dan mengonfirmasi.
   - **Then** item dikeluarkan dari daftar aktif, dicatat di riwayat dengan status "Dibuang", dan Rp4.000 dicatat sebagai potensi kerugian terbuang.
2. **Skenario 2: Membuang Sebagian (Sisa Masih Bagus)**
   - **Given** pengguna memiliki 1 sisir pisang (isi 10 buah). Sebanyak 2 buah sudah busuk berulat, sedangkan 8 buah masih segar.
   - **When** pengguna memilih "Buang Sebagian", menginput kuantitas "2 buah".
   - **Then** sisa stok aktif diperbarui menjadi 8 buah, dan log pembuangan mencatat 2 buah pisang terbuang.
3. **Skenario 3: Mendonasikan Makanan ke Teman Kos**
   - **Given** pengguna hendak pulang kampung dan memberikan 2 bungkus mi instan ke teman kos sebelah.
   - **When** pengguna memilih aksi "Donasikan / Berikan".
   - **Then** item tercatat di riwayat dengan status "Didonasikan" dan dihitung positif sebagai makanan terselamatkan (bukan terbuang sia-sia).

---

### Modul E: Dasbor Ringkasan & Dampak

#### US-DSH-01: Melihat Ringkasan Kondisi Dapur Hari Ini
> **Sebagai** pengguna yang membuka aplikasi saat senggang,  
> **Saya ingin** melihat ringkasan singkat kondisi bahan makanan dan pencapaian saya di halaman muka,  
> **Agar** saya langsung terdorong untuk segera bertindak tanpa membuka banyak menu.  
> **Prioritas:** Wajib (*Must Have*)  
> **Ketergantungan:** Modul A, B, C, D

**Kriteria Penerimaan (AC-DSH-01):**
1. **Skenario 1: Kartu Ringkasan Status Aktif**
   - **Given** pengguna memiliki 7 item aktif (2 Kritis, 1 Perhatian, 4 Aman).
   - **When** pengguna membuka layar Beranda.
   - **Then** sistem menampilkan kartu ringkasan: "2 bahan butuh perhatian segera!" dengan tombol pintas menuju daftar item kritis.
2. **Skenario 2: Rekap Makanan Terselamatkan vs Terbuang**
   - **Given** dalam bulan berjalan, pengguna telah menyelesaikan 10 tindakan (8 dikonsumsi/didonasikan, 2 dibuang).
   - **When** pengguna melihat dasbor ringkasan.
   - **Then** sistem menampilkan rasio penyelamatan: "80% Makanan Terselamatkan" dengan diagram batang/persentase sederhana.
3. **Skenario 3: Transparansi Angka Rupiah**
   - **Given** dari 8 item yang termakan, hanya 5 yang memiliki data harga (total Rp45.000), sedangkan 3 item tidak diisi harganya saat input.
   - **When** sistem menampilkan ringkasan finansial.
   - **Then** sistem menuliskan "Terselamatkan: Rp45.000*" dan catatan kaki "*Dari 5 item yang memiliki data harga".

---

## 13. Aturan Produk dan Penanganan Kasus Khusus (Business Rules & Edge Cases)

Bagian ini mendefinisikan secara tegas perilaku sistem pada setiap kondisi tepi (*edge cases*) agar pengembangan oleh perekayasa perangkat lunak tidak mengalami ambiguitas logika.

### BR-01: Penanganan Bahan dengan Tanggal Kedaluwarsa Tidak Diketahui
1. Jika pengguna tidak mengisi kolom tanggal kedaluwarsa (*null / unknown*), sistem **dilarang** mengarang tanggal kedaluwarsa secara sewenang-wenang.

> **Catatan Penting:** Angka estimasi umur simpan di bawah ini adalah **panduan kasar berbasis pengetahuan umum** untuk kondisi penyimpanan normal (kulkas bawah ~4°C, freezer ~-18°C, suhu ruang ~25-30°C tropis). Angka-angka ini **bukan standar keamanan pangan resmi** dan **tidak menjamin kelayakan konsumsi**. Kondisi aktual (suhu kulkas kos yang tidak stabil, mati listrik, wadah terbuka) dapat mempercepat kerusakan. Pengguna **wajib memeriksa kondisi fisik makanan** (aroma, tekstur, warna, rasa) sebelum mengonsumsi. Nilai-nilai ini dapat disesuaikan pada tahap pengembangan jika ditemukan referensi yang lebih memadai.

2. Sistem menerapkan aturan estimasi umur simpan berbasis Kategori Bahan (*Heuristic Category Shelf-Life*) yang dihitung relatif terhadap `Tanggal Masuk/Beli`:
   - **Kategori "Makanan Matang / Sisa Masak"**:
     - Hari ke-0 s.d. 1: *Aman* (estimasi).
     - Hari ke-2: *Perlu Perhatian* (estimasi).
     - Hari ke-3 dan seterusnya: *Kritis* (estimasi) (Tampilkan label: *"Disimpan >2 hari di kulkas. Harap periksa aroma/rasa"*).
   - **Kategori "Sayuran" & "Buah"**:
     - Hari ke-0 s.d. 2: *Aman* (estimasi).
     - Hari ke-3 s.d. 4: *Perlu Perhatian* (estimasi).
     - Hari ke-5 dan seterusnya: *Kritis* (estimasi) (Tampilkan label: *"Disimpan >4 hari. Periksa kesegaran"*).
   - **Kategori "Protein Segar" (Daging, Ikan, Tahu, Tempe)**:
     - Jika lokasi simpan = *Freezer*: Umur simpan aman default 14 hari (estimasi).
     - Jika lokasi simpan = *Kulkas Bawah*: Hari ke-0 s.d. 1: *Aman* (estimasi), Hari ke-2: *Perlu Perhatian* (estimasi), Hari ke-3+: *Kritis* (estimasi).
   - **Kategori "Makanan Olahan / Kemasan" & "Susu"**:
     - Sistem memberikan status *Perlu Perhatian* (estimasi) dengan label *"Periksa tanggal kemasan fisik"*.
   - **Kategori "Bumbu & Bahan Pokok"**:
     - Selalu berstatus *Tahan Lama / Netral* (estimasi), kecuali pengguna secara eksplisit menetapkan tanggal kedaluwarsa.
3. Pada kartu antarmuka, item tanpa tanggal kedaluwarsa wajib menampilkan teks indikator netral: `"Tanggal exp tidak disetel — prioritas berdasarkan estimasi umur simpan kategori"` untuk membedakannya dengan item yang memiliki tanggal kedaluwarsa pasti.

### BR-02: Penanganan Nilai Harga yang Tidak Tersedia
1. Nilai harga bersifat opsional penuh.
2. Jika harga tidak diisi oleh pengguna, basis data menyimpannya sebagai `NULL`, **BUKAN** `0`.
3. Dalam perhitungan statistik finansial (Rupiah Terselamatkan / Terbuang):
   - Item dengan harga `NULL` dikecualikan dari perhitungan nominal uang.
   - Sistem **dilarang** mengasumsikan harga rata-rata atau mengalikan dengan angka perkiraan tanpa persetujuan pengguna.
   - Antarmuka wajib memberikan catatan transparansi (misal: `"Dihitung dari 4 dari 6 item yang memiliki catatan harga"`).

### BR-03: Konsumsi Sebagian (*Partial Consumption*)
1. Ketika pengguna melakukan konsumsi sebagian sebesar $K_{aksi}$ dari total persediaan saat ini $K_{saat\_ini}$:
   - Validasi: $0 < K_{aksi} < K_{saat\_ini}$.
   - Jika pengguna mencoba mengurangi kuantitas yang melebihi stok saat ini ($K_{aksi} \ge K_{saat\_ini}$), sistem harus menampilkan pesan kesalahan dan mencegah transaksi. Sistem **dilarang** menghasilkan kuantitas negatif dalam kondisi apapun.
   - Kuantitas baru pada inventaris aktif diperbarui menjadi: $K_{baru} = K_{saat\_ini} - K_{aksi}$.
   - Sebuah entri riwayat konsumsi baru dibuat dengan kuantitas $K_{aksi}$.
   - Nilai finansial terselamatkan dihitung secara proporsional jika ada data harga:
     $$\text{Nilai Proporsional} = \left(\frac{K_{aksi}}{K_{awal}}\right) \times \text{Harga Total Awal}$$
2. Item tetap berada di daftar inventaris aktif dengan kuantitas $K_{baru}$ yang terbarukan.

### BR-04: Pembuangan Sebagian (*Partial Waste*)
1. Ketika pengguna membuang sebagian bahan yang rusak (misal 1 potong tempe dari 4 potong, atau 200 gram beras dari 1 kg):
   - Validasi: $0 < K_{buang} < K_{saat\_ini}$.
   - Jika kuantitas yang dibuang sama dengan stok saat ini ($K_{buang} = K_{saat\_ini}$), perlakukan sebagai pembuangan penuh dan terapkan aturan BR-05.
   - Kuantitas inventaris diperbarui: $K_{baru} = K_{saat\_ini} - K_{buang}$.
   - Entri riwayat pembuangan dicatat dengan kuantitas $K_{buang}$ dan alasan (misal: "Sebagian berjamur/rusak").
   - Potensi rupiah terbuang dihitung proporsional terhadap harga total awal.
2. Sisa kuantitas $K_{baru}$ tetap aktif dalam inventaris.

### BR-05: Makanan Habis Penuh (*Zero Inventory / Depleted Item*)
1. Jika kuantitas bahan mencapai angka 0 (akibat konsumsi penuh, pembuangan penuh, atau konsumsi sebagian bertahap):
   - Item secara otomatis dicabut (*deactivated*) dari tabel/antarmuka inventaris aktif.
   - Item **tidak boleh** lagi diperhitungkan dalam algoritma pencocokan Rescue Meal.
   - Item tidak dihapus dari basis data, melainkan dialihkan statusnya menjadi *Selesai / Terarsip* agar seluruh riwayat historis tetap utuh dan tidak menyebabkan *broken reference* pada log transaksi.
3. **Perbedaan antara Penghapusan Manual dan Pengarsipan Otomatis:**
   - *Pengarsipan Otomatis (item habis):* Terjadi saat kuantitas mencapai 0 melalui aksi konsumsi/pembuangan/resep. Item dinonaktifkan dari inventaris aktif tetapi seluruh data dan riwayat transaksi dipertahankan.
   - *Penghapusan Manual (US-INV-04):* Terjadi saat pengguna secara eksplisit memilih "Hapus" pada item (misal: data uji coba atau entri duplikat). Item dan seluruh transaksi terkait dihapus permanen setelah konfirmasi.
   - Pengembang harus memastikan kedua jalur ini menghasilkan kondisi basis data yang konsisten.

### BR-06: Perubahan Data Setelah Pencatatan Transaksi (*Post-Record Editing*)
1. Pengguna diizinkan mengedit detail item inventaris aktif (nama, kategori, lokasi simpan).
2. Jika pengguna mengedit kuantitas stok saat ini secara manual melalui formulir edit (misal: mengoreksi dari 3 butir menjadi 4 butir):
   - Sistem memperlakukan ini sebagai **Koreksi Stok Fisik**, bukan sebagai aksi konsumsi atau pembuangan.
   - Sistem memperbarui nilai stok aktif tanpa membuat entri transaksi konsumsi/buang fiktif pada log riwayat.
3. Transaksi riwayat yang sudah terjadi di masa lalu tidak diubah (*immutable history*), kecuali item tersebut dihapus total oleh pengguna (maka seluruh transaksi terkait ikut dihapus sesuai konfirmasi pengguna).

### BR-07: Resep Cocok Sebagian (*Partial Recipe Match*)
1. Pencocokan dilakukan berdasarkan kesamaan nama bahan antara resep dan inventaris (tidak peka huruf besar/kecil). Pada v1.0, pencocokan menggunakan perbandingan teks sederhana. Mekanisme alias atau sinonim bahan (misal: 'cabe' = 'cabai') dapat dipertimbangkan pada versi selanjutnya.
2. Resep diklasifikasikan ke dalam 3 tier:
   - **Tier 1 (Siap Masak)**: 100% bahan wajib tersedia dalam stok $\ge$ takaran resep.
   - **Tier 2 (Kurang Sedikit / Bisa Dibuat)**: Sebagian besar bahan utama tersedia, kekurangan maksimal 2 bahan pelengkap.
   - **Tier 3 (Inspirasi Menu)**: Kekurangan lebih dari 2 bahan, termasuk bahan utama.
3. Resep yang memiliki bahan berstatus *Kritis* di inventaris aktif dinaikkan urutan tampilnya (*boosted priority*) ke urutan paling atas dalam kelompoknya untuk mendorong tindakan penyelamatan.

### BR-08: Penanganan Kondisi Persediaan Kosong (*Empty State Handling*)
1. Jika pengguna baru pertama kali memasang aplikasi atau seluruh bahan telah habis:
   - Halaman Inventaris menampilkan ilustrasi ramah dan panduan 1 langkah: `"Kulkasmu masih bersih! Catat bahan belanjamu sekarang agar kami bantu pantau."`
   - Tab Rescue Meal tidak menampilkan pesan error atau daftar kosong hampa, melainkan menampilkan: `"Tambahkan minimal 1-2 bahan di inventaris untuk melihat ide masakan penyelamat!"`
   - Dasbor Ringkasan menampilkan indikator awal nol dengan pesan motivasi yang menyenangkan.

### BR-09: Validasi Input Kuantitas, Satuan, dan Tanggal
1. **Validasi Kuantitas**:
   - Nilai tidak boleh bernilai negatif ($< 0$) atau nol ($= 0$) saat penambahan baru.
   - Nilai desimal dibatasi maksimal 2 angka di belakang koma (misal: 1.25, bukan 1.25432).
   - Nilai maksimal input dibatasi wajar: 99.999 per item (mencegah *integer overflow*).
2. **Validasi Satuan**:
   - Pada v1.0, pengguna memilih dari daftar satuan baku yang telah ditentukan. Kemungkinan penambahan satuan kustom ditandai sebagai pertanyaan terbuka (lihat OQ-06).
3. **Validasi Tanggal**:
   - `Tanggal Masuk/Beli` tidak boleh bernilai di masa depan (*future date* > hari ini).
   - `Tanggal Kedaluwarsa` (jika diisi) boleh di masa lalu (untuk mencatat bahan yang baru disadari sudah kedaluwarsa) maupun di masa depan.

### BR-10: Penanganan Statistik dan Laporan yang Tidak Lengkap
1. Rasio Makanan Terselamatkan dihitung berdasarkan jumlah aksi item atau porsi:
   $$\text{Tingkat Penyelamatan} = \left(\frac{N_{\text{konsumsi}} + N_{\text{donasi}}}{N_{\text{konsumsi}} + N_{\text{donasi}} + N_{\text{buang}}}\right) \times 100\%$$
2. Jika belum ada satupun item yang selesai (belum ada konsumsi atau pembuangan), dasbor menampilkan: `"Belum ada data aksi. Mulai konsumsi atau catat bahanmu!"` (bukan menampilkan `0%` atau `NaN`).
3. Dilarang menggabungkan penjumlahan kuantitas beda satuan (misal: 2 kg beras + 4 butir telur tidak boleh dijumlahkan menjadi 6 satuan). Perhitungan rasio didasarkan pada jumlah transaksi atau persentase pemenuhan per item.

### BR-11: Pencegahan Penghitungan Ganda pada Statistik Finansial
1. Setiap transaksi aksi (konsumsi, pembuangan, donasi, penggunaan resep) yang mengurangi kuantitas inventaris dicatat **sekali** pada log riwayat.
2. Penggunaan bahan melalui tombol "Masak Menu Ini" pada Rescue Meal harus tercatat sebagai satu jenis transaksi (konsumsi via resep) dan **tidak boleh** menghasilkan entri transaksi ganda.
3. Nilai finansial proporsional dihitung **hanya** berdasarkan kuantitas yang benar-benar dikurangkan pada saat transaksi, bukan berdasarkan harga total item.
4. Jika terdapat beberapa transaksi sebagian pada item yang sama, total nilai finansial seluruh transaksi **tidak boleh** melebihi harga total awal item tersebut.

---

## 14. Indikator Keberhasilan (Success Metrics)

Indikator keberhasilan dibagi tegas antara **kriteria teknis yang dapat diuji secara objektif** dan **indikator kepuasan pengguna yang memerlukan uji empiris / observasi**.

### 14.1 Kriteria Teknis Objektif (Verifiable & Testable by QA / Evaluator)
| Kode | Kriteria Teknis | Target Verifikasi v1.0 | Cara Pengujian |
| :--- | :--- | :--- | :--- |
| **MT-01** | Kelengkapan Operasi CRUD | 100% lulus uji (*Create, Read, Update, Delete*) pada seluruh entitas bahan makanan. | Uji fungsional manual dan pengujian instrumen di emulator Android. |
| **MT-02** | Keberfungsian Luring Penuh | 100% alur aplikasi berjalan tanpa koneksi internet (*Airplane Mode* aktif). | Menjalankan aplikasi dengan Wi-Fi & Data Seluler dinonaktifkan sepenuhnya. |
| **MT-03** | Konsistensi Kuantitas & Stok | 0 kasus inkonsistensi stok saat konsumsi sebagian, buang sebagian, dan pemakaian resep. | Pengujian simulasi pengurangan kuantitas bertahap (10 item $\rightarrow$ kurangi 3 $\rightarrow$ kurangi 7 $\rightarrow$ sisa 0). |
| **MT-04** | Deterministik Mesin Prioritas | 100% item terklasifikasi sesuai aturan BR-01 dan BR-02 tanpa anomali warna badge. | Uji batas tanggal: Hari ini - 1, Hari ini, Hari ini + 1, Hari ini + 3, Hari ini + 7. |
| **MT-05** | Pencocokan Resep Rescue Meal | Resep dengan bahan lengkap selalu muncul di kategori "Bisa Dimasak", resep kurang bahan menampilkan rincian kekurangan secara tepat. | Memasukkan set bahan spesifik resep nasi goreng, memverifikasi status resep. |
| **MT-06** | Presisi Akumulasi Finansial | Tidak ada galat pembulatan desimal mata uang (*floating point errors*) pada rekap rupiah. | Menggunakan representasi bilangan bulat / long integer untuk nominal Rupiah. |
| **MT-07** | Ketahanan Terhadap Siklus Hidup Aplikasi | Data tidak hilang atau rusak saat aplikasi diminimalkan, ditutup paksa (*force kill*), atau perangkat di-restart. | Uji skenario persistensi Room/SQLite saat siklus *process death*. |

### 14.2 Indikator Kepuasan & Adopsi Pengguna (Memerlukan Uji Coba Pengguna Nyata)
| Kode | Indikator Pengguna | Target v1.0 (Uji 5-10 Mahasiswa Kos) | Metode Evaluasi |
| :--- | :--- | :--- | :--- |
| **MU-01** | Kecepatan Pencatatan Bahan | $\le 30$ detik rata-rata untuk mencatat 1 item baru. | Observasi stopwatch saat sesi uji ketergunaan (*Usability Testing*). |
| **MU-02** | Tingkat Keberhasilan Tugas (*Task Completion Rate*) | $\ge 90\%$ pengguna baru berhasil menyelesaikan alur: Tambah bahan $\rightarrow$ Lihat prioritas $\rightarrow$ Masak resep $\rightarrow$ Lihat dasbor tanpa panduan. | Pengujian mandiri tanpa intervensi fasilitator. |
| **MU-03** | Skor Kegunaan Sistem (*SUS Score*) | Skor SUS minimal 75 *(target aspiratif — pelaksanaan uji SUS formal bergantung pada persyaratan tugas perkuliahan)*. | Kuesioner SUS berisi 10 pertanyaan standar pasca uji coba. |
| **MU-04** | Kebermaknaan Fitur Rescue Meal | $\ge 80\%$ responden menyatakan resep yang disarankan masuk akal dan relevan dengan dapur kos. | Kuesioner umpan balik kualitatif. |

---

## 15. Asumsi, Risiko, dan Mitigasi

### 15.1 Asumsi Produk (Dinyatakan Secara Eksplisit)
- **[ASUMSI-01]**: Mahasiswa kos memiliki kemauan untuk meluangkan waktu 1-2 menit setelah belanja untuk mencatat bahan, asalkan formulir pengisian ringkas dan tidak rumit.
- **[ASUMSI-02]**: Bahan makanan anak kos di Indonesia didominasi oleh kelompok bahan yang dapat dikelompokkan ke dalam ~7 kategori utama (Sayur, Buah, Protein Tahu/Tempe/Telur/Daging, Mi/Olahan, Bumbu/Pokok, Susu, Sisa Masak).
- **[ASUMSI-03]**: Ketiadaan koneksi internet di kamar kos (atau kuota tiris) adalah kondisi lazim, sehingga keandalan luring merupakan nilai jual esensial bagi kenyamanan pengguna.
- **[ASUMSI-04]**: Pengguna memahami bahwa tanggal kedaluwarsa pada aplikasi hanyalah panduan estimasi dan mereka tetap bertanggung jawab memeriksa aroma, warna, dan tekstur fisik makanan sebelum dikonsumsi.

### 15.2 Matriks Risiko dan Tindakan Mitigasi
| Risiko yang Teridentifikasi | Tingkat Dampak | Probabilitas | Rencana Mitigasi Produk |
| :--- | :---: | :---: | :--- |
| **R-01: Kelelahan Input (*Input Fatigue*)**<br>Pengguna berhenti mencatat setelah 2 hari karena malas mengetik banyak kolom. | Tinggi | Sedang | Minimalkan kolom wajib menjadi hanya 3 (Nama, Kategori, Jumlah). Buat nilai default pintar (misal tanggal beli default hari ini, lokasi default Kulkas Bawah). |
| **R-02: Keracunan Makanan Akibat Mengandalkan Aplikasi**<br>Pengguna mengira makanan yang berstatus "Aman" di aplikasi dijamin 100% steril, padahal kulkas kos rusak/mati lampu. | Kritis | Rendah | Cantumkan *Disclaimer* / Catatan Etis ringkas pada halaman detail bahan dan panduan awal: *"Aplikasi membantu estimasi waktu. Selalu periksa bau, rupa, dan rasa fisik makanan sebelum dimakan."* |
| **R-03: Resep Terlalu Sedikit atau Tidak Relevan**<br>Pengguna merasa resep yang ada tidak sesuai dengan bahan seadanya di kamar kos. | Sedang | Sedang | Kurasi 8-10 resep penyelamat yang sangat fleksibel dan khas anak kos (Nasi Goreng, Omelet Sayur, Tumis Bawang Telur, dsb.) dengan toleransi substitusi bahan. |
| **R-04: Inkonsistensi Satuan Ukuran**<br>Pengguna bingung saat resep membutuhkan "2 butir telur" tapi stok dicatat "1 kg telur". | Sedang | Tinggi | Sediakan satuan yang lazim digunakan per kategori. Pada v1.0, resep Rescue Meal disesuaikan dengan satuan butir/buah/porsi yang mudah dihitung manual oleh anak kos. |
| **R-05: Kehilangan Data Akibat Uninstal**<br>Karena data 100% lokal, jika aplikasi di-uninstal, data akan terhapus. | Sedang | Rendah | Berikan catatan peringatan yang jelas pada menu Pengaturan/Tentang Aplikasi bahwa data tersimpan di perangkat lokal. |

---

## 16. Fitur di Luar Ruang Lingkup (Out of Scope)

Fitur-fitur berikut secara eksplisit **TIDAK** disertakan dalam SisaSayang v1.0:
1. **Sistem Akun & Autentikasi Pengguna**: Tidak ada registrasi email, nomor telepon, Google Sign-In, atau OTP. Aplikasi langsung masuk ke halaman utama tanpa dinding pendaftaran.
2. **Sinkronisasi Multi-Device / Cloud Database**: Tidak ada integrasi Firebase Firestore, AWS, atau server backend REST API kustom. Seluruh data hidup di basis data lokal perangkat.
3. **Pemindaian Struk Belanja dengan Kamera (OCR)**: Tidak menyertakan modul kamera untuk membaca teks struk belanjaan (karena struk warung tradisional tulisan tangan tidak dapat dibaca OCR standar dan berisiko kegagalan tinggi).
4. **Pemindaian Barcode Kemasan Produk**: Tidak ada pemindai barcode UPC/EAN karena membutuhkan basis data produk daring berskala puluhan ribu produk retail Indonesia.
5. **Kecerdasan Buatan Generatif (AI Recipe Generator)**: Tidak ada integrasi OpenAI/Gemini API untuk merangkai resep otomatis secara daring. Resep murni berbasis katalog lokal kurasi tim.
6. **Integrasi Belanja / Pesan-Antar Makanan**: Tidak ada tombol untuk membeli bahan yang kurang melalui GrabMart, GoMart, Shopee, atau Tokopedia.
7. **Fitur Jejaring Sosial / Komunitas**: Tidak ada fitur berbagi masakan ke linimasa, komentar, atau berteman dengan pengguna lain.
8. **Integrasi Firebase atau Gemini API**: Penggunaan Firebase (Firestore, Authentication, Cloud Messaging) atau Gemini API untuk rekomendasi resep berbasis AI dapat dipertimbangkan sebagai pengembangan lanjutan di versi mendatang, tetapi **bukan dependensi wajib** untuk MVP v1.0. Jika terdapat persyaratan dosen yang mewajibkan penggunaan layanan ini, ruang lingkup dan arsitektur perlu ditinjau ulang.

---

## 17. Pertanyaan Terbuka dan Keputusan yang Belum Final

Bagian ini mencatat hal-hal yang memerlukan penegasan lebih lanjut bersama dosen pembimbing/tim pengembang pada saat evaluasi berjalan:

| Kode | Pertanyaan Terbuka | Opsi Solusi yang Tersedia | Dampak Terhadap Keputusan | Status Saat Ini |
| :--- | :--- | :--- | :--- | :--- |
| **OQ-01** | Apakah perlu menyediakan fitur *Backup & Restore* manual (ekspor berkas JSON ke penyimpanan lokal) di versi 1.0 atau cukup di v1.1? | **Opsi A:** Tambahkan ekspor JSON sederhana di v1.0.<br>**Opsi B:** Tunda ke v1.1 untuk menjaga kestabilan alur utama tugas perkuliahan. | Opsi B menjaga fokus implementasi UI dan Room DB inti agar selesai tepat waktu. | **Rekomendasi:** Tunda ke v1.1 (*Should Have*). |
| **OQ-02** | Bagaimana menangani satuan yang berbeda antara stok inventaris dan kebutuhan resep (misal: stok telur dalam 'kg', resep dalam 'butir')? | **Opsi A:** Buat tabel konversi berat otomatis (1 kg telur $\approx 16$ butir).<br>**Opsi B:** Berikan dialog konfirmasi pemotongan manual saat memasak resep.<br>**Opsi C:** Batasi satuan telur hanya 'butir' pada pilihan input. | Opsi B paling realistis dan transparan bagi pengguna tanpa mengasumsikan rumus konversi yang kaku. | **Rekomendasi:** Gunakan Opsi B (Konfirmasi penyesuaian porsi manual saat eksekusi resep). |
| **OQ-03** | Berapa jumlah resep lokal bawaan yang paling ideal untuk demonstrasi tugas perkuliahan? | **Opsi A:** 5 resep dasar.<br>**Opsi B:** 8 - 10 resep variatif khas anak kos.<br>**Opsi C:** 25 resep lengkap. | Opsi B mencakup variasi sayuran, telur, tahu/tempe, dan mi instan tanpa membebani ukuran *seed data*. | **Rekomendasi:** 8 resep lokal terkurasi. |
| **OQ-04** | Apakah sistem perlu mendukung tema gelap (*Dark Mode*) pada rilis perdana v1.0? | **Opsi A:** Mendukung otomatis mengikuti tema sistem Android via Material3.<br>**Opsi B:** Kunci hanya tema terang (*Light Mode*). | Karena Jetpack Compose Material3 secara bawaan mendukung *dynamic color* dan skema gelap/terang, Opsi A bernilai tinggi dengan usaha implementasi rendah. | **Rekomendasi:** Dukung tema gelap/terang dinamis Material3. |
| **OQ-05** | Apakah dosen mewajibkan penggunaan teknologi penyimpanan tertentu (Room, Firebase, atau lainnya)? | **Opsi A:** Room/SQLite lokal (sesuai rekomendasi PRD ini).<br>**Opsi B:** Firebase Firestore (memerlukan akun Google dan koneksi internet).<br>**Opsi C:** Kombinasi keduanya. | Mengubah pendekatan penyimpanan akan memengaruhi arsitektur dan kemampuan luring secara fundamental. | **Rekomendasi:** Gunakan Opsi A (Room/SQLite lokal) kecuali ada persyaratan dosen yang menyatakan sebaliknya. |
| **OQ-06** | Apakah pengguna diizinkan menambahkan satuan kustom di luar daftar baku, dan bagaimana dampaknya terhadap pencocokan resep? | **Opsi A:** Hanya satuan baku dari daftar pilihan (lebih konsisten untuk pencocokan resep).<br>**Opsi B:** Izinkan satuan kustom tetapi tandai bahwa pencocokan resep mungkin tidak berfungsi untuk satuan kustom. | Opsi B lebih fleksibel tetapi menambah kompleksitas pencocokan resep. | **Rekomendasi:** Gunakan Opsi A untuk v1.0 agar pencocokan resep konsisten. Pertimbangkan Opsi B untuk v1.1. |

---

## 18. Definisi Selesai untuk Versi Awal (Definition of Done - DoD v1.0)

Aplikasi SisaSayang v1.0 dinyatakan **Selesai dan Siap Didemonstrasikan** jika memenuhi seluruh kriteria berikut:

1. **Fungsionalitas CRUD Inventaris Terpenuhi Penuh**:
   - Pengguna dapat menambah, melihat detail, memperbarui, dan menghapus catatan bahan makanan secara lokal.
   - Kolom wajib dan opsional tervalidasi dengan baik sesuai spesifikasi FR-INV-001.
2. **Mesin Prioritas Berfungsi Konsisten**:
   - Seluruh item inventaris memiliki status warna prioritas yang tepat (Kritis, Perhatian, Aman, Tahan Lama).
   - Pengurutan default menempatkan bahan kritis di posisi paling atas.
3. **Rescue Meal Berfungsi End-to-End**:
   - Resep lokal bawaan termuat dengan benar pada basis data lokal.
   - Algoritma pencocokan bahan berhasil memilah resep yang bisa dimasak vs resep yang kurang bahan.
   - Tombol "Masak Ini" berhasil memotong kuantitas stok bahan terkait di inventaris secara konsisten.
4. **Pencatatan Aksi & Riwayat Konsisten**:
   - Aksi konsumsi penuh, konsumsi sebagian, buang sebagian/penuh, dan donasi berhasil terekam ke buku riwayat.
   - Item dengan kuantitas 0 otomatis berpindah ke status non-aktif dan tidak muncul lagi di inventaris aktif.
5. **Dasbor Ringkasan Menampilkan Data Valid**:
   - Angka total bahan aktif, bahan kritis, dan rasio penyelamatan terhitung secara matematis tanpa galat.
   - Perhitungan estimasi rupiah hanya menjumlahkan item yang memiliki catatan harga, disertai keterangan transparan.
6. **Keandalan & Stabilitas Teruji**:
   - Aplikasi berjalan mulus 100% dalam mode pesawat (*offline*).
   - Tidak terjadi *force close* (*crash*) saat rotasi layar, pembukaan dialog, maupun saat masukan berupa karakter khusus/desimal.
   - Persistensi data lokal terbukti utuh setelah proses aplikasi dihentikan dan dibuka kembali.
7. **Kesesuaian Pengalaman Pengguna (UX)**:
   - Antarmuka konsisten menggunakan Jetpack Compose & Material Design 3.
   - Tersedia tampilan *Empty State* yang ramah ketika data belum terisi.
   - Alur demonstrasi lengkap dari pencatatan hingga penyelamatan makanan dapat diperagakan secara lancar di emulator (target: dalam waktu yang wajar untuk presentasi perkuliahan, estimasi 5-10 menit).

---
*Dokumen ini disusun sebagai pedoman tunggal (*single source of truth*) dalam pengembangan antarmuka, basis data lokal, dan pengujian aplikasi SisaSayang v1.0.*
