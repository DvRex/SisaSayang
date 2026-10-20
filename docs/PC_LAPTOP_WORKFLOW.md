# Panduan Workflow Sinkronisasi Multi-Perangkat (PC Rumah ↔ GitHub ↔ Laptop Kampus)
**Proyek:** SisaSayang (Android Native — Kotlin, Jetpack Compose, Room Database)  
**Dokumen:** SOP & Panduan Operasional Sinkronisasi Git  

---

## 1. Arsitektur & Prinsip Utama Sinkronisasi

Workflow ini dirancang agar pengembangan aplikasi **SisaSayang** dapat berpindah mulus antara **PC Rumah** dan **Laptop Kampus** menggunakan GitHub sebagai *single source of truth*.

```mermaid
graph LR
    subgraph PC_Rumah["PC Rumah (Workstation Utama)"]
        A[Coding & Testing] --> B[Commit Perubahan]
        B --> C[Push ke GitHub]
    end

    subgraph GitHub_Cloud["GitHub Repository (Remote origin)"]
        R[Branch: main]
    end

    subgraph Laptop_Kampus["Laptop Kampus (Mobile & Kampus)"]
        D[Pull dari GitHub] --> E[Coding / Presentasi]
        E --> F[Commit Perubahan]
        F --> G[Push ke GitHub]
    end

    C -->|Internet Stabil| R
    R -->|Tethering / Wi-Fi Kampus| D
    G -->|Tethering / Wi-Fi Kampus| R
    R -->|Internet Stabil| A
```

### Prinsip Keamanan Data:
1. **Repository Kode Bersih:** Hanya kode sumber, aset visual (logo, ikon), presentasi, skrip Gradle wrapper, dan dokumentasi yang di-commit.
2. **File Mesin Di-ignore:** File konfigurasi yang mengikat path hardware lokal (`local.properties` yang berisi lokasi SDK `sdk.dir`), folder cache IDE (`.idea/`, `.gradle/`), dan hasil build (`build/`, `app/build/`) **wajib diabaikan oleh Git**.
3. **Kerahasiaan & Keamanan:** Tidak ada token API, keystore pribadi, password, atau file dump database sensitif yang masuk ke riwayat Git.
4. **No Destructive Commands:** Dilarang menggunakan `git push --force`, `git reset --hard`, atau `git clean -fd` jika ada keraguan atau konflik.

---

## 2. Pengaturan Awal di Laptop Kampus (Sekali Saja)

Saat pertama kali menyiapkan laptop kampus:

### Langkah 2.1 — Instalasi Tool Wajib
Pastikan perangkat lunak berikut terpasang di laptop kampus:
1. **Git for Windows:** Unduh dari [git-scm.com](https://git-scm.com/) atau pastikan Git dapat diakses di terminal (`git --version`).
2. **Android Studio:** Versi terbaru (Ladybug / Koala / Hedgehog) dengan Android SDK (API 34/35).
3. **JDK:** Disarankan menggunakan JDK bawaan Android Studio (jbr-17 atau jbr-21).

### Langkah 2.2 — Konfigurasi Identitas Git di Laptop
Buka Terminal / PowerShell di laptop kampus dan jalankan:
```bash
git config --global user.name "Nama Lengkap Anda"
git config --global user.email "email-github-anda@example.com"
```

### Langkah 2.3 — Kloning Repository ke Laptop
Pilih direktori kerja di laptop (misalnya `D:\Projects\` atau `C:\Users\<NamaUser>\Projects\`):
```bash
cd D:\Projects
git clone <URL_REPOSITORY_GITHUB_SISASAYANG>
cd SisaSayang
```

### Langkah 2.4 — Penyesuaian `local.properties` di Laptop
File `local.properties` sengaja **tidak di-upload ke GitHub** karena path SDK pada PC dan Laptop berbeda (di PC: `E:\AndroidSDK`, sedangkan di Laptop umumnya `C:\Users\<User>\AppData\Local\Android\Sdk`).

- Saat membuka folder proyek di Android Studio untuk pertama kali, Android Studio akan **otomatis membuat file `local.properties`** yang sesuai dengan letak SDK di laptop Anda.
- Jika Android Studio meminta lokasi SDK, pilih lokasi SDK laptop Anda atau buat file `local.properties` di root folder proyek:
  ```properties
  sdk.dir=C\:\\Users\\<NamaUserLaptop>\\AppData\\Local\\Android\\Sdk
  ```

### Langkah 2.5 — Initial Build & Download Dependencies (Lakukan di Rumah / Tethering Kuat)
> [!IMPORTANT]
> **PENTING:** Lakukan *Initial Build* saat laptop masih terhubung ke internet stabil (di rumah atau tethering HP berkecepatan tinggi) **SEBELUM** berangkat ke kampus!
1. Buka proyek SisaSayang di Android Studio.
2. Tunggu proses **Gradle Sync** mengunduh semua library (Jetpack Compose, Room, Kotlin Serialization, Navigation Component, Coil).
3. Jalankan build:
   ```bash
   ./gradlew assembleDebug
   ```
4. Pastikan build bertuliskan `BUILD SUCCESSFUL`.
5. Setelah dependensi tersimpan di cache lokal laptop (`~/.gradle/caches`), proyek dapat di-build dan di-run kapan saja tanpa perlu internet!

---

## 3. SOP Alur Kerja Harian (Paling Aman)

Ikuti siklus sederhana berikut setiap kali berpindah perangkat:

```
[Mulai di Device A] -> git pull -> [Coding] -> [Test Build] -> git add & commit -> git push -> [Pindah ke Device B] -> git pull ...
```

### Skenario A: Saat Akan Mulai Coding di Laptop Kampus
Sebelum mulai mengetik atau mengubah kode apa pun:
1. Hubungkan laptop ke internet (Wi-Fi kampus atau tethering sebentar).
2. Buka terminal proyek di laptop, pastikan working tree bersih:
   ```bash
   git status
   ```
3. Tarik pembaruan terbaru yang dikerjakan di PC rumah:
   ```bash
   git pull origin main
   ```
4. Jika sudah `Already up to date`, Anda siap melanjutkan coding.

### Skenario B: Setelah Selesai Coding di Laptop Kampus (Sebelum Pulang)
Sebelum menutup laptop atau pulang dari kampus:
1. Pastikan aplikasi berhasil di-build tanpa error:
   ```bash
   ./gradlew assembleDebug
   ```
2. Cek file apa saja yang Anda ubah:
   ```bash
   git status
   ```
3. Masukkan file ke staging area:
   ```bash
   git add .
   ```
4. Buat commit dengan pesan yang jelas dan deskriptif:
   ```bash
   git commit -m "feat: perbaikan layout form inventaris dan validasi input"
   ```
5. Unggah ke GitHub:
   ```bash
   git push origin main
   ```
6. Buka halaman GitHub di browser untuk memastikan commit terbaru sudah muncul di branch `main`.

### Skenario C: Saat Kembali ke PC Rumah
Saat Anda kembali duduk di depan PC rumah:
1. Buka terminal di `E:\Project Android Studio\SisaSayang`.
2. Tarik kode yang tadi dikerjakan di laptop:
   ```bash
   git pull origin main
   ```
3. Lanjutkan pekerjaan di PC rumah dengan riwayat yang sinkron sempurna.

---

## 4. Tips Menghadapi Internet Kampus yang Tidak Stabil

Koneksi internet di kampus sering kali lambat, terputus mendadak, atau memblokir port tertentu. Terapkan strategi berikut:

### 1. Aktifkan Mode Gradle Offline Saat di Kampus
Jika internet kampus lemot dan Android Studio terus-menerus mencoba memeriksa pembaruan Gradle:
- Buka **Android Studio** > klik ikon gembok/offline di tab toolbar **Gradle** (atau via `Settings` > `Build, Execution, Deployment` > `Compiler` > tambahkan `--offline` di Command-line options).
- Dalam mode offline, Gradle hanya akan menggunakan file JAR/AAR yang sudah tersimpan di cache laptop Anda, membuat proses build jauh lebih cepat (hanya beberapa detik) tanpa menyentuh jaringan.

### 2. Gunakan Tethering Ponsel Khusus untuk Push/Pull Git
Perintah `git push` dan `git pull` hanya mengirimkan *delta teks* (perbedaan baris kode), yang ukurannya sangat kecil (biasanya hanya beberapa KB hingga beberapa MB).
- Jika Wi-Fi kampus putus-putus atau memblokir Git, nyalakan tethering HP selama 30 detik hanya untuk menjalankan `git pull` atau `git push`.
- Matikan kembali tethering setelah push/pull selesai.

### 3. Apa yang Dilakukan Jika Lupa Push di Rumah?
Jika Anda sudah sampai di kampus dan menyadari lupa melakukan `git push` dari PC rumah kemarin malam:
> [!WARNING]
> **JANGAN PANIK DAN JANGAN MERUSAK RIWAYAT GIT!**
1. Buat branch baru di laptop agar pekerjaan di kampus tidak menabrak commit rumah:
   ```bash
   git checkout -b kerja-kampus
   ```
2. Kerjakan tugas Anda di branch `kerja-kampus`, lalu commit seperti biasa:
   ```bash
   git commit -m "feat: pekerjaan sementara di kampus"
   ```
3. Saat kembali ke rumah, push branch `kerja-kampus` ke GitHub, atau gunakan flashdisk untuk memindahkan diff, lalu satukan (*merge*) secara rapi di PC rumah.

---

## 5. Mengatasi Konflik (Conflict Resolution) Tanpa Panik

Jika suatu saat terjadi konflik (misalnya PC dan Laptop sama-sama melakukan edit pada file yang sama sebelum di-pull):

1. **Kenali Tanda Konflik:**
   Git akan memberi tahu: `CONFLICT (content): Merge conflict in ...`
2. **Lihat File yang Konflik:**
   ```bash
   git status
   ```
   File yang bertabrakan akan berstatus `both modified`.
3. **Buka File di Android Studio atau Editor Teks:**
   Cari blok penanda:
   ```kotlin
   <<<<<<< HEAD
   // Kode versi laptop Anda saat ini
   =======
   // Kode versi yang ditarik dari GitHub
   >>>>>>> main
   ```
4. **Pilih Kode yang Benar:**
   Hapus tanda `<<<<<<<`, `=======`, dan `>>>>>>>`, lalu rapikan kodenya sehingga hanya menyisakan implementasi terbaik yang valid.
5. **Simpan dan Selesaikan:**
   ```bash
   git add <nama_file_yang_diperbaiki>
   git commit -m "fix: resolve merge conflict between PC and laptop"
   git push origin main
   ```

---

## 6. Cheat Sheet Perintah Git Harian

| Perintah | Fungsi |
| :--- | :--- |
| `git status` | Melihat status file (apakah ada perubahan, file baru, atau commit tertunda). |
| `git pull origin main` | Mengambil dan menggabungkan perubahan terbaru dari GitHub ke komputer lokal. |
| `git add .` | Mendaftarkan semua file perubahan bersih ke antrean commit. |
| `git commit -m "pesan"` | Menyimpan rekaman perubahan lokal dengan deskripsi yang jelas. |
| `git push origin main` | Mengunggah commit lokal ke repository GitHub. |
| `git log --oneline -5` | Melihat 5 commit riwayat terakhir secara ringkas. |
| `git branch` | Melihat branch aktif saat ini (harus berada di `main`). |
| `git diff` | Melihat baris spesifik mana yang baru saja Anda ubah sebelum di-commit. |

---
*Dokumen ini dibuat otomatis sebagai standar operasional pengembangan tim SisaSayang.*
