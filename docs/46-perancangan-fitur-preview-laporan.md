# Analisis & Perancangan Fitur Pratinjau (Preview) Laporan Sebelum Unduh

- **Tanggal**: 1 Desember 2026
- **Pendekatan Terpilih**: **Opsi 1 — Preview Data Tabel Interaktif dalam Dialog (`ReportPreviewDialog`)** *(tanpa tambahan dependency eksternal)*
- **Modul Terdampak**: Pusat Pelaporan (`ReportPanel`) & Kotak Aspirasi (`FeedbackPanel`)

---

## 1. Latar Belakang & Masalah Saat Ini

Saat ini pada `ReportPanel` dan `FeedbackPanel`, ketika pengguna menekan tombol **Cetak PDF** atau **Ekspor Excel (.xlsx)**:
1. Sistem langsung membuka jendela `JFileChooser` (*Save File*) **sebelum** pengguna melihat isi data hasil saringan (*filter*).
2. Pengguna baru mengetahui apakah filter kelas/bulan/status menghasilkan data yang tepat (atau justru kosong `0 baris`) setelah berkas selesai diunduh dan dibuka di aplikasi eksternal.

Dengan menambahkan tahapan **Pratinjau Laporan (`ReportPreviewDialog`)**, pengguna dapat memeriksa kebenaran data, jumlah baris, dan ringkasan filter terlebih dahulu di dalam aplikasi sebelum memutuskan mengunduh ke **PDF** atau **Excel (.xlsx)**.

---

## 2. Alur Kerja Pengguna (User Flow)

```mermaid
flowchart LR
    A["Pilih Filter di Kartu Laporan"] --> B["Klik Tombol di Kartu Laporan"]
    B --> C["Validasi Hak Akses (RBAC) & Muat Data dari Service"]
    C --> D["Tampilkan ReportPreviewDialog"]
    D --> E{"Keputusan Pengguna"}
    E -->|"Klik Unduh PDF"| F["Pilih Lokasi Simpan (.pdf) & Ekspor"]
    E -->|"Klik Unduh Excel"| G["Pilih Lokasi Simpan (.xlsx) & Ekspor"]
    E -->|"Klik Tutup / Ubah Filter"| A
```

### Perilaku Tombol pada Kartu Laporan
- Saat pengguna mengklik tombol **Cetak PDF** maupun **Ekspor Excel** pada kartu laporan, sistem memvalidasi otorisasi peran (RBAC), mengambil data sesuai filter, lalu membuka **`ReportPreviewDialog`**.
- Tombol format yang diklik pengguna di awal (PDF atau Excel) otomatis diberi fokus utama (*default button*) di footer dialog pratinjau, sementara format lainnya tetap tersedia sehingga pengguna bisa mengunduh PDF sekaligus Excel dari satu jendela pratinjau yang sama tanpa memuat ulang data.

---

## 3. Desain Antarmuka `ReportPreviewDialog`

Dialog modal berukuran responsif (`1080 x 680 px`, *resizable*, dapat diperbesar penuh) dengan struktur tata letak konsisten mengikuti `UiTheme`:

1. **Header Dokumen (Bagian Atas)**
   - Ikon laporan + **Judul Resmi Laporan** (misal: *"LAPORAN REKAPITULASI PRESENSI SISWA SMK TANJUNG PRIOK 2"*).
   - **Subjudul / Ringkasan Filter Aktif** (misal: *"Rombel Kelas: XII RPL 1 | Periode: November 2026 | Dicetak: 2026-12-01"*).
   - **Badge Total Data** di sisi kanan atas (misal: `36 Baris Data` atau `0 Data Ditemukan` berwarna kuning peringatan bila kosong).

2. **Toolbar Pencarian Cepat di Dalam Pratinjau**
   - Kolom input pencarian instan (*client-side `RowFilter`*) untuk mengecek nama/NIS tertentu di dalam hasil pratinjau sebelum diunduh, tanpa mengubah data asli yang akan diekspor.

3. **Area Tabel Pratinjau (Bagian Tengah)**
   - Menggunakan `JTable` *read-only* dengan *zebra striping*, *column sorting* (`AutoCreateRowSorter`), dan *horizontal scroll* otomatis untuk tabel berkolom lebar.
   - **Dukungan Multi-Tab (`JTabbedPane`)**:
     - Untuk laporan 1 tabel (Data Siswa, Presensi, Statistik BK, Detail BK, Aspirasi): langsung menampilkan 1 tabel bersih.
     - Untuk **Laporan Kedisiplinan (`LAP-04`)** yang memiliki 2 bagian: menampilkan 2 tab persis seperti lembar laporan resminya:
       - **Tab 1**: *Riwayat Kejadian Pelanggaran*
       - **Tab 2**: *Rekapitulasi Saldo Poin & Ambang Sanksi*
   - Jika hasil kueri kosong (`0 baris`), menampilkan informasi yang jelas bahwa tidak ada data untuk filter tersebut (tombol unduh tetap aktif bila pengguna memang membutuhkan cetakan laporan nihil resmi).

4. **Footer Aksi Ekspor (Bagian Bawah)**
   - Sisi kiri: Keterangan singkat *"Periksa kesesuaian data di atas sebelum menyimpan dokumen resmi."*
   - Sisi kanan (3 tombol):
     - **`Tutup`** (Sekunder — menutup pratinjau untuk mengubah filter)
     - **`Unduh Excel (.xlsx)`** (Hijau `UiTheme.SUCCESS` — memicu `JFileChooser` simpan Excel)
     - **`Unduh PDF Resmi (.pdf)`** (Biru `UiTheme.PRIMARY` — memicu `JFileChooser` simpan PDF)

---

## 4. Pemetaan Kolom Pratinjau Seluruh Laporan

Kolom pratinjau diselaraskan 1:1 dengan kolom pada `ExcelReportGenerator` dan `PdfReportGenerator`:

| Kode | Nama Laporan | Tab / Tabel di Preview | Kolom Tabel Pratinjau |
|---|---|---|---|
| **LAP-02** | Master Data Kesiswaan | 1 Tabel | `No`, `NIS`, `NISN`, `Nama Lengkap Siswa`, `L/P`, `Kelas`, `Tempat, Tgl Lahir`, `Agama`, `Nama Orang Tua`, `No. HP Ortu`, `Status` |
| **LAP-03** | Rekapitulasi Presensi | 1 Tabel | `No`, `NIS`, `Nama Siswa`, `Hadir (H)`, `Sakit (S)`, `Izin (I)`, `Alpa (A)`, `Total Hari`, `% Kehadiran`, `Keterangan` |
| **LAP-04** | Kedisiplinan, Poin & Sanksi | **2 Tab** | **Tab 1**: `No`, `Tanggal`, `Waktu`, `NIS`, `Nama Siswa`, `Kelas`, `Jenis Pelanggaran`, `Tingkat`, `Poin`, `Guru Pelapor`, `Status Sanksi`<br>**Tab 2**: `No`, `NIS`, `Nama Siswa`, `Kelas`, `Jumlah Pelanggaran`, `Total Akumulasi Poin`, `Status Ambang Sanksi`, `Kejadian Terakhir` |
| **LAP-05** | Statistik Layanan BK | 1 Tabel | `No`, `Kategori Permasalahan Konseling`, `Total Kasus`, `Kasus Baru`, `Dalam Pendampingan`, `Terselesaikan` |
| **LAP-05B** | Detail Kasus BK & Pelanggaran | 1 Tabel | `No`, `Tanggal Kasus/Sesi`, `NIS`, `Nama Siswa`, `Kelas`, `Kategori Pelanggaran`, `Pelanggaran / Masalah Konseling`, `Poin`, `Konselor / Penangan`, `Status Penanganan` |
| **LAP-06** | Rekapitulasi Aspirasi Sekolah | 1 Tabel | `No`, `Waktu Kirim`, `Tipe Pengirim`, `NIS/NIP`, `Nama Pengirim`, `Kelas / Peran`, `Kategori Usulan`, `Subjek Usulan`, `Uraian Aspirasi`, `Status`, `Jml Balasan`, `Balasan Terakhir`, `Penanggap` |

---

## 5. Arsitektur Kelas & Struktur Kode

Agar ukuran `ReportPanel.java` (saat ini 973 baris) dan `FeedbackPanel.java` (980 baris) **tetap ramping dan tidak melewati batas 1.000 baris** sesuai rekomendasi Code Review sebelumnya, seluruh logika pratinjau dipisahkan ke dalam komponen modular baru di paket `id.sch.smktanjungpriok2.kesiswaan.ui.report`:

1. **`ReportPreviewData.java` *(Model UI Baru)***
   - Menyimpan metadata pratinjau: `reportTitle`, `filterSummary`, `defaultFileName`, `List<SheetData> sheets` (masing-masing berisi `sheetTitle`, `String[] columns`, `List<Object[]> rows`), serta callback `ExportAction onExportPdf` dan `ExportAction onExportExcel`.
2. **`ReportPreviewBuilder.java` *(Mapper Baru)***
   - Method statis murni (*pure mapper*) untuk mengonversi `List<Student>`, `List<AttendanceSummary>`, `List<Violation>` + `List<StudentDisciplineSummary>`, `List<CounselingCategoryStat>`, `List<CounselingDetailItem>`, dan `List<Feedback>` menjadi objek `ReportPreviewData` (mudah diuji secara otomatis lewat JUnit tanpa harus membuka dialog GUI).
3. **`ReportPreviewDialog.java` *(Komponen Dialog Swing Baru)***
   - Menampilkan `ReportPreviewData`, menangani pencarian cepat, multi-tab tabel, pemilihan lokasi simpan `JFileChooser`, eksekusi `onExportPdf` / `onExportExcel`, dan konfirmasi *"Buka berkas sekarang?"*.
4. **Integrasi Ringan di `ReportPanel.java` & `FeedbackPanel.java`**
   - Mengganti pemanggilan `chooseOutputFile(...)` langsung di awal menjadi pemanggilan `ReportPreviewDialog.showPreview(...)` sehingga kode di kedua panel tetap bersih.

---

## 6. Rencana Pengujian & Verifikasi

1. **Unit Test Baru (`ReportPreviewBuilderTest.java`)**:
   - Memverifikasi konversi data ke struktur kolom & baris untuk keenam jenis laporan (`LAP-02` s/d `LAP-06`), termasuk skenario 2 tab pada `LAP-04` dan skenario data kosong (`0 baris`).
   - Memastikan instansiasi `ReportPreviewDialog` berjalan tanpa error di mode pengujian.
2. **Regresi Penuh (`mvn clean package`)**:
   - Memastikan seluruh **66+ unit test** yang sudah ada tetap lulus (`0 Failures, 0 Errors`) dan otorisasi RBAC (`Wali Kelas`, `Guru BK`, `Admin`, `Kepala Sekolah`, `Guru`) tetap terjaga penuh.
   - Membangun ulang berkas Fat JAR `target/kesiswaan-app-1.0.0.jar` tanpa menambah dependency eksternal apa pun.

---

## 7. Keputusan yang Perlu Dikonfirmasi Sebelum Implementasi

1. **Cakupan Panel**: Apakah fitur preview ini diterapkan pada **Pusat Pelaporan (`ReportPanel`) sekaligus tombol ekspor Laporan Aspirasi di `FeedbackPanel`** *(direkomendasikan agar konsisten)*, atau cukup di **`ReportPanel` saja**?
2. **Pemicu Tombol**: Apakah setuju ketika tombol **Cetak PDF** / **Ekspor Excel** diklik, sistem langsung membuka **Dialog Preview** terlebih dahulu (dengan tombol unduh di dalam dialog)?
