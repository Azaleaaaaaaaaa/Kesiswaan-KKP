# Perancangan Perbaikan Aman Hasil Code Review

- **Referensi Audit**: `docs/43-code-review-and-quality-audit.md`
- **Cakupan Paket Aman**: Temuan **#1, #2, #3, #5a, #7, dan #8**
- **Ditunda (Di Luar Tahap Ini)**: Temuan **#4** (migrasi SQL mentah ke DAO) dan **#6** (dekomposisi 4 panel UI besar) untuk mencegah risiko regresi pada UI yang sudah stabil.

---

## Rincian Rancangan Perubahan per Temuan

### 1. Isolasi Database Khusus Unit Test (Temuan #1 — Critical)
- **File Target**:
  - `pom.xml` (konfigurasi `maven-surefire-plugin`)
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/config/DatabaseConfig.java`
- **Rancangan**:
  1. Pada `DatabaseConfig.getDatabaseFile()`, cek terlebih dahulu system property `kesiswaan.db.path` (`System.getProperty("kesiswaan.db.path")`). Jika diisi dan tidak kosong, gunakan path tersebut dan pastikan direktori induknya terbuat otomatis. Jika kosong (mode aplikasi normal), tetap gunakan `<appDir>/database/kesiswaan.db`.
  2. Tambahkan `maven-surefire-plugin` di `pom.xml` dengan `systemPropertyVariables`:
     ```xml
     <kesiswaan.db.path>${project.build.directory}/test-db/kesiswaan-test.db</kesiswaan.db.path>
     ```
  3. **Dampak ke Aplikasi Normal**: **Nol** — saat aplikasi dijalankan dari IDE atau `.jar`, properti tersebut tidak disetel sehingga tetap memakai `database/kesiswaan.db`. Saat `mvn test` dijalankan, database lokal `database/kesiswaan.db` tidak lagi termodifikasi.

### 2. Penutupan Celah Otorisasi RBAC di Layer Service (Temuan #2 — Critical)
- **File Target**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/UserService.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/ReportService.java`
  - Pemanggil terkait: `UserPanel.java`, `UserFormDialog.java`, `UserResetPasswordDialog.java`, `UserChangeRoleDialog.java`, `TeacherFormDialog.java`
  - Unit Test terkait: `UserServiceTest.java`, `FeedbackAndReportTest.java`, `ReportRoleAccessTest.java`
- **Rancangan**:
  1. Di `UserService`, tambahkan validasi `ensureAdminAccess(User currentUser)` (menolak jika `currentUser == null` atau `currentUser.getRole() != Role.ADMIN` dengan `SecurityException`) melalui overload yang menerima `User currentUser` atau dengan memeriksa `AppSession.getCurrentUser()` pada method eksisting agar tidak mematahkan kompatibilitas pemanggil UI.
     - *Pendekatan paling aman*: Tambahkan parameter/cek `ensureAdminAccess(User actor)` pada overload eksplisit dan pada method eksisting gunakan `AppSession.getCurrentUser()` sebagai fallback *fail-closed* (jika sesi kosong atau bukan `ADMIN`, lempar `SecurityException`). Pada unit test (`UserServiceTest`, `FeedbackAndReportTest`, `ReportRoleAccessTest`), set sesi admin aktif atau kirim `adminUser`.
  2. Di `ReportService.authorizeDisciplineAccess(User user, Integer requestedClassId)`, ubah perilaku `user == null` dari *fail-open* menjadi *fail-closed* (`throw new SecurityException("Pengguna tidak terautentikasi.")`), dan perbarui 2 panggilan lama di `FeedbackAndReportTest.java` agar meneruskan `adminUser`.

### 3. Portabilitas Path Foto Bukti Pelanggaran (Temuan #3 — Required)
- **File Target**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/config/DatabaseConfig.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/ViolationEntryDialog.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/PhotoViewerDialog.java`
- **Rancangan**:
  1. Tambahkan helper `DatabaseConfig.getUploadsDirectory(String subFolder)` berbasis `getApplicationDirectory()` dan `DatabaseConfig.resolveStoredFile(String storedPath)` yang mendukung baik path relatif (`uploads/violations/...`) terhadap direktori aplikasi maupun fallback path lama (kompatibel mundur dengan foto yang sudah pernah tersimpan).
  2. Di `ViolationEntryDialog`, simpan foto ke `DatabaseConfig.getUploadsDirectory("violations")` dan simpan path relatif terstandarisasi (`uploads/violations/<nama_file>`) ke database.
  3. Di `PhotoViewerDialog`, gunakan `DatabaseConfig.resolveStoredFile(photoPath)` saat memuat gambar.

### 4. Eliminasi N+1 Query pada Preview Import Excel Siswa (Temuan #5a — Required)
- **File Target**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DataImportService.java`
- **Rancangan**:
  1. Di `previewStudentImport()`, muat daftar siswa eksisting sekali sebelum loop baris Excel (`studentDao.findAll()`) ke dalam `Map<String, Student>` berindeks NIS.
  2. Ubah `validateStudentRow()` agar mengecek duplikasi NIS menggunakan `existingByNisMap.get(row.getNis())` di memori (O(1)), bukan membuka koneksi SQLite baru di setiap baris.

### 5. `ServicesResourceTransformer` pada `maven-shade-plugin` (Temuan #7 — Optional)
- **File Target**:
  - `pom.xml`
- **Rancangan**:
  1. Tambahkan `<transformer implementation="org.apache.maven.plugins.shade.resource.ServicesResourceTransformer"/>` di dalam `<transformers>` pada `maven-shade-plugin` agar seluruh file `META-INF/services/*` (khususnya SPI Apache POI `WorkbookProvider`) tergabung sempurna saat packaging Fat JAR.

### 6. `PreparedStatement` di `isTableExists()` & Transaksi Atomik Pencatatan Pelanggaran (Temuan #8 — Nit)
- **File Target**:
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/config/DatabaseConfig.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/ViolationDao.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/SanctionActionDao.java`
  - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DisciplineService.java`
- **Rancangan**:
  1. Ubah `DatabaseConfig.isTableExists(Connection conn, String tableName)` menggunakan `PreparedStatement` dengan placeholder `?`.
  2. Tambahkan overload `insertViolation(Connection conn, Violation v)` di `ViolationDao` dan `insertSanction(Connection conn, SanctionAction sa)` di `SanctionActionDao`, lalu bungkus keduanya dalam 1 transaksi `conn.setAutoCommit(false)` + `commit()`/`rollback()` di `DisciplineService.recordViolation()`.

---

## Rencana Verifikasi Setelah Implementasi

1. Jalankan `mvn test` — pastikan **seluruh unit test lulus (64+ tests, 0 failures)** dan berjalan di `target/test-db/kesiswaan-test.db` tanpa memodifikasi `database/kesiswaan.db`.
2. Tambah unit test verifikasi untuk:
   - Penolakan RBAC (`SecurityException`) jika non-admin / `null` memanggil operasi mutasi `UserService` atau `ReportService`.
   - Resolusi path foto portabel di `DatabaseConfig.resolveStoredFile()`.
3. Jalankan `mvn clean package -DskipTests` — pastikan Fat JAR [target/kesiswaan-app-1.0.0.jar](file:///G:/Kuliahan/KKP/target/kesiswaan-app-1.0.0.jar) ter-build bersih tanpa warning tumpang tindih `META-INF/services/org.apache.poi.*`.
