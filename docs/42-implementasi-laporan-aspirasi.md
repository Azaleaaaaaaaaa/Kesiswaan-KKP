# Dokumentasi Implementasi Laporan Rekapitulasi Aspirasi Sekolah (LAP-06)

## 1. Ringkasan Eksekutif

Sesuai dengan persetujuan pengguna untuk melanjutkan implementasi perancangan pada dokumen [41-analisis-dan-perancangan-laporan-aspirasi.md](file:///G:/Kuliahan/KKP/docs/41-analisis-dan-perancangan-laporan-aspirasi.md), telah diselesaikan implementasi menyeluruh untuk **Fitur Pembuatan Laporan Rekapitulasi Aspirasi Sekolah (`LAP-06`)** dalam format **PDF Resmi Ber-kop Surat** dan spreadsheet **Microsoft Excel (.xlsx)**.

Implementasi ini menerapkan kebijakan hak akses ketat (RBAC):
- **HANYA peran Administrator (`ADMIN`) dan Kepala Sekolah (`KEPALA_SEKOLAH`)** yang berhak melihat dan memiliki tombol untuk men-generate/mengekspor laporan ini.
- Seluruh peran lainnya (**Guru Pengajar**, **Guru Piket**, **Wali Kelas**, **Guru BK**, dan **Siswa**) **TIDAK memiliki tombol** ekspor pada antarmuka mereka, dan diblokir secara mutlak pada lapisan logika bisnis dengan pengecualian `SecurityException`.

---

## 2. Rincian Implementasi Teknis

### 2.1. Generator Laporan Resmi PDF (`PdfReportGenerator.java`)
Ditambahkan metode publik baru:
```java
public static void exportFeedbackReportPdf(File outputFile, String filterSummary, List<Feedback> feedbacks) throws Exception
```
- **Kop Surat Resmi:** Menampilkan kop standar SMK Tanjung Priok 2 Jakarta lengkap dengan nama yayasan, status akreditasi, alamat, nomor telepon, dan garis pemisah ganda.
- **Judul Dokumen:** `LAPORAN REKAPITULASI ASPIRASI & USULAN SEKOLAH` disertai sub-judul ringkasan filter yang dipilih.
- **Tabel Data Landscape (A4):**
  - Kolom: *No*, *Waktu Kirim*, *Tipe Pengirim* (Siswa vs Guru/Staf), *Nama / Identitas Pengirim* (NIS/NIP & Kelas/Peran), *Kategori Usulan*, *Subjek Usulan*, *Status*, dan *Tanggapan Sekolah*.
  - Header tabel bergaya *navy blue* (`#0F174A`) dengan teks putih, dan baris data bergaris rapi dengan *alternating row color* (`#F8FAFC`).
- **Lembar Pengesahan:** Blok tanda tangan resmi berjarak standar:
  - Sisi Kiri: *Mengetahui, Kepala SMK Tanjung Priok 2*.
  - Sisi Kanan: *Jakarta, [Tanggal], Kepala Tata Usaha / Kesiswaan*.

### 2.2. Generator Laporan Spreadsheet Excel (`ExcelReportGenerator.java`)
Ditambahkan metode publik baru:
```java
public static void exportFeedbackReport(File outputFile, String filterSummary, List<Feedback> feedbacks) throws Exception
```
- Menghasilkan berkas Excel `.xlsx` dengan sheet *"Rekapitulasi Aspirasi"*.
- Memuat 13 kolom komprehensif: *No*, *Waktu Kirim*, *Tipe Pengirim*, *NIS/NIP*, *Nama Pengirim*, *Kelas / Peran*, *Kategori Usulan*, *Subjek Usulan*, *Uraian Aspirasi*, *Status*, *Jumlah Balasan*, *Balasan Terakhir*, dan *Nama Penanggap*.
- Menerapkan pewarnaan sel zebra (*zebra striping*), rata tengah/kiri sesuai tipe data, serta *auto-fit column width* otomatis.

### 2.3. Lapisan Logika Bisnis & Otorisasi (`FeedbackService.java` & `ReportService.java`)
1. **`FeedbackService.java`:**
   - Menambahkan metode keamanan:
     ```java
     public void ensureAdminOrKepsek(User user) {
         if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.KEPALA_SEKOLAH)) {
             throw new SecurityException("Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak mengakses dan mencetak laporan aspirasi.");
         }
     }
     ```
   - Menambahkan metode pengambilan data laporan:
     ```java
     public List<Feedback> getFeedbackReportData(String senderType, Integer categoryId, String status, String keyword, String startDate, String endDate, User currentUser)
     ```
2. **`ReportService.java`:**
   - Menambahkan metode penghubung ke Pusat Pelaporan:
     ```java
     public List<Feedback> getFeedbackReport(User user, String senderType, Integer categoryId, String status, String startDate, String endDate)
     ```

---

## 3. Penyesuaian Antarmuka Pengguna (UI Layer)

### 3.1. Pusat Pelaporan Eksekutif (`ReportPanel.java`)
- **Penambahan Kartu 5 (`createFeedbackReportCard`):**
  - Menyediakan form filter: Tipe Pengirim (*Semua*, *Siswa*, *Guru / Staf*), Kategori Usulan (*Dropdown master kategori*), Status Aspirasi (*Semua Status*, *Baru*, *Dibaca*, *Diproses*, *Selesai*), dan Rentang Tanggal (*checkbox date picker*).
  - Tombol aksi aktif: `[ Cetak PDF Aspirasi ]` dan `[ Ekspor Excel (.xlsx) ]`.
  - **Hanya ditampilkan aktif untuk `Role.ADMIN` dan `Role.KEPALA_SEKOLAH`**.
- **Panel Akses Terbatas (`createRestrictedFeedbackCard`):**
  - Untuk pengguna berstatus pendidik lain (**Guru Pengajar**, **Guru Piket**, **Wali Kelas**, **Guru BK**), Kartu 5 digantikan dengan kartu terkunci yang memuat penjelasan pembatasan akses dan tombol abu-abu non-aktif: `[ Otorisasi Terbatas (Terkunci) ]`.
- **Tata Letak Dinamis (Scrollable Grid):**
  - `cardsGrid` menggunakan `GridLayout(0, 2, 16, 16)` yang dibungkus di dalam `JScrollPane` transparan agar tata letak 5 kartu tertata rapi pada semua resolusi layar monitor.

### 3.2. Panel Kotak Aspirasi (`FeedbackPanel.java`)
- Pada toolbar aksi di Tab 1 (Aspirasi Siswa) dan Tab 2 (Aspirasi Guru & Staf), ditambahkan tombol ekspor:
  - `[ Cetak PDF ]` (ikon PDF biru)
  - `[ Ekspor Excel ]` (ikon spreadsheet hijau)
- **Tombol-tombol ini HANYA dibuat dan ditambahkan jika `currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH`**.
- Untuk Guru, Wali Kelas, dan Guru BK, tombol-tombol ekspor tersebut sama sekali tidak dirender pada tampilan layar mereka.

---

## 4. Hasil Pengujian & Verifikasi

### 4.1. Unit Testing Otomatis (`ReportRoleAccessTest.java`)
Ditambahkan metode uji otomatis `testFeedbackReportAccessAndGeneration()` yang menguji:
1. **Otorisasi Positif:** `ADMIN` dan `KEPALA_SEKOLAH` berhasil memanggil service pengambilan data tanpa galat (*zero exceptions*).
2. **Otorisasi Negatif (RBAC Strict Defense):** Pemanggilan service oleh `GURU`, `GURU_PIKET`, `WALI_KELAS`, `GURU_BK`, dan `SISWA` seluruhnya terbukti melempar `SecurityException`.
3. **Verifikasi Flag UI (`canAccessFeedbackReport`):** Menghasilkan `true` untuk Admin & Kepala Sekolah, dan `false` untuk seluruh peran lainnya.
4. **Validasi Berkas Fisik:** Berkas PDF dan Excel hasil ekspor terbukti terbentuk di sistem berkas lokal dengan ukuran valid (> 0 bytes) dan struktur data yang tepat.

### 4.2. Eksekusi Maven Test & Pemaketan
- **Hasil Unit Test:**
  ```text
  [INFO] Running id.sch.smktanjungpriok2.kesiswaan.ReportRoleAccessTest
  [INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.875 s
  ...
  [INFO] Results:
  [INFO] Tests run: 64, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```
- **Hasil Pemaketan Shaded JAR:**
  ```text
  [INFO] Building jar: G:\Kuliahan\KKP\target\kesiswaan-app-1.0.0.jar
  [INFO] Replacing original artifact with shaded artifact.
  [INFO] BUILD SUCCESS
  ```
Seluruh 64 pengujian unit berhasil lolos 100% tanpa kegagalan (0 *failures*, 0 *errors*).
