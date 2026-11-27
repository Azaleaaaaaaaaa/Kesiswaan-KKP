# ANALISIS HAK AKSES PERAN (RBAC), ISOLASI DATA WALI KELAS, DAN BATASAN OPERASIONAL DATA
**Proyek:** Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2 Jakarta  
**Dokumen:** `docs/10-rbac-and-data-isolation-analysis.md`  
**Status:** Draf Analisis & Spesifikasi Kebutuhan (Tahap Analisis SDLC)  
**Versi:** 1.0  
**Tanggal:** 21 Oktober 2026  

---

## 1. Pendahuluan & Latar Belakang

Berdasarkan pengujian langsung pada aplikasi kesiswaan dan masukan dari pengguna (*user review*), ditemukan beberapa catatan kritis terkait batas kewenangan (*Role-Based Access Control* - RBAC) dan visibilitas data antarpengguna:

1. **Akses Data Siswa oleh Wali Kelas:**
   Saat ini pengguna dengan peran **Wali Kelas** masih dapat melihat seluruh siswa dari seluruh kelas di sekolah pada menu **Data Siswa**. Padahal, tanggung jawab operasional dan pembinaan seorang wali kelas hanya terbatas pada **kelas binaannya sendiri**.
2. **Operasi Tambah, Ubah, dan Hapus (CRUD Data Master):**
   Pada menu **Data Siswa**, **Data Guru & Staf**, dan **Rombel Kelas**, tombol aksi `Tambah`, `Ubah`, dan `Hapus` masih muncul dan dapat diakses oleh role non-admin (seperti Wali Kelas dan Guru). Sesuai tata kelola administrasi sekolah, operasi manipulasi data pokok/master harus menjadi kewenangan eksklusif **Administrator Kesiswaan / Tata Usaha**.
3. **Penyusupan Fitur Admin di Dashboard Role Lain:**
   Pada antarmuka dashboard untuk Guru/Wali Kelas, masih terdapat komponen atau tombol pintasan yang kurang relevan dengan peran mereka (misalnya tombol navigasi yang membuka menu master dengan hak kelola data penuh atau kartu layanan yang bukan ranah pengajar).

Dokumen ini disusun untuk menyajikan **analisis mendalam mengenai hak akses per peran, data apa saja yang dapat di-input oleh masing-masing peran, rancangan isolasi data kelas binaan, serta pembersihan fitur dashboard** sebelum tahap implementasi kode dilakukan.

---

## 2. Analisis Isolasi Data Siswa untuk Wali Kelas

### 2.1. Perlukah Wali Kelas Melihat Siswa dari Kelas Lain?
> **Kesimpulan Analisis: TIDAK PERLU (Data Terisolasi / Restricted by Homeroom Class).**

**Justifikasi & Rationale:**
1. **Prinsip *Least Privilege* & Kerahasiaan Data Siswa:**
   Data siswa memuat informasi sensitif (NISN, data orang tua, nomor telepon, alamat, riwayat pelanggaran/poin, dan catatan presensi). Wali kelas lain tidak memiliki kepentingan operasional maupun wewenang membina siswa di luar rombel binaannya.
2. **Efisiensi Kerja Wali Kelas:**
   Wali kelas membuka menu siswa terutama untuk mencetak daftar hadir kelas, mengecek kontak orang tua siswa yang bermasalah, atau memantau kelengkapan profil rombelnya. Membatasi tabel langsung ke kelas binaannya memangkas waktu pencarian dan mencegah salah memilih siswa (misal siswa dengan nama mirip di rombel berbeda).
3. **Pengecualian Lintas Kelas Hanya untuk Guru BK & Admin:**
   * **Guru BK** wajib melihat seluruh siswa sekolah karena kasus konseling dan pemanggilan orang tua bisa datang dari siswa mana pun lintas rombel.
   * **Admin** membutuhkan visibilitas 100% untuk administrasi kenaikan kelas, mutasi, dan pelaporan sekolah.

### 2.2. Dampak Batasan Data pada Setiap Modul untuk Wali Kelas:
* **Menu Data Siswa (`StudentPanel`):**
  * Dropdown filter kelas dikunci (*locked*) atau hanya menampilkan kelas binaannya.
  * Tabel hanya memuat siswa yang terdaftar aktif di kelas binaan pada tahun ajaran aktif.
  * Tombol `Tambah Siswa`, `Ubah`, dan `Hapus` dihilangkan. Double-click pada baris tabel hanya membuka dialog *Detail Profil Siswa (Read-Only)*.
* **Menu Presensi Siswa (`AttendancePanel`):**
  * Pemilih kelas otomatis terpilih dan terkunci pada kelas binaannya, sehingga wali kelas tidak dapat menginput atau mengubah lembar presensi kelas guru lain.
* **Menu Kedisiplinan (`DisciplinePanel`):**
  * *Tab 1 (Catatan Pelanggaran Siswa):* **Khusus Siswa Kelas Binaan Saja.** Tabel riwayat pelanggaran hanya menampilkan insiden yang melibatkan siswa di kelas bimbingan wali kelas tersebut. Pelanggaran siswa di luar kelas bimbingannya **disembunyikan sepenuhnya**. Dropdown filter kelas `cbClassFilterTab1` dikunci (*locked*) ke kelas binaan.
  * *Tab 2 (Monitoring Poin & Status Ambang SP):* **Khusus Siswa Kelas Binaan Saja.** Hanya memantau akumulasi poin dan status sanksi SP siswa kelas bimbingannya. Dropdown `cbClassFilterTab2` terkunci ke kelas binaan.
  * *Dialog Catat Pelanggaran Baru:* Saat wali kelas menekan `+ Catat Pelanggaran`, pemilih siswa dibatasi secara otomatis hanya menampilkan daftar siswa di kelas binaannya saja.
  * *Tab 3 (Bimbingan Konseling) & Tab 4 (Master Aturan):* Bersifat tertutup / baca-saja tanpa akses edit sanksi tingkat sekolah.

---

## 3. Matriks Hak Akses & Operasi Data Terperinci (RBAC Matrix)

Berikut adalah pemetaan komprehensif mengenai **data apa saja yang dapat di-input, diubah, dihapus, atau hanya dibaca (Read-Only)** oleh masing-masing peran dalam sistem:

| Modul / Entitas Data | Administrator (`ADMIN`) | Wali Kelas (`WALI_KELAS`) | Guru Pengajar (`GURU`) | Guru BK (`GURU_BK`) | Siswa (`SISWA`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Data Induk Siswa** (`students`, `enrollments`) | **Full CRUD** (Tambah, Ubah, Hapus, Mutasi, Kenaikan Kelas) | **Read-Only (Khusus Kelas Binaan)** Melihat rincian profil siswa rombelnya | **Read-Only (Terbatas)** Mencari nama & kontak siswa untuk mapel | **Read-Only (Seluruh Sekolah)** Melihat profil siswa untuk konseling | **Read-Only (Profil Sendiri)** Melalui Portal Siswa |
| **Data Guru & Staf** (`teachers`) | **Full CRUD** (Tambah, Ubah, Hapus akun/staf) | **Read-Only** Direktori kontak & rekan guru | **Read-Only** Direktori kontak rekan guru | **Read-Only** Koordinasi kasus siswa | **Tidak Ada Akses** (Menu tersembunyi) |
| **Rombel & Kelas** (`classes`, `departments`) | **Full CRUD** (Buka kelas, atur jurusan, tunjuk wali kelas) | **Read-Only** Melihat struktur rombel | **Read-Only** Melihat struktur rombel | **Read-Only** Meninjau rombel untuk konseling | **Tidak Ada Akses** (Menu tersembunyi) |
| **Akun Pengguna** (`users`) | **Full CRUD** (Buat akun, reset kata sandi, ubah status) | **Tidak Ada Akses** (Menu tersembunyi) | **Tidak Ada Akses** (Menu tersembunyi) | **Tidak Ada Akses** (Menu tersembunyi) | **Ubah Kata Sandi Mandiri** |
| **Tahun Ajaran & Aturan Poin** (`academic_years`, `violation_types`) | **Full CRUD** (Buka tahun baru, tambah jenis pelanggaran) | **Read-Only** Melihat buku aturan tata tertib | **Read-Only** Melihat bobot poin pelanggaran | **Read-Only** Meninjau ambang sanksi SP | **Read-Only** Melihat daftar aturan & poin |
| **Presensi Harian** (`attendances`) | **Full Akses** (Koreksi absensi seluruh rombel) | **Input & Ubah (Khusus Kelas Binaan)** | **Input Presensi Jam Mapel** (Jika ditugaskan) | **Read-Only** Meninjau absensi alpa siswa bermasalah | **Read-Only (Presensi Sendiri)** |
| **Pelaporan Pelanggaran** (`violations`) | **Full CRUD** (Kelola seluruh pelanggaran sekolah) | **Input & Pantau (Khusus Kelas Binaan Saja)** Pelanggaran di luar kelasnya tersembunyi | **Input Pelanggaran** (Siswa mana pun yang melanggar di jam mapel) | **Full Akses Pelanggaran** (Lintas seluruh kelas untuk evaluasi BK) | **Read-Only (Pelanggaran Sendiri)** |
| **Tindak Lanjut & Sanksi SP** (`sanction_actions`) | **Full CRUD** (Validasi penyelesaian sanksi) | **Input Tindak Lanjut Kelas** (Pembinaan internal wali kelas) | **Tidak Ada Akses** (Hanya melapor insiden) | **Input & Eksekusi Sanksi** (Surat SP1-SP3, Panggilan) | **Read-Only (Status Sanksi Sendiri)** |
| **Sesi Konseling BK** (`counselings`) | **Read & Monitor** (Statistik umum kasus) | **Rekomendasikan Konseling** (Koordinasi ke BK) | **Tidak Ada Akses** (Privasi siswa & konselor) | **Full CRUD Konseling** (Catat sesi, rencana aksi, selesaikan) | **Tidak Ada Akses** (Catatan konseling bersifat rahasia) |
| **Kotak Aspirasi Siswa** (`feedbacks`, `responses`) | **Full Akses** (Moderasi pesan, balas tanggapan resmi) | **Tidak Ada Akses Operasional** (Fokus administrasi kelas) | **Tidak Ada Akses** | **Read & Balas (Kategori Pribadi/Konseling)** | **Input Aspirasi Mandiri & Baca Balasan** |
| **Pusat Laporan** (`ReportPanel`) | **Full Cetak/Ekspor** (Induk, Presensi, Pelanggaran, BK) | **Cetak Laporan Kelas** (Presensi & Pelanggaran rombelnya) | **Cetak Rekap Presensi Mapel** | **Cetak Laporan Kasus & Statistik BK** | **Tidak Ada Akses** |

---

## 4. Analisis Dashboard Per Role (Eliminasi Fitur Admin yang Masih Bocor)

Berikut adalah rincian penyesuaian dashboard per peran untuk menghilangkan tombol atau fungsi yang bukan wewenang perannya:

### 4.1. Dashboard Wali Kelas (`buildTeacherView` - Kondisi `isWaliKelas`)
* **Masalah Saat Ini:**
  * Tombol pintasan memuat *"Kotak Aspirasi Masuk"*, padahal wali kelas utamanya berfokus pada administrasi kelas dan pembinaan disiplin.
  * Kartu *"Data Siswa Kelas Saya"* mengarah ke `StudentPanel` yang saat ini masih memunculkan tombol *"Tambah Siswa"* dan seluruh kelas.
* **Perbaikan Desain:**
  * **Kartu Metrik (4 Kolom):** Tetap fokus pada kelas binaan: *Siswa Kelas Binaan*, *Tingkat Presensi Hari Ini*, *Siswa Tidak Hadir Hari Ini*, dan *Catatan Disiplin Kelas Binaan*.
  * **Pintasan Cepat Operasional:**
    1. `+ Isi Presensi Kelas Saya` $\rightarrow$ langsung buka lembar presensi kelas binaannya.
    2. `Data Siswa Kelas Saya` $\rightarrow$ buka `StudentPanel` dalam mode **Read-Only kelas binaan** (tanpa tombol Tambah/Ubah/Hapus).
    3. `Catat Pelanggaran Siswa` $\rightarrow$ buka form catat pelanggaran di `DisciplinePanel`.
    4. `Cetak Rekap Presensi Kelas` (Menggantikan Kotak Aspirasi) $\rightarrow$ buka Pusat Laporan terfilter kelas binaan.
  * **Tabel Pantauan:** Tetap menampilkan *Daftar Siswa Kelas Binaan yang Memerlukan Perhatian Khusus* (siswa dengan alpa berturut-turut atau berpoin aktif).

### 4.2. Dashboard Guru Pengajar Non-Wali Kelas (`buildTeacherView` - Guru Mapel)
* **Masalah Saat Ini:**
  * Kartu status menampilkan *"Kotak Aspirasi"* yang bukan tupoksi guru mata pelajaran biasa.
* **Perbaikan Desain:**
  * **Kartu Metrik:** Menampilkan ringkasan umum pengajar: *Status Mengajar (Aktif)*, *Buka Presensi*, *Tata Tertib & Buku Pelanggaran*, dan *Jadwal Mengajar*.
  * **Pintasan Cepat:**
    1. `Buka Lembar Presensi` (untuk mencatat kehadiran siswa saat mengajar).
    2. `Catat Pelanggaran Siswa` (untuk melaporkan siswa yang tidak tertib saat jam pelajaran).
    3. `Lihat Direktori Siswa (Read-Only)` (hanya untuk mencari kontak/nama siswa).
    4. `Buku Tata Tertib & Bobot Poin` (melihat aturan sanksi).

### 4.3. Dashboard Guru BK (`buildBkView`)
* **Analisis Saat Ini:**
  * Sudah cukup spesifik (Siswa SP aktif, Konseling aktif, Kasus selesai, Insiden minggu ini, dan Top 5 Siswa berisiko).
  * **Perbaikan:** Pastikan pintasan cepat tidak ada yang mengarah ke form input data master siswa/guru. Pintasan fokus pada: `+ Catat Sesi Konseling Baru`, `Monitoring Poin & SP`, `Cetak Surat Panggilan Ortu`, dan `Laporan Kasus BK`.

### 4.4. Dashboard Admin Kesiswaan (`buildAdminView`)
* **Analisis:** Satu-satunya role yang berhak menampilkan widget Action Hub Admin (Kotak Aspirasi & SP) serta 8 tombol pintasan lengkap termasuk Tambah Siswa, Tambah Guru, dan Pengaturan Rombel.

---

## 5. Rencana Perubahan Komponen UI & Service Backend

Untuk menerapkan batasan di atas secara elegan dan aman, berikut rancangan arsitektur perubahannya:

### 5.1. Refaktor Konstruktor & Penyerahan Konteks User (`currentUser`)
Semua panel modul master akan menerima parameter `User currentUser` dari `MainLayoutFrame`:
```java
// MainLayoutFrame.java
studentPanel = new StudentPanel(currentUser);
teacherPanel = new TeacherPanel(currentUser);
classRoomPanel = new ClassRoomPanel(currentUser);
```

### 5.2. Penyesuaian `StudentPanel.java`
1. **Pemeriksaan Peran (`currentUser.getRole()`):**
   * Jika `ADMIN`:
     * Tombol `Tambah Siswa`, `Ubah`, `Hapus` **ditampilkan**.
     * Dropdown `cbClassFilter` menampilkan opsi *"SEMUA KELAS"* dan seluruh kelas.
   * Jika `WALI_KELAS`:
     * Ambil `ClassRoom homeroom = masterDataService.getHomeroomByTeacherUserId(currentUser.getId())`.
     * Tombol `Tambah Siswa`, `Ubah`, `Hapus` **disembunyikan** (`setVisible(false)`).
     * Dropdown filter kelas **dikunci** (*disabled*) atau hanya memuat 1 item: `homeroom.getClassName()`.
     * Kueri data siswa otomatis menyaring parameter `classId = homeroom.getId()`.
     * Double click pada baris tabel membuka dialog rincian profil dalam mode **BACA-SAJA** (tidak ada tombol Simpan).
   * Jika `GURU_BK` atau `GURU`:
     * Tombol `Tambah Siswa`, `Ubah`, `Hapus` **disembunyikan**.
     * Filter kelas tetap dapat dipilih (untuk pencarian), tetapi aksi manipulasi data dinonaktifkan.

### 5.3. Penyesuaian `TeacherPanel.java`
* Jika `currentUser.getRole() == Role.ADMIN`:
  * Tombol `Tambah Guru`, `Ubah`, `Hapus` aktif.
* Jika `currentUser.getRole() != Role.ADMIN`:
  * Tombol `Tambah Guru` disembunyikan.
  * Tombol `Ubah` dan `Hapus` di toolbar disembunyikan.
  * Tabel bersifat *Direktori Tenaga Pendidik (Read-Only)*.

### 5.4. Penyesuaian `ClassRoomPanel.java`
* Jika `currentUser.getRole() == Role.ADMIN`:
  * Tombol `Tambah Kelas`, `Ubah`, `Hapus` aktif.
* Jika `currentUser.getRole() != Role.ADMIN`:
  * Tombol `Tambah Kelas`, `Ubah`, `Hapus` disembunyikan.
  * Panel hanya berfungsi menampilkan daftar rombel dan nama wali kelas yang bertugas (Read-Only).

### 5.5. Penyesuaian `DisciplinePanel.java` (Isolasi Pelanggaran Khusus Wali Kelas)
* Jika `currentUser.getRole() == Role.WALI_KELAS`:
  * Ambil `ClassRoom homeroom = masterDataService.getHomeroomByTeacherUserId(currentUser.getId())`.
  * **Tab 1 (Catatan Pelanggaran):**
    * Dropdown `cbClassFilterTab1` dikunci (*disabled*) ke kelas binaan atau hanya memuat opsi kelas binaannya.
    * Pemanggilan `disciplineService.findAllViolations(homeroom.getId(), search, startDate, endDate)` otomatis mengunci parameter `classId = homeroom.getId()`, sehingga insiden pelanggaran siswa kelas lain tidak dimuat.
  * **Tab 2 (Monitoring Poin & SP):**
    * Dropdown `cbClassFilterTab2` dikunci (*disabled*) ke kelas binaan.
    * Pemanggilan `disciplineService.getDisciplineSummaries(homeroom.getId(), 0)` otomatis mengunci parameter `classId = homeroom.getId()`.
  * **Dialog Catat Pelanggaran (`AddViolationDialog`):**
    * Dropdown siswa dibatasi (*filtered*) hanya memuat siswa yang terdaftar di kelas binaan wali kelas tersebut.
* Jika `currentUser.getRole() == Role.ADMIN` atau `Role.GURU_BK`:
  * Tetap memiliki visibilitas penuh seluruh kelas dan dapat memilih rombel secara bebas.

---

## 6. Pertanyaan Konfirmasi & Rekomendasi Keputusan

Sebelum melangkah ke tahap implementasi kode, mohon konfirmasi untuk 3 poin berikut:

1. **Akses Menu Kotak Aspirasi untuk Wali Kelas:**
   * *Rekomendasi:* Wali Kelas **tidak perlu** memiliki tombol *"Kotak Aspirasi Masuk"* di dashboardnya, dan tombol tersebut di dashboard wali kelas diganti dengan **"Cetak Rekap Presensi Kelas"** atau **"Buku Catatan Kedisiplinan Siswa"**. Apakah Anda setuju?
2. **Dialog Detail Siswa untuk Wali Kelas:**
   * Saat Wali Kelas mengklik ganda (*double click*) siswa kelas binaannya di `StudentPanel`, apakah sistem cukup menampilkan **dialog ringkasan informasi siswa (read-only)** yang berisi profil lengkap, nomor telepon orang tua, dan alamat (tanpa form edit)?
3. **Pencatatan Presensi oleh Wali Kelas:**
   * Pada menu **Presensi Siswa**, apakah rombel kelas untuk Wali Kelas harus langsung terkunci ke kelas binaannya saja (sehingga wali kelas tidak bisa mengutak-atik absensi kelas lain)?

---

## 7. Status Tahapan SDLC Saat Ini

* **Tahap Saat Ini:** Implementasi Hak Akses & Isolasi Data Selesai (Completed).
* **Hasil Verifikasi Teknis:**
  * Seluruh modul master (`StudentPanel`, `TeacherPanel`, `ClassRoomPanel`) telah menerima `currentUser`.
  * Hak manipulasi (Tambah, Ubah, Hapus) pada modul master kini eksklusif hanya untuk `ADMIN`.
  * Wali Kelas (`WALI_KELAS`) memiliki isolasi data penuh:
    * Pada menu **Data Siswa**, filter kelas terkunci ke rombel bimbingan (`homeroomClass`), double click hanya membuka profil detail read-only.
    * Pada menu **Kedisiplinan & Tata Tertib**, Tab 1 (Catatan Pelanggaran) dan Tab 2 (Monitoring Poin) terkunci ke rombel bimbingan dan kueri data hanya menarik siswa dari rombel bimbingan wali kelas.
    * Form input **Catat Pelanggaran** (`ViolationEntryDialog`) mengunci filter ke kelas bimbingan wali kelas sehingga siswa di luar bimbingan tidak muncul dalam daftar pilih.
    * Dashboard Wali Kelas & Guru telah dibersihkan dari pintasan *"Kotak Aspirasi Masuk"* dan disesuaikan dengan tupoksi masing-masing.
  * **Pengujian Unit Test:** 32/32 skenario pengujian lulus (`BUILD SUCCESS`).
  * **Build Paket Executable:** Berkas shaded JAR `target/kesiswaan-app-1.0.0.jar` telah diperbarui dan siap dijalankan untuk verifikasi.
* **Tindakan Berikutnya:** Menunggu ulasan dan persetujuan pengguna sebelum melangkah ke tahap pengujian menyeluruh bersama tim.
