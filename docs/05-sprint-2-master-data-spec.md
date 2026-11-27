# Dokumen Spesifikasi Sprint 2: Modul Data Induk & Manajemen Pengguna (Master Data)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Spesifikasi Detail Konstruksi) |
| **Sprint Target** | **Sprint 2: Data Induk Siswa, Guru, Kelas, & Pengguna** |
| **Dokumen Acuan** | `01-requirements-v1.1.md`, `02-analysis.md`, `03-design.md`, `04-implementation-plan.md` |
| **Status Dokumen** | **Menunggu Persetujuan Pengguna untuk Memulai Konstruksi** |

---

## 1. Latar Belakang & Urgensi Sprint 2

Pada **Sprint 1**, fondasi arsitektur sistem telah berhasil dibangun dan diverifikasi:
* Basis data fisik SQLite (`database/kesiswaan.db`) dengan **19 tabel relasional**.
* Autentikasi multi-peran dengan enkripsi BCrypt.
* Antarmuka Login modern dan kerangka utama desktop (`MainLayoutFrame`).

Modul-modul lanjutan seperti **Presensi Harian (Sprint 3)**, **Monitoring Poin Pelanggaran & BK (Sprint 4)**, serta **Laporan & Ekspor (Sprint 5)** seluruhnya memiliki ketergantungan mutlak (*hard dependency*) pada ketersediaan data siswa, kelas, dan guru. Oleh karena itu, **Sprint 2 berfokus pada pembangunan Modul Data Induk (Master Data)**.

---

## 2. Ruang Lingkup Pengerjaan (Scope of Work)

### 2.1 Model Entitas Data (POJO)
1. **`Department.java`**: Mewakili program keahlian di SMK Tanjung Priok 2 (Teknik Komputer dan Jaringan / TKJ, Teknik Bisnis Sepeda Motor / TBSM, Manajemen Perkantoran dan Layanan Bisnis / MPLB).
2. **`AcademicYear.java`**: Tahun pelajaran aktif dan semester (contoh: 2026/2027 Ganjil).
3. **`ClassRoom.java`**: Rombel kelas (tingkat X, XI, XII), jurusan, dan wali kelas terkait.
4. **`Teacher.java`**: Data pengajar, NIP, nama lengkap, kontak, status aktif, dan akun login terkait.
5. **`Student.java`**: Data identitas siswa (NIS, NISN, nama lengkap, jenis kelamin, kelas aktif, alamat, kontak orang tua/wali, status siswa).

### 2.2 Lapisan Akses Data (DAO - Data Access Object)
Menggunakan *JDBC Prepared Statements* dengan penanganan transaksi aman:
1. **`DepartmentDao.java`**: Query daftar jurusan dan detailnya.
2. **`AcademicYearDao.java`**: Mendapatkan tahun ajaran aktif dan riwayat tahun ajaran.
3. **`ClassRoomDao.java`**: CRUD rombongan belajar, kapasitas siswa, dan penugasan wali kelas.
4. **`TeacherDao.java`**: CRUD data guru, pencarian berdasarkan NIP/Nama, tautan akun pengguna.
5. **`StudentDao.java`**:
   * CRUD data induk siswa.
   * Pencarian cepat (*instant search*) berdasarkan kata kunci NIS, NISN, atau Nama.
   * Filter siswa per kelas dan per status (Aktif, Lulus, Pindah, Drop Out).
   * Verifikasi keunikan NIS dan NISN untuk mencegah duplikasi data.

### 2.3 Lapisan Logika Bisnis (Service Layer)
1. **`MasterDataService.java`**: Mengelola data referensi (jurusan, tahun ajaran, rombel kelas).
2. **`TeacherService.java`**: Validasi data guru, penugasan wali kelas pada satu kelas tertentu (mencegah bentrok wali kelas ganda).
3. **`StudentService.java`**: Validasi aturan bisnis siswa, validasi format NIS/NISN, transaksi penempatan kelas awal (*enrollment*), dan pembaruan status siswa.

### 2.4 Lapisan Antarmuka Pengguna (Swing UI Components)
Integrasi ke dalam area kerja `MainLayoutFrame`:
1. **Mekanisme Dynamic Content Switching**:
   * Saat item menu di sidebar diklik (misal: "Data Siswa", "Data Guru", "Data Kelas"), panel di area tengah berganti secara mulus tanpa membuat jendela baru.
2. **`StudentPanel.java` (Panel Manajemen Siswa)**:
   * **Toolbar Atas**: Tombol Tambah Siswa, Ubah, Hapus/Nonaktifkan, Kotak Pencarian Cepat (*Search box* dengan ikon kaca pembesar), dan Filter Dropdown Kelas.
   * **Tabel Modern (`JTable`)**: Menampilkan kolom NIS, NISN, Nama Lengkap, L/P, Kelas, Kontak Ortu, dan Status. Menggunakan FlatLaf styling dengan striping warna baris (*zebra stripes*) dan seleksi rapi.
   * **Dialog Form Siswa (`StudentFormDialog.java`)**: Modal pop-up dengan tab info pribadi dan info akademik untuk input/edit siswa secara terstruktur.
3. **`TeacherPanel.java` (Panel Manajemen Guru & Wali Kelas)**:
   * Tabel daftar guru, status penugasan wali kelas, dan dialog penugasan kelas binaan.
4. **`ClassRoomPanel.java` (Panel Manajemen Kelas)**:
   * Pengelolaan daftar kelas per tingkat dan penataan kapasitas.

---

## 3. Kriteria Keberhasilan (*Acceptance Criteria*)

1. **Integritas Basis Data**: Operasi CRUD siswa, guru, dan kelas tersimpan dengan benar di tabel `students`, `teachers`, `classes`, dan `class_enrollments` pada `database/kesiswaan.db`.
2. **Pencarian Cepat**: Pengguna dapat mencari data siswa secara langsung dengan mengetik NIS atau Nama, dan tabel langsung memfilter data tanpa macet (*non-blocking*).
3. **Validasi Input**: Sistem menolak penyimpanan jika NIS/NISN sudah terdaftar sebelumnya atau kolom wajib (nama, jenis kelamin) belum diisi.
4. **Pengujian Unit Otomatis**: Menghasilkan *unit test* (`StudentDaoTest`, `TeacherDaoTest`) dengan status **BUILD SUCCESS** pada `mvn test`.
5. **Estetika Antarmuka**: Tampilan tabel dan formulir serasi dengan tema modern FlatLaf yang sudah diterapkan pada form login.

---

## 4. Langkah Implementasi yang Diusulkan

Setelah dokumen ini disetujui, konstruksi kode akan dilakukan dalam urutan terstruktur:
1. Pembuatan POJO Model (`Department`, `AcademicYear`, `ClassRoom`, `Teacher`, `Student`).
2. Pembuatan DAO & Service (`ClassRoomDao`, `TeacherDao`, `StudentDao`, `StudentService`, dll).
3. Pembuatan Unit Test untuk memastikan seluruh kueri database bekerja sempurna.
4. Pembuatan UI Panel (`StudentPanel`, `TeacherPanel`, `ClassRoomPanel`) dan integrasinya ke Sidebar `MainLayoutFrame`.
5. Verifikasi interaktif dan *packaging* JAR terbaru.
