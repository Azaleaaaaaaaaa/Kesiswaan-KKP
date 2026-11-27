# Dokumentasi Implementasi Sinkronisasi Otomatis Siklus Hidup Peran Wali Kelas

**Tanggal:** 28 Oktober 2026  
**Dokumen:** `docs/35-implementasi-sinkronisasi-peran-wali-kelas.md`  
**Status:** Selesai Diimplementasikan & Lolos Seluruh Pengujian Unit (Build Success)  
**Referensi:** `docs/34-analisis-sinkronisasi-peran-wali-kelas.md`

---

## 1. Ringkasan Eksekutif

Implementasi ini menyelesaikan kendala di mana akun guru yang ditugaskan sebagai wali kelas di suatu rombel tetap berstatus `GURU` (Guru Pengajar) sehingga akses Kartu Laporan Kedisiplinan #3 terkunci. 

Sistem kini menerapkan **Solusi Terpadu Tiga Pilar** dengan siklus hidup dua arah (*two-way lifecycle synchronization*):
1. **Opsi Form Guru (`TeacherFormDialog.java`):** Menambahkan opsi `"Wali Kelas (Pembina Rombel)"` pada dropdown penugasan peran guru.
2. **Otomatisasi Penetapan & Pelepasan Rombel (`MasterDataService.java`):**
   - **Saat ditunjuk:** Akun login guru bersangkutan otomatis dipromosikan menjadi `Role.WALI_KELAS`.
   - **Saat digantikan:** Guru lama diperiksa apakah masih memegang rombel lain di sekolah. Jika tidak lagi membina kelas mana pun, role akunnya otomatis dikembalikan (*reverted*) menjadi `Role.GURU` (atau `Role.GURU_BK`).
   - **Saat kelas dihapus:** Wali kelas pada rombel tersebut otomatis dikembalikan perannya menjadi `Role.GURU`.
3. **Deteksi Dinamis Cerdas (`ReportPanel.java` & `ReportService.java`):**
   - Sistem secara otomatis mengenali hak akses wali kelas jika guru memiliki relasi kelas binaan aktif (`homeroomClass != null`), mencegah akun terkunci akibat ketidaksinkronan data.

---

## 2. Rincian Modifikasi File & Logika Program

### 2.1 Form Guru & Staf (`TeacherFormDialog.java`)
- Menambahkan pilihan peran ke-4: `"Wali Kelas (Pembina Rombel)"`.
- Menangani *load* data guru ber-role `Role.WALI_KELAS` ke index 3 (tidak lagi fallback ke Guru Pengajar).
- Menangani penyimpanan peran akun di tabel `users` ke `Role.WALI_KELAS`.

### 2.2 Layanan Data Induk (`MasterDataService.java`)
- Mengintegrasikan siklus hidup pada `saveClass(ClassRoom cr)` dan `deleteClass(int id)`.
- Mengimplementasikan metode baru `syncHomeroomTeacherRoles(Integer oldTeacherId, Integer newTeacherId)`:
  - **Promosi Baru:** Mengubah `users.role` guru baru menjadi `Role.WALI_KELAS` jika peran aktifnya `GURU` atau `GURU_PIKET`.
  - **Pelepasan Guru Lama:** Memeriksa `classRoomDao.findByHomeroomTeacherId(oldTeacherId)`. Jika sudah tidak ada kelas binaan tersisa, mengembalikan perannya ke `Role.GURU` (atau `Role.GURU_BK` jika konselor).
  - Melindungi peran administratif tinggi (`ADMIN`, `KEPALA_SEKOLAH`) agar tidak tertimpa.

### 2.3 Pusat Pelaporan (`ReportPanel.java`)
- Melakukan lookup `homeroomClass` untuk semua akun staf pengajar yang sedang aktif.
- Menyelaraskan evaluasi:
  ```java
  public boolean canAccessHomeroomDisciplineReport() {
      return currentUser != null && (currentUser.getRole() == Role.WALI_KELAS || homeroomClass != null);
  }
  ```
- Dropdown rombel kelas pada Kartu #3 otomatis terkunci pada rombel binaannya dan dapat diekspor ke PDF/Excel resmi.

### 2.4 Keamanan Pelaporan Backend (`ReportService.java`)
- Memperbarui `authorizeDisciplineAccess`:
  ```java
  ClassRoom hr = new MasterDataService().getHomeroomClassForUser(user);
  if (role == Role.WALI_KELAS || hr != null) { ... }
  ```
  Menjamin validasi data query tetap terkunci pada rombel binaannya secara *server-side*.

---

## 3. Hasil Pengujian Unit Otomatis

Pengujian dilakukan melalui suite `ReportRoleAccessTest.java` dengan skenario siklus hidup menyeluruh:

| Kasus Pengujian | Skenario yang Diuji | Hasil |
| :--- | :--- | :--- |
| `testHomeroomReassignmentLifecycleAndRoleSynchronization` | 1. Pembuatan Guru A & Guru B dengan role awal `GURU`. | **PASSED** |
| | 2. Guru A di-assign ke kelas baru -> Akun Guru A otomatis naik menjadi `WALI_KELAS` dan akses Kartu #3 terbuka. | **PASSED** |
| | 3. Admin mengganti wali kelas ke Guru B -> Guru B otomatis naik menjadi `WALI_KELAS`, Guru A otomatis turun kembali ke `GURU`, dan akses Kartu #3 Guru A langsung terkunci kembali. | **PASSED** |
| | 4. Admin menghapus kelas -> Guru B otomatis turun kembali ke `GURU` dan akses Kartu #3 langsung terkunci kembali. | **PASSED** |
| *Suite Pengujian Lainnya* | MasterData, Discipline, Feedback & Report, KepalaSekolah, Attendance, Dashboard, TableSort, DbConfig, UserService, Security | **PASSED (ALL)** |

**Total Pengujian:** 54 unit tests  
**Hasil Eksekusi:** `Tests run: 54, Failures: 0, Errors: 0, Skipped: 0`  
**Status Build:** `BUILD SUCCESS` (Waktu: 8.2 detik).

---

## 4. Kesimpulan & Status Akhir

1. Administrator kini dapat menetapkan Wali Kelas baik melalui menu **Rombel Kelas** (otomatis sinkron dua arah) maupun melalui menu **Data Guru & Staf** (dropdown peran).
2. Guru yang ditugaskan sebagai wali kelas langsung dapat mengakses dan mencetak laporan kedisiplinan khusus kelas binaannya tanpa kendala.
3. Hak akses mantan wali kelas yang digantikan langsung tertutup otomatis (*zero stale privilege*).
