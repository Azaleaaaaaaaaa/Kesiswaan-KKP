# Dokumen Perancangan Sistem (System Design Document)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Versi** | 0.3 (Penyelarasan Status Bar Footer: Status Operasional & Koneksi SQLite) |
| **Tahap SDLC** | 3. Perancangan Sistem (System Design) |
| **Acuan** | SRS v1.1 (`01-requirements-v1.1.md`) dan Dokumen Analisis v0.4 (`02-analysis.md`) |
| **Status** | Disetujui (Desain Basis Data SQLite & Arsitektur Siap Implementasi) |

> **Cara membaca dokumen ini.** Dokumen ini menerjemahkan kebutuhan fungsional dan model analisis ke dalam rancangan teknis yang siap diimplementasikan ke dalam bahasa pemrograman Java dan basis data relasional. Dokumen ini mencakup arsitektur aplikasi, Entity Relationship Diagram (ERD), skema tabel fisik, kamus data, perancangan kelas (OOP), diagram sekuens proses utama, serta kerangka fungsional antarmuka desktop.

---

## 1. Arsitektur Sistem dan Lingkungan Teknologi

### 1.1 Tinjauan Arsitektur Perangkat Lunak
Aplikasi dibangun sebagai **Desktop Standalone Application** dengan arsitektur berlapis (*Layered Architecture / N-Tier Architecture*) berbasis prinsip *Separation of Concerns* (SoC) dan *Model-View-Controller* (MVC):

1. **Presentation Layer (View & Controller / UI):**
   - Menangani antarmuka desktop berbasis Java (Java Swing / JavaFX).
   - Menangkap aksi pengguna (*event handling*), melakukan validasi format input di sisi klien (*client-side validation*), dan menampilkan data hasil pemrosesan.
2. **Business Logic / Service Layer:**
   - Berisi aturan bisnis (*business rules*), seperti akumulasi poin pelanggaran otomatis, penentuan tahap sanksi berdasarkan ambang batas, kalkulasi persentase kehadiran, aturan routing kategori feedback ke peran terkait, serta verifikasi hak akses peran (RBAC).
3. **Data Access Layer (DAO - Data Access Object):**
   - Mengabstraksi komunikasi dan manipulasi data ke basis data relasional menggunakan *JDBC (Java Database Connectivity)* dan *Prepared Statements* untuk mencegah serangan SQL Injection.
4. **Database Layer:**
   - Menyimpan seluruh data secara persisten dan relasional dengan integritas referensial (*foreign key constraints*).

```mermaid
flowchart TD
    subgraph PresentationLayer ["1. Presentation Layer (Desktop UI)"]
        UI_Views["Form Antarmuka & Dialog (Swing/JavaFX)"]
        UI_Controllers["Controller / Event Listeners"]
    end

    subgraph ServiceLayer ["2. Service Layer (Business Logic)"]
        AuthService["Auth & Session Service"]
        StudentService["Student & Master Service"]
        AttendanceService["Attendance & Audit Service"]
        DisciplineService["Violation & Sanction Service"]
        CounselingService["Counseling (BK) Service"]
        FeedbackService["Feedback Routing Service"]
        ReportService["Reporting & Export Service"]
    end

    subgraph DAOLayer ["3. Data Access Layer (DAO Pattern)"]
        DAOs["Data Access Objects (CRUD, PreparedStatements)"]
        DBConnection["Database Connection Pool / Factory"]
    end

    subgraph DatabaseLayer ["4. Database Layer"]
        RDBMS[("Relational Database (MySQL / SQLite)")]
    end

    UI_Views --> UI_Controllers
    UI_Controllers --> ServiceLayer
    ServiceLayer --> DAOs
    DAOs --> DBConnection
    DBConnection --> RDBMS
```

### 1.2 Tumpukan Teknologi (Technology Stack)
- **Bahasa Pemrograman:** Java SE (Versi LTS: Java 17 atau Java 21).
- **GUI Framework:** Java Swing dengan Look & Feel modern (FlatLaf) atau JavaFX (mengikuti referensi desain penulis).
- **Mesin Basis Data Relasional:** **SQLite** (file basis data mandiri `database/kesiswaan.db`).
  - *Alasan Pemilihan:* Mandiri (*standalone*), tanpa instalasi server (bebas XAMPP/WAMP), mudah didistribusikan ke komputer sekolah atau laptop pengujian, serta sangat ringan dan cepat untuk aplikasi desktop kesiswaan.
  - *Fleksibilitas Desain:* Seluruh akses basis data dienkapsulasi menggunakan pola DAO (*Data Access Object*), sehingga bila di masa depan ingin dialihkan ke MySQL/MariaDB jaringan, struktur logika bisnis tidak terpengaruh.
- **Konektor Basis Data:** JDBC Driver SQLite (`org.sqlite.JDBC`).
- **Karakteristik Tipe Data SQLite pada Kamus Data:**
  - Kunci primer otomatis: `INTEGER PRIMARY KEY AUTOINCREMENT`.
  - Teks dan string: `TEXT`.
  - Nilai pilihan/status: `TEXT` dengan batasan `CHECK (kolom IN ('PILIHAN_1', 'PILIHAN_2', ...))`.
  - Tanggal dan stempel waktu: `TEXT` format standar ISO-8601 (`YYYY-MM-DD` dan `YYYY-MM-DD HH:MM:SS`).
  - Nilai boolean: `INTEGER` (`0` untuk FALSE, `1` untuk TRUE).
- **Pustaka Pelaporan & Ekspor:** 
  - JasperReports / iText PDF (untuk cetak dokumen surat resmi & laporan PDF ber-kop surat).
  - Apache POI (untuk ekspor data ke spreadsheet Excel).
- **Keamanan:** Hashing password dengan algoritma adaptif kuat (BCrypt / PBKDF2).

---

## 2. Perancangan Basis Data (Database Design)

### 2.1 Entity Relationship Diagram (ERD Konseptual & Relasional)

Diagram ERD berikut memodelkan seluruh entitas, atribut kunci, dan kardinalitas relasi antar entitas yang mencakup cakupan prototype inti dan modul opsional:

```mermaid
erDiagram
    USERS ||--o| STUDENTS : "menautkan akun siswa"
    USERS ||--o| TEACHERS : "menautkan akun staf/guru"
    USERS ||--o{ AUDIT_LOGS : "mencatat aktivitas"
    
    DEPARTMENTS ||--o{ CLASSES : "memiliki"
    ACADEMIC_YEARS ||--o{ CLASS_ENROLLMENTS : "periode penempatan"
    ACADEMIC_YEARS ||--o{ ATTENDANCES : "periode absensi"
    ACADEMIC_YEARS ||--o{ VIOLATIONS : "periode pelanggaran"
    
    TEACHERS ||--o{ CLASSES : "menjadi wali kelas"
    CLASSES ||--o{ CLASS_ENROLLMENTS : "berisi"
    STUDENTS ||--o{ CLASS_ENROLLMENTS : "ditempatkan di"
    
    CLASS_ENROLLMENTS ||--o{ ATTENDANCES : "memiliki presensi harian"
    
    VIOLATION_TYPES ||--o{ VIOLATIONS : "klasifikasi jenis"
    STUDENTS ||--o{ VIOLATIONS : "melakukan"
    TEACHERS ||--o{ VIOLATIONS : "mencatat"
    VIOLATIONS ||--o| SANCTION_ACTIONS : "ditindaklanjuti dengan"
    
    STUDENTS ||--o{ COUNSELINGS : "menjalani konseling"
    TEACHERS ||--o{ COUNSELINGS : "dibimbing oleh guru BK"
    
    FEEDBACK_CATEGORIES ||--o{ FEEDBACKS : "kategori masukan"
    STUDENTS ||--o{ FEEDBACKS : "mengirim"
    USERS ||--o{ FEEDBACK_RESPONSES : "memberi tanggapan"
    FEEDBACKS ||--o{ FEEDBACK_RESPONSES : "memiliki tanggapan"
    
    STUDENTS ||--o{ ACHIEVEMENTS : "meraih prestasi"
    STUDENTS ||--o{ STUDENT_MUTATIONS : "mengalami mutasi status"

    USERS {
        int id PK
        string username UK
        string password_hash
        string role
        boolean is_first_login
        boolean is_active
        datetime created_at
    }

    STUDENTS {
        int id PK
        int user_id FK
        string nis UK
        string nisn UK
        string full_name
        string gender
        string birth_place
        date birth_date
        string religion
        text address
        string phone_number
        string parent_name
        string parent_phone
        string status
    }

    TEACHERS {
        int id PK
        int user_id FK
        string nip UK
        string full_name
        string gender
        string phone_number
        boolean is_counselor
    }

    DEPARTMENTS {
        int id PK
        string code UK
        string name
    }

    CLASSES {
        int id PK
        int department_id FK
        int homeroom_teacher_id FK
        string grade_level
        string class_name
    }

    ACADEMIC_YEARS {
        int id PK
        string year_name
        string semester
        boolean is_active
    }

    CLASS_ENROLLMENTS {
        int id PK
        int student_id FK
        int class_id FK
        int academic_year_id FK
    }

    ATTENDANCES {
        int id PK
        int enrollment_id FK
        date attendance_date
        string status
        string notes
        datetime updated_at
        int updated_by FK
    }

    VIOLATION_TYPES {
        int id PK
        string name
        string category
        int points
        boolean is_active
    }

    VIOLATIONS {
        int id PK
        int student_id FK
        int violation_type_id FK
        int reported_by_teacher_id FK
        int academic_year_id FK
        date incident_date
        text description
        datetime created_at
    }

    SANCTION_ACTIONS {
        int id PK
        int violation_id FK
        string action_type
        text notes
        string status
        date follow_up_date
        int handled_by_teacher_id FK
    }

    COUNSELINGS {
        int id PK
        int student_id FK
        int counselor_teacher_id FK
        date session_date
        string problem_category
        text discussion_summary
        text action_plan
        string status
    }

    FEEDBACK_CATEGORIES {
        int id PK
        string name UK
        string default_target_role
    }

    FEEDBACKS {
        int id PK
        int student_id FK
        int category_id FK
        string subject
        text content
        string status
        boolean is_hidden
        datetime created_at
    }

    FEEDBACK_RESPONSES {
        int id PK
        int feedback_id FK
        int responder_user_id FK
        text response_text
        datetime created_at
    }

    ACHIEVEMENTS {
        int id PK
        int student_id FK
        string event_name
        string category
        string level
        string rank_position
        date achievement_date
        string proof_certificate
    }

    STUDENT_MUTATIONS {
        int id PK
        int student_id FK
        string mutation_type
        date mutation_date
        text reason
    }

    AUDIT_LOGS {
        int id PK
        int user_id FK
        string action_name
        string table_affected
        int record_id
        text change_details
        datetime created_at
    }
```

---

### 2.2 Kamus Data dan Struktur Tabel Fisik

#### 1. Tabel `users` (Akun Pengguna)
Menyimpan kredensial otentikasi seluruh aktor dalam sistem.
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik pengguna |
| `username` | VARCHAR(50) | UK | Username login (staf: buatan admin, siswa: NIS) |
| `password_hash` | VARCHAR(255) | - | Hash password (BCrypt/PBKDF2) |
| `role` | ENUM('ADMIN', 'GURU', 'SISWA') | - | Peran utama pengguna |
| `is_first_login` | BOOLEAN | - | Penanda wajib ganti password (default: TRUE) |
| `is_active` | BOOLEAN | - | Status aktif/nonaktif akun (default: TRUE) |
| `created_at` | DATETIME | - | Stempel waktu pembuatan akun |

#### 2. Tabel `teachers` (Data Guru dan Penugasan)
Menyimpan identitas staf pengajar beserta atribut peran spesialisasi (Wali Kelas / Guru BK).
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik guru |
| `user_id` | INT | FK | Relasi ke `users.id` (Opsional jika punya akun) |
| `nip` | VARCHAR(30) | UK | NIP atau NIK unik guru |
| `full_name` | VARCHAR(100) | - | Nama lengkap guru beserta gelar |
| `gender` | ENUM('L', 'P') | - | Jenis kelamin guru |
| `phone_number` | VARCHAR(20) | - | Nomor kontak/WhatsApp aktif |
| `is_counselor` | BOOLEAN | - | TRUE jika ditugaskan sebagai Guru BK |

#### 3. Tabel `students` (Data Induk Siswa)
Menyimpan biodata lengkap siswa dan referensi orang tua/wali.
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik siswa |
| `user_id` | INT | FK | Relasi ke `users.id` (akun login siswa) |
| `nis` | VARCHAR(20) | UK | Nomor Induk Siswa lokal sekolah |
| `nisn` | VARCHAR(20) | UK | Nomor Induk Siswa Nasional |
| `full_name` | VARCHAR(100) | - | Nama lengkap siswa |
| `gender` | ENUM('L', 'P') | - | Jenis kelamin (Laki-laki / Perempuan) |
| `birth_place` | VARCHAR(50) | - | Tempat lahir |
| `birth_date` | DATE | - | Tanggal lahir |
| `religion` | VARCHAR(20) | - | Agama siswa |
| `address` | TEXT | - | Alamat tempat tinggal |
| `phone_number` | VARCHAR(20) | - | Nomor telepon/kontak siswa |
| `parent_name` | VARCHAR(100) | - | Nama orang tua / wali |
| `parent_phone` | VARCHAR(20) | - | Kontak darurat orang tua/wali |
| `status` | ENUM('AKTIF', 'LULUS', 'PINDAH', 'DROPOUT') | - | Status kesiswaan aktif/alumni |

#### 4. Tabel `departments` (Program / Kompetensi Keahlian)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik jurusan |
| `code` | VARCHAR(10) | UK | Kode jurusan (misal: TKJ, RPL, TBSM) |
| `name` | VARCHAR(100) | - | Nama kompetensi keahlian |

#### 5. Tabel `classes` (Rombongan Belajar / Rombel)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik kelas |
| `department_id` | INT | FK | Relasi ke `departments.id` |
| `homeroom_teacher_id` | INT | FK | Relasi ke `teachers.id` (Wali Kelas) |
| `grade_level` | ENUM('X', 'XI', 'XII') | - | Tingkatan jenjang kelas |
| `class_name` | VARCHAR(50) | - | Nama rombel (misal: X TKJ 1, XII RPL 2) |

#### 6. Tabel `academic_years` (Tahun Ajaran & Semester)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID tahun ajaran |
| `year_name` | VARCHAR(20) | - | Nama tahun ajaran (misal: "2025/2026") |
| `semester` | ENUM('GANJIL', 'GENAP') | - | Semester akademik berjalan |
| `is_active` | BOOLEAN | - | Status aktif periode operasional sistem |

#### 7. Tabel `class_enrollments` (Penempatan Siswa di Kelas)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik penempatan |
| `student_id` | INT | FK | Relasi ke `students.id` |
| `class_id` | INT | FK | Relasi ke `classes.id` |
| `academic_year_id` | INT | FK | Relasi ke `academic_years.id` |

#### 8. Tabel `attendances` (Presensi Harian)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID unik presensi |
| `enrollment_id` | INT | FK | Relasi ke `class_enrollments.id` |
| `attendance_date` | DATE | - | Tanggal presensi harian |
| `status` | ENUM('HADIR', 'SAKIT', 'IZIN', 'ALFA', 'TERLAMBAT') | - | Status kehadiran |
| `notes` | VARCHAR(255) | - | Keterangan tambahan / nomor surat izin |
| `updated_at` | DATETIME | - | Waktu terakhir data diinput/dikoreksi |
| `updated_by` | INT | FK | Relasi ke `users.id` yang menginput/koreksi |

#### 9. Tabel `violation_types` (Master Jenis Pelanggaran & Poin)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID jenis pelanggaran |
| `name` | VARCHAR(150) | - | Deskripsi jenis pelanggaran tata tertib |
| `category` | ENUM('RINGAN', 'SEDANG', 'BERAT') | - | Kategori tingkat pelanggaran |
| `points` | INT | - | Bobot poin sanksi |
| `is_active` | BOOLEAN | - | Status aktif penggunaan aturan |

#### 10. Tabel `violations` (Transaksi Pelanggaran Siswa)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID transaksi pelanggaran |
| `student_id` | INT | FK | Relasi ke `students.id` |
| `violation_type_id` | INT | FK | Relasi ke `violation_types.id` |
| `reported_by_teacher_id` | INT | FK | Relasi ke `teachers.id` pelapor insiden |
| `academic_year_id` | INT | FK | Relasi ke `academic_years.id` (akumulasi per tahun) |
| `incident_date` | DATE | - | Tanggal terjadinya pelanggaran |
| `description` | TEXT | - | Kronologi / catatan kejadian |
| `created_at` | DATETIME | - | Stempel waktu input ke sistem |

#### 11. Tabel `sanction_actions` (Tindak Lanjut & Sanksi)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID sanksi |
| `violation_id` | INT | FK | Relasi ke `violations.id` |
| `action_type` | VARCHAR(100) | - | Bentuk sanksi (SP1, Panggilan Ortu, Skorsing) |
| `notes` | TEXT | - | Catatan pelaksanaan tindak lanjut |
| `status` | ENUM('PROSES', 'SELESAI') | - | Status penyelesaian sanksi |
| `follow_up_date` | DATE | - | Tanggal pelaksanaan/perjanjian sanksi |
| `handled_by_teacher_id` | INT | FK | Relasi ke `teachers.id` penanggung jawab sanksi |

#### 12. Tabel `counselings` (Catatan Kasus Bimbingan Konseling / BK)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID sesi konseling |
| `student_id` | INT | FK | Relasi ke `students.id` |
| `counselor_teacher_id` | INT | FK | Relasi ke `teachers.id` (Wajib Guru BK) |
| `session_date` | DATE | - | Tanggal sesi konseling dilaksanakan |
| `problem_category` | VARCHAR(100) | - | Kategori masalah (Pribadi, Sosial, Belajar, Disiplin) |
| `discussion_summary` | TEXT | - | Ringkasan isi sesi (Kerahasiaan dijaga) |
| `action_plan` | TEXT | - | Rencana tindak lanjut / komitmen siswa |
| `status` | ENUM('BARU', 'PROSES', 'SELESAI') | - | Status perkembangan kasus |

#### 13. Tabel `feedback_categories` (Kategori Feedback Siswa)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID kategori feedback |
| `name` | VARCHAR(100) | UK | Nama kategori (Konseling, Akademik, Fasilitas/Umum) |
| `default_target_role` | ENUM('GURU_BK', 'WALI_KELAS', 'ADMIN') | - | Sasaran penerima otomatis sistem |

#### 14. Tabel `feedbacks` (Data Masukan / Feedback Siswa)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID pesan feedback |
| `student_id` | INT | FK | Relasi ke `students.id` pengirim |
| `category_id` | INT | FK | Relasi ke `feedback_categories.id` |
| `subject` | VARCHAR(150) | - | Subjek / judul pesan masukan |
| `content` | TEXT | - | Isi pesan masukan siswa |
| `status` | ENUM('BARU', 'DIBACA', 'DIPROSES', 'SELESAI') | - | Status alur penanganan |
| `is_hidden` | BOOLEAN | - | TRUE jika dimoderasi/disembunyikan oleh Admin |
| `created_at` | DATETIME | - | Tanggal dan waktu pengiriman pesan |

#### 15. Tabel `feedback_responses` (Tanggapan Tertulis Pihak Sekolah)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID tanggapan |
| `feedback_id` | INT | FK | Relasi ke `feedbacks.id` |
| `responder_user_id` | INT | FK | Relasi ke `users.id` yang memberikan jawaban |
| `response_text` | TEXT | - | Isi jawaban tertulis resmi sekolah |
| `created_at` | DATETIME | - | Waktu jawaban dikirim |

#### 16. Tabel `achievements` (Prestasi Siswa - Modul Opsional)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID catatan prestasi |
| `student_id` | INT | FK | Relasi ke `students.id` |
| `event_name` | VARCHAR(150) | - | Nama lomba / kompetisi / kegiatan |
| `category` | ENUM('AKADEMIK', 'NON_AKADEMIK') | - | Kategori prestasi |
| `level` | VARCHAR(50) | - | Tingkat (Sekolah, Kota, Provinsi, Nasional) |
| `rank_position` | VARCHAR(50) | - | Peringkat perolehan (Juara 1, Finalis, dsb.) |
| `achievement_date` | DATE | - | Tanggal perolehan prestasi |
| `proof_certificate` | VARCHAR(255) | - | Lokasi file bukti scan piagam/sertifikat |

#### 17. Tabel `student_mutations` (Mutasi & Status Siswa - Modul Opsional)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID transaksi mutasi |
| `student_id` | INT | FK | Relasi ke `students.id` |
| `mutation_type` | ENUM('MASUK_PINDAHAN', 'PINDAH_KELUAR', 'DROPOUT', 'LULUS') | - | Jenis mutasi status kesiswaan |
| `mutation_date` | DATE | - | Tanggal efektif mutasi |
| `reason` | TEXT | - | Alasan resmi kepindahan/perubahan status |

#### 18. Tabel `system_settings` (Konfigurasi Sistem & Profil Sekolah)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `setting_key` | VARCHAR(50) | PK | Kunci konfigurasi (misal: `school_name`, `logo_path`) |
| `setting_value` | TEXT | - | Nilai konfigurasi |
| `description` | VARCHAR(255) | - | Deskripsi fungsi pengaturan |

#### 19. Tabel `audit_logs` (Rekam Jejak Audit Sistem)
| Kolom | Tipe Data | Kunci | Deskripsi / Batasan |
| --- | --- | --- | --- |
| `id` | INT AUTO_INCREMENT | PK | ID log aktivitas |
| `user_id` | INT | FK | Relasi ke `users.id` pelaku aksi |
| `action_name` | VARCHAR(100) | - | Nama aksi (LOGIN, KOREKSI_ABSEN, UBAH_SISWA) |
| `table_affected` | VARCHAR(50) | - | Nama tabel target perubahan |
| `record_id` | INT | - | ID baris rekaman yang diubah |
| `change_details` | TEXT | - | Detail perubahan nilai lama ke nilai baru |
| `created_at` | DATETIME | - | Stempel waktu aktivitas |

---

## 3. Perancangan Arsitektur Perangkat Lunak dan Struktur Kelas (Class Diagram)

### 3.1 Struktur Paket Kode Proyek (*Package Structure*)
Untuk memastikan keteraturan kode sumber Java (*maintainability*), paket aplikasi diorganisasikan sebagai berikut:

```
id.sch.smktanjungpriok2.kesiswaan
├── config/              # Konfigurasi basis data, sesi, dan aset aplikasi
│   ├── DatabaseConfig.java
│   └── AppSession.java
├── model/               # Entitas data (Plain Old Java Objects / POJO)
│   ├── User.java
│   ├── Student.java
│   ├── Teacher.java
│   ├── Attendance.java
│   ├── Violation.java
│   ├── Counseling.java
│   └── Feedback.java
├── dao/                 # Antarmuka dan implementasi Data Access Object
│   ├── UserDao.java
│   ├── StudentDao.java
│   ├── AttendanceDao.java
│   ├── ViolationDao.java
│   ├── CounselingDao.java
│   └── FeedbackDao.java
├── service/             # Aturan bisnis, kalkulasi poin, dan routing feedback
│   ├── AuthService.java
│   ├── StudentService.java
│   ├── AttendanceService.java
│   ├── DisciplineService.java
│   ├── CounselingService.java
│   └── FeedbackService.java
├── util/                # Utilitas (Password hashing, Date formatter, Export PDF/Excel)
│   ├── SecurityUtil.java
│   ├── DateUtil.java
│   ├── ExcelExporter.java
│   └── PdfReportGenerator.java
└── ui/                  # Komponen Antarmuka Pengguna (View)
    ├── auth/            # Form Login & Ubah Password
    ├── dashboard/       # Dashboard Admin, Guru, Wali Kelas, BK, Siswa
    ├── student/         # Form & Tabel Data Siswa
    ├── attendance/      # Form Input & Rekap Presensi
    ├── violation/       # Form Catat Pelanggaran & Panggilan Ortu
    ├── counseling/      # Form Konseling Privat Guru BK
    ├── feedback/        # Form Kirim Masukan & Kotak Masuk Respon
    └── report/          # Dialog Filter & Pratinjau Laporan
```

### 3.2 Diagram Kelas Inti (Class Diagram)

```mermaid
classDiagram
    class User {
        -int id
        -String username
        -String passwordHash
        -Role role
        -boolean isFirstLogin
        -boolean isActive
        +verifyPassword(String rawPassword) boolean
        +changePassword(String newPassword) void
    }

    class Student {
        -int id
        -int userId
        -String nis
        -String nisn
        -String fullName
        -String gender
        -String status
        +getFullName() String
        +getNis() String
    }

    class Teacher {
        -int id
        -int userId
        -String nip
        -String fullName
        -boolean isCounselor
        +isCounselor() boolean
    }

    class Attendance {
        -int id
        -int enrollmentId
        -LocalDate date
        -AttendanceStatus status
        -String notes
    }

    class Violation {
        -int id
        -int studentId
        -int violationTypeId
        -int points
        -LocalDate incidentDate
        -String description
    }

    class Counseling {
        -int id
        -int studentId
        -int counselorId
        -LocalDate sessionDate
        -String problemCategory
        -String summary
        -CaseStatus status
    }

    class Feedback {
        -int id
        -int studentId
        -int categoryId
        -String subject
        -String content
        -FeedbackStatus status
        -boolean isHidden
    }

    class AuthService {
        +login(String username, String password) User
        +logout() void
        +changePassword(int userId, String oldPass, String newPass) boolean
    }

    class DisciplineService {
        +recordViolation(Violation v) boolean
        +calculateTotalPoints(int studentId, int academicYearId) int
        +checkSanctionThreshold(int totalPoints) String
        +issueParentNotice(int studentId) Document
    }

    class FeedbackService {
        +submitFeedback(Feedback f) boolean
        +routeFeedbackTarget(int categoryId, int studentId) UserRole
        +respondFeedback(int feedbackId, int responderId, String text) boolean
        +moderateFeedback(int feedbackId, boolean hide) boolean
    }

    User "1" <-- "0..1" Student : owns
    User "1" <-- "0..1" Teacher : owns
    Student "1" --> "*" Attendance : logs
    Student "1" --> "*" Violation : incurs
    Student "1" --> "*" Counseling : attends
    Student "1" --> "*" Feedback : submits
    Teacher "1" --> "*" Counseling : conducts
    DisciplineService ..> Violation : processes
    FeedbackService ..> Feedback : manages
    AuthService ..> User : authenticates
```

---

## 4. Diagram Sekuens Alur Proses Kritis (Sequence Diagrams)

### 4.1 Alur Autentikasi dan Validasi Ganti Password Pertama
Menjelaskan proses login aman, pemeriksaan status login perdana, dan penanganan sesi pengguna.

```mermaid
sequenceDiagram
    actor Pengguna
    participant LoginView as UI: LoginForm
    participant AuthService as Service: AuthService
    participant UserDao as DAO: UserDao
    participant DB as Basis Data

    Pengguna->>LoginView: Input username & password
    LoginView->>AuthService: login(username, password)
    AuthService->>UserDao: findByUsername(username)
    UserDao->>DB: SELECT * FROM users WHERE username = ?
    DB-->>UserDao: data user / null
    UserDao-->>AuthService: User entity

    alt Kredensial Tidak Cocok / Akun Nonaktif
        AuthService-->>LoginView: throw AuthenticationException
        LoginView-->>Pengguna: Tampilkan pesan kesalahan generik
    else Kredensial Valid & Akun Baru (is_first_login = true)
        AuthService-->>LoginView: User (First Login)
        LoginView->>Pengguna: Buka Form Wajib Ganti Password
        Pengguna->>LoginView: Input password baru (>= 8 karakter)
        LoginView->>AuthService: changePassword(userId, newPassword)
        AuthService->>UserDao: updatePasswordAndFlag(userId, newHash, false)
        UserDao->>DB: UPDATE users SET password_hash = ?, is_first_login = 0 WHERE id = ?
        DB-->>UserDao: Success
        AuthService-->>LoginView: Sukses Ubah Password
        LoginView-->>Pengguna: Buka Dashboard Sesuai Peran
    else Kredensial Valid & Akun Reguler
        AuthService-->>LoginView: User (Session Valid)
        LoginView-->>Pengguna: Buka Dashboard Sesuai Peran
    end
```

### 4.2 Alur Pencatatan Pelanggaran dan Pemicu Ambang Sanksi Otomatis
Menjelaskan pencatatan pelanggaran, akumulasi total poin otomatis, serta notifikasi tahapan sanksi (surat peringatan).

```mermaid
sequenceDiagram
    actor Guru as Guru Pelapor
    participant ViolForm as UI: ViolationForm
    participant DiscService as Service: DisciplineService
    participant ViolDao as DAO: ViolationDao
    participant DB as Basis Data
    actor Wali as Wali Kelas / BK

    Guru->>ViolForm: Pilih Siswa, Jenis Pelanggaran, Tanggal, Ket
    ViolForm->>DiscService: recordViolation(Violation data)
    DiscService->>ViolDao: insert(Violation data)
    ViolDao->>DB: INSERT INTO violations (...)
    DB-->>ViolDao: Success
    
    DiscService->>ViolDao: getTotalPoints(studentId, academicYearId)
    ViolDao->>DB: SELECT SUM(points) FROM violations ...
    DB-->>ViolDao: totalPoints (misal: 105 poin)
    
    DiscService->>DiscService: checkSanctionThreshold(totalPoints)
    alt Total Poin Melampaui Ambang (>= 100 Poin)
        DiscService-->>ViolForm: Pelanggaran Tercatat (Trigger: Panggilan Orang Tua)
        ViolForm-->>Guru: Notifikasi Berhasil & Peringatan Ambang Sanksi
        DiscService->>Wali: Kirim Sinyal Peringatan di Dashboard Wali Kelas / BK
    else Di Bawah Ambang Sanksi Berat
        DiscService-->>ViolForm: Pelanggaran Tercatat (Saldo Poin Terbarui)
        ViolForm-->>Guru: Notifikasi Berhasil
    end
```

### 4.3 Alur Pengiriman Feedback Siswa dan Routing Terarah
Menjelaskan pengiriman formulir masukan oleh siswa dan penerusan otomatis ke kotak masuk peran yang sesuai.

```mermaid
sequenceDiagram
    actor Siswa
    participant FdbForm as UI: StudentFeedbackForm
    participant FdbService as Service: FeedbackService
    participant FdbDao as DAO: FeedbackDao
    participant DB as Basis Data
    actor Staf as Staf Penerima (BK / Wali / Admin)

    Siswa->>FdbForm: Pilih Kategori, Isi Subjek & Pesan
    FdbForm->>FdbService: submitFeedback(Feedback data)
    FdbService->>FdbService: determineTargetRole(category)
    Note over FdbService: Konseling -> Guru BK<br/>Akademik -> Wali Kelas<br/>Fasilitas -> Admin
    
    FdbService->>FdbDao: insert(Feedback data, initialStatus='BARU')
    FdbDao->>DB: INSERT INTO feedbacks (...)
    DB-->>FdbDao: Success
    FdbService-->>FdbForm: Feedback Berhasil Terkirim
    FdbForm-->>Siswa: Tampilkan di Tabel Riwayat Feedback Siswa
    
    Staf->>FdbService: getIncomingFeedback(role, userScope)
    FdbService->>FdbDao: findByTargetScope(role)
    FdbDao->>DB: SELECT * FROM feedbacks WHERE ...
    DB-->>FdbDao: Daftar Feedback Masuk
    FdbDao-->>Staf: Ditampilkan di Kotak Masuk Staf
```

---

## 5. Kerangka Desain Antarmuka Pengguna (Functional Layout)

> **Catatan Kepatuhan Batasan Proyek:** Sesuai batasan SRS dan dokumen analisis, rincian estetika visual (warna, tema, tipografi grafis) akan mengikuti referensi dari penulis. Bagian ini hanya menetapkan **kerangka tata letak fungsional dan penempatan komponen kontrol** (*functional wireframe layout*).

### 5.1 Tata Letak Jendela Utama Desktop (*Master Frame Layout*)
Struktur antarmuka desktop menggunakan pola tata letak baku:
- **Header Atas (*Top App Bar*):** Logo SMK Tanjung Priok 2, Nama Sekolah, Indikator Tahun Ajaran Aktif, Label Nama & Peran Pengguna Aktif, serta Tombol Keluar (*Logout*).
- **Sidebar Navigasi Kiri (*Sidebar Navigation*):** Menu-menu yang dapat diakses secara dinamis sesuai peran pengguna yang sedang login.
- **Area Kerja Tengah (*Content Panel / Card Layout*):** Panel kerja tempat formulir, tabel data (*JTable*), tombol aksi, dan dialog detail ditampilkan.
- **Status Bar Bawah (*Footer Status Bar*):** Status operasional aplikasi (misal: *Siap*, *Menyimpan data...*), status koneksi basis data (SQLite), serta stempel waktu sistem (tanpa penanda batas waktu sesi aktif).

```
+---------------------------------------------------------------------------------------+
| [LOGO] SMK TANJUNG PRIOK 2 | T.A: 2025/2026 GANJIL | User: Budi (Wali Kelas) [LOGOUT] |
+-----------------------+---------------------------------------------------------------+
| [NAVIGATION MENU]     | [BREADCRUMB: Home > Kehadiran Siswa]                          |
|                       +---------------------------------------------------------------+
| > Dashboard           | Tanggal: [ 10/10/2026 v ]   Kelas: [ XII TKJ 1 v ] [TAMPILKAN]|
| > Data Siswa          +---------------------------------------------------------------+
| > Kehadiran [Active]  | [TABEL PRESENSI SISWA]                                        |
| > Pelanggaran         | No | NIS   | Nama Lengkap    | Status Hadir | Keterangan      |
| > Konseling (BK)      |----+-------+-----------------+--------------+-----------------|
| > Kotak Masuk Feedback| 1  | 202501| Ahmad Rizky     | (o) H ( ) S  | -               |
| > Laporan             | 2  | 202502| Bintang Pratama | ( ) H (o) S  | Surat Dokter    |
| > Pengaturan          | 3  | 202503| Cantika Dewi    | (o) H ( ) S  | -               |
|                       +---------------------------------------------------------------+
|                       | [ SIMPAN KEHADIRAN ]               [ CETAK REKAP HARIAN ]     |
+-----------------------+---------------------------------------------------------------+
| Status: Siap | Database: Terhubung (SQLite)                  | 10/10/2026 08:30:15 WIB |
+---------------------------------------------------------------------------------------+
```

---

## 6. Matriks Ketertelusuran Perancangan (Traceability Matrix)

Tabel berikut membuktikan bahwa seluruh use case pada dokumen analisis (`02-analysis.md`) telah terpetakan secara lengkap ke entitas basis data dan komponen rancangan sistem:

| Use Case | Modul / Halaman | Entitas / Tabel Database Terkait | Komponen Service / Controller |
| --- | --- | --- | --- |
| `UC-01`, `UC-02` | Login & Akun Saya | `users` | `AuthService`, `UserDao` |
| `UC-03` | Pengaturan Akun | `users` | `AuthService`, `UserDao` |
| `UC-04`, `UC-05` | Data Siswa | `students`, `users` | `StudentService`, `StudentDao` |
| `UC-06`, `UC-07` | Kelas & Tahun Ajaran | `departments`, `classes`, `academic_years`, `class_enrollments` | `StudentService`, `ClassDao` |
| `UC-08` | Data Guru | `teachers`, `users` | `TeacherDao`, `ClassDao` |
| `UC-09` | Ekspor Data Siswa | `students`, `classes` | `ExcelExporter`, `PdfReportGenerator` |
| `UC-10`, `UC-11` | Input & Koreksi Presensi | `attendances`, `class_enrollments`, `audit_logs` | `AttendanceService`, `AttendanceDao` |
| `UC-12`, `UC-13` | Rekap Presensi & Ambang | `attendances`, `system_settings` | `AttendanceService` |
| `UC-14`, `UC-15` | Master Pelanggaran & Sanksi | `violation_types`, `system_settings` | `DisciplineService`, `ViolationDao` |
| `UC-16`, `UC-17` | Catat & Riwayat Pelanggaran | `violations`, `violation_types`, `students` | `DisciplineService`, `ViolationDao` |
| `UC-18`, `UC-19` | Tindak Lanjut & Surat Panggilan | `sanction_actions`, `violations`, `system_settings` | `DisciplineService`, `PdfReportGenerator` |
| `UC-20`, `UC-21`, `UC-22` | Bimbingan Konseling | `counselings`, `students`, `teachers` | `CounselingService`, `CounselingDao` |
| `UC-23`, `UC-24` | Kirim & Riwayat Feedback | `feedbacks`, `feedback_categories`, `feedback_responses` | `FeedbackService`, `FeedbackDao` |
| `UC-25`, `UC-26`, `UC-27`, `UC-28` | Kotak Masuk & Respon Feedback | `feedbacks`, `feedback_responses`, `audit_logs` | `FeedbackService`, `FeedbackDao` |
| `UC-29` | Dashboard Multi-Peran | Seluruh entitas rekap transaksi | Seluruh Service terkait |
| `UC-30` | Laporan Kesiswaan | Seluruh entitas transaksi, `system_settings` | `PdfReportGenerator`, `ExcelExporter` |
| `UC-31` | Pengaturan Profil Sekolah | `system_settings` | `SettingDao` |
| `UC-32`, `UC-33` | Prestasi Siswa (Opsional) | `achievements`, `students` | `AchievementDao` |
| `UC-34`, `UC-35` | Mutasi & Kenaikan Kelas (Opsional) | `student_mutations`, `class_enrollments` | `StudentService`, `ClassDao` |
| `UC-36`, `UC-37` | Backup & Log Audit (Opsional) | `audit_logs`, file system eksternal | `BackupUtil`, `AuditService` |

---

## 7. Riwayat Perubahan Dokumen

| Versi | Perubahan |
| --- | --- |
| 0.1 | Draf perancangan sistem awal: Definisi arsitektur layered MVC desktop Java, perancangan ERD relasional lengkap, kamus data 19 tabel fisik, struktur package kode proyek, class diagram inti, 3 diagram sekuens proses kritis, kerangka antarmuka desktop, dan matriks ketertelusuran |
| 0.2 | Penetapan resmi SQLite sebagai mesin basis data tunggal (standalone), penyesuaian aturan tipe data SQLite (INTEGER AUTOINCREMENT, CHECK constraint), dan pengesahan status dokumen desain menjadi Disetujui |
| 0.3 | Penyelarasan komponen status bar footer pada perancangan antarmuka: menggabungkan status operasional aplikasi (Siap/Ready) dan status koneksi database SQLite, serta meniadakan penanda batas sesi aktif |
