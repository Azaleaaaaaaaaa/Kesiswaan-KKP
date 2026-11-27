# Dokumen Analisis Kebutuhan: Penugasan Guru Piket & Fleksibilitas Peran Akun

**Nomor Dokumen:** 23-ANALISIS-PENUGASAN-GURU-PIKET-DAN-MANAJEMEN-ROLE  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending Approval*)  
**Fase SDLC:** Analisis Kebutuhan & Perancangan (*Requirements & Design Analysis*)  

---

## 1. Konteks Lapangan & Pertimbangan Pengguna

**Pernyataan Pengguna:**
> *"saya menghadapi beberapa hal yang perlu di pertimbangkan, ada role untuk guru piket, sedangkan pada data guru tidak bisa di beri opsi untuk menambah role guru piket, dan jika akun untuk guru tersebut sudah di buat, mungkin bisa di pertimbangkan juga untuk bisa mengubah role pada akun guru tersebut menjadi guru piket"*

### 1.1. Dinamika Operasional Guru Piket di Sekolah
1. **Hakikat Guru Piket**: Dalam struktur kepegawaian sekolah resmi (Dapodik / TU), "Guru Piket" bukanlah jabatan profesi tersendiri, melainkan **penugasan tugas tambahan berkala** (harian, mingguan, atau semesteran) yang diberikan kepada guru pengajar mata pelajaran tertentu.
2. **Kebutuhan Fleksibilitas Akun**:
   - Seorang guru pada dasarnya adalah Guru Pengajar (`Role.GURU`).
   - Ketika guru tersebut ditugaskan menjadi petugas piket ketertiban di gerbang pagi, akunnya perlu diberikan hak akses Guru Piket (`Role.GURU_PIKET`).
   - Jika masa penugasan piket telah usai (misal berganti guru piket baru), Admin harus dapat dengan mudah mengembalikan akun tersebut ke `Role.GURU`.
   - Admin saat ini **terkunci** karena di menu Akun Pengguna belum ada tombol/fungsi untuk mengubah peran (*change role*) pada akun yang sudah ada.

---

## 2. Analisis Kesenjangan Sistem Saat Ini (*Gap Analysis*)

| Area Modul | Kondisi Saat Ini | Masalah yang Ditimbulkan |
|---|---|---|
| **Menu Akun Pengguna ([`UserPanel`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/user/UserPanel.java#L137-L162))** | Hanya ada tombol `Reset Sandi`, `Ubah Status` (Aktif/Nonaktif), dan `Hapus`. | Admin tidak bisa mengubah peran akun guru dari `GURU` menjadi `GURU_PIKET`. Admin terpaksa menghapus akun dan membuat ulang jika ingin berganti peran. |
| **Form Data Guru ([`TeacherFormDialog`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/teacher/TeacherFormDialog.java#L103-L108))** | Hanya ada checkbox tunggal *"Guru Konseling / Bimbingan Konseling (BK)"*. | Tidak ada opsi untuk menetapkan penugasan sebagai Guru Piket saat menambah atau mengedit guru. |
| **Lapisan Service ([`UserService`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/UserService.java)) & DAO ([`UserDao`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/UserDao.java))** | Belum memiliki metode `updateRole(int userId, Role newRole)`. | Sistem belum memiliki API internal untuk memperbarui kolom `role` pada tabel `users`. |

---

## 3. Rancangan Solusi Komprehensif (*Proposed Solution*)

Untuk menyelesaikan kedua pertimbangan pengguna di atas, dirancang dua fitur yang saling melengkapi:

### 3.1. Fitur Utama: Aksi "Ubah Peran (Role)" di Menu Akun Pengguna
Di layar **Manajemen Akun Pengguna (`UserPanel`)**:
1. Menambahkan tombol aksi baru **"Ubah Peran"** di toolbar (berdampingan dengan Reset Sandi & Ubah Status).
2. Membuka dialog modern **`UserChangeRoleDialog`**:
   - Menampilkan informasi akun: Nama Lengkap, Username/NIP, dan Peran Saat Ini.
   - Pilihan Peran Baru dalam ComboBox:
     - `GURU (Guru Pengajar)`
     - `GURU_PIKET (Petugas Piket Gerbang & Ketertiban)`
     - `WALI_KELAS (Wali Kelas)`
     - `GURU_BK (Konselor Bimbingan Konseling)`
     - `ADMIN (Administrator TU)`
   - Menampilkan catatan ringkas hak akses peran baru yang dipilih.
   - Menyimpan perubahan secara instan ke database melalui `userService.updateRole(userId, newRole)`.
3. **Keuntungan**: Sangat fleksibel, Admin dapat menaikkan atau mengganti peran siapa pun sewaktu-waktu sesuai surat tugas kepala sekolah tanpa merusak keterkaitan data pokok guru (`teachers.user_id`).

### 3.2. Fitur Tambahan: Opsi Penugasan di Form Data Guru
Di layar **Data Guru (`TeacherFormDialog`)**:
1. Mengubah bagian checkbox konselor menjadi pilihan **Penugasan Peran Guru**:
   - Pilihan:
     - 🔘 **Guru Pengajar** *(Bawaan)*
     - 🔘 **Guru Piket (Petugas Ketertiban Gerbang)**
     - 🔘 **Guru Bimbingan Konseling (BK)**
2. Jika guru tersebut sudah memiliki akun pengguna yang tertaut (`user_id`), menyimpan data guru akan **otomatis menyelaraskan role pada akun pengguna tersebut** tanpa perlu berpindah menu!
3. Pada **Template Import Excel Guru**:
   - Kolom *"Guru BK? (Ya/Tidak)"* dapat diperluas menjadi *"Peran / Penugasan Guru"* (`Guru Pengajar`, `Guru Piket`, `Guru BK`), sehingga import massal guru piket juga didukung sejak awal.

---

## 4. Opsi Keputusan untuk Pengguna (*User Decision Options*)

Kami menawarkan 2 opsi pendekatan implementasi:

- **Opsi 1 (Direkomendasikan - Solusi Lengkap)**:
  - Menerapkan fitur **"Ubah Peran"** di menu Akun Pengguna (`UserPanel`) **DAN** opsi pilihan penugasan (`Guru Pengajar` / `Guru Piket` / `Guru BK`) langsung di Form Data Guru (`TeacherFormDialog`).
  - *Kelebihan:* Admin bisa mengatur peran baik dari menu Data Guru maupun dari menu Akun Pengguna secara terintegrasi penuh.

- **Opsi 2 (Fokus Menu Akun Pengguna Saja)**:
  - Hanya menambahkan tombol & dialog **"Ubah Peran"** di menu Akun Pengguna (`UserPanel`).
  - *Kelebihan:* Ringkas, fokus murni pada pengelolaan hak akses login.

---

## 5. Pertanyaan Konfirmasi

Sesuai aturan SDLC, mohon masukan dari Anda:
1. Apakah Anda setuju dengan **Opsi 1 (Rekomendasi - Solusi Lengkap di Akun Pengguna & Data Guru)**?
2. Setelah Anda memberikan konfirmasi, kami akan menyusun detail perancangan teknis sebelum masuk ke tahap penulisan kode.
