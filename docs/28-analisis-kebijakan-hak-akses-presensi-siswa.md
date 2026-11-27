# Dokumen Analisis Kebijakan & Perancangan Hak Akses Presensi Siswa

**Nomor Dokumen:** 28-ANALISIS-KEBIJAKAN-HAK-AKSES-PRESENSI-SISWA  
**Tanggal:** 26 Oktober 2026  
**Status:** Tahap Konsultasi & Menunggu Keputusan Pengguna (*Consultation & Decision Phase*)  
**Fase SDLC:** Analisis Kebutuhan & Desain Tata Kelola (*Requirements Analysis & Governance Design*)  

---

## 1. Latar Belakang Permasalahan

Berdasarkan umpan balik (*feedback*) tim penguji:
1. **Untuk Role Admin:**  
   Pada menu presensi siswa, Admin tidak memerlukan fitur input absensi harian. Admin difokuskan untuk monitoring, evaluasi, dan rekapitulasi bulanan serta ekspor laporan kesiswaan.
2. **Pertimbangan Hak Akses Input Presensi:**  
   Perlu evaluasi apakah fitur input absensi sebaiknya:
   - Diberikan kepada **Guru Piket, Guru Pengajar, dan Wali Kelas**, ATAU
   - Diberikan kepada **Guru Piket dan Wali Kelas saja**, ATAU
   - Dibuat **Eksklusif hanya untuk Guru Piket**.

---

## 2. Karakteristik Arsitektur Presensi pada Sistem

Pada sistem informasi kesiswaan ini:
- Presensi dicatat secara **Harian per Tanggal dan Rombel Kelas** (`date` + `class_id`), **bukan** presensi per jam pelajaran mata pelajaran (bukan per JP).
- Status kehadiran mencakup: `HADIR`, `SAKIT`, `IZIN`, `ALPA`, dan `DISPENSASI`.
- Data presensi harian terintegrasi langsung dengan:
  - Rekap bulanan & persentase kehadiran ($\ge 80\%$).
  - Deteksi dini peringatan alpa ($\ge 3$ hari alpa) yang memicu tindakan Guru BK / Wali Kelas.
  - Laporan resmi eksekutif kesiswaan (LAP-03) format PDF & Excel.

---

## 3. Analisis Perbandingan Peran (*Role Comparison Matrix*)

Berikut adalah telaah peran dan tanggung jawab operasional di SMK:

| Kriteria Analisis | Guru Piket (`GURU_PIKET`) | Wali Kelas (`WALI_KELAS`) | Guru Pengajar (`GURU`) | Administrator (`ADMIN`) |
|---|---|---|---|---|
| **Fokus Tugas Utama** | Ketertiban gerbang, pencatatan keterlambatan, & presensi umum harian sekolah. | Pembina akademik, moral, & kontak primer orang tua/wali murid di kelasnya. | Proses belajar mengajar (KBM) mata pelajaran di kelas. | Tata Usaha, manajemen akun, arsip data induk, & laporan eksekutif. |
| **Penerimaan Surat Izin / Sakit** | Jarang menerima surat resmi; biasanya hanya menangani siswa terlambat di gerbang. | **Penerima utama** surat dokter / surat izin resmi dari orang tua siswa. | Hanya menerima info saat jam mapelnya berlangsung. | Menerima arsip surat jika dititipkan di kantor TU. |
| **Kebutuhan Input Presensi** | **Sangat Tinggi** (Input kehadiran gerbang pagi & harian seluruh kelas). | **Sangat Perlu** (Input & koreksi data siswa kelas binaannya sendiri). | **Rendah / Tidak Relevan** (Presensi mapel dicatat di jurnal kelas guru). | **Tidak Perlu** (Hanya monitoring & rekapitulasi). |
| **Dampak jika diberi Input** | Ideal untuk sentralisasi pencatatan harian. | Menjamin surat dokter/izin segera terinput ke kelasnya tanpa menunggu pihak lain. | **Rawan konflik data** (guru jam 1 vs guru jam 5 bisa saling menimpa status harian). | Menambah beban kerja TU yang seharusnya dikerjakan tim kesiswaan. |

---

## 4. Opsi Kebijakan Implementasi

### Opsi 1 (Sangat Direkomendasikan): Model Hibrida Kesiswaan SMK
> **Guru Piket (Seluruh Kelas) + Wali Kelas (Khusus Kelas Binaannya)**
- **Guru Piket:**
  - Memiliki akses input lembar presensi untuk **seluruh rombel kelas** pada hari bertugas (Harian).
- **Wali Kelas:**
  - Memiliki akses input & koreksi lembar presensi **khusus rombel kelas binaannya sendiri** (baik hari ini maupun tanggal lampau ketika ada surat dokter yang baru diserahkan orang tua).
- **Guru Pengajar:**
  - **Tidak memiliki akses input presensi harian**. Guru pengajar hanya dapat melihat rekap atau presensi dalam mode baca (*read-only*), karena presensi kesiswaan adalah presensi harian sekolah, bukan presensi mapel.
- **Admin:**
  - Tab "Input Presensi Harian" disembunyikan/ditiadakan. Menu presensi Admin langsung menampilkan **Rekap Bulanan** beserta ekspor laporan.
- **Alasan Rekomendasi:**
  Paling realistis dan sesuai standar operasional SMK di Indonesia. Wali kelas adalah pihak yang paling mengetahui keabsahan surat sakit siswa. Jika hanya piket, wali kelas akan kesulitan mengoreksi alpa siswa yang sebenarnya membawa surat dokter.

---

### Opsi 2: Sentralisasi Penuh (Eksklusif Guru Piket Saja)
> **Hanya Guru Piket yang Dapat Menginput Presensi**
- **Guru Piket:** Satu-satunya peran yang dapat membuka tab input dan menyimpan presensi.
- **Wali Kelas, Guru Pengajar, dan Admin:** Seluruhnya hanya memiliki akses ke tab Rekap Bulanan (*read-only*).
- **Kelebihan:** Kebijakan satu pintu mutlak (*strict single-point of entry*).
- **Kelemahan:** Setiap kali orang tua menyerahkan surat dokter ke Wali Kelas, Wali Kelas harus menitipkan surat tersebut ke Guru Piket untuk diinputkan ke sistem.

---

### Opsi 3: Terbuka untuk Ketiganya (Guru Piket, Wali Kelas, dan Guru Pengajar)
> **Guru Piket (Semua Kelas) + Wali Kelas (Binaan) + Guru Pengajar (Semua Kelas Hari Ini)**
- **Kelemahan:** Guru pengajar berbeda di jam yang berbeda dapat saling menimpa data presensi harian kelas, menimbulkan ketidakkonsistenan data rekapitulasi kesiswaan.

---

## 5. Rencana Perubahan Antarmuka & Layanan (Spesifikasi Teknis)

Jika disetujui (Opsi 1):

1. **Pada `AttendancePanel.java`:**
   - Memeriksa peran `AppSession.getCurrentUser()`.
   - **Jika Role ADMIN:**
     - Tab *"Input Presensi Harian"* tidak dimuat ke dalam `JTabbedPane` (atau tab dinonaktifkan).
     - Admin langsung disajikan tampilan penuh **Rekap Bulanan** (pilihan kelas, bulan, tahun, filter alpa, dan tombol cetak).
   - **Jika Role GURU (Pengajar biasa):**
     - Tab input tidak dimuat atau berada dalam status *read-only*.
   - **Jika Role GURU_PIKET:**
     - Menampilkan Tab Input (seluruh kelas) dan Tab Rekap.
   - **Jika Role WALI_KELAS:**
     - Menampilkan Tab Input (khusus kelas binaannya) dan Tab Rekap (kelas binaannya).

2. **Pada `AttendanceService.java`:**
   - Menyempurnakan metode `canEditSheet(User user, int classId, LocalDate date)`:
     - `ADMIN`: *false* (hanya rekap & reporting).
     - `GURU`: *false* (hanya rekap).
     - `GURU_PIKET`: *true* untuk semua kelas pada tanggal hari ini / penugasan.
     - `WALI_KELAS`: *true* khusus `classId` binaan.

---

## 6. Pertanyaan Keputusan untuk Pengguna

Mohon konfirmasi pilihan kebijakan hak akses yang diinginkan oleh Anda dan tim sebelum implementasi kode dimulai.
