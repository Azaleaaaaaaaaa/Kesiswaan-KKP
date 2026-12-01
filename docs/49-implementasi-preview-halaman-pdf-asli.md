# Laporan Implementasi Pratinjau Halaman PDF Asli (Opsi 2 — WYSIWYG PDF Viewer)

- **Tanggal Implementasi**: 1 Desember 2026
- **Referensi Perancangan**: `docs/48-perancangan-preview-halaman-pdf-asli.md`
- **Status Build & Pengujian**: `mvn clean package` — **BUILD SUCCESS** (**67/67 unit tests PASS**, `0 Failures, 0 Errors, 0 Skipped`)
- **Artefak Fat JAR**: `target/kesiswaan-app-1.0.0.jar` *(sudah menyertakan `pdfbox-2.0.31` & `fontbox-2.0.31`)*

---

## 1. Pembersihan Kode Opsi 1 yang Di-*reject*

Seluruh berkas pratinjau berbasis tabel (`JTable`) dari Opsi 1 telah dihapus bersih:
- `ReportPreviewData.java` *(dihapus)*
- `ReportPreviewBuilder.java` *(dihapus)*
- `ReportPreviewDialog.java` *(dihapus)*
- `ReportPreviewTest.java` *(dihapus)*

---

## 2. Komponen Baru yang Diterapkan (`PdfPreviewDialog.java`)

Lokasi: `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/PdfPreviewDialog.java`

Fitur utama yang diimplementasikan:
1. **Perenderan Halaman Kertas PDF Asli (*WYSIWYG*)**:
   - Dokumen dibuat ke berkas sementara (`kkp_pdf_preview_*.pdf`) menggunakan `PdfReportGenerator` atau `PdfLetterGenerator` asli, lalu setiap halamannya dirender dengan `org.apache.pdfbox.rendering.PDFRenderer` (`ImageType.RGB`).
   - Menampilkan kop surat resmi SMK Tanjung Priok 2, judul dokumen, orientasi kertas A4 Portrait maupun A4 Landscape asli, tabel cetakan, dan blok tanda tangan pejabat di atas kanvas gelap (`#1E293B`) dengan efek kertas berbayang (*drop shadow*).
2. **Navigasi Halaman & Kontrol Zoom Vektor**:
   - Navigasi halaman `◀` / `▶` dengan indikator `Hal. X / Y` yang tersinkronisasi dua arah dengan posisi gulir (*continuous vertical scroll*).
   - Kontrol zoom tajam berbasis re-render DPI vektor (`50%`, `75%`, `100%`, `125%`, `150%`, `175%`, tombol `Reset`, serta pintasan keyboard `Ctrl + +`, `Ctrl + -`, `Ctrl + 0`, dan `Esc`).
3. **Unduh PDF & Excel Sekaligus + Bebas Kunci Berkas Windows**:
   - `PDDocument` langsung ditutup setelah proses render ke memori selesai sehingga berkas sementara tidak terkunci di Windows.
   - Tombol **Unduh PDF Resmi (.pdf)** menyalin langsung berkas yang sedang tampil (`Files.copy` — 100% identik dengan pratinjau).
   - Tombol **Unduh Excel (.xlsx)** tersedia berdampingan pada seluruh laporan yang mendukung format spreadsheet, dan otomatis disembunyikan pada dokumen khusus PDF (Surat Peringatan / Panggilan Orang Tua).
   - Berkas sementara dihapus otomatis ketika dialog ditutup (`dispose()` / `windowClosed`).

---

## 3. Cakupan Integrasi (Opsi A — Seragam di Seluruh Tombol Cetak PDF & Ekspor Excel)

1. **`ReportPanel.java`** *(Pusat Pelaporan Eksekutif)*:
   - Laporan Induk Data Kesiswaan (`LAP-02` — A4 Landscape)
   - Laporan Rekapitulasi Presensi (`LAP-03` — A4 Portrait)
   - Laporan Kedisiplinan, Poin & Sanksi (`LAP-04` — Multi-bagian)
   - Laporan Statistik Layanan BK (`LAP-05`)
   - Laporan Detail Kasus BK & Kedisiplinan (`LAP-05B` — A4 Landscape)
   - Laporan Rekapitulasi Aspirasi & Usulan Sekolah (`LAP-06` — A4 Landscape)
2. **`FeedbackPanel.java`** *(Kotak Aspirasi)*:
   - Laporan Rekapitulasi Aspirasi Siswa (PDF & Excel)
   - Laporan Rekapitulasi Usulan & Aspirasi Guru (PDF & Excel)
3. **`ParentNoticeDialog.java`** *(Penerbitan Surat Kedisiplinan)*:
   - Surat Peringatan Siswa (SP 1 & SP 2) dan Surat Panggilan Orang Tua (SP 1, SP 2, SP 3)

---

## 4. Verifikasi Otomatis (`PdfPreviewTest.java`)

Pengujian unit pada `src/test/java/id/sch/smktanjungpriok2/kesiswaan/PdfPreviewTest.java` memverifikasi:
- Perenderan PDF A4 Landscape (`lebar > tinggi`) dan A4 Portrait (`tinggi > lebar`) menghasilkan `BufferedImage` yang valid.
- Instansiasi `PdfPreviewDialog` menghitung jumlah halaman dengan benar dan menghapus berkas sementara secara otomatis saat `dispose()`.
- Perenderan dokumen resmi Surat Peringatan 1 (`PdfLetterGenerator`) berjalan tanpa error.
