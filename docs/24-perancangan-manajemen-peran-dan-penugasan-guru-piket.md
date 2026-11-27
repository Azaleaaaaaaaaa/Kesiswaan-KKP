# Dokumen Desain Teknis: Manajemen Peran Akun & Penugasan Guru Piket

**Nomor Dokumen:** 24-PERANCANGAN-MANAJEMEN-PERAN-DAN-PENUGASAN-GURU-PIKET  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending Approval for Implementation*)  
**Fase SDLC:** Perancangan Teknis (*Technical Design & Specification Phase*)  

---

## 1. Ringkasan Desain (*Executive Summary*)

Berdasarkan keputusan pengguna untuk menerapkan **Solusi Lengkap (Opsi 1)**, perancangan sistem ini mencakup dua integrasi utama:
1. **Fitur "Ubah Peran (Role)" di Menu Akun Pengguna (`UserPanel`)**:
   - Memungkinkan Administrator mengubah hak akses (role) akun pengguna yang sudah terdaftar kapan saja secara fleksibel (misal dari `GURU` ke `GURU_PIKET`, atau sebaliknya).
2. **Opsi Penugasan di Form Data Guru (`TeacherFormDialog`) & Template Import**:
   - Memungkinkan pemilihan penugasan guru secara eksplisit: **Guru Pengajar**, **Guru Piket**, atau **Guru BK**.
   - Menyelaraskan secara otomatis (*auto-sync*) peran akun pengguna yang tertaut (`users.role`) dengan profil guru di data master (`teachers`).

---

## 2. Arsitektur Komponen & Alur Data (*Component Architecture*)

```
[UI Modul Akun: UserPanel] ──(Klik "Ubah Peran")──► [UserChangeRoleDialog]
                                                              │
                                                   (userService.updateRole)
                                                              │
                                                              ▼
                                                   [UserDao: UPDATE users SET role = ?]
                                                              ▲
                                                              │
[UI Data Guru: TeacherFormDialog] ──(Simpan Guru)──► [TeacherService / Sync User Role]
  - Pilihan: Guru Pengajar / Piket / BK
```

---

## 3. Spesifikasi Detail Perubahan Komponen

### 3.1. Penambahan API Lapisan Data & Service

#### A. `UserDao.java`
Menambahkan metode untuk memperbarui kolom `role` pengguna:
```java
public boolean updateRole(int userId, Role newRole) {
    String sql = "UPDATE users SET role = ? WHERE id = ?";
    try (Connection conn = DatabaseConfig.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, newRole.name());
        ps.setInt(2, userId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        throw new RuntimeException("Gagal memperbarui peran akun pengguna: " + e.getMessage(), e);
    }
}
```

#### B. `UserService.java`
Menambahkan validasi logika bisnis sebelum pembaruan peran:
```java
public boolean updateRole(int userId, Role newRole, int currentLoggedInUserId) {
    if (newRole == null) {
        throw new IllegalArgumentException("Silakan pilih peran pengguna yang valid.");
    }
    // Proteksi: jangan sampai admin secara tidak sengaja menurunkan perannya sendiri
    if (userId == currentLoggedInUserId && newRole != Role.ADMIN) {
        throw new IllegalArgumentException("Anda tidak dapat mengubah peran akun yang sedang Anda gunakan.");
    }
    return userDao.updateRole(userId, newRole);
}
```

---

### 3.2. Dialog Perubahan Peran Akun (`UserChangeRoleDialog.java`)

Komponen modal dialog baru di package `id.sch.smktanjungpriok2.kesiswaan.ui.user`:
1. **Header Dialog**: Judul *"Ubah Hak Akses / Peran Pengguna"*, ikon FlatLaf modern.
2. **Panel Informasi Pengguna**:
   - ID Pengguna & ID Login (NIP / NIS).
   - Nama Lengkap Akun.
   - Peran Saat Ini (badge warna).
3. **Pilihan Peran Baru (`JComboBox<RoleComboItem>`)**:
   - `GURU (Guru Pengajar)`
   - `GURU_PIKET (Petugas Piket Gerbang & Ketertiban)`
   - `WALI_KELAS (Wali Kelas)`
   - `GURU_BK (Konselor Bimbingan Konseling)`
   - `ADMIN (Administrator TU)`
   - `SISWA (Peserta Didik)`
4. **Panel Deskripsi Hak Akses Dinamis**:
   - Memberi penjelasan otomatis saat peran dipilih:
     - Jika `GURU_PIKET`: *"Hak akses: Input catatan ketertiban gerbang pagi & harian, melihat riwayat pelaporan pribadi. Tombol sanksi & surat panggilan dinonaktifkan."*
     - Jika `GURU`: *"Hak akses: Input catatan pelanggaran di kelas, isolasi riwayat pribadi. Sanksi & surat panggilan dinonaktifkan."*
     - Jika `WALI_KELAS`: *"Hak akses: Kelola presensi & tindak lanjut kedisiplinan khusus siswa kelas binaan."*
     - Jika `GURU_BK`: *"Hak akses: Akses pembinaan konseling, tindak lanjut sanksi seluruh siswa, dan penerbitan Surat Panggilan (SP)."*
5. **Aksi Penyimpanan**:
   - Tombol **"Simpan Perubahan Peran"** memanggil `userService.updateRole(user.getId(), newRole, currentAdminId)`.
   - Menutup dialog dan menyegarkan tabel di `UserPanel`.

---

### 3.3. Penyesuaian Form Data Guru (`TeacherFormDialog.java`)

1. **Penggantian Checkbox Konselor**:
   Mengganti `chkCounselor` dengan ComboBox / Radio Button: **"Penugasan Peran Guru"**:
   - 🔘 **Guru Pengajar (Bawaan)**
   - 🔘 **Guru Piket (Petugas Gerbang & Ketertiban)**
   - 🔘 **Guru Bimbingan Konseling (BK)**
2. **Sinkronisasi Akun Otomatis**:
   - Jika guru tersebut sudah memiliki akun login pengguna (`teacher.getUserId() != null && teacher.getUserId() > 0`), sistem secara otomatis menyelaraskan `users.role` sesuai penugasan yang dipilih:
     - Pilihan Guru Pengajar -> `users.role = 'GURU'`
     - Pilihan Guru Piket -> `users.role = 'GURU_PIKET'`
     - Pilihan Guru BK -> `users.role = 'GURU_BK'`
   - Kolom basis data `teachers.is_counselor` tetap diset `1` jika Guru BK, dan `0` untuk lainnya demi menjaga integritas skema.

---

### 3.4. Penyesuaian Template Import Excel Guru (`ExcelTemplateGenerator` & `DataImportService`)

1. **Header Template Guru**:
   - Kolom ke-5: `"Peran / Tugas Guru * (Guru Pengajar / Guru Piket / Guru BK)"`.
   - Contoh data baris 1: `Guru Pengajar`
   - Contoh data baris 2: `Guru BK`
   - Contoh data baris 3: `Guru Piket`
2. **Logika Parsing Import Guru (`DataImportService`)**:
   - Membaca teks penugasan:
     - Jika mengandung `"PIKET"` -> ditandai sebagai Guru Piket, role akun = `Role.GURU_PIKET`.
     - Jika mengandung `"BK"` atau `"KONSELOR"` -> ditandai sebagai Guru BK, role akun = `Role.GURU_BK`.
     - Selain itu -> Guru Pengajar, role akun = `Role.GURU`.
   - Ketika opsi *Auto-Create Accounts* aktif, akun login yang dibuat otomatis mendapatkan peran yang sesuai.

---

## 4. Rencana Verifikasi & Pengujian (*Testing Plan*)

1. **Unit Testing (`UserServiceTest.java`)**:
   - Pengujian pembaruan peran (`updateRole`) dari `GURU` ke `GURU_PIKET` dan sebaliknya.
   - Pengujian proteksi admin (admin tidak boleh menurunkan rolenya sendiri).
2. **Unit Testing Import Guru (`DataImportServiceTest.java`)**:
   - Pengujian import guru dengan penugasan `Guru Piket` -> verifikasi akun pengguna tercipta dengan `Role.GURU_PIKET`.
3. **Pengujian Integrasi UI**:
   - Verifikasi tombol *"Ubah Peran"* pada `UserPanel`.
   - Verifikasi form penugasan peran pada `TeacherFormDialog`.

---

## 5. Rencana Tahap Selanjutnya (*Next Steps*)

Sesuai aturan alur SDLC bertahap:
- Dokumen desain teknis ini diajukan untuk ditinjau oleh pengguna.
- Setelah pengguna menyatakan **"disetujui, lanjut implementasi"**, seluruh kode program akan diimplementasikan secara terstruktur dan diuji dengan `mvn test`.
