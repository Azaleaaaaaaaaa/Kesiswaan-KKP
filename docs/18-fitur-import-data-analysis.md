# Dokumen Analisis Kebutuhan & Kelayakan: Fitur Import Data Massal (Excel)

**Nomor Dokumen:** 18-FITUR-IMPORT-DATA-ANALYSIS  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending User Approval*)  
**Fase SDLC:** Analisis Kebutuhan & Kelayakan (*Requirements & Feasibility Analysis*)  

---

## 1. Latar Belakang & Analisis Kelayakan (*Feasibility Analysis*)

### 1.1. Latar Belakang Kebutuhan
Dalam operasional tata usaha sekolah, menginput data master satu per satu (seperti ratusan peserta didik baru dan puluhan guru/staf) melalui form dialog manual memerlukan waktu yang sangat lama dan rentan kesalahan ketik (*human error*). Pihak sekolah biasanya sudah memiliki data dalam bentuk lembar kerja spreadsheet (dari Dapodik Kemdikbud, formulir PPDB, atau buku induk administrasi).

### 1.2. Analisis Kelayakan Teknis (*Technical Feasibility*)
**Kesimpulan: SANGAT MEMUNGKINKAN DAN SANGAT DIREKOMENDASIKAN.**

| Aspek | Kondisi Sistem Saat Ini | Kelayakan |
|---|---|---|
| **Pustaka Pemroses Excel** | Proyek sudah memiliki dependensi [`org.apache.poi:poi-ooxml:5.2.5`](file:///g:/Kuliahan/KKP/pom.xml#L52-L57). Pustaka ini mendukung pembacaan berkas Excel modern (`.xlsx`) secara komprehensif. | **100% Siap (Tanpa dependensi baru)** |
| **Arsitektur DAO & Transaksi** | [`StudentDao`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/StudentDao.java#L193-L228) dan [`TeacherDao`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/TeacherDao.java) sudah menggunakan transaksi JDBC (`setAutoCommit(false)`, `commit()`, `rollback()`), sehingga import batch ratusan baris aman dari kegagalan data parsial. | **100% Siap** |
| **Pencocokan Rombel / Kelas** | Sistem dapat mencocokkan teks kolom nama kelas di Excel (contoh: `"X AKL 1"`, `"XI TKJ 2"`) langsung ke ID kelas yang sesuai di database secara otomatis. | **Siap Diterapkan** |
| **Dampak Performa** | Pembacaan dan penyimpanan 500–1.000 baris data via POI dan SQLite batch transaction hanya memerlukan waktu < 2 detik pada Java 17+. | **Sangat Cepat & Ringan** |

---

## 2. Ruang Lingkup Data yang Dapat Di-import

Berdasarkan struktur data sistem, fitur import massal dapat mencakup kategori data berikut:

### 2.1. Prioritas Utama: Data Induk Siswa (*Master Students*)
Data ini memiliki volume terbesar (300–1.000+ siswa per sekolah).
- **Kolom Standar Template Excel:**
  1. `NIS` *(Wajib, Unik, misal: 202401001)*
  2. `NISN` *(Opsional, 10 digit)*
  3. `Nama Lengkap` *(Wajib)*
  4. `Jenis Kelamin` *(Wajib: L / P)*
  5. `Nama Kelas / Rombel` *(Wajib, harus sesuai rombel terdaftar, misal: X AKL 1)*
  6. `Tempat Lahir` *(Opsional)*
  7. `Tanggal Lahir` *(Opsional, format: YYYY-MM-DD atau DD/MM/YYYY)*
  8. `Agama` *(Opsional: Islam, Kristen, Katolik, Hindu, Buddha, Konghucu)*
  9. `Alamat` *(Opsional)*
  10. `No. Telepon Siswa` *(Opsional)*
  11. `Nama Orang Tua / Wali` *(Opsional)*
  12. `No. HP Orang Tua / Wali` *(Opsional)*
  13. `Status Siswa` *(Opsional, bawaan: AKTIF)*

### 2.2. Prioritas Kedua: Data Guru & Staf (*Master Teachers*)
Membantu pendaftaran staf pengajar secara serentak agar selaras dengan data akun guru.
- **Kolom Standar Template Excel:**
  1. `NIP` *(Wajib, Unik)*
  2. `Nama Lengkap` *(Wajib)*
  3. `Jenis Kelamin` *(Wajib: L / P)*
  4. `No. Telepon / HP` *(Opsional)*
  5. `Apakah Guru BK / Konselor?` *(Ya / Tidak)*

### 2.3. Fitur Tambahan Terintegrasi: Pembuatan Akun Otomatis (*Auto-Generate User Accounts*)
Saat admin meng-import Data Siswa atau Guru, sistem dapat menyediakan opsi centang:
- **"Otomatis Buat Akun Login untuk Siswa / Guru yang Di-import"**:
  - Akun Siswa: `Username` = NIS atau NISN, `Password Default` = NIS, `Role` = `SISWA`.
  - Akun Guru: `Username` = NIP, `Password Default` = NIP, `Role` = `GURU`.
- **Manfaat:** Admin tidak perlu lagi membuat akun login satu per satu di menu Akun Pengguna, langsung terhubung secara presisi dengan data pokok siswa/guru.

---

## 3. Alur Kerja Fitur Import (*Import Workflow*)

```
[Admin Buka Panel Siswa / Guru]
               │
               ▼
   [Klik "Unduh Template Excel"]  ───► Menghasilkan file "Template_Import_Siswa.xlsx"
               │
   [Admin Mengisi Data di Excel]
               │
               ▼
     [Klik "Import dari Excel"]   ───► Membuka File Chooser (.xlsx)
               │
               ▼
    [Validasi Format & Data]      ───► Cek kolom wajib (NIS, Nama, L/P, Kelas)
               │                  ───► Cek apakah kelas terdaftar di database
               │                  ───► Cek duplikasi NIS terhadap database
               ▼
    [Dialog Ringkasan & Konfirmasi]
    - Total baris terbaca : 150
    - Data valid / siap import : 148
    - Data bermasalah (error) : 2 (baris 15 NIS kosong, baris 30 kelas tidak valid)
    - Opsi penanganan data duplikat: "Lewati (Skip)" atau "Perbarui (Update)"
               │
        [Klik "Lanjutkan"]
               │
               ▼
[Eksekusi Database Batch Transaction]
               │
               ▼
    [Laporan Hasil Import Selesai] ───► Notifikasi Berhasil & Tabel Langsung Refresh
```

---

## 4. Rencana Perubahan Komponen UI (*User Interface Design*)

Penempatan tombol dirancang rapi dan selaras dengan estetika FlatLaf UI yang sudah ada:

1. **Pada Toolbar Master Data (misal `StudentPanel`):**
   - Menambahkan tombol sekunder **"Unduh Template"** (icon Excel/download).
   - Menambahkan tombol utama kedua **"Import Excel"** di sebelah tombol "+ Tambah Siswa".
2. **Dialog Preview & Progress Import (`ImportPreviewDialog`):**
   - Menampilkan tabel verifikasi data sebelum commit ke database.
   - Kolom status per baris: `SIAP`, `DUPLIKAT (AKAN DILEWATI)`, atau `ERROR: KELAS TIDAK DITEMUKAN`.
   - Progress bar saat proses import data dalam jumlah besar.

---

## 5. Pertanyaan Klarifikasi Kebutuhan (*Clarification Questions*)

Untuk memastikan rancangan implementasi sesuai dengan kebutuhan operasional di lapangan:

1. **Cakupan Data yang Ingin Diberikan Fitur Import:**
   - [A] **Data Siswa saja** terlebih dahulu (prioritas utama).
   - [B] **Data Siswa DAN Data Guru**.
   - [C] **Lengkap**: Data Siswa, Data Guru, sekaligus opsi *Auto-Generate Akun Login*.
2. **Format Berkas:**
   - Apakah cukup format **Microsoft Excel (`.xlsx`)** yang standar, atau perlu juga mendukung format CSV? *(Rekomendasi: `.xlsx` lebih aman karena format tanggal dan kolom tidak terpengaruh delimiter regional Windows).*
3. **Penanganan Data yang Sudah Terdaftar (Duplikat NIS/NIP):**
   - [A] **Lewati (*Skip*)**: Data lama tidak diubah, hanya data baru yang dimasukkan.
   - [B] **Perbarui (*Update/Upsert*)**: Jika NIS sudah ada, update data siswa tersebut sesuai baris di Excel.
   - [C] **Pilihan Interaktif**: Berikan pilihan centang di dialog import ("Perbarui jika sudah ada").
