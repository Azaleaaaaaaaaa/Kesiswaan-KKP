# Laporan Kemajuan Implementasi (Implementation Progress)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Konstruksi & Pengujian Kode) |
| **Sprint Selesai** | **Sprint 1, 2, 3, 4, & 5 (Seluruh Fitur Inti Selesai 100%)** |
| **Status Keseluruhan** | **TERVERIFIKASI & SELESAI (BUILD SUCCESS - 27/27 Tests Pass)** |
| **Tahap Berikutnya** | **Sprint 6: Pengemasan, Distribusi & Hardening Akhir** |
| **Tanggal Pembaruan** | 18 Oktober 2026 |

---

## 1. Ringkasan Sprint 1 (Pondasi & Autentikasi) — *Selesai*
* Konfigurasi Maven Wrapper portabel (`mvnw.cmd` / `mvnw`) & dependensi resmi.
* DDL 19 tabel fisik basis data relasional SQLite (`schema.sql` & `seeder.sql`).
* Autentikasi aman BCrypt, model pengguna, hak akses peran (*Role-Based Access Control*).
* Desain form login modern sesuai acuan `Design Reference/Login CSS.css`.

---

## 2. Ringkasan Sprint 2: Modul Data Induk & Dashboard Modern — *Selesai*

### 2.1 Pembaruan Sistem Desain & Token Warna (`UiTheme.java`)
* Mengadopsi seluruh token desain dari `Design Reference/DESIGN.md` dan `Design Reference/app-styles.css`:
  * *Sidebar Rail*: `SIDEBAR_BG = #0F174A` (Deep Midnight Navy), `SIDEBAR_TEXT_MUTED = #9AA5D4`.
  * *Aksen Primer*: `PRIMARY = #4353FF` (Royal Cobalt / Electric Indigo), `PRIMARY_DARK = #2333E7`.
  * *Kanvas & Kartu*: `CANVAS_BG = #EEF1FA`, `SURFACE_CARD = #FFFFFF`, `CARD_BORDER = #E2E7F5`.
  * *Warna Semantik Status*: `SUCCESS = #10B981` (Emerald), `WARNING = #F59E0B` (Amber), `DANGER = #EF4444` (Rose), `INFO = #3B82F6` (Blue), `INDIGO = #6366F1`.
* Penambahan 12 ikon vektor baru *Material Symbols* dalam format SVG (`dashboard`, `search`, `add`, `edit`, `delete`, `refresh`, `logout`, `meeting_room`, `groups`, `filter_list`, `check_circle`, `close`).
* Metode utilitas `UiTheme.styleTable(JTable)` untuk standardisasi tabel modern (tinggi baris 38px, font Plus Jakarta Sans, *alternating zebra rows*, border pemisah halus) dan `UiTheme.createBadge()` untuk status pill.

### 2.2 Model Entitas POJO & DAO Layer
* **`Department.java` & `DepartmentDao.java`**: Pengelolaan data program keahlian / jurusan (TKJ, TBSM, MPLB).
* **`AcademicYear.java` & `AcademicYearDao.java`**: Pengambilan tahun ajaran aktif dan riwayat semester.
* **`Teacher.java` & `TeacherDao.java`**: CRUD data guru pengajar, validasi keunikan NIP, penandaan status konselor BK.
* **`ClassRoom.java` & `ClassRoomDao.java`**: CRUD rombongan belajar (X, XI, XII), relasi jurusan, dan penugasan wali kelas binaan.
* **`Student.java` & `StudentDao.java`**:
  * CRUD data pokok siswa (NIS, NISN, Nama, Gender, Tempat/Tgl Lahir, Agama, Alamat, No HP Ortu, Status).
  * Relasi transaksi penempatan rombel aktif (`class_enrollments`) per tahun ajaran.
  * Pencarian instan multifilter (`search(keyword, classId, status)`).
  * Validasi integritas keunikan NIS/NISN di database.

### 2.3 Lapisan Logika Bisnis (*Service Layer*)
* **`MasterDataService.java`**: Manajemen referensi jurusan, kelas, dan kalkulasi ringkasan metrik statistik KPI dashboard.
* **`TeacherService.java`**: Validasi aturan bisnis guru dan verifikasi NIP unik.
* **`StudentService.java`**: Validasi kelengkapan data siswa, keunikan NIS, dan pendaftaran kelas aktif.

### 2.4 Lapisan Antarmuka Pengguna Desktop (*FlatLaf Modern UI*)
* **`MainLayoutFrame.java`**:
  * **Sidebar Rail (240px Fixed, `#0F174A`)**: Logo sekolah, navigasi menu bertombol *pill* aktif (`#4353FF`), chip profil pengguna aktif, dan tombol keluar (*logout*).
  * **Top Utility Bar (60px, Putih Bersih)**: Breadcrumb judul modul aktif, badge tahun ajaran 2026/2027 Ganjil, dan badge peran pengguna.
  * **Area Kerja Dinamis (*CardLayout*)**: Transisi mulus antar panel tanpa membuka jendela baru.
  * **Status Bar Footer**: Indikator status Siap, SQLite terhubung, dan jam digital aktual WIB.
* **`DashboardPanel.java`**:
  * Hero Welcome Card dengan gradien navy-indigo dan sapaan nama pengguna.
  * 4 Kartu Metrik KPI (Total Siswa, Dewan Guru, Rombel Kelas, Program Keahlian).
  * Bilah Pintasan Cepat (*Quick Actions*) untuk navigasi instan ke penambahan siswa, guru, dan kelas.
* **`StudentPanel.java` & `StudentFormDialog.java`**:
  * Bilah alat lengkap: Pencarian cepat (*Search box* pill), filter dropdown kelas, filter status kesiswaan.
  * Tabel FlatLaf modern dengan nomor urut, NIS, NISN, Nama, Gender, Kelas, Kontak Ortu, dan Lencana Status (*Pill Badge* berwarna).
  * Dialog modal formulir siswa lengkap dengan validasi error.
* **`TeacherPanel.java` & `TeacherFormDialog.java`**:
  * Tabel direktori guru, nomor telepon, dan badge peran khusus (Guru BK / Pengajar).
  * Modal input/edit data tenaga pendidik.
* **`ClassRoomPanel.java` & `ClassRoomFormDialog.java`**:
  * Tabel rombel kelas per tingkat dan penugasan wali kelas binaan.
  * Modal pengelolaan rombel belajar.

### 2.5 Fitur Pengelolaan Akun Pengguna Langsung (GUI User Management) & Penataan 3 Kolom Kredensial
* **Latar Belakang**: Memberikan kapabilitas kepada Admin untuk membuat dan mengelola akun akses bagi setiap peran (*role*) langsung saat aplikasi berjalan tanpa perlu menulis perintah SQL manual. Selain itu, mengakomodasi kebutuhan sekolah di mana identitas pemanggilan di dashboard (Nama Pengguna / Display Name) dipisahkan dari kredensial autentikasi (ID Unik Login seperti NIS untuk siswa, NIP atau email untuk guru/staf).
* **Fitur & Komponen yang Diterapkan**:
  * **Migrasi Skema Basis Data (`schema.sql` & `DatabaseConfig.java`)**:
    * Penambahan kolom `full_name TEXT NOT NULL DEFAULT ''` pada tabel `users`.
    * Migrasi otomatis aman saat inisialisasi basis data SQLite tanpa menghapus atau merusak data pengguna yang sudah tersimpan.
  * **Model POJO (`User.java`)**:
    * Penambahan atribut `fullName` beserta *fallback* cerdas `getDisplayName()` (menampilkan nama lengkap jika ada, atau kembali ke username jika kosong).
  * **DAO Layer (`UserDao.java`)**:
    * Pembaruan `createUser`, `findByUsername`, `search`, dan `mapResultSetToUser` agar mendukung pencarian fleksibel berbasis ID Login maupun Nama Lengkap, serta otentikasi login yang mendukung ID Unik / Nama.
  * **Business Service (`UserService.java`)**:
    * Validasi dan pembuatan akun dengan 3 atribut inti: Nama Pengguna, ID Unik Login, dan Kata Sandi.
  * **Formulir Pendaftaran Akun (`UserFormDialog.java`)**:
    * Penataan 3 kolom input utama yang jelas:
      1. *Nama Pengguna (Tampilan di Dashboard & Info)* — Contoh: *Ahmad Rizky Pratama* / *Drs. Budi Santoso*.
      2. *ID Unik untuk Login (NIS / NIP / Email)* — Contoh: *212210045* (NIS) / *NIP* / *email@smk.sch.id*.
      3. *Kata Sandi Awal* (dengan penyamaran karakter & opsi lihat sandi).
    * Pemilihan hak akses (*Role*), penanda akun aktif, serta opsi wajib ubah sandi pada login perdana.
  * **Tabel Antarmuka Akun Pengguna (`UserPanel.java`)**:
    * Tabel modern FlatLaf diperluas menjadi 8 kolom: `No`, `ID`, `ID Login (NIS/Email)`, `Nama Pengguna (Display)`, `Peran (Hak Akses)`, `Status Akun`, `Login Pertama?`, dan `Dibuat Pada`.
    * Perbaikan tata letak toolbar 2 baris agar tombol reset sandi dan filter status tidak tumpang tindih (*overlap*).
  * **Integrasi Tampilan Dashboard & Sidebar**:
    * `DashboardPanel.java`: Kartu *Hero Welcome* menyapa nama lengkap (*"Selamat Datang, [Nama Pengguna]"*).
    * `MainLayoutFrame.java`: Kartu profil sidebar menampilkan nama lengkap pengguna dan ID login di bawahnya. Chip tahun ajaran dirapatkan ke kanan atas berdampingan dengan badge peran pengguna yang kontras dan jelas.
    * `UserResetPasswordDialog.java`: Menampilkan konfirmasi reset dengan format Nama Pengguna (ID Login).

---

## 3. Ringkasan Sprint 3: Modul Presensi Harian & Rekapitulasi (Attendance) — *Selesai*

### 3.1 Model Entitas & DTO
* **`AttendanceStatus.java` (Enum)**: Nilai `HADIR`, `SAKIT`, `IZIN`, `ALPA` selaras dengan *CHECK constraint* tabel basis data `attendances`. Dilengkapi kode huruf singkat (H/S/I/A) dan pemetaan warna status.
* **`Attendance.java`**: POJO satu baris lembar presensi yang memuat informasi siswa (`studentNis`, `studentName`, `gender`), status kehadiran, tanggal, catatan bukti, waktu pembaruan, dan nama pengubah.
* **`AttendanceSummary.java`**: DTO rekapitulasi kehadiran per siswa (total pertemuan, jumlah H, S, I, A, persentase kehadiran bersih, dan penanda peringatan alpa).

### 3.2 Lapisan Akses Data (`AttendanceDao.java`)
* **`getSheet(classId, academicYearId, date)`**: Memuat seluruh siswa aktif yang terdaftar di kelas terkait. Siswa yang belum memiliki rekaman otomatis diinisialisasi dengan status **`HADIR`** dan `id = null` (efisiensi alur kerja guru/staf).
* **`saveBatch(rows, date, userId)`**: Menyimpan lembar presensi rombel dalam 1 transaksi atomik menggunakan teknik SQLite `INSERT INTO attendances (...) VALUES (...) ON CONFLICT(enrollment_id, attendance_date) DO UPDATE`.
* **Pencatatan Jejak Audit Otomatis (`audit_logs`)**: Jika rekaman yang sudah ada mengalami perubahan status (koreksi presensi), sistem otomatis mencatat detail perubahan (misal: *Alpa -> Izin*), user pengubah, dan waktu ke tabel `audit_logs` (memenuhi `US-11` / `ABS-02`).
* **`getRecapByClass(...)` & `getAlpaStatsByClass(...)`**: Menghitung rekapitulasi bulanan dan mendeteksi alpa beruntun atau akumulasi semester per siswa.

### 3.3 Lapisan Logika Bisnis (`AttendanceService.java`)
* **Validasi Tanggal**: Mencegah penginputan presensi di tanggal masa depan (*future date rejection*).
* **Kontrol Akses Peran (*RBAC*)**:
  * **ADMIN**: Akses penuh ke seluruh kelas dan tanggal (termasuk koreksi tanggal lampau).
  * **WALI_KELAS**: Akses penuh untuk rombel kelas binaannya.
  * **GURU / GURU_BK**: Guru piket dapat mengisi presensi kelas manapun HANYA untuk tanggal hari ini. Koreksi tanggal lampau dilarang.
  * **SISWA**: Tidak memiliki hak akses input/koreksi.
* **Peringatan Dini Kedisiplinan**: Mengidentifikasi siswa dengan akumulasi Alpa $\ge 3$ kali per semester atau kehadiran $< 80\%$ untuk koordinasi bersama Guru BK.

### 3.4 Antarmuka Pengguna FlatLaf Modern (`AttendancePanel.java` & `DatePickerField.java`)
* **Penyempurnaan Alur Berdasarkan Masukan Pengguna (Revisi Sprint 3)**:
  1. **Status Bawaan "Belum Input"**: Siswa yang belum dicatat kehadirannya pada tanggal tersebut berstatus `BELUM_INPUT` (badge abu-abu netral). Guru piket bertugas memverifikasi status kehadiran (Hadir/Sakit/Izin/Alpa) atau menggunakan tombol *"Setel Semua Hadir"*. Sistem memvalidasi agar lembar tidak disimpan dalam keadaan belum lengkap.
  2. **Penambahan Peran Resmi `GURU_PIKET`**: Menambahkan peran "Guru Piket" pada `Role.java`, migrasi otomatis constraint SQLite pada `DatabaseConfig.java`, lencana peran Teal pada header sidebar, dan opsi filter di panel pengguna. Guru piket berwenang menginput dan memverifikasi presensi harian seluruh rombel kelas.
  3. **Pemuatan Otomatis (*Auto-Load*) saat Pilih Kelas**: Mengubah pilihan kelas pada dropdown langsung memuat data lembar presensi kelas secara instan (*zero-click reload*), menggantikan tombol "Tampilkan" menjadi tombol "Muat Ulang" (*Refresh*).
  4. **Komponen Pemilih Tanggal Kalender Visual (`DatePickerField.java`)**: Menggantikan spinner angka manual dengan pop-up kalender bulanan interaktif berkontur FlatLaf, navigasi bulan/tahun, penonaktifan tanggal masa depan, dan pemilihan tanggal mundur (*backdate*) dengan sekali klik.
* **Tab 1: Input Presensi Harian**:
  * Filter kelas dengan auto-load, pemilih tanggal kalender visual `DatePickerField`, tombol pintas *"Muat Ulang"*.
  * Tombol aksi cepat **"Setel Semua Hadir"** (*Mark All Present*) dalam 1 klik.
  * Tabel lembar presensi interaktif dengan *Status Badge Pill* berwarna (Hijau: Hadir, Amber: Sakit, Biru: Izin, Merah: Alpa, Abu-abu: Belum Input), kolom catatan bukti, dan indikator status lembar.
  * Tombol utama **"Simpan Presensi Kelas"** dengan validasi kelengkapan input seluruh siswa.
* **Tab 2: Rekapitulasi Bulanan**:
  * Filter rombel kelas dengan auto-load, bulan (Januari–Desember), dan tahun.
  * Tabel rekap lengkap dengan kolom No, NIS, Nama, H, S, I, A, Total Pertemuan, % Kehadiran, dan Kolom Peringatan dengan lencana merah bagi siswa yang memerlukan perhatian.
* **Integrasi Workspace Desktop**:
  * Diintegrasikan ke Sidebar navigasi [`MainLayoutFrame.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java) (menu *Presensi Siswa*).
  * Tombol pintasan *"Presensi Siswa"* ditambahkan pada kartu akses cepat [`DashboardPanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/DashboardPanel.java).

### 3.5 Pemuatan Data Sampel Uji Coba (`sample_data.sql`)
* Disertakan data contoh 1 kelas (`X AKL 1`), 1 Wali Kelas, dan 5 siswa aktif agar antarmuka presensi dapat langsung dicoba dan diverifikasi tanpa harus menginput manual. Data contoh ini dapat dihapus kapan saja melalui GUI.

---

## 4. Hasil Pengujian Otomatis (*Unit Test Results*)

Seluruh 10 unit test otomatis dijalankan melalui Maven:

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.AttendanceServiceTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in AttendanceServiceTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DatabaseConfigTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in DatabaseConfigTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.MasterDataTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in MasterDataTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.SecurityUtilTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in SecurityUtilTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.UserServiceTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in UserServiceTest
[INFO] 
[INFO] Results:
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

* **Executable Fat JAR** telah diperbarui: `target/kesiswaan-app-1.0.0.jar` (ukuran ~39.4 MB).

---

## 4. Ringkasan Sprint 4: Modul Kedisiplinan Poin, Ambang Sanksi & Konseling BK — *Selesai*

### 4.1 Master 22 Jenis Pelanggaran & Klasifikasi Keparahan
* **Pelanggaran Ringan (5 - 10 Poin, 8 Jenis)**: Terlambat, atribut tidak lengkap, rambut tidak rapi, buang sampah sembarangan, riasan berlebihan, bolos jam pelajaran, main HP saat KBM, tidak ikut apel/upacara bendera.
* **Pelanggaran Sedang (15 - 35 Poin, 7 Jenis)**: Keluar gerbang tanpa izin, bolos sekolah, melompat pagar/jendela, merokok/vape, bermain judi/kartu, memantik keributan, merusak fasilitas sekolah.
* **Pelanggaran Berat (50 - 100 Poin, 7 Jenis)**: Perundungan (bullying), membawa senjata tajam/miras/petasan, pornografi, pencurian/pemalakan, perkelahian/tawuran, narkoba/zat adiktif, asusila/pelecehan seksual.

### 4.2 Ambang Batas Sanksi Bertingkat (*Sanction Thresholds*)
* **Status Aman (< 30 Poin)**: Pembinaan rutin oleh Wali Kelas / Guru Piket.
* **Surat Peringatan 1 / SP 1 (>= 30 Poin)**: Peringatan tertulis dan pembinaan terarah Wali Kelas.
* **Surat Peringatan 2 / SP 2 (>= 60 Poin)**: Teguran keras dan rujukan wajib ke Guru BK.
* **SP 3 / Panggilan Orang Tua (>= 100 Poin)**: Memicu penerbitan Surat Panggilan Orang Tua resmi.

### 4.3 Fitur Unggulan yang Diimplementasikan
1. **Perekaman Waktu & Pelapor Otomatis**:
   * Perekaman `incident_date` (kalender interaktif `DatePickerField`), `incident_time` (spinner jam `HH:mm`), dan `reported_by_teacher_id` yang mendeteksi otomatis akun guru yang sedang login.
2. **Lampiran Foto Bukti (*Photo Evidence*)**:
   * Fasilitas unggah foto bukti kejadian (`JFileChooser` filter *.jpg, *.png) yang disimpan ke `uploads/violations/` dengan nama unik.
   * `PhotoViewerDialog.java`: Dialog pop-up pratinjau foto penuh dengan penyesuaian rasio layar otomatis.
3. **Penerbitan Surat Panggilan Orang Tua Format PDF (`PdfLetterGenerator.java`)**:
   * Memanfaatkan pustaka OpenPDF untuk menghasilkan dokumen resmi ber-kop surat Yayasan Pendidikan Tanjung Priok SMK Tanjung Priok 2, rincian tabel riwayat pelanggaran dan poin, tanggal/jam pertemuan di ruang BK, serta 3 kolom tanda tangan (Wali Kelas, Guru BK, dan Kepala Sekolah).
4. **Isolasi Privasi & Kerahasiaan BK (*Confidentiality RBAC*)**:
   * `CounselingService.java`: Membatasi ketat modul konseling siswa hanya untuk peran `GURU_BK` dan `ADMIN`. Akun Guru biasa dan Siswa secara tegas diblokir dan ditampilkan layar kunci.
5. **Panel GUI Desktop Modern (`DisciplinePanel.java`)**:
   * Tab 1: Catatan Pelanggaran Siswa (Filter kelas, pencarian cepat, tombol aksi + Pelanggaran, Lihat Foto, Sanksi, Cetak PDF).
   * Tab 2: Monitoring Saldo Poin & Ambang Sanksi (Kartu statistik, tabel akumulasi poin siswa, status sanksi badge warna-warni).
   * Tab 3: Layanan Bimbingan Konseling (BK) Privat (Pencatatan sesi konsultasi, ringkasan masalah, rencana aksi solusi, dan penyelesaian kasus).
   * Tab 4: Master Aturan & Bobot Poin (Tabel 22 jenis pelanggaran standar terklasifikasi).
6. **Integrasi Sidebar & Dashboard**:
   * Tombol sidebar `"DISCIPLINE"` pada `MainLayoutFrame` aktif penuh.
   * Pintasan cepat "Kedisiplinan & BK" ditambahkan pada `DashboardPanel`.

### 4.6 Penyempurnaan Responsifitas & Kenyamanan Pengguna (Refinements Sprint 4)
Berdasarkan umpan balik langsung pengujian antarmuka:
1. **Penyesuaian Dimensi Jendela Popup & Layout Dashboard**:
   * **`ViolationEntryDialog.java`**: Ukuran jendela ditingkatkan dari `680x620` menjadi `920x750` (ukuran minimal `860x680`). Seluruh kontrol input (*date picker*, *time spinner*, deskripsi kronologi, lampiran foto, serta badge proyeksi saldo poin) tampil proporsional dan tidak terpotong pada resolusi maupun skala DPI Windows.
   * **`CounselingEntryDialog.java`**: Ukuran jendela ditingkatkan dari `650x620` menjadi `880x720` (ukuran minimal `820x660`), dengan tinggi area teks diskusi dan solusi yang lega serta nyaman dibaca.
   * **`DashboardPanel.java`**: Tata letak pintasan operasional dialihkan ke `GridLayout(0, 3, 14, 12)` dengan tinggi tombol seragam (44px) sehingga seluruh baris pintasan tampil utuh tanpa terpotong di bagian bawah. Label kartu statistik disederhanakan agar tidak mengalami *text clipping*.
2. **Optimalisasi Tab Monitoring Saldo Poin & Ambang Sanksi (Tab 2)**:
   * **Query Tangguh (`ViolationDao.java`)**: Penggunaan `LEFT JOIN` pada tahun ajaran dan relasi pendaftaran kelas agar siswa yang memiliki riwayat pelanggaran selalu terdeteksi akurat.
   * **Toggle Fleksibel Rombel**: Penambahan kontrol `JCheckBox` "Hanya Siswa Berpoin" pada bilah alat Tab 2. Pengguna dapat memilih melihat seluruh siswa dalam rombel (lengkap dengan status saldo 0 Poin - AMAN) maupun menyaring khusus siswa yang memiliki poin pelanggaran aktif.
   * **Navigasi Cepat Antar-Tab**: Tombol *"Lihat Riwayat Pelanggaran"* dan aksi *double-click* pada baris tabel monitoring langsung membuka Tab 1 dengan filter NIS siswa terpilih.
3. **Penyederhanaan Pemilihan Pelanggaran (Kategori Bertingkat + Pencarian Cepat)**:
   * **Popup Catat Pelanggaran**: Dilengkapi tombol *chip filter* tingkat keparahan (`[Semua (22)]`, `[Ringan (8)]`, `[Sedang (7)]`, `[Berat (7)]`) serta bilah pencarian teks langsung (*live search*). Petugas dapat menemukan jenis pelanggaran dalam 1-2 detik tanpa perlu melakukan scroll panjang pada 22 item.
   * **Tab 4 Master Aturan**: Dilengkapi 3 kartu banner ambang sanksi bertahap (SP 1 = 30 Poin, SP 2 = 60 Poin, SP 3 = 100 Poin), filter chip kategori keparahan, dan kolom pencarian kata kunci aturan tata tertib.
4. **Perbaikan Tata Letak Toolbar & Pencegahan Tumpang Tindih Tabel Data**:
   * **Tab 1 Catatan Pelanggaran (`DisciplinePanel.java`)**: Mengganti `FlowLayout` 1 baris yang panjang menjadi tata letak 2 baris terstruktur menggunakan `GridLayout(2, 1, 0, 8)`.
     * *Baris 1 (Pencarian & Filter)*: Input teks pencarian nama/NIS siswa, filter kelas, tombol Filter, dan tombol Muat Ulang.
     * *Baris 2 (Aksi Operasional & Sanksi)*: Tombol `+ Catat Pelanggaran` (Biru Primer), `Tindak Lanjut / Sanksi` (Amber `#D97706`), `Buat Surat Panggilan (PDF)` (Merah `#DC2626`), `Lihat Foto Bukti`, dan `Hapus Data`.
     * Menghilangkan fenomena tombol aksi meluap menimpa (*overlap*) baris atas tabel data secara permanen.
   * **Tab 2 & Tab 3 (`DisciplinePanel.java`)**: Ditata ulang menggunakan `BorderLayout` dengan pemisahan rapi antara filter rombel/status di sisi kiri dan tombol aksi dokumen di sisi kanan.
   * **Jendela Utama (`MainLayoutFrame.java`)**: Ukuran default jendela dinaikkan ke **`1360x850`** (dengan ukuran minimum `1150x720`) untuk memastikan keterbacaan optimal di berbagai skala layar desktop.

### 4.4 Opsi Penambahan & Pengelolaan Jenis Pelanggaran Baru (*Dynamic Master Rules*)
* **Latar Belakang & Kebutuhan Sekolah**: SMK Tanjung Priok 2 perlu beradaptasi secara fleksibel dengan pelanggaran-pelanggaran baru yang muncul sesuai karakteristik lingkungan sekolah (misal: knalpot brong, etika media sosial, atribut PKL, atau ketentuan lab/bengkel) di luar 22 daftar pelanggaran umum yang telah disediakan.
* **Komponen & Dialog Form Baru (`ViolationTypeFormDialog.java`)**:
  * Modal input data: **Nama Aturan / Pelanggaran**, **Kategori Bidang** (disediakan 10 opsi rekomendasi standar dan bersifat *editable* untuk kategori kustom), **Tingkat Keparahan** (`RINGAN`, `SEDANG`, `BERAT`), dan **Bobot Poin** (`JSpinner` rentang 1 - 100 dengan rekomendasi poin otomatis sesuai tingkat keparahan).
  * Kartu indikator dampak ambang sanksi (30 poin SP1, 60 poin SP2, 100 poin SP3).
* **Integrasi Tab 4 Master Aturan (`DisciplinePanel.java`)**:
  * Ditambahkan 3 tombol aksi pada toolbar Tab 4: **`+ Tambah Aturan Baru`**, **`Edit Aturan`**, dan **`Hapus`**.
  * Dukungan *double-click* langsung pada baris tabel master untuk membuka dialog edit.
  * Proteksi hak akses (*RBAC*): Hanya peran **`ADMIN`** dan **`GURU_BK`** yang diizinkan memodifikasi master tata tertib sekolah.
  * Validasi pengapusan aman (*foreign key guard*): Aturan yang sudah tercatat pada histori pelanggaran siswa tidak dapat dihapus sembarangan guna menjaga integritas data masa lalu.
* **Pintasan Cepat (*Quick Add*) pada Form Pencatatan (`ViolationEntryDialog.java`)**:
  * Tombol **`+ Jenis Baru...`** ditambahkan di sebelah chip kategori pada dialog pencatatan pelanggaran, sehingga Guru BK atau Admin dapat langsung mendaftarkan jenis pelanggaran baru di tempat tanpa harus menutup form pencatatan. Pelanggaran baru langsung terseleksi otomatis dan poin langsung dikalkulasikan.

### 4.5 Sistem Pilihan Dokumen Fleksibel: Surat Peringatan Siswa vs Surat Panggilan Orang Tua (Opsi 3)
* **Kebutuhan Pedagogis & Operasional**: Tidak semua pelanggaran tata tertib (terutama pada tahap SP 1 / 30 poin) harus langsung mengundang fisik orang tua ke sekolah karena dapat menyita waktu kerja orang tua siswa. Sekolah membutuhkan opsi penerbitan dokumen yang fleksibel:
  1. **Surat Peringatan 1 / 2 & Surat Pernyataan Siswa**: Ditujukan kepada siswa bersangkutan, memuat butir komitmen/perjanjian tertulis siswa, ditandatangani siswa, wali kelas, guru BK, dan dibawa pulang untuk ditandatangani orang tua sebagai bukti mengetahui.
  2. **Surat Panggilan Orang Tua Resmi**: Mengundang orang tua hadir ke Ruang BK / Sekolah untuk audiensi kasus (SP 1, SP 2, atau SP 3 Konferensi Kasus).
* **Pembaruan Generator Dokumen (`PdfLetterGenerator.java`)**:
  * Menambahkan generator khusus `generateStudentWarningLetter(...)` format A4 OpenPDF yang memuat kop surat resmi, identitas siswa, rincian tabel pelanggaran, butir teks janji/pernyataan siswa, batas tanggal pengembalian surat, dan blok 4 tanda tangan (Siswa, Orang Tua, Wali Kelas, Guru BK, serta Mengetahui Kepala Sekolah).
  * Memperbarui `generateParentNoticeLetter(...)` dengan dukungan kustomisasi perihal surat resmi sesuai tahapan ambang batas.
* **Pembaruan Antarmuka Dialog (`ParentNoticeDialog.java`)**:
  * Menyediakan dropdown pilihan 5 jenis dokumen resmi dengan auto-rekomendasi cerdas berdasarkan akumulasi poin siswa.
  * Form adaptif dinamis: menampilkan bidang jadwal pertemuan jika memilih Surat Panggilan Orang Tua, atau menampilkan batas tanggal pengembalian dan kartu catatan pembinaan jika memilih Surat Peringatan Siswa.
  * Integrasi tombol di Tab 1 dan Tab 2 diperbarui menjadi **`Cetak Surat SP / Panggilan (PDF)`**.

---

## 5. Hasil Verifikasi Pengujian Otomatis (*Unit Test Suite*)

Eksekusi pengujian dengan Maven Wrapper (`.\mvnw.cmd test`):

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.AttendanceServiceTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in AttendanceServiceTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DatabaseConfigTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in DatabaseConfigTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.DisciplineServiceTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- in DisciplineServiceTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.MasterDataTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in MasterDataTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.SecurityUtilTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in SecurityUtilTest
[INFO] Running id.sch.smktanjungpriok2.kesiswaan.UserServiceTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in UserServiceTest
[INFO] 
[INFO] Results:
[INFO] Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

* **Revisi Sprint 4 (Feedback Uji Coba & Optimasi Kinerja/Respon UI)**:
  1. Otomatisasi nama wali kelas asli dari database pada form penerbitan surat SP / Panggilan.
  2. Penambahan filter rentang tanggal kejadian pelanggaran interaktif (DatePickerField) di Tab 1.
  3. Interactive sorting pada seluruh kolom tabel data (`setAutoCreateRowSorter` dengan penanganan tipe data enum & pemetaan model row index `convertRowIndexToModel`).
  4. Penataan ulang layout surat SP pada `PdfLetterGenerator` menjadi pas tepat **1 lembar halaman A4** dengan semua 5 tanda tangan lengkap.
  5. **Perbaikan Degradasi Respon & Error Klik Header Tabel / Pergantian Menu**:
     - **Pemberantasan `ClassCastException` pada TableRowSorter**: Kolom enum (`SeverityLevel`, `SanctionStatus`, `SanctionLevel`, `CounselingStatus`) kini memiliki `getColumnClass` bertipe enum asli yang mengimplementasikan `Comparable`, sehingga pengurutan asc/desc berjalan lancar tanpa error type-casting.
     - **Pemulihan FlatLaf Native Header Renderer**: Tidak lagi menimpa `header.setDefaultRenderer()` dengan anonymous renderer, sehingga panah/indikator sorting FlatLaf tampil mulus dan responsive.
     - **Pencegahan Cascading ActionEvents**: Menambahkan pengaman `suppressFilterEvents` pada `JComboBox` kelas di `DisciplinePanel`, mencegah 25+ query SQL berulang yang sebelumnya membekukan Swing EDT saat modul dibuka.
     - **Transisi Menu Instan pada MainLayoutFrame**: Memanggil `cardLayout.show(...)` secara langsung sebelum memuat data agar antarmuka berpindah seketika tanpa jeda lag.
     - **Optimasi Konkurensi SQLite**: Mengaktifkan `PRAGMA journal_mode = WAL;`, `PRAGMA busy_timeout = 5000;`, dan `PRAGMA synchronous = NORMAL;` di `DatabaseConfig` untuk meniadakan potensi *database lock*.
     - **Flyweight Badge Cell Renderer**: Mengganti instansiasi ratusan objek `JPanel` dan `JLabel` baru per frame rendering dengan `UiTheme.BadgeCellRenderer` yang dapat digunakan kembali (*zero GC thrashing*).
     - **Pengujian Otomatis (*Automated Stress Test*)**: Menambahkan `TableSortingAndNavigationTest` (22/22 tes lolos 100%) yang menguji pengurutan bolak-balik seluruh kolom tabel dan perpindahan menu cepat tanpa kendala.
* **Executable Fat JAR** terbarui: `target/kesiswaan-app-1.0.0.jar`.

---

## 6. Ringkasan Sprint 5: Kotak Aspirasi Siswa, Pelaporan Eksekutif (Excel & PDF), & Portal Siswa — *Selesai*

Implementasi penuh sesuai spesifikasi [09-sprint-5-feedback-reporting-spec.md](file:///g:/Kuliahan/KKP/docs/09-sprint-5-feedback-reporting-spec.md):

### 6.1 Modul Kotak Aspirasi & Feedback Siswa (`FDB-01` s/d `FDB-07`)
* **Model & Enum**:
  * [`FeedbackStatus.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/FeedbackStatus.java): Status penanganan terukur (`BARU`, `DIBACA`, `DIPROSES`, `SELESAI`) terintegrasi dengan `UiTheme.BadgeCellRenderer`.
  * [`FeedbackCategory.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/FeedbackCategory.java), [`Feedback.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/Feedback.java), [`FeedbackResponse.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/FeedbackResponse.java).
* **DAO & Service Layer**:
  * [`FeedbackCategoryDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/FeedbackCategoryDao.java), [`FeedbackDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/FeedbackDao.java), [`FeedbackResponseDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/FeedbackResponseDao.java).
  * [`FeedbackService.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/FeedbackService.java): Validasi input, transisi status otomatis `BARU -> DIBACA` saat dibuka petugas, pengiriman tanggapan resmi tertulis (*Official Written Response*), isolasi riwayat per siswa, dan proteksi moderasi pesan khusus `ADMIN`.
* **Antarmuka Pengguna Desktop (`ui.feedback`)**:
  * [`FeedbackPanel.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java): Kotak masuk aspirasi staf dengan lencana aspirasi belum dibaca, pencarian bebas, filter kategori, filter status, filter rentang tanggal, moderasi pesan, dan penambahan kategori baru.
  * [`FeedbackDetailDialog.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackDetailDialog.java): Rincian pesan siswa, riwayat percakapan tanggapan resmi sekolah, dan form balasan staf.
  * [`FeedbackSubmissionDialog.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackSubmissionDialog.java): Form pengajuan aspirasi siswa dengan rute tujuan otomatis per kategori.

### 6.2 Pusat Pelaporan Eksekutif Terpadu (`LAP-01` s/d `LAP-05`)
* **Service & Generator Dokumen**:
  * [`ReportService.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/ReportService.java): Agregator data laporan induk siswa, rekapitulasi presensi bulanan, buku kendali pelanggaran & saldo poin, serta statistik kasus BK non-rahasia (*non-confidential summary*).
  * [`ExcelReportGenerator.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/util/ExcelReportGenerator.java): Ekspor berkas `.xlsx` berformat rapi (header Navy `#0F174A`, zebra rows, border halus, auto-fit kolom) menggunakan Apache POI.
  * [`PdfReportGenerator.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/util/PdfReportGenerator.java): Ekspor berkas `.pdf` resmi ber-kop Yayasan Pendidikan Tanjung Priok SMK Tanjung Priok 2 dan blok pengesahan tanda tangan menggunakan OpenPDF.
* **Antarmuka Pusat Laporan**:
  * [`ReportPanel.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPanel.java): 4 kartu laporan eksekutif dengan filter adaptif dan tombol cetak PDF / ekspor Excel.

### 6.3 Portal Dashboard Mandiri Siswa (`PTL-01` s/d `PTL-04`)
* [`StudentPortalPanel.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/portal/StudentPortalPanel.java):
  * Banner profil siswa & 4 kartu indikator kesiswaan (Saldo Poin, Status Sanksi, % Kehadiran, dan Jumlah Aspirasi).
  * 3 Tab mandiri: *Aspirasi & Masukan Saya*, *Riwayat Kehadiran Saya (Baca-Saja)*, dan *Riwayat Poin & Pelanggaran Saya (Baca-Saja)*.
* Integrasi penuh pada [`MainLayoutFrame.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java) dan [`DashboardPanel.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/DashboardPanel.java).

### 6.4 Penyempurnaan Dashboard Berbasis Peran (*Role-Tailored Dashboard*)
* **Spesifikasi Teknis**: [`09b-dashboard-role-customization-spec.md`](file:///g:/Kuliahan/KKP/docs/09b-dashboard-role-customization-spec.md).
* **Layanan Agregasi Data (`DashboardService.java`)**:
  * `getTeacherDashboardData(user)`: Agregasi metrik kelas binaan, rasio gender siswa, rekap presensi hari ini (Hadir, Sakit, Izin, Alpa, Belum Input), dan daftar siswa kelas binaan yang memerlukan perhatian khusus.
  * `getBkDashboardData()`: Agregasi siswa berstatus sanksi aktif (SP1, SP2, SP3), sesi konseling aktif, kasus selesai bulan berjalan, insiden baru minggu ini, dan Top 5 siswa berisiko tertinggi.
  * `getAdminDashboardData()`: Metrik makro sekolah, status operasional kesiswaan, peringatan aspirasi belum dibalas, dan total pelanggaran hari ini.
* **DAO Layer**:
  * [`TeacherDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/TeacherDao.java): Penambahan `findByUserId(int userId)`.
  * [`ClassRoomDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/ClassRoomDao.java): Penambahan `findByHomeroomTeacherId(int teacherId)`.
* **Antarmuka Pengguna Adaptif (`DashboardPanel.java`)**:
  * *Teacher View (Wali Kelas / Guru)*: Kartu metrik kelas binaan, pintasan satu-klik *"Isi Presensi Kelas Saya"* dengan auto-select rombel pada `AttendancePanel`, dan tabel siswa binaan berpoin.
  * *BK View (Guru BK)*: Kartu metrik sanksi SP dan sesi konseling, pintasan cepat bimbingan konseling, dan tabel Top 5 siswa berisiko.
  * *Admin View*: Bilah peringatan operasional kesiswaan (*Alert Box*) dan pintasan master data.
* **Pengujian Otomatis**: [`DashboardServiceTest.java`](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/DashboardServiceTest.java) (4 unit tests, total test suite: 31/31 passing).

### 6.5 Penyempurnaan Dashboard Admin & Sinkronisasi Data SP Aktif (Opsi 1 - Action Cards Hub)
* **Koreksi Data Perhitungan Status SP Aktif**:
  * Sebelumnya, `totalActiveSp` dihitung murni berdasarkan akumulasi poin (`points >= 30`), sehingga siswa yang semua pelanggarannya sudah diselesaikan (`status = 'SELESAI'`) di menu Kedisiplinan tetap terhitung memiliki SP aktif.
  * Diperbarui pada [`StudentDisciplineSummary.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/StudentDisciplineSummary.java), [`ViolationDao.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/ViolationDao.java), dan [`DashboardService.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DashboardService.java) dengan menambahkan metrik `unhandledViolations` melalui subquery ke tabel `sanction_actions`.
  * Status SP hanya dihitung aktif jika `unhandledViolations > 0`. Pada tabel monitoring kedisiplinan, siswa yang poinnya mencapai ambang sanksi namun seluruh sanksinya telah selesai ditandai badge hijau `[SP X (Tuntas)]` dan SP aktif bernilai 0.
* **Implementasi Antarmuka Baru (Opsi 1 - Action Cards Hub)**:
  * Menghilangkan alert banner kuning statis yang sebelumnya memicu *layout shifting* pada grid 4 Stat Cards utama.
  * Menempatkan 4 Stat Cards utama (*Total Siswa*, *Tenaga Pendidik*, *Rombongan Belajar*, *Program Keahlian*) secara stabil di posisi teratas tepat di bawah Hero Card.
  * Menambahkan section widget modern **"Agenda & Tindak Lanjut Segera Hari Ini"** berbasis 2 kartu aksi terpisah:
    1. **Kotak Aspirasi Siswa**: Menampilkan badge `[ X Baru ]` berlatar biru dengan tombol *"Buka Kotak Aspirasi"* jika ada masukan baru, atau badge hijau `[ ✓ Semua Tuntas ]` dengan tombol *"Lihat Riwayat Aspirasi"* jika semua aspirasi telah diproses.
    2. **Penanganan Disiplin & SP**: Menampilkan badge merah `[ X Kasus Aktif ]` dengan tombol *"Tangani Sanksi Sekarang"* jika terdapat kasus SP belum tuntas, atau badge hijau `[ ✓ Semua Tuntas ]` dengan tombol *"Buku Kedisiplinan"* jika seluruh tindakan sanksi telah diselesaikan.
  * Pintasan cepat operasional diperluas menjadi grid 4 kolom rapi (8 tombol navigasi cepat).

### 6.6 Analisis Hak Akses Peran (RBAC) & Isolasi Data Siswa Wali Kelas
* **Dokumen Spesifikasi**: [`10-rbac-and-data-isolation-analysis.md`](file:///g:/Kuliahan/KKP/docs/10-rbac-and-data-isolation-analysis.md).
* **Fokus Analisis**:
  * Pembatasan visibilitas data siswa khusus kelas binaan bagi Wali Kelas.
  * Pembatasan hak manipulasi data pokok (Tambah/Ubah/Hapus pada Data Siswa, Guru, dan Rombel) hanya untuk `ADMIN`.
  * Matriks CRUD per peran untuk seluruh 11 entitas operasional kesiswaan.
  * Pembersihan pintasan/fitur admin yang tidak relevan dari Dashboard Wali Kelas dan Guru Pengajar.
* **Status**: Disetujui oleh pengguna untuk dilanjutkan ke implementasi.

### 6.7 Implementasi Hak Akses (RBAC) & Isolasi Data Rombel Kelas Bimbingan (Selesai)
* **Pemberian Konteks User (`currentUser`) ke Seluruh Modul Master**:
  * [`MainLayoutFrame.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/dashboard/MainLayoutFrame.java): Mengirimkan `currentUser` ke konstruktor `StudentPanel`, `TeacherPanel`, dan `ClassRoomPanel`.
* **Data Induk Siswa (`StudentPanel.java` & `StudentFormDialog.java`)**:
  * Tombol `Tambah Siswa`, `Ubah`, dan `Hapus` disembunyikan untuk seluruh peran non-admin (`WALI_KELAS`, `GURU`, `GURU_BK`).
  * Double-click dan tombol *"Lihat Rincian"* pada baris tabel membuka dialog profil siswa dalam mode **Read-Only** (semua input disabled, tombol simpan disembunyikan).
  * Untuk peran `WALI_KELAS`: Dropdown filter kelas otomatis terkunci (*disabled*) ke rombel bimbingan (`homeroomClass`), dan kueri tabel hanya mengambil siswa yang terdaftar di kelas bimbingannya.
* **Data Guru & Rombel Kelas (`TeacherPanel.java` & `ClassRoomPanel.java`)**:
  * Tombol `Tambah Guru/Kelas`, `Ubah`, dan `Hapus` disembunyikan untuk non-admin. Double click edit dinonaktifkan untuk non-admin (hanya berfungsi sebagai direktori referensi).
* **Kedisiplinan & Tata Tertib (`DisciplinePanel.java` & `ViolationEntryDialog.java`)**:
  * Untuk peran `WALI_KELAS`:
    * Dropdown kelas pada Tab 1 (Catatan Pelanggaran) dan Tab 2 (Monitoring Poin) otomatis terkunci ke rombel bimbingan dan di-disable.
    * Kueri pemuatan data pelanggaran dan saldo poin siswa otomatis terisolasi hanya untuk rombel kelas bimbingan wali kelas tersebut (siswa di luar kelas binaannya tidak tampil).
    * Dialog pencatatan pelanggaran baru (`ViolationEntryDialog`) mengunci filter ke kelas bimbingan sehingga daftar pilihan siswa hanya menyajikan siswa kelas bimbingan wali kelas bersangkutan.
* **Pembersihan Dashboard Wali Kelas & Guru Pengajar (`DashboardPanel.java`)**:
  * Menghapus stat card dan tombol *"Kotak Aspirasi Masuk"* dari dashboard Guru & Wali Kelas.
  * Menggantinya dengan pintasan administrasi kelas (*Laporan Rekap Kelas*, *Buku Aturan Tata Tertib*).
* **Verifikasi Otomatis**:
  * Penambahan unit test resolusi kelas binaan [`MasterDataTest.java`](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/MasterDataTest.java).
  * Seluruh test suite passing: **32/32 unit tests lulus** (`BUILD SUCCESS`).
  * Re-packaging shaded JAR: `target/kesiswaan-app-1.0.0.jar` siap dijalankan.

### 6.8 Implementasi Hak Akses Guru Piket & Tampilan Dashboard Pos Piket (Selesai)
* **Dokumen Spesifikasi**: [`11-guru-piket-role-analysis.md`](file:///g:/Kuliahan/KKP/docs/11-guru-piket-role-analysis.md).
* **Isolasi Menu Kotak Aspirasi (`MainLayoutFrame.java` & `FeedbackService.java`)**:
  * Tombol navigasi Kotak Aspirasi di sidebar kiri disembunyikan untuk peran `GURU_PIKET`, `WALI_KELAS`, dan `GURU`. Hanya ditampilkan untuk `ADMIN` dan `GURU_BK`.
  * Metode `navigateTo` di frame utama dan `ensureStaffAccess` pada service backend memproteksi akses secara ketat jika pengguna non-admin/BK mencoba mengakses modul ini.
* **Kedisiplinan & Tata Tertib Pos Piket (`DisciplinePanel.java`)**:
  * Guru Piket memiliki hak akses mencatat pelanggaran (`+ Catat Pelanggaran`) untuk siswa dari rombel kelas mana pun (X, XI, XII).
  * Tombol *"Tindak Lanjut / Sanksi"* dan *"Cetak Surat SP / Panggilan"* disembunyikan dari toolbar Tab 1 dan Tab 2 untuk Guru Piket.
  * Tab Konseling BK terkunci privat dan tab Master Aturan berstatus *Read-Only*.
* **Dashboard Pos Piket Terpadu (`DashboardPanel.java` & `DashboardService.java`)**:
  * Menambahkan DTO `PiketDashboardData` dan metode `getPiketDashboardData()`.
  * Menampilkan 4 Stat Cards real-time hari ini (*Kehadiran Hari Ini*, *Siswa Terlambat*, *Insiden Pelanggaran Hari Ini*, dan *Status Tugas Piket*).
  * Menampilkan 4 tombol aksi cepat pos gerbang serta tabel monitoring real-time rekap pelanggaran yang dicatat hari ini.
* **Verifikasi Otomatis**:
  * Ditambahkan unit test `testPiketDashboardData()` pada [`DashboardServiceTest.java`](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/DashboardServiceTest.java).
  * Seluruh test suite berhasil: **33/33 unit tests lulus (`BUILD SUCCESS`)**.
  * Berkas shaded executable JAR `target/kesiswaan-app-1.0.0.jar` diperbarui dan siap dijalankan.

### 6.9 Revisi Pencatatan Pelanggaran: Pelapor Otomatis Terhubung ke Akun Login (Selesai)
* **Dokumen Spesifikasi**: [`08b-sprint-4-reporter-revision.md`](file:///g:/Kuliahan/KKP/docs/08b-sprint-4-reporter-revision.md).
* **Skema & Migrasi Basis Data (`schema.sql` & `DatabaseConfig.java`)**:
  * Menambahkan kolom `reported_by_user_id INTEGER REFERENCES users(id) ON DELETE SET NULL` pada tabel `violations` beserta migrasi otomatis saat aplikasi dijalankan.
* **Model, DAO & Service Layer (`Violation.java`, `ViolationDao.java`, `DisciplineService.java`)**:
  * `DisciplineService.recordViolation(violation, currentUser)` secara otomatis mengikat `reportedByUserId` dengan ID akun yang sedang login serta menautkan `reportedByTeacherId` apabila akun terhubung ke profil guru.
  * Kueri `ViolationDao.findAllViolations` dan `findViolationsByStudent` kini melakukan `LEFT JOIN users` sehingga nama pelapor selalu tampil akurat baik untuk akun Guru (`GURU`, `GURU_PIKET`, `WALI_KELAS`, `GURU_BK`) maupun akun non-guru (`ADMIN`).
* **Antarmuka Dialog Catat Pelanggaran (`ViolationEntryDialog.java`)**:
  * Menghapus dropdown manual `cbTeacher` ("Guru Pelapor / Piket") dan menggantinya dengan kolom baca-saja (**"Dilaporkan oleh"**) yang langsung menampilkan nama lengkap dan peran akun yang sedang digunakan (misal: `Afrita Bachtiar (Guru BK)`).
* **Pengujian Otomatis (`DisciplineServiceTest.java`)**:
  * Menambahkan unit test `testRecordViolationAutomaticallyLinksCurrentUserAsReporter()` untuk memverifikasi pencatatan pelapor otomatis dari akun `adminUser` maupun akun guru.

---

## 7. Cara Menjalankan & Menguji Aplikasi

Jalankan perintah ini di terminal:

```powershell
.\mvnw.cmd exec:java
```

* **Kredensial Login Bawaan (*Default Admin*):**
  * **Username:** `admin`
  * **Password:** `admin123`
* **Langkah Menguji Modul Sprint 5 (Kotak Aspirasi, Pusat Laporan & Portal Siswa):**
  1. Login sebagai `admin`, lalu klik menu **"Kotak Aspirasi"** di sidebar kiri.
  2. Klik **"+ Input Aspirasi Siswa"** untuk membuat contoh aspirasi siswa, lalu klik 2x pada baris tabel untuk membuka dialog **"Buka & Tanggapi Aspirasi"** dan kirim tanggapan tertulis resmi sekolah.
  3. Klik menu **"Pusat Laporan"** di sidebar kiri untuk mengekspor laporan Data Siswa, Rekap Presensi, Kedisiplinan & Poin, serta Statistik BK ke dalam format **PDF Resmi** maupun **Excel (`.xlsx`)**.
  4. Untuk menguji **Portal Mandiri Siswa**, buat akun baru dengan peran **Siswa** di menu **Akun Pengguna** (gunakan NIS siswa pada kolom ID Login), lalu login menggunakan akun siswa tersebut.
