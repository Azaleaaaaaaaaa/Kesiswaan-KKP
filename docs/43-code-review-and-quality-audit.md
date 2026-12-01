# Code Review & Quality Audit Report (Five-Axis Review)

- **Tanggal Review**: 28 November 2026
- **Commit Ref**: `330b170` (`Initial commit: Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2`)
- **Cakupan**: Audit menyeluruh proyek (`config`, `dao`, `service`, `ui`, `util`, `pom.xml`, dan `src/test`)
- **Verifikasi Build & Test**: `mvn test` — **64/64 PASS** (`0 Failures, 0 Errors, 0 Skipped`, 13 kelas uji, 12,66 detik)
- **Verdict**: **Request Changes** *(terdapat 2 temuan Critical terkait isolasi database pengujian & celah RBAC di layer service, serta 4 temuan Required sebelum pengembangan skala lanjut)*

---

## Ringkasan Penilaian 5 Sumbu (Five-Axis Scorecard)

| Sumbu | Status | Ringkasan |
|---|---|---|
| **1. Correctness** | Perlu Perbaikan | Seluruh 64 unit test lulus, tetapi test menulis langsung ke `database/kesiswaan.db` (non-terisolasi). Path foto bukti pelanggaran bergantung pada `user.dir` dan pencatatan pelanggaran + sanksi awal belum atomik dalam 1 transaksi. |
| **2. Readability & Simplicity** | Cukup (Ada Utang Struktur) | Penamaan kelas, variabel, dan komentar Javadoc umumnya jelas dan konsisten berbahasa Indonesia. Namun 4 file panel UI melebihi/mendekati batas sehat 1.000 baris (`DisciplinePanel` 1.485 baris, `DashboardPanel` 1.170 baris). |
| **3. Architecture** | Perlu Perbaikan | Pemisahan layer `ui → service → dao` sudah ada, tetapi `DashboardService`, `ReportService`, dan `DataImportService` masih mengakses JDBC SQL mentah langsung; `DashboardService` menelan `SQLException` secara diam-diam. |
| **4. Security** | Perlu Perbaikan | Password sudah menggunakan BCrypt dan mayoritas kueri sudah berparameter (`PreparedStatement`). Namun `UserService` tidak memiliki pengecekan RBAC di layer service dan `ReportService.authorizeDisciplineAccess` bersifat *fail-open* saat `user == null`. |
| **5. Performance** | Perlu Perbaikan | Ditemukan pola **N+1 query** pada `DataImportService.validateStudentRow()` (1 koneksi SQLite per baris Excel) dan `ReportService.getAttendanceRecapReport()` saat `classId == null`. |

---

## Daftar Temuan (Diurutkan Berdasarkan Dampak & Severitas)

### 1. **Critical:** Unit Test Berjalan Langsung di Atas Database Produksi/Lokal (`database/kesiswaan.db`)
- **Sumbu**: Correctness & Reliability
- **Lokasi**: `src/main/java/id/sch/smktanjungpriok2/kesiswaan/config/DatabaseConfig.java` (baris 48–55)
- **Bukti**: Saat `mvn test` dijalankan, `DatabaseConfig.getDatabaseFile()` selalu mengarah ke `G:\Kuliahan\KKP\database\kesiswaan.db`. Setiap eksekusi unit test memodifikasi file database lokal (terdeteksi `M database/kesiswaan.db` di `git status`) dan berisiko mencemari data aplikasi dengan data pengujian.
- **Rekomendasi Struktural**: Tambahkan dukungan *override* lokasi database via system property (misal `-Dkesiswaan.db.path=...`) atau helper test khusus yang mereset flag `initialized`, lalu arahkan seluruh unit test ke database sementara di `target/test-db/` atau `@TempDir`.

### 2. **Critical:** Celah Otorisasi (Missing RBAC & Fail-Open) pada Layer Service
- **Sumbu**: Security
- **Lokasi**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/UserService.java` (baris 40–97)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/ReportService.java` (baris 117–122, 145–147, 155–158)
- **Bukti**:
  1. `UserService.createUser()`, `resetPassword()`, `toggleStatus()`, `updateRole()`, dan `deleteUser()` tidak menerima atau memvalidasi `currentUser` (`Role.ADMIN`). Perlindungan hanya bergantung pada menu UI.
  2. `ReportService.authorizeDisciplineAccess(User user, Integer requestedClassId)` langsung mengembalikan `requestedClassId` jika `user == null` (*fail-open*), dan overload tanpa `User` meneruskan `null` sehingga melewati RBAC.
- **Rekomendasi Struktural**: Terapkan *fail-closed authorization* di layer service: wajibkan `currentUser` dengan `Role.ADMIN` pada mutasi akun di `UserService`, serta tolak akses jika `user == null` pada `ReportService.authorizeDisciplineAccess`.

### 3. **Required:** Path Bukti Foto Pelanggaran Tidak Portabel Antar-PC
- **Sumbu**: Correctness & Architecture
- **Lokasi**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/ViolationEntryDialog.java` (baris 607–618)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/PhotoViewerDialog.java` (baris 62–63)
- **Bukti**: Foto bukti disimpan ke `new File("uploads/violations")` yang relatif terhadap `user.dir`, berbeda dengan database yang sudah menggunakan `DatabaseConfig.getApplicationDirectory()`. Jika `.jar` dijalankan dari shortcut atau direktori kerja berbeda di PC lain, `PhotoViewerDialog` gagal memuat foto.
- **Rekomendasi Struktural**: Bentuk direktori unggahan berbasis `DatabaseConfig.getApplicationDirectory()` melalui helper terpusat, simpan path relatif yang dinormalisasi (`uploads/violations/<nama_file>`), dan selesaikan path tersebut terhadap `getApplicationDirectory()` saat menampilkan foto.

### 4. **Required:** Pelanggaran Batas Layer DAO & Silent `catch (SQLException ignored)`
- **Sumbu**: Architecture & Correctness
- **Lokasi**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DashboardService.java` (baris 97–174, 227–251, 283–320)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/ReportService.java` (baris 184–300)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DataImportService.java` (baris 246–300)
- **Bukti**: Layer `service` mengeksekusi SQL JDBC mentah secara langsung. Di `DashboardService`, terdapat 6 blok `catch (SQLException)` yang menelan error tanpa logging dan mengembalikan nilai `0`, sehingga kerusakan skema atau kegagalan kueri tersamar sebagai data kosong.
- **Rekomendasi Struktural**: Pindahkan kueri agregasi SQL mentah ke DAO terkait (`AttendanceDao`, `ViolationDao`, `CounselingDao`) dan pastikan setiap `SQLException` dicatat via `Logger` atau dipropagasikan secara terkendali.

### 5. **Required:** Pola N+1 Query pada Import Excel & Rekap Presensi Seluruh Sekolah
- **Sumbu**: Performance
- **Lokasi**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DataImportService.java` (baris 138–226)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/ReportService.java` (baris 86–94)
- **Bukti**:
  1. `previewStudentImport()` memanggil `studentDao.findByNis(row.getNis())` di dalam loop setiap baris Excel (membuka 1 koneksi JDBC per baris; 500 baris = 500 kueri/koneksi).
  2. `getAttendanceRecapReport(null, year, month)` melakukan loop semua kelas dan memanggil `getRecapByClass()` satu per satu (N+1 queries), sekaligus melewatkan `getAlpaStatsByClass()` sehingga perhitungan `alpaWarning` tidak konsisten dengan mode filter per kelas.
- **Rekomendasi Struktural**: Muat seluruh NIS eksisting satu kali ke `Map<String, Student>` sebelum loop validasi Excel, serta satukan kueri rekap presensi di `AttendanceDao` agar mendukung `classId == null` dalam satu kueri dengan aturan `alpaWarning` yang konsisten.

### 6. **Required:** Empat File UI Monolitik Melebihi/Mendekati Batas 1.000 Baris
- **Sumbu**: Readability & Architecture
- **Lokasi**:
  - `DisciplinePanel.java` (**1.485 baris**)
  - `DashboardPanel.java` (**1.170 baris**)
  - `FeedbackPanel.java` (**980 baris**)
  - `ReportPanel.java` (**973 baris**)
- **Rekomendasi Struktural**: Dekomposisi panel-panel tersebut sebelum menambah fitur baru — misalnya memisahkan `DashboardPanel` menjadi sub-panel per peran (`AdminDashboardView`, `BkDashboardView`, `TeacherDashboardView`, `PiketDashboardView`) dan memecah `DisciplinePanel` berdasarkan tab.

### 7. **Optional / Consider:** `ServicesResourceTransformer` di `maven-shade-plugin` & Keselarasan SLF4J
- **Sumbu**: Architecture & Build Hygiene
- **Lokasi**: `pom.xml` (baris 113–133)
- **Bukti**: Saat build Fat JAR, `maven-shade-plugin` melaporkan tumpang tindih `META-INF/services/org.apache.poi.ss.usermodel.WorkbookProvider` antara `poi` dan `poi-ooxml`. Selain itu, terdapat warning SLF4J/Log4j2 saat runtime test karena perbedaan versi `slf4j-api` (`1.7.36` vs `2.0.12`).
- **Rekomendasi Struktural**: Tambahkan `<transformer implementation="org.apache.maven.plugins.shade.resource.ServicesResourceTransformer"/>` di konfigurasi `maven-shade-plugin` agar SPI Apache POI (`WorkbookFactory.create`) tetap utuh di dalam Fat JAR.

### 8. **Nit:** String Concatenation Internal di `isTableExists()` & Atomisitas Pencatatan Pelanggaran
- **Sumbu**: Security & Correctness
- **Lokasi**:
  - `DatabaseConfig.java` (baris 322–326): Ganti string concatenation pada `isTableExists` menjadi `PreparedStatement` untuk konsistensi standar keamanan SQL.
  - `DisciplineService.java` (baris 142–153): Bungkus `insertViolation` dan `insertSanction` dalam satu transaksi JDBC agar tidak terbentuk data pelanggaran yatim bila penyisipan sanksi awal gagal.

---

## Review Checklist

- [x] Context dipahami (audit penuh codebase ref `330b170`)
- [x] Test suite dieksekusi (`mvn test`: 64/64 pass)
- [ ] Seluruh temuan **Critical** (2 item) diselesaikan
- [ ] Seluruh temuan **Required** (4 item) diselesaikan atau dijadwalkan dengan justifikasi
- [ ] Re-verifikasi build & test pada database terisolasi
