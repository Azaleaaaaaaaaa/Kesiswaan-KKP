# Perancangan Fitur Pratinjau Halaman PDF Asli (Opsi 2 — WYSIWYG PDF Viewer)

- **Tanggal**: 1 Desember 2026
- **Status**: Menggantikan rancangan Opsi 1 (`docs/46-perancangan-fitur-preview-laporan.md` & `docs/47-implementasi-fitur-preview-laporan.md` yang di-*reject*)
- **Pendekatan Terpilih**: **Opsi 2 — Pratinjau Halaman PDF Asli (*WYSIWYG Page Renderer* dengan Apache PDFBox)**

---

## 1. Tujuan Perubahan

Mengganti dialog pratinjau berbasis tabel (`JTable`) dari Opsi 1 menjadi **penampil halaman dokumen PDF asli (*WYSIWYG Print Preview*)** di dalam aplikasi. Dengan pendekatan ini, sebelum berkas diunduh ke komputer pengguna, pengguna melihat langsung lembaran kertas laporan lengkap dengan:
- **Kop Surat Resmi SMK Tanjung Priok 2**
- **Judul Laporan, Parameter Filter, dan Tanggal Cetak**
- **Orientasi Kertas Asli** (A4 Portrait maupun A4 Landscape sesuai jenis laporan)
- **Tabel Cetakan Resmi** (termasuk laporan multi-bagian seperti Kedisiplinan & Surat Peringatan/Panggilan Orang Tua)
- **Blok Tanda Tangan Resmi Pejabat / Kepala Sekolah**

---

## 2. Arsitektur Teknis & Dependency

### 2.1 Penambahan Pustaka Perender PDF (`pom.xml`)
Menambahkan dependency **Apache PDFBox `2.0.31`** yang stabil dan kompatibel penuh dengan Java 17 serta `maven-shade-plugin`:
```xml
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>2.0.31</version>
</dependency>
```

### 2.2 Alur Kerja Sistem (Temp PDF → Render → Copy on Save)

```mermaid
flowchart LR
    A["Klik Cetak / Ekspor Laporan"] --> B["Validasi RBAC & Ambil Data"]
    B --> C["Generate PDF Asli ke Berkas Sementara (Temp File)"]
    C --> D["Render Halaman PDF ke Gambar Tajam via PDFBox"]
    D --> E["Tampilkan PdfPreviewDialog (Kop, Tabel, TTD Asli)"]
    E --> F{"Aksi Pengguna"}
    F -->|"Unduh PDF"| G["Salin Berkas Temp ke Lokasi Pilihan (Identik 100%)"]
    F -->|"Unduh Excel"| H["Ekspor Spreadsheet (.xlsx) ke Lokasi Pilihan"]
    F -->|"Tutup Dialog"| I["Hapus Berkas Sementara Otomatis"]
```

Keunggulan arsitektur ini:
1. **100% Akurat (*Byte-for-Byte Identical*)**: Berkas yang disimpan saat menekan **Unduh PDF Resmi (.pdf)** disalin langsung (`Files.copy`) dari berkas sementara yang sedang dilihat di layar, tanpa proses *generate* ulang.
2. **Bebas Duplikasi Kode**: Kelas `ReportPreviewBuilder.java` dari Opsi 1 **dihapus seluruhnya**, karena tata letak langsung bersumber dari `PdfReportGenerator` dan `PdfLetterGenerator`.
3. **Bebas Sampah Berkas**: Berkas PDF sementara dibuat di direktori `temp` sistem dan otomatis dihapus saat `PdfPreviewDialog` ditutup (`windowClosed` + `deleteOnExit()`).

---

## 3. Desain Antarmuka `PdfPreviewDialog`

1. **Toolbar Kontrol Atas (Header & Zoom/Page Bar)**
   - **Kiri**: Judul dokumen & badge jumlah halaman (`Total: N Halaman`).
   - **Tengah (Navigasi Halaman)**: Tombol `◀ Sebelumnya`, indikator `Halaman 1 / N`, tombol `Berikutnya ▶`.
   - **Kanan (Kontrol Zoom)**: Tombol `−` (*Zoom Out*), persentase zoom aktif (`75%`, `100%`, `125%`, `150%`), tombol `+` (*Zoom In*), dan tombol `Reset 100%`.

2. **Area Kanvas Kertas Dokumen (Tengah)**
   - Latar belakang abu-abu gelap ala *PDF Reader / Print Preview* (`#1E293B`), sehingga lembaran kertas putih tampak kontras dengan bayangan halus (*drop shadow*).
   - Mendukung **gulir vertikal berkesinambungan (*continuous scroll*)** untuk melihat seluruh halaman dari atas ke bawah dengan nyaman menggunakan *mouse wheel*, sekaligus sinkron dengan tombol navigasi halaman.
   - Perenderan dilakukan secara asinkron ringan (`SwingWorker`) pada DPI tinggi agar teks kop surat, garis tabel, dan tanda tangan terlihat tajam (*crisp*) tanpa membekukan UI.

3. **Footer Aksi Unduh (Bawah)**
   - **`Tutup`** (Menutup pratinjau & membersihkan berkas sementara).
   - **`Unduh Excel (.xlsx)`** *(Ditampilkan pada laporan yang juga memiliki versi Excel; disembunyikan otomatis pada Surat Peringatan / Panggilan Orang Tua yang khusus PDF)*.
   - **`Unduh PDF Resmi (.pdf)`** (Menyimpan dokumen PDF yang sedang tampil ke folder pilihan pengguna).

---

## 4. Daftar Perubahan Berkas

1. **Dihapus (Pembersihan Opsi 1 yang Di-*reject*)**:
   - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPreviewBuilder.java`
   - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPreviewData.java`
   - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPreviewDialog.java`
   - `src/test/java/id/sch/smktanjungpriok2/kesiswaan/ReportPreviewTest.java`

2. **Ditambahkan / Diperbarui (Implementasi Opsi 2)**:
   - `pom.xml`: Menambahkan dependency `org.apache.pdfbox:pdfbox:2.0.31`.
   - `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/PdfPreviewDialog.java`: Komponen *WYSIWYG PDF Viewer* lengkap dengan navigasi halaman, zoom, *paper canvas*, unduh PDF/Excel, dan pembersihan *temp file*.
   - `ReportPanel.java`: Mengarahkan keenam laporan (`LAP-02` s/d `LAP-06`) ke `PdfPreviewDialog`.
   - `FeedbackPanel.java`: Mengarahkan ekspor Laporan Aspirasi Siswa & Guru ke `PdfPreviewDialog`.
   - `ParentNoticeDialog.java`: Mengarahkan cetak Surat Peringatan (SP 1 / SP 2) & Surat Panggilan Orang Tua ke `PdfPreviewDialog`.
   - `src/test/java/id/sch/smktanjungpriok2/kesiswaan/PdfPreviewTest.java`: Unit test otomatis untuk memverifikasi perenderan halaman PDF multi-halaman/landscape/portrait menjadi `BufferedImage` melalui `PDFBox` dan siklus pembersihan berkas sementara.
