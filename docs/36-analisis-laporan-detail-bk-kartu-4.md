# Analisis Kebutuhan & Perancangan Laporan Detail Kasus Bimbingan Konseling (Kartu Laporan No. 4)

## 1. Konteks & Latar Belakang Masalah

Pada aplikasi Sistem Informasi Kesiswaan SMK Tanjung Priok 2 Jakarta, modul **Pusat Pelaporan Eksekutif Terpadu (`ReportPanel.java`)** menyediakan 4 kartu laporan utama:
1. **Kartu 1:** Laporan Master Data Kesiswaan (`LAP-02`) — Filter Kelas & Status.
2. **Kartu 2:** Laporan Rekapitulasi Presensi (`LAP-03`) — Filter Kelas, Bulan & Tahun.
3. **Kartu 3:** Laporan Kedisiplinan, Poin & Sanksi (`LAP-04`) — Filter Kelas, Tingkat Pelanggaran & Ambang Sanksi.
4. **Kartu 4:** Laporan Statistik Bimbingan Konseling (`LAP-05`) — Saat ini hanya memiliki filter rentang tanggal.

### Temuan Masalah & Kebutuhan Tim Sekolah:
1. **Laporan Kartu 4 Saat Ini Terlalu Agregat (Hanya Angka Statistik):**
   - Saat ini, tombol *Cetak PDF Statistik BK* dan *Ekspor Excel BK* pada Kartu 4 hanya menghasilkan tabel statistik frekuensi per kategori masalah (`Total Kasus`, `Kasus Baru`, `Dalam Proses`, `Selesai`).
   - Dokumen tersebut tidak menyertakan identitas siswa, detail kasus yang ditangani, jenis pelanggaran, maupun poin pelanggaran yang relevan.
2. **Kebutuhan Dokumen Operasional Buku Kasus Siswa (Detailed Report):**
   - Guru BK, Wali Kelas, dan Kepala Sekolah membutuhkan dokumen laporan resmi yang menyajikan **data rinci per siswa**, memuat:
     - **Nama Siswa** dan NIS
     - **Rombel Kelas**
     - **Kategori Pelanggaran / Masalah**
     - **Pelanggarannya / Uraian Masalah**
     - **Poin dari Pelanggarannya** (bobot poin pelanggaran atau saldo akumulasi poin)
     - **Guru Konselor / Pelapor**
     - **Tanggal Kejadian / Sesi**
     - **Status Penanganan Kasus** (`BARU`, `PROSES`, `SELESAI`)
3. **Ketiadaan Filter Kelas pada Kartu 4:**
   - Kartu 4 saat ini tidak memiliki dropdown pemilihan kelas (`cbBkClass`). Pengguna tidak dapat menyaring laporan BK untuk kelas tertentu (misal: hanya kelas `X AKL`).
   - Hal ini juga menghambat integrasi otorisasi `Role.WALI_KELAS`, di mana wali kelas seharusnya dapat mencetak data bimbingan konseling dan pelanggaran khusus rombel binaannya sendiri.

---

## 2. Perbandingan Kebutuhan: Laporan Statistik Agregat vs Laporan Detail

| Aspek | Laporan Statistik BK Saat Ini (Agregat) | Laporan Detail Kasus BK Baru (Detail) |
|---|---|---|
| **Kode Dokumen** | `LAP-05A` (Ringkasan Eksekutif) | `LAP-05B` (Buku Detail Kasus Siswa) |
| **Audiens Utama** | Kepala Sekolah, Rapat Pleno, Yayasan | Guru BK, Wali Kelas, Kepala Sekolah |
| **Tingkat Data** | Makro (Per Kategori Masalah) | Mikro (Per Siswa & Kejadian/Sesi) |
| **Filter Tersedia** | Periode Tanggal | Rombel Kelas, Status Penanganan, Periode Tanggal |
| **Data yang Ditampilkan** | Kategori, Total, Baru, Proses, Selesai | No, Tanggal, NIS, Nama Siswa, Kelas, Kategori Pelanggaran, Pelanggaran, Poin Pelanggaran, Penangan/Konselor, Status Kasus |
| **Tujuan Dokumen** | Evaluasi tren masalah sekolah secara makro | Penanganan kasus nyata, pemanggilan ortu, arsip BK, dan koordinasi dengan wali kelas |

---

## 3. Analisis Struktur Data & Skema Basis Data (Database)

Di basis data SQLite (`kesiswaan.db`), informasi terkait kasus dan kedisiplinan tersimpan pada tabel-tabel berikut:

### 3.1. Tabel `counselings` (Sesi Bimbingan Konseling)
- `student_id`: Referensi ke siswa
- `counselor_teacher_id`: Guru BK yang menangani
- `session_date`: Tanggal sesi
- `problem_category`: Kategori masalah (e.g. *"Kedisiplinan & Perilaku Sekolah"*, *"Bimbingan Pribadi & Emosional"*, dll.)
- `discussion_summary`: Ringkasan pembahasan
- `action_plan`: Rencana aksi
- `status`: `BARU`, `PROSES`, `SELESAI`

### 3.2. Tabel `violations` & `violation_types` (Pelanggaran & Poin)
- `violations.student_id`: Siswa yang melanggar
- `violations.violation_type_id` $\rightarrow$ `violation_types`:
  - `name`: **Pelanggarannya** (e.g. *"Terlambat masuk sekolah > 15 menit"*, *"Merokok di lingkungan sekolah"*)
  - `category`: **Kategori Pelanggaran** (e.g. *"Kedisiplinan Waktu"*, *"Kerapihan"*, *"Norma & Kesusilaan"*)
  - `points`: **Poin dari Pelanggarannya** (e.g. 5, 10, 25, 50 poin)
  - `severity_level`: Tingkat sanksi (`RINGAN`, `SEDANG`, `BERAT`)
- `violations.incident_date`: Tanggal insiden

### 3.3. Desain Model Data Laporan Detail Kasus BK (`CounselingDetailItem`):
Untuk menghasilkan laporan detail yang tepat sasaran sesuai permintaan tim sekolah, kita menyajikan data baris laporan dengan field:
1. `id` / `no`: Nomor urut
2. `eventDate`: Tanggal insiden / sesi
3. `studentNis`: NIS siswa
4. `studentName`: Nama lengkap siswa
5. `className`: Nama rombel kelas
6. `violationCategory`: Kategori Pelanggaran / Masalah (e.g. *"Kedisiplinan Waktu"*, *"Kerapihan"*, *"Perilaku"*)
7. `violationName`: Nama Pelanggaran / Kasus Konseling
8. `points`: Poin Pelanggaran (angka bobot poin)
9. `counselorOrReporter`: Nama guru konselor / pelapor
10. `caseStatus`: Status penanganan (`BARU`, `PROSES`, `SELESAI`)

---

## 4. Perancangan Antarmuka Pengguna (UI) Kartu 4

### 4.1. Penambahan Komponen Filter pada Kartu 4
Form pada Kartu 4 akan disempurnakan dengan susunan rapi:
1. **Rombel Kelas (`cbBkClass`):** Dropdown pilihan kelas (`Semua Rombel Kelas`, `X AKL`, `XI ML`, dsb.).
   - Untuk akun `WALI_KELAS`, otomatis terpilih rombel binaannya dan dinonaktifkan (`setEnabled(false)`), serupa dengan Kartu 3.
2. **Status Kasus (`cbBkStatus`):** Dropdown status penanganan (`SEMUA STATUS`, `BARU`, `PROSES`, `SELESAI`).
3. **Rentang Tanggal:** Checkbox `chkBkDate` dengan `dpBkStart` dan `dpBkEnd` (tetap dipertahankan untuk fleksibilitas pencarian).

### 4.2. Pilihan Desain Tata Letak Tombol Ekspor
Untuk mengakomodasi tombol cetak detail tanpa menghilangkan tombol cetak statistik yang sudah ada, diajukan 3 opsi tata letak:

```
+-------------------------------------------------------------------------------+
| OPSI A (Rekomendasi - Susunan 2 Baris Tombol 2x2):                           |
| Baris 1 (Detail Kasus):    [ Cetak PDF Detail ]     [ Ekspor Excel Detail ]   |
| Baris 2 (Rekap Agregat):   [ Cetak PDF Statistik ]  [ Ekspor Excel Statistik ]|
+-------------------------------------------------------------------------------+
| OPSI B (Segmented / Mode Switcher Radio Button):                              |
| Mode Laporan: (o) Detail Kasus Siswa    ( ) Statistik Agregat                |
| Tombol Ekspor: [ Cetak PDF Laporan ]                [ Ekspor Excel Laporan ]  |
+-------------------------------------------------------------------------------+
| OPSI C (Tombol Utama Detail + Tombol Dropdown/Pop-up Rekap):                  |
| Tombol: [ Cetak PDF Detail Kasus ]                  [ Ekspor Excel Detail ]   |
| Link kecil: [v Unduh Statistik Ringkasan BK]                                 |
+-------------------------------------------------------------------------------+
```

**Kelebihan Opsi A:**
- Sangat jelas dan langsung terlihat oleh pengguna tanpa perlu klik ekstra.
- Tombol baris 1 (Detail) menggunakan warna primer (*Primary Blue* dan *Success Green*), sedangkan baris 2 (Statistik Agregat) dapat menggunakan gaya sekunder yang lebih netral.

---

## 5. Kebijakan Hak Akses & Keamanan Data (Privasi)

Laporan detail menyangkut nama siswa, pelanggaran, dan catatan bimbingan konseling yang bersifat **pribadi dan konfidensial**. Oleh karena itu:

1. **Hak Akses Penuh (Semua Kelas):**
   - `Role.ADMIN`
   - `Role.GURU_BK`
   - `Role.KEPALA_SEKOLAH` (supervisi read-only / cetak laporan)
2. **Hak Akses Terbatas (Kelas Binaan):**
   - `Role.WALI_KELAS` / Guru yang menjadi wali kelas aktif:
     - Hanya boleh mencetak laporan detail kasus untuk **siswa di kelas binaannya**.
     - Filter kelas otomatis terkunci ke kelas binaan.
3. **Hak Akses Guru Pengajar & Guru Piket:**
   - Karena bimbingan konseling bersifat rahasia guru BK, tombol cetak detail pada Kartu 4 disesuaikan:
     - Jika pengguna adalah Guru Pengajar / Piket biasa, tombol cetak detail dibatasi atau hanya diperkenankan mencetak statistik agregat non-konfidensial (konsisten dengan kebijakan privasi pada Kartu 3).

---

## 6. Struktur Kolom Dokumen Resmi (PDF & Excel)

Dokumen **Laporan Detail Kasus & Pelanggaran BK Siswa** akan memiliki format resmi:
- **Kop Surat:** Kop Resmi SMK Tanjung Priok 2 Jakarta lengkap dengan nomor izin dan alamat.
- **Judul:** `LAPORAN DETAIL KASUS KEDISIPLINAN & BIMBINGAN KONSELING SISWA`
- **Sub-judul / Metadata:** Filter Rombel Kelas, Status Penanganan, Periode Tanggal, dan Tanggal Cetak.
- **Tabel Utama (Landscape A4 untuk PDF, Spreadsheet rapi untuk Excel):**

| No | Tgl Sesi / Insiden | NIS | Nama Siswa | Kelas | Kategori Pelanggaran | Pelanggaran / Masalah | Poin | Konselor / Penangan | Status |
|:---:|:---:|:---:|:---|:---:|:---|:---|:---:|:---|:---:|
| 1 | 26/10/2026 | 20240101 | Eka Wibowo | X AKL | Kerapihan | Rambut tidak rapi / diwarnai | 5 | Bu Siti (BK) | SELESAI |
| 2 | 26/10/2026 | 20240105 | Hani Firmansyah | X AKL | Norma & Kesusilaan | Konten tidak pantas | 50 | Pak Ahmad (BK) | PROSES |

- **Blok Tanda Tangan Resmi:**
  - Mengetahui: Kepala Sekolah
  - Koordinator Bimbingan Konseling (BK) / Wali Kelas

---

## 7. Rencana Pengujian (Testing Matrix)

1. **Uji UI Filter Kelas & Status:** Memastikan combobox kelas dan status terisi dengan benar dan sinkron dengan master data.
2. **Uji Penguncian Wali Kelas:** Memastikan akun wali kelas hanya melihat kelasnya dan query terkunci ke kelasnya.
3. **Uji Generate PDF Detail:** Memastikan file PDF terbentuk dengan kop surat, tabel 10 kolom rapi, font jelas, dan halaman landscape proporsional.
4. **Uji Generate Excel Detail (.xlsx):** Memastikan format file Excel dapat dibuka, autosize kolom berfungsi, dan cell styling selaras dengan design system.
5. **Uji Backward Compatibility:** Memastikan tombol cetak statistik agregat lama tetap berfungsi 100% normal tanpa regresi.
