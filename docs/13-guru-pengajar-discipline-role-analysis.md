# Dokumen Spesifikasi Kebutuhan & Desain Teknis (RBAC)
## Modul Kedisiplinan & BK untuk Peran Guru Pengajar (Guru Mata Pelajaran)

- **Dokumen ID**: DOC-REQ-ROLE-04
- **Modul Terkait**: Kedisiplinan Siswa, Monitoring Poin Sanksi, Dialog Input Pelanggaran
- **Peran Target**: `Role.GURU` (Guru Pengajar / Guru Mata Pelajaran Non-Wali Kelas)
- **Tanggal Keputusan**: 21 Oktober 2026
- **Status**: Selesai & Terverifikasi (Implemented & Verified)

---

## 1. Keputusan Kebutuhan Pengguna (User Decisions)

Berdasarkan konfirmasi pengguna pada tanggal 21 Oktober 2026:

1. **Penyembunyian Tombol Tindak Lanjut & Cetak SP**:
   - **DISETUJUI**. Tombol **"Tindak Lanjut / Sanksi"** dan **"Cetak Surat SP / Panggilan (PDF)"** pada Tab 1 maupun Tab 2 **DISEMBUNYIKAN** untuk peran `Role.GURU`.
   - *Alasan*: Guru pengajar hanya bertugas mencatat/melaporkan kejadian pelanggaran di kelas atau lingkungan sekolah. Pengambilan tindakan sanksi resmi (SP1, SP2, SP3, skorsing, penyelesaian sanksi) dan pemanggilan orang tua merupakan kewenangan yuridis dan administratif **Wali Kelas**, **Guru BK**, dan **Pimpinan Kesiswaan/Admin**.
2. **Cakupan Tampilan Isi Pelanggaran Siswa (Tab 1)**:
   - **DISETUJUI OPSI 2**. Guru Pengajar **HANYA DAPAT MELIHAT** daftar pelanggaran yang **DILAPORKAN OLEH DIRINYA SENDIRI** (`reported_by_teacher_id == currentTeacherId`).
   - *Alasan*: Menjaga privasi siswa antar-guru mata pelajaran, menghindari kebocoran catatan kasus siswa yang dilaporkan oleh guru lain, dan memfokuskan guru pengajar untuk mengawal status pelaporan yang pernah ia buat (apakah berstatus `PROSES` atau telah `SELESAI` ditindaklanjuti oleh Wali Kelas/BK).

---

## 2. Rincian Desain Teknis & Spesifikasi Perubahan

### 2.1. Penyesuaian Antarmuka [`DisciplinePanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/DisciplinePanel.java)

1. **Penyembunyian Tombol Operasional Sanksi**:
   - Tentukan hak eksekusi sanksi:
     ```java
     boolean canHandleSanctions = (currentUser.getRole() == Role.ADMIN 
                                || currentUser.getRole() == Role.GURU_BK 
                                || currentUser.getRole() == Role.WALI_KELAS);
     ```
   - Pada **Tab 1 (Catatan Pelanggaran Siswa)**:
     - Tombol `btnSanction` (*Tindak Lanjut / Sanksi*) dan `btnParentNotice` (*Cetak Surat SP / Panggilan*) **hanya ditambahkan** jika `canHandleSanctions == true`.
     - Untuk `Role.GURU` dan `Role.GURU_PIKET`, kedua tombol ini tidak ditambahkan ke toolbar.
   - Pada **Tab 2 (Monitoring Saldo Poin & Sanksi)**:
     - Tombol `btnNotice` (*Cetak Surat SP / Panggilan*) **hanya ditambahkan** jika `canHandleSanctions == true`.
     - Tombol `btnViewHistory` (*Lihat Riwayat Pelanggaran Siswa*) tetap aktif untuk keperluan informasi rekam jejak.

2. **Isolasi Data pada Tab 1 (`loadViolationsData()`)**:
   - Selesaikan identitas guru yang sedang aktif login:
     ```java
     Teacher currentTeacher = teacherDao.findByUserId(currentUser.getId());
     Integer reporterTeacherId = (currentTeacher != null) ? currentTeacher.getId() : null;
     ```
   - Jika pengguna adalah `Role.GURU`:
     - Query pemuatan data pelanggaran diarahkan dengan filter `reported_by_teacher_id = reporterTeacherId`.
     - Jika akun belum terhubung ke data tabel `teachers`, tampilkan data kosong secara aman.
   - Keterangan filter dan header disesuaikan:
     > *"Menampilkan riwayat catatan pelanggaran yang dilaporkan oleh [Nama Guru]."*

3. **Penguncian Otomatis Guru Pelapor pada Dialog Input ([`ViolationEntryDialog.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/ViolationEntryDialog.java))**:
   - Saat Guru Pengajar membuka tombol `+ Catat Pelanggaran`:
     - Kotak pilihan guru pelapor (`cbTeacher`) otomatis memilih profil guru yang sedang login.
     - Kotak pilihan tersebut dinonaktifkan (`cbTeacher.setEnabled(false)`), sehingga guru pengajar mencatat pelanggaran atas nama dirinya sendiri dan tidak dapat melaporkan atas nama guru lain.

---

### 2.2. Penyesuaian Lapisan Data ([`ViolationDao.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/ViolationDao.java) & [`DisciplineService.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DisciplineService.java))

1. **Penambahan Parameter `reporterTeacherId` pada `findAllViolations`**:
   ```java
   public List<Violation> findAllViolations(Integer classId, String search, String startDate, String endDate, Integer reporterTeacherId)
   ```
   Pada klausa SQL:
   ```sql
   if (reporterTeacherId != null && reporterTeacherId > 0) {
       sql.append("AND v.reported_by_teacher_id = ? ");
       params.add(reporterTeacherId);
   }
   ```
2. **Backward Compatibility**:
   - Metode lama `findAllViolations(Integer classId, String search, String startDate, String endDate)` dipertahankan dan mendelegasikan ke metode baru dengan `reporterTeacherId = null`.

---

## 3. Matriks Hak Akses Peran Guru Pengajar pada Modul Kedisiplinan

| Fitur / Tab | Peran Guru Pengajar (`Role.GURU`) | Keterangan |
| :--- | :---: | :--- |
| **Tab 1: + Catat Pelanggaran** | **AKTIF** | Dapat mencatat pelanggaran siswa di kelas mana pun. Guru pelapor terkunci otomatis ke diri sendiri. |
| **Tab 1: Daftar Pelanggaran** | **TERISOLASI (Laporan Sendiri)** | Hanya melihat pelanggaran yang dilaporkan oleh dirinya sendiri. |
| **Tab 1: Lihat Foto Bukti** | **AKTIF** | Dapat melihat foto bukti dari pelanggaran yang dilaporkannya. |
| **Tab 1: Tindak Lanjut Sanksi** | **DISEMBUNYIKAN** | Tidak berwenang meresmikan atau menyelesaikan status sanksi. |
| **Tab 1: Cetak Surat SP / Panggilan** | **DISEMBUNYIKAN** | Tidak berwenang menerbitkan surat resmi sekolah ke orang tua. |
| **Tab 1: Hapus Pelanggaran** | **DISEMBUNYIKAN** | Hanya Admin yang berhak menghapus transaksi pelanggaran. |
| **Tab 2: Monitoring Saldo Poin** | **READ-ONLY** | Dapat melihat saldo poin siswa, tombol cetak surat SP disembunyikan. |
| **Tab 3: Layanan BK** | **TERKUNCI (Privat)** | Menampilkan kartu restriksi privasi; hanya Guru BK & Admin yang berhak. |
| **Tab 4: Master Aturan Tata Tertib** | **READ-ONLY** | Dapat membaca katalog jenis pelanggaran dan poin, tombol tambah/ubah/hapus terkunci. |

---

## 4. Rencana Berkas yang Akan Dimodifikasi pada Tahap Implementasi

1. [`ViolationDao.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/ViolationDao.java):
   - Menambahkan filter `reporterTeacherId` pada pencarian pelanggaran.
2. [`DisciplineService.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DisciplineService.java):
   - Menambahkan *overload* metode `findAllViolations` yang menerima `Integer reporterTeacherId`.
3. [`DisciplinePanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/DisciplinePanel.java):
   - Menyembunyikan tombol sanksi dan cetak SP pada Tab 1 dan Tab 2 jika peran adalah `Role.GURU`.
   - Mengarahkan `loadViolationsData()` menggunakan `reporterTeacherId` untuk `Role.GURU`.
4. [`ViolationEntryDialog.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/discipline/ViolationEntryDialog.java):
   - Mengunci pilihan guru pelapor secara otomatis untuk `Role.GURU`.
5. [`DisciplineServiceTest.java`](file:///G:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/DisciplineServiceTest.java):
   - Menambahkan pengujian unit isolasi pelaporan guru pengajar.

---

> [!NOTE]
> **Status Verifikasi:**
> Perubahan telah diimplementasikan pada `ViolationDao.java`, `DisciplineService.java`, `DisciplinePanel.java`, dan `ViolationEntryDialog.java`.
> Seluruh 35 unit test (termasuk verifikasi isolasi data pelaporan guru pengajar) telah lulus 100% (`BUILD SUCCESS`). Berkas JAR executable juga telah dikompilasi ulang.
