# 31 — Dokumen Hasil Implementasi: Role Khusus Kepala Sekolah

> **Nomor Dokumen**: 31-IMPLEMENTASI-ROLE-KEPALA-SEKOLAH  
> **Tahap SDLC**: Implementasi & Pengujian (*Implementation & Verification Phase*)  
> **Tanggal**: 26 Oktober 2026  
> **Status**: Selesai Diimplementasikan & Lolos Seluruh Pengujian Otomatis (49/49 Tests Pass)  
> **Permintaan**: Pembuatan role khusus Kepala Sekolah dengan akses setara Admin, namun tanpa hak input/mutasi data (*Read-Only & Executive Monitoring*).

---

## 1. Ringkasan Eksekutif (*Executive Summary*)

Sesuai persetujuan pengguna atas dokumen analisis [30-analisis-kebutuhan-role-kepala-sekolah.md](file:///g:/Kuliahan/KKP/docs/30-analisis-kebutuhan-role-kepala-sekolah.md), telah diimplementasikan secara komprehensif role khusus **Kepala Sekolah** (`Role.KEPALA_SEKOLAH`):

1. **Prinsip Utama (Zero Data Mutation & Full Executive Visibility)**:
   - **100% Visibilitas Menu**: Kepala Sekolah dapat mengakses seluruh modul sistem (Dashboard Eksekutif, Data Siswa, Data Guru & Staf, Rombel Kelas, Akun Pengguna, Rekap Presensi Siswa, Kedisiplinan & BK, Kotak Aspirasi, dan Pusat Laporan).
   - **Zero Data Mutation (Read-Only)**: Seluruh tombol entri data, edit, hapus, import Excel, reset sandi, ubah status sanksi, dan tanggapan tertulis disembunyikan/dinonaktifkan secara otomatis.
   - **Hak Cetak Laporan Penuh**: Kepala Sekolah memiliki akses 100% untuk mengekspor dokumen resmi dan laporan eksekutif (PDF ber-kop resmi dan Microsoft Excel), serta mencetak dokumen Surat Panggilan (SP) orang tua siswa.

2. **Akun Pengguna Default**:
   - Sistem migrasi otomatis basis data telah menambahkan akun bawaan:
     - **Username**: `kepsek`
     - **Nama Lengkap**: `Drs. H. Ahmad Fauzi, M.Pd. (Kepala Sekolah)`
     - **Peran**: `Kepala Sekolah` (`Role.KEPALA_SEKOLAH`)
     - **Password Default**: `admin123`

---

## 2. Rincian Modifikasi Berkas Sumber Kode

Berikut adalah berkas-berkas yang telah dibuat dan disesuaikan:

| No | Berkas Sumber Kode | Perubahan yang Diterapkan |
|---|---|---|
| 1 | [Role.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/Role.java) | Menambahkan enum konstanta `KEPALA_SEKOLAH("Kepala Sekolah")`. |
| 2 | [schema.sql](file:///g:/Kuliahan/KKP/src/main/resources/database/schema.sql) | Memperbarui constraint CHECK kolom `role` pada tabel `users` untuk menyertakan `'KEPALA_SEKOLAH'`. |
| 3 | [DatabaseConfig.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/config/DatabaseConfig.java) | Menambahkan skrip migrasi otomatis SQLite untuk memperbarui CHECK constraint tabel `users` serta membuat akun default `kepsek` jika belum ada. |
| 4 | [UiTheme.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/component/UiTheme.java) | Menambahkan styling khusus untuk badge peran `Kepala Sekolah` dengan warna *Royal Indigo* (`#4F46E5`). |
| 5 | [MainLayoutFrame.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java) | Mengonfigurasi sidebar agar Kepala Sekolah dapat mengakses menu `USER` (Akun Pengguna) dan `FEEDBACK` (Kotak Aspirasi), serta menetapkan badge header berwarna *Royal Indigo*. |
| 6 | [DashboardPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/DashboardPanel.java) | Mengimplementasikan `buildKepalaSekolahView()` yang menampilkan Hero Card pimpinan, 4 kartu metrik sekolah, widget pengawasan mutu & ketertiban, serta 8 tombol pintasan pemantauan tanpa tombol input. |
| 7 | [StudentPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/student/StudentPanel.java) | Mengalihkan interaksi untuk role Kepala Sekolah ke mode *Read-Only*: tombol `Tambah Siswa`, `Import Excel`, `Ubah`, dan `Hapus` disembunyikan; tombol `Lihat Rincian` aktif dan klik ganda membuka profil lengkap siswa. |
| 8 | [TeacherPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/teacher/TeacherPanel.java) | Menyembunyikan tombol mutasi data guru dan menyediakan tombol `Lihat Rincian` serta dialog profil detail guru saat klik ganda. |
| 9 | [ClassRoomPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/classroom/ClassRoomPanel.java) | Menyembunyikan tombol `Tambah Kelas`, `Ubah`, `Hapus`, serta menonaktifkan klik ganda edit bagi Kepala Sekolah. |
| 10 | [UserPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/user/UserPanel.java) | Menyembunyikan tombol `Tambah Akun`, `Ubah Peran`, `Reset Sandi`, `Ubah Status`, dan `Hapus`. Menampilkan label *"Mode Supervisi Eksekutif (Read-Only)"* dan menambahkan filter `KEPALA_SEKOLAH`. |
| 11 | [UserChangeRoleDialog.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/user/UserChangeRoleDialog.java) | Menambahkan opsi peran `Kepala Sekolah` beserta penjelasan deskripsi hak akses eksekutif agar Admin TU dapat menetapkan role ini. |
| 12 | [AttendancePanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/attendance/AttendancePanel.java) | Mengarahkan Kepala Sekolah secara eksklusif ke tab **Rekapitulasi Bulanan** dan menyembunyikan tab input presensi harian. |
| 13 | [AttendanceService.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/AttendanceService.java) | Memastikan `canInputDailyAttendance` bernilai `false` dan `validateEditAccess` menolak penyimpanan presensi harian dari akun Kepala Sekolah. |
| 14 | [DisciplinePanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/DisciplinePanel.java) | Menyembunyikan tombol `Catat Pelanggaran`, `Tindak Lanjut / Sanksi`, dan `Hapus` bagi Kepala Sekolah. Mengizinkan `Cetak Surat SP / Panggilan (PDF)`, `Lihat Foto Bukti`, dan mode supervisi pada Tab BK. |
| 15 | [CounselingService.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/CounselingService.java) | Mengizinkan akses baca supervisi bagi Kepala Sekolah (`canAccess = true`), dan memblokir mutasi (tambah, ubah, hapus) sesi konseling dengan pesan `SecurityException`. |
| 16 | [FeedbackPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java) | Mengizinkan filter moderasi pesan disembunyikan untuk Kepala Sekolah. Mengubah tombol tanggapan menjadi `Buka & Baca Aspirasi` dan menyembunyikan aksi mutasi. |
| 17 | [FeedbackDetailDialog.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackDetailDialog.java) | Menonaktifkan `staffMode` (form input balasan) saat dibuka oleh Kepala Sekolah, sehingga hanya menampilkan riwayat pesan dan tombol Tutup. |
| 18 | [FeedbackService.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/FeedbackService.java) | Mengizinkan `ensureStaffAccess` dan `getInboxForStaff` bagi Kepala Sekolah, serta memblokir metode `addOfficialResponse` dan `updateStatus`. |
| 19 | [KepalaSekolahRoleTest.java](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/KepalaSekolahRoleTest.java) | Berkas pengujian unit baru (5 pengujian) untuk memverifikasi seluruh batasan hak akses dan ketersediaan akun default. |

---

## 3. Matriks Hak Akses Terverifikasi

| Modul | Hak Akses Kepala Sekolah | Perlindungan Antarmuka (UI) | Perlindungan Service Layer |
|---|---|---|---|
| **Dashboard** | Monitoring Makro | Tampilan Hero Eksekutif & 8 Pintasan Supervisi | `DashboardService.getAdminDashboardData()` |
| **Data Siswa** | Read-Only & Detail | Tombol CUD & Import disembunyikan; Tombol `Lihat Rincian` aktif | Read-Only |
| **Data Guru** | Read-Only & Detail | Tombol CUD & Import disembunyikan; Tombol `Lihat Rincian` aktif | Read-Only |
| **Rombel Kelas** | Read-Only | Tombol Tambah, Ubah, Hapus disembunyikan | Read-Only |
| **Akun Pengguna** | Supervisi & Audit | Label Supervisi aktif; Tombol Tambah, Ubah Peran, Reset Sandi disembunyikan | Proteksi di UI & `UserService` |
| **Presensi Siswa** | Rekap Bulanan Saja | Hanya Tab Rekap Bulanan yang ditampilkan | `AttendanceService.validateEditAccess` melempar `IllegalArgumentException` |
| **Kedisiplinan & BK** | Monitoring, Bukti & Cetak SP | Tombol `Catat Pelanggaran` & `Tindak Lanjut` disembunyikan; Tombol `Cetak SP (PDF)` & `Lihat Foto` aktif | `CounselingService` melempar `SecurityException` saat mutasi |
| **Kotak Aspirasi** | Monitoring Menyeluruh | Form balasan & tombol tandai selesai disembunyikan; Checkbox moderasi aktif | `FeedbackService` melempar `SecurityException` saat mutasi |
| **Pusat Laporan** | Cetak Dokumen & Ekspor Excel | Akses Penuh (PDF Kop Resmi & Excel .xlsx) | Akses Penuh |

---

## 4. Hasil Pengujian Otomatis (*Automated Test Suite*)

Seluruh pengujian unit berjalan menggunakan JUnit 5 melalui `scratch/run_test.bat`. Sebanyak **49 pengujian** berhasil lulus 100% tanpa kegagalan:

```
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.AttendanceServiceTest (4 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DashboardServiceTest (5 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DatabaseConfigTest (1 test) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DataImportServiceTest (4 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DisciplineServiceTest (11 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.FeedbackAndReportTest (8 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.KepalaSekolahRoleTest (5 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.MasterDataTest (4 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.SecurityUtilTest (1 test) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.TableSortingAndNavigationTest (4 tests) - SUCCESS
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.UserServiceTest (2 tests) - SUCCESS

Results:
Tests run: 49, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 5. Kesimpulan & Status Akhir

Implementasi role khusus **Kepala Sekolah** telah selesai secara menyeluruh, mencakup lapisan skema basis data SQLite, model domain, antarmuka pengguna (UI), lapisan servis bisnis (*security enforcement*), serta pengujian otomatis.
