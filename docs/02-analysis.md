# Dokumen Analisis

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Versi** | 0.4 (penyusunan User Story Bagian 7 dan kelengkapan dokumen analisis) |
| **Tahap SDLC** | 2. Analisis |
| **Acuan** | SRS v1.1 (`01-requirements-v1.1.md`) |
| **Status** | Lengkap (seluruh bagian 1 s/d 11 telah terisi dan terintegrasi) |

> **Cara membaca dokumen ini.** Setiap bagian bertanda status: **Disetujui** (sudah disetujui penulis), **Usulan** (menunggu keputusan), atau **Belum dijabarkan**. Kode `UC-xx` adalah use case, sedangkan kode seperti `AUT-01` mengacu ke kebutuhan di SRS v1.1.

---

## 1. Pendahuluan

### 1.1 Tujuan

Dokumen ini menerjemahkan kebutuhan di SRS menjadi model analisis: aktor, use case, deskripsi use case per halaman, user story, dan batasan ruang lingkup. Dokumen ini menjadi dasar tahap desain.

### 1.2 Cakupan analisis

Analisis mengikuti cakupan prototype pada SRS v1.1 (Bagian 9):

| Cakupan | Modul |
| --- | --- |
| **Prototype (inti)** | AUT, MST (tanpa impor), ABS, TIB, KNS, FDB, PTL (dashboard siswa), LAP (laporan dasar), SYS-01 |
| **Prototype jika waktu cukup** | PRS, MUT, SYS-02/03 |
| **Ditunda (setelah prototype)** | EKS, versi web, akses/portal orang tua, pengumuman, notifikasi |

---

## 2. Aktor

**Status: Disetujui**

| Aktor | Jenis | Deskripsi |
| --- | --- | --- |
| **Pengguna** | Abstrak | Induk dari Admin, Guru, dan Siswa. Dipakai untuk fungsi yang sama bagi semua peran (login, dashboard, ubah password) |
| **Admin** | Peran | Staf TU/kesiswaan. Mengelola data induk, akun, dan pengaturan |
| **Guru** | Peran | Mencatat kehadiran dan pelanggaran sesuai cakupannya |
| **Wali Kelas** | Pengkhususan Guru | Hak tambahan pada akun Guru untuk mengelola data kelas yang diampu |
| **Guru BK** | Pengkhususan Guru | Hak tambahan pada akun Guru untuk mengelola catatan konseling |
| **Siswa** | Peran | Melihat datanya sendiri melalui dashboard (baca saja). Satu-satunya input siswa adalah feedback |

Relasi pengkhususan: Admin, Guru, dan Siswa adalah jenis Pengguna. Wali Kelas dan Guru BK adalah jenis Guru, sehingga mewarisi semua fungsi Guru.

**Orang tua tidak menjadi aktor pada prototype.** Akses orang tua ditunda ke tahap lanjut. Orang tua hanya tersimpan sebagai data orang tua/wali pada siswa.

---

## 3. Daftar Use Case

**Status: Disetujui**

Jumlah use case: 37 (31 inti prototype, 6 jika waktu cukup). Use case UC-12, UC-17, dan UC-33 dipakai ulang di halaman siswa dengan batasan hanya data milik sendiri.

| Kode | Use case | Aktor | Halaman | Prototype | Acuan SRS |
| --- | --- | --- | --- | --- | --- |
| UC-01 | Login dan logout | Pengguna | Login | Inti | AUT-01, AUT-02 |
| UC-02 | Ubah password | Pengguna | Akun saya | Inti | AUT-03 |
| UC-03 | Kelola akun pengguna | Admin | Pengaturan | Inti | AUT-04 |
| UC-04 | Kelola data siswa | Admin | Data siswa | Inti | MST-01, MST-06 |
| UC-05 | Cari dan lihat data siswa | Admin, Guru | Data siswa | Inti | MST-02 |
| UC-06 | Kelola jurusan, kelas, tahun ajaran | Admin | Kelas dan tahun ajaran | Inti | MST-03 |
| UC-07 | Tempatkan siswa ke kelas | Admin | Kelas dan tahun ajaran | Inti | MST-04 |
| UC-08 | Kelola data guru dan wali kelas | Admin | Data guru | Inti | MST-05 |
| UC-09 | Ekspor data siswa | Admin | Data siswa | Inti | MST-08 |
| UC-10 | Input kehadiran harian | Guru | Kehadiran | Inti | ABS-01, ABS-03 |
| UC-11 | Koreksi kehadiran | Admin, Wali Kelas | Kehadiran | Inti | ABS-02 |
| UC-12 | Lihat rekap kehadiran | Admin, Guru, Siswa (data sendiri) | Kehadiran, Kehadiran saya | Inti | ABS-04, ABS-05, ABS-06 |
| UC-13 | Atur ambang ketidakhadiran | Admin | Pengaturan | Inti | ABS-05 |
| UC-14 | Kelola jenis pelanggaran dan poin | Admin | Pengaturan | Inti | TIB-01 |
| UC-15 | Atur tahapan sanksi | Admin | Pengaturan | Inti | TIB-04 |
| UC-16 | Catat pelanggaran siswa | Guru | Pelanggaran | Inti | TIB-02 |
| UC-17 | Lihat riwayat dan poin pelanggaran | Admin, Guru, Siswa (data sendiri) | Pelanggaran, Pelanggaran saya | Inti | TIB-03, TIB-07, TIB-08 |
| UC-18 | Catat tindak lanjut atau sanksi | Admin, Wali Kelas, Guru BK | Pelanggaran | Inti | TIB-05 |
| UC-19 | Cetak surat peringatan/panggilan | Admin, Wali Kelas | Pelanggaran | Inti | TIB-06 |
| UC-20 | Catat sesi konseling | Guru BK | Konseling | Inti | KNS-01 |
| UC-21 | Kelola status kasus konseling | Guru BK | Konseling | Inti | KNS-02 |
| UC-22 | Lihat riwayat konseling | Guru BK | Konseling | Inti | KNS-01, KNS-03 |
| UC-23 | Kirim feedback | Siswa | Feedback | Inti | FDB-01 |
| UC-24 | Lihat riwayat dan tanggapan feedback | Siswa | Feedback | Inti | FDB-05, FDB-06 |
| UC-25 | Kelola kategori feedback | Admin | Pengaturan | Inti | FDB-02 |
| UC-26 | Lihat dan saring feedback masuk | Admin, Guru (penerima) | Kotak masuk feedback | Inti | FDB-03 |
| UC-27 | Ubah status dan tanggapi feedback | Admin, Guru (penerima) | Kotak masuk feedback | Inti | FDB-04, FDB-06 |
| UC-28 | Sembunyikan feedback tidak pantas | Admin | Kotak masuk feedback | Inti | FDB-07 |
| UC-29 | Lihat dashboard | Admin, Guru, Siswa | Dashboard | Inti | LAP-01, PTL-02, PTL-03, PTL-04 |
| UC-30 | Cetak dan ekspor laporan | Admin, Wali Kelas | Laporan | Inti | LAP-02 sampai LAP-05 |
| UC-31 | Atur identitas sekolah dan kop surat | Admin | Pengaturan | Inti | SYS-01 |
| UC-32 | Catat prestasi siswa | Admin, Guru | Prestasi | Jika waktu cukup | PRS-01 |
| UC-33 | Lihat riwayat prestasi | Admin, Guru, Siswa (data sendiri) | Prestasi, Prestasi saya | Jika waktu cukup | PRS-02 |
| UC-34 | Catat siswa masuk, pindah, atau keluar | Admin | Mutasi dan kenaikan kelas | Jika waktu cukup | MUT-01, MUT-02, MUT-05 |
| UC-35 | Proses kenaikan kelas dan kelulusan | Admin | Mutasi dan kenaikan kelas | Jika waktu cukup | MUT-03, MUT-04 |
| UC-36 | Backup dan restore data | Admin | Alat sistem | Jika waktu cukup | SYS-03 |
| UC-37 | Lihat log aktivitas | Admin | Alat sistem | Jika waktu cukup | SYS-02 |

---

## 4. Pemetaan Halaman

**Status: Disetujui**

Alur navigasi: semua peran masuk lewat **Login**, lalu **Dashboard** yang isinya sesuai peran, kemudian menu halaman berbeda per peran. Logout tersedia di menu semua halaman.

| No | Halaman | Use case | Aktor |
| --- | --- | --- | --- |
| 1 | Login | UC-01 | Semua peran |
| 2 | Dashboard | UC-29 | Admin, Guru, Siswa |
| 3 | Akun saya | UC-02 | Semua peran |
| 4 | Kehadiran saya | UC-12 (data sendiri) | Siswa |
| 5 | Pelanggaran saya | UC-17 (data sendiri) | Siswa |
| 6 | Prestasi saya (jika waktu cukup) | UC-33 (data sendiri) | Siswa |
| 7 | Feedback | UC-23, UC-24 | Siswa |
| 8 | Data siswa | UC-04, UC-05, UC-09 | Admin (UC-05 juga Guru) |
| 9 | Kelas dan tahun ajaran | UC-06, UC-07 | Admin |
| 10 | Data guru | UC-08 | Admin |
| 11 | Kehadiran | UC-10, UC-11, UC-12 | Guru, Wali Kelas, Admin |
| 12 | Pelanggaran | UC-16, UC-17, UC-18, UC-19 | Guru, Wali Kelas, Guru BK, Admin |
| 13 | Konseling | UC-20, UC-21, UC-22 | Guru BK |
| 14 | Kotak masuk feedback | UC-26, UC-27, UC-28 | Admin, Guru (penerima) |
| 15 | Laporan | UC-30 | Admin, Wali Kelas |
| 16 | Pengaturan | UC-03, UC-13, UC-14, UC-15, UC-25, UC-31 | Admin |
| 17 | Prestasi (staf, jika waktu cukup) | UC-32, UC-33 | Admin, Guru |
| 18 | Mutasi dan kenaikan kelas (jika waktu cukup) | UC-34, UC-35 | Admin |
| 19 | Alat sistem (jika waktu cukup) | UC-36, UC-37 | Admin |

---

## 5. Deskripsi Use Case per Halaman

### 5.1 Kelompok: Login, Dashboard, dan Akun saya

**Status: Disetujui**

#### 5.1.1 Halaman Login: UC-01 Login dan logout

| | |
| --- | --- |
| **Aktor** | Pengguna (Admin, Guru, Siswa) |
| **Prasyarat** | Akun sudah dibuat Admin dan berstatus aktif |
| **Pascakondisi** | Login berhasil membuka Dashboard sesuai peran. Logout mengakhiri sesi dan kembali ke halaman Login |
| **Acuan SRS** | AUT-01, AUT-02, AUT-05, NFR-01 |

**Alur utama (login):**

1. Pengguna membuka aplikasi dan halaman Login tampil.
2. Pengguna mengisi username dan password, lalu menekan Masuk.
3. Sistem memeriksa username, password (dibandingkan dengan hash tersimpan), dan status akun.
4. Sistem menentukan peran dan hak tambahan akun (Wali Kelas atau Guru BK).
5. Sistem membuka Dashboard sesuai peran.

**Alur utama (logout):**

1. Pengguna memilih Keluar pada menu, yang tersedia di semua halaman.
2. Sistem mengakhiri sesi dan menampilkan halaman Login.

**Alur alternatif:**

- **A1.** Username atau password salah: sistem menampilkan pesan umum tanpa menyebut mana yang salah, dan pengguna tetap di halaman Login.
- **A2.** Akun nonaktif: sistem menampilkan pesan bahwa akun tidak aktif dan meminta pengguna menghubungi Admin.
- **A3.** Kolom kosong: sistem meminta kolom diisi.
- **A4.** Tidak ada aktivitas dalam jangka waktu tertentu: sistem menutup sesi otomatis dan kembali ke Login.

#### 5.1.2 Halaman Dashboard: UC-29 Lihat dashboard

| | |
| --- | --- |
| **Aktor** | Admin, Guru (termasuk Wali Kelas dan Guru BK), Siswa |
| **Prasyarat** | Pengguna sudah login (UC-01) |
| **Pascakondisi** | Ringkasan tampil sesuai peran dan cakupan data. Tidak ada data yang berubah (baca saja) |
| **Acuan SRS** | LAP-01, PTL-02, PTL-03, PTL-04, NFR-02 |

**Alur utama:**

1. Setelah login, sistem membuka Dashboard.
2. Sistem mengambil data ringkasan sesuai peran dan cakupan pengguna.
3. Sistem menampilkan ringkasan.
4. Pengguna memilih salah satu bagian untuk membuka halaman detailnya.

**Alur alternatif:**

- **A1.** Belum ada data: bagian terkait menampilkan keterangan "belum ada data".
- **A2.** Modul prestasi belum dikerjakan: bagian prestasi di dashboard siswa disembunyikan.
- **A3.** Data gagal dimuat: sistem menampilkan pesan kesalahan dan tombol muat ulang.

**Isi dashboard per peran:**

LAP-01 di SRS hanya menyebut isi dasar dan "sesuai peran". Isi untuk Guru, Wali Kelas, dan Guru BK ditetapkan di dokumen analisis ini.

| Peran | Isi ringkasan |
| --- | --- |
| Admin | Jumlah siswa aktif, kehadiran hari ini, pelanggaran terbaru, siswa mendekati ambang sanksi |
| Wali Kelas | Sama seperti Admin, tetapi dibatasi pada kelasnya |
| Guru | Pelanggaran terbaru yang ia catat, pintasan ke Kehadiran dan Pelanggaran |
| Guru BK | Siswa mendekati ambang sanksi, kasus konseling yang masih berjalan |
| Siswa | Persentase kehadiran, total poin pelanggaran, prestasi terbaru (jika modul ada), status feedback terakhir |

#### 5.1.3 Halaman Akun saya: UC-02 Ubah password

| | |
| --- | --- |
| **Aktor** | Pengguna |
| **Prasyarat** | Pengguna sudah login |
| **Pascakondisi** | Password diganti dan tersimpan dalam bentuk hash. Pengguna tetap login |
| **Acuan SRS** | AUT-03, NFR-01 |

**Alur utama:**

1. Pengguna membuka halaman Akun saya.
2. Pengguna mengisi password lama, password baru, dan konfirmasi password baru, lalu menekan Simpan.
3. Sistem memeriksa bahwa password lama cocok, konfirmasi sama dengan password baru, dan password baru memenuhi aturan.
4. Sistem menyimpan hash password baru.
5. Sistem menampilkan pesan berhasil.

**Alur alternatif:**

- **A1.** Password lama salah: pesan kesalahan, password tidak berubah.
- **A2.** Konfirmasi tidak sama dengan password baru: pesan kesalahan.
- **A3.** Password baru tidak memenuhi aturan: pesan yang menjelaskan aturannya.

### 5.2 Kelompok: Halaman siswa (Kehadiran saya, Pelanggaran saya, Prestasi saya, Feedback)

**Status: Disetujui**

#### 5.2.1 Halaman Kehadiran saya: UC-12 Lihat rekap kehadiran (Data sendiri)

| | |
| --- | --- |
| **Aktor** | Siswa |
| **Prasyarat** | Siswa sudah login |
| **Pascakondisi** | Sistem menampilkan rekap dan rincian kehadiran milik siswa yang sedang login (baca saja) |
| **Acuan SRS** | ABS-04, ABS-05, ABS-06, PTL-02, PTL-04 |

**Alur utama:**
1. Siswa memilih menu **Kehadiran saya** atau mengklik widget kehadiran di Dashboard.
2. Sistem mengambil data kehadiran berdasarkan ID siswa yang sedang login.
3. Sistem menampilkan ringkasan persentase kehadiran, jumlah hadir, sakit, izin, alfa, dan terlambat pada semester aktif.
4. Siswa dapat melihat daftar rincian riwayat kehadiran per tanggal beserta keterangan.

**Alur alternatif:**
- **A1.** Belum ada riwayat kehadiran: sistem menampilkan pesan "Belum ada catatan kehadiran".

#### 5.2.2 Halaman Pelanggaran saya: UC-17 Lihat riwayat dan poin pelanggaran (Data sendiri)

| | |
| --- | --- |
| **Aktor** | Siswa |
| **Prasyarat** | Siswa sudah login |
| **Pascakondisi** | Sistem menampilkan total akumulasi poin dan daftar riwayat pelanggaran milik siswa (baca saja) |
| **Acuan SRS** | TIB-03, TIB-07, TIB-08, PTL-02, PTL-04 |

**Alur utama:**
1. Siswa memilih menu **Pelanggaran saya** atau mengklik widget poin di Dashboard.
2. Sistem mengambil data pelanggaran siswa yang sedang login pada tahun ajaran aktif.
3. Sistem menampilkan akumulasi total poin pelanggaran, status/tahap sanksi berjalan (jika ada), serta tabel riwayat pelanggaran (tanggal, jenis pelanggaran, poin, catatan, dan status tindak lanjut).

**Alur alternatif:**
- **A1.** Siswa tidak memiliki pelanggaran: sistem menampilkan pesan bahwa siswa bersih dari catatan pelanggaran dengan total poin 0.

#### 5.2.3 Halaman Prestasi saya: UC-33 Lihat riwayat prestasi (Data sendiri)

| | |
| --- | --- |
| **Aktor** | Siswa |
| **Prasyarat** | Siswa sudah login; modul prestasi aktif |
| **Pascakondisi** | Sistem menampilkan daftar riwayat prestasi milik siswa (baca saja) |
| **Acuan SRS** | PRS-02, PTL-02, PTL-04 |

**Alur utama:**
1. Siswa memilih menu **Prestasi saya**.
2. Sistem mengambil data capaian prestasi milik siswa yang bersangkutan.
3. Sistem menampilkan riwayat prestasi (nama kegiatan/lomba, tingkat, kategori, peringkat, dan tanggal).

**Alur alternatif:**
- **A1.** Belum ada data prestasi: sistem menampilkan pesan "Belum ada catatan prestasi".
- **A2.** Modul prestasi belum diaktifkan/dikerjakan: menu disembunyikan.

#### 5.2.4 Halaman Feedback: UC-23 Kirim feedback & UC-24 Lihat riwayat dan tanggapan feedback

| | |
| --- | --- |
| **Aktor** | Siswa |
| **Prasyarat** | Siswa sudah login |
| **Pascakondisi** | Feedback baru tersimpan dengan status 'Baru', terarah otomatis ke penerima terkait, dan muncul di riwayat feedback siswa |
| **Acuan SRS** | FDB-01, FDB-04, FDB-05, FDB-06, PTL-02 |

**Alur utama (Kirim feedback - UC-23):**
1. Siswa membuka menu **Feedback**.
2. Sistem menampilkan formulir pengiriman feedback dan daftar riwayat feedback yang pernah dikirim.
3. Siswa memilih kategori feedback (Konseling/Pribadi, Akademik/Kelas, Umum/Fasilitas), mengisi judul/subjek, dan menulis isi pesan.
4. Siswa menekan tombol **Kirim**.
5. Sistem memvalidasi bahwa semua kolom wajib telah terisi.
6. Sistem menyimpan feedback dengan tanggal kirim saat ini, status awal 'Baru', serta menentukan penerima otomatis sesuai kategori.
7. Sistem memperbarui daftar riwayat feedback dan menampilkan konfirmasi berhasil.

**Alur utama (Lihat riwayat dan tanggapan - UC-24):**
1. Siswa memilih salah satu feedback pada daftar riwayat.
2. Sistem menampilkan detail feedback yang dikirim beserta status penanganan (Baru, Dibaca, Diproses, Selesai) dan tanggapan tertulis dari pihak sekolah (jika sudah dijawab).

**Alur alternatif:**
- **A1.** Kolom subjek atau isi kosong: sistem menampilkan peringatan validasi form.
- **A2.** Feedback disembunyikan oleh Admin karena tidak pantas: pada daftar siswa diberi penanda keterangan "Feedback dinonaktifkan".

---

### 5.3 Kelompok: Data induk (Data siswa, Kelas dan tahun ajaran, Data guru)

**Status: Disetujui**

#### 5.3.1 Halaman Data siswa: UC-04 Kelola data siswa, UC-05 Cari dan lihat data siswa, UC-09 Ekspor data siswa

| | |
| --- | --- |
| **Aktor** | Admin (kelola & ekspor), Guru (hanya cari & lihat) |
| **Prasyarat** | Pengguna berwenang sudah login |
| **Pascakondisi** | Data siswa tersimpan/terperbarui di sistem atau terekspor ke file eksternal |
| **Acuan SRS** | MST-01, MST-02, MST-06, MST-08, NFR-08 |

**Alur utama (Kelola data siswa - UC-04):**
1. Admin membuka halaman **Data siswa**.
2. Admin memilih tombol **Tambah Siswa** atau memilih salah satu siswa lalu memilih **Ubah**.
3. Admin mengisi/memperbarui data: NIS, NISN, nama lengkap, tempat/tanggal lahir, jenis kelamin, agama, alamat, nomor telepon, data orang tua/wali, serta status (aktif/nonaktif).
4. Admin menekan **Simpan**.
5. Sistem memvalidasi keunikan NIS/NISN dan kelengkapan kolom wajib.
6. Sistem menyimpan data dan memperbarui tabel siswa.

**Alur utama (Cari dan lihat - UC-05):**
1. Pengguna (Admin atau Guru) memasukkan kata kunci pencarian (nama atau NIS) atau menyaring berdasarkan kelas, jurusan, dan status aktif.
2. Sistem menyaring dan menampilkan daftar siswa yang sesuai secara cepat.
3. Pengguna dapat memilih satu siswa untuk melihat kartu profil detail.

**Alur utama (Ekspor data siswa - UC-09):**
1. Admin menekan tombol **Ekspor** pada halaman Data Siswa.
2. Admin memilih format (Excel atau PDF) dan cakupan data (seluruh siswa atau hasil saringan).
3. Sistem membuat dokumen dan menyimpannya di lokasi yang dipilih pengguna.

**Alur alternatif:**
- **A1.** Duplikasi NIS/NISN saat simpan: sistem menolak penyimpanan dan memberi pesan bahwa nomor induk sudah terdaftar.
- **A2.** Data tidak ditemukan pada pencarian: tabel menampilkan keterangan "Data siswa tidak ditemukan".

#### 5.3.2 Halaman Kelas dan tahun ajaran: UC-06 Kelola jurusan, kelas, tahun ajaran & UC-07 Tempatkan siswa ke kelas

| | |
| --- | --- |
| **Aktor** | Admin |
| **Prasyarat** | Admin sudah login |
| **Pascakondisi** | Data referensi akademik terdaftar dan penempatan rombongan belajar (rombel) tersimpan |
| **Acuan SRS** | MST-03, MST-04 |

**Alur utama:**
1. Admin membuka halaman **Kelas dan tahun ajaran**.
2. Admin dapat mengelola:
   - Master Jurusan (tambah/ubah nama jurusan dan kode jurusan).
   - Master Tahun Ajaran (tambah tahun ajaran, misal 2025/2026, dan menetapkan semester aktif).
   - Master Kelas/Rombel (tingkat X, XI, XII, nama rombel, jurusan).
3. Untuk penempatan siswa (UC-07): Admin memilih tahun ajaran dan rombel kelas tujuan, lalu memilih daftar siswa aktif yang akan dimasukkan ke rombel tersebut.
4. Admin menekan **Simpan Penempatan**.
5. Sistem mencatat riwayat penempatan kelas siswa untuk tahun ajaran terkait.

**Alur alternatif:**
- **A1.** Siswa sudah terdaftar di kelas lain pada tahun ajaran yang sama: sistem meminta konfirmasi pemindahan kelas.

#### 5.3.3 Halaman Data guru: UC-08 Kelola data guru dan wali kelas

| | |
| --- | --- |
| **Aktor** | Admin |
| **Prasyarat** | Admin sudah login |
| **Pascakondisi** | Data guru tersimpan dan penugasan Wali Kelas terpetakan ke kelas yang bersangkutan |
| **Acuan SRS** | MST-05 |

**Alur utama:**
1. Admin membuka halaman **Data guru**.
2. Admin dapat menambah atau mengubah profil guru (NIP/NIK, nama guru, jenis kelamin, kontak/telepon, status kepegawaian).
3. Admin menetapkan peran fungsional guru: memilih apakah guru ditugaskan sebagai Wali Kelas untuk kelas tertentu dan/atau sebagai Guru BK.
4. Admin menekan **Simpan**.
5. Sistem menyimpan data guru serta memperbarui hak akses akun yang tertaut.

---

### 5.4 Kelompok: Kehadiran dan Pelanggaran

**Status: Disetujui**

#### 5.4.1 Halaman Kehadiran: UC-10 Input kehadiran harian, UC-11 Koreksi kehadiran, UC-12 Lihat rekap kehadiran

| | |
| --- | --- |
| **Aktor** | Guru/Wali Kelas (input & koreksi kelasnya), Admin (koreksi & rekap penuh) |
| **Prasyarat** | Pengguna berwenang sudah login; rombel kelas dan siswa aktif tersedia |
| **Pascakondisi** | Catatan kehadiran tersimpan per tanggal, rekap statistik terbarukan secara otomatis |
| **Acuan SRS** | ABS-01, ABS-02, ABS-03, ABS-04, ABS-05 |

**Alur utama (Input kehadiran - UC-10):**
1. Pengguna membuka halaman **Kehadiran**.
2. Pengguna memilih tanggal kehadiran (default hari ini) dan kelas yang diampu.
3. Sistem menampilkan daftar siswa di kelas tersebut (default status: 'Hadir').
4. Pengguna mengubah status untuk siswa yang tidak hadir: 'Sakit', 'Izin', 'Alfa', atau 'Terlambat', serta mengisi catatan/keterangan bila ada.
5. Pengguna menekan **Simpan Kehadiran**.
6. Sistem memvalidasi dan menyimpan data kehadiran harian.

**Alur utama (Koreksi kehadiran - UC-11):**
1. Wali Kelas atau Admin memilih tanggal lampau dan kelas yang ingin dikoreksi.
2. Pengguna mengubah status kehadiran siswa yang keliru lalu menekan **Simpan Perubahan**.
3. Sistem mencatat waktu koreksi dan identitas pengguna yang melakukan perubahan (jejak audit).

**Alur utama (Lihat rekap - UC-12):**
1. Pengguna membuka tab **Rekap Kehadiran**, memilih rentang waktu (harian/bulanan/semester) dan kelas.
2. Sistem mengkalkulasi persentase kehadiran per siswa dan menandai siswa yang persentase kehadirannya berada di bawah ambang batas peringatan.

**Alur alternatif:**
- **A1.** Kehadiran kelas pada tanggal tersebut sudah pernah diinput sebelumnya: sistem menampilkan dialog peringatan bahwa data sudah ada dan mengarahkan ke mode ubah/koreksi.

#### 5.4.2 Halaman Pelanggaran: UC-16 Catat pelanggaran, UC-17 Lihat riwayat poin, UC-18 Catat tindak lanjut, UC-19 Cetak surat panggilan

| | |
| --- | --- |
| **Aktor** | Guru (catat), Wali Kelas & Guru BK (catat, tindak lanjut, cetak surat), Admin (akses penuh) |
| **Prasyarat** | Pengguna berwenang sudah login; master jenis pelanggaran telah diatur |
| **Pascakondisi** | Pelanggaran tercatat, poin siswa terakumulasi otomatis, surat panggilan dapat dicetak bila mencapai ambang batas |
| **Acuan SRS** | TIB-02, TIB-03, TIB-04, TIB-05, TIB-06, TIB-07 |

**Alur utama (Catat pelanggaran - UC-16):**
1. Pengguna membuka halaman **Pelanggaran** dan menekan **Catat Pelanggaran**.
2. Pengguna mencari siswa, memilih jenis pelanggaran dari daftar master, tanggal kejadian, dan menulis keterangan rinci.
3. Sistem secara otomatis mengambil bobot poin pelanggaran sesuai jenis yang dipilih.
4. Pengguna menekan **Simpan**.
5. Sistem mengakumulasikan total poin pelanggaran siswa untuk tahun ajaran aktif dan mengecek apakah total poin telah melampaui ambang sanksi (misal SP1/SP2/Panggilan Orang Tua).

**Alur utama (Catat tindak lanjut/sanksi - UC-18):**
1. Wali Kelas, Guru BK, atau Admin membuka rincian pelanggaran siswa yang membutuhkan tindakan.
2. Pengguna menginput bentuk sanksi/tindak lanjut (pembinaan, teguran lisan, skorsing) dan memperbarui status penyelesaian kasus.
3. Sistem menyimpan data tindak lanjut.

**Alur utama (Cetak surat peringatan/panggilan - UC-19):**
1. Pada siswa yang telah melewati ambang sanksi, pengguna memilih opsi **Cetak Surat Peringatan/Panggilan**.
2. Sistem menyusun draf surat dengan kop resmi sekolah, memasukkan data siswa, rincian pelanggaran, serta jadwal pemanggilan orang tua.
3. Pengguna meninjau (*preview*) dan mencetak dokumen atau mengekspor ke format PDF.

---

### 5.5 Kelompok: Konseling dan Kotak masuk feedback

**Status: Disetujui**

#### 5.5.1 Halaman Konseling: UC-20 Catat sesi konseling, UC-21 Kelola status kasus, UC-22 Lihat riwayat konseling

| | |
| --- | --- |
| **Aktor** | Guru BK (khusus) |
| **Prasyarat** | Guru BK sudah login (hak akses rahasia) |
| **Pascakondisi** | Catatan kasus konseling tersimpan aman dan hanya dapat diakses oleh Guru BK |
| **Acuan SRS** | KNS-01, KNS-02, KNS-03, NFR-02, NFR-03 |

**Alur utama:**
1. Guru BK membuka halaman **Konseling**.
2. Guru BK memilih **Tambah Kasus Konseling** atau memilih kasus yang sedang berjalan.
3. Guru BK menginput/memperbarui data: tanggal pertemuan, siswa yang bersangkutan, topik permasalahan/kategori masalah, ringkasan pembahasan sesi konseling, dan rekomendasi tindak lanjut.
4. Guru BK memperbarui status kasus: 'Baru', 'Diproses', atau 'Selesai'.
5. Guru BK menekan **Simpan**.
6. Sistem menyimpan catatan konseling secara rahasia (tidak dapat dilihat oleh guru biasa maupun siswa).

**Alur alternatif:**
- **A1.** Pengguna non-Guru BK mencoba mengakses menu konseling: sistem menolak akses dan menyembunyikan menu tersebut dari antarmuka.

#### 5.5.2 Halaman Kotak masuk feedback: UC-26 Lihat dan saring feedback, UC-27 Ubah status & tanggapi, UC-28 Sembunyikan feedback

| | |
| --- | --- |
| **Aktor** | Admin (semua & sembunyikan), Guru Penerima (Wali Kelas / Guru BK sesuai kategori) |
| **Prasyarat** | Pengguna berwenang sudah login |
| **Pascakondisi** | Feedback ditanggapi dan status penanganan terbarui sehingga siswa dapat membaca tanggapan |
| **Acuan SRS** | FDB-03, FDB-04, FDB-06, FDB-07 |

**Alur utama (Lihat & Tanggapi - UC-26 & UC-27):**
1. Pengguna membuka halaman **Kotak masuk feedback**.
2. Sistem menampilkan daftar feedback masuk yang relevan:
   - Guru BK melihat feedback kategori 'Konseling/Pribadi'.
   - Wali Kelas melihat feedback kategori 'Akademik/Kelas' dari siswa di kelasnya.
   - Admin melihat seluruh feedback (termasuk 'Umum/Fasilitas').
3. Pengguna dapat menyaring feedback berdasarkan status ('Baru', 'Dibaca', 'Diproses', 'Selesai') dan tanggal.
4. Pengguna membuka salah satu feedback (status otomatis berubah menjadi 'Dibaca').
5. Pengguna mengetikkan tanggapan tertulis pada kolom respon dan mengubah status (misalnya menjadi 'Selesai').
6. Pengguna menekan **Kirim Tanggapan**.
7. Sistem menyimpan tanggapan yang akan tampil di halaman feedback siswa yang bersangkutan.

**Alur alternatif (Sembunyikan feedback - UC-28):**
1. Admin menemukan feedback yang memuat kata-kata tidak pantas atau spam.
2. Admin menekan tombol **Sembunyikan/Moderasi**.
3. Sistem mengubah status feedback menjadi disembunyikan dan mencatat tindakan tersebut ke dalam log aktivitas audit.

---

### 5.6 Kelompok: Laporan dan Pengaturan

**Status: Disetujui**

#### 5.6.1 Halaman Laporan: UC-30 Cetak dan ekspor laporan

| | |
| --- | --- |
| **Aktor** | Admin (seluruh laporan), Wali Kelas (laporan kelasnya) |
| **Prasyarat** | Pengguna berwenang sudah login |
| **Pascakondisi** | Laporan tercetak atau terunduh dalam format PDF/Excel dengan kop resmi sekolah |
| **Acuan SRS** | LAP-02, LAP-03, LAP-04, LAP-05 |

**Alur utama:**
1. Pengguna membuka halaman **Laporan**.
2. Pengguna memilih jenis laporan yang diinginkan:
   - Laporan Data Siswa (per kelas/jurusan/status).
   - Laporan Rekap Kehadiran (per periode harian, bulanan, atau semester).
   - Laporan Rekap Pelanggaran & Poin Siswa (per kelas/periode).
   - Laporan Rekap Capaian Prestasi Siswa.
3. Pengguna mengatur filter parameter (tahun ajaran, semester, kelas, rentang tanggal).
4. Pengguna menekan **Pratinjau (Preview)** untuk melihat tampilan dokumen dengan kop resmi sekolah.
5. Pengguna memilih tombol **Cetak (Print)** atau **Ekspor ke PDF/Excel**.
6. Sistem memproses file dan menyimpannya ke direktori komputer pengguna.

#### 5.6.2 Halaman Pengaturan: UC-03, UC-13, UC-14, UC-15, UC-25, UC-31

| | |
| --- | --- |
| **Aktor** | Admin |
| **Prasyarat** | Admin sudah login |
| **Pascakondisi** | Pengaturan sistem dan parameter kesiswaan terbarui |
| **Acuan SRS** | AUT-04, ABS-05, TIB-01, TIB-04, FDB-02, SYS-01 |

**Alur utama per sub-tab Pengaturan:**
1. **Identitas Sekolah & Kop Surat (UC-31):** Admin mengatur nama sekolah (SMK Tanjung Priok 2), alamat, logo sekolah, NPSN, dan format kop surat resmi.
2. **Kelola Akun Pengguna (UC-03):** Admin membuat akun staf baru, mereset password pengguna, atau menonaktifkan akun yang sudah tidak bertugas.
3. **Ambang Ketidakhadiran (UC-13):** Admin mengatur nilai persentase batas minimal kehadiran siswa (misal minimal 80%) sebelum sistem memicu peringatan absensi.
4. **Master Jenis Pelanggaran & Poin (UC-14):** Admin mengelola tabel master pelanggaran: nama pelanggaran, kategori (Ringan, Sedang, Berat), dan bobot poin (sekolah dapat menambah atau mengedit sesuai aturan tata tertib).
5. **Konfigurasi Tahapan Sanksi (UC-15):** Admin menentukan ambang akumulasi poin untuk tiap tahapan sanksi (misal: 25 poin = Peringatan Lisan, 50 poin = SP1, 75 poin = SP2, 100 poin = Panggilan Orang Tua).
6. **Kategori Feedback (UC-25):** Admin mengelola daftar kategori feedback dan memastikan pemetaan peran penerimanya.
7. Admin menekan **Simpan Pengaturan** pada masing-masing formulir.

---

### 5.7 Kelompok: Halaman opsional (jika waktu cukup)

**Status: Disetujui**

#### 5.7.1 Halaman Prestasi (staf): UC-32 Catat prestasi siswa & UC-33 Lihat riwayat prestasi

| | |
| --- | --- |
| **Aktor** | Admin, Guru |
| **Prasyarat** | Pengguna sudah login; modul prestasi diaktifkan |
| **Pascakondisi** | Capaian prestasi siswa tercatat dan masuk ke database |
| **Acuan SRS** | PRS-01, PRS-02 |

**Alur utama:**
1. Pengguna membuka halaman **Prestasi**.
2. Pengguna menekan **Tambah Prestasi Siswa**.
3. Pengguna menginput: nama siswa, nama kompetisi/kegiatan, kategori (akademik/non-akademik), tingkat (sekolah, kecamatan, kota, provinsi, nasional), tanggal perolehan, peringkat/juara, dan keterangan/catatan bukti sertifikat.
4. Pengguna menekan **Simpan**.
5. Sistem menyimpan catatan prestasi siswa dan menampilkan pembaruan pada tabel rekap prestasi.

#### 5.7.2 Halaman Mutasi dan kenaikan kelas: UC-34 & UC-35

| | |
| --- | --- |
| **Aktor** | Admin |
| **Prasyarat** | Admin sudah login |
| **Pascakondisi** | Status siswa terbarui dan riwayat perubahan status tercatat |
| **Acuan SRS** | MUT-01, MUT-02, MUT-03, MUT-04, MUT-05 |

**Alur utama (Mutasi siswa - UC-34):**
1. Admin membuka menu **Mutasi dan kenaikan kelas** > tab **Mutasi**.
2. Admin mencatat siswa masuk pindahan baru atau mencatat siswa keluar/pindah sekolah beserta tanggal efektif dan alasan resmi kepindahan.
3. Sistem memperbarui status siswa dan menyimpan riwayat mutasi.

**Alur utama (Kenaikan kelas massal & kelulusan - UC-35):**
1. Pada akhir tahun ajaran, Admin membuka tab **Kenaikan Kelas**.
2. Admin memilih rombel kelas asal dan rombel kelas tujuan, menandai siswa yang naik kelas secara massal, lalu menekan **Proses Kenaikan**.
3. Untuk siswa tingkat akhir (kelas XII), Admin memproses kelulusan massal dengan menandai siswa sebagai alumni/lulus.
4. Sistem memproses mutasi akademik dan memperbarui status kelas siswa.

#### 5.7.3 Halaman Alat sistem: UC-36 Backup & restore data, UC-37 Lihat log aktivitas

| | |
| --- | --- |
| **Aktor** | Admin |
| **Prasyarat** | Admin sudah login |
| **Pascakondisi** | File cadangan database terbentuk / data dipulihkan, atau log audit dapat ditinjau |
| **Acuan SRS** | SYS-02, SYS-03, NFR-07, NFR-11 |

**Alur utama (Backup & Restore - UC-36):**
1. Admin membuka menu **Alat sistem** > tab **Backup & Restore**.
2. Untuk backup: Admin menekan tombol **Cadangkan Database**, memilih folder penyimpanan, dan sistem mengekspor snapshot database ke file `.sql` atau berkas cadangan.
3. Untuk restore: Admin memilih file backup valid, menekan tombol **Pulihkan**, mengonfirmasi tindakan, dan sistem mengembalikan struktur/isi data.

**Alur utama (Log aktivitas - UC-37):**
1. Admin membuka tab **Log Aktivitas**.
2. Sistem menyajikan tabel rekam jejak audit: stempel waktu (*timestamp*), username pelaku, aksi yang dilakukan (login, tambah siswa, ubah nilai absensi, sanksi pelanggaran), dan rincian perubahan.
3. Admin dapat menyaring log berdasarkan pengguna atau rentang tanggal.

---

## 6. Diagram Use Case

**Status: Disetujui**

Bagian ini memodelkan hubungan antara aktor dan use case, termasuk pemaketan modul serta relasi ketergantungan `<<include>>` dan `<<extend>>`.

### 6.1 Diagram Hierarki dan Generalisasi Aktor

Diagram berikut menggambarkan relasi warisan (*inheritance/generalization*) antar aktor sistem.

```mermaid
flowchart TD
    User["«actor»\nPengguna (Abstrak)"]
    Admin["«actor»\nAdmin (Staf TU/Kesiswaan)"]
    Guru["«actor»\nGuru"]
    WaliKelas["«actor»\nWali Kelas"]
    GuruBK["«actor»\nGuru BK"]
    Siswa["«actor»\nSiswa"]

    Admin -->|is-a| User
    Guru -->|is-a| User
    Siswa -->|is-a| User
    WaliKelas -->|is-a| Guru
    GuruBK -->|is-a| Guru
```

---

### 6.2 Diagram Use Case: Autentikasi, Akun, dan Dashboard

Memodelkan use case dasar yang diakses oleh seluruh pengguna serta pengelolaan akun oleh Admin.

```mermaid
flowchart LR
    actorUser["Pengguna"]
    actorAdmin["Admin"]

    subgraph BoundaryAuth ["Modul Autentikasi dan Dashboard"]
        UC01(["UC-01 Login dan Logout"])
        UC02(["UC-02 Ubah Password"])
        UC29(["UC-29 Lihat Dashboard"])
        UC03(["UC-03 Kelola Akun Pengguna"])
        ValAuth(["Verifikasi Kredensial & Role"])
        ForcePass(["Wajib Ganti Password Pertama"])
    end

    actorUser --> UC01
    actorUser --> UC02
    actorUser --> UC29
    actorAdmin --> UC03

    UC01 -.->|"<<include>>"| ValAuth
    UC01 -.->|"<<extend>>"| ForcePass
```

---

### 6.3 Diagram Use Case: Modul Siswa (Halaman Siswa & Feedback)

Memodelkan batasan hak akses Siswa yang bersifat baca-saja (*read-only*) untuk data akademik/kedisiplinan, serta interaksi aktif pengiriman feedback.

```mermaid
flowchart LR
    actorSiswa["Siswa"]

    subgraph BoundarySiswa ["Area Siswa"]
        UC29S(["UC-29 Lihat Dashboard Siswa"])
        UC12S(["UC-12 Lihat Rekap Kehadiran Saya"])
        UC17S(["UC-17 Lihat Riwayat Poin Pelanggaran Saya"])
        UC33S(["UC-33 Lihat Riwayat Prestasi Saya (Opsional)"])
        UC23(["UC-23 Kirim Feedback"])
        UC24(["UC-24 Lihat Riwayat dan Tanggapan Feedback"])
        RouteFDB(["Routing Penerima Otomatis"])
    end

    actorSiswa --> UC29S
    actorSiswa --> UC12S
    actorSiswa --> UC17S
    actorSiswa --> UC33S
    actorSiswa --> UC23
    actorSiswa --> UC24

    UC23 -.->|"<<include>>"| RouteFDB
```

---

### 6.4 Diagram Use Case: Data Induk (Master Data)

Memodelkan pengelolaan data siswa, kelas, tahun ajaran, dan guru oleh Admin serta pencarian oleh Guru.

```mermaid
flowchart LR
    actorAdmin["Admin"]
    actorGuru["Guru"]

    subgraph BoundaryMaster ["Modul Data Induk"]
        UC04(["UC-04 Kelola Data Siswa"])
        UC05(["UC-05 Cari dan Lihat Data Siswa"])
        UC06(["UC-06 Kelola Jurusan, Kelas, Tahun Ajaran"])
        UC07(["UC-07 Tempatkan Siswa ke Kelas"])
        UC08(["UC-08 Kelola Data Guru dan Wali Kelas"])
        UC09(["UC-09 Ekspor Data Siswa"])
        ValNIS(["Validasi Keunikan NIS/NISN"])
    end

    actorAdmin --> UC04
    actorAdmin --> UC05
    actorAdmin --> UC06
    actorAdmin --> UC07
    actorAdmin --> UC08
    actorAdmin --> UC09

    actorGuru --> UC05

    UC04 -.->|"<<include>>"| ValNIS
    UC04 -.->|"<<extend>>"| UC09
```

---

### 6.5 Diagram Use Case: Kehadiran dan Tata Tertib Pelanggaran

Memodelkan pencatatan kehadiran harian, akumulasi poin pelanggaran, serta sanksi dan pencetakan surat peringatan/panggilan.

```mermaid
flowchart LR
    actorGuru["Guru"]
    actorWali["Wali Kelas"]
    actorBK["Guru BK"]
    actorAdmin["Admin"]

    subgraph BoundaryAbsenPelanggaran ["Modul Kehadiran & Pelanggaran"]
        UC10(["UC-10 Input Kehadiran Harian"])
        UC11(["UC-11 Koreksi Kehadiran"])
        UC12(["UC-12 Lihat Rekap Kehadiran"])
        UC16(["UC-16 Catat Pelanggaran Siswa"])
        UC17(["UC-17 Lihat Riwayat & Poin Pelanggaran"])
        UC18(["UC-18 Catat Tindak Lanjut / Sanksi"])
        UC19(["UC-19 Cetak Surat Peringatan / Panggilan"])
        AuditLog(["Pencatatan Audit Trail"])
        HitungPoin(["Akumulasi Poin Otomatis"])
    end

    actorGuru --> UC10
    actorGuru --> UC12
    actorGuru --> UC16
    actorGuru --> UC17

    actorWali --> UC11
    actorWali --> UC18
    actorWali --> UC19

    actorBK --> UC18
    actorBK --> UC19

    actorAdmin --> UC11
    actorAdmin --> UC12
    actorAdmin --> UC17
    actorAdmin --> UC18
    actorAdmin --> UC19

    UC11 -.->|"<<include>>"| AuditLog
    UC16 -.->|"<<include>>"| HitungPoin
    HitungPoin -.->|"<<extend>>\n(Melewati Ambang Sanksi)"| UC18
    UC18 -.->|"<<extend>>\n(Perlu Panggilan)"| UC19
```

---

### 6.6 Diagram Use Case: Bimbingan Konseling dan Kotak Masuk Feedback

Memodelkan penanganan konseling privat Guru BK dan pemrosesan feedback terarah oleh pihak sekolah.

```mermaid
flowchart LR
    actorBK["Guru BK"]
    actorWali["Wali Kelas"]
    actorAdmin["Admin"]

    subgraph BoundaryKonselingFeedback ["Modul Konseling & Feedback Masuk"]
        UC20(["UC-20 Catat Sesi Konseling"])
        UC21(["UC-21 Kelola Status Kasus Konseling"])
        UC22(["UC-22 Lihat Riwayat Konseling"])
        UC26(["UC-26 Lihat dan Saring Feedback Masuk"])
        UC27(["UC-27 Ubah Status dan Tanggapi Feedback"])
        UC28(["UC-28 Sembunyikan Feedback Tidak Pantas"])
        PrivasiBK(["Proteksi Hak Akses Privat"])
    end

    actorBK --> UC20
    actorBK --> UC21
    actorBK --> UC22
    actorBK --> UC26
    actorBK --> UC27

    actorWali --> UC26
    actorWali --> UC27

    actorAdmin --> UC26
    actorAdmin --> UC27
    actorAdmin --> UC28

    UC20 -.->|"<<include>>"| PrivasiBK
    UC22 -.->|"<<include>>"| PrivasiBK
    UC26 -.->|"<<extend>>"| UC27
    UC26 -.->|"<<extend>>"| UC28
```

---

### 6.7 Diagram Use Case: Laporan, Pengaturan, dan Alat Sistem

Memodelkan pelaporan ber-kop surat resmi, konfigurasi sistem kesiswaan, serta fitur opsional (jika waktu cukup).

```mermaid
flowchart LR
    actorAdmin["Admin"]
    actorWali["Wali Kelas"]

    subgraph BoundaryLaporanSistem ["Modul Laporan & Administrasi Sistem"]
        UC30(["UC-30 Cetak dan Ekspor Laporan"])
        UC13(["UC-13 Atur Ambang Ketidakhadiran"])
        UC14(["UC-14 Kelola Jenis Pelanggaran & Poin"])
        UC15(["UC-15 Atur Tahapan Sanksi"])
        UC25(["UC-25 Kelola Kategori Feedback"])
        UC31(["UC-31 Atur Identitas Sekolah & Kop Surat"])
        UC32(["UC-32 Catat Prestasi Siswa (Opsional)"])
        UC34(["UC-34 Mutasi Siswa Masuk/Keluar (Opsional)"])
        UC35(["UC-35 Kenaikan Kelas & Kelulusan (Opsional)"])
        UC36(["UC-36 Backup & Restore Data (Opsional)"])
        UC37(["UC-37 Lihat Log Aktivitas (Opsional)"])
        TemplateKop(["Penerapan Kop Resmi Sekolah"])
    end

    actorAdmin --> UC30
    actorAdmin --> UC13
    actorAdmin --> UC14
    actorAdmin --> UC15
    actorAdmin --> UC25
    actorAdmin --> UC31
    actorAdmin --> UC32
    actorAdmin --> UC34
    actorAdmin --> UC35
    actorAdmin --> UC36
    actorAdmin --> UC37

    actorWali --> UC30

    UC30 -.->|"<<include>>"| TemplateKop
```

---

### 6.8 Tabel Rangkuman Relasi Ketergantungan Use Case

| Tipe Relasi | Use Case Sumber | Use Case Target / Deskripsi | Penjelasan Kondisi |
| --- | --- | --- | --- |
| `<<include>>` | `UC-01` Login | Verifikasi Kredensial & Role | Login selalu mengeksekusi pemeriksaan hash password dan status akun |
| `<<extend>>` | `UC-01` Login | Wajib Ganti Password Pertama | Dieksekusi hanya jika akun baru pertama kali login dengan password default |
| `<<include>>` | `UC-04` Kelola Data Siswa | Validasi Keunikan NIS/NISN | Sistem wajib memeriksa NIS/NISN agar tidak terjadi duplikasi data siswa |
| `<<extend>>` | `UC-04` Kelola Data Siswa | `UC-09` Ekspor Data Siswa | Dipicu saat pengguna memilih opsi cetak/ekspor berkas eksternal |
| `<<include>>` | `UC-11` Koreksi Kehadiran | Pencatatan Jejak Audit | Setiap koreksi data kehadiran masa lalu wajib mencatat identitas pelaku dan stempel waktu |
| `<<include>>` | `UC-16` Catat Pelanggaran | Akumulasi Poin Otomatis | Setiap pelanggaran baru otomatis menambah total poin pelanggaran siswa |
| `<<extend>>` | Akumulasi Poin Otomatis | `UC-18` Catat Tindak Lanjut/Sanksi | Dipicu ketika total poin siswa mencapai atau melampaui ambang sanksi tertentu |
| `<<extend>>` | `UC-18` Catat Sanksi | `UC-19` Cetak Surat Panggilan | Dipicu ketika jenis sanksi memerlukan surat pemanggilan resmi bagi orang tua/wali |
| `<<include>>` | `UC-20` & `UC-22` Konseling | Proteksi Hak Akses Privat | Sistem memastikan hanya akun berhak Guru BK yang dapat membuka isi konseling |
| `<<include>>` | `UC-23` Kirim Feedback | Routing Penerima Otomatis | Sistem otomatis memetakan feedback ke penerima sesuai kategori yang dipilih siswa |
| `<<extend>>` | `UC-26` Saring Feedback | `UC-27` Tanggapi Feedback | Dipicu saat penerima memilih feedback masuk untuk diberi jawaban |
| `<<extend>>` | `UC-26` Saring Feedback | `UC-28` Sembunyikan Feedback | Dipicu oleh Admin jika menemukan feedback tidak pantas / spam |
| `<<include>>` | `UC-30` Cetak Laporan | Penerapan Kop Surat Sekolah | Seluruh pencetakan dokumen resmi otomatis menyertakan kop dan logo sekolah |

---

## 7. User Story

**Status: Disetujui**

Bagian ini mendefinisikan kebutuhan sistem dari perspektif pengguna akhir menggunakan format standar *User Story* (*As a... I want to... So that...*) yang dilengkapi dengan kriteria penerimaan (*Acceptance Criteria*).

### 7.1 Epic: Autentikasi dan Manajemen Pengguna

#### US-01: Login dan Kontrol Akses Berbasis Peran
- **Sebagai** Pengguna (Admin, Guru, Siswa),
- **Saya ingin** melakukan login dengan username dan password yang valid,
- **Sehingga** saya dapat mengakses fitur dan data yang sesuai dengan kewenangan peran saya.
- **Terkait:** `UC-01`, `AUT-01`, `AUT-05`, `NFR-01`, `NFR-02`
- **Kriteria Penerimaan:**
  1. Sistem memeriksa kesesuaian username dan kecocokan hash password.
  2. Sistem menolak login jika akun dinonaktifkan atau kredensial salah dengan pesan kesalahan yang aman tanpa membocorkan detail spesifik.
  3. Setelah login berhasil, pengguna langsung diarahkan ke Dashboard sesuai perannya (Admin, Guru biasa, Wali Kelas, Guru BK, atau Siswa).
  4. Sesi pengguna ditutup secara otomatis jika tidak ada aktivitas selama 30 menit.

#### US-02: Penggantian Password Mandiri dan Login Pertama
- **Sebagai** Pengguna,
- **Saya ingin** dapat mengubah password akun saya secara mandiri dan diwajibkan mengganti password bawaan saat pertama kali masuk,
- **Sehingga** keamanan akun saya tetap terjaga dan terlindungi dari akses tanpa izin.
- **Terkait:** `UC-01`, `UC-02`, `AUT-03`, `NFR-01`
- **Kriteria Penerimaan:**
  1. Saat login pertama kali menggunakan password default yang dibuat Admin, sistem langsung mengarahkan ke form penggantian password wajib sebelum bisa membuka dashboard.
  2. Password baru divalidasi memiliki panjang minimal 8 karakter.
  3. Pengguna wajib memasukkan password lama dengan benar dan konfirmasi password baru harus cocok.
  4. Password baru disimpan dalam bentuk hash aman ke basis data.

#### US-03: Pengelolaan Akun Staf dan Pengguna
- **Sebagai** Admin,
- **Saya ingin** dapat membuat akun pengguna baru, mereset password, dan menonaktifkan akun yang sudah tidak bertugas,
- **Sehingga** administrasi hak akses staf sekolah terpusat dan terkendali dengan tertib.
- **Terkait:** `UC-03`, `AUT-04`
- **Kriteria Penerimaan:**
  1. Admin dapat membuat akun baru untuk staf guru/kesiswaan dengan menetapkan username dan password awal.
  2. Akun siswa terhubung dengan data NIS siswa.
  3. Admin dapat mereset password akun pengguna jika pengguna lupa password.
  4. Admin dapat mengubah status akun menjadi nonaktif tanpa menghapus riwayat data transaksi masa lalu pengguna tersebut.

---

### 7.2 Epic: Manajemen Data Induk Kesiswaan

#### US-04: Pengelolaan Biodata Siswa Lengkap
- **Sebagai** Admin,
- **Saya ingin** dapat menginput, memperbarui, dan mengarsipkan data biodata siswa serta data orang tua/wali,
- **Sehingga** sekolah memiliki pangkalan data kesiswaan yang lengkap, terstruktur, dan akurat.
- **Terkait:** `UC-04`, `MST-01`, `MST-06`, `NFR-08`
- **Kriteria Penerimaan:**
  1. Form memvalidasi bahwa nomor induk (NIS dan NISN) bersifat unik dan tidak boleh ganda di dalam sistem.
  2. Menyimpan identitas lengkap siswa: nama, TTL, jenis kelamin, agama, alamat, nomor kontak, serta data orang tua/wali.
  3. Sistem mencegah penghapusan permanen (*hard delete*) pada siswa yang sudah memiliki riwayat absensi atau pelanggaran, dan menyediakan opsi nonaktifkan (*soft delete*).

#### US-05: Pencarian dan Penyaringan Cepat Siswa
- **Sebagai** Admin dan Guru,
- **Saya ingin** dapat mencari siswa berdasarkan nama atau NIS serta menyaring berdasarkan kelas, jurusan, dan status aktif,
- **Sehingga** saya dapat menemukan informasi siswa dengan cepat tanpa membuka arsip manual.
- **Terkait:** `UC-05`, `MST-02`
- **Kriteria Penerimaan:**
  1. Pencarian teks responsif terhadap pengetikan nama atau NIS siswa.
  2. Tersedia dropdown filter untuk rombel kelas, program keahlian/jurusan, dan status siswa.
  3. Klik pada baris siswa menampilkan detail kartu profil lengkap siswa.

#### US-06: Pengelolaan Master Jurusan, Rombel Kelas, dan Tahun Ajaran
- **Sebagai** Admin,
- **Saya ingin** dapat mengatur referensi kompetensi keahlian/jurusan, tingkatan rombel kelas, dan tahun ajaran aktif,
- **Sehingga** struktur organisasi akademik sekolah tertata sesuai periode kalender pendidikan yang berjalan.
- **Terkait:** `UC-06`, `MST-03`
- **Kriteria Penerimaan:**
  1. Admin dapat menambah dan mengedit master keahlian (jurusan) dan tingkat kelas (X, XI, XII).
  2. Admin dapat menetapkan satu tahun ajaran dan semester (Ganjil/Genap) sebagai status "Aktif".
  3. Seluruh pencatatan transaksi kehadiran dan pelanggaran otomatis merujuk pada tahun ajaran aktif saat itu.

#### US-07: Penempatan Siswa ke Rombongan Belajar (Rombel)
- **Sebagai** Admin,
- **Saya ingin** menempatkan daftar siswa ke rombongan belajar (rombel) kelas pada tahun ajaran aktif,
- **Sehingga** setiap siswa terdaftar di kelas yang tepat dan memiliki riwayat riil kelas per tahun ajaran.
- **Terkait:** `UC-07`, `MST-04`
- **Kriteria Penerimaan:**
  1. Admin dapat memilih rombel kelas tujuan dan menandai beberapa siswa aktif untuk dimasukkan ke rombel tersebut.
  2. Sistem memperingatkan jika ada siswa yang sudah terdaftar di kelas lain pada periode tahun ajaran yang sama.
  3. Riwayat penempatan kelas tersimpan dan dapat ditinjau kembali pada tahun-tahun berikutnya.

#### US-08: Pengelolaan Data Guru dan Penugasan Wali Kelas
- **Sebagai** Admin,
- **Saya ingin** mencatat data guru dan menetapkan penugasan wali kelas serta Guru BK,
- **Sehingga** hak akses guru terkait pengelolaan kelas dan konseling terkonfigurasi dengan tepat.
- **Terkait:** `UC-08`, `MST-05`
- **Kriteria Penerimaan:**
  1. Admin dapat menyimpan profil guru (NIP, nama, kontak).
  2. Satu rombel kelas hanya dapat diampu oleh satu Wali Kelas aktif pada periode tahun ajaran tertentu.
  3. Akun yang ditugaskan sebagai Wali Kelas otomatis mendapatkan menu kelola kehadiran, pelanggaran, dan rekap khusus untuk rombel yang diampunya.

#### US-09: Ekspor Data Siswa
- **Sebagai** Admin,
- **Saya ingin** dapat mengekspor daftar siswa ke file Excel atau format PDF,
- **Sehingga** data kesiswaan dapat diserahkan untuk pelaporan dinas atau keperluan arsip fisik.
- **Terkait:** `UC-09`, `MST-08`
- **Kriteria Penerimaan:**
  1. Admin dapat mengekspor seluruh data siswa atau hasil filter kelas tertentu.
  2. Dokumen yang dihasilkan terformat rapi dengan kop resmi sekolah dan nomor urut.

---

### 7.3 Epic: Kehadiran Siswa (Presensi)

#### US-10: Input Kehadiran Harian Per Kelas
- **Sebagai** Guru Piket atau Wali Kelas,
- **Saya ingin** menginput absensi harian siswa per kelas secara cepat dengan status Hadir, Sakit, Izin, Alfa, atau Terlambat,
- **Sehingga** rekam jejak kedisiplinan harian siswa terdokumentasi secara tertib dan akurat.
- **Terkait:** `UC-10`, `ABS-01`, `ABS-03`
- **Kriteria Penerimaan:**
  1. Daftar siswa di kelas terpilih langsung tampil dengan status default "Hadir".
  2. Pengguna cukup mengubah status bagi siswa yang Sakit, Izin, Alfa, atau Terlambat, serta menambahkan catatan bukti (misal: surat dokter).
  3. Sistem memvalidasi agar tidak terjadi duplikasi input kehadiran pada kelas dan tanggal yang sama.

#### US-11: Koreksi Kehadiran dengan Rekam Jejak Audit
- **Sebagai** Wali Kelas atau Admin,
- **Saya ingin** dapat memperbaiki catatan kehadiran yang keliru input di hari sebelumnya,
- **Sehingga** data kehadiran tetap akurat tanpa kehilangan catatan pertanggungjawaban.
- **Terkait:** `UC-11`, `ABS-02`, `NFR-11`
- **Kriteria Penerimaan:**
  1. Guru biasa tidak dapat mengubah presensi tanggal lampau; hanya Wali Kelas untuk kelasnya atau Admin yang berhak melakukan koreksi.
  2. Setiap perubahan status kehadiran mencatat nama pengubah, stempel waktu, dan keterangan perubahan ke tabel log audit.

#### US-12: Rekapitulasi Presensi dan Peringatan Batas Minimal
- **Sebagai** Admin dan Guru,
- **Saya ingin** melihat rekapitulasi persentase kehadiran per siswa/kelas dan melihat penanda siswa yang sering absen,
- **Sehingga** siswa yang berisiko drop-out atau melanggar aturan kehadiran dapat segera diidentifikasi.
- **Terkait:** `UC-12`, `UC-13`, `ABS-04`, `ABS-05`
- **Kriteria Penerimaan:**
  1. Menampilkan kalkulasi total H, S, I, A, T serta persentase kehadiran bersih.
  2. Memberikan penanda visual warna merah pada siswa yang persentase kehadirannya berada di bawah ambang batas minimal (misal < 80%).

---

### 7.4 Epic: Tata Tertib dan Pelanggaran

#### US-13: Konfigurasi Master Pelanggaran, Bobot Poin, dan Ambang Sanksi
- **Sebagai** Admin,
- **Saya ingin** mengatur daftar jenis pelanggaran, kategori bobot poin, dan ambang akumulasi sanksi,
- **Sehingga** tata tertib sekolah dapat disesuaikan secara fleksibel dengan aturan resmi yang berlaku.
- **Terkait:** `UC-14`, `UC-15`, `TIB-01`, `TIB-04`
- **Kriteria Penerimaan:**
  1. Sistem menyediakan data bawaan (*seed data*) contoh pelanggaran yang dapat diubah atau ditambah oleh Admin.
  2. Admin dapat mengelompokkan pelanggaran ke kategori Ringan, Sedang, atau Berat beserta nominal poinnya.
  3. Admin dapat menetapkan ambang sanksi (misal: 25 poin = Teguran Lisan, 50 poin = SP1, 75 poin = SP2, 100 poin = Panggilan Orang Tua).

#### US-14: Pencatatan Pelanggaran dan Akumulasi Poin Otomatis
- **Sebagai** Guru,
- **Saya ingin** mencatat pelanggaran yang dilakukan siswa di lingkungan sekolah,
- **Sehingga** poin pelanggaran siswa terakumulasi secara otomatis dan termonitor secara real-time.
- **Terkait:** `UC-16`, `UC-17`, `TIB-02`, `TIB-03`
- **Kriteria Penerimaan:**
  1. Guru memilih siswa, jenis pelanggaran dari master, tanggal kejadian, dan menulis deskripsi insiden.
  2. Poin pelanggaran otomatis terakumulasi ke saldo poin pelanggaran siswa pada tahun ajaran aktif.
  3. Jika akumulasi poin melampaui batas sanksi, sistem menampilkan pemberitahuan indikator level sanksi.

#### US-15: Penanganan Tindak Lanjut Sanksi dan Status Penyelesaian
- **Sebagai** Wali Kelas atau Guru BK,
- **Saya ingin** mencatat bentuk tindak lanjut atau sanksi pembinaan yang diberikan kepada siswa,
- **Sehingga** penanganan kedisiplinan tercatat jelas hingga kasus terselesaikan.
- **Terkait:** `UC-18`, `TIB-05`
- **Kriteria Penerimaan:**
  1. Pengguna dapat memilih catatan pelanggaran dan menginput bentuk tindakan (konseling, kerja sosial, skorsing, pembinaan).
  2. Memperbarui status penanganan kasus dari "Belum Ditindaklanjuti", "Dalam Proses", hingga "Selesai".

#### US-16: Pencetakan Surat Panggilan Orang Tua / Peringatan
- **Sebagai** Admin atau Wali Kelas,
- **Saya ingin** mencetak surat peringatan atau pemanggilan orang tua secara otomatis dari sistem,
- **Sehingga** proses pemanggilan siswa bermasalah dapat dilakukan secara formal dan hemat waktu.
- **Terkait:** `UC-19`, `TIB-06`
- **Kriteria Penerimaan:**
  1. Dokumen surat terisi otomatis dengan kop resmi sekolah, identitas siswa, rincian daftar pelanggaran, dan akumulasi poin.
  2. Format draf surat siap cetak langsung ke printer atau diekspor menjadi dokumen PDF.

---

### 7.5 Epic: Bimbingan dan Konseling (BK)

#### US-17: Pencatatan Sesi Konseling Rahasia
- **Sebagai** Guru BK,
- **Saya ingin** mencatat sesi konseling siswa beserta topik, kronologi, dan kesepakatan tindak lanjut,
- **Sehingga** pendampingan psikologis dan perilaku siswa terdokumentasi secara profesional.
- **Terkait:** `UC-20`, `KNS-01`, `KNS-03`, `NFR-03`
- **Kriteria Penerimaan:**
  1. Hanya pengguna dengan peran Guru BK yang dapat membuka form dan melihat data rincian konseling.
  2. Menyimpan tanggal konseling, nama siswa, jenis permasalahan (pribadi, sosial, belajar, karier), dan catatan sesi.
  3. Akses diblokir ketat bagi peran guru lain, admin umum, maupun akun siswa demi kerahasiaan konseling.

#### US-18: Manajemen Kasus Konseling Siswa
- **Sebagai** Guru BK,
- **Saya ingin** memperbarui status perkembangan kasus konseling siswa hingga tuntas,
- **Sehingga** tidak ada masalah kesiswaan yang terlewat dari pemantauan pendampingan.
- **Terkait:** `UC-21`, `UC-22`, `KNS-02`
- **Kriteria Penerimaan:**
  1. Guru BK dapat memfilter kasus konseling berdasarkan status: "Kasus Baru", "Dalam Proses Pembinaan", dan "Selesai".
  2. Tersedia rekap riwayat pendampingan yang dapat ditinjau berkala untuk evaluasi siswa.

---

### 7.6 Epic: Feedback Siswa

#### US-19: Pengiriman Feedback Terarah oleh Siswa
- **Sebagai** Siswa,
- **Saya ingin** mengirimkan masukan atau keluhan kepada pihak sekolah melalui formulir feedback dengan memilih kategori,
- **Sehingga** aspirasi saya tersampaikan langsung ke pihak yang berwenang secara aman dan tertib.
- **Terkait:** `UC-23`, `FDB-01`, `FDB-04`
- **Kriteria Penerimaan:**
  1. Siswa memilih kategori (Konseling/Pribadi, Akademik/Kelas, Umum/Fasilitas), mengisi subjek, dan menulis pesan.
  2. Sistem secara otomatis merutekan pesan ke penerima yang berwenang (Guru BK, Wali Kelas, atau Admin).
  3. Status pesan otomatis menjadi "Baru" dengan stempel tanggal pengiriman.

#### US-20: Pemantauan Riwayat dan Tanggapan Feedback
- **Sebagai** Siswa,
- **Saya ingin** melihat daftar feedback yang pernah saya kirim dan membaca tanggapan dari pihak sekolah,
- **Sehingga** saya mengetahui respon dan penyelesaian atas masukan yang saya sampaikan.
- **Terkait:** `UC-24`, `FDB-05`, `FDB-06`
- **Kriteria Penerimaan:**
  1. Siswa hanya dapat melihat pesan feedback miliknya sendiri.
  2. Siswa dapat melihat pembaruan status (Baru, Dibaca, Diproses, Selesai) serta tanggapan tertulis dari staf penangan.

#### US-21: Pemrosesan, Respon, dan Moderasi Feedback
- **Sebagai** Admin dan Guru Penerima,
- **Saya ingin** meninjau kotak masuk feedback, memberikan tanggapan tertulis, dan menyembunyikan pesan yang tidak pantas,
- **Sehingga** komunikasi masukan siswa terkelola secara edukatif dan kondusif.
- **Terkait:** `UC-26`, `UC-27`, `UC-28`, `FDB-03`, `FDB-06`, `FDB-07`
- **Kriteria Penerimaan:**
  1. Kotak masuk menampilkan pesan sesuai kategori hak penerima.
  2. Saat dibuka, status otomatis berubah dari "Baru" menjadi "Dibaca".
  3. Staf dapat mengetikkan respon balasan dan memperbarui status menjadi "Selesai".
  4. Admin memiliki tombol khusus untuk menyembunyikan feedback yang mengandung kata tidak pantas, dengan catatan tindakan masuk ke log audit.

---

### 7.7 Epic: Dashboard dan Laporan Kesiswaan

#### US-22: Dashboard Ringkasan Operasional Sesuai Peran
- **Sebagai** Pengguna Staf (Admin, Guru, Wali Kelas, Guru BK),
- **Saya ingin** melihat ringkasan statistik dan informasi penting saat pertama kali login,
- **Sehingga** saya dapat memantau kondisi kesiswaan terkini dan mengambil tindakan prioritas dengan cepat.
- **Terkait:** `UC-29`, `LAP-01`
- **Kriteria Penerimaan:**
  1. Admin melihat: total siswa aktif, rekap absensi hari ini, daftar pelanggaran terbaru, dan siswa di ambang sanksi.
  2. Wali Kelas melihat ringkasan yang sama tetapi terbatas khusus pada rombel kelas yang diampunya.
  3. Guru BK melihat daftar siswa yang mendekati ambang sanksi dan jumlah kasus konseling aktif.
  4. Guru melihat rangkuman pelanggaran yang ia catat dan pintasan ke menu absensi/pelanggaran.

#### US-23: Dashboard Siswa (Baca-Saja)
- **Sebagai** Siswa,
- **Saya ingin** melihat ringkasan data diri saya meliputi kehadiran, poin pelanggaran, dan status feedback,
- **Sehingga** saya dapat mengevaluasi kedisiplinan diri saya secara transparan.
- **Terkait:** `UC-12`, `UC-17`, `UC-29`, `PTL-01` s/d `PTL-04`
- **Kriteria Penerimaan:**
  1. Seluruh data pada tampilan dashboard siswa bersifat baca-saja (*read-only*).
  2. Menampilkan persentase kehadiran semester aktif, total poin pelanggaran, riwayat prestasi (jika ada), dan feedback terakhir.
  3. Sistem menjamin siswa tidak dapat melihat data milik siswa lain.

#### US-24: Cetak dan Ekspor Laporan Resmi Sekolah
- **Sebagai** Admin dan Wali Kelas,
- **Saya ingin** mencetak dan mengekspor laporan rekapitulasi data siswa, kehadiran, serta pelanggaran ber-kop resmi,
- **Sehingga** kebutuhan pelaporan administrasi sekolah dan rapat evaluasi dapat dipenuhi secara profesional.
- **Terkait:** `UC-30`, `LAP-02` s/d `LAP-05`, `SYS-01`
- **Kriteria Penerimaan:**
  1. Pengguna dapat memilih jenis laporan dan menentukan parameter filter (periode tanggal, semester, rombel kelas).
  2. Tampilan pratinjau (*preview*) menampilkan kop surat sekolah, logo, judul laporan, tabel data, serta kolom tanda tangan pejabat sekolah.
  3. Laporan dapat diekspor ke format PDF siap cetak atau format file spreadsheet Excel.

---

### 7.8 Epic: Fitur Tambahan / Opsional (Jika Waktu Cukup)

#### US-25: Pencatatan dan Rekapitulasi Prestasi Siswa
- **Sebagai** Guru dan Admin,
- **Saya ingin** mencatat prestasi lomba dan penghargaan yang diraih siswa,
- **Sehingga** rekam jejak prestasi siswa terdokumentasi dan dapat ditampilkan pada profil siswa.
- **Terkait:** `UC-32`, `UC-33`, `PRS-01`, `PRS-02`
- **Kriteria Penerimaan:**
  1. Form mencatat nama event, kategori (akademik/non-akademik), tingkat kompetisi, peringkat juara, tanggal, dan bukti sertifikat.
  2. Rekap prestasi tampil di halaman staf dan riwayat prestasi pribadi tampil di akun siswa terkait.

#### US-26: Mutasi Siswa dan Kenaikan Kelas Massal
- **Sebagai** Admin,
- **Saya ingin** mencatat mutasi siswa masuk/keluar serta memproses kenaikan kelas secara massal pada akhir tahun ajaran,
- **Sehingga** perputaran status siswa antar tahun ajaran dapat ditangani dengan cepat tanpa input satu per satu.
- **Terkait:** `UC-34`, `UC-35`, `MUT-01` s/d `MUT-05`
- **Kriteria Penerimaan:**
  1. Admin dapat mengubah status siswa menjadi pindah/keluar dengan tanggal dan alasan resmi.
  2. Sistem menyediakan antarmuka checklist untuk menaikkan seluruh siswa satu rombel ke rombel kelas di tingkat atasnya secara serentak.
  3. Siswa kelas XII dapat diubah statusnya menjadi lulus/alumni.

#### US-27: Pencadangan Database dan Peninjauan Log Audit
- **Sebagai** Admin,
- **Saya ingin** melakukan backup/restore database serta melihat riwayat log aktivitas pengguna,
- **Sehingga** keandalan data terjamin dari kerusakan dan setiap manipulasi data penting dapat diaudit.
- **Terkait:** `UC-36`, `UC-37`, `SYS-02`, `SYS-03`, `NFR-07`, `NFR-11`
- **Kriteria Penerimaan:**
  1. Admin dapat mengekspor file cadangan basis data (.sql/arsip) ke direktori lokal komputer.
  2. Admin dapat mengembalikan data dari file backup valid melalui konfirmasi keamanan.
  3. Tabel log menampilkan rekam jejak: stempel waktu, user penanggung jawab, jenis aksi, dan objek data yang diubah.

---

## 8. Batasan Ruang Lingkup

**Status: Disetujui**

Tidak dikerjakan pada prototype:

- Modul akademik: nilai, rapor, jadwal pelajaran, kurikulum
- Keuangan dan pembayaran (SPP)
- Penerimaan siswa baru (PPDB)
- E-learning
- Absensi berbasis wajah atau sidik jari
- Aplikasi mobile
- Versi web (akses dari perangkat pribadi siswa)
- Portal atau akses orang tua
- Ekstrakurikuler dan OSIS, pengumuman, dan notifikasi (ditunda)
- Impor data siswa dari Excel/CSV
- Integrasi dengan sistem lain (Dapodik, e-Rapor)
- Dukungan banyak sekolah sekaligus

Batasan lain:

- Tampilan (UI) mengikuti referensi dari penulis. Tidak ada desain tampilan sebelum referensi diberikan.
- Pengujian memakai data contoh.
- Hasil akhir berupa prototype fungsional, bukan aplikasi produksi penuh.

---

## 9. Keputusan Analisis

| No | Keputusan | Status |
| --- | --- | --- |
| 1 | Wali Kelas dan Guru BK adalah pengkhususan dari Guru, bukan aktor terpisah | Disetujui |
| 2 | Feedback siswa masuk inti prototype, sehingga siswa menjadi aktor | Disetujui |
| 3 | Dashboard siswa baca saja dan memuat kehadiran, pelanggaran, prestasi, dan feedback dengan detail tiap poin. Input siswa hanya feedback | Disetujui |
| 4 | Siswa boleh melihat poin pelanggarannya sendiri | Disetujui (hasil konfirmasi sekolah) |
| 5 | Aplikasi difokuskan ke desktop. Versi web ditunda karena waktu tidak cukup | Disetujui |
| 6 | UC-12, UC-17, dan UC-33 dipakai ulang di halaman siswa dengan batasan data milik sendiri. Jumlah use case tetap 37 | Disetujui |
| 7 | Aktor induk abstrak "Pengguna" untuk fungsi yang sama bagi semua peran | Disetujui |
| 8 | Isi dashboard per peran (bagian 5.1.2) | Disetujui |
| 9 | Username: staf memakai username buatan Admin, siswa memakai NIS | Disetujui |
| 10 | Batas tidak aktif sebelum sesi ditutup otomatis: 30 menit | Disetujui |
| 11 | Password awal dibuat Admin, dan pengguna wajib menggantinya saat login pertama | Disetujui |
| 12 | Aturan password baru: minimal 8 karakter | Disetujui |
| 13 | Penerima feedback ditentukan otomatis berdasarkan Kategori: 'Konseling/Pribadi' ke Guru BK, 'Akademik/Kelas' ke Wali Kelas siswa terkait, dan 'Umum/Fasilitas' ke Admin | Disetujui |

---

## 10. Hal yang Masih Terbuka

1. Cara pemasangan aplikasi desktop agar siswa dapat mengakses dashboard dan feedback. Diputuskan saat implementasi di sekolah.
2. Penggantian [TBD] di SRS yang tersisa: target kinerja (NFR-06) dan versi Java serta sistem operasi (NFR-09).

---

## 11. Riwayat Perubahan

| Versi | Perubahan |
| --- | --- |
| 0.1 | Kerangka dokumen. Bagian aktor, daftar use case, pemetaan halaman, dan batasan ruang lingkup terisi. Deskripsi use case kelompok Login, Dashboard, dan Akun saya (bagian 5.1) disetujui |
| 0.2 | Penjabaran rinci use case kelompok 5.2 s/d 5.7 (halaman siswa, data induk, kehadiran & pelanggaran, konseling & feedback, laporan & pengaturan, dan halaman opsional). Keputusan analisis nomor 9 s/d 12 disetujui, dan penambahan keputusan nomor 13 terkait aturan penerima feedback |
| 0.3 | Penambahan Diagram Use Case visual (Mermaid) per modul (6.1 s/d 6.7) serta tabel pemetaan relasi ketergantungan include dan extend (6.8). Bagian 6 dinyatakan Disetujui |
| 0.4 | Penyusunan 27 User Story lengkap (Bagian 7) yang mencakup 8 Epic beserta kriteria penerimaan (Acceptance Criteria). Dokumen analisis dinyatakan lengkap dan disetujui |
