# Dokumen Rencana Implementasi (Implementation Plan)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Versi** | 1.0 |
| **Tahap SDLC** | 4. Implementasi (Rencana & Spesifikasi Konstruksi) |
| **Acuan** | SRS v1.1 (`01-requirements-v1.1.md`), Analisis v0.4 (`02-analysis.md`), Desain v0.3 (`03-design.md`) |
| **Status** | Menunggu Persetujuan Implementasi |

> **Tujuan Dokumen.** Dokumen ini menjembatani dokumen perancangan sistem (*System Design*) menuju eksekusi penulisan kode program (*coding/construction*). Dokumen ini menetapkan spesifikasi konfigurasi Maven, manajemen dependensi, struktur direktori proyek, tahapan sprint pengerjaan kode, serta panduan kompilasi dan distribusi aplikasi.

---

## 1. Lingkungan Pengembangan dan Perkakas (Development Environment)

### 1.1 Spesifikasi Platform
* **Bahasa Pemrograman:** Java SE (Target source/target bytecode: Java 17 LTS / kompatibel dengan Java runtime yang terpasang di komputer pengembang).
* **Build Automation Tool:** **Apache Maven** (`pom.xml`) dilengkapi dengan **Maven Wrapper (`mvnw` / `mvnw.cmd`)** untuk memastikan proyek dapat dikompilasi dan dijalankan tanpa ketergantungan instalasi Maven global di OS.
* **Basis Data:** **SQLite 3** (`database/kesiswaan.db`) mandiri (*embedded/standalone*).
* **Look and Feel GUI:** **FlatLaf** (Flat Dark/Light Look and Feel modern untuk Java Swing).

### 1.2 Rencana Daftar Dependensi (`pom.xml`)
Seluruh pustaka pihak ketiga diunduh otomatis dari Maven Central Repository:

| Library / Artefak | Group ID | Versi | Fungsi & Kegunaan |
| --- | --- | --- | --- |
| **SQLite JDBC Driver** | `org.xerial` : `sqlite-jdbc` | `3.45.2.0` | Driver konektor JDBC untuk basis data SQLite |
| **FlatLaf** | `com.formdev` : `flatlaf` | `3.4.1` | Tema UI desktop modern (UI bersih, responsif, sudut membulat) |
| **FlatLaf Extras** | `com.formdev` : `flatlaf-extras` | `3.4.1` | Dukungan ikon SVG dan komponen estetika antarmuka |
| **jBCrypt** | `org.mindrot` : `jbcrypt` | `0.4` | Hashing aman satu arah untuk kata sandi akun pengguna |
| **Apache POI** | `org.apache.poi` : `poi-ooxml` | `5.2.5` | Ekspor rekapitulasi data siswa & presensi ke format Microsoft Excel (`.xlsx`) |
| **iText Core / OpenPDF** | `com.github.librepdf` : `openpdf` | `1.3.40` | Pembuatan dokumen cetak resmi PDF (Surat Panggilan Ortu, Laporan Kesiswaan) ber-kop surat |
| **SLF4J Simple** | `org.slf4j` : `slf4j-simple` | `2.0.12` | Pencatatan log sistem (*logging framework*) |

### 1.3 Plugin Maven Esensial
* **`maven-compiler-plugin` (v3.12.1):** Mengatur target kompilasi bytecode Java 17.
* **`exec-maven-plugin` (v3.2.0):** Menjalankan aplikasi langsung dari terminal (`mvn exec:java`).
* **`maven-shade-plugin` (v3.5.2):** Mengemas seluruh kode dan dependensi menjadi satu file mandiri **Executable Fat JAR** (`kesiswaan-app-1.0.jar`) yang siap dijalankan di komputer sekolah hanya dengan klik dua kali (*double-click*).

---

## 2. Struktur Direktori Proyek (*Standard Maven Project Structure*)

Struktur proyek mengikuti standar konvensi Maven dan desain layered MVC pada dokumen `03-design.md`:

```
g:/Kuliahan/KKP/
├── .agents/                                # Konfigurasi agentic assistant & aturan SDLC
├── docs/                                  # Dokumen SDLC (Requirements, Analysis, Design, Plan)
│   ├── 01-requirements-v1.1.md
│   ├── 02-analysis.md
│   ├── 03-design.md
│   └── 04-implementation-plan.md
├── pom.xml                                # Konfigurasi Maven & manajemen dependensi
├── mvnw                                   # Maven Wrapper untuk Linux/macOS
├── mvnw.cmd                               # Maven Wrapper untuk Windows PowerShell/CMD
├── database/                              # Lokasi berkas fisik basis data SQLite
│   └── kesiswaan.db                       # Database runtime (dihasilkan otomatis oleh seeder)
└── src/
    ├── main/
    │   ├── java/
    │   │   └── id/sch/smktanjungpriok2/kesiswaan/
    │   │       ├── Main.java              # Titik masuk utama aplikasi (Main Entry Point)
    │   │       ├── config/                # Konfigurasi koneksi database & sesi login aktif
    │   │       │   ├── DatabaseConfig.java
    │   │       │   └── AppSession.java
    │   │       ├── model/                 # Plain Old Java Objects (POJO / Entitas data)
    │   │       │   ├── User.java
    │   │       │   ├── Student.java
    │   │       │   ├── Teacher.java
    │   │       │   ├── ClassRoom.java
    │   │       │   ├── Attendance.java
    │   │       │   ├── Violation.java
    │   │       │   ├── SanctionAction.java
    │   │       │   ├── Counseling.java
    │   │       │   ├── Feedback.java
    │   │       │   └── SystemSetting.java
    │   │       ├── dao/                   # Antarmuka & Implementasi akses data (PreparedStatements)
    │   │       │   ├── UserDao.java
    │   │       │   ├── StudentDao.java
    │   │       │   ├── TeacherDao.java
    │   │       │   ├── AttendanceDao.java
    │   │       │   ├── ViolationDao.java
    │   │       │   ├── CounselingDao.java
    │   │       │   ├── FeedbackDao.java
    │   │       │   └── SettingDao.java
    │   │       ├── service/               # Logika bisnis, validasi, kalkulasi poin & ambang batas
    │   │       │   ├── AuthService.java
    │   │       │   ├── StudentService.java
    │   │       │   ├── AttendanceService.java
    │   │       │   ├── DisciplineService.java
    │   │       │   ├── CounselingService.java
    │   │       │   └── FeedbackService.java
    │   │       ├── util/                  # Utilitas keamanan, tanggal, ekspor file PDF/Excel
    │   │       │   ├── SecurityUtil.java
    │   │       │   ├── DateUtil.java
    │   │       │   ├── ExcelExporter.java
    │   │       │   └── PdfReportGenerator.java
    │   │       └── ui/                    # Komponen tampilan antarmuka (Java Swing + FlatLaf)
    │   │           ├── component/         # Komponen reusable (Navbar, Sidebar, Statusbar, Card)
    │   │           ├── auth/              # Form Login & Dialog Ubah Password
    │   │           ├── dashboard/         # Dashboard Multi-Peran (Admin, Guru, Wali, BK, Siswa)
    │   │           ├── student/           # Pengelolaan Data Induk Siswa
    │   │           ├── attendance/        # Form Input Presensi & Tabel Rekap Harian/Bulanan
    │   │           ├── violation/         # Form Catat Pelanggaran & Cetak Surat Sanksi
    │   │           ├── counseling/        # Form Konseling Privat Khusus Guru BK
    │   │           ├── feedback/          # Form Kirim Saran Siswa & Kotak Masuk Moderasi
    │   │           └── report/            # Dialog Pratinjau & Cetak Laporan
    │   └── resources/
    │       ├── database/
    │       │   ├── schema.sql             # Skrip DDL 19 tabel fisik basis data SQLite
    │       │   └── seeder.sql             # Data inisialisasi awal (Akun Admin default, data master)
    │       ├── icons/                     # Aset ikon aplikasi (.svg / .png)
    │       └── reports/                   # Template surat & kop dokumen resmi
    └── test/
        └── java/                          # Unit test pengujian logika bisnis kritis
```

---

## 3. Rencana Eksekusi Implementasi Bertahap (*Sprint Roadmap*)

Pengerjaan kode aplikasi dibagi ke dalam tahapan modul berurutan agar dapat diuji secara bertahap:

### Sprint 1: Fondasi Proyek, Basis Data, & Autentikasi (Pondasi Inti)
1. Inisialisasi berkas `pom.xml` dan skrip `mvnw` (Maven Wrapper).
2. Pembuatan skrip DDL basis data `schema.sql` (19 tabel sesuai rancangan `03-design.md`) dan `seeder.sql` (akun admin awal, data jurusan, kategori pelanggaran standar).
3. Implementasi `DatabaseConfig.java` (koneksi JDBC SQLite otomatis membuat berkas `.db` dan mengeksekusi skema jika belum ada).
4. Implementasi utilitas keamanan `SecurityUtil.java` (enkripsi hash BCrypt).
5. Implementasi `UserDao` dan `AuthService` (fungsi login, verifikasi peran, catat sesi aktif, dan ubah password).
6. Implementasi GUI: `LoginForm.java` dan `MainLayoutFrame.java` (kerangka antarmuka dengan Sidebar dinamis per peran dan Status Bar footer terpadu).

### Sprint 2: Modul Data Induk & Manajemen Pengguna (Master Data)
1. Model & DAO untuk entitas `Department`, `ClassRoom`, `AcademicYear`, `Teacher`, dan `Student`.
2. Implementasi antarmuka kelola data guru dan penugasan wali kelas.
3. Implementasi antarmuka kelola data siswa dan riwayat penempatan kelas (*enrollment*).
4. Pengujian filter pencarian data siswa cepat berdasarkan NIS/NISN/Nama.

### Sprint 3: Modul Presensi Harian & Rekapitulasi (Attendance)
1. Model & DAO `AttendanceDao` dengan transaksi per kelas per tanggal.
2. Form entri presensi siswa satu kelas dengan opsi status (Hadir, Sakit, Izin, Alpa).
3. Logika audit jejak pembaruan jika data presensi diedit kembali.
4. Tampilan rekap presensi per periode dan per siswa.

### Sprint 4: Modul Kedisiplinan & Bimbingan Konseling (Discipline & Counseling)
1. Model & DAO `ViolationDao`, `SanctionDao`, dan `CounselingDao`.
2. Form pencatatan pelanggaran siswa dengan pemilihan jenis pelanggaran dan poin otomatis.
3. Logika akumulasi poin otomatis dan pemicu ambang batas sanksi (Surat Peringatan / Panggilan Ortu).
4. Pembuatan cetak template Surat Panggilan Orang Tua (format PDF ber-kop surat).
5. Form bimbingan konseling privat khusus peran Guru BK (*confidential access*).

### Sprint 5: Modul Feedback Siswa & Pelaporan Eksekutif (Feedback & Reporting)
1. Model & DAO `FeedbackDao` dan `FeedbackResponseDao`.
2. Form kirim aspirasi/masukan bagi siswa (dengan kategori dan opsi routing otomatis).
3. Kotak masuk respon feedback bagi Guru/Admin dan form balasan resmi sekolah.
4. Utilitas `ExcelExporter` dan `PdfReportGenerator` untuk laporan rekapitulasi data.

### Sprint 6: Pengemasan, Distribusi, & Pengujian Menyeluruh (Packaging & Hardening)
1. Konfigurasi `maven-shade-plugin` untuk build file executable `.jar`.
2. Pengujian integrasi end-to-end pada runtime Java desktop.
3. Dokumentasi petunjuk instalasi dan pengoperasian bagi pengguna sekolah.

---

## 4. Perintah Operasional (*Build Commands*)

Dengan adanya Maven Wrapper, perintah operasional proyek di terminal PowerShell adalah:

* **Kompilasi proyek:**
  ```powershell
  .\mvnw compile
  ```
* **Menjalankan aplikasi langsung dari kode sumber:**
  ```powershell
  .\mvnw exec:java
  ```
* **Mengemas aplikasi menjadi file JAR mandiri (*Executable Fat JAR*):**
  ```powershell
  .\mvnw clean package
  ```
* **Menjalankan file JAR hasil rilis:**
  ```powershell
  java -jar target/kesiswaan-app-1.0.jar
  ```
