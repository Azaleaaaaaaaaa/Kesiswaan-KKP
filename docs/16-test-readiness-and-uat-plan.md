# Dokumen Rencana & Kesiapan Pengujian Tim (UAT Plan & Test Readiness)

**Nomor Dokumen:** 16-TEST-READINESS-AND-UAT-PLAN  
**Tanggal:** 21 Oktober 2026  
**Status:** Siap Digunakan Tim (*Ready for Testing Phase*)  
**Fase SDLC:** Pengujian Penerimaan Pengguna (*User Acceptance Testing / UAT*)  

---

## 1. Ringkasan Kesiapan Sistem (*System Readiness Summary*)

Aplikasi Sistem Informasi Manajemen Kesiswaan SMK Tanjung Priok 2 telah mencapai status **Siap Uji (*Test-Ready*)**. Seluruh perbaikan dan isolasi data pada 6 peran pengguna (*roles*) telah diintegrasikan secara menyeluruh.

| Parameter Kesiapan | Status | Keterangan Verifikasi |
|---|---|---|
| **Kompilasi & Build** | **BERHASIL** | `BUILD SUCCESS` tanpa galat kompilasi. |
| **Paket Eksekusi (JAR)** | **SIAP** | Berkas executable *shaded uber-JAR* di [`target/kesiswaan-app-1.0.0.jar`](file:///G:/Kuliahan/KKP/target/kesiswaan-app-1.0.0.jar). |
| **Pengujian Unit Otomatis** | **38/38 PASS (100%)** | Seluruh 38 skenario uji pada JUnit 5 lulus tanpa kegagalan/regresi. |
| **Integritas Basis Data** | **KONSISTEN** | File database SQLite [`database/kesiswaan.db`](file:///G:/Kuliahan/KKP/database/kesiswaan.db) terverifikasi konsisten dengan data relasi siswa, kelas, guru, dan histori pelanggaran. |
| **Aturan Hak Akses (RBAC)** | **LENGKAP** | Batasan menu, isolasi data, dan hak tindak lanjut terpasang pada seluruh 6 role. |

---

## 2. Matriks Akun Uji Coba untuk Tim Penguji (*Test Accounts Matrix*)

Berikut adalah daftar akun siap pakai di database aktif untuk masing-masing dari ke-6 role pengguna:

| No | Peran Pengguna (*Role*) | ID Login / Username | Nama Lengkap Akun | Kata Sandi Bawaan | Fokus Pengujian Role |
|---|---|---|---|---|---|
| 1 | **Administrator** | `admin` | Administrator TU | `admin123` | Hak akses penuh: kelola akun pengguna, reset sandi, master data, dan konfigurasi sistem. |
| 2 | **Guru BK** | `12345678` | Afrita Bachtiar | *(Sesuai input awal / reset via Admin)* | Akses sanksi pembinaan, cetak surat panggilan (SP1/SP2/SP3), dan respon kotak aspirasi siswa. |
| 3 | **Wali Kelas** | `123456789` | DINA PUTRI ANGREANI | *(Sesuai input awal / reset via Admin)* | Pengujian isolasi kelas binaan (Kelas X AKL 1). Tidak boleh melihat pelanggaran siswa di luar kelasnya. |
| 4 | **Guru Piket** | `112233` | Burhan | *(Sesuai input awal / reset via Admin)* | Input pelanggaran gerbang/harian. Tombol sanksi/SP dan menu Kotak Aspirasi tidak ada. |
| 5 | **Guru Pengajar** | `567890` | Rangga | *(Sesuai input awal / reset via Admin)* | Input pelanggaran atas nama sendiri (otomatis terkunci). Hanya melihat pelanggaran yang dilaporkan sendiri. Tombol sanksi/SP tidak ada. |
| 6 | **Siswa (Terdaftar)** | `0109575176` | HANIFA AULIA MAKAILA | *(Sesuai input awal / reset via Admin)* | Portal mandiri siswa: nama akun & profil data pokok cocok, kartu presensi 4 status (H/S/I/A) + tooltip, kirim aspirasi. |
| 7 | **Siswa (Uji Unlinked)** | `1122334455` | Badar | *(Sesuai input awal / reset via Admin)* | Pengujian akun siswa baru yang belum terhubung ke data pokok: nama akun tetap tampil rapi, status netral, aman dari kebocoran data. |

> **Catatan untuk Tim Penguji:**  
> Jika kata sandi akun guru/siswa lupa atau belum diketahui, akun `admin` dapat melakukan **Reset Sandi** kapan saja secara instan melalui menu **Akun Pengguna -> Pilih Akun -> Klik Tombol Reset Sandi**.

---

## 3. Matriks Skenario Uji Tim (*UAT Checklist Matrix*)

### 3.1. Skenario Role Administrator (`ADMIN`)
- [ ] **ADM-01: Login Administrator**: Login menggunakan tab *"Staf / Guru / Admin"* dengan user `admin`.
- [ ] **ADM-02: Manajemen Akun Pengguna**: Buka menu *Akun Pengguna*, lakukan pencarian user, ubah status aktif/nonaktif, dan uji reset sandi user lain.
- [ ] **ADM-03: Kelola Data Master**: Buka menu *Data Siswa*, *Data Guru*, dan *Rombel Kelas*, pastikan tombol Tambah/Ubah/Hapus berfungsi normal.
- [ ] **ADM-04: Pusat Laporan**: Ekspor laporan presensi, laporan kedisiplinan, dan data siswa ke format PDF & Excel.

---

### 3.2. Skenario Role Guru BK (`GURU_BK`)
- [ ] **BK-01: Dashboard Layanan BK**: Verifikasi hero banner konseling, kartu statistik status SP (SP1/SP2/SP3), dan daftar kasus terbaru.
- [ ] **BK-02: Tindak Lanjut Sanksi Disiplin**: Buka menu *Kedisiplinan & BK -> Tab 2*, klik siswa yang memiliki akumulasi poin sanksi, lalu lakukan *"Tindak Lanjut Sanksi"*.
- [ ] **BK-03: Cetak Surat Panggilan Orang Tua**: Pilih siswa berstatus SP1/SP2/SP3, klik *"Cetak Surat Panggilan"*, pastikan berkas PDF resmi ter-generate dengan format kop SMK Tanjung Priok 2.
- [ ] **BK-04: Kotak Aspirasi Masuk**: Buka menu *Kotak Aspirasi*, buka aspirasi siswa berstatus `BARU`, baca pesan siswa, dan berikan tanggapan resmi konseling.

---

### 3.3. Skenario Role Wali Kelas (`WALI_KELAS`)
- [ ] **WK-01: Isolasi Data Kedisiplinan**: Buka menu *Kedisiplinan & BK*, pastikan filter kelas otomatis terkunci pada kelas binaannya (contoh: *X AKL 1*).
- [ ] **WK-02: Batasan Pelanggaran**: Pastikan daftar pelanggaran pada Tab 1 hanya memuat siswa kelas binaannya sendiri. Siswa dari kelas lain tidak boleh muncul.
- [ ] **WK-03: Tindak Lanjut Kelas**: Pada Tab 2, pastikan hanya memproses tindak lanjut sanksi pembinaan untuk siswa kelas binaannya.
- [ ] **WK-04: Presensi Kelas Binaan**: Buka menu *Presensi Siswa*, pastikan lembar presensi kelas binaannya dapat diisi dan disimpan.

---

### 3.4. Skenario Role Guru Piket (`GURU_PIKET`)
- [ ] **PKT-01: Dashboard Ketertiban Gerbang**: Buka dashboard utama, pastikan kartu rekapitulasi kehadiran harian dan siswa terlambat muncul.
- [ ] **PKT-02: Input Pelanggaran Gerbang**: Buka menu *Kedisiplinan & BK*, klik tombol `+ Catat Pelanggaran`, input pelanggaran keterlambatan masuk gerbang pagi untuk siswa sembarang kelas.
- [ ] **PKT-03: Isolasi Riwayat Pelapor**: Pastikan tabel Tab 1 hanya menampilkan pelanggaran yang dilaporkan oleh guru piket tersebut.
- [ ] **PKT-04: Ketiadaan Wewenang Sanksi & SP**: Pastikan tombol *"Tindak Lanjut"* dan *"Cetak Surat Panggilan"* tidak tersedia untuk guru piket.
- [ ] **PKT-05: Penonaktifan Menu Aspirasi**: Pastikan tombol/menu *Kotak Aspirasi* tidak muncul pada navigasi sidebar guru piket.

---

### 3.5. Skenario Role Guru Pengajar (`GURU`)
- [ ] **GUR-01: Input Pelanggaran Personal**: Buka menu *Kedisiplinan & BK*, klik `+ Catat Pelanggaran`. Pastikan dropdown guru pelapor otomatis terkunci atas nama guru yang sedang login dan tidak dapat diganti.
- [ ] **GUR-02: Isolasi Catatan Pribadi**: Pastikan pada Tab 1 hanya memuat daftar pelanggaran yang dilaporkan oleh guru tersebut.
- [ ] **GUR-03: Proteksi Sanksi & Surat Panggilan**: Pastikan guru pengajar tidak dapat memberikan sanksi sanksi formal maupun mencetak surat panggilan ortu (tombol disembunyikan).

---

### 3.6. Skenario Role Siswa (`SISWA`)
- [ ] **SIS-01: Login Tab Siswa**: Login menggunakan tab *"Siswa (NIS)"* dengan username NISN (`0109575176`).
- [ ] **SIS-02: Verifikasi Identitas Dashboard**: Pastikan nama di hero banner dashboard adalah **`HANIFA AULIA MAKAILA (0002)`** (bukan siswa lain!).
- [ ] **SIS-03: Kartu Presensi Semester 4 Status**: Periksa kartu *"Kehadiran Semester Ini"*, pastikan memuat format lengkap `%.1f%% (H:x S:y I:z A:w)` dan muncul hover tooltip saat mouse diarahkan ke kartu.
- [ ] **SIS-04: Riwayat Pribadi Baca-Saja**: Periksa Tab 2 (Riwayat Presensi) dan Tab 3 (Riwayat Pelanggaran & Poin), pastikan seluruh baris data hanya milik siswa yang bersangkutan.
- [ ] **SIS-05: Kirim Aspirasi Mandiri**: Klik tombol `+ Kirim Aspirasi Baru`, pilih kategori aspirasi, ketik subjek dan pesan, lalu kirim. Pastikan aspirasi muncul di Tab 1 status `BARU`.
- [ ] **SIS-06: Uji Akun Unlinked (Badar)**: Login dengan akun `1122334455`, pastikan nama dashboard tampil *"Badar"* dengan status *"Profil Belum Terhubung"*, tanpa terjadi crash atau kebocoran data siswa lain.

---

## 4. Panduan Menjalankan Aplikasi (*Execution Guide*)

Tim penguji dapat menjalankan aplikasi secara mandiri dengan salah satu cara berikut:

### Cara 1: Menjalankan Langsung Berkas Executable JAR (Rekomendasi Tim)
Buka terminal / Command Prompt (CMD) di folder proyek:
```cmd
java -jar target\kesiswaan-app-1.0.0.jar
```
*(Memerlukan Java 17 atau Java 21+ terpasang pada komputer penguji)*.

### Cara 2: Menjalankan dari IDE Apache NetBeans
1. Buka Apache NetBeans.
2. Buka proyek `G:\Kuliahan\KKP`.
3. Klik tombol hijau **Run Project (F6)**.

---

## 5. Format Pencatatan Temuan / Umpan Balik Tim (*Feedback Form*)

Jika tim menemukan kendala atau saran perbaikan saat pengujian, format pelaporan yang disarankan:
1. **Role Akun yang Digunakan**: (misal: *Wali Kelas*)
2. **Menu / Layar**: (misal: *Kedisiplinan Tab 1*)
3. **Langkah Kejadian (*Steps to Reproduce*)**:
   - 1. Klik menu X
   - 2. Pilih baris Y
   - 3. Klik tombol Z
4. **Hasil yang Muncul (*Actual Result*)**: ...
5. **Hasil yang Diharapkan (*Expected Result*)**: ...
