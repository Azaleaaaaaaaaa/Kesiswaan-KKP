# SPESIFIKASI PENYEMPURNAAN DASHBOARD BERBASIS PERAN (ROLE-TAILORED DASHBOARD)
**Proyek:** Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2 Jakarta  
**Dokumen:** `docs/09b-dashboard-role-customization-spec.md`  
**Status:** Draf Pengajuan Spesifikasi (Menunggu Persetujuan Pengguna)  
**Versi:** 1.0  
**Tanggal:** 20 Oktober 2026  

---

## 1. Latar Belakang & Urgensi

Berdasarkan evaluasi kesiapan aplikasi sebelum diserahkan kepada tim penguji (*User Acceptance Testing* / UAT), ditemukan bahwa saat ini pengguna dengan peran **Admin Kesiswaan**, **Wali Kelas / Guru**, dan **Guru BK (Bimbingan Konseling)** masih disuguhkan antarmuka ringkasan dashboard yang sama persis (`DashboardPanel.java`). 

Meskipun modul fungsional inti (Presensi, Kedisiplinan, Konseling, Aspirasi, dan Laporan) telah selesai 100%, tampilan dashboard yang bersifat seragam (generik) memiliki kekurangan:
1. **Bagi Wali Kelas / Guru**: Kartu metrik total siswa se-sekolah dan total rombel kurang relevan dengan tugas harian mereka yang berfokus pada **pemantauan kehadiran dan kedisiplinan siswa di kelas binaannya sendiri**.
2. **Bagi Guru BK**: Tidak adanya indikator langsung terkait **jumlah siswa berstatus SP (Surat Peringatan)**, **sesi konseling aktif**, dan **daftar siswa berisiko tinggi (akumulasi poin tertinggi)** memaksa Guru BK harus membuka tab-tab lain terlebih dahulu.
3. **Bagi Admin**: Belum adanya bilah peringatan (*alert indicator*) untuk aspirasi siswa yang belum direspon atau eskalasi sanksi baru.

Oleh karena itu, diperlukan **Penyempurnaan Dashboard Berbasis Peran (*Role-Tailored Dashboard*)** agar setiap pengguna mendapatkan ringkasan data, metrik performa (KPI), dan pintasan aksi yang relevan secara kontekstual sejak pertama kali login.

---

## 2. Matriks Analisis Kebutuhan Antarmuka Per Peran

Berikut adalah rancangan diferensiasi dashboard yang akan disesuaikan:

| Komponen Dashboard | Peran: Admin Kesiswaan | Peran: Wali Kelas / Guru | Peran: Guru BK | Peran: Siswa (Portal) |
| :--- | :--- | :--- | :--- | :--- |
| **Hero Greeting** | Ringkasan operasional kesiswaan sekolah & status tahun ajaran aktif. | Sambutan personal, identitas kelas binaan (misal: *Wali Kelas X AKL 1* atau *Guru Pengajar*). | Sambutan personal & status layanan bimbingan konseling. | Banner profil siswa, NIS, kelas, jurusan, & status aktif. *(Sudah Ada)* |
| **Metrik KPI Utama (Card 1)** | **Total Siswa Sekolah** (Aktif vs Total). | **Total Siswa Kelas Binaan** (Laki-laki & Perempuan). | **Siswa Perlu Penanganan** (Status SP1 / SP2 / SP3 aktif). | Poin Pelanggaran Aktif. *(Sudah Ada)* |
| **Metrik KPI Utama (Card 2)** | **Total Guru & Tenaga Kependidikan**. | **Tingkat Presensi Hari Ini** (% Hadir di kelas binaan). | **Sesi Konseling Aktif / Berjalan** (Bulan berjalan). | Status Sanksi / SP. *(Sudah Ada)* |
| **Metrik KPI Utama (Card 3)** | **Aspirasi Siswa Pending** (Belum ditanggapi). | **Siswa Alpa / Sakit / Izin Hari Ini** (Perlu perhatian). | **Total Kasus Selesai (*Resolved*)**. | Persentase Kehadiran Mandiri. *(Sudah Ada)* |
| **Metrik KPI Utama (Card 4)** | **Pelanggaran Aktif / Kasus Baru**. | **Siswa Berpoin Disiplin di Kelas** (Poin $\ge 15$). | **Total Kasus Baru Minggu Ini**. | Total Aspirasi Saya. *(Sudah Ada)* |
| **Section Khusus / Tabel Pantauan** | *Alert Box*: Kotak peringatan aspirasi baru & rekapitulasi cepat kesiswaan. | *Daftar Siswa Kelas Binaan*: Status kehadiran hari ini & siswa yang membutuhkan perhatian. | *Top 5 Siswa Berisiko*: Daftar siswa dengan akumulasi poin tertinggi & status SP. | Riwayat presensi, pelanggaran, dan riwayat aspirasi. *(Sudah Ada)* |
| **Pintasan Cepat (*Quick Actions*)** | • Tambah Siswa Baru<br>• Tambah Guru Baru<br>• Kelola Akun Pengguna<br>• Pusat Laporan | • **Isi Presensi Kelas Saya** (Auto-select)<br>• Lihat Siswa Kelas Saya<br>• Catat Pelanggaran Siswa<br>• Kotak Aspirasi | • **Catat Konseling Baru**<br>• Monitoring Saldo Poin & SP<br>• Cetak Surat Panggilan Ortu<br>• Laporan Kasus BK | • Kirim Aspirasi Baru<br>• Cek Detail Poin *(Sudah Ada)* |

---

## 3. Spesifikasi Fungsional & Kueri Data

### 3.1. Penanganan Relasi Akun Wali Kelas
Untuk mendeteksi apakah akun Guru yang login merupakan seorang Wali Kelas:
1. Hubungkan `users.id` $\rightarrow$ `teachers.user_id` $\rightarrow$ `teachers.id`.
2. Lakukan kueri ke tabel `classes`:
   ```sql
   SELECT c.id, c.class_name, c.grade_level, d.name AS department_name
   FROM classes c
   JOIN departments d ON c.department_id = d.id
   WHERE c.homeroom_teacher_id = ?
   LIMIT 1;
   ```
3. Jika ditemukan, simpan konteks `homeroomClassId` dan `homeroomClassName`. Jika tidak ditemukan (misal guru mata pelajaran biasa yang bukan wali kelas), sistem menampilkan mode ringkasan pengajar umum dengan opsi memilih kelas yang ingin ditinjau.

### 3.2. Data Rekap Presensi Kelas Hari Ini (Wali Kelas)
Mengambil agregasi presensi kelas binaan pada tanggal hari ini (`CURRENT_DATE`):
```sql
SELECT 
    COUNT(CASE WHEN a.status = 'HADIR' THEN 1 END) AS hadir,
    COUNT(CASE WHEN a.status = 'SAKIT' THEN 1 END) AS sakit,
    COUNT(CASE WHEN a.status = 'IZIN' THEN 1 END) AS izin,
    COUNT(CASE WHEN a.status = 'ALPA' THEN 1 END) AS alpa,
    COUNT(ce.id) AS total_enrolled
FROM class_enrollments ce
JOIN academic_years ay ON ce.academic_year_id = ay.id AND ay.is_active = 1
LEFT JOIN attendances a ON ce.id = a.enrollment_id AND a.attendance_date = date('now', 'localtime')
WHERE ce.class_id = ?;
```

### 3.3. Data Pantauan Guru BK
1. **Jumlah Siswa Berstatus SP Aktif**:
   ```sql
   SELECT 
       COUNT(DISTINCT student_id) 
   FROM sanctions 
   WHERE sanction_level IN ('SP1', 'SP2', 'SP3') AND status = 'ACTIVE';
   ```
2. **Sesi Konseling Aktif & Selesai Bulan Ini**:
   ```sql
   SELECT 
       COUNT(CASE WHEN status IN ('OPEN', 'IN_PROGRESS') THEN 1 END) AS active_counseling,
       COUNT(CASE WHEN status = 'RESOLVED' THEN 1 END) AS resolved_counseling
   FROM counselings
   WHERE strftime('%Y-%m', counseling_date) = strftime('%Y-%m', 'now', 'localtime');
   ```
3. **Top 5 Siswa dengan Akumulasi Poin Tertinggi**:
   ```sql
   SELECT s.nis, s.full_name, c.class_name, COALESCE(SUM(vr.points), 0) AS total_points,
          COALESCE(MAX(sn.sanction_level), 'NORMAL') AS highest_sanction
   FROM students s
   JOIN class_enrollments ce ON s.id = ce.student_id
   JOIN academic_years ay ON ce.academic_year_id = ay.id AND ay.is_active = 1
   JOIN classes c ON ce.class_id = c.id
   JOIN violations v ON s.id = v.student_id
   JOIN violation_rules vr ON v.violation_rule_id = vr.id
   LEFT JOIN sanctions sn ON s.id = sn.student_id AND sn.status = 'ACTIVE'
   GROUP BY s.id
   HAVING total_points > 0
   ORDER BY total_points DESC
   LIMIT 5;
   ```

### 3.4. Integrasi Navigasi Langsung (Auto-Select Context)
Saat Wali Kelas menekan tombol pintasan **"Isi Presensi Kelas Saya"**:
* `DashboardPanel` memicu event navigasi dengan parameter target menu `ATTENDANCE` sekaligus membawa `classId` binaannya.
* `AttendancePanel` menerima parameter tersebut dan secara otomatis memilih kelas binaan pada dropdown filter kelas serta memuat data presensi tanggal hari ini, sehingga guru tidak perlu mencari-cari kelasnya secara manual.

---

## 4. Rancangan Visual Antarmuka (UI Mockup Structure)

### 4.1. Tampilan Wali Kelas (Teacher / Homeroom View)
```
+----------------------------------------------------------------------------------------------------+
| HERO CARD: Halo, Ibu Siti Rahmawati, S.Pd.                                                         |
| Wali Kelas: X AKL 1 • Tahun Ajaran 2026/2027 Ganjil                                                |
+----------------------------------------------------------------------------------------------------+
| [ 32 Siswa ]        | [ 93.8% Kehadiran ]   | [ 2 Siswa Absen ]     | [ 1 Siswa Berpoin ]          |
| Total Siswa Kelas   | Hadir Hari Ini (30)   | 1 Sakit, 1 Alpa       | Poin: 20 (Perlu Perhatian)   |
+----------------------------------------------------------------------------------------------------+
| PINTASAN CEPAT:                                                                                    |
| [ + Isi Presensi Hari Ini ]   [ Data Siswa Kelas Saya ]   [ Catat Pelanggaran ]                    |
+----------------------------------------------------------------------------------------------------+
| DAFTAR SISWA KELAS BINAAN YANG MEMERLUKAN PERHATIAN KHUSUS:                                        |
| 1. Budi Santoso (NIS: 23241002) - Alpa: 2 kali, Poin Pelanggaran: 20 (Terlambat & Atribut)        |
+----------------------------------------------------------------------------------------------------+
```

### 4.2. Tampilan Guru BK (Counseling & Case Monitoring View)
```
+----------------------------------------------------------------------------------------------------+
| HERO CARD: Halo, Bapak Ahmad Fauzi, S.Pd., Kons.                                                   |
| Layanan Bimbingan Konseling & Disiplin • Tahun Ajaran 2026/2027 Ganjil                              |
+----------------------------------------------------------------------------------------------------+
| [ 4 Siswa ]         | [ 6 Sesi Konseling ]  | [ 12 Kasus Selesai ]  | [ 3 Kasus Baru ]             |
| Status SP1/SP2/SP3  | Dalam Pendampingan    | Bulan Ini             | Minggu Ini                   |
+----------------------------------------------------------------------------------------------------+
| PINTASAN CEPAT:                                                                                    |
| [ + Sesi Konseling Baru ]   [ Monitoring Poin & SP ]   [ Cetak Surat Panggilan ]   [ Rekap BK ]    |
+----------------------------------------------------------------------------------------------------+
| TOP 5 SISWA DENGAN AKUMULASI POIN TERTINGGI (PRIORITAS PENDAMPINGAN):                              |
| 1. Doni Pratama (XI ML 1)  - 55 Poin  [ Status: SP2 ] -> [ Tindak Lanjut / Buat Konseling ]        |
| 2. Eko Wahyudi (X MP 2)   - 35 Poin  [ Status: SP1 ] -> [ Tindak Lanjut / Buat Konseling ]        |
+----------------------------------------------------------------------------------------------------+
```

---

## 5. Rencana Pengujian (*Verification & Test Plan*)

1. **Uji Login Akun Wali Kelas (`guru_andi` / `guru_siti`)**:
   - Memastikan nama kelas binaan muncul dengan benar pada Hero Card.
   - Memastikan metrik presensi hari ini menghitung secara akurat berdasarkan kelas yang dibina.
   - Memastikan tombol *"Isi Presensi Hari Ini"* langsung membuka form presensi untuk kelas binaannya.
2. **Uji Login Akun Guru BK (`guru_bk`)**:
   - Memastikan angka siswa berstatus SP1/SP2/SP3 dan sesi konseling aktif terisi sesuai data di database.
   - Memastikan tabel Top 5 siswa berisiko menampilkan siswa dengan poin tertinggi dan status sanksi aktif.
3. **Uji Login Akun Admin (`admin`)**:
   - Memastikan ringkasan sekolah menyeluruh dan indikator aspirasi pending muncul dengan benar.
4. **Uji Login Akun Siswa (`23241001`)**:
   - Memastikan tetap diarahkan ke `StudentPortalPanel` tanpa terpengaruh perubahan pada `DashboardPanel`.

---

## 6. Checklist Dokumen SDLC

- [x] Analisis permasalahan tampilan generik pada dashboard saat ini.
- [x] Pemetaan kebutuhan metrik dan aksi per peran pengguna (Admin, Wali Kelas, Guru BK).
- [x] Spesifikasi query SQL dan integrasi service database.
- [x] Mockup tata letak FlatLaf UI untuk masing-masing peran.
- [x] **Persetujuan Pengguna (*User Approval*) untuk memulai implementasi kode.** (Disetujui 20 Oktober 2026)
- [x] **Implementasi Layanan & Agregasi Data (`DashboardService.java`)**: Agregasi data khusus Wali Kelas, Guru BK, dan Admin.
- [x] **Implementasi DAO**: `TeacherDao.findByUserId` dan `ClassRoomDao.findByHomeroomTeacherId`.
- [x] **Implementasi UI Dinamis (`DashboardPanel.java`)**: Tiga tampilan kontekstual (*TeacherView*, *BkView*, *AdminView*).
- [x] **Integrasi Navigasi Pintasan Kelas**: Auto-select rombel pada `AttendancePanel.selectClassAndLoad(classId)`.
- [x] **Unit & Integration Test Suite**: 31/31 pengujian lolos pada `DashboardServiceTest` dan seluruh modul aplikasi.
- [x] **Koreksi Data SP Aktif (`ViolationDao.java` & `DashboardService.java`)**: Memperhitungkan status riil penanganan sanksi (`SELESAI`) sehingga siswa yang semua pelanggarannya tuntas tidak lagi dihitung sebagai SP aktif.
- [x] **Implementasi Action Cards Hub Admin (Opsi 1)**: Menggantikan banner alert statis dengan 2 kartu aksi terstruktur (*Kotak Aspirasi* & *Penanganan Disiplin/SP*) dengan penempatan 4 Stat Cards stabil di posisi atas.
