# Dokumentasi Implementasi Laporan Detail Kasus Bimbingan Konseling & Pelanggaran Siswa (Kartu Laporan No. 4)

## 1. Ringkasan Implementasi

Sesuai dengan persetujuan analisis dan pemilihan **Opsi A**, implementasi penambahan fitur pada **Kartu Laporan No. 4 (Laporan Bimbingan Konseling & Kasus Siswa - LAP-05)** telah selesai dilaksanakan.

Fitur ini melengkapi kebutuhan tim sekolah (khususnya Guru BK, Wali Kelas, dan Kepala Sekolah) dalam menghasilkan **Buku Kendali Penanganan Kasus Siswa & Pelanggaran Rinci** secara resmi (format PDF Landscape Ber-Kop Surat Resmi dan Spreadsheet Excel `.xlsx`).

---

## 2. Modifikasi Komponen & Arsitektur

### 2.1. Model Data Transfer Object (`CounselingDetailItem.java`)
Dibuat DTO baru [CounselingDetailItem.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/CounselingDetailItem.java) untuk memuat data granular laporan detail:
- `id` / `no`: Nomor urut baris.
- `eventDate`: Tanggal insiden pelanggaran atau tanggal sesi konseling BK.
- `studentNis`: Nomor Induk Siswa.
- `studentName`: Nama lengkap siswa.
- `className`: Rombel kelas siswa (misal: `X AKL`, `XI ML`, dsb.).
- `violationCategory`: Kategori pelanggaran / masalah konseling (misal: *Kedisiplinan Waktu*, *Kerapihan*, *Norma & Kesusilaan*, *Bimbingan Belajar*).
- `violationName`: Nama pelanggaran atau ringkasan topik konseling.
- `points`: Bobot poin pelanggaran siswa.
- `counselorOrReporter`: Nama guru konselor BK atau guru pelapor insiden.
- `status`: Status penanganan kasus (`BARU`, `PROSES`, `SELESAI`).
- `sourceType`: Penanda sumber data (`KONSELING` atau `PELANGGARAN`).

### 2.2. Layanan Pelaporan (`ReportService.java`)
Ditambahkan metode baru:
```java
public List<CounselingDetailItem> getCounselingDetailReport(User user,
                                                           Integer classId,
                                                           String statusFilter,
                                                           String startDate,
                                                           String endDate)
```
- **Kueri Data Terpadu (Unified Query):** Menggabungkan data dari tabel `violations` (insiden pelanggaran siswa dengan kategori dan bobot poin) dan tabel `counselings` (sesi bimbingan konseling privat BK) menggunakan operasi `UNION ALL`.
- **Penegakan Hak Akses (RBAC):**
  - Pengguna dengan peran `ADMIN`, `GURU_BK`, dan `KEPALA_SEKOLAH` dapat mengakses seluruh rombel kelas atau memilih kelas spesifik.
  - Pengguna dengan peran `WALI_KELAS` diproteksi secara ketat agar hanya dapat mengakses rombel binaannya sendiri (`homeroomClass.getId()`).
  - Pengguna lain (`GURU`, `GURU_PIKET`, `SISWA`) ditolak dengan melempar `SecurityException`.

### 2.3. Generator Berkas Resmi PDF & Excel
1. **[PdfReportGenerator.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/util/PdfReportGenerator.java):**
   - Menambahkan metode `exportCounselingDetailPdf(File outputFile, String filterSummary, List<CounselingDetailItem> items)`.
   - Menggunakan format **A4 Landscape** dengan 10 kolom proporsional, kop resmi yayasan & sekolah, nomor izin, tabel selang-seling zebra (*zebra striping*), dan blok tanda tangan resmi Koordinator Bimbingan Konseling (BK).
2. **[ExcelReportGenerator.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/util/ExcelReportGenerator.java):**
   - Menambahkan metode `exportCounselingDetailExcel(File outputFile, String filterSummary, List<CounselingDetailItem> items)`.
   - Menghasilkan spreadsheet `.xlsx` profesional dengan banner judul resmi, header bergaya FlatLaf, perataan kolom otomatis (*auto-fit width*), serta format angka/status rapi.

### 2.4. Antarmuka Pengguna (`ReportPanel.java` - Opsi A)
- **Komponen Filter Baru pada Kartu 4:**
  - `cbBkClass`: Dropdown Rombel Kelas (*Semua Rombel Kelas*, *X AKL*, dll.). Otomatis terkunci pada kelas binaan jika pengguna adalah Wali Kelas.
  - `cbBkStatus`: Dropdown status penanganan (*SEMUA STATUS*, *BARU*, *PROSES*, *SELESAI*).
  - `chkBkDate`, `dpBkStart`, `dpBkEnd`: Checkbox saring tanggal beserta date picker.
- **Tata Letak Tombol Bertingkat 2x2 (Opsi A):**
  - **Baris 1 (Tombol Utama Detail):**
    - `[ Cetak PDF Detail ]` (Warna Primer Biru)
    - `[ Ekspor Excel Detail ]` (Warna Sukses Hijau)
  - **Baris 2 (Tombol Rekapitulasi Statistik Agregat):**
    - `[ Cetak PDF Statistik ]` (Warna Netral Sekunder)
    - `[ Ekspor Excel Statistik ]` (Warna Netral Sekunder)
- **Penanganan Ekspor:**
  - `exportCounselingDetail(boolean pdf)`: Memvalidasi hak akses wali kelas, membaca filter, memanggil `reportService`, menghasilkan berkas, dan menawarkan pembukaan berkas secara otomatis via `Desktop.open()`.
  - `exportCounseling(boolean pdf)`: Tetap dipertahankan untuk mencetak laporan ringkasan statistik agregat non-konfidensial (100% *backward-compatible*).

---

## 3. Hasil Pengujian Otomatis (Automated Testing)

Pengujian dilakukan melalui rangkaian pengujian unit Maven (`ReportRoleAccessTest.java`):
- `testCounselingDetailReportAccessAndGeneration()`:
  - Validasi akses penuh `ADMIN`, `GURU_BK`, dan `KEPALA_SEKOLAH` $\rightarrow$ **BERHASIL**.
  - Validasi proteksi penolakan peran `GURU` dan `GURU_PIKET` (`SecurityException`) $\rightarrow$ **BERHASIL**.
  - Validasi pembuatan fisik berkas PDF detail (`exportCounselingDetailPdf`) $\rightarrow$ **BERHASIL** (ukuran berkas > 0 bytes).
  - Validasi pembuatan fisik berkas Excel detail (`exportCounselingDetailExcel`) $\rightarrow$ **BERHASIL** (ukuran berkas > 0 bytes).

### Rekapitulasi Hasil Maven Test:
```
[INFO] Results:
[INFO] 
[INFO] Tests run: 55, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
Semua **55 pengujian unit** lulus 100% tanpa kegagalan atau galat.
