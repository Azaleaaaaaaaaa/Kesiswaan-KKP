# Analisis Kebutuhan & Solusi Sinkronisasi Peran Wali Kelas

**Tanggal:** 28 Oktober 2026  
**Dokumen:** `docs/34-analisis-sinkronisasi-peran-wali-kelas.md`  
**Status:** Draf Analisis & Rekomendasi Solusi (Tahap Analisis Kebutuhan)  
**Terkait:** Form Guru (`TeacherFormDialog.java`), Form Rombel (`ClassRoomFormDialog.java`), Layanan Data Induk (`MasterDataService.java`), Modul Pelaporan (`ReportPanel.java`)

---

## 1. Latar Belakang & Akar Permasalahan (*Root Cause Analysis*)

### 1.1 Masalah yang Ditemukan
Saat administrator menetapkan seorang guru sebagai Wali Kelas pada suatu rombel di menu **Rombel Kelas (`ClassRoomPanel`)**:
1. Guru yang dipilih tersimpan di tabel `classes` pada kolom `homeroom_teacher_id`.
2. Namun, akun login guru bersangkutan di tabel `users` **perannya tetap `GURU` (Guru Pengajar)**, bukan otomatis menjadi `WALI_KELAS`.
3. Di sisi lain, pada menu **Data Guru & Staf (`TeacherFormDialog`)**, dropdown *"Penugasan / Peran Guru"* hanya menyediakan 3 opsi:
   - Guru Pengajar (Bawaan)
   - Guru Piket (Petugas Gerbang & Ketertiban)
   - Guru BK (Bimbingan Konseling)
   *(Opsi "Wali Kelas" belum tersedia di dialog ini)*.
4. Akibatnya, ketika guru tersebut login ke aplikasi:
   - `currentUser.getRole()` masih bernilai `Role.GURU`.
   - Karena perannya masih `GURU`, pemeriksaan hak akses pada `ReportPanel` (`currentUser.getRole() == Role.WALI_KELAS`) bernilai `false`.
   - Kartu Laporan Kedisiplinan #3 menampilkan status **Akses Terbatas (Terkunci)**, padahal guru tersebut secara *de facto* sudah ditugaskan sebagai wali kelas di rombel aktif.

---

## 2. Perbandingan Alternatif Solusi

| Parameter | Opsi 1: Usulan Pengguna (Manual di Menu Guru) | Opsi 2: Sinkronisasi Otomatis di Menu Rombel | Opsi 3: Deteksi Dinamis Cerdas (De Facto) | Opsi 4: Solusi Komprehensif (Rekomendasi Terpadu) |
| :--- | :--- | :--- | :--- | :--- |
| **Deskripsi** | Menambahkan opsi *"Wali Kelas"* di dropdown peran form guru (`TeacherFormDialog`). Admin harus mengubah peran secara manual setelah assign kelas. | Saat admin memilih wali kelas di dialog Rombel Kelas, sistem otomatis mengubah `users.role` guru tersebut menjadi `WALI_KELAS`. | Sistem langsung mengenali guru sebagai Wali Kelas jika guru tersebut terdaftar membina kelas di tabel `classes`, tanpa bergantung pada nilai `users.role`. | Menggabungkan Opsi 1, 2, dan 3 menjadi satu ekosistem terintegrasi dan aman (*foolproof*). |
| **Kemudahan Admin** | Sedang (Admin harus kerja 2 kali: buat rombel, lalu edit data guru/user). | Tinggi (Otomatis berubah begitu rombel kelas disimpan). | Sangat Tinggi (Langsung aktif seketika tanpa perlu konfigurasi tambahan). | **Maksimal** (Otomatis sinkron, fleksibel manual, dan aman dengan deteksi dinamis). |
| **Risiko Lupa / Mismatch** | Tinggi (Jika admin lupa mengubah role di menu guru, akun tetap terkunci). | Rendah (Kecuali jika guru belum dibuatkan akun saat kelas dibuat). | Nol (Langsung mendeteksi relasi kelas binaan aktif). | **Nol (*Zero Mismatch*)**. |
| **Ketepatan Hak Akses** | Bergantung input admin. | Otomatis tersinkron. | Otomatis mendeteksi status riil. | **Sangat Akurat & Konsisten di seluruh modul**. |

---

## 3. Rincian Desain Solusi Terpadu (Rekomendasi)

Agar sistem andal, nyaman, dan tidak merepotkan administrator sekolah, kami merekomendasikan **Solusi Terpadu (Opsi 4)** yang terdiri dari 3 pilar:

### 3.1 Pilar 1: Tambah Opsi "Wali Kelas" di Form Guru (`TeacherFormDialog`)
- Menambahkan opsi ke-4 pada dropdown `cbRoleAssignment`:
  1. `Guru Pengajar (Bawaan)` -> `Role.GURU`
  2. `Guru Piket (Petugas Gerbang & Ketertiban)` -> `Role.GURU_PIKET`
  3. `Guru BK (Bimbingan Konseling)` -> `Role.GURU_BK`
  4. **`Wali Kelas (Pembina Rombel)` -> `Role.WALI_KELAS`**
- Saat form dibuka (*edit mode*), jika guru memiliki peran `Role.WALI_KELAS`, dropdown otomatis memilih index Wali Kelas (tidak lagi fallback ke Guru Pengajar).
- Saat disimpan, role akun pengguna di tabel `users` otomatis diselaraskan ke `Role.WALI_KELAS`.

### 3.2 Pilar 2: Sinkronisasi Otomatis Siklus Hidup saat Assign/Reassign di Rombel Kelas (`MasterDataService.saveClass`)
- Saat administrator menambah atau mengubah rombel kelas di menu "Rombel Kelas" (`ClassRoomFormDialog`):
  1. **Penetapan Guru Baru (Guru B):**
     - Sistem mendeteksi `homeroom_teacher_id` baru.
     - Jika Guru B memiliki akun login dan peran aktifnya saat ini adalah `GURU`, sistem **secara otomatis meningkatkan perannya menjadi `Role.WALI_KELAS`**.
  2. **Pelepasan Guru Lama (Guru A yang digantikan):**
     - Sistem mendeteksi `oldTeacherId` yang sebelumnya memegang kelas tersebut.
     - **Pemeriksaan Multi-Kelas:** Sistem memeriksa apakah Guru A masih menjadi wali kelas di kelas lain di sekolah.
     - **Jika Guru A sudah tidak memegang kelas mana pun:** Sistem **secara otomatis mengembalikan (*revert / downgrade*) peran akun Guru A kembali menjadi `Role.GURU` (Guru Pengajar)** (atau `Role.GURU_BK` jika aslinya adalah guru konseling).
     - **Dampak pada Hak Akses:** Seketika Guru A digantikan, saat Guru A membuka menu Pusat Laporan, Kartu #3 miliknya **otomatis langsung terkunci kembali (menjadi Lock Card UI-A)** karena Guru A sudah bukan lagi wali kelas. Sebaliknya, Guru B langsung mendapatkan akses terbuka ke kelas tersebut.
  3. **Penghapusan Rombel Kelas (`deleteClass`):**
     - Jika rombel kelas dihapus dari database, wali kelas yang bertugas di kelas tersebut (jika tidak memegang kelas lain) juga otomatis dikembalikan perannya menjadi `Role.GURU`.
  - Dengan demikian, proses serah terima jabatan wali kelas berjalan otomatis, aman, dan tanpa celah data tertinggal (*zero stale privilege*).

### 3.3 Pilar 3: Deteksi Dinamis Cerdas pada Modul Pelaporan (`ReportPanel` & `ReportService`)
- Memperluas logika evaluasi hak akses wali kelas:
  ```java
  public boolean canAccessHomeroomDisciplineReport() {
      return currentUser != null && (currentUser.getRole() == Role.WALI_KELAS || homeroomClass != null);
  }
  ```
- **Keuntungan:** Meskipun akun guru bersangkutan di database tertulis `GURU`, jika guru tersebut terdaftar sebagai wali kelas aktif di rombel kelas (`homeroomClass != null`), sistem **langsung membuka akses Kartu #3 khusus rombel binaannya**.
- Guru tidak akan pernah terkunci (*locked out*) secara keliru selama penugasan kelasnya valid di database sekolah.

---

## 4. Rencana Modifikasi Arsitektur

1. `id.sch.smktanjungpriok2.kesiswaan.ui.teacher.TeacherFormDialog`:
   - Menambahkan opsi `"Wali Kelas (Pembina Rombel)"` pada `cbRoleAssignment`.
   - Menangani pembacaan dan penyimpanan `Role.WALI_KELAS`.
2. `id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService`:
   - Memperbarui `saveClass(ClassRoom cr)` untuk otomatis menyelaraskan `users.role` guru yang ditunjuk menjadi `Role.WALI_KELAS`.
   - Memperbarui `getHomeroomClassForUser(User user)` agar selalu di-lookup tanpa membatasi role pengguna.
3. `id.sch.smktanjungpriok2.kesiswaan.ui.report.ReportPanel`:
   - Memanggil `getHomeroomClassForUser` untuk semua peran guru (`GURU` maupun `WALI_KELAS`).
   - Jika ditemukan rombel binaan (`homeroomClass != null`), guru otomatis mendapatkan hak akses wali kelas pada Kartu #3.
4. `id.sch.smktanjungpriok2.kesiswaan.service.ReportService`:
   - Menyelaraskan `authorizeDisciplineAccess`: jika user ber-role `GURU` tetapi memiliki `homeroomClass`, diizinkan mengakses kelas binaannya sendiri.
5. Pengujian Unit:
   - Menguji skenario assign wali kelas, perubahan role otomatis, dan pengujian akses kartu laporan untuk guru yang memegang rombel binaan.

---

## 5. Pertanyaan Keputusan untuk Pengguna

Mohon konfirmasi arahan implementasi:
- **Apakah disetujui untuk menerapkan Rekomendasi Terpadu (Solusi 4: Menambahkan opsi Wali Kelas di menu Data Guru + Otomatisasi saat assign di Rombel Kelas + Deteksi dinamis pada Pusat Laporan)?**

Jika disetujui, silakan instruksikan: **"disetujui, lanjut implementasi"**.
