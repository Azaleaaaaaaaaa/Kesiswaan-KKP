# Analisis Kebijakan Hak Akses & Solusi Kebocoran Data Laporan Kedisiplinan (LAP-04)

**Tanggal:** 28 Oktober 2026  
**Dokumen:** `docs/32-analisis-kebijakan-hak-akses-laporan-kedisiplinan.md`  
**Status:** Draf Analisis & Usulan Solusi (Tahap Analisis Kebutuhan)  
**Terkait:** Modul Pelaporan (`ReportPanel.java`), Layanan Laporan (`ReportService.java`), Modul Kedisiplinan (`DisciplinePanel.java`)

---

## 1. Latar Belakang & Identifikasi Kerentanan (*Problem Statement*)

### 1.1 Temuan Masalah (*Data Leakage / Authorization Flaw*)
Pada modul kedisiplinan (`DisciplinePanel`), sistem telah menerapkan pembatasan hak akses berbasis peran (*Role-Based Access Control / RBAC*):
- Pengguna dengan peran `GURU` hanya dapat melihat daftar pelanggaran yang mereka laporkan sendiri (`reporter_teacher_id` / `reported_by_user_id`).
- Pengguna dengan peran `WALI_KELAS` dibatasi hanya melihat data pelanggaran siswa pada kelas binaannya.
- Hanya `ADMIN`, `GURU_BK`, dan `KEPALA_SEKOLAH` yang memiliki otorisasi melihat seluruh pelanggaran sekolah secara komprehensif.

Namun, terdapat celah otorisasi pada **Pusat Laporan (`ReportPanel`)**:
1. Menu **"Pusat Laporan"** dapat diakses oleh seluruh pengguna staf (`ADMIN`, `GURU_BK`, `KEPALA_SEKOLAH`, `GURU`, `GURU_PIKET`, `WALI_KELAS`).
2. Konstruktor `ReportPanel` saat ini belum menerima objek `User currentUser` (`new ReportPanel()`), sehingga panel pelaporan tidak mengetahui siapa pengguna yang sedang aktif.
3. Pada **Kartu Laporan No. 3 ("Laporan Kedisiplinan, Poin & Sanksi - LAP-04")**, tombol *Cetak PDF Pelanggaran* dan *Ekspor Excel Pelanggaran* langsung memanggil `reportService.getViolationReport(classId, sev, null, null)`.
4. Jika seorang Guru Pengajar biasa atau Guru Piket memilih filter *"Semua Rombel Kelas"* dan menekan tombol cetak/ekspor, sistem akan menghasilkan berkas PDF/Excel yang berisi **seluruh data riwayat pelanggaran dan rekap poin siswa se-sekolah**.
5. Hal ini mengakibatkan pembatasan privasi pada menu kedisiplinan dapat di-bypass (*circumvented*) melalui modul pelaporan.

---

## 2. Perbandingan Alternatif Solusi

Untuk mengatasi kelemahan ini, berikut adalah 3 alternatif solusi yang dapat diterapkan:

| Parameter Evaluasi | Opsi 1: Usulan Tim (Eksklusif Penuh) | Opsi 2: Scoped Reporting Penuh | Opsi 3: Solusi Hibrida (Rekomendasi) |
| :--- | :--- | :--- | :--- |
| **Deskripsi** | Kartu Laporan #3 **hanya** muncul untuk `ADMIN`, `GURU_BK`, dan `KEPALA_SEKOLAH`. Role lain sama sekali tidak bisa mengakses/melihat kartu ini. | Kartu Laporan #3 tetap muncul untuk semua peran, namun hasil data disaring (*scoped*) sesuai otorisasi masing-masing peran. | Kartu Laporan #3 dibuka untuk `ADMIN`, `GURU_BK`, `KEPALA_SEKOLAH`, dan `WALI_KELAS` (terkunci khusus kelas binaannya). Role `GURU` & `GURU_PIKET` ditiadakan. |
| **Akses Admin / BK / Kepsek** | Akses penuh (semua kelas & seluruh siswa sekolah). | Akses penuh (semua kelas & seluruh siswa sekolah). | Akses penuh (semua kelas & seluruh siswa sekolah). |
| **Akses Wali Kelas** | **Tidak ada akses** (Wali kelas harus meminta rekap ke BK/Admin). | **Dibatasi**: Combo box kelas terkunci mati (*disabled*) ke rombel binaannya. Hanya mencetak siswa kelasnya. | **Dibatasi**: Combo box kelas terkunci mati (*disabled*) ke rombel binaannya. Hanya mencetak siswa kelasnya. |
| **Akses Guru Biasa & Guru Piket** | **Tidak ada akses** (Kartu #3 disembunyikan/dihilangkan). | **Dibatasi**: Laporan otomatis difilter hanya pelanggaran yang dilaporkan guru ybs. | **Tidak ada akses** (Kartu #3 disembunyikan/dihilangkan). |
| **Tingkat Keamanan Data** | Sangat Tinggi (*Zero Risk Leakage*). | Sedang (Perlu validasi ketat di level query agar filter tidak terlepas). | Sangat Tinggi (Prinsip *Least Privilege* sesuai tupoksi nyata di sekolah). |
| **Kesesuaian Tupoksi Sekolah** | Cukup Baik, namun membatasi Wali Kelas yang sering butuh rekap poin untuk rapat ortu/rapor. | Kurang Efektif untuk Guru Mapel (guru biasa tidak bertugas mengelola buku kendali sanksi). | **Sangat Sesuai**: Menjaga fungsi Wali Kelas membina rombelnya, sekaligus melindungi privasi dari guru mapel lain. |
| **Kompleksitas Implementasi** | Rendah (Hanya *conditional UI display* berdasarkan `Role`). | Sedang-Tinggi (Penyesuaian query, format judul PDF personal, combo box filter). | Sedang (Logika UI conditional + penguncian combo box untuk Wali Kelas). |

---

## 3. Rincian Teknis Masing-Masing Opsi

### 3.1 Opsi 1: Eksklusif Penuh (Usulan Tim)
- **Implementasi**:
  - `ReportPanel` menerima `User currentUser`.
  - Pada pembuatan grid kartu di `ReportPanel.java`, Kartu #3 hanya ditambahkan ke layout jika:
    `currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK || currentUser.getRole() == Role.KEPALA_SEKOLAH`.
  - Jika pengguna adalah `GURU`, `GURU_PIKET`, atau `WALI_KELAS`, kartu #3 tidak ditampilkan (atau ditampilkan sebagai kartu abu-abu non-aktif *"Akses Terbatas: Hanya untuk Admin, BK, & Kepala Sekolah"*).
  - Di layer service `ReportService`, ditambahkan pengecekan pengaman (*defense-in-depth*).

### 3.2 Opsi 2: Scoped Reporting Penuh
- **Implementasi**:
  - Semua role tetap melihat Kartu #3.
  - Untuk `GURU` / `GURU_PIKET`:
    - Dropdown kelas dinonaktifkan atau difilter hanya mencatat riwayat input guru bersangkutan.
    - Judul PDF: *"Laporan Riwayat Pelanggaran yang Dicatat oleh [Nama Guru]"*.
    - Kolom rekapitulasi poin akumulasi siswa ditiadakan karena guru mapel tidak memiliki wewenang mengevaluasi saldo poin total siswa.
  - Untuk `WALI_KELAS`:
    - Dropdown kelas dikunci pada kelas binaannya.
    - Judul PDF: *"Laporan Kedisiplinan & Poin Siswa Kelas [Nama Kelas]"*.

### 3.3 Opsi 3: Solusi Hibrida (Rekomendasi Arsitektur)
- **Dasar Pertimbangan**:
  - Guru mata pelajaran dan Guru piket bertindak sebagai **pelapor insiden lapangan**, bukan evaluator buku rekap sanksi. Mereka tidak membutuhkan laporan rekapitulasi kedisiplinan format formal ber-kop dinas. Mengizinkan mereka mencetak laporan rekap poin dapat menimbulkan persepsi menghakimi siswa di luar kelas yang mereka ajar.
  - Sebaliknya, **Wali Kelas** memiliki tanggung jawab formal dalam evaluasi kenaikan kelas, pengisian buku rapor, dan komunikasi berkala dengan orang tua siswa kelas binaannya. Jika Wali Kelas tidak dapat mencetak rekap pelanggaran kelasnya, mereka akan terbebani harus bolak-balik meminta bantuan Guru BK atau Admin TU.
- **Aturan Otorisasi Opsi 3**:
  1. **`ADMIN`, `GURU_BK`, `KEPALA_SEKOLAH`**:
     - Akses penuh ke seluruh kelas, seluruh tingkat keparahan, dan seluruh ambang sanksi (SP 1, SP 2, SP 3).
  2. **`WALI_KELAS`**:
     - Memiliki akses ke Kartu #3.
     - Dropdown rombel kelas **terkunci otomatis (*disabled / read-only*)** ke kelas binaannya (`homeroomClass`).
     - Tidak dapat memilih opsi *"Semua Rombel Kelas"*.
     - Berkas PDF/Excel yang tercetak otomatis berfokus pada pembinaan kelas binaannya.
  3. **`GURU` (Pengajar) & `GURU_PIKET`**:
     - Kartu #3 **disembunyikan** dari tampilan grid Pusat Laporan (atau digantikan panel informasi akses terbatas).
     - Mereka tetap dapat mengakses Kartu #1 (Master Siswa) dan Kartu #2 (Rekap Presensi) sesuai kebutuhan pembelajaran.

---

## 4. Strategi Adaptasi Tata Letak Antarmuka (UI Layout Strategy)

Terkait kekhawatiran tampilan grid 2x2 menjadi kosong jika Kartu #3 disembunyikan bagi Guru dan Guru Piket, terdapat **3 pendekatan desain antarmuka** yang elegan dan ergonomis:

### Pendekatan UI-A: Kartu Placeholder Akses Terbatas (*Informational Lock State*) — [REKOMENDASI TERBAIK]
- **Mekanisme**:
  - Grid tetap berformat **2x2 yang simetris dan rapi**, sehingga posisi Kartu 1 (Master Siswa), Kartu 2 (Presensi), dan Kartu 4 (Statistik BK) tidak bergeser atau timpang.
  - Slot Kartu #3 diisi dengan **Kartu Akses Terbatas (Lock Card)** bergaya visual modern:
    - Background netral/soft (abu-abu terang dengan border lembut bertitik).
    - Ikon gembok elegan (*lock / security*) berwarna muted accent.
    - Judul: *"3. Laporan Kedisiplinan, Poin & Sanksi"*.
    - Badge: `Otorisasi Terbatas: Khusus Pimpinan, BK & Wali Kelas`.
    - Pesan Edukatif:
      > *"Buku kendali riwayat pelanggaran dan rekapitulasi poin sanksi siswa bersifat konfidensial sekolah. Ekspor dokumen resmi hanya dapat dilakukan oleh Kepala Sekolah, Guru BK, Admin TU, dan Wali Kelas untuk rombel binaannya. Jika membutuhkan data khusus, silakan berkoordinasi dengan Tim BK."*
    - Tombol aksi digantikan tombol non-aktif bertuliskan *"Akses Khusus"* atau *"Hubungi Tim BK"*.
- **Kelebihan**:
  - Layout visual tidak bolong/pincang; estetika antarmuka tetap konsisten dan seimbang.
  - Memberikan transparansi fungsional kepada guru bahwa fitur ini memang ada dan sengaja diproteksi oleh regulasi sekolah, bukan hilang akibat bug atau error sistem.

### Pendekatan UI-B: Adaptasi Layout Otomatis (*Adaptive Dynamic Layout*)
- **Mekanisme**:
  - UI secara dinamis menyesuaikan container layout berdasarkan kartu yang diizinkan untuk peran aktif:
    - Jika pengguna berhak atas **4 kartu** (Admin, BK, Kepsek, Wali Kelas): Menggunakan `GridLayout(2, 2, 16, 16)`.
    - Jika pengguna hanya berhak atas **3 kartu**: Kartu 1 dan Kartu 2 mengisi baris pertama, sedangkan baris kedua diisi Kartu 4 yang membentang penuh (*span 2 columns*) atau diposisikan di tengah secara proporsional menggunakan `GridBagLayout`.
    - Jika pengguna hanya berhak atas **2 kartu** (misal Kartu 1 & Kartu 2): Layout otomatis berubah menjadi `GridLayout(1, 2, 16, 16)` selebar layar penuh (tampil seperti 2 kartu lebar yang berdampingan).
- **Kelebihan**:
  - Tidak ada komponen yang dinonaktifkan di layar.
  - UI tampak bersih dan hanya memuat apa yang benar-benar bisa diklik.

### Pendekatan UI-C: Konversi ke Kartu Personal (*Personal Report: Laporan Riwayat Input Guru*)
- **Mekanisme**:
  - Slot Kartu #3 tidak dibiarkan kosong dan tidak dinonaktifkan, melainkan **dikonversi secara cerdas** khusus untuk peran Guru & Guru Piket:
    - Judul: *"3. Laporan Riwayat Insiden yang Saya Laporkan"*.
    - Deskripsi: *"Cetak rekap PDF/Excel arsip catatan kedisiplinan dan pelanggaran siswa yang dilaporkan melalui akun Anda."*
    - Tombol: *"Cetak PDF Pelaporan Saya"* / *"Ekspor Excel Catatan Saya"*.
    - Backend: Query dikunci otomatis ke `reported_by_user_id = currentUser.getId()`. Guru tidak melihat poin akumulasi atau pelanggaran yang dilaporkan guru lain.
- **Kelebihan**:
  - Grid 2x2 tetap terisi 100% dengan fungsi yang nyata dan sangat bermanfaat bagi guru (misal sebagai bukti pelaporan kerja/piket harian).
  - Privasi siswa terhadap guru mapel lain tetap terjaga 100%.

---

## 5. Rencana Modifikasi Arsitektur

Jika salah satu opsi disetujui, berikut komponen yang akan dimodifikasi:
1. `id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.MainLayoutFrame`:
   - Mengubah instansiasi: `reportPanel = new ReportPanel(currentUser);`
2. `id.sch.smktanjungpriok2.kesiswaan.ui.report.ReportPanel`:
   - Menyimpan `private final User currentUser;` dan `private ClassRoom homeroomClass;`.
   - Mengatur adaptasi tata letak / kartu pengganti pada Kartu #3 sesuai peran pengguna.
   - Mengunci dropdown `cbDiscClass` jika pengguna adalah `WALI_KELAS`.
3. `id.sch.smktanjungpriok2.kesiswaan.service.ReportService`:
   - Menambahkan verifikasi otorisasi pada pemanggilan `getViolationReport` dan `getDisciplineSummaryReport` agar aman dari panggilan langsung.
4. Pengujian Unit (`ReportRoleAccessTest.java`):
   - Memastikan pengguna non-otorisasi tidak dapat mengekspor laporan kedisiplinan lintas kelas/sekolah.

---

## 6. Pertanyaan Keputusan untuk Pengguna

Mohon konfirmasi preferensi solusi yang diinginkan:

1. **Kebijakan Akses Kartu #3:**
   - **Pilihan 1 (Eksklusif Penuh):** Hanya Admin, Guru BK, dan Kepala Sekolah.
   - **Pilihan 2 (Rekomendasi Hibrida):** Admin, Guru BK, Kepala Sekolah, dan **Wali Kelas** (terkunci khusus rombelnya).

2. **Tampilan Slot Kartu #3 untuk Guru / Guru Piket:**
   - **Pendekatan UI-A (Rekomendasi UI):** Tampilkan Kartu Placeholder *"Akses Terbatas: Khusus Pimpinan, BK & Wali Kelas"* berikon gembok edukatif agar grid 2x2 tetap simetris, seimbang, dan informatif.
   - **Pendekatan UI-B:** Layout adaptif dinamis (kartu otomatis membentang/menyesuaikan tanpa kartu gembok).
   - **Pendekatan UI-C:** Ubah Kartu #3 menjadi *"Laporan Insiden yang Saya Laporkan"* (arsip catatan pribadi guru ybs).

