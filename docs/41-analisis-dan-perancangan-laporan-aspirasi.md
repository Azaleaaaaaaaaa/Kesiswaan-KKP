# Analisis Kebutuhan & Perancangan Laporan Rekapitulasi Aspirasi Sekolah (LAP-06)

## 1. Konteks & Latar Belakang Kebutuhan

Berdasarkan arahan kebutuhan terkini, pihak sekolah membutuhkan fitur **Laporan Resmi atas Aspirasi Masuk** (mencakup aspirasi dari peserta didik maupun usulan kedinasan dari guru dan staf).

Fitur pelaporan ini memiliki karakteristik kebijakan keamanan dan wewenang khusus:
> **Kebijakan Utama:**
> *"Untuk aspirasi dibuat laporan atas aspirasi yang masuk, yang hanya bisa akses dan punya tombol untuk generate laporan tersebut HANYA Admin dan Kepala Sekolah."*

Seluruh peran lainnya (**Guru Pengajar**, **Guru Piket**, **Wali Kelas**, **Guru BK**, dan **Siswa**) **TIDAK diizinkan** memiliki tombol maupun akses untuk men-generate/mengekspor laporan rekapitulasi aspirasi ini.

---

## 2. Matriks Kebijakan Hak Akses (Role-Based Access Control / RBAC)

| Peran Pengguna (*Role*) | Akses Menu / Kartu Laporan Aspirasi | Tombol Generate / Cetak Laporan | Batasan & Perilaku Sistem |
|---|---|---|---|
| **Administrator (`ADMIN`)** | **Diizinkan Penuh (Full Access)** | **Tersedia (PDF & Excel)** | Dapat menyaring seluruh aspirasi siswa & guru, mencetak PDF ber-kop resmi, dan mengekspor spreadsheet Excel. |
| **Kepala Sekolah (`KEPALA_SEKOLAH`)** | **Diizinkan Penuh (Supervisi Eksekutif)** | **Tersedia (PDF & Excel)** | Dapat mengakses laporan komprehensif seluruh aspirasi untuk bahan evaluasi manajerial dan rapat pleno yayasan. |
| **Guru BK (`GURU_BK`)** | **Ditolak (No Access)** | **Disembunyikan / Tidak Ada** | Hanya berwenang menangani tiket konseling di kotak masuk, tidak berhak mencetak rekapitulasi aspirasi institusi. |
| **Wali Kelas (`WALI_KELAS`)** | **Ditolak (No Access)** | **Disembunyikan / Tidak Ada** | Hanya berwenang melihat aspirasi siswa kelas binaannya, tidak berhak mencetak rekapitulasi aspirasi sekolah. |
| **Guru Pengajar (`GURU`)** | **Ditolak (No Access)** | **Disembunyikan / Tidak Ada** | Hanya memiliki akses pengajuan aspirasi pribadi (*read-only* atas usulan sendiri). |
| **Guru Piket (`GURU_PIKET`)** | **Ditolak (No Access)** | **Disembunyikan / Tidak Ada** | Hanya memiliki akses pengajuan aspirasi pribadi (*read-only* atas usulan sendiri). |
| **Siswa (`SISWA`)** | **Ditolak (No Access)** | **Disembunyikan / Tidak Ada** | Hanya memiliki akses form aspirasi siswa dan histori pribadi. |

---

## 3. Desain Penempatan Fitur Antarmuka Pengguna (UI Placement)

Untuk memberikan pengalaman pengguna yang optimal, terdapat dua titik integrasi potensial:

### Opsi A: Integrasi Terpusat pada Pusat Pelaporan Eksekutif (`ReportPanel.java`)
- Menambahkan **Kartu 5: Laporan Rekapitulasi Aspirasi Sekolah (`LAP-06`)** pada panel pelaporan (`ReportPanel`).
- **Tampilan untuk Admin & Kepala Sekolah:** Kartu aktif dengan filter (Tipe Pengirim: *Semua / Siswa / Guru*, Kategori, Status, Periode Tanggal) serta tombol `[ Cetak PDF Laporan ]` dan `[ Ekspor Excel (.xlsx) ]`.
- **Tampilan untuk Peran Lain (Guru, Wali Kelas, BK):** Kartu digantikan dengan panel status *"Akses Terbatas: Laporan aspirasi sekolah hanya dapat diakses oleh Administrator dan Kepala Sekolah"* (serupa dengan pola kartu kedisiplinan terbatas `createRestrictedDisciplineCard()`), atau kartu disembunyikan sepenuhnya sehingga tidak memenuhi layar.

### Opsi B: Integrasi Tombol Aksi Langsung pada Panel Kotak Aspirasi (`FeedbackPanel.java`)
- Menempatkan tombol aksi `[ Cetak Laporan PDF ]` dan `[ Ekspor Excel ]` langsung pada toolbar atas `FeedbackPanel`.
- Tombol ini **hanya dirender/ditampilkan** apabila `currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH`.
- Guru Pengajar, Guru Piket, Wali Kelas, dan Guru BK tidak melihat tombol tersebut pada antarmuka mereka.
- Keunggulan: Admin dan Kepala Sekolah dapat langsung mencetak apa yang sedang mereka filter/pantau di tab aspirasi saat itu juga.

### Opsi C (Rekomendasi Terbaik): Pendekatan Holistik Ganda (Dual Placement)
- **Di `ReportPanel`:** Tersedia Kartu Pelaporan Aspirasi resmi bersama laporan presensi, data kesiswaan, dan kedisiplinan.
- **Di `FeedbackPanel`:** Tersedia tombol cetak cepat pada toolbar Admin & Kepala Sekolah.
- Kedua titik ini menggunakan mesin generator dokumen yang sama (`PdfReportGenerator` dan `ExcelReportGenerator`) sehingga hasil cetak 100% konsisten.

---

## 4. Parameter Filter & Struktur Data Laporan Aspirasi

### 4.1. Parameter Filter
1. **Tipe Pengirim:** `SEMUA`, `SISWA`, `GURU_STAF`
2. **Kategori Usulan:** Dropdown master kategori aspirasi (`Semua Kategori`, `Fasilitas & Sarana`, `Kurikulum & Pembelajaran`, `Tata Tertib & Piket`, `Bimbingan Konseling`, dll.)
3. **Status Penanganan:** `SEMUA STATUS`, `BARU`, `DIBACA`, `DIPROSES`, `SELESAI`
4. **Periode Tanggal:** Tanggal Mulai s/d Tanggal Akhir (*opsional dengan checkbox*)

### 4.2. Kolom Data pada Dokumen Laporan
Tabel laporan disajikan secara *landscape* (A4) yang memuat:
1. **No:** Nomor urut (1, 2, 3, ...)
2. **Tanggal:** Tanggal dan jam pengiriman aspirasi
3. **Tipe:** Siswa / Guru & Staf
4. **Identitas Pengirim:**
   - Untuk Siswa: `[NIS] Nama Siswa (Kelas)`
   - Untuk Guru/Staf: `[NIP] Nama Guru (Peran)`
5. **Kategori:** Kategori usulan/masukan
6. **Subjek / Judul:** Ringkasan judul aspirasi
7. **Isi Ringkas:** Cuplikan inti pesan usulan
8. **Status:** `BARU`, `DIBACA`, `DIPROSES`, `SELESAI`
9. **Balasan Sekolah:** Jumlah tanggapan resmi dan ringkasan isi tanggapan terakhir

---

## 5. Spesifikasi Teknis Dokumen Output

### 5.1. Laporan PDF Resmi (`PdfReportGenerator.exportFeedbackReportPdf`)
- **Header:** Kop Surat Resmi SMK Tanjung Priok 2 Jakarta (Logo, Nama Yayasan, Alamat, Kontak, Garis Ganda Pemisah).
- **Judul Dokumen:** `LAPORAN REKAPITULASI ASPIRASI DAN USULAN KESISWAAN & KEDINASAN`
- **Sub-judul:** Periode filter, status, dan kategori yang dipilih.
- **Ringkasan Eksekutif (Mini KPI Card):** Total Aspirasi Masuk, Jumlah Belum Ditanggapi, Jumlah Selesai.
- **Tabel Data:** Tabel bergaris rapi dengan header biru navy gelap (`#0F174A`) dan warna teks putih, sel zebra striping (`#F8FAFC`).
- **Footer & Lembar Pengesahan:** Blok tanda tangan resmi berjarak standar:
  - Sisi Kiri: Mengetahui, Kepala SMK Tanjung Priok 2.
  - Sisi Kanan: Jakarta, [Tanggal Cetak], Kepala Tata Usaha / Kesiswaan.

### 5.2. Laporan Spreadsheet Microsoft Excel (`ExcelReportGenerator.exportFeedbackReport`)
- **Banner Dokumen:** Banner resmi SMK Tanjung Priok 2 dengan font tebal berukuran 12pt.
- **Header Tabel:** Background biru dongker, teks putih tebal, *auto-filter* aktif pada setiap kolom.
- **Format Sel:** Teks rata tengah untuk nomor, tanggal, status, dan NIP/NIS; teks rata kiri untuk nama pengirim, subjek, dan uraian balasan.
- **Auto-fit Column Width:** Penyesuaian otomatis lebar kolom agar isi sel tidak terpotong (*truncated*).

---

## 6. Penegakan Keamanan Berlapis (Defense in Depth)

1. **Lapisan Logika Bisnis & Servis (`ReportService.java` / `FeedbackService.java`):**
   ```java
   private void ensureAdminOrKepsek(User user) {
       if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.KEPALA_SEKOLAH)) {
           throw new SecurityException("Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak membuat laporan aspirasi.");
       }
   }
   ```
2. **Lapisan Antarmuka (`UI Layer`):**
   - Komponen tombol generate laporan (`btnExportPdf`, `btnExportExcel`) hanya dibuat dan ditambahkan ke dalam layout bila pengguna aktif adalah `ADMIN` atau `KEPALA_SEKOLAH`.
   - Tidak ada celah bagi peran guru, wali kelas, atau siswa untuk memicu aksi ekspor dokumen.

---

## 7. Rencana Pengujian Otomatis (Unit Testing)

1. **Uji Otorisasi RBAC Laporan Aspirasi:**
   - Memastikan `ADMIN` dan `KEPALA_SEKOLAH` berhasil memanggil service pengambilan data dan generate laporan aspirasi.
   - Memastikan `GURU`, `GURU_PIKET`, `WALI_KELAS`, `GURU_BK`, dan `SISWA` melempar `SecurityException` saat mencoba mengakses service laporan aspirasi.
2. **Uji Filter Laporan:**
   - Filter berdasarkan tipe pengirim (`SISWA` vs `GURU_STAF`).
   - Filter berdasarkan status (`BARU`, `SELESAI`).
   - Filter berdasarkan kategori dan rentang tanggal.
3. **Uji Generator Berkas (File Output Validation):**
   - Verifikasi pembuatan berkas PDF non-kosong (> 0 bytes) ber-kop resmi.
   - Verifikasi pembuatan berkas Excel `.xlsx` non-kosong (> 0 bytes) dengan sheet data aspirasi.
4. **Uji Komponen UI:**
   - Verifikasi ketiadaan tombol ekspor pada tampilan Guru Pengajar, Guru Piket, Wali Kelas, dan Guru BK.
   - Verifikasi kehadiran tombol ekspor pada tampilan Admin dan Kepala Sekolah.
