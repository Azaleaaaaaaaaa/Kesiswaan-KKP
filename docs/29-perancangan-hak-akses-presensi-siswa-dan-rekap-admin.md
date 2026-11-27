# Dokumen Perancangan Teknis: Hak Akses Presensi Siswa & Rekapitulasi Admin

**Nomor Dokumen:** 29-PERANCANGAN-HAK-AKSES-PRESENSI-SISWA-DAN-REKAP-ADMIN  
**Tanggal:** 26 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending Approval for Implementation*)  
**Fase SDLC:** Perancangan Teknis (*Technical Design & Specification Phase*)  

---

## 1. Ringkasan Keputusan Perancangan

Berdasarkan keputusan pengguna atas dokumen analisis [28-analisis-kebijakan-hak-akses-presensi-siswa.md](file:///g:/Kuliahan/KKP/docs/28-analisis-kebijakan-hak-akses-presensi-siswa.md), sistem akan mengimplementasikan **Opsi 3 (Terbuka Penuh dengan Pengecualian Admin)**:

1. **Role Administrator (`Role.ADMIN`)**:
   - **Fokus Tunggal:** Monitoring, evaluasi, dan rekapitulasi bulanan presensi serta ekspor dokumen resmi.
   - **Antarmuka (`AttendancePanel`):** Tab *"Input Presensi Harian"* disembunyikan/ditiadakan. Menu presensi bagi Admin langsung menyajikan tampilan **Rekapitulasi Bulanan Siswa**.
   - **Validasi Layanan (`AttendanceService`):** Metode `validateEditAccess` menolak penyimpanan lembar harian dari role Admin dengan pesan informatif: *"Akun Administrator difokuskan untuk monitoring dan rekapitulasi bulanan presensi."*
2. **Role Guru Piket (`Role.GURU_PIKET`)**:
   - Memiliki akses penuh menginput presensi harian untuk **seluruh rombel kelas** pada tanggal hari ini maupun tanggal lampau.
3. **Role Wali Kelas (`Role.WALI_KELAS`)**:
   - Memiliki akses menginput dan mengoreksi presensi harian **khusus rombel kelas binaannya sendiri**.
4. **Role Guru Pengajar (`Role.GURU`) & Konselor (`Role.GURU_BK`)**:
   - Memiliki akses menginput presensi harian kelas pada **hari ini** (tanggal berjalan). Koreksi tanggal lampau tetap diserahkan kepada Wali Kelas dan Guru Piket demi integritas riwayat kehadiran.

---

## 2. Arsitektur Matriks Hak Akses Modul Presensi

| Role Akun Login | Tab Input Presensi Harian | Tab Rekapitulasi Bulanan | Batasan Kelas Input | Batasan Tanggal Input |
|---|:---:|:---:|---|---|
| **ADMIN** | ❌ **Ditiadakan** | ✅ **Aktif (Tampilan Utama)** | Tidak Ada Input | Tidak Ada Input |
| **GURU_PIKET** | ✅ **Aktif** | ✅ **Aktif** | Seluruh Kelas | Hari Ini & Lampau (Koreksi) |
| **WALI_KELAS** | ✅ **Aktif** | ✅ **Aktif** | Khusus Kelas Binaan | Hari Ini & Lampau (Koreksi Binaan) |
| **GURU (Pengajar)** | ✅ **Aktif** | ✅ **Aktif** | Seluruh Kelas Mengajar | Khusus Hari Ini (Tanggal Berjalan) |
| **GURU_BK** | ✅ **Aktif** | ✅ **Aktif** | Seluruh Kelas | Khusus Hari Ini (Tanggal Berjalan) |
| **SISWA** | ❌ Ditiadakan | ❌ Ditiadakan (Akses Portal Siswa Mandiri) | - | - |

---

## 3. Spesifikasi Perubahan Berkas Kode

### 3.1. Penyesuaian `AttendancePanel.java`

1. **Pemeriksaan Peran Saat Inisialisasi Komponen (`initComponents`)**:
   ```java
   User currentUser = AppSession.getCurrentUser();
   boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;
   
   JTabbedPane tabs = new JTabbedPane();
   // Tab Input hanya ditambahkan jika BUKAN role ADMIN
   if (!isAdmin) {
       tabs.addTab("Input Presensi Harian", UiTheme.icon("edit", 16, UiTheme.PRIMARY), createInputTab());
   }
   tabs.addTab("Rekapitulasi Bulanan", UiTheme.icon("groups", 16, UiTheme.PRIMARY), createRecapTab());
   ```

2. **Penyesuaian `refreshData()`**:
   - Jika role pengguna adalah `ADMIN`:
     - Langsung memanggil `loadRecap()` secara otomatis saat panel dibuka.
     - Tidak perlu mengeksekusi `loadSheet()` yang memuat lembar input kelas.
   - Jika role pengguna bukan `ADMIN`:
     - Berjalan normal seperti sebelumnya (memuat lembar presensi kelas pertama pada tanggal hari ini).

---

### 3.2. Penyesuaian `AttendanceService.java`

1. **Penyempurnaan Metode `validateEditAccess(User user, int classId, LocalDate date)`**:
   ```java
   switch (user.getRole()) {
       case ADMIN -> {
           throw new IllegalArgumentException(
                   "Akun Administrator difokuskan untuk monitoring dan rekapitulasi bulanan presensi.");
       }
       case GURU_PIKET -> {
           // Akses penuh untuk seluruh kelas, baik hari ini maupun lampau
       }
       case WALI_KELAS -> {
           Set<Integer> own = attendanceDao.findHomeroomClassIds(user.getId());
           boolean allowed = own.contains(classId);
           if (!allowed) {
               ClassRoom hr = new MasterDataService().getHomeroomClassForUser(user);
               if (hr != null && hr.getId() == classId) {
                   allowed = true;
               }
           }
           if (!allowed) {
               throw new IllegalArgumentException("Wali Kelas hanya dapat mengisi presensi kelas binaannya.");
           }
       }
       case GURU, GURU_BK -> {
           if (date.isBefore(today)) {
               throw new IllegalArgumentException(
                       "Guru Pengajar hanya dapat mengisi presensi pada hari ini (" + today + "). Koreksi tanggal lampau dilakukan oleh Wali Kelas atau Guru Piket.");
           }
       }
   }
   ```

2. **Dampak terhadap UI State**:
   - Metode `getEditDeniedReason(user, classId, date)` otomatis mengembalikan pesan penolakan yang sesuai untuk role Admin jika ada panggilan programmatic, menjaga konsistensi pada lapisan layanan (*service layer*).

---

## 4. Rencana Pengujian (*Testing Plan*)

1. **Unit Testing (`AttendanceServiceTest.java`)**:
   - Memastikan role `ADMIN` ditolak saat mencoba memanggil `saveSheet(...)` dengan `IllegalArgumentException`.
   - Memastikan role `GURU_PIKET` dapat menyimpan presensi hari ini dan tanggal lampau.
   - Memastikan role `WALI_KELAS` dapat menyimpan presensi kelas binaannya dan ditolak pada kelas lain.
   - Memastikan role `GURU` dapat menyimpan presensi hari ini dan ditolak jika tanggal lampau.
2. **Pengujian Antarmuka Pengguna (UI Testing)**:
   - Login sebagai `admin`: Menu Presensi Siswa langsung menampilkan tab *"Rekapitulasi Bulanan"*, tanpa adanya tab *"Input Presensi Harian"*.
   - Login sebagai Guru Piket / Wali Kelas / Guru Pengajar: Tab *"Input Presensi Harian"* dan *"Rekapitulasi Bulanan"* tampil lengkap sesuai hak aksesnya.
3. **Regresi Suite Otomatis**:
   - Menjalankan `run_test.bat` (memastikan seluruh 43+ tes lulus).
   - Menjalankan `run_package.bat` untuk merilis JAR aplikasi terbaru.

---

## 5. Status Tahapan SDLC & Menunggu Persetujuan

Dokumen perancangan teknis ini selesai disusun. Sesuai aturan SDLC bertahap:
- **Belum ada kode aplikasi yang diubah pada tahap ini.**
- Mohon tinjau rencana teknis di atas. Jika Anda menyatakan **"disetujui, lanjut implementasi"**, pekerjaan akan langsung dilanjutkan ke tahap penulisan kode, penambahan unit test, dan kompilasi executable.
