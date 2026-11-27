# Dokumentasi Implementasi Kebijakan Hak Akses & Adaptasi UI Laporan Kedisiplinan (LAP-04)

**Tanggal:** 28 Oktober 2026  
**Dokumen:** `docs/33-implementasi-kebijakan-hak-akses-laporan-kedisiplinan.md`  
**Status:** Selesai Diimplementasikan & Lolos Seluruh Pengujian Unit (Build Success)  
**Referensi:** `docs/32-analisis-kebijakan-hak-akses-laporan-kedisiplinan.md`  
**Opsi Terpilih:** **Opsi 3 (Hibrida: Admin, BK, Kepsek, & Wali Kelas Scoped)** + **Pendekatan UI-A (Kartu Akses Terbatas / Lock State)**

---

## 1. Ringkasan Eksekutif

Implementasi ini menyelesaikan celah otorisasi (*authorization bypass / data leakage flaw*) pada menu **Pusat Laporan (`ReportPanel`)**, di mana sebelumnya seluruh pengguna staf pengajar dapat mengekspor dan melihat seluruh rekapitulasi pelanggaran dan saldo poin siswa se-sekolah melalui Kartu Laporan No. 3.

Sesuai arahan dan persetujuan, arsitektur yang diimplementasikan adalah:
1. **Opsi 3 (Kebijakan Akses Hibrida):**
   - **`ADMIN`**, **`GURU_BK`**, dan **`KEPALA_SEKOLAH`**: Akses penuh ke seluruh data sekolah (semua rombel kelas, tingkat keparahan, dan ambang sanksi).
   - **`WALI_KELAS`**: Diberi akses ke Kartu #3, dengan pembatasan ketat di mana pilihan rombel kelas **terkunci otomatis (*disabled / read-only*)** ke kelas binaannya (`homeroomClass`). Opsi *"Semua Rombel"* ditiadakan untuk Wali Kelas.
   - **`GURU` (Pengajar Biasa)** dan **`GURU_PIKET`**: Hak ekspor dinonaktifkan.
2. **Pendekatan UI-A (Kartu Placeholder Akses Terbatas):**
   - Grid 2x2 pada Pusat Laporan tetap terisi simetris dan rapi.
   - Untuk Guru dan Guru Piket, slot Kartu #3 diisi **Kartu Akses Terbatas (Lock Card)** berpenampilan elegan dengan ikon gembok, badge status otorisasi, pesan edukatif konfidensialitas sekolah, dan tombol aksi berstatus terkunci.

---

## 2. Rincian Modifikasi Kode Program

### 2.1 Lapisan Layanan Pelaporan (`ReportService.java`)
- Menambahkan metode validasi otorisasi pertahanan mendalam (*defense-in-depth*): `authorizeDisciplineAccess(User user, Integer requestedClassId)`.
- Mengamankan pemanggilan `getViolationReport(User user, ...)` dan `getDisciplineSummaryReport(User user, ...)`:
  - Jika peran adalah `ADMIN`, `GURU_BK`, atau `KEPALA_SEKOLAH`: Mengizinkan `classId` spesifik maupun `null` (seluruh sekolah).
  - Jika peran adalah `WALI_KELAS`: Memvalidasi bahwa kelas yang diminta harus sesuai dengan rombel binaannya. Jika meminta kelas lain atau `null`, query ditolak dengan `SecurityException`.
  - Jika peran adalah `GURU`, `GURU_PIKET`, atau `SISWA`: Langsung melempar `SecurityException`.
- Tetap menyediakan *overload methods* lama untuk backward-compatibility.

### 2.2 Lapisan Antarmuka Pelaporan (`ReportPanel.java`)
- Menambahkan field `currentUser` dan `homeroomClass`.
- Menambahkan konstruktor `ReportPanel(User currentUser)` dan mempertahankan `ReportPanel()` (`this(null)`).
- Menambahkan metode evaluasi peran:
  - `canAccessFullDisciplineReport()`
  - `canAccessHomeroomDisciplineReport()`
  - `canViewDisciplineReportCard()`
- Pada `initComponents()`:
  - Jika `canViewDisciplineReportCard()` bernilai `true`, merender `createDisciplineReportCard()`.
  - Jika bernilai `false` (Guru / Piket), merender `createRestrictedDisciplineCard()`.
- Pada `createRestrictedDisciplineCard()`:
  - Komponen kartu berbasis `RoundedPanel` dengan ikon `lock`.
  - Badge peringatan: `AKSES TERBATAS: KHUSUS PIMPINAN, BK & WALI KELAS`.
  - Pesan edukasi bahwa rekapitulasi poin sanksi siswa bersifat konfidensial sekolah dan petunjuk alur koordinasi dengan Tim BK.
  - Tombol aksi: `Otorisasi Terbatas (Terkunci)` dengan ikon gembok dan status non-aktif (`setEnabled(false)`).
- Pada `refreshData()` dan `exportDiscipline()`:
  - Untuk Wali Kelas, dropdown `cbDiscClass` otomatis memilih kelas binaan dan dinonaktifkan (`setEnabled(false)`).
  - Ringkasan header PDF/Excel otomatis berlabel: `Kelas: [Nama Kelas] (Kelas Binaan)`.

### 2.3 Integrasi Frame Utama (`MainLayoutFrame.java`)
- Memperbarui inisialisasi modul pelaporan:
  ```java
  reportPanel = new ReportPanel(currentUser);
  ```

---

## 3. Hasil Pengujian Unit (*Automated Unit Testing*)

Pengujian dilakukan melalui suite baru `ReportRoleAccessTest.java` beserta seluruh suite pengujian modul kesiswaan yang sudah ada:

| Kelas Uji | Kasus Pengujian | Status |
| :--- | :--- | :--- |
| `ReportRoleAccessTest` | `testAdminBkAndKepsekHaveFullAccess` (Akses Penuh Seluruh Kelas) | **PASSED** |
| `ReportRoleAccessTest` | `testGuruAndPiketAreDeniedFromDisciplineReports` (Penolakan Guru & Piket) | **PASSED** |
| `ReportRoleAccessTest` | `testWaliKelasScopedAccessAndDenialOnOtherClass` (Penguncian Rombel Binaan) | **PASSED** |
| `ReportRoleAccessTest` | `testReportPanelRolePermissionsAndUiLockCard` (Verifikasi Komponen Kartu Lock UI-A) | **PASSED** |
| *Suite Pengujian Lainnya* | Attendance (4), Dashboard (5), DbConfig (1), Import (4), Discipline (11), Feedback & Report (8), Kepala Sekolah (5), Master Data (4), Security (1), Table Sort (4), User (2) | **PASSED (ALL)** |

**Total Pengujian:** 53 unit tests  
**Hasil Eksekusi:** `Tests run: 53, Failures: 0, Errors: 0, Skipped: 0`  
**Status Build:** `BUILD SUCCESS` (0 compiler warnings/errors).

---

## 4. Matriks Akses Peran Pasca Implementasi

| Modul / Fitur Pelaporan | Admin | Guru BK | Kepala Sekolah | Wali Kelas | Guru Pengajar | Guru Piket |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Kartu 1: Master Data Siswa** | Bebas | Bebas | Bebas | Bebas | Bebas | Bebas |
| **Kartu 2: Rekapitulasi Presensi** | Bebas | Bebas | Bebas | Bebas | Bebas | Bebas |
| **Kartu 3: Kedisiplinan & Poin** | **Bebas (Semua Kelas)** | **Bebas (Semua Kelas)** | **Bebas (Semua Kelas)** | **Terkunci Khusus Kelas Binaan** | 🔒 **Kartu Akses Terbatas (Lock)** | 🔒 **Kartu Akses Terbatas (Lock)** |
| **Kartu 4: Statistik BK** | Bebas | Bebas | Bebas | Bebas | Bebas | Bebas |
