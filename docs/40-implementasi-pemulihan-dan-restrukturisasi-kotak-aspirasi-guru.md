# Dokumentasi Implementasi Pemulihan dan Restrukturisasi Kotak Aspirasi Guru (Opsi A)

## 1. Ringkasan Eksekutif

Sesuai persetujuan pengguna untuk melanjutkan implementasi **Opsi A (Sistem Dual-Tab Terpisah)**, telah diselesaikan pemulihan hak akses menu **Kotak Aspirasi** pada bilah sisi (*sidebar*) untuk peran **Wali Kelas**, **Guru Pengajar**, dan **Guru Piket**, serta restrukturisasi menyeluruh pada skema basis data, lapisan logika bisnis (*service layer*), dan antarmuka pengguna (*UI layer*).

Dengan implementasi ini:
1. **Wali Kelas (`WALI_KELAS`)** memiliki sistem dua tab (*Dual-Tab*):
   - **Tab 1 ("Kotak Masuk Siswa Rombel Binaan"):** Menampung aspirasi siswa dari kelas binaannya dengan wewenang memberikan tanggapan resmi dan menandai selesai.
   - **Tab 2 ("Aspirasi Saya ke Sekolah"):** Menampung aspirasi/usulan kedinasan pribadi yang diajukan oleh wali kelas kepada manajemen sekolah.
2. **Guru BK (`GURU_BK`)** memiliki sistem dua tab:
   - **Tab 1 ("Kotak Masuk Konseling Siswa"):** Menampung aspirasi bimbingan/konseling siswa dengan wewenang tanggapan resmi dan penyelesaian.
   - **Tab 2 ("Aspirasi Saya ke Sekolah"):** Menampung aspirasi kedinasan pribadi guru BK.
3. **Guru Pengajar (`GURU`) & Guru Piket (`GURU_PIKET`)** memiliki antarmuka personal satu tabel (*Single-Table View*):
   - Hanya menampilkan daftar aspirasi yang diajukan oleh akun pembuatnya sendiri (*isolated inbox*).
   - Dilengkapi tombol `[ + Buat Aspirasi Guru ]` dan `[ Buka Detail & Balasan ]`.
   - **Hak Akses Dibatasi Ketat:** Tidak memiliki wewenang untuk membuka, membaca, menanggapi, atau menyelesaikan aspirasi milik siswa maupun guru lain. Dialog detail berjalan dalam *Read-Only Mode*.
4. **Administrator (`ADMIN`) & Kepala Sekolah (`KEPALA_SEKOLAH`)** memiliki sistem dua tab:
   - **Tab 1 ("Aspirasi Peserta Didik"):** Menampilkan seluruh aspirasi siswa sekolah.
   - **Tab 2 ("Aspirasi Guru & Staf"):** Menampilkan seluruh aspirasi dan usulan dari dewan guru/staf beserta NIP dan peran pengirim.
   - Admin memiliki wewenang penuh memberikan balasan resmi sekolah dan penyelesaian, sedangkan Kepala Sekolah memiliki akses supervisi dan pemantauan eksekutif (*read-only*).

---

## 2. Rincian Perubahan Skema Basis Data

### 2.1. Skema Tabel `feedbacks` (`src/main/resources/database/schema.sql`)
Kolom `student_id` kini bersifat *nullable*, serta ditambahkan kolom `sender_user_id` dan `sender_role`:
```sql
CREATE TABLE IF NOT EXISTS feedbacks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER,
    sender_user_id INTEGER,
    sender_role TEXT NOT NULL DEFAULT 'SISWA',
    category_id INTEGER NOT NULL,
    subject TEXT NOT NULL,
    content TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'DIBACA', 'DIPROSES', 'SELESAI')),
    is_hidden INTEGER NOT NULL DEFAULT 0 CHECK (is_hidden IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES feedback_categories(id) ON DELETE RESTRICT
);
```

### 2.2. Migrasi Otomatis Runtime (`DatabaseConfig.java`)
Ditambahkan blok deteksi otomatis pada `DatabaseConfig.ensureDatabaseInitialized()`:
- Mendeteksi ketiadaan `sender_user_id`, `sender_role`, atau status *nullable* pada `student_id`.
- Melakukan migrasi data lama secara aman menggunakan tabel sementara (`feedbacks_temp`).
- Menyuntikkan 4 master kategori aspirasi khusus guru/staf (`Fasilitas & Sarana Prasarana Sekolah`, `Kurikulum & Proses Pembelajaran`, `Tata Tertib & Operasional Piket`, `Usulan Kesejahteraan & Tata Kelola Guru`).

---

## 3. Penyesuaian Lapisan Model & Data Access Object (DAO)

1. **`Feedback.java`:**
   - Menambahkan atribut: `senderUserId` (Integer), `senderRole` (String), `senderDisplayName` (String), `senderIdentityNumber` (String).
   - Menambahkan metode pembantu `isStudentSender()` untuk membedakan aspirasi siswa dan guru secara dinamis.
2. **`FeedbackDao.java`:**
   - Memperbarui `BASE_SELECT` dengan *LEFT JOIN* ke tabel `users` dan `teachers` untuk otomatis memuat identitas pengirim (Nama, NIP/NIS, Kelas/Peran).
   - Menambahkan metode `findFeedbacks(...)` dengan filter fleksibel berdasarkan `senderType` (`SISWA`/`TEACHER`), `senderUserId`, `homeroomClassId`, dan `defaultTargetRole`.
   - Menambahkan `findBySenderUserId(int senderUserId)` untuk mengambil kotak keluar pribadi guru.
   - Menambahkan `countUnreadBySenderType(String senderType)` untuk penghitungan akurat lencana aspirasi baru.

---

## 4. Penyesuaian Lapisan Logika Bisnis (`FeedbackService.java`)

1. **Pemulihan Akses Staf Sekolah:**
   - `ensureStaffAccess(User user)` diperbarui untuk menerima peran: `ADMIN`, `KEPALA_SEKOLAH`, `GURU_BK`, `WALI_KELAS`, `GURU`, dan `GURU_PIKET`.
2. **Metode Baru Pengajuan Aspirasi Guru:**
   - `submitTeacherFeedback(int categoryId, String subject, String content, User currentUser)`:
     - Memvalidasi peran pengguna bukan siswa.
     - Menyimpan record dengan `student_id = null`, `sender_user_id = currentUser.getId()`, dan `sender_role = currentUser.getRole().name()`.
3. **Pemisahan Pengambilan Data Tab 1 & Tab 2:**
   - `getStudentFeedbacksForStaff(...)`: Mengambil aspirasi siswa terfilter untuk Admin, Kepsek, Guru BK, dan Wali Kelas binaan. Menghasilkan list kosong jika diakses oleh Guru/Piket.
   - `getTeacherFeedbacksForStaff(...)`: Mengambil seluruh aspirasi guru untuk Admin & Kepsek, atau aspirasi milik pribadi untuk Guru, Guru Piket, Wali Kelas, dan Guru BK.
   - `getMyFeedbacks(User currentUser)`: Mengambil riwayat aspirasi akun aktif.
4. **Penegakan Hak Akses Tanggapan & Status:**
   - `addOfficialResponse(...)`: Memblokir `GURU` dan `GURU_PIKET` (`SecurityException`). Memblokir `KEPALA_SEKOLAH` (read-only). Membatasi `WALI_KELAS` agar tidak membalas aspirasi sesama pendidik.
   - `updateStatus(...)`: Memblokir `GURU`, `GURU_PIKET`, dan `KEPALA_SEKOLAH` dari pengubahan status sepihak.
   - `getFeedbackById(...)`: Guru Pengajar dan Guru Piket hanya dapat membuka aspirasi miliknya sendiri. Akses ke aspirasi orang lain melempar `SecurityException`.

---

## 5. Pembaruan Antarmuka Pengguna (UI Layer)

1. **Sidebar Navigation (`MainLayoutFrame.java`):**
   - Mengaktifkan tombol `createNavButton("FEEDBACK", "Kotak Aspirasi", "support_agent")` untuk seluruh staf pendidik (`ADMIN`, `KEPALA_SEKOLAH`, `GURU_BK`, `WALI_KELAS`, `GURU`, `GURU_PIKET`).
   - Membuka navigasi `case "FEEDBACK"` tanpa batasan hak akses yang menghalangi guru.
2. **Komponen Formulir Aspirasi Guru (`TeacherFeedbackSubmissionDialog.java`):**
   - Menampilkan identitas pendidik (Nama, NIP, Peran) secara *read-only*.
   - Menyediakan pilihan kategori usulan fasilitas, kurikulum, ketertiban piket, atau tata kelola.
   - Field Subjek Usulan dan Uraian Lengkap Usulan dengan validasi wajib diisi.
3. **Dialog Detail & Tanggapan (`FeedbackDetailDialog.java`):**
   - Mendeteksi pengirim siswa vs pendidik secara cerdas (menampilkan NIS & Kelas untuk siswa, atau NIP & Peran untuk guru).
   - Membuka form balasan hanya bagi staf yang berwenang menindaklanjuti.
   - Menjalankan *Read-Only Mode* bagi pengirim yang sedang melihat usulan miliknya sendiri, Guru Pengajar, Guru Piket, dan Kepala Sekolah.
4. **Panel Utama Kotak Aspirasi (`FeedbackPanel.java`):**
   - Mengimplementasikan **Opsi A** dengan `JTabbedPane`:
     - Wali Kelas: Tab *"Kotak Masuk Siswa Rombel Binaan"* & Tab *"Aspirasi Saya ke Sekolah"*.
     - Guru BK: Tab *"Kotak Masuk Konseling Siswa"* & Tab *"Aspirasi Saya ke Sekolah"*.
     - Admin & Kepsek: Tab *"Aspirasi Peserta Didik"* & Tab *"Aspirasi Guru & Staf"*.
     - Guru Pengajar & Guru Piket: Tabel personal langsung *"Aspirasi Saya ke Sekolah"*.
   - Filter pencarian, kategori, status, dan tanggal terpasang di masing-masing tab secara independen.

---

## 6. Hasil Pengujian & Verifikasi

### 6.1. Unit Test Baru (`TeacherFeedbackRestructureTest.java`)
Ditambahkan 5 skenario pengujian unit otomatis:
1. `testTeacherFeedbackSubmissionSuccess`: Verifikasi pengiriman aspirasi guru tanpa `student_id` tersimpan dengan `sender_user_id` dan `sender_role` yang valid.
2. `testGuruPengajarAndPiketCannotReplyOrChangeStatus`: Verifikasi penolakan *SecurityException* saat Guru Pengajar/Piket mencoba membalas aspirasi atau mengubah status, serta verifikasi keberhasilan balasan oleh Administrator.
3. `testGuruCannotViewOtherGuruOrStudentFeedbacks`: Verifikasi isolasi privasi ketat di mana Guru Pengajar tidak dapat membuka aspirasi siswa maupun aspirasi rekan guru lain.
4. `testAdminAndKepsekSeeAllAspirations`: Verifikasi visibilitas menyeluruh bagi pimpinan sekolah pada kedua tab.
5. `testUiDialogsAndPanelInstantiation`: Verifikasi inisialisasi antarmuka `FeedbackPanel`, `TeacherFeedbackSubmissionDialog`, dan `FeedbackDetailDialog` bebas galat untuk seluruh profil pengguna.
6. `testMainLayoutFrameFeedbackNavigationForAllStaffRoles`: Verifikasi pemuatan `feedbackPanel` pada `MainLayoutFrame` dan perpindahan navigasi bebas dari nilai `null` untuk seluruh peran staf (`GURU`, `GURU_PIKET`, `WALI_KELAS`, `GURU_BK`, `ADMIN`, `KEPALA_SEKOLAH`).

### 6.2. Catatan Perbaikan Inisialisasi Panel (`MainLayoutFrame.java`)
- **Penyebab Masalah Awal:** Pada konstruktor `MainLayoutFrame.java`, blok registrasi `feedbackPanel` ke `mainContentArea` sebelumnya dibungkus dalam kondisi `if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK || currentUser.getRole() == Role.KEPALA_SEKOLAH)`. Akibatnya, saat login sebagai `GURU`, `WALI_KELAS`, atau `GURU_PIKET`, panel tidak pernah dibuat (`feedbackPanel == null`) dan tidak terdaftar di `CardLayout`, sehingga saat menu diklik tampilannya kosong.
- **Solusi:** Kondisi seleksi peran pada inisialisasi dihapus sehingga `feedbackPanel = new FeedbackPanel(currentUser)` otomatis didaftarkan ke `mainContentArea` untuk seluruh staf non-siswa.

### 6.3. Penyesuaian & Penguncian Kategori Usulan Guru Sesuai Peran
- **Masalah:** Pada formulir pengajuan aspirasi guru sebelumnya, opsi kategori usulan masih menampilkan kategori yang ditargetkan kepada Guru BK (Bimbingan Konseling) dan Wali Kelas (Kedisiplinan Kelas), padahal kedua kategori tersebut dikhususkan untuk pengaduan/konseling peserta didik.
- **Solusi yang Diterapkan:**
  1. **Penguncian Kategori di Service Layer (`FeedbackService.java`):**
     - Disediakan metode `getTeacherCategories()` yang menyaring dan mengecualikan kategori bertarget `GURU_BK` dan `WALI_KELAS`.
     - Disediakan metode `getCategoriesForTeacherRole(Role role)` yang menyortir kategori prioritas sesuai peran aktif:
       - `GURU_PIKET`: Memprioritaskan kategori *"Tata Tertib & Operasional Piket"*.
       - `GURU`: Memprioritaskan kategori *"Kurikulum & Proses Pembelajaran"*.
       - `WALI_KELAS`: Menampilkan kategori kedinasan sekolah (*Sarana Prasarana*, *Kurikulum*, *Tata Tertib*, *Tata Kelola*).
     - Validasi pertahanan di `submitTeacherFeedback(...)` melempar `IllegalArgumentException` apabila terdapat upaya pengiriman aspirasi guru menggunakan kategori khusus siswa.
  2. **Penyesuaian Formulir Pengajuan (`TeacherFeedbackSubmissionDialog.java`):**
     - Dropdown `cbCategory` hanya memuat kategori yang diizinkan untuk peran guru yang sedang aktif.
     - Label rute penanganan otomatis diperbarui dan terkunci: *"Tujuan Penanganan: Administrator & Pimpinan Sekolah (Terkunci Otomatis)"*.
  3. **Penyelarasan Filter Panel (`FeedbackPanel.java`):**
     - Dropdown filter kategori pada tabel aspirasi guru (`cbCategoryTeacher`) diselaraskan hanya menampilkan kategori usulan guru.
  4. **Pengujian Unit Tambahan (`TeacherFeedbackRestructureTest.java`):**
     - Menambahkan unit test `testTeacherCategoriesExcludeBkAndWaliKelas` untuk memverifikasi ketiadaan kategori BK dan Wali Kelas serta urutan prioritas perannya.
     - Menambahkan unit test `testTeacherSubmittingStudentCategoryThrowsException` untuk memverifikasi penolakan submission jika memilih kategori siswa.

### 6.4. Eksekusi Uji Maven & Pemaketan
- **Hasil Unit Test:**
  ```text
  [INFO] Running id.sch.smktanjungpriok2.kesiswaan.TeacherFeedbackRestructureTest
  [INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.789 s
  [INFO] 
  [INFO] Results:
  [INFO] Tests run: 63, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- **Hasil Pemaketan Shaded JAR:**
  ```text
  [INFO] Building jar: G:\Kuliahan\KKP\target\kesiswaan-app-1.0.0.jar
  [INFO] Replacing original artifact with shaded artifact.
  [INFO] BUILD SUCCESS
  ```
Semua 63 pengujian unit berhasil lolos 100% tanpa kegagalan (0 failures, 0 errors).

