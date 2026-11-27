# Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2

Aplikasi desktop manajemen kesiswaan berbasis Java Swing modern (FlatLaf) dan basis data SQLite mandiri (*embedded*), dirancang untuk SMK Tanjung Priok 2 Jakarta Utara.

---

## 📌 Ringkasan Status Pengerjaan (SDLC Progress)

| Tahap SDLC | Status | Catatan |
| --- | --- | --- |
| **Tahap 1: Analisis Kebutuhan** | Selesai | [`docs/01-requirements-v1.1.md`](docs/01-requirements-v1.1.md) |
| **Tahap 2: Analisis Sistem** | Selesai | [`docs/02-analysis.md`](docs/02-analysis.md) |
| **Tahap 3: Perancangan Desain** | Selesai | [`docs/03-design.md`](docs/03-design.md) |
| **Tahap 4 - Sprint 1 (Pondasi & Auth)** | Selesai | 19 tabel SQLite, hash BCrypt, Role-Based Access Control |
| **Tahap 4 - Sprint 2 (Data Induk & Akun)** | Selesai | Siswa, Guru, Kelas, Jurusan, Manajemen Akun 3 Kolom |
| **Tahap 4 - Sprint 3 (Presensi Harian)** | Selesai | Presensi Harian, Rekap Bulanan, Kalender Visual, Audit Log |
| **Tahap 4 - Sprint 4 (Kedisiplinan & BK)** | Selesai | Sistem Poin, Ambang SP1/SP2/SP3, Cetak Surat PDF 1 Lembar, BK Privat |
| **Tahap 4 - Sprint 5 (Aspirasi, Laporan & Portal Siswa)** | **Selesai** | Kotak Aspirasi Siswa, Ekspor Laporan PDF/Excel, Portal Mandiri Siswa |

Dokumen riwayat kemajuan implementasi real-time: [`docs/04-implementation-progress.md`](docs/04-implementation-progress.md).

---

## 🚀 Panduan Membuka & Menjalankan di Perangkat Baru

### 1. Prasyarat Sistem
* **Java Development Kit (JDK) 17** atau versi LTS yang lebih baru (Temurin, Oracle, atau OpenJDK).
* Tidak wajib menginstal Maven global di OS karena proyek sudah menyertakan **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

### 2. Menjalankan Aplikasi
Buka terminal (PowerShell / Command Prompt) di folder proyek ini:

```powershell
# Jalankan langsung dari source code:
.\mvnw.cmd exec:java

# Atau jalankan file Fat JAR yang sudah dikompilasi (jika sudah di-build):
java -jar target/kesiswaan-app-1.0.0.jar
```

### 3. Kredensial Login Bawaan (Default Admin)
* **Username / ID Login:** `admin`
* **Kata Sandi:** `admin123`
* **Peran:** Administrator TU (Akses Penuh)

---

## 🤖 Panduan Melanjutkan Pengerjaan Menggunakan AI Agent (Antigravity / LLM)

Proyek ini telah dikonfigurasi penuh dengan panduan arsitektur dan aturan pengerjaan bertahap:

1. **Aturan Agent (`.agents/rules/rules.md`)**:
   - Memastikan AI agent bekerja satu tahap per giliran sesuai kaidah SDLC.
   - Mengharuskan agent membuat dokumen di `/docs`, merangkum, dan menunggu persetujuan pengguna sebelum menulis kode.
2. **Dokumen Acuan Modul Berikutnya**:
   - Spesifikasi Sprint 3 sudah siap di [`docs/07-sprint-3-attendance-spec.md`](docs/07-sprint-3-attendance-spec.md).

### 💬 Contoh Prompt untuk Rekan Tim Saat Membuka Agent Baru:
Cukup salin dan kirimkan prompt ini ke AI Agent di perangkat rekan:
> *"Halo, kita akan melanjutkan proyek KKP ini. Proyek mengikuti aturan SDLC bertahap di `.agents/rules/rules.md`. Silakan baca ringkasan progres di `docs/04-implementation-progress.md` dan spesifikasi modul berikutnya di `docs/07-sprint-3-attendance-spec.md`. Sekarang saya menyatakan: **disetujui, lanjut implementasi** untuk memulai pengerjaan kode Sprint 3: Modul Presensi Harian."*

---

## 📁 Struktur Direktori Utama

```
KKP/
├── .agents/                    # Konfigurasi & aturan SDLC otomatis untuk AI Agent
│   └── rules/rules.md
├── database/                   # Berkas fisik basis data SQLite lokal
│   └── kesiswaan.db            # Database aktif (memuat data master & user)
├── docs/                       # Dokumentasi lengkap SDLC (Tahap 1 s.d. Tahap 4)
│   ├── 01-requirements-v1.1.md
│   ├── 02-analysis.md
│   ├── 03-design.md
│   ├── 04-implementation-plan.md
│   ├── 04-implementation-progress.md
│   ├── 05-sprint-2-master-data-spec.md
│   ├── 06-design-system-analysis.md
│   └── 07-sprint-3-attendance-spec.md
├── Design Reference/           # Token desain CSS dan pedoman visual
├── src/                        # Kode sumber Java & resources (ikon SVG, DDL schema, seeder)
├── pom.xml                     # Konfigurasi dependensi Maven
├── mvnw & mvnw.cmd             # Maven Wrapper portabel
└── README.md                   # Petunjuk onboarding proyek
```
