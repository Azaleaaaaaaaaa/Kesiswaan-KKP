# Laporan Implementasi Perbaikan Aman Hasil Code Review

- **Referensi Audit & Perancangan**:
  - `docs/43-code-review-and-quality-audit.md`
  - `docs/44-perancangan-perbaikan-aman-code-review.md`
- **Status Build & Pengujian**: `mvn clean package` — **BUILD SUCCESS** (**66/66 tests PASS**, `0 Failures, 0 Errors, 0 Skipped`)
- **Artefak Rilis**: `target/kesiswaan-app-1.0.0.jar`

---

## Ringkasan Perubahan yang Diterapkan

1. **#1 Isolasi Database Unit Test + Perbaikan Bug Inisialisasi Database Baru (*First-Run Seeding*)**
   - `pom.xml`: Menambahkan `maven-surefire-plugin` dengan `-Dkesiswaan.db.path=${project.build.directory}/test-db/kesiswaan-test.db`.
   - `DatabaseConfig.java`: Menambahkan dukungan system property `kesiswaan.db.path` pada `getDatabaseFile()`. Selain itu, memindahkan blok migrasi/seeder idempoten (`kepsek`, `sample_data.sql`, kategori aspirasi guru) keluar dari cabang `else` agar **database baru pada PC lain langsung terinisialisasi lengkap pada peluncuran pertama**.
   - `AttendanceServiceTest.java` & `DatabaseConfigTest.java`: Memastikan test mandiri tanpa bergantung pada ID user lokal dan menambahkan verifikasi isolasi database test.

2. **#2 Penutupan Celah Otorisasi RBAC (*Fail-Closed*)**
   - `UserService.java`: Menambahkan `ensureAdminAccess()` berbasis `AppSession.getCurrentUser()` pada `createUser`, `resetPassword`, `toggleStatus`, `updateRole`, dan `deleteUser`.
   - `ReportService.java`: Mengubah `authorizeDisciplineAccess()` agar menolak akses (`SecurityException`) ketika `user == null`.
   - `UserServiceTest.java`, `FeedbackAndReportTest.java`, `ReportRoleAccessTest.java`: Menyesuaikan sesi admin dan menambahkan `testNonAdminOrUnauthenticatedUserRejected()`.

3. **#3 Portabilitas Path Bukti Foto Pelanggaran**
   - `DatabaseConfig.java`: Menambahkan `getUploadsDirectory(String subFolder)` dan `resolveStoredFile(String storedPath)` berbasis `getApplicationDirectory()`.
   - `ViolationEntryDialog.java` & `PhotoViewerDialog.java`: Menggunakan helper portabel tersebut untuk menyimpan (`uploads/violations/<nama_file>`) dan membaca bukti foto.

4. **#5a Eliminasi N+1 Query Preview Import Excel**
   - `DataImportService.java`: Memuat seluruh siswa eksisting sekali (`studentDao.search(null, null, null)`) ke `Map<String, Student>` berindeks NIS sebelum loop validasi baris Excel.

5. **#7 `ServicesResourceTransformer` pada Fat JAR**
   - `pom.xml`: Menambahkan `ServicesResourceTransformer` di `maven-shade-plugin`; seluruh warning tumpang tindih `META-INF/services/org.apache.poi.*` telah hilang.

6. **#8 `PreparedStatement` & Transaksi Atomik Pencatatan Pelanggaran**
   - `DatabaseConfig.java`: Mengubah `isTableExists()` menggunakan `PreparedStatement`.
   - `ViolationDao.java`, `SanctionActionDao.java`, `DisciplineService.java`: Membungkus `insertViolation` + `insertSanction` dalam satu transaksi JDBC (`autoCommit = false`, `commit`/`rollback`).
