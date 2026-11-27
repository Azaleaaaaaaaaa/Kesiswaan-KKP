# Dokumen Spesifikasi Sprint 3: Modul Presensi Harian & Rekapitulasi (Attendance)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Spesifikasi Detail Konstruksi) |
| **Sprint Target** | **Sprint 3: Modul Presensi Harian & Rekapitulasi Kehadiran Siswa** |
| **Dokumen Acuan** | `01-requirements-v1.1.md`, `02-analysis.md`, `03-design.md`, `04-implementation-plan.md`, `04-implementation-progress.md` |
| **Status Dokumen** | **Menunggu Persetujuan Pengguna untuk Memulai Konstruksi Kode** |

---

## 1. Latar Belakang & Urgensi Sprint 3

Setelah **Sprint 1** (Fondasi, Keamanan, & Skema Basis Data) dan **Sprint 2** (Data Induk & Manajemen Akun 3 Kolom) berhasil diselesaikan dan terverifikasi secara penuh:
* Sistem telah memiliki struktur master data lengkap: Rombel Kelas, Jurusan (TKJ, TBSM, MPLB), Guru/Wali Kelas, dan Siswa aktif.
* Sistem telah memiliki mekanisme akun pengguna dengan 3 atribut kredensial (*Nama Pengguna untuk sapaan dashboard & info*, *ID Unik Login seperti NIS/NIP/email*, serta *Kata Sandi*).

**Presensi Harian Siswa** adalah aktivitas operasional paling mendasar di sekolah yang dilakukan setiap hari belajar aktif. Modul Presensi ini memiliki urgensi kritis karena:
1. **Pondasi Kedisiplinan & BK (Sprint 4)**: Ketidakhadiran tanpa keterangan (*Alpa/Bolos*) secara otomatis berkorelasi dengan pemantauan kedisiplinan dan pemicu ambang batas sanksi konseling Guru BK.
2. **Bahan Pelaporan Wali Kelas & Sekolah (Sprint 5)**: Rekapitulasi persentase kehadiran (Hadir, Sakit, Izin, Alpa) merupakan komponen mutlak dalam pencetakan buku raport siswa dan laporan bulanan kesiswaan ke Kepala Sekolah.

---

## 2. Analisis Skema Basis Data & Integritas Relasional

Modul presensi memanfaatkan tabel fisik `attendances` yang telah didefinisikan pada `schema.sql` dan berelasi langsung dengan `class_enrollments`:

```sql
CREATE TABLE IF NOT EXISTS attendances (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    enrollment_id INTEGER NOT NULL,
    attendance_date TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('HADIR', 'SAKIT', 'IZIN', 'ALPA')),
    notes TEXT,
    updated_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    updated_by INTEGER,
    FOREIGN KEY (enrollment_id) REFERENCES class_enrollments(id) ON DELETE CASCADE,
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE (enrollment_id, attendance_date)
);
```

### Karakteristik & Aturan Integritas Data:
1. **Keunikan Rekaman (`UNIQUE(enrollment_id, attendance_date)`)**: Menjamin satu siswa hanya memiliki tepat 1 status kehadiran per tanggal kalender. Operasi penyimpanan ulang pada tanggal yang sama akan bertindak sebagai *Update* (mengoreksi status sebelumnya), bukan membuat baris ganda.
2. **Audit Jejak Pembaruan (`updated_at` & `updated_by`)**: Mencatat waktu terakhir absensi diperbarui dan ID staf/pengajar yang melakukan penginputan atau perubahan.

---

## 3. Rencana Komponen & Ruang Lingkup Pengerjaan (Scope of Work)

### 3.1 Model Entitas POJO & Data Transfer Object (DTO)
1. **`AttendanceStatus.java` (Enum)**:
   * Nilai: `HADIR`, `SAKIT`, `IZIN`, `ALPA`.
   * Atribut pembantu: label tampilan bahasa Indonesia, warna badge badge UI (`#10B981` untuk Hadir, `#3B82F6` untuk Izin, `#F59E0B` untuk Sakit, `#EF4444` untuk Alpa).
2. **`Attendance.java` (Model POJO)**:
   * Menyimpan id, `enrollmentId`, `studentId`, `studentNis`, `studentName`, `className`, `attendanceDate`, `status`, `notes`, `updatedAt`, `updatedBy`.
3. **`AttendanceSummaryDto.java` (DTO Rekapitulasi)**:
   * Agregasi jumlah total pertemuan, total Hadir, total Sakit, total Izin, total Alpa, serta persentase kehadiran per siswa atau per rombel kelas.

### 3.2 Lapisan Akses Data (DAO - Data Access Object)
* **`AttendanceDao.java`**:
  1. `getAttendanceSheet(int classId, LocalDate date)`: Mengambil daftar absensi untuk kelas dan tanggal tertentu.
     * Jika data tanggal tersebut **sudah ada**: mengambil data dari tabel `attendances`.
     * Jika data tanggal tersebut **belum pernah diisi**: mengambil seluruh siswa aktif yang terdaftar di kelas tersebut (`class_enrollments`) dengan status default **`HADIR`** (menghemat waktu entri guru/staf sehingga hanya perlu menandai siswa yang tidak hadir).
  2. `saveBatchAttendance(List<Attendance> attendances, int userId)`: Menyimpan data absensi satu rombel sekaligus dalam 1 transaksi atomik (`PRAGMA foreign_keys = ON; BEGIN TRANSACTION; ... COMMIT;`). Menggunakan teknik SQLite `INSERT INTO attendances (...) VALUES (...) ON CONFLICT(enrollment_id, attendance_date) DO UPDATE SET status=excluded.status, notes=excluded.notes, updated_at=DATETIME('now','localtime'), updated_by=excluded.updated_by`.
  3. `getMonthlyRecapByClass(int classId, int month, int year)`: Mengambil rekapitulasi kehadiran seluruh siswa di suatu kelas dalam satu bulan kalender.
  4. `getStudentAttendanceHistory(int studentId, int academicYearId)`: Riwayat kehadiran individual siswa tertentu sepanjang semester/tahun ajaran aktif.

### 3.3 Lapisan Logika Bisnis (Service Layer)
* **`AttendanceService.java`**:
  1. **Validasi Tanggal**: Mencegah penginputan presensi di tanggal masa depan (*future date validation*).
  2. **Validasi Hak Akses**:
     * Wali Kelas hanya diperkenankan menginput dan mengedit kelas binaannya.
     * Admin dan staf kesiswaan memiliki akses penuh ke seluruh rombel kelas.
  3. **Deteksi Ketidakhadiran Berulang**:
     * Mendeteksi siswa dengan akumulasi Alpa >= 3 kali dalam satu semester atau 3 hari berturut-turut untuk menghasilkan indikator peringatan dini (*early warning flag*) bagi Guru BK dan Wali Kelas.

### 3.4 Lapisan Antarmuka Pengguna Desktop (FlatLaf Swing UI)
* **`AttendancePanel.java`** (Diintegrasikan ke Sidebar navigasi `MainLayoutFrame`):
  1. **Header & Filter Toolbar**:
     * Dropdown pemilih Kelas (X TKJ, XI TBSM, dll).
     * Pemilih Tanggal (*Date Picker* yang mudah, default hari ini).
     * Tombol "Tampilkan Lembar Absensi" (*Load Sheet*).
     * Tombol Pintasan Cepat: **"Setel Semua Hadir"** (*Mark All Present*) untuk mempercepat alur kerja pengajar.
  2. **Tabel Lembar Presensi Interaktif**:
     * Kolom: `No`, `NIS`, `Nama Siswa`, `L/P`, `Status Kehadiran (Hadir / Sakit / Izin / Alpa)`, `Keterangan / Catatan`.
     * Kolom status menggunakan selector interaktif yang jelas dan responsif dengan indikator warna (Hijau: Hadir, Biru: Izin, Kuning: Sakit, Merah: Alpa).
  3. **Footer Toolbar**:
     * Ringkasan cepat kehadiran kelas hari itu: `Hadir: 32 | Sakit: 1 | Izin: 1 | Alpa: 0 (Total: 34 Siswa)`.
     * Tombol Aksi: **"Simpan Presensi Kelas"** dengan umpan balik visual instan.
  4. **Tab / Sub-View Rekapitulasi Kehadiran**:
     * Tampilan tabel rekap bulanan dengan total H/S/I/A dan persentase kehadiran per siswa, mempermudah wali kelas saat evaluasi bulanan.

---

## 4. Kriteria Keberhasilan & Pengujian (*Acceptance Criteria*)

1. **Efisiensi Input Batch**: Guru/staf dapat membuka lembar absensi kelas, mengubah status beberapa siswa yang berhalangan, dan menyimpan seluruh kelas (30-40 siswa) dalam satu kali klik tanpa *lag*.
2. **Koreksi Data Aman**: Pengubahan status absensi tanggal kemarin atau minggu lalu tersimpan dengan benar tanpa menciptakan duplikasi baris data.
3. **Pemberitahuan Akurat**: Jika siswa terakumulasi alpa 3 kali atau lebih, sistem menandai siswa tersebut dengan label peringatan.
4. **Pengujian Otomatis (*Unit Tests*)**:
   * Pengujian `AttendanceDaoTest` dan `AttendanceServiceTest` mencakup validasi batch insert, update, dan rekapitulasi bulanan dengan status **BUILD SUCCESS** pada Maven.
5. **Estetika FlatLaf**: Desain antarmuka mematuhi design system `UiTheme.java` (warna, radius sudut, tipografi Plus Jakarta Sans, dan ikon modern).

---

## 5. Rencana Langkah Konstruksi Kode

Setelah dokumen spesifikasi ini disetujui:
1. **Langkah 1**: Pembuatan Model POJO & Enum (`AttendanceStatus.java`, `Attendance.java`, `AttendanceSummaryDto.java`).
2. **Langkah 2**: Pembuatan `AttendanceDao.java` dengan query batch SQLite aman dan transaksi atomik.
3. **Langkah 3**: Pembuatan `AttendanceService.java` dengan aturan bisnis validasi tanggal dan rekap.
4. **Langkah 4**: Pembuatan Unit Test (`AttendanceServiceTest.java`) dan verifikasi `mvn test`.
5. **Langkah 5**: Pembuatan komponen GUI `AttendancePanel.java` dan registrasi ke Sidebar `MainLayoutFrame.java`.
6. **Langkah 6**: Pengujian integrasi GUI end-to-end, kompilasi Maven, dan pembuatan executable Fat JAR terbaru.
