# Dokumen Spesifikasi Sprint 4: Modul Kedisiplinan & Bimbingan Konseling (Discipline & Counseling)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Spesifikasi Detail Konstruksi) |
| **Sprint Target** | **Sprint 4: Modul Tata Tertib, Kedisiplinan Poin, Sanksi, & Bimbingan Konseling (BK)** |
| **Dokumen Acuan** | `01-requirements-v1.1.md` (TIB-01 s/d TIB-08, KNS-01 s/d KNS-05), `02-analysis.md` (UC-14 s/d UC-22), `03-design.md`, `04-implementation-plan.md`, `04-implementation-progress.md` |
| **Status Dokumen** | **Menunggu Persetujuan Pengguna untuk Memulai Konstruksi Kode** |

---

## 1. Latar Belakang & Urgensi Sprint 4

Setelah **Sprint 1** (Fondasi & Keamanan), **Sprint 2** (Data Induk Master Siswa/Guru/Kelas), dan **Sprint 3** (Presensi Harian & Rekapitulasi) telah selesai dan lulus uji 100%:
* Sistem kesiswaan telah memiliki data siswa, kelas, guru, dan presensi operasional harian.
* Guru dan staf kini membutuhkan modul penegakan tata tertib sekolah yang transparan, terukur, dan mendidik.

### Urgensi Khusus di SMK Tanjung Priok 2:
1. **Peralihan dari Pencatatan Manual Berbasis Kertas ke Sistem Poin Otomatis**:
   Selama ini pencatatan pelanggaran siswa menggunakan buku kendali manual yang rawan tercecer dan sering kali akumulasi poin baru dihitung saat kenaikan kelas. Dengan sistem poin digital, setiap pelanggaran langsung terakumulasi secara *real-time*.
2. **Peringatan Dini & Tahapan Sanksi Bertingkat**:
   Sistem secara otomatis mengevaluasi saldo poin pelanggaran terhadap ambang batas sanksi (*SP 1*, *SP 2*, dan *SP 3 / Panggilan Orang Tua*). Guru BK dan Wali Kelas langsung mendapatkan sinyal visual jika ada siswa yang mendekati atau melampaui ambang batas.
3. **Penerbitan Surat Resmi Ber-Kop Sekolah Otomatis (Format PDF)**:
   Penerbitan Surat Panggilan Orang Tua dan Surat Peringatan tidak perlu lagi diketik manual di Microsoft Word. Sistem mencetak dokumen PDF resmi ber-kop surat SMK Tanjung Priok 2 lengkap dengan rincian riwayat pelanggaran dan jadwal pemanggilan.
4. **Kerahasiaan Tingkat Tinggi untuk Konseling BK (*Confidentiality*)**:
   Catatan bimbingan konseling memuat masalah pribadi, psikologis, atau keluarga siswa. Berdasarkan SRS v1.1 (`KNS-03`, `NFR-02`), catatan ini **wajib terisolasi secara kriptografis/otoritatif** dan hanya boleh dibuka oleh **Guru BK** dan **Admin Kesiswaan**. Guru umum, wali kelas, dan siswa tidak diperkenankan melihat isi konsultasi konseling.

### 1.1 Kondisi Data Riil Sekolah & Kesiapan Basis Data

Pengguna telah memasukkan sebagian data asli sekolah ke dalam basis data operasional `database/kesiswaan.db` sebagai sampel operasional aktif:
* **Data Tenaga Pendidik / Guru**: 4 Guru (termasuk Guru BK **Afrita Bachtiar**, serta Wali Kelas/Guru Mapel **Dina Putri Angreani**, **Minarsih Saleh, S.Pd**, dan **Siti Munarsih**).
* **Data Rombongan Belajar / Kelas**: 3 Rombel Fase E Kelas X (`X AKL`, `X MP`, `X ML`).
* **Data Siswa Asli**: Sampel siswa riil terdaftar pada rombel aktif untuk uji coba pencatatan poin pelanggaran, evaluasi sanksi, dan sesi konseling BK.
* **Master Jenis Pelanggaran**: 22 jenis pelanggaran standar telah tersinkronisasi 100% pada tabel `violation_types` dengan klasifikasi baku **Ringan**, **Sedang**, dan **Berat**.

---

## 2. Analisis Skema Basis Data & Aturan Bisnis Relasional

Sprint 4 memanfaatkan 4 tabel utama yang telah tersedia pada `src/main/resources/database/schema.sql`:

```sql
-- 1. Master Jenis Pelanggaran & Poin (violation_types)
CREATE TABLE IF NOT EXISTS violation_types (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    points INTEGER NOT NULL CHECK (points >= 0),
    severity_level TEXT NOT NULL CHECK (severity_level IN ('RINGAN', 'SEDANG', 'BERAT')),
    category TEXT NOT NULL
);

-- 2. Transaksi Pelanggaran Siswa (violations)
CREATE TABLE IF NOT EXISTS violations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    violation_type_id INTEGER NOT NULL,
    reported_by_teacher_id INTEGER,
    academic_year_id INTEGER NOT NULL,
    incident_date TEXT NOT NULL,
    incident_time TEXT NOT NULL,
    evidence_photo_path TEXT,
    description TEXT,
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (violation_type_id) REFERENCES violation_types(id) ON DELETE RESTRICT,
    FOREIGN KEY (reported_by_teacher_id) REFERENCES teachers(id) ON DELETE SET NULL,
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id) ON DELETE RESTRICT
);

-- 3. Tindak Lanjut & Sanksi (sanction_actions)
CREATE TABLE IF NOT EXISTS sanction_actions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    violation_id INTEGER NOT NULL,
    action_type TEXT NOT NULL,
    notes TEXT,
    status TEXT NOT NULL DEFAULT 'PROSES' CHECK (status IN ('PROSES', 'SELESAI')),
    follow_up_date TEXT,
    handled_by_teacher_id INTEGER,
    FOREIGN KEY (violation_id) REFERENCES violations(id) ON DELETE CASCADE,
    FOREIGN KEY (handled_by_teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
);

-- 4. Bimbingan Konseling Khusus Guru BK (counselings)
CREATE TABLE IF NOT EXISTS counselings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    counselor_teacher_id INTEGER NOT NULL,
    session_date TEXT NOT NULL,
    problem_category TEXT NOT NULL,
    discussion_summary TEXT NOT NULL,
    action_plan TEXT,
    status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'PROSES', 'SELESAI')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (counselor_teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT
);
```

### 2.1 Master Jenis Pelanggaran & Kategorisasi Tingkat Keparahan (Severity Levels)

Sesuai instruksi pengguna, daftar pelanggaran dan bobot poin diklasifikasikan secara ketat menjadi 3 tingkatan keparahan:

#### A. Pelanggaran Ringan (Bobot: 5 – 10 Poin | Warna UI: Hijau / Teal `#0D9488`)
Pelanggaran disiplin dan kerapihan harian yang memerlukan pembinaan langsung oleh Guru Piket / Guru Mata Pelajaran / Wali Kelas:
| ID | Nama Jenis Pelanggaran | Poin | Kategori | Tingkat |
| :---: | :--- | :---: | :--- | :---: |
| 1 | Terlambat masuk sekolah / jam pertama (> 15 menit) | **5** | Kedisiplinan Waktu | `RINGAN` |
| 2 | Seragam atau atribut sekolah tidak lengkap (topi, dasi, ikat pinggang, badge) | **5** | Kerapihan | `RINGAN` |
| 3 | Rambut tidak rapi / diwarnai / tidak sesuai ketentuan tata tertib | **5** | Kerapihan | `RINGAN` |
| 4 | Membuang sampah sembarangan di lingkungan sekolah | **5** | Kebersihan | `RINGAN` |
| 5 | Memakai riasan / perhiasan / aksesoris berlebihan | **5** | Kerapihan | `RINGAN` |
| 6 | Meninggalkan kelas / jam pelajaran tanpa izin (bolos mata pelajaran) | **10** | Kedisiplinan | `RINGAN` |
| 7 | Menggunakan handphone saat KBM tanpa instruksi guru | **10** | KBM | `RINGAN` |
| 8 | Tidak mengikuti apel pagi / upacara bendera tanpa izin sah | **10** | Kedisiplinan | `RINGAN` |

#### B. Pelanggaran Sedang (Bobot: 15 – 35 Poin | Warna UI: Oranye / Amber `#D97706`)
Pelanggaran tata tertib dan ketertiban yang berdampak pada proses belajar atau merugikan fasilitas sekolah:
| ID | Nama Jenis Pelanggaran | Poin | Kategori | Tingkat |
| :---: | :--- | :---: | :--- | :---: |
| 9 | Keluar lingkungan sekolah saat jam belajar / istirahat tanpa izin | **15** | Ketertiban | `SEDANG` |
| 10 | Membolos sekolah (tidak hadir tanpa keterangan selama jam sekolah) | **15** | Kedisiplinan | `SEDANG` |
| 11 | Melompat pagar atau jendela sekolah | **20** | Ketertiban | `SEDANG` |
| 12 | Merokok atau membawa rokok konvensional / vape di lingkungan sekolah | **25** | Ketertiban & Kesehatan | `SEDANG` |
| 13 | Bermain kartu / aktivitas yang mengarah ke perjudian di sekolah | **25** | Ketertiban | `SEDANG` |
| 14 | Memantik keributan / membuat onar di lingkungan sekolah | **30** | Ketertiban | `SEDANG` |
| 15 | Merusak fasilitas / sarana dan prasarana sekolah secara sengaja | **35** | Kerusakan Fasilitas | `SEDANG` |

#### C. Pelanggaran Berat (Bobot: 50 – 100 Poin | Warna UI: Merah Solid `#DC2626`)
Pelanggaran norma hukum, etika, dan keselamatan jiwa yang memicu sanksi tegas hingga pemanggilan orang tua atau skorsing:
| ID | Nama Jenis Pelanggaran | Poin | Kategori | Tingkat |
| :---: | :--- | :---: | :--- | :---: |
| 16 | Melakukan perundungan (bullying) verbal, fisik, maupun siber | **50** | Norma & Etika | `BERAT` |
| 17 | Membawa barang terlarang (senjata tajam, miras, petasan berbahaya) | **50** | Keamanan | `BERAT` |
| 18 | Membawa, menyimpan, atau menyebarkan konten pornografi | **50** | Norma & Kesusilaan | `BERAT` |
| 19 | Melakukan pencurian, pemerasan, atau pemalakan di sekolah | **75** | Tindak Pidana | `BERAT` |
| 20 | Terlibat perkelahian / tawuran antar pelajar (dalam/luar sekolah) | **75** | Kekerasan | `BERAT` |
| 21 | Membawa, mengonsumsi, atau mengedarkan narkoba / zat adiktif terlarang | **100** | Kriminalitas Narkoba | `BERAT` |
| 22 | Melakukan tindakan asusila / pelecehan seksual | **100** | Tindak Pidana Kesusilaan | `BERAT` |

### 2.2 Konfigurasi Ambang Batas Poin Sanksi (`system_settings`):
Tabel `system_settings` memuat kunci konfigurasi ambang sanksi bertahap:
* `threshold_sp1_points`: `30` (Surat Peringatan 1 / Pembinaan Terarah Wali Kelas)
* `threshold_sp2_points`: `60` (Surat Peringatan 2 / Teguran Tertulis & Rujukan Guru BK)
* `threshold_sp3_points`: `100` (Surat Peringatan 3 & Pemanggilan Orang Tua ke Sekolah)

---

## 3. Rencana Komponen & Arsitektur Kelas (Scope of Work)

### 3.1 Lapisan Model POJO & DTO (`model`)
1. **`ViolationType.java`**:
   * Properti: `id`, `name`, `points`, `severityLevel` (`SeverityLevel` enum: RINGAN, SEDANG, BERAT), `category`.
2. **`Violation.java`**:
   * Properti: `id`, `studentId`, `studentNis`, `studentName`, `className`, `violationTypeId`, `violationName`, `points`, `severityLevel`, `reportedByTeacherId`, `reporterName`, `academicYearId`, `academicYearName`, `incidentDate`, `incidentTime`, `evidencePhotoPath`, `description`, `createdAt`, `sanctionStatus`.
3. **`SanctionAction.java`**:
   * Properti: `id`, `violationId`, `actionType`, `notes`, `status` (`SanctionStatus` enum: PROSES, SELESAI), `followUpDate`, `handledByTeacherId`, `handlerName`.
4. **`CounselingSession.java`**:
   * Properti: `id`, `studentId`, `studentNis`, `studentName`, `className`, `counselorTeacherId`, `counselorName`, `sessionDate`, `problemCategory`, `discussionSummary`, `actionPlan`, `status` (`CounselingStatus` enum: BARU, PROSES, SELESAI).
5. **`StudentDisciplineSummary.java` (DTO)**:
   * Properti: `studentId`, `nis`, `studentName`, `className`, `totalViolations`, `totalPoints`, `currentSanctionLevel` (AMAN, SP1, SP2, SP3_PANGGILAN_ORTU), `lastIncidentDate`.

### 3.2 Lapisan Akses Data (DAO - Data Access Object)
1. **`ViolationDao.java`**:
   * `findAllTypes()`: Mengambil daftar master jenis pelanggaran.
   * `findTypeById(int id)`: Mengambil 1 jenis pelanggaran.
   * `saveType(ViolationType type)` & `deleteType(int id)`: Kelola master jenis pelanggaran (Admin).
   * `insertViolation(Violation v)`: Mencatat transaksi pelanggaran baru.
   * `findAllViolations(Integer classId, String search, String startDate, String endDate)`: Mengambil data pelanggaran dengan filter kelas, nama siswa, dan rentang tanggal.
   * `findViolationsByStudent(int studentId, int academicYearId)`: Riwayat pelanggaran siswa tertentu.
   * `calculateStudentPoints(int studentId, int academicYearId)`: Menghitung total poin aktif siswa pada tahun ajaran berjalan.
   * `getDisciplineSummaries(Integer classId, int academicYearId)`: Menghitung agregasi saldo poin seluruh siswa per kelas.
   * `getStudentsExceedingThreshold(int minPoints, int academicYearId)`: Daftar siswa yang mencapai ambang batas sanksi untuk dashboard alert.
2. **`SanctionActionDao.java`**:
   * `insertSanction(SanctionAction sa)`: Menambahkan catatan tindakan/sanksi untuk pelanggaran tertentu.
   * `findByViolationId(int violationId)`: Mengambil riwayat tindak lanjut dari suatu pelanggaran.
   * `updateStatus(int sanctionId, String status, String notes)`: Menyelesaikan sanksi.
3. **`CounselingDao.java`**:
   * `insertCounseling(CounselingSession cs)`: Menyimpan sesi konseling privat baru.
   * `updateCounseling(CounselingSession cs)`: Memperbarui ringkasan atau rencana tindak lanjut konseling.
   * `findAllSessions(Integer studentId, String status, String startDate, String endDate)`: Mengambil daftar konseling khusus guru BK.
   * `countActiveCases()`: Menghitung jumlah kasus yang masih dalam status BARU / PROSES untuk metrik kartu dashboard.

### 3.3 Lapisan Logika Bisnis (Service Layer)
1. **`DisciplineService.java`**:
   * `recordViolation(Violation violation, User currentUser)`:
     * Validasi tanggal (tidak boleh tanggal masa depan).
     * Validasi otorisasi: Guru, Wali Kelas, Guru BK, dan Admin berhak mencatat pelanggaran.
     * Simpan pelanggaran, lalu hitung ulang total poin siswa.
     * Evaluasi ambang batas sanksi (SP 1, SP 2, SP 3). Jika melampaui, hasilkan objek respons yang memuat peringatan otomatis.
   * `getStudentTotalPoints(int studentId, int academicYearId)`: Kalkulasi poin bersih.
   * `determineSanctionLevel(int totalPoints)`: Mengembalikan status sanksi (`AMAN`, `PERINGATAN_SP1`, `PERINGATAN_SP2`, `PANGGILAN_ORANG_TUA`).
   * `recordSanctionFollowUp(SanctionAction action, User currentUser)`: Otorisasi Wali Kelas / Guru BK / Admin untuk menyelesaikan sanksi.
2. **`CounselingService.java`**:
   * `recordSession(CounselingSession session, User currentUser)`:
     * Otorisasi ketat: Hanya `GURU_BK` dan `ADMIN` yang diizinkan memanggil fungsi ini. Pengguna dengan peran `GURU` atau `SISWA` akan melempar `SecurityException`.
   * `updateSessionStatus(int sessionId, CounselingStatus status, User currentUser)`: Otorisasi khusus BK.
   * `getCounselingList(...)`: Akses rahasia khusus BK.
3. **`util.PdfLetterGenerator.java`**:
   * Menggunakan pustaka `openpdf` (sudah terdaftar di `pom.xml`).
   * Format Dokumen Fleksibel (Opsi 3):
     * **Template 1: Surat Peringatan & Pernyataan Siswa (SP 1 / SP 2)**:
       * Ditujukan kepada siswa, memuat butir komitmen/perjanjian tertulis, batas pengembalian, dan 4 tanda tangan (Siswa, Orang Tua, Wali Kelas, Guru BK, serta Mengetahui Kepala Sekolah).
     * **Template 2: Surat Panggilan Orang Tua Resmi (SP 1 / SP 2 / SP 3)**:
       * Mengundang orang tua hadir ke Ruang BK untuk audiensi langsung (Hari/Tanggal, Waktu, Tempat, Menemui Guru BK & Wali Kelas), kop resmi, rincian tabel pelanggaran, dan tanda tangan lengkap.

### 3.4 Lapisan Antarmuka Pengguna Desktop (FlatLaf Swing UI)
* Paket: `id.sch.smktanjungpriok2.kesiswaan.ui.discipline`
1. **`DisciplinePanel.java`** (Diintegrasikan ke Sidebar navigasi `MainLayoutFrame` pada tombol `DISCIPLINE`):
   * Menggunakan tab modern bergaya FlatLaf:
     * **Tab 1: "Catatan Pelanggaran Siswa"**:
       * Toolbar atas: Pencarian siswa cepat, filter kelas, tombol **"Catat Pelanggaran Baru"** (`+ Pelanggaran`), tombol **"Tindak Lanjut / Sanksi"**, dan tombol **"Cetak Surat SP / Panggilan (PDF)"**.
       * Tabel utama pelanggaran: No, Tanggal & Jam Kejadian, NIS, Nama Siswa, Kelas, Jenis Pelanggaran, Tingkat (Badge Warna: Hijau=Ringan, Oranye=Sedang, Merah=Berat), Poin, Guru Pelapor, Bukti Foto (Ikon Kamera / Lihat), Status Sanksi.
       * Panel samping/bawah: Riwayat akumulasi poin siswa yang dipilih.
     * **Tab 2: "Monitoring Saldo Poin & Ambang Sanksi"**:
       * Menampilkan daftar seluruh siswa yang memiliki akumulasi poin pelanggaran > 0.
       * Indikator status sanksi visual:
         * *Hijau*: < 30 Poin (Aman / Pembinaan Rutin)
         * *Kuning*: 30 - 59 Poin (SP 1 / Peringatan Wali Kelas)
         * *Oranye*: 60 - 99 Poin (SP 2 / Teguran Keras)
         * *Merah Solid*: >= 100 Poin (SP 3 / Panggilan Orang Tua)
       * Aksi cepat: Tombol langsung buka dialog cetak surat SP / panggilan resmi (PDF).
     * **Tab 3: "Layanan Bimbingan Konseling (BK)"** (Privat Khusus Peran `GURU_BK` dan `ADMIN`):
       * Jika yang login adalah Guru biasa / Siswa: Tab disembunyikan (*hidden*) atau menampilkan pesan akses terbatas.
       * Daftar kasus konseling siswa, filter status (BARU, PROSES, SELESAI).
       * Tombol **"Tambah Sesi Konseling"**.
       * Form rincian kasus: Kategori masalah, ringkasan diskusi, rencana aksi pemulihan siswa, dan pemantauan berkala.
     * **Tab 4: "Master Aturan & Bobot Poin"** (Khusus Peran `ADMIN` dan `GURU_BK`):
       * Tabel master jenis pelanggaran (nama, poin, tingkat keparahan, kategori).
       * Form tambah/edit jenis pelanggaran (`ViolationTypeFormDialog.java`) dan tombol `+ Tambah Aturan Baru`, `Edit Aturan`, dan `Hapus`.
       * Dukungan adaptasi tata tertib dinamis sesuai lingkungan dan karakteristik murid.
2. **Dialog Tambahan**:
   * **`ViolationEntryDialog.java`**: Dialog modal estetik untuk mencatat pelanggaran:
     * Pemilihan siswa (live search autocomplete / filter kelas).
     * Tanggal Kejadian (menggunakan `DatePickerField` kalender interaktif) & Jam Kejadian (spinner format `HH:mm`, default waktu sekarang).
     * Jenis Pelanggaran (combo box otomatis menampilkan kategori, tingkat, dan bobot poin).
     * Guru Pelapor (otomatis mendeteksi akun guru yang sedang login; atau pilihan guru jika login sebagai Admin).
     * Lampiran Foto Bukti (*opsional*): Tombol "Pilih Foto Bukti" (`JFileChooser` filter *.jpg, *.png), thumbnail pratinjau, dan penyimpanan file ke direktori lokal `uploads/violations/`.
     * Keterangan / Kronologi Tambahan (catatan deskriptif kejadian).
   * **`PhotoViewerDialog.java`**: Dialog pop-up ringan untuk melihat bukti foto pelanggaran ukuran penuh saat diklik dari tabel.
   * **`ParentNoticeDialog.java`**: Dialog penentuan jadwal panggilan orang tua (tanggal, waktu, ruang, perihal) sebelum sistem mengekspor dokumen PDF siap cetak.
   * **`CounselingEntryDialog.java`**: Dialog modal pencatatan bimbingan konseling privat Guru BK.

---

## 4. Matriks Hak Akses Peran Pengguna (RBAC Matrix)

| Fitur / Tindakan | ADMIN | GURU_BK | WALI_KELAS | GURU (Piket/Mapel) | SISWA |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Melihat Master Pelanggaran & Poin** | Ya (Penuh) | Ya (Baca) | Ya (Baca) | Ya (Baca) | Ya (Baca) |
| **Mengelola Master Jenis Pelanggaran (CRUD)** | **Ya** | **Ya** | Tidak | Tidak | Tidak |
| **Mencatat Pelanggaran Siswa** | Ya | Ya | Ya | Ya | Tidak |
| **Melihat Riwayat Pelanggaran Semua Siswa** | Ya | Ya | Ya (Kelasnya) | Ya (Baca) | Tidak (Hanya Dirinya) |
| **Melihat Saldo Poin & Peringatan Ambang** | Ya | Ya | Ya (Kelasnya) | Ya | Ya (Hanya Dirinya) |
| **Mencatat Tindak Lanjut Sanksi** | Ya | Ya | Ya | Tidak | Tidak |
| **Mencetak Surat Panggilan Ortu (PDF)** | Ya | Ya | Ya | Tidak | Tidak |
| **Membuka & Mengisi Data Bimbingan Konseling (BK)** | **Ya** | **Ya (Penuh)** | **Tidak (Dibatasi)** | **Tidak (Dilarang)** | **Tidak (Dilarang)** |

---

## 5. Rencana Pengujian Otomatis & Kriteria Penerimaan (*Acceptance Criteria*)

### 5.1 Unit Testing (`DisciplineServiceTest.java` & `CounselingServiceTest.java`)
1. **Pengujian Akumulasi Poin**:
   * Siswa melakukan 2 pelanggaran (misal terlambat 5 poin + merokok 25 poin) $\rightarrow$ sistem menghitung tepat 30 poin.
2. **Pengujian Pemicu Ambang Batas Sanksi**:
   * Poin mencapai 30 $\rightarrow$ status sanksi memicu `PERINGATAN_SP1`.
   * Poin mencapai 60 $\rightarrow$ status sanksi memicu `PERINGATAN_SP2`.
   * Poin mencapai 100 $\rightarrow$ status sanksi memicu `PANGGILAN_ORANG_TUA`.
3. **Pengujian Penolakan Tanggal Masa Depan**:
   * Input tanggal besok $\rightarrow$ melempar `IllegalArgumentException`.
4. **Pengujian Kerahasiaan Konseling (Security RBAC)**:
   * Eksekusi `counselingService.recordSession(...)` dengan user bertipe `GURU` atau `SISWA` $\rightarrow$ wajib melempar `SecurityException`.
   * Eksekusi dengan user `GURU_BK` $\rightarrow$ berhasil tersimpan dan terisolasi.
5. **Pengujian Ekspor PDF Surat Panggilan**:
   * Memastikan `PdfLetterGenerator` menghasilkan file PDF valid dengan kop surat, rincian pelanggaran siswa, dan tanda tangan lengkap tanpa error bytecode.

---

## 6. Integrasi dengan Sprint Sebelumnya

* **Navigasi `MainLayoutFrame`**: Menghubungkan tombol menu `"DISCIPLINE"` pada sidebar ke instansi `DisciplinePanel`, memperbarui status bar dan rekam jejak breadcrumb.
* **Integrasi Dashboard (`DashboardPanel`)**: Menambahkan kartu metrik "Pelanggaran Baru Pekan Ini" dan "Siswa Mendekati Ambang Sanksi", serta tombol pintasan cepat "Catat Pelanggaran" pada halaman utama.

---

## 7. Penyempurnaan & Revisi Sprint 4 (Feedback Hasil Uji Coba)

Berdasarkan hasil pengujian langsung oleh pengguna, dilakukan 4 penyempurnaan fitur:

### 7.1 Otomatisasi Nama Wali Kelas pada Dialog Surat SP & Panggilan
* **Permasalahan**: Pada pop-up cetak surat SP sebelumnya nama wali kelas masih berupa teks placeholder baku (`"Wali Kelas " + className`).
* **Solusi**: 
  * Menambahkan query relasi `findByClassName` pada `ClassRoomDao.java` yang mengambil nama guru dari tabel `teachers` melalui relasi `classes.homeroom_teacher_id = teachers.id`.
  * `ParentNoticeDialog.java` mendeteksi dan mengisi otomatis nama lengkap wali kelas asli dari siswa yang dituju ke dalam input field tanda tangan `tfHomeroomTeacher`.

### 7.2 Filter Rentang Tanggal Pelanggaran (Tab 1)
* **Permasalahan**: Tab 1 (Catatan Pelanggaran Siswa) hanya memiliki filter pencarian teks dan kelas, belum dapat menyaring berdasarkan periode kejadian.
* **Solusi**:
  * Menambahkan kontrol interaktif di toolbar Tab 1: Checkbox aktifasi `Filter Tgl:`, komponen kalender `DatePickerField` tanggal awal, dan `DatePickerField` tanggal akhir.
  * Terhubung langsung dengan query `violationDao.findAllViolations(...)` yang menyaring `v.incident_date BETWEEN startDate AND endDate`.

### 7.3 Pengurutan Data Interaktif pada Header Tabel (Sorting Ascending / Descending)
* **Permasalahan**: Mengklik header kolom pada tabel data belum menyusun baris secara ascending atau descending.
* **Solusi**:
  * Mengaktifkan `table.setAutoCreateRowSorter(true)` pada seluruh tabel (`tableViolations`, `tableMonitoring`, `tableCounseling`, `tableMaster`).
  * Mengonfigurasi `getColumnClass` agar kolom numerik (No, Poin, Saldo Poin, Jumlah Kasus) terurut secara numerik murni (misal: 100 > 60 > 30 > 5), didukung `TableCellRenderer` untuk satuan display.
  * Menerapkan `table.convertRowIndexToModel(viewRow)` pada seluruh aksi baris terpilih (10 fungsi) guna mencegah kekeliruan data saat tabel dalam status terurut (*sorted*).

### 7.4 Penyesuaian Layout Ekspor PDF Pas Tepat 1 Lembar
* **Permasalahan**: Hasil cetak PDF surat SP menghasilkan 2 lembar, di mana lembar kedua hanya berisi tempat tanda tangan.
* **Solusi pada `PdfLetterGenerator.java`**:
  * Mengurangi margin dokumen menjadi `(32, 32, 16, 16) pt`.
  * Menyesuaikan ukuran tipografi dinas (kop 12pt, body 8.5pt, janji siswa 8.0pt) dan merapatkan leading spasi.
  * Menggabungkan struktur tanda tangan menjadi 2 baris terpadu:
    * **Baris 1 (2 Kolom)**: Siswa (Yang Menyatakan) & Orang Tua / Wali Murid.
    * **Baris 2 (3 Kolom Sejajar)**: Wali Kelas, Guru BK, dan Mengetahui Kepala Sekolah.
  * Membatasi rincian tabel pelanggaran maksimal 4 baris (dengan baris ringkasan jika data lebih dari 4) agar seluruh komponen muat presisi dalam **1 lembar halaman A4**.
  * Pengujian otomatis unit test memverifikasi `reader.getNumberOfPages() == 1`.

