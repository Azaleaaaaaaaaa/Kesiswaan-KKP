# Spesifikasi Kebutuhan Perangkat Lunak (SRS)

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

|  |  |
| --- | --- |
| **Versi** | 1.1 |
| **Perubahan dari v1.0** | Dashboard dan tampilan siswa (baca saja) masuk prototype. Siswa boleh melihat poin pelanggarannya. Akses aplikasi difokuskan ke desktop, versi web ditunda. Akses orang tua ditunda |
| **Status** | Draf final. Sudah dikonfirmasi dengan pihak sekolah |
| **Dasar penyusunan** | Studi literatur SIAKAD sekolah, praktik umum bidang kesiswaan SMK, dan hasil konfirmasi dengan pihak sekolah |

> **Cara membaca draf ini.** Setiap kebutuhan punya kode (misalnya `ABS-01`) dan prioritas: **Wajib** (harus ada di versi 1), **Penting** (sebaiknya ada di versi 1), **Opsional** (ditunda jika waktu terbatas). Bagian yang bergantung pada keputusan sekolah ditandai **\[TBD\]** dan dikumpulkan di Bagian 8.

---

## 1. Pendahuluan

### 1.1 Tujuan dokumen

Dokumen ini menjelaskan kebutuhan fungsional dan non-fungsional aplikasi manajemen kesiswaan di SMK Tanjung Priok 2 sebagai dasar tahap analisis, perancangan, dan implementasi.

### 1.2 Latar belakang masalah

Sekolah belum memiliki aplikasi administrasi kesiswaan. Pencatatan data siswa, kehadiran, dan pelanggaran masih manual sehingga memakan waktu, rawan salah, dan boros kertas. Masalah utama yang diidentifikasi: (1) penggunaan kertas dan dokumen manual yang berlebihan sehingga tidak efisien, (2) data siswa tidak terpusat, dan (3) kesulitan dalam memonitor siswa secara efektif.

### 1.3 Ruang lingkup

**Termasuk dalam aplikasi:**

- Data induk siswa, kelas, jurusan, dan tahun ajaran
- Kehadiran siswa
- Tata tertib dan pelanggaran siswa (sistem poin)
- Prestasi siswa
- Ekstrakurikuler dan OSIS
- Bimbingan konseling (BK)
- Mutasi dan status siswa (masuk, pindah, naik kelas, lulus)
- Laporan dan cetak dokumen
- Dashboard dan tampilan siswa (baca saja): kehadiran, poin pelanggaran, prestasi
- Feedback dari siswa

**Tidak termasuk (di luar lingkup versi 1):**

- Modul akademik: nilai, rapor, jadwal pelajaran, kurikulum
- Keuangan dan pembayaran (SPP)
- Penerimaan siswa baru (PPDB)
- E-learning
- Absensi berbasis wajah atau sidik jari
- Aplikasi mobile
- Versi web (akses dari perangkat pribadi siswa)
- Portal atau akses orang tua
- Dukungan banyak sekolah sekaligus

### 1.4 Definisi dan singkatan

| Istilah | Arti |
| --- | --- |
| SRS | Software Requirements Specification |
| BK | Bimbingan dan Konseling |
| TU | Tata Usaha |
| NIS / NISN | Nomor Induk Siswa / Nomor Induk Siswa Nasional |
| CRUD | Create, Read, Update, Delete (tambah, lihat, ubah, hapus) |
| PKL | Praktik Kerja Lapangan |

---

## 2. Deskripsi Umum

### 2.1 Perspektif produk

Aplikasi berdiri sendiri dan tidak memerlukan integrasi dengan sistem lain. Pihak sekolah mengonfirmasi bahwa integrasi dengan sistem yang sudah dipakai (Dapodik, e-Rapor, dll.) tidak diperlukan.

### 2.2 Pengguna dan peran

| Peran | Deskripsi |
| --- | --- |
| **Admin** | Staf TU/kesiswaan. Mengelola data induk, akun, dan pengaturan |
| **Guru** | Guru umum atau guru piket. Mencatat kehadiran dan pelanggaran sesuai cakupannya |
| **Wali Kelas** | Hak tambahan pada akun Guru. Mengelola data kelas yang diampu |
| **Guru BK** | Hak tambahan pada akun Guru. Mengelola catatan konseling |
| **Siswa** | Melihat data dirinya melalui dashboard (baca saja) dan mengirim feedback. Feedback adalah satu-satunya input siswa |
| **Orang Tua** | Belum menjadi pengguna di prototype (ditunda). Datanya hanya tersimpan sebagai data orang tua/wali pada siswa |

Kepala sekolah/wakasek yang hanya melihat laporan dapat ditambahkan pada tahap lanjut **\[TBD\]**.

### 2.3 Lingkungan operasi

- Bahasa pemrograman: **Java** (sesuai judul KKP)
- Bentuk aplikasi: **desktop** (Swing/JavaFX). Versi web ditunda karena waktu pengerjaan tidak mencukupi
- Basis data: relasional (dipilih di tahap desain)

### 2.4 Batasan

- Judul KKP sudah disetujui dan tidak diubah, sehingga ruang lingkup berfokus pada kesiswaan.
- Tampilan (UI) mengikuti referensi dari penulis. Tidak ada desain tampilan sebelum referensi diberikan.
- Pengujian memakai data contoh (data siswa tahun 2025/2026 untuk demo), bukan data siswa asli.
- Hasil akhir berupa **prototype** fungsional, bukan aplikasi produksi penuh.
- Waktu pengerjaan **2 bulan** dan dibuat laporan akhir KKP.
- Setelah KKP selesai, aplikasi diserahkan ke **pihak sekolah** untuk pemeliharaan.

### 2.5 Asumsi dan ketergantungan

- Sekolah menyediakan komputer yang mampu menjalankan aplikasi.
- Sekolah menyediakan tata tertib, daftar pelanggaran, dan aturan poin.
- Pihak sekolah bersedia menjadi narasumber dan memvalidasi dokumen ini.
- Siswa mengakses dashboard dan feedback melalui aplikasi desktop. Cara pemasangan di sekolah diputuskan saat implementasi di sekolah.

---

## 3. Kebutuhan Fungsional

### 3.1 Autentikasi dan Manajemen Akun (AUT)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| AUT-01 | Sistem harus dapat melakukan login dengan username dan password | Wajib |
| AUT-02 | Sistem harus dapat logout, dan sesi berakhir otomatis setelah tidak aktif beberapa waktu | Penting |
| AUT-03 | Pengguna harus dapat mengubah password sendiri | Wajib |
| AUT-04 | Admin harus dapat menambah, menonaktifkan, dan mereset akun pengguna | Wajib |
| AUT-05 | Sistem harus membatasi fitur dan data sesuai peran pengguna (Bagian 4) | Wajib |

### 3.2 Data Induk (MST)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| MST-01 | Admin harus dapat menambah, melihat, mengubah, dan menonaktifkan data siswa (identitas, alamat, kontak, data orang tua/wali, jurusan, kelas, status) | Wajib |
| MST-02 | Sistem harus dapat mencari dan menyaring siswa berdasarkan nama, NIS/NISN, kelas, jurusan, dan status | Wajib |
| MST-03 | Admin harus dapat mengelola data jurusan/kompetensi keahlian, kelas, dan tahun ajaran | Wajib |
| MST-04 | Admin harus dapat menempatkan siswa ke kelas per tahun ajaran, dan sistem menyimpan riwayat kelas | Wajib |
| MST-05 | Sistem harus menyimpan data ringkas guru dan penetapan wali kelas per kelas | Wajib |
| MST-06 | Sistem harus mengaitkan satu orang tua/wali dengan satu atau lebih siswa | Penting |
| MST-07 | Admin harus dapat mengimpor data siswa dari file Excel/CSV dengan validasi data | Opsional (tidak untuk prototype) |
| MST-08 | Sistem harus dapat mengekspor data siswa ke Excel atau PDF | Penting |

### 3.3 Kehadiran Siswa (ABS)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| ABS-01 | Wali kelas/guru piket harus dapat menginput kehadiran **harian** per kelas dengan status: hadir, sakit, izin, alfa, atau terlambat | Wajib |
| ABS-02 | Sistem harus mengizinkan koreksi kehadiran oleh pihak berwenang dan menyimpan jejak perubahan | Penting |
| ABS-03 | Sistem harus dapat mencatat keterangan dan bukti izin/sakit | Penting |
| ABS-04 | Sistem harus menampilkan rekap kehadiran harian, bulanan, dan semester per siswa dan per kelas | Wajib |
| ABS-05 | Sistem harus menghitung persentase kehadiran dan menandai siswa yang melewati ambang ketidakhadiran (ambang dikonfigurasi oleh admin) | Penting |
| ABS-06 | Siswa harus dapat melihat rekap dan detail kehadiran miliknya melalui dashboard siswa | Penting |

### 3.4 Tata Tertib dan Pelanggaran (TIB)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| TIB-01 | Admin harus dapat mengelola master jenis pelanggaran, kategori, dan bobot poin. Aplikasi menyediakan data contoh; sekolah mengonfigurasi sesuai aturan yang berlaku | Wajib |
| TIB-02 | Guru/wali kelas harus dapat mencatat pelanggaran siswa (tanggal, jenis, keterangan, pencatat) | Wajib |
| TIB-03 | Sistem harus mengakumulasi poin pelanggaran per siswa per tahun ajaran secara otomatis | Wajib |
| TIB-04 | Sistem harus menandai tahapan sanksi sesuai ambang poin dan menampilkan peringatan di dashboard. Aturan sanksi dikonfigurasi oleh admin | Penting |
| TIB-05 | Sistem harus mencatat tindak lanjut/sanksi dan status penyelesaian | Penting |
| TIB-06 | Sistem harus dapat mencetak surat peringatan atau panggilan orang tua dari template | Penting |
| TIB-07 | Sistem harus menampilkan riwayat pelanggaran per siswa dan rekap per kelas/periode | Wajib |
| TIB-08 | Siswa harus dapat melihat poin dan riwayat pelanggaran miliknya melalui dashboard siswa (sudah disetujui sekolah) | Penting |

### 3.5 Prestasi Siswa (PRS)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| PRS-01 | Guru/admin harus dapat mencatat prestasi siswa (nama lomba/kegiatan, jenis akademik/non-akademik, tingkat, tanggal, peringkat, bukti) | Wajib |
| PRS-02 | Sistem harus menampilkan riwayat prestasi per siswa dan rekap per periode. Siswa dapat melihat riwayat prestasinya sendiri melalui dashboard siswa | Penting |
| PRS-03 | Sistem dapat memberi poin prestasi yang dapat mengimbangi poin pelanggaran | Opsional |

### 3.6 Ekstrakurikuler dan OSIS (EKS)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| EKS-01 | Admin harus dapat mengelola data ekstrakurikuler/organisasi dan pembinanya | Penting |
| EKS-02 | Sistem harus mencatat keanggotaan siswa pada ekstrakurikuler/OSIS per tahun ajaran | Penting |
| EKS-03 | Pembina harus dapat mencatat kehadiran kegiatan | Opsional |
| EKS-04 | Sistem harus menampilkan rekap anggota per ekstrakurikuler | Penting |

### 3.7 Bimbingan Konseling (KNS)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| KNS-01 | Guru BK harus dapat mencatat sesi konseling (tanggal, siswa, topik, ringkasan, tindak lanjut) | Penting |
| KNS-02 | Sistem harus mencatat status kasus (baru, diproses, selesai) | Penting |
| KNS-03 | Sistem harus membatasi akses detail konseling hanya untuk Guru BK | Wajib |
| KNS-04 | Sistem harus mencatat pemanggilan orang tua beserta hasilnya | Opsional |
| KNS-05 | Sistem dapat menampilkan rekap jumlah kasus tanpa membuka isi detail | Opsional |

### 3.8 Mutasi dan Status Siswa (MUT)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| MUT-01 | Admin harus dapat mencatat siswa masuk (baru atau pindahan) | Wajib |
| MUT-02 | Admin harus dapat mencatat siswa pindah/keluar beserta tanggal dan alasan | Wajib |
| MUT-03 | Admin harus dapat memproses kenaikan kelas secara massal | Penting |
| MUT-04 | Admin harus dapat menandai siswa lulus sebagai alumni | Penting |
| MUT-05 | Sistem harus menyimpan riwayat perubahan status siswa | Penting |

### 3.9 Dashboard dan Laporan (LAP)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| LAP-01 | Sistem harus menampilkan dashboard ringkasan sesuai peran (jumlah siswa aktif, kehadiran hari ini, pelanggaran terbaru, siswa mendekati ambang sanksi) | Penting |
| LAP-02 | Sistem harus menyediakan laporan data siswa per kelas/jurusan | Wajib |
| LAP-03 | Sistem harus menyediakan laporan kehadiran per periode | Wajib |
| LAP-04 | Sistem harus menyediakan laporan pelanggaran dan prestasi per periode | Wajib |
| LAP-05 | Sistem harus dapat mencetak dan mengekspor laporan ke PDF/Excel dengan kop sekolah | Penting |

### 3.10 Dashboard dan Tampilan Siswa (PTL)

> Dashboard siswa masuk prototype dan bersifat baca saja. Satu-satunya input siswa adalah feedback (bagian 3.12). Akses orang tua dan pengumuman ditunda ke tahap lanjut.

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| PTL-01 | Siswa harus dapat melihat profil dirinya | Penting |
| PTL-02 | Siswa harus dapat melihat dashboard ringkasan yang memuat kehadiran, poin pelanggaran, prestasi, dan status feedback miliknya | Penting |
| PTL-03 | Siswa harus dapat membuka detail dari setiap bagian dashboard (rincian kehadiran, riwayat pelanggaran, riwayat prestasi, riwayat feedback) | Penting |
| PTL-04 | Sistem hanya menampilkan data milik siswa yang sedang login, dan semua data pada dashboard siswa bersifat baca saja | Wajib |
| PTL-05 | Admin dapat membuat pengumuman yang dapat dilihat siswa dan orang tua | Ditunda |
| PTL-06 | Orang tua dapat melihat data anaknya | Ditunda |

Bagian prestasi pada dashboard mengikuti modul prestasi (PRS) yang dikerjakan jika waktu cukup.

### 3.11 Administrasi Sistem (SYS)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| SYS-01 | Admin harus dapat mengatur identitas sekolah (nama, logo, kop surat) dan tahun ajaran aktif | Wajib |
| SYS-02 | Sistem harus mencatat log aktivitas penting (login, ubah/hapus data) | Penting |
| SYS-03 | Admin harus dapat melakukan backup dan restore data | Penting |
| SYS-04 | Admin harus dapat mengelola template surat | Opsional |

### 3.12 Feedback Siswa (FDB)

Modul ini memungkinkan siswa menyampaikan masukan kepada sekolah.

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FDB-01 | Siswa harus dapat mengirim feedback melalui formulir yang memuat kategori, subjek, dan isi feedback. Tanggal kirim dicatat otomatis | Wajib |
| FDB-02 | Admin harus dapat mengelola daftar kategori feedback (tambah, ubah, nonaktifkan) | Wajib |
| FDB-03 | Penerima (admin/guru terkait) harus dapat melihat daftar feedback masuk dan menyaringnya berdasarkan kategori, status, dan periode | Wajib |
| FDB-04 | Sistem harus mengelola status penanganan feedback (baru, dibaca, diproses, selesai) | Wajib |
| FDB-05 | Siswa harus dapat melihat riwayat feedback yang pernah dikirim beserta statusnya | Penting |
| FDB-06 | Penerima harus dapat memberi tanggapan tertulis yang dapat dilihat oleh pengirim | Penting |
| FDB-07 | Admin harus dapat menyembunyikan feedback yang tidak pantas, dan tindakan ini tercatat di log | Penting |

---

## 4. Matriks Hak Akses (Usulan)

Keterangan: **K** = kelola penuh, **I** = input/ubah sesuai cakupan, **L** = lihat (sesuai cakupan), **–** = tidak ada akses.

| Modul | Admin | Guru | Wali Kelas | Guru BK | Siswa | Orang Tua |
| --- | --- | --- | --- | --- | --- | --- |
| Data siswa dan master | K | L | L (kelasnya) | L | L (dirinya) | – |
| Penempatan kelas dan mutasi | K | – | L (kelasnya) | – | – | – |
| Kehadiran | K | I | I (kelasnya) | L | L (dirinya) | – |
| Pelanggaran | K | I | I (kelasnya) | I | L (dirinya) | – |
| Prestasi | K | I | I (kelasnya) | L | L (dirinya) | – |
| Ekstrakurikuler/OSIS | K | I (pembina) | L | L | L (dirinya) | – |
| Konseling | – | – | – | K | – | – |
| Feedback siswa | K | – | – | L\* | I (milik sendiri) | – |
| Dashboard | L | L | L | L | L (dirinya) | – |
| Laporan | K | L | L (kelasnya) | L | – | – |
| Akun dan pengaturan sistem | K | – | – | – | – | – |

\* Bergantung kebijakan sekolah. Semua pengguna dapat mengubah password sendiri.

---

## 5. Kebutuhan Non-Fungsional

| Kode | Kategori | Kebutuhan |
| --- | --- | --- |
| NFR-01 | Keamanan | Password disimpan dalam bentuk hash, bukan teks biasa |
| NFR-02 | Keamanan | Setiap akses data dibatasi sesuai peran, termasuk pembatasan siswa hanya pada data miliknya |
| NFR-03 | Privasi | Data pribadi siswa dan catatan konseling diperlakukan rahasia. Pengujian memakai data contoh |
| NFR-04 | Kegunaan | Antarmuka berbahasa Indonesia dan mudah dipakai staf non-teknis tanpa pelatihan panjang |
| NFR-05 | Kegunaan | Tampilan mengikuti referensi desain dari penulis |
| NFR-06 | Kinerja | Operasi umum (cari siswa, simpan data, tampil rekap) berjalan dalam waktu wajar pada komputer sekolah **\[TBD: target angka\]** |
| NFR-07 | Keandalan | Data tidak hilang saat aplikasi ditutup tidak normal. Tersedia backup dan restore |
| NFR-08 | Integritas data | Sistem memvalidasi input (data wajib, format NIS/NISN, tanggal) dan mencegah duplikasi data siswa |
| NFR-09 | Portabilitas | Aplikasi berjalan pada versi Java dan sistem operasi yang dipakai sekolah **\[TBD\]** |
| NFR-10 | Pemeliharaan | Kode terstruktur per modul dan disertai dokumentasi agar mudah dilanjutkan |
| NFR-11 | Jejak audit | Perubahan data penting dapat ditelusuri (siapa, kapan, apa) |

---

## 6. Kebutuhan Antarmuka Eksternal

- **Antarmuka pengguna:** dirancang setelah penulis memberikan referensi tampilan. Sebelum itu hanya dibuat kerangka fungsional tanpa desain visual.
- **Perangkat keras:** printer untuk cetak laporan dan surat.
- **Perangkat lunak:** Java (versi ditentukan di tahap desain), basis data relasional.
- **Format berkas:** impor Excel/CSV, ekspor PDF dan Excel.

---

## 7. Kebutuhan Data (Gambaran Awal)

Entitas utama yang diperkirakan: Pengguna, Siswa, Orang Tua/Wali, Guru, Jurusan, Kelas, Tahun Ajaran, Penempatan Kelas, Kehadiran, Jenis Pelanggaran, Pelanggaran Siswa, Tindak Lanjut, Prestasi, Ekstrakurikuler, Keanggotaan Ekstrakurikuler, Konseling, Feedback, Kategori Feedback, Tanggapan Feedback, Mutasi/Status Siswa, Log Aktivitas. Rancangan rinci (ERD) disusun di tahap desain.

---

## 8. Hasil Konfirmasi ke Sekolah dan Dosen

1. Tugas dan program bidang kesiswaan yang sebenarnya, serta masalah yang paling mendesak > Digitalisasi agar penggunaan kertas dan dokumen manual berkurang > tidak terpusatnya data > susah untuk memonitor siswa
2. Bentuk aplikasi (desktop atau web) berdasarkan kondisi komputer dan jaringan sekolah > Desktop java > fokus ke desktop dulu, versi web ditunda karena waktu tidak cukup
3. Sistem lain yang sudah dipakai (Dapodik, e-Rapor, dan lainnya) dan kebutuhan integrasi > tidak perlu integrasi   
4. Data siswa lama (format dan jumlah) dan perlu tidaknya fitur impor > data siswa tahun 2025/2026 akan di gunakan untuk contoh demo aplikasi / kesampingkan dulu fitur import
5. Tata tertib: daftar pelanggaran, bobot poin, ambang dan tahapan sanksi > sediakan saja contoh pelanggaran dan sanksi > setelah aplikasi berjalan tinggal sekolah update sesuai aturan di sekolah
6. Aturan kehadiran: per hari atau per mapel, jenis status, ambang ketidakhadiran > **per hari**. Jenis status: hadir, sakit, izin, alfa, terlambat
7. Kebijakan akses orang tua dan siswa, serta kerahasiaan data konseling > data konseling cukup diakses oleh guru BK saja > siswa boleh melihat poin pelanggarannya sendiri > akses orang tua ditunda ke tahap lanjut
8. Format cetak dan laporan yang dibutuhkan (kop, surat, rekap) > kop surat
9. Apakah PKL termasuk lingkup kesiswaan > tidak
10. Hasil akhir yang diharapkan: rancangan, prototype, atau aplikasi yang dipakai > prototype
11. Ketentuan laporan KKP dari kampus dan batas waktu > waktu 2 bulan > dibuat laporan akhir KKP
12. Pihak yang merawat aplikasi setelah KKP selesai dan pengelolaan akun admin > pihak sekolah
13. Cara siswa mengakses dashboard dan feedback > melalui aplikasi desktop. Akses dari perangkat pribadi siswa menunggu versi web (ditunda karena waktu tidak cukup)

---

## 9. Cakupan Prototype

| Cakupan | Modul |
| --- | --- |
| **Prototype (inti)** | AUT, MST (tanpa impor), ABS, TIB, KNS, FDB, PTL (dashboard siswa), LAP (laporan dasar), SYS-01 |
| **Prototype jika waktu cukup** | PRS, MUT, SYS-02/03 |
| **Ditunda (setelah prototype)** | EKS, versi web, akses/portal orang tua, pengumuman, notifikasi |

Cakupan prototype ditetapkan berdasarkan hasil konfirmasi dengan pihak sekolah. Waktu pengerjaan: 2 bulan.

---

## 10. Riwayat Perubahan

| Versi | Perubahan |
| --- | --- |
| 1.0 | Hasil konfirmasi dengan pihak sekolah: desktop Java, prototype, waktu 2 bulan, portal siswa dan orang tua serta ekstrakurikuler ditunda |
| 1.1 | Dashboard dan tampilan siswa (baca saja) masuk prototype (PTL-01 sampai PTL-04). Siswa boleh melihat poin pelanggarannya (TIB-08). Orang tua ditunda (PTL-06). Feedback masuk inti prototype. Akses aplikasi difokuskan ke desktop, versi web ditunda |
