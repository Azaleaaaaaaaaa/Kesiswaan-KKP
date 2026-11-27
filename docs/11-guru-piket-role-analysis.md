# Analisis Kebutuhan & Spesifikasi Peran Guru Piket: Kedisiplinan, BK, dan Kotak Aspirasi

**Kode Dokumen:** `DOC-SDLC-11`  
**Proyek:** Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2  
**Tahap SDLC:** Analisis Kebutuhan & Desain Hak Akses (RBAC)  
**Tanggal:** 21 Oktober 2026  
**Penulis:** Tim Pengembang Kesiswaan  

---

## 1. Latar Belakang & Pertanyaan Kunci

Pengguna telah menyetujui keputusan terkait menu Kedisiplinan & BK untuk peran **Guru Piket (`GURU_PIKET`)** menggunakan **Opsi 1 (Pos Piket Kedisiplinan Terbatas)**. 

Selanjutnya, pengguna mengajukan pertanyaan analisis lanjutan:
> *"Oke saya setuju untuk opsi 1, tapi sebelum itu kita perlu analisa juga pada menu aspirasi, perlukah guru piket mengakses menu aspirasi, coba di analisa juga."*

Dokumen ini melengkapi analisis menyeluruh mengenai batasan hak akses Guru Piket, khususnya terhadap **Menu Kotak Aspirasi Siswa (`FeedbackPanel`)**, aspek kerahasiaan (*privacy*), wewenang institusional tanggapan resmi, serta arsitektur sidebar dan dashboard untuk peran Guru Piket.

---

## 2. Tupoksi Operasional Nyata Guru Piket di Lapangan

Untuk menentukan apakah suatu peran berhak mengakses suatu menu, kita merujuk pada tugas pokok dan fungsi (tupoksi) riil Guru Piket di SMK Tanjung Priok 2:

```
                  +----------------------------------------------+
                  |         TUGAS OPERASIONAL GURU PIKET         |
                  +----------------------------------------------+
                                         |
         +-------------------------------+-------------------------------+
         |                                                               |
         v                                                               v
[Pagi Hari - Gerbang Sekolah]                                   [Siang Hari - Koridor / Jam KBM]
1. Mengawasi siswa masuk gerbang                                1. Mengisi presensi kelas jika guru mapel berhalangan
2. Menjaring siswa TERLAMBAT (> 15 mnt)                         2. Menertibkan siswa bolos / berkeliaran di luar jam KBM
3. Menertibkan seragam, dasi, ikat pinggang, rambut, sepatu     3. Mencatat izin keluar/masuk gerbang sekolah
4. Mengamankan razia barang terlarang di gerbang                4. Mengkoordinasikan insiden ke Wali Kelas / BK
```

Karakteristik penting peran Guru Piket:
1. **Penugasan Bergilir (Shift Harian/Mingguan):** Guru yang bertugas sebagai guru piket berganti-ganti setiap hari (misalnya: Senin = Pak Budi & Bu Siti, Selasa = Bu Dina & Pak Hendra).
2. **Fokus pada Kejadian Lapangan & Fisik Hari Ini:** Guru piket bertugas menjaga ketertiban fisik sekolah pada hari bertugas, bukan menangani urusan manajerial atau konseling jangka panjang.

---

## 3. Analisis Mendalam: Perlukah Guru Piket Mengakses Menu Kotak Aspirasi?

### 3.1. Apa Isi & Tujuan Kotak Aspirasi di Sistem Kesiswaan?
Sistem Kotak Aspirasi (`FeedbackPanel`) dirancang untuk menampung pesan, keluhan, dan permohonan bantuan dari siswa yang terbagi dalam 3 kategori utama:
1. **Bimbingan, Konseling & Pribadi:** Masalah kesehatan mental, aduan perundungan (*bullying*), masalah keluarga, atau konflik pribadi antar siswa. (Target penanganan: **Guru BK**).
2. **Kedisiplinan & Pembinaan:** Masalah tata tertib kelas, usulan pembinaan siswa. (Target penanganan: **Wali Kelas / Kesiswaan**).
3. **Fasilitas & Layanan Sekolah:** Keluhan sarana prasarana (AC mati, toilet rusak, proyektor bermasalah, kebersihan kantin) atau kritik kebijakan sekolah. (Target penanganan: **Admin / Tata Usaha / Sarpras**).

### 3.2. Evaluasi Hak Akses Guru Piket terhadap Kotak Aspirasi

Mari kita telaah dari 3 sudut pandang krusial:

#### A. Sudut Pandang Kerahasiaan & Privasi Siswa (Data Privacy & Confidentiality)
* **Kenyataan Kasus:** Banyak aspirasi siswa bersifat **sangat sensitif dan rahasia**, seperti curhat siswa yang merasa tertekan, aduan korban pelecehan, atau laporan siswa yang diintimidasi oleh geng sekolah.
* **Risiko Kebocoran Informasi:** Guru piket berganti-ganti setiap hari. Jika menu Kotak Aspirasi dibuka untuk Guru Piket, maka **seluruh guru yang sedang piket dapat membaca pesan-pesan sensitif tersebut**. Siswa akan merasa tidak aman (*distrust*) dan takut mengirimkan aspirasi/keluhan jika curhat pribadinya dapat dibaca oleh guru mana pun yang sedang piket.
* **Kesimpulan:** Dari sisi kerahasiaan, **Guru Piket TIDAK BOLEH membaca kotak aspirasi**.

#### B. Sudut Pandang Wewenang Institusional Tanggapan Resmi
* Pada modul Kotak Aspirasi, staf sekolah yang membuka pesan dapat menuliskan **"Tanggapan Resmi Sekolah"** (`addOfficialResponse`) dan mengubah status aspirasi menjadi `DIPROSES` atau `SELESAI`.
* **Ketiadaan Wewenang:** Guru Piket bertugas secara insidental harian, sehingga **tidak memiliki wewenang institusional** untuk membuat keputusan atau memberikan janji perbaikan atas nama sekolah (misalnya: menjanjikan penggantian fasilitas sekolah atau memutuskan investigasi kasus bullying).
* Tanggapan resmi sekolah adalah domain wewenang **Pimpinan Sekolah / Admin Kesiswaan** dan **Guru BK**.

#### C. Sudut Pandang Relevansi Tugas Harian
* Tidak ada kategori aspirasi siswa yang ditujukan kepada "Guru Piket". Siswa tidak mengirimkan pesan ke sistem aspirasi untuk meminta izin terlambat di gerbang; urusan gerbang diselesaikan langsung secara fisik di tempat.
* Memberikan menu aspirasi kepada Guru Piket hanya akan menambah beban antarmuka (*cognitive overload*) dengan data yang tidak relevan bagi tugas jaga mereka.

---

## 4. Matriks Keputusan Hak Akses Menu Kotak Aspirasi

| Peran Pengguna | Akses Kotak Aspirasi | Alasan & Bentuk Keterlibatan |
| :--- | :---: | :--- |
| **Administrator (`ADMIN`)** | **Full Akses** | Moderasi pesan, kelola kategori, tanggapan resmi kebijakan/sarana prasarana sekolah. |
| **Guru BK (`GURU_BK`)** | **Akses Penuh Konseling** | Membaca & menanggapi aspirasi kategori pribadi, kesehatan mental, dan aduan perundungan. |
| **Wali Kelas (`WALI_KELAS`)** | **Tidak Ada Akses** *(Ditiadakan)* | Fokus pada data rombel dan presensi kelas binaan (sudah disepakati pada tahap sebelumnya). |
| **Guru Pengajar (`GURU`)** | **Tidak Ada Akses** *(Ditiadakan)* | Fokus pada tugas pengajaran di kelas. |
| **Guru Piket (`GURU_PIKET`)** | **TIDAK ADA AKSES** *(Disembunyikan)* | **Bukan tupoksi piket**, melindungi privasi aduan siswa, dan mencegah tanggapan resmi yang tidak terkoordinasi. |
| **Siswa (`SISWA`)** | **Input Mandiri & Baca Balasan** | Mengirimkan masukan dan melihat status tindak lanjut aspirasi miliknya sendiri. |

---

## 5. Rencana Arsitektur Menu & Dashboard Guru Piket (Hasil Integrasi)

Dengan ditetapkannya keputusan:
1. **Kedisiplinan & BK:** Menggunakan **Opsi 1 (Pos Piket Kedisiplinan Terbatas)**.
2. **Kotak Aspirasi:** **Disembunyikan sama sekali dari Guru Piket**.

Berikut susunan antarmuka yang bersih, aman, dan tepat guna untuk peran Guru Piket:

### 5.1. Sidebar Navigasi Guru Piket (`MainLayoutFrame`)
* **NAVIGASI UTAMA:**
  * `DASHBOARD` - Dashboard Ringkasan Pos Piket.
* **DATA INDUK (MASTER) [Read-Only]:**
  * `STUDENT` - Data Siswa *(Read-Only seluruh kelas, untuk mencari NIS/kontak orang tua siswa terlambat)*.
  * `TEACHER` - Data Guru & Staf *(Read-Only kontak rekan guru)*.
  * `CLASS` - Rombel Kelas *(Read-Only susunan rombel & ruang)*.
* **LAYANAN KESISWAAN:**
  * `ATTENDANCE` - Presensi Siswa *(Bisa mencatat presensi seluruh kelas hari ini)*.
  * `DISCIPLINE` - Kedisiplinan & Tata Tertib *(Opsi 1: Bebas catat pelanggaran seluruh kelas, lihat daftar hari ini, katalog aturan; tombol sanksi berat & surat SP disembunyikan; tab BK terkunci)*.
  * `REPORT` - Pusat Laporan *(Cetak rekap absensi harian/harian gerbang)*.
  * *`FEEDBACK` (Kotak Aspirasi) disembunyikan sepenuhnya dari sidebar Guru Piket.*

### 5.2. Dashboard Pos Piket (`DashboardPanel` - Tampilan Khusus Guru Piket)
Dashboard Guru Piket akan disesuaikan secara khusus untuk menunjang aktivitas piket harian:
* **Hero Card:** *"Halo, [Nama Guru] • Bertugas Sebagai Guru Piket Harian • SMK Tanjung Priok 2"*.
* **4 Stat Cards Utama (Metrik Real-time Hari Ini):**
  1. **Kehadiran Sekolah Hari Ini:** Persentase siswa hadir sekolah saat ini.
  2. **Siswa Terlambat Hari Ini:** Jumlah siswa terjaring terlambat pada hari ini.
  3. **Insiden Tata Tertib Hari Ini:** Jumlah pelanggaran yang dicatat piket hari ini.
  4. **Status Tugas Piket:** Indikator shift aktif.
* **4 Tombol Pintasan Cepat Pos Piket:**
  1. `+ Isi Presensi Siswa` $\rightarrow$ membuka lembar presensi hari ini.
  2. `+ Catat Pelanggaran Siswa` $\rightarrow$ membuka dialog pencatatan insiden gerbang (bisa pilih siswa kelas mana saja).
  3. `Buku Tata Tertib & Bobot Poin` $\rightarrow$ membuka katalog aturan tata tertib sebagai rujukan poin.
  4. `Cetak Rekap Presensi Hari Ini` $\rightarrow$ membuka laporan harian.

---

## 6. Rekomendasi Tim Pengembang & Konfirmasi Keputusan

> [!IMPORTANT]
> **Rekomendasi Mutlak:** Menu **Kotak Aspirasi** sebaiknya **TIDAK DIBERIKAN** kepada Guru Piket, dan disembunyikan dari sidebar maupun dashboard-nya.
> 
> Manfaat dari keputusan ini:
> 1. **Privasi Siswa Terjamin:** Aduan sensitif dan masalah pribadi siswa tetap rahasia antara Siswa, Guru BK, dan Admin.
> 2. **SOP Sekolah Tertib:** Tanggapan resmi sekolah tidak dibuat sembarangan oleh guru piket harian.
> 3. **Aplikasi Fokus & Efisien:** Antarmuka Guru Piket hanya menampilkan alat kerja yang benar-benar mereka butuhkan (Presensi Gerbang, Catat Pelanggaran Lintas Kelas, dan Buku Aturan).

---

## 7. Status SDLC Saat Ini

* **Tahap Saat Ini:** Implementasi Hak Akses & Dashboard Pos Piket Selesai (Completed).
* **Hasil Verifikasi Teknis:**
  * **Menu Kotak Aspirasi (`FeedbackPanel`):**
    * Disembunyikan dari sidebar navigasi untuk peran `GURU_PIKET`, `WALI_KELAS`, dan `GURU`. Hanya ditampilkan untuk `ADMIN` dan `GURU_BK`.
    * Logika navigasi (`navigateTo`) dan service backend (`ensureStaffAccess`) memblokir akses jika pengguna bukan `ADMIN` atau `GURU_BK`.
  * **Kedisiplinan & Tata Tertib (`DisciplinePanel` - Opsi 1 Pos Piket Terbatas):**
    * Guru Piket memiliki hak akses mencatat pelanggaran (`+ Catat Pelanggaran`) untuk siswa lintas seluruh rombel kelas (X, XI, XII).
    * Tombol *"Tindak Lanjut / Sanksi"* dan *"Cetak Surat SP / Panggilan"* disembunyikan dari toolbar Tab 1 dan Tab 2 untuk Guru Piket.
    * Tab Bimbingan Konseling (BK) terkunci privat dan tab Master Aturan berstatus *Read-Only*.
  * **Dashboard Pos Piket (`DashboardPanel` & `DashboardService`):**
    * Menampilkan Hero Card Pos Piket dan 4 Stat Cards real-time hari ini: *Kehadiran Hari Ini*, *Terlambat Masuk*, *Catatan Pelanggaran Hari Ini*, dan *Status Tugas Piket (Shift Aktif)*.
    * Disediakan 4 tombol pintasan operasional pos gerbang dan tabel rekap kejadian pelanggaran hari ini yang responsif.
  * **Verifikasi Otomatis:**
    * Ditambahkan unit test baru `testPiketDashboardData()` pada [`DashboardServiceTest.java`](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/DashboardServiceTest.java).
    * Seluruh test suite berhasil: **33/33 unit tests lulus (`BUILD SUCCESS`)**.
    * Re-packaging shaded JAR executable: `target/kesiswaan-app-1.0.0.jar` siap diuji.
* **Tindakan Berikutnya:** Menunggu ulasan dan persetujuan pengguna untuk persiapan pengujian menyeluruh bersama tim.
