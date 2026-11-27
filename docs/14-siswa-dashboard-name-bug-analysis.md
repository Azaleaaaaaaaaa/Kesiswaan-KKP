# Dokumen Analisis Teknis & Root Cause: Bug Nama Dashboard Siswa (Role SISWA)

**Nomor Dokumen:** 14-SISWA-DASHBOARD-NAME-BUG-ANALYSIS  
**Tanggal:** 21 Oktober 2026  
**Status:** Selesai Diimplementasikan & Lolos Verifikasi (*Verified & Completed*)  
**Fase SDLC:** Implementasi & Pengujian  

---

## 1. Gejala Permasalahan (*Problem Statement*)

Pengguna melaporkan adanya *bug* pada akun pengguna dengan peran **`SISWA`**:
> *"nama yang muncul pada dashboard awal tidak sesuai dengan nama yang sudah didaftarkan untuk akun login"*

### Investigasi Data Lapangan
Berdasarkan pengecekan basis data aktif (`database/kesiswaan.db`):
1. **Akun Pengguna Siswa 1 (`HANIFA AULIA MAKAILA`)**:
   - Tabel `users`: `id = 46`, `username = "0109575176"`, `full_name = "HANIFA AULIA MAKAILA"`, `role = "SISWA"`.
   - Tabel `students`: `id = 2`, `nis = "0002"`, `nisn = "0109575176"`, `full_name = "HANIFA AULIA MAKAILA"`, `user_id = NULL`.
2. **Akun Pengguna Siswa 2 (`Badar`)**:
   - Tabel `users`: `id = 34`, `username = "1122334455"`, `full_name = "Badar"`, `role = "SISWA"`.
   - Tabel `students`: Tidak ada data profil siswa dengan NIS/NISN/Nama tersebut.

**Gejala yang Muncul:**
Ketika pengguna login menggunakan akun Hanifa (atau Badar), nama yang tampil di *Hero Profile Banner* pada Dashboard Mandiri Siswa (`StudentPortalPanel`) justru menampilkan nama siswa urutan pertama di database (misalnya: `Ahmad Fauzi Uji SP` / `Ahmad Rizky Pratama`), beserta seluruh rincian saldo poin pelanggaran, status sanksi, riwayat presensi, dan riwayat aspirasi milik siswa lain tersebut.

---

## 2. Penelusuran Akar Masalah (*Root Cause Analysis*)

### Akar Masalah 1: *Hardcoded Dummy Fallback* di `StudentPortalPanel.java` (Baris 313–318)
Pada method `refreshData()` di `StudentPortalPanel.java`:
```java
activeStudent = feedbackService.resolveStudentForUser(currentUser);
if (activeStudent == null) {
    List<Student> activeList = studentDao.search(null, null, "AKTIF");
    if (!activeList.isEmpty()) {
        activeStudent = activeList.get(0); // <--- AKAR MASALAH UTAMA!
    }
}
```
**Analisis:**
Kode `activeList.get(0)` merupakan sisa kode *dummy testing/mocking* tahap awal. Apabila sistem tidak berhasil mencocokkan akun login dengan profil data pokok siswa, sistem secara paksa mengambil siswa urutan pertama di database alfabetis.
Akibatnya:
- Siapapun siswa yang login dan gagal resolusi otomatis langsung dipaksa melihat identitas orang lain.
- Terjadi kebocoran privasi data siswa lain (poin pelanggaran, catatan presensi, dan aspirasi pribadi).

---

### Akar Masalah 2: Resolusi Siswa Terlalu Sempit di `FeedbackService.resolveStudentForUser`
Pada `FeedbackService.java`:
```java
public Student resolveStudentForUser(User user) {
    if (user == null) {
        return null;
    }
    Student s = studentDao.findByUserId(user.getId());
    if (s == null && user.getUsername() != null && !user.getUsername().isBlank()) {
        s = studentDao.findByNis(user.getUsername().trim());
    }
    return s;
}
```
**Analisis:**
1. `studentDao.findByUserId(user.getId())`:
   - Selalu menghasilkan `null` karena kolom `user_id` di tabel `students` bernilai `NULL` (tidak pernah terisi baik saat registrasi user di `UserPanel` maupun pendaftaran siswa di `StudentPanel`).
2. `studentDao.findByNis(user.getUsername().trim())`:
   - Pada kasus Hanifa, akun login didaftarkan dengan `username = "0109575176"`, yang sebenarnya merupakan **NISN** (10 digit standar nasional), sedangkan kolom `nis` di database adalah `"0002"`.
   - Akibatnya pencarian `findByNis("0109575176")` mengembalikan `null`.
3. Tidak ada penelusuran alternatif menggunakan **NISN** (`findByNisn`) maupun **Nama Lengkap** (`findByFullName`).

---

### Akar Masalah 3: Ketiadaan Mekanisme *Auto-Linking* `students.user_id`
Ketika sistem berhasil mengidentifikasi kecocokan antara akun `users` dan data `students` (misal via NIS, NISN, atau Nama), sistem tidak memperbarui kolom `students.user_id = user.id`. Akibatnya, pada setiap sesi login berikutnya sistem harus mengulang pencarian bertingkat dan tidak memiliki relasi integritas referensial yang kuat di basis data.

---

### Akar Masalah 4: Penanganan Akun Siswa yang Belum Terdaftar di Data Induk
Untuk akun ber-role `SISWA` yang memang belum di-input ke data pokok siswa (seperti akun uji coba `Badar`):
- Dashboard awal seharusnya menampilkan nama akun login yang bersangkutan (`currentUser.getDisplayName()` -> `"Badar"`).
- Memberikan subteks informatif: *"Akun Pengguna Aktif • Profil Siswa Belum Terhubung ke Data Pokok (NIS/NISN). Hubungi Bagian Kesiswaan/Admin."*
- Kartu indikator (KPI) disetel netral (0 Poin, Status: Aman / Belum Terhubung, Presensi: -, 0 Aspirasi) dan tabel riwayat dikosongkan secara aman, bukan menampilkan data siswa lain.

---

## 3. Rencana Solusi & Perubahan Arsitektur

### A. Penambahan Query di `StudentDao.java`
Menambahkan 3 method penunjang:
1. `public Student findByNisn(String nisn)`:
   Mencari profil siswa berdasarkan nomor NISN unik nasional (berguna jika akun login menggunakan NISN sebagai username).
2. `public Student findByFullName(String fullName)`:
   Mencari profil siswa berdasarkan kesamaan nama lengkap (*case-insensitive*).
3. `public boolean updateUserId(int studentId, int userId)`:
   Menautkan `user_id` pada tabel `students` secara permanen ke akun login yang cocok.

```sql
-- Query pendukung auto-link
UPDATE students SET user_id = ? WHERE id = ?;
```

---

### B. Penyempurnaan Algoritma Resolusi di `FeedbackService.java`
Mengubah `resolveStudentForUser(User user)` dengan resolusi bertingkat (*multi-layered fallback*) dan *auto-link*:

```mermaid
flowchart TD
    Start([User Siswa Login]) --> Step1[Cek findByUserId: user.getId]
    Step1 -- Ditemukan --> ReturnStudent[Kembalikan Profil Siswa]
    Step1 -- Null --> Step2{Username terisi?}
    Step2 -- Ya --> Step3[Cek findByNis: username]
    Step3 -- Ditemukan --> AutoLink[Auto-link: updateUserId]
    Step3 -- Null --> Step4[Cek findByNisn: username]
    Step4 -- Ditemukan --> AutoLink
    Step4 -- Null --> Step5{FullName terisi?}
    Step2 -- Tidak --> Step5
    Step5 -- Ya --> Step6[Cek findByFullName: full_name]
    Step6 -- Ditemukan --> AutoLink
    Step6 -- Null --> Step7[Cek findByFullName: username]
    Step7 -- Ditemukan --> AutoLink
    Step7 -- Null --> ReturnNull[Kembalikan null: Akun Belum Terhubung]
    AutoLink --> ReturnStudent
```

1. **Prioritas 1**: `studentDao.findByUserId(user.getId())` (Relasi langsung yang sudah terikat).
2. **Prioritas 2**: `studentDao.findByNis(user.getUsername().trim())` (Pencocokan username = NIS).
3. **Prioritas 3**: `studentDao.findByNisn(user.getUsername().trim())` (Pencocokan username = NISN).
4. **Prioritas 4**: `studentDao.findByFullName(user.getFullName().trim())` (Pencocokan nama lengkap akun dengan data pokok).
5. **Prioritas 5**: `studentDao.findByFullName(user.getUsername().trim())` (Antisipasi jika username diisi nama lengkap).
6. **Auto-Link Action**: Jika siswa ditemukan pada Prioritas 2–5 dan `student.getUserId() == null`, panggil `studentDao.updateUserId(student.getId(), user.getId())` agar tersimpan permanen di DB.

---

### C. Pembersihan & Perbaikan Tampilan di `StudentPortalPanel.java`
1. **Hapus Total Fallback Dummy:**
   Hapus blok:
   ```java
   List<Student> activeList = studentDao.search(null, null, "AKTIF");
   if (!activeList.isEmpty()) {
       activeStudent = activeList.get(0);
   }
   ```
2. **Tampilan Presisi Jika Akun Terhubung:**
   - Judul Hero: `<Nama Lengkap Siswa> (<NIS>)` (Contoh: `HANIFA AULIA MAKAILA (0002)`).
   - Subjudul Hero: `NISN: 0109575176 • Rombel Kelas: X AKL 1 • Status: AKTIF`.
   - KPI & Tabel menampilkan data akurat milik siswa tersebut.
3. **Tampilan Elegan Jika Akun Belum Terhubung ke Data Pokok:**
   - Judul Hero: `<Nama Akun Pengguna>` (Contoh: `Badar`).
   - Subjudul Hero: `Akun Belum Terhubung dengan Data Pokok Siswa (NIS/NISN). Silakan hubungi bagian Kesiswaan/Admin.`
   - KPI: `0 Poin`, `Belum Terhubung`, `-`, `0 Aspirasi`.
   - Seluruh tabel dikosongkan.
   - Tombol `+ Kirim Aspirasi Baru` menampilkan pesan peringatan jika `activeStudent == null`:
     *"Akun Anda belum terhubung dengan Data Pokok Siswa. Pengajuan aspirasi hanya dapat dilakukan setelah akun ditautkan dengan data siswa."*

---

## 4. Rangkuman File yang Akan Dimodifikasi

| No | File Path | Komponen | Deskripsi Perubahan |
|---|---|---|---|
| 1 | `dao/StudentDao.java` | Data Access Object | Menambahkan method `findByNisn()`, `findByFullName()`, dan `updateUserId()`. |
| 2 | `service/FeedbackService.java` | Business Logic | Memperluas `resolveStudentForUser()` dengan multi-level matching (NIS, NISN, Full Name) dan auto-linking ke DB. |
| 3 | `ui/portal/StudentPortalPanel.java` | UI Portal Siswa | Menghapus hardcoded dummy `activeList.get(0)`, menampilkan nama akun pengguna jika profil belum terhubung, dan memproteksi pengajuan aspirasi. |
| 4 | `src/test/.../FeedbackAndReportTest.java` | Unit Testing | Menambahkan skenario uji verifikasi resolusi NISN, resolusi Nama, dan resolusi akun tak terhubung. |

---

## 5. Status Persetujuan & Pelaksanaan

- **Persetujuan Pengguna:** Diberikan pada 21 Oktober 2026 (*"oke lanjut implementasi"*).
- **Status Eksekusi:** Selesai Diimplementasikan & Lolos Seluruh Pengujian Unit.

---

## 6. Hasil Pengujian & Verifikasi

1. **Uji Kasus Akun Siswa Terdaftar (Hanifa Aulia Makaila - User ID: 46)**:
   - Login dengan username `0109575176` (NISN).
   - Resolusi bertingkat berhasil menemukan profil data pokok siswa `Student ID: 2` (NIS: `0002`, NISN: `0109575176`, Nama: `HANIFA AULIA MAKAILA`).
   - Auto-link berhasil memperbarui database: `students.user_id = 46`.
   - Header dashboard menampilkan: **`HANIFA AULIA MAKAILA (0002)`** beserta kelas dan NISN yang benar.
2. **Uji Kasus Akun Siswa Tanpa Profil Siswa (Badar - User ID: 34)**:
   - Login dengan username `1122334455`, Nama: `Badar`.
   - Resolusi mengembalikan `null` dengan aman.
   - Header dashboard menampilkan nama display akun login: **`Badar`**.
   - Subjudul menampilkan: *"Akun belum terhubung dengan Data Pokok Siswa (NIS/NISN). Hubungi Bagian Kesiswaan/Admin."*
   - Seluruh KPI bernilai netral (0 Poin, Belum Terhubung) dan tidak membocorkan data siswa lain.
3. **Pengujian Regresi Otomatis (Maven Test Suite)**:
   - **38 pengujian unit (unit tests)** dijalankan via Maven JUnit 5.
   - **Hasil: 38 PASS, 0 FAILURES, 0 ERRORS (100% Lolos)**.
   - Artefak shaded executable JAR berhasil dibangun: `target/kesiswaan-app-1.0.0.jar`.

