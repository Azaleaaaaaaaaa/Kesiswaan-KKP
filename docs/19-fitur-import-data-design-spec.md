# Dokumen Desain Teknis & Spesifikasi: Fitur Import Data Massal (Excel)

**Nomor Dokumen:** 19-FITUR-IMPORT-DATA-DESIGN-SPEC  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Implementasi (*Pending Implementation Approval*)  
**Fase SDLC:** Perancangan Sistem (*System Design & Specification Phase*)  

---

## 1. Ringkasan Desain (*Executive Summary*)

Berdasarkan keputusan pengguna, fitur import data massal dirancang dengan spesifikasi:
1. **Cakupan Penuh (*Full Scope*)**: Mendukung import massal **Data Siswa** dan **Data Guru & Staf** melalui format Microsoft Excel (`.xlsx`).
2. **Auto-Generate Akun Pengguna**: Opsi otomatis membuatkan akun login pengguna (`users`) untuk setiap siswa/guru yang di-import, sehingga Admin tidak perlu lagi mendaftarkan akun satu per satu.
3. **Penanganan Duplikasi Fleksibel (*Interactive Conflict Resolution*)**: Admin dapat memilih pada dialog preview apakah data dengan NIS/NIP yang sudah terdaftar akan **Dilewati (*Skip*)** atau **Diperbarui (*Update/Upsert*)**.
4. **Pustaka & Kinerja**: Menggunakan pustaka [`Apache POI (poi-ooxml)`](file:///g:/Kuliahan/KKP/pom.xml#L52-L57) yang sudah terpasang, dengan transaksi ACID SQLite (`setAutoCommit(false)`, `commit()`) untuk menjamin integritas data 100%.

---

## 2. Struktur Modul & Komponen (*Architecture & Components*)

```
[UI Layer]
  ├── StudentPanel.java            --> Tombol "Unduh Template" & "Import Excel"
  ├── TeacherPanel.java            --> Tombol "Unduh Template" & "Import Excel"
  └── ui.component.DataImportDialog.java (Baru)
        ├── File Chooser & Parser
        ├── Tabel Preview & Status Validasi (Siap / Duplikat / Error)
        └── Opsi Checkbox: [v] Buat Akun Otomatis | [ ] Perbarui Duplikat

[Service Layer]
  ├── service.DataImportService.java (Baru)
  │     ├── previewStudentImport(File) -> ImportPreviewResult<StudentImportRow>
  │     ├── executeStudentImport(rows, updateExisting, autoCreateAccounts)
  │     ├── previewTeacherImport(File) -> ImportPreviewResult<TeacherImportRow>
  │     └── executeTeacherImport(rows, updateExisting, autoCreateAccounts)
  └── util.ExcelTemplateGenerator.java (Baru)
        ├── generateStudentTemplate(File) -> Menghasilkan template Siswa (.xlsx)
        └── generateTeacherTemplate(File) -> Menghasilkan template Guru (.xlsx)

[DAO & Database Layer]
  ├── dao.StudentDao.java          --> Operasi create & update batch
  ├── dao.TeacherDao.java          --> Operasi create & update batch
  ├── dao.UserDao.java             --> Batch create akun pengguna + BCrypt hashing
  └── dao.ClassRoomDao.java        --> Lookup kelas otomatis berdasarkan nama kelas
```

---

## 3. Format Template Excel & Kolom Data

### 3.1. Template Data Siswa (`Template_Import_Siswa.xlsx`)
File template dilengkapi dengan baris contoh dan petunjuk pengisian:

| No Kolom | Nama Header | Tipe Data | Wajib? | Aturan Validasi & Penjelasan |
|---|---|---|---|---|
| A | `NIS` | Teks/Angka | **YA** | Nomor Induk Siswa unik (misal: `202401001`). Jika duplikat, mengikuti opsi skip/update. |
| B | `NISN` | Teks/Angka | Tidak | Nomor Induk Siswa Nasional (10 digit). |
| C | `Nama Lengkap` | Teks | **YA** | Nama lengkap siswa sesuai ijazah/akta. |
| D | `L/P` | Pilihan | **YA** | `L` (Laki-laki) atau `P` (Perempuan). |
| E | `Kelas` | Teks | **YA** | Nama kelas/rombel yang terdaftar di sistem (contoh: `X AKL 1`, `X TKJ 1`, `XI TKR 2`). Sistem otomatis memetakan ke ID kelas aktif. |
| F | `Tempat Lahir` | Teks | Tidak | Kota/kabupaten tempat lahir (misal: `Jakarta`). |
| G | `Tanggal Lahir` | Tanggal/Teks | Tidak | Format tanggal standar `YYYY-MM-DD` atau format Excel Date. |
| H | `Agama` | Teks | Tidak | `Islam`, `Kristen`, `Katolik`, `Hindu`, `Buddha`, `Konghucu`. |
| I | `Alamat` | Teks | Tidak | Alamat domisili lengkap siswa. |
| J | `No. Telepon Siswa` | Teks/Angka | Tidak | Nomor WhatsApp / ponsel siswa. |
| K | `Nama Orang Tua` | Teks | Tidak | Nama lengkap ayah/ibu/wali. |
| L | `No. HP Orang Tua` | Teks/Angka | Tidak | Nomor kontak darurat orang tua. |

### 3.2. Template Data Guru & Staf (`Template_Import_Guru.xlsx`)

| No Kolom | Nama Header | Tipe Data | Wajib? | Aturan Validasi & Penjelasan |
|---|---|---|---|---|
| A | `NIP` | Teks/Angka | **YA** | NIP resmi atau ID unik guru (misal: `198501152010011002`). |
| B | `Nama Lengkap` | Teks | **YA** | Nama lengkap dan gelar guru (misal: `Dra. Siti Munarsih, M.Pd`). |
| C | `L/P` | Pilihan | **YA** | `L` (Laki-laki) atau `P` (Perempuan). |
| D | `No. Telepon` | Teks/Angka | Tidak | Nomor ponsel / WhatsApp guru. |
| E | `Guru BK?` | Pilihan | **YA** | `Ya` (Jika guru Bimbingan Konseling) atau `Tidak` (Guru Mata Pelajaran). |

---

## 4. Mekanisme Pembuatan Akun Otomatis (*Auto-Generate Accounts*)

Jika opsi **"Otomatis Buat Akun Login"** dicentang saat import:

### 4.1. Pembuatan Akun Siswa
- **Username**: Diisi dari `NIS` siswa (misal: `202401001`).
- **Nama Tampilan**: Diisi dari `Nama Lengkap` siswa.
- **Kata Sandi Bawaan**: Nilai `NIS` siswa di-hash dengan **BCrypt** (`BCrypt.hashpw(nis, BCrypt.gensalt(10))`).
- **Role**: `SISWA`.
- **Status Akun**: `Aktif (1)`.
- **Relasi Database**: Kolom `students.user_id` otomatis dihubungkan ke ID akun baru yang tercipta.

### 4.2. Pembuatan Akun Guru & Staf
- **Username**: Diisi dari `NIP` guru.
- **Nama Tampilan**: Diisi dari `Nama Lengkap` guru (persis sama, menjamin integrasi pencatatan pelanggaran dan laporan).
- **Kata Sandi Bawaan**: Nilai `NIP` guru (atau default `guru123`) di-hash dengan **BCrypt**.
- **Role**: 
  - Jika kolom `Guru BK?` bernilai `Ya` -> `Role.GURU_BK`.
  - Jika `Tidak` -> `Role.GURU` (Guru Pengajar).
- **Status Akun**: `Aktif (1)`.
- **Relasi Database**: Kolom `teachers.user_id` otomatis dihubungkan ke ID akun baru yang tercipta.

---

## 5. Antarmuka Pengguna & Interaksi (*User Interface Flow*)

### 5.1. Penempatan Tombol pada Toolbar
Pada bagian kanan atas layar [`StudentPanel`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/student/StudentPanel.java) dan [`TeacherPanel`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/teacher/TeacherPanel.java):
```
[📥 Unduh Template]   [📤 Import Excel]   [+ Tambah Siswa / Guru]
```
- Tombol **"Unduh Template"**: Membuka dialog simpan file (`JFileChooser`), menghasilkan file contoh `.xlsx` siap isi.
- Tombol **"Import Excel"**: Membuka dialog pemilih file (`.xlsx`), kemudian langsung membuka `DataImportDialog`.

### 5.2. Dialog Preview Import (`DataImportDialog`)
Dialog berukuran proporsional (850x550 px) dengan tata letak modern:
1. **Header Banner**: Menampilkan nama file yang dipilih dan jalur berkasnya.
2. **Kartu Ringkasan (KPI Badges)**:
   - 🔵 Total Baris Terbaca: `125`
   - 🟢 Siap Disimpan: `120`
   - 🟡 Data Duplikat: `3` (NIS sudah ada di database)
   - 🔴 Data Bermasalah: `2` (Kolom wajib belum lengkap / kelas tidak ditemukan)
3. **Tabel Pratinjau**:
   - Kolom: Baris Ke, Status Validasi, NIS/NIP, Nama Lengkap, Kelas/Peran, Keterangan.
   - Baris berstatus warna FlatLaf: Hijau lembut (OK), Kuning lembut (Duplikat), Merah lembut (Error).
4. **Opsi Pengaturan**:
   - `[ ] Perbarui data yang sudah ada jika NIS/NIP sudah terdaftar (Update/Upsert)`
   - `[v] Otomatis buatkan akun login untuk data yang berhasil di-import`
5. **Tombol Aksi**:
   - `Batal` (Tutup dialog)
   - `Ganti File...` (Pilih file lain)
   - `Simpan & Import (120 Data)` (Eksekusi ke database)

---

## 6. Validasi & Penanganan Error (*Error Handling & Data Integrity*)

1. **Pengecekan Header**: Jika file Excel yang diunggah tidak memiliki struktur kolom yang sesuai template, sistem menampilkan peringatan *"Format kolom tidak sesuai template resmi"*.
2. **Validasi Rombel/Kelas**: Jika nama kelas pada Excel siswa tidak terdaftar di tabel `classes`, baris tersebut ditandai `ERROR: Kelas 'XII RPL 3' belum terdaftar di sistem` dan tidak akan membatalkan baris lain yang valid.
3. **Atomic Transaction**: Seluruh data yang valid disimpan menggunakan blok transaksi database `try { conn.setAutoCommit(false); ... conn.commit(); } catch { conn.rollback(); }`. Jika terjadi crash fatal pada level SQLite, tidak ada data setengah jadi yang tersimpan.

---

## 7. Rencana Tahap Selanjutnya (*Next Steps*)

Sesuai aturan alur SDLC bertahap:
- Dokumen desain teknis ini disusun untuk dievaluasi oleh pengguna.
- Setelah pengguna meninjau dan menyatakan **"disetujui, lanjut implementasi"**, implementasi kode akan dilakukan secara bertahap:
  1. Generator berkas template Excel (`ExcelTemplateGenerator`).
  2. Service pemroses dan validasi import (`DataImportService`).
  3. Dialog antarmuka pengguna (`DataImportDialog`).
  4. Penyambungan tombol di `StudentPanel` dan `TeacherPanel`.
  5. Pengujian unit otomatis (JUnit 5) dan verifikasi build.
