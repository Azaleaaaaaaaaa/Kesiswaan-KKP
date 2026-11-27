# Dokumen Spesifikasi Sprint 5: Modul Kotak Aspirasi (Feedback) Siswa, Pelaporan Eksekutif (Excel & PDF), dan Portal Siswa

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Spesifikasi Detail Konstruksi) |
| **Sprint Target** | **Sprint 5: Kotak Aspirasi/Feedback Siswa, Pelaporan Eksekutif Terpadu, & Portal Dashboard Siswa** |
| **Dokumen Acuan** | `01-requirements-v1.1.md` (FDB-01 s/d FDB-07, LAP-01 s/d LAP-05, PTL-01 s/d PTL-04), `02-analysis.md` (UC-23 s/d UC-30), `03-design.md`, `04-implementation-plan.md` |
| **Status Dokumen** | **Disetujui & Selesai Diimplementasikan (Terverifikasi Unit Test)** |

---

## 1. Latar Belakang & Urgensi Sprint 5

Setelah keberhasilan implementasi Sprint 1 s/d Sprint 4:
1. **Sprint 1**: Fondasi Keamanan, Autentikasi BCrypt, Role-Based Access Control, dan Kerangka UI Desktop FlatLaf.
2. **Sprint 2**: Manajemen Data Induk Master Siswa, Guru, Wali Kelas, dan Rombongan Belajar Kelas.
3. **Sprint 3**: Modul Presensi Harian, Rekapitulasi Kehadiran, Audit Trail Koreksi, dan Deteksi Ambang Alpa.
4. **Sprint 4**: Modul Tata Tertib, Sistem Poin Kedisiplinan, Ambang Sanksi Bertahap (SP 1, SP 2, SP 3), Ekspor Surat Resmi PDF 1 Lembar, dan Bimbingan Konseling (BK) Privat.

Kini sistem memasuki **Sprint 5**, yang merupakan tahap penyelesaian fitur inti (*core completion*) sebelum tahap hardening akhir (Sprint 6).

### Tiga Kebutuhan Strategis di SMK Tanjung Priok 2:
1. **Saluran Komunikasi Dua Arah Resmi & Terstruktur (Kotak Aspirasi / Feedback Siswa)**:
   * Selama ini masukan, keluhan fasilitas, konsultasi pribadi, atau saran siswa disampaikan secara lisan atau melalui kotak saran fisik yang jarang dipantau.
   * Modul Aspirasi digital memungkinkan siswa menyampaikan aspirasi dengan kategori terarah (Konseling/BK, Kedisiplinan/Kelas, dan Sarana Prasarana Sekolah), serta memperoleh tanggapan resmi tertulis dari pihak sekolah secara transparan dan terekam rapi.
2. **Pusat Pelaporan Eksekutif Terpadu (*Reporting & Export Center*)**:
   * Pihak sekolah (Kepala Sekolah, Wakasek Kesiswaan, Wali Kelas, dan Tim Tata Usaha) membutuhkan rekapitulasi data berkala yang siap diserahkan ke Dinas Pendidikan, Yayasan, maupun bahan evaluasi rapat wali murid.
   * Modul Laporan menyatukan ekspor data ke dalam 2 format standar industri:
     - **Berkas Excel (`.xlsx`)**: Berisi data tabel mentah terstruktur untuk olah data administratif dan arsip digital menggunakan Apache POI.
     - **Berkas PDF Resmi (`.pdf`)**: Berisi laporan formal ber-kop surat resmi SMK Tanjung Priok 2, nomor dokumen, tabel rapi, dan blok pengesahan tanda tangan pejabat sekolah.
3. **Portal Dashboard Siswa Mandiri (*Student Self-Service Portal*)**:
   * Berdasarkan SRS v1.1 (`PTL-01` s/d `PTL-04`), siswa yang login ke aplikasi mendapatkan tampilan personal yang ringkas, transparan, dan bersifat baca-saja (*read-only*):
     - Memantau rekap kehadiran dirinya sendiri (persentase hadir, alpa, sakit, izin).
     - Mengetahui saldo poin pelanggaran dan status sanksi agar siswa terhindar dari pemanggilan orang tua.
     - Mengirim masukan/aspirasi dan memantau status tindak lanjut balasannya.

---

## 2. Ruang Lingkup & Kebutuhan Fungsional Sprint 5

Berdasarkan SRS v1.1 dan Dokumen Analisis Use Case:

### Submodul A: Kotak Aspirasi & Feedback Siswa (`FDB`)
| Kode Kebutuhan | Use Case | Deskripsi Fungsional | Aktor Terlibat |
| --- | --- | --- | --- |
| `FDB-01` | `UC-23` | Siswa mengirim masukan melalui formulir (memilih kategori, subjek aspirasi, dan isi pesan). Tanggal dan waktu pengiriman dicatat otomatis oleh sistem. | Siswa |
| `FDB-02` | `UC-25` | Admin mengelola master kategori aspirasi (tambah, edit, nonaktifkan, dan menentukan rute peran penanggung jawab bawaan). | Admin |
| `FDB-03` | `UC-26` | Staf sekolah melihat daftar aspirasi masuk dengan penyaringan berdasarkan kategori, status, dan rentang tanggal. | Admin, Guru BK, Wali Kelas |
| `FDB-04` | `UC-27` | Pengelolaan status penanganan aspirasi secara terukur: `BARU` (belum dibuka), `DIBACA` (sudah dilihat staf), `DIPROSES` (sedang ditindaklanjuti), `SELESAI` (sudah dijawab tuntas). | Admin, Guru BK, Wali Kelas |
| `FDB-05` | `UC-24` | Siswa melihat riwayat masukan yang pernah dikirim beserta riwayat tanggapan tertulis resmi sekolah. | Siswa |
| `FDB-06` | `UC-27` | Petugas berwenang memberikan tanggapan tertulis resmi (*Official Response*) yang langsung dapat dibaca oleh siswa pengirim. | Admin, Guru BK, Wali Kelas |
| `FDB-07` | `UC-28` | Admin dapat menyembunyikan (*hide*) pesan yang mengandung unsur provokatif, pelecehan, atau tidak pantas demi etika sekolah. | Admin |

### Submodul B: Pusat Pelaporan & Ekspor Berkas Resmi (`LAP`)
| Kode Kebutuhan | Use Case | Deskripsi Fungsional | Format Output |
| --- | --- | --- | --- |
| `LAP-02` | `UC-30` | Laporan Induk Data Siswa per Kelas dan per Program Keahlian. | PDF (Kop Resmi) & Excel (.xlsx) |
| `LAP-03` | `UC-30` | Laporan Rekapitulasi Presensi Bulanan & Semesteran (H, S, I, A, dan % Kehadiran). | PDF (Kop Resmi) & Excel (.xlsx) |
| `LAP-04` | `UC-30` | Laporan Buku Kendali Pelanggaran, Akumulasi Poin, dan Tindak Lanjut Sanksi per Periode. | PDF (Kop Resmi) & Excel (.xlsx) |
| `LAP-05` | `UC-30` | Laporan Statistik Kasus Bimbingan Konseling (Kategori masalah, jumlah kasus, status penanganan tanpa membocorkan kerahasiaan materi konseling). | PDF (Kop Resmi) & Excel (.xlsx) |
| `SYS-01` | `UC-31` | Penerapan identitas sekolah, kop surat dinas resmi, dan stempel digital pada seluruh dokumen cetak PDF. | PDF A4 Standar |

### Submodul C: Portal Dashboard Khusus Siswa (`PTL`)
| Kode Kebutuhan | Use Case | Deskripsi Fungsional |
| --- | --- | --- |
| `PTL-01` | `UC-29` | Tampilan profil siswa (NIS, NISN, Nama Lengkap, Rombel Kelas, Jurusan, Status). |
| `PTL-02` | `UC-29` | Kartu indikator kinerja kesiswaan siswa: Saldo Poin Pelanggaran, Status Sanksi, Persentase Kehadiran, dan Total Masukan Aktif. |
| `PTL-03` | `UC-12, UC-17` | Rincian tabel baca-saja (*read-only*) untuk riwayat presensi harian dan daftar pelanggaran siswa bersangkutan. |
| `PTL-04` | `UC-23, UC-24` | Antarmuka terpadu untuk membuat aspirasi baru dan memantau status jawaban sekolah. |

---

## 3. Desain Basis Data (Database Design)

Struktur tabel pendukung Sprint 5 telah terdefinisi pada skrip `schema.sql`:

```mermaid
erDiagram
    users ||--o{ feedback_responses : "menanggapi"
    students ||--o{ feedbacks : "mengirim"
    feedback_categories ||--o{ feedbacks : "mengelompokkan"
    feedbacks ||--o{ feedback_responses : "memiliki"

    feedback_categories {
        INTEGER id PK
        TEXT name UK
        TEXT default_target_role
    }

    feedbacks {
        INTEGER id PK
        INTEGER student_id FK
        INTEGER category_id FK
        TEXT subject
        TEXT content
        TEXT status "BARU | DIBACA | DIPROSES | SELESAI"
        INTEGER is_hidden "0 | 1"
        TEXT created_at
    }

    feedback_responses {
        INTEGER id PK
        INTEGER feedback_id FK
        INTEGER responder_user_id FK
        TEXT response_text
        TEXT created_at
    }
```

### Rincian Skema Tabel:

1. **`feedback_categories`**:
   * `id`: INTEGER PRIMARY KEY AUTOINCREMENT
   * `name`: TEXT NOT NULL UNIQUE (misal: "Bimbingan, Konseling & Pribadi", "Kedisiplinan & Kelas", "Fasilitas & Layanan Sekolah")
   * `default_target_role`: TEXT CHECK (role IN ('GURU_BK', 'WALI_KELAS', 'ADMIN'))

2. **`feedbacks`**:
   * `id`: INTEGER PRIMARY KEY AUTOINCREMENT
   * `student_id`: INTEGER NOT NULL (FK -> `students.id`)
   * `category_id`: INTEGER NOT NULL (FK -> `feedback_categories.id`)
   * `subject`: TEXT NOT NULL
   * `content`: TEXT NOT NULL
   * `status`: TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'DIBACA', 'DIPROSES', 'SELESAI'))
   * `is_hidden`: INTEGER NOT NULL DEFAULT 0 (Moderasi pesan tidak pantas)
   * `created_at`: TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime'))

3. **`feedback_responses`**:
   * `id`: INTEGER PRIMARY KEY AUTOINCREMENT
   * `feedback_id`: INTEGER NOT NULL (FK -> `feedbacks.id` ON DELETE CASCADE)
   * `responder_user_id`: INTEGER NOT NULL (FK -> `users.id`)
   * `response_text`: TEXT NOT NULL
   * `created_at`: TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime'))

---

## 4. Desain Antarmuka Pengguna (UI Wireframe & Layout)

Mengikuti panduan desain sistem `DESIGN.md` dan FlatLaf Modern:

### A. Tampilan Kotak Aspirasi untuk Admin & Guru (`FeedbackPanel.java`)
* **Header Bar**: Judul "Kotak Aspirasi & Layanan Masukan Siswa", subjudul deskriptif, dan indikator total pesan belum dibaca (*unread badge*).
* **Toolbar Filter**:
  * Pencarian teks bebas (Subjek / Nama Siswa / NIS).
  * Filter Kategori (*Dropdown*).
  * Filter Status (`SEMUA`, `BARU`, `DIBACA`, `DIPROSES`, `SELESAI`).
  * Filter Tanggal Masuk (Rentang `DatePickerField`).
  * Tombol Aksi: "Buka & Tanggapi Aspirasi", "Tandai Selesai", "Sembunyikan / Moderasi", "Muat Ulang".
* **Tabel Aspirasi Masuk**:
  * Kolom: No, Waktu Kirim, NIS, Nama Siswa, Kelas, Kategori, Subjek Aspirasi, Status (Badge Pill), Jumlah Tanggapan.
  * Fitur sorting interaktif dan pewarnaan baris alternating zebra.
* **Dialog Detail & Tanggapan (`FeedbackDetailDialog.java`)**:
  * Panel atas: Rincian pesan siswa (Nama, Kelas, Waktu, Kategori, Subjek, Isi Pesan lengkap).
  * Panel tengah: Kotak percakapan/riwayat tanggapan resmi (*response thread*).
  * Panel bawah: Area input tanggapan staf sekolah, pilihan status akhir, dan tombol "Kirim Tanggapan Resmi".

### B. Tampilan Pusat Pelaporan Eksekutif (`ReportPanel.java`)
Panel terpadu dengan 4 Kartu Kategori Laporan:
1. **Laporan Master Data Kesiswaan**:
   * Opsi filter: Program Keahlian, Rombel Kelas, Status Siswa.
   * Tombol: `[Cetak PDF]` dan `[Ekspor Excel (.xlsx)]`.
2. **Laporan Rekapitulasi Presensi**:
   * Opsi filter: Rombel Kelas, Periode Bulan, Tahun Ajaran.
   * Ringkasan: Statistik H, S, I, A, persentase kehadiran, dan daftar siswa dengan ketidakhadiran kritis (>10%).
   * Tombol: `[Cetak PDF Rekap]` dan `[Ekspor Excel Rekap]`.
3. **Laporan Kedisiplinan, Poin & Sanksi**:
   * Opsi filter: Kelas, Tingkat Pelanggaran (Ringan/Sedang/Berat), Ambang Sanksi (SP1/SP2/SP3), Rentang Tanggal.
   * Rekapitulasi total poin pelanggaran per kelas dan daftar siswa penerima sanksi.
   * Tombol: `[Cetak PDF Pelanggaran]` dan `[Ekspor Excel Pelanggaran]`.
4. **Laporan Statistik Bimbingan Konseling**:
   * Opsi filter: Rentang Waktu, Kategori Masalah Konseling.
   * Rekapitulasi: Frekuensi kasus konseling dan status penyelesaian (*non-confidential summary*).
   * Tombol: `[Cetak PDF Statistik BK]` dan `[Ekspor Excel BK]`.

### C. Tampilan Portal Khusus Siswa (`StudentPortalPanel.java`)
Saat login menggunakan akun siswa (`Role.SISWA`):
* Menu navigasi disesuaikan secara khusus:
  * **Dashboard Profil & Saldo Saya**: Menampilkan identitas siswa, saldo poin pelanggaran, status sanksi, dan persentase presensi.
  * **Riwayat Pelanggaran Saya**: Menampilkan catatan pelanggaran diri sendiri (baca-saja) secara transparan.
  * **Presensi Saya**: Kalender presensi atau tabel kehadiran bulanan siswa bersangkutan.
  * **Aspirasi & Masukan Saya**: Form pembuatan aspirasi baru + daftar riwayat tanggapan sekolah.

---

## 5. Rencana Arsitektur & Kelas Teknis (Technical Architecture)

```text
id.sch.smktanjungpriok2.kesiswaan
├── dao
│   ├── FeedbackCategoryDao.java        (Akses tabel feedback_categories)
│   ├── FeedbackDao.java                (Akses tabel feedbacks)
│   └── FeedbackResponseDao.java        (Akses tabel feedback_responses)
├── model
│   ├── FeedbackCategory.java           (Entitas kategori)
│   ├── Feedback.java                   (Entitas pesan aspirasi)
│   ├── FeedbackResponse.java           (Entitas tanggapan resmi)
│   └── FeedbackStatus.java             (Enum: BARU, DIBACA, DIPROSES, SELESAI)
├── service
│   ├── FeedbackService.java            (Logika bisnis pengiriman, perutean, tanggapan & validasi)
│   └── ReportService.java              (Agregator data laporan presensi, pelanggaran & kesiswaan)
├── util
│   ├── ExcelReportGenerator.java       (Generator berkas .xlsx rapi menggunakan Apache POI)
│   └── PdfReportGenerator.java         (Generator berkas PDF formal ber-kop surat resmi OpenPDF)
└── ui
    ├── feedback
    │   ├── FeedbackPanel.java          (Panel kotak masuk admin/guru)
    │   ├── FeedbackDetailDialog.java   (Dialog detail & kirim balasan)
    │   └── FeedbackSubmissionDialog.java (Form input aspirasi siswa)
    ├── report
    │   └── ReportPanel.java            (Panel pusat laporan & ekspor)
    └── portal
        └── StudentPortalPanel.java     (Dashboard khusus siswa)
```

---

## 6. Desain Generator Laporan (Excel & PDF)

### A. Generator Excel (`ExcelReportGenerator.java` via Apache POI):
* Menggunakan format workbook modern `.xlsx` (`XSSFWorkbook`).
* Header tabel bernuansa warna tema sekolah: Background Navy `#0F174A`, teks putih tebal, border tipis abu-abu.
* Baris alternating zebra (#FFFFFF dan #F8FAFC).
* Auto-size column width otomatis dengan margin padding agar teks tidak terpotong.
* Kolom angka dan persentase diformat secara presisi (*right-aligned* atau *center-aligned*).

### B. Generator PDF Laporan (`PdfReportGenerator.java` via OpenPDF):
* Orientasi kertas: **Portrait** untuk laporan ringkas & statistik; **Landscape** untuk laporan presensi bulanan dengan banyak kolom tanggal.
* Memiliki **Kop Surat Standar Resmi**:
  * Logo SMK Tanjung Priok 2 di sebelah kiri.
  * Teks Kop: Yayasan, SMK Tanjung Priok 2, NPSN, Jurusan Unggulan, Alamat, Kontak, dan garis pemisah ganda.
* Judul Laporan tebal dan metadata periode/kelas.
* Tabel data bergaris rapi dengan nomor halaman otomatis (*Page X of Y*).
* Blok pengesahan di bagian bawah: Tempat/Tanggal cetak, tanda tangan Wali Kelas/Guru Terkait, dan Mengetahui Kepala Sekolah.

---

## 7. Rencana Pengujian Otomatis (*Test Plan*)

Pengujian unit dan integrasi otomatis yang disiapkan:
1. `FeedbackServiceTest`:
   * Menguji pengiriman feedback baru oleh siswa.
   * Menguji perubahan status feedback saat dibaca dan ditanggapi.
   * Menguji pembatasan hak akses (siswa hanya dapat melihat feedback miliknya sendiri).
   * Menguji fitur penyembunyian (*hide/moderasi*) oleh Admin.
2. `ExcelReportGeneratorTest`:
   * Menguji keberhasilan ekspor data siswa, presensi, dan pelanggaran ke dalam stream byte berkas `.xlsx`.
   * Memvalidasi bahwa file Excel dapat dibuka dan memiliki struktur sheet/header yang valid.
3. `PdfReportGeneratorTest`:
   * Menguji pembuatan berkas laporan PDF resmi ber-kop surat.
   * Memvalidasi pembuatan halaman dan blok tanda tangan.
4. `ReportServiceTest`:
   * Menguji agregasi kalkulasi rekapitulasi kehadiran dan poin pelanggaran untuk kebutuhan ekspor.

---

## 8. Langkah Kerja Bertahap (Rekomendasi Eksekusi Sprint 5)

Sesuai aturan SDLC bertahap, setelah dokumen spesifikasi ini disetujui, pengerjaan kode akan dibagi menjadi paket pekerjaan terstruktur:
* **Paket 1**: Pembuatan Model, Enum, DAO, dan `FeedbackService`.
* **Paket 2**: Pembangunan `FeedbackPanel`, `FeedbackDetailDialog`, dan integrasi hak akses ke menu utama.
* **Paket 3**: Pembuatan `ExcelReportGenerator` dan `PdfReportGenerator` untuk modul laporan data induk, presensi, dan kedisiplinan.
* **Paket 4**: Pembangunan `ReportPanel` (Pusat Pelaporan Terpadu) dan integrasi tombol ekspor.
* **Paket 5**: Pembangunan `StudentPortalPanel` (tampilan khusus saat akun siswa login).
* **Paket 6**: Pengujian menyeluruh (*automated unit tests*), build packaging JAR rilis, dan demonstrasi ke pengguna.
