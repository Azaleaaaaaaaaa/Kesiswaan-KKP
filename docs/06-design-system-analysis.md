# Dokumen Analisis Sistem Desain Antarmuka (UI Design Reference Analysis)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java Desktop

| | |
| --- | --- |
| **Tahap SDLC** | 3 & 4. Perancangan & Penyelarasan Antarmuka Pengguna |
| **Sumber Acuan** | Berkas pada folder `Design Reference/` (`DESIGN.md`, `app-styles.css`, `Login CSS.css`) |
| **Status Dokumen** | **Selesai Dianalisis - Menunggu Konfirmasi Pengguna** |

---

## 1. Ringkasan Eksekutif Hasil Analisis

Berkas referensi pada folder `Design Reference/` menetapkan arah visual **Corporate Modern with Soft Neomorphism and Tonal Layering** khusus untuk aplikasi desktop administrasi sekolah kejuruan (SMK Tanjung Priok 2). 

Pendekatan ini menggabungkan kecepatan, densitas data, dan keandalan navigasi keyboard aplikasi Java Swing desktop dengan estetika modern bergaya *cloud-native dashboard* (Tailwind CSS v4 & FlatLaf).

---

## 2. Struktur Tata Letak Dashboard (*Layout Architecture*)

Berdasarkan `DESIGN.md` dan utilitas pada `app-styles.css` (kelas grid 12 kolom `lg:grid-cols-12`, `lg:col-span-8`, `lg:col-span-4`, `w-64`, `h-[96vh]`):

```
+---------------------------------------------------------------------------------------------------+
|  TOP UTILITY BAR (H: 56-64px)                                                                     |
|  [Logo & Identitas Sekolah]   [Pill Search Box (Cari Siswa/NIS)]   [T.A. 2026/2027] [Profile Chip]|
+-------------------+---------------------------------------------------------------+---------------+
| SIDEBAR RAIL      | MAIN OPERATIONAL BOARD (8 Kolom / Fluid Area)                 | AGENDA & STAT |
| (W: 240px Fixed)  |                                                               | (4 Kolom /    |
| Warna: #0F174A    | 1. Hero Welcome Card (Nama User, Peran, Jam Operasional)      |  W: 320-360px)|
|                   | 2. Grid Kartu Metrik KPI (3-5 Kartu Ringkasan):               |               |
| * Dashboard       |    - Total Siswa Aktif (Indigo)                               | * Jadwal &    |
| * Data Siswa      |    - Presensi Hari Ini % (Emerald)                            |   Timeline    |
| * Data Guru/Wali  |    - Poin Pelanggaran Aktif (Rose)                            |   Presensi    |
| * Rombel Kelas    |    - Kasus Konseling BK Terbuka (Amber)                       | * Antrean     |
| * Presensi Harian |                                                               |   Tindakan    |
| * Kedisiplinan/BK | 3. Panel Konten Operasional Aktif:                            |   Sanksi /    |
| * Aspirasi Siswa  |    - Tabel Siswa / Guru (FlatLaf JTable, Zebra Striping)      |   Panggilan   |
| * Laporan/Ekspor  |    - Tombol Aksi Cepat (Tambah Siswa, Rekap Presensi)         |   Ortu        |
|                   |                                                               |               |
| [v1.0 - Logout]   |                                                               |               |
+-------------------+---------------------------------------------------------------+---------------+
| STATUS BAR FOOTER (H: 30px) - Status: Siap | SQLite Connected | Jam Digital Realtime WIB          |
+---------------------------------------------------------------------------------------------------+
```

---

## 3. Pemetaan Palet Warna (*Color Token Mapping*)

Seluruh variabel warna pada `app-styles.css` (`:root`) dan `DESIGN.md` dipetakan secara presisi ke konstanta Java `UiTheme.java`:

| Token Desain CSS | Kode HEX | Peruntukan pada Java Swing Desktop |
| --- | --- | --- |
| `--color-sidebar` / `Secondary` | `#0F174A` | Latar belakang bilah navigasi kiri (*Sidebar Rail*) |
| `--color-primary` / `Primary` | `#4353FF` | Tombol utama, item menu aktif (*selected pill*), indikator fokus |
| `--color-primary-dark` | `#2333E7` | Efek *pressed state* pada tombol utama |
| `--color-canvas` | `#DCE2F5` / `#EEF1FA` | Latar belakang dasar jendela aplikasi (*Desktop Canvas Pane*) |
| `--color-surface-card` | `#FFFFFF` | Latar belakang kartu kontainer, modal pop-up, dan badan tabel |
| `--color-card-border` | `#E2E7F5` | Garis pembatas kartu (*1px soft stroke border*) |
| `--color-on-surface` | `#181C22` | Teks judul utama dan nilai data primer |
| `--color-on-surface-variant` | `#454556` | Teks sekunder, label tabel, dan deskripsi |
| `--color-success` (`emerald`) | `#10B981` | Indikator presensi hadir, siswa aktif, badge status selesai |
| `--color-warning` (`amber`) | `#F59E0B` | Status presensi izin/sakit, peringatan ambang batas poin |
| `--color-error` (`rose`) | `#EF4444` / `#BA1A1A` | Pelanggaran disiplin berat, absensi alpa, tombol hapus data |
| `text-[#9AA5D4]` | `#9AA5D4` | Teks & ikon menu sidebar dalam kondisi tidak aktif (*inactive*) |

---

## 4. Tipografi & Ikonografi

1. **Tipografi (*Plus Jakarta Sans*)**:
   - `Display / Headline` (20px - 24px, Bold): Judul modul dan kartu sambutan.
   - `Section / Card Title` (14px - 16px, SemiBold): Judul kartu metrik dan header tabel.
   - `Data / Body` (12px - 13px, Regular): Isi sel tabel (NIS, Nama, NIP) dengan perataan vertikal optimal.
   - `Numeric Monospace`: Angka metrik dan tanggal menggunakan `tabular-nums` agar sejajar rapi.

2. **Ikonografi (*Material Symbols SVG Vector*)**:
   - Menu Sidebar: `dashboard`, `school` (Siswa), `badge` (Guru), `meeting_room` (Kelas), `calendar_today` (Presensi), `gavel` (Pelanggaran), `support_agent` (BK), `chat` (Feedback), `print` (Laporan).
   - Aksi Toolbar: `add` (Tambah), `edit` (Ubah), `delete` (Hapus), `search` (Pencarian), `filter_list` (Filter), `refresh` (Segarkan Data).

---

## 5. Spesifikasi Komponen Khusus (*Swing Component Blueprint*)

### 5.1 Bilah Navigasi Kiri (*Sidebar Rail - 240px*)
* Berlatar *Deep Navy* `#0F174A`.
* Header atas memuat lencana sekolah SMK Tanjung Priok 2 dan teks "Kesiswaan App".
* Item menu menggunakan tombol bergaya pill melengkung:
  * **Aktif (*Selected*)**: Latar `#4353FF`, ikon dan teks putih tebal, dengan bayangan lembut `shadow-[#4353FF]/30`.
  * **Nonaktif (*Normal*)**: Latar transparan, teks `#9AA5D4`, hover latar `#FFFFFF` transparan 10% (`hover:bg-white/10`).
* Footer sidebar memuat info versi sistem dan tombol Keluar (*Logout*).

### 5.2 Kartu Metrik KPI (*Metric Indicator Cards*)
* Kontainer membulat 16px (`rounded-2xl`), latar putih `#FFFFFF`, bergaris tepi `#E2E7F5` dan berbayang lembut.
* Setiap kartu memiliki ikon berwarna di dalam kotak membulat lembut (*tinted container*), angka ringkasan besar berbobot *Bold* (misal: "842 Siswa"), serta label deskripsi di bawahnya.

### 5.3 Tabel Data Modern (*FlatLaf JTable*)
* Menggantikan tabel standar Java Swing yang kaku dengan spesifikasi:
  * Tinggi baris (*row height*) 38px–40px agar data bernapas lega.
  * Header tabel berlatar `#F0F3FC` dengan font tebal 12px dan garis pemisah halus.
  * Baris data bergantian (*alternating zebra rows*) antara `#FFFFFF` dan `#F8F9FF`.
  * Seleksi baris beraksen `#EEF1FA` dengan teks tetap kontras.
  * Kolom status berupa *Badge/Pill* warna (misal: badge hijau untuk "Aktif", badge abu-abu untuk "Alumni").

### 5.4 Bilah Pencarian & Toolbar (*Instant Search & Filter*)
* Input pencarian berbentuk *pill* penuh (radius 9999px) dengan ikon kaca pembesar di sisi kiri dan placeholder samar.
* Tombol aksi primer ("+ Tambah Siswa") berbentuk *pill* berlatar `#4353FF` dengan teks putih dan ikon plus.

---

## 6. Rencana Integrasi ke dalam Kode Proyek

1. **Pembaruan [UiTheme.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/component/UiTheme.java)**:
   - Menambahkan konstanta warna dari `app-styles.css` (`SIDEBAR_BG = #0F174A`, `SIDEBAR_TEXT_MUTED = #9AA5D4`, `COLOR_SUCCESS = #10B981`, `COLOR_WARNING = #F59E0B`, `CARD_BORDER = #E2E7F5`, dll).
   - Menambahkan helper pembentukan tabel FlatLaf bergaya modern (`UiTheme.styleTable(JTable table)`).

2. **Penyempurnaan [MainLayoutFrame.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java)**:
   - Mengganti gaya sidebar lama menjadi Sidebar Rail presisi 240px `#0F174A`.
   - Mengintegrasikan Top Utility Bar dengan profil chip pengguna dan jam.
   - Menerapkan mekanisme penggantian panel konten secara dinamis (*Dynamic CardLayout*).

3. **Penerapan pada Sprint 2 (Modul Data Siswa, Guru, & Kelas)**:
   - Membuat `StudentPanel`, `TeacherPanel`, dan `ClassRoomPanel` yang langsung mewarisi styling kartu, toolbar pill, dan tabel modern di atas.
