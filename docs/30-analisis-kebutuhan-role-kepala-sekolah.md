# 30 — Analisis Kebutuhan & Spesifikasi Hak Akses: Role Kepala Sekolah

> **Tahap SDLC**: Analisis Kebutuhan & Spesifikasi Hak Akses (Requirements Analysis & RBAC Specification)  
> **Tanggal**: 2026-10-26  
> **Permintaan**: Pembuatan role khusus Kepala Sekolah dengan akses setara Admin, namun tanpa hak input/mutasi data (*Read-Only & Executive Monitoring*).

---

## 1. Latar Belakang & Identifikasi Masalah

Pada tata kelola SMK Tanjung Priok 2:
1. **Admin TU (Tata Usaha)** bertindak sebagai operator teknis dan pengelola data operasional harian (entri siswa, rombel, akun, jadwal, konfigurasi data, dan import Excel).
2. **Kepala Sekolah** bertindak sebagai pimpinan eksekutif lembaga pendidikan yang memerlukan visibilitas menyeluruh (100% visibilitas) terhadap seluruh aspek kesiswaan, meliputi:
   - Data pokok siswa, profil guru, dan rombongan belajar.
   - Rekap kehadiran harian/bulanan dan tren absensi siswa.
   - Statistik pelanggaran tata tertib, akumulasi poin, status Surat Panggilan (SP), dan pembinaan BK.
   - Kotak aspirasi siswa (termasuk hasil moderasi).
   - Pusat pelaporan eksekutif (ekspor PDF ber-kop resmi dan Excel).

Namun, **Kepala Sekolah tidak boleh melakukan input/mutasi data operasional mentah** (Create, Update, Delete, Import). Hal ini bertujuan untuk:
- Mencegah kesalahan ketik atau modifikasi data yang tidak sengaja (*human error*).
- Menegakkan prinsip tata kelola yang baik (*Segregation of Duties* / Pemisahan Tanggung Jawab Operasional vs Pengawasan).
- Memastikan integritas data master dan transaksi kesiswaan tetap dipegang oleh staf administrasi yang berwenang.

---

## 2. Batasan Definisi: "Tidak Bisa Semua Hal Termasuk Input Data"

Dalam arsitektur aplikasi Kesiswaan SMK Tanjung Priok 2, aktivitas sistem dikelompokkan menjadi 3 kategori:

| Kategori Aktivitas | Deskripsi | Hak Akses Kepala Sekolah |
|---|---|:---:|
| **1. Mutasi Data (Input / CUD / Import)** | Tambah data baru (*Create*), ubah data (*Update*), hapus (*Delete*), import file Excel, reset sandi, ubah status, catat presensi, entri pelanggaran. | **DILARANG (HIDDEN / DISABLED)** |
| **2. Pengawasan (Read / View / Filter)** | Membuka seluruh menu, mencari data, memfilter tabel, melihat detail profil siswa/guru/kasus, melihat foto bukti pelanggaran, membaca aspirasi. | **DIIZINKAN PENUH (FULL ACCESS)** |
| **3. Pelaporan & Ekspor (Output / Reporting)** | Cetak laporan resmi ber-kop (PDF), ekspor data tabel ke Microsoft Excel (.xlsx), cetak lembar Surat Panggilan (SP) ortu. | **DIIZINKAN PENUH (FULL ACCESS)** |

> [!NOTE]
> Pencetakan laporan resmi dan ekspor Excel **tetap diizinkan** untuk Kepala Sekolah karena aktivitas tersebut merupakan fungsi *Output/Reporting* yang menjadi hak utama pimpinan sekolah untuk bahan rapat dinas dan evaluasi, bukan merupakan mutasi atau input data ke basis data.

---

## 3. Matriks Perbandingan Hak Akses (RBAC Matrix): ADMIN vs KEPALA SEKOLAH

Berikut adalah perbandingan hak akses rinci untuk setiap modul di aplikasi:

| Modul / Menu | Aksi / Fitur Spesifik | ADMIN | KEPALA SEKOLAH | Keterangan untuk Kepala Sekolah |
|---|---|:---:|:---:|---|
| **Dashboard** | Hero Welcome & Ringkasan Metrik Sekolah |  |  | Menampilkan ringkasan eksekutif seluruh sekolah. |
| | Widget Agenda & Aspirasi Masuk |  |  | Dapat memantau aspirasi yang perlu perhatian. |
| | Tombol Pintasan Cepat (*Quick Action*) |  | * | Pintasan dialihkan ke navigasi pemantauan (tanpa tombol "+ Tambah Siswa" atau "+ Tambah Guru"). |
| **Data Siswa** | Lihat Direktori, Cari, Filter, Lihat Detail |  |  | Akses data lengkap seluruh rombel dan status kesiswaan. |
| | Unduh Template Excel |  |  | Dibolehkan untuk referensi format data. |
| | Import Data Siswa dari Excel |  | ❌ | Disembunyikan / Nonaktif. |
| | Tambah Siswa Baru |  | ❌ | Tombol `Tambah Siswa` disembunyikan. |
| | Ubah Data Siswa & Hapus Siswa |  | ❌ | Tombol `Ubah` dan `Hapus` disembunyikan. |
| **Data Guru & Staf** | Lihat Daftar Guru, NUPTK, Penugasan |  |  | Akses data seluruh tenaga pendidik. |
| | Import Data Guru dari Excel |  | ❌ | Disembunyikan / Nonaktif. |
| | Tambah Guru Baru |  | ❌ | Tombol `Tambah Guru` disembunyikan. |
| | Ubah Data & Hapus Guru |  | ❌ | Tombol `Ubah` dan `Hapus` disembunyikan. |
| **Rombel Kelas** | Lihat Daftar Rombel & Wali Kelas |  |  | Akses seluruh kelas dari kelas X s/d XII. |
| | Tambah Kelas, Ubah, Hapus Kelas |  | ❌ | Tombol aksi CUD disembunyikan. |
| **Akun Pengguna** | Buka Menu Akun Pengguna |  |  | Dapat melihat daftar akun dan peran yang aktif (audit pengawasan). |
| | Tambah Akun Pengguna Baru |  | ❌ | Disembunyikan. |
| | Ubah Peran Pengguna (*Change Role*) |  | ❌ | Disembunyikan. |
| | Reset Kata Sandi Pengguna |  | ❌ | Disembunyikan. |
| | Ubah Status (Aktif/Nonaktif) & Hapus Akun |  | ❌ | Disembunyikan. |
| **Presensi Siswa** | Input Presensi Harian Siswa | ❌ | ❌ | Admin & Kepsek tidak menginput presensi harian (tugas Guru Piket / Wali Kelas). |
| | Rekap Bulanan Presensi Seluruh Kelas |  |  | Memantau tingkat kehadiran, izin, sakit, alpa per rombel. |
| | Ekspor Rekap Presensi Bulanan (Excel) |  |  | Membantu evaluasi kedisiplinan belajar. |
| **Kedisiplinan & BK** | Lihat Daftar Pelanggaran & Filter Kejadian |  |  | Memantau seluruh insiden pelanggaran siswa. |
| | Lihat Foto Bukti Pelanggaran |  |  | Verifikasi visual bukti kejadian. |
| | Catat Pelanggaran Baru |  | ❌ | Tombol `Catat Pelanggaran Baru` disembunyikan. |
| | Tindak Lanjut Sanksi (Ubah Status Sanksi) |  | ❌ | Dilakukan oleh Guru BK / Wali Kelas / Admin. |
| | Cetak Surat Panggilan / SP (PDF Resmi) |  |  | Kepala Sekolah dapat mencetak SP untuk tanda tangan/arsip. |
| | Hapus Catatan Pelanggaran |  | ❌ | Disembunyikan. |
| | Monitoring Ambang Poin & Sanksi Bertahap |  |  | Memantau siswa berisiko SP1, SP2, SP3, atau DO. |
| | Layanan Bimbingan Konseling (BK) |  |  | Akses supervisi catatan konseling siswa. |
| | Tambah Sesi Konseling Baru | ❌/ | ❌ | Murni tugas Guru BK. |
| | Master Aturan & Bobot Poin |  |  | Akses membaca buku pedoman aturan. |
| | Tambah / Edit / Hapus Master Aturan |  | ❌ | Disembunyikan. |
| **Kotak Aspirasi** | Membaca Seluruh Aspirasi Siswa |  |  | Mengetahui keluhan dan masukan peserta didik. |
| | Menampilkan Aspirasi Termoderasi (Hidden) |  |  | Kepala Sekolah berhak melihat konten yang disaring. |
| | Input Aspirasi Siswa | ❌ | ❌ | Bukan tugas pimpinan. |
| | Buka & Beri Tanggapan Aspirasi |  | ❌ | Disposisi tanggapan operasional dipegang Admin/BK (atau konfirmasi opsi). |
| | Tandai Selesai & Moderasi/Sembunyikan |  | ❌ | Disembunyikan. |
| | Kelola Kategori Aspirasi |  | ❌ | Disembunyikan. |
| **Pusat Laporan** | Cetak Laporan PDF Kop Resmi (Presensi, Disiplin, BK) |  |  | Akses penuh cetak dokumen pelaporan resmi sekolah. |
| | Ekspor Data ke Microsoft Excel (.xlsx) |  |  | Akses penuh ekspor data mentah untuk evaluasi. |

---

## 4. Dampak Perubahan Teknis & Arsitektur

### 4.1. Skema Basis Data (`schema.sql` & `DatabaseConfig.java`)
- Kolom `role` pada tabel `users` memiliki constraint `CHECK (role IN ('ADMIN', 'GURU', 'GURU_PIKET', 'WALI_KELAS', 'GURU_BK', 'SISWA'))`.
- Perlu penambahan nilai `'KEPALA_SEKOLAH'` pada CHECK constraint melalui mekanisme migrasi otomatis di `DatabaseConfig.java`.

### 4.2. Model & Enum (`Role.java`)
- Tambah konstanta `KEPALA_SEKOLAH("Kepala Sekolah")`.

### 4.3. Navigasi & Tampilan Utama (`MainLayoutFrame.java`)
- Tambah badge warna khusus untuk Kepala Sekolah (misalnya *Royal Violet* `#6366F1` atau *Deep Indigo* `#4338CA` yang elegan dan mencerminkan otoritas pimpinan).
- Menampilkan seluruh menu navigasi utama (Data Siswa, Data Guru, Rombel Kelas, Akun Pengguna, Presensi Siswa, Kedisiplinan & BK, Kotak Aspirasi, Pusat Laporan).

### 4.4. Panel-Panel UI (Enforcement Read-Only)
- `StudentPanel`: Sembunyikan `btnAdd`, `btnImport`, `btnEdit`, `btnDelete`. Tampilkan tombol `btnDetail`.
- `TeacherPanel`: Sembunyikan `btnAdd`, `btnImport`, `btnEdit`, `btnDelete`. Tampilkan mode detail/lihat rincian.
- `ClassRoomPanel`: Sembunyikan `btnAdd`, `btnEdit`, `btnDelete`.
- `UserPanel`: Sembunyikan `btnAdd`, `btnChangeRole`, `btnResetPass`, `btnToggleStatus`, `btnDelete`. Tabel tetap bisa dilihat dan dicari/difilter.
- `AttendancePanel`: Sama persis seperti Admin, hanya menampilkan tab `createRecapTab()` (tanpa tab input presensi).
- `DisciplinePanel`: Sembunyikan `btnAdd` (Catat Pelanggaran Baru), `btnDelete`, dan pengeditan pada master aturan. Tombol `btnParentNotice` (Cetak SP) dan `btnPhoto` tetap aktif. Tab BK berstatus supervisi (*Read-Only*).
- `FeedbackPanel`: Sembunyikan tombol aksi operasional moderasi dan tambah kategori.
- `DashboardPanel`: Tampilkan kartu eksekutif dengan statistik makro dan pintasan langsung ke modul pemantauan.

### 4.5. Service Layer Authorization
- `AttendanceService.canRecordAttendance(...)`: Tolak jika role `KEPALA_SEKOLAH`.
- `CounselingService.canAccess(...)`: Berikan akses *read* untuk `KEPALA_SEKOLAH`.
- `FeedbackService`: Izinkan `KEPALA_SEKOLAH` melihat daftar aspirasi dan aspirasi yang dimoderasi.
- `UserService.updateRole(...)` & `UserService.deleteUser(...)`: Tolak mutasi jika aktor adalah `KEPALA_SEKOLAH`.

---

## 5. Poin Konfirmasi Kebijakan untuk Pengguna

Sebelum masuk ke tahap perancangan teknis dan implementasi, ada 2 poin konfirmasi yang perlu disepakati:

1. **Akses Menu Akun Pengguna (`UserPanel`)**:
   - *Opsi A (Rekomendasi)*: Menu `Akun Pengguna` tetap muncul di sidebar Kepala Sekolah, namun dalam mode **Read-Only** (Kepala Sekolah dapat memantau siapa saja guru/staf yang memiliki akun serta peran masing-masing demi fungsi supervisi dan audit, tetapi tidak bisa mengubah, mereset password, atau menghapus).
   - *Opsi B*: Menu `Akun Pengguna` sama sekali disembunyikan dari sidebar Kepala Sekolah (hanya Admin TU yang dapat mengakses).

2. **Kotak Aspirasi Siswa (`FeedbackPanel`)**:
   - *Opsi A (Rekomendasi)*: Kepala Sekolah murni memantau seluruh aspirasi siswa (termasuk yang disaring/moderasi), namun tidak melakukan input balasan di sistem (balasan operasional dilakukan oleh Admin TU / Guru BK).
   - *Opsi B*: Kepala Sekolah diperkenankan memberikan tanggapan resmi (*disposisi pimpinan*) langsung pada kotak aspirasi.

---

## 6. Kesimpulan & Rekomendasi

Kebutuhan pembuatan role **Kepala Sekolah** sangat selaras dengan prinsip tata kelola sistem informasi sekolah modern:
- Memberikan **transparansi dan pengawasan penuh (Executive Oversight)** bagi pimpinan sekolah tanpa bergantung pada permintaan cetak manual ke staf TU.
- Mengamankan data dari risiko ketidaksengajaan modifikasi data (*Zero Mutation / Strict Read-Only on Transactions*).
- Memaksimalkan pemanfaatan modul **Pusat Laporan** dan **Rekapitulasi Presensi & Kedisiplinan** sebagai instrumen pengambilan keputusan.

Dokumen perancangan teknis akan disiapkan setelah Anda meninjau dan menyetujui hasil analisis kebutuhan di atas.
