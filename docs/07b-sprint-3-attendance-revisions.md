# Dokumen Spesifikasi Revisi Sprint 3: Penyempurnaan Modul Presensi & Peran Guru Piket

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Spesifikasi Revisi & Penyempurnaan Alur Kerja) |
| **Modul Terkait** | **Sprint 3: Presensi Harian Siswa & Rekapitulasi** |
| **Dokumen Acuan** | `01-requirements-v1.1.md`, `07-sprint-3-attendance-spec.md`, Masukan Pengguna (2026-10-14) |
| **Status Dokumen** | **Menunggu Persetujuan Pengguna untuk Memulai Implementasi Kode** |

---

## 1. Latar Belakang & Masukan Pengguna (User Feedback)

Setelah pengujian langsung modul Presensi Harian pada Sprint 3, pengguna memberikan 4 poin masukan esensial untuk menyelaraskan alur kerja sistem dengan operasional harian di SMK Tanjung Priok 2:

1. **Status Bawaan "Belum Input" (Bukan Otomatis Hadir)**:
   * *Sebelumnya*: Lembar presensi baru otomatis menandai semua siswa sebagai "Hadir".
   * *Kebutuhan Baru*: Status default untuk lembar yang belum dicatat adalah **"Belum Input"**. Kehadiran siswa harus diverifikasi secara aktif oleh petugas piket dengan mengubah status menjadi "Hadir" (atau menggunakan tombol pintasan *"Setel Semua Hadir"* jika seluruh kelas terkonfirmasi hadir).
2. **Penambahan Peran Khusus Baru: `GURU_PIKET` ("Guru Piket")**:
   * Petugas yang bertanggung jawab mengontrol presensi harian seluruh rombel kelas di sekolah adalah Guru Piket.
   * Sistem perlu menambahkan peran resmi `GURU_PIKET` pada daftar peran pengguna (*User Role*) dengan wewenang mengisi presensi harian untuk seluruh kelas.
3. **Pemuatan Otomatis (*Auto-Load*) saat Memilih Kelas**:
   * *Sebelumnya*: Pengguna harus memilih kelas lalu menekan tombol "Tampilkan".
   * *Kebutuhan Baru*: Begitu pengguna memilih/mengklik nama kelas pada dropdown, data lembar presensi kelas tersebut **langsung termuat secara otomatis seketika** (*instant response*), tanpa perlu menekan tombol "Tampilkan".
4. **Komponen Kalender Visual (*Visual Calendar Date Picker*)**:
   * *Sebelumnya*: Pemilihan tanggal menggunakan `JSpinner` angka (dd/MM/yyyy) yang harus diketik atau diklik panahnya secara manual.
   * *Kebutuhan Baru*: Pemilihan tanggal (khususnya untuk pengisian tanggal mundur / *backdate*) menggunakan komponen kalender visual yang memunculkan pop-up kalender bulanan interaktif. Pengguna cukup mengklik tanggal pada kalender tanpa mengetik hari, bulan, dan tahun secara manual.

---

## 2. Rincian Desain & Arsitektur Solusi Revisi

### 2.1 Model Data & Skema Basis Data

#### A. Status Kehadiran (`AttendanceStatus.java`)
Menambahkan konstanta baru `BELUM_INPUT`:
```java
public enum AttendanceStatus {
    BELUM_INPUT("Belum Input", "-"),
    HADIR("Hadir", "H"),
    SAKIT("Sakit", "S"),
    IZIN("Izin", "I"),
    ALPA("Alpa", "A");
    ...
}
```
* **Warna Badge UI**: Abu-abu netral (`#6B7280` / `UiTheme.SURFACE_CONTAINER_HIGHEST`).
* **Karakteristik Penyimpanan**:
  * Ketika tanggal dan kelas belum pernah disimpan, baris siswa diinisialisasi dengan status `BELUM_INPUT`.
  * Saat menyimpan ke tabel fisik `attendances`, kolom `status` pada database hanya mencatat siswa yang telah memiliki status definitif (`HADIR`, `SAKIT`, `IZIN`, `ALPA`).
  * Jika pengguna mencoba menekan tombol "Simpan Presensi Kelas" sementara masih ada siswa dengan status `BELUM_INPUT`, sistem akan menampilkan dialog peringatan:
    > *"Masih terdapat [X] siswa berstatus 'Belum Input'. Silakan tentukan status kehadiran seluruh siswa (atau klik tombol 'Setel Semua Hadir') sebelum menyimpan."*

#### B. Peran Pengguna Baru (`Role.java` & Migrasi Skema)
Menambahkan konstanta peran `GURU_PIKET`:
```java
public enum Role {
    ADMIN("Administrator"),
    GURU("Guru Pengajar"),
    GURU_PIKET("Guru Piket"),
    WALI_KELAS("Wali Kelas"),
    GURU_BK("Guru BK"),
    SISWA("Siswa");
    ...
}
```
* **Migrasi Basis Data (`DatabaseConfig.java`)**:
  * Mengecek tabel `users` pada SQLite. Jika constraint `role CHECK` pada database belum menyertakan `'GURU_PIKET'`, skrip migrasi otomatis akan memperbarui tabel pengguna secara aman tanpa menghilangkan data yang sudah ada.
* **Integrasi UI**:
  * `UserFormDialog.java`: Pilihan peran "Guru Piket" otomatis tersedia saat Admin membuat atau mengedit akun.
  * `MainLayoutFrame.java`: Menambahkan lencana peran (*Role Badge*) khusus Guru Piket dengan warna aksen Teal (`#0D9488` / `#14B8A6`).

---

### 2.2 Lapisan Akses Data & Logika Bisnis (DAO & Service)

#### A. `AttendanceDao.java`
* Pada metode `getSheet(classId, academicYearId, date)`:
  * Siswa yang belum memiliki rekaman di tabel `attendances` pada tanggal tersebut secara eksplisit diberi `status = AttendanceStatus.BELUM_INPUT` (bukan lagi `HADIR`).

#### B. `AttendanceService.java`
* Penyesuaian hak akses (`validateEditAccess` & `getAccessibleClasses`):
  * Pengguna dengan peran `GURU_PIKET` memiliki hak akses setara admin untuk mengisi presensi harian pada **seluruh rombel kelas** aktif di sekolah untuk tanggal hari ini.
* Validasi Kelengkapan Lembar Presensi:
  * Memastikan seluruh siswa telah diverifikasi kehadirannya sebelum transaksi batch disimpan.

---

### 2.3 Komponen Antarmuka Pengguna (UI)

#### A. Komponen Kalender Visual Modern (`DatePickerField.java`)
Dibuat sebagai komponen Swing reusable mandiri di paket `id.sch.smktanjungpriok2.kesiswaan.ui.component`:
1. **Field Penampil**:
   * Menampilkan tanggal aktif dalam format bahasa Indonesia lengkap (misal: `"Rabu, 14 Oktober 2026"`).
   * Dilengkapi ikon kalender di sebelah kanan dengan sudut membulat (*rounded corners*) dan efek fokus sesuai tema FlatLaf.
2. **Pop-up Kalender Interaktif (`JPopupMenu`)**:
   * **Header Navigasi**:
     * Tombol panah navigasi cepat bulan sebelumnya (`<`) dan bulan berikutnya (`>`).
     * Label Bulan dan Tahun aktif (misal: `"Oktober 2026"`).
   * **Header Nama Hari**: `Min`, `Sen`, `Sel`, `Rab`, `Kam`, `Jum`, `Sab`.
   * **Grid Tanggal Bulanan (7 kolom x 6 baris)**:
     * Tanggal di luar bulan aktif diredupkan (*muted*).
     * Tanggal hari ini ditandai dengan lingkaran/border penanda khusus.
     * Tanggal yang sedang terpilih diwarnai dengan aksen utama (`UiTheme.PRIMARY`).
     * Efek sorot (*hover effect*) saat kursor mouse bergerak di atas tanggal.
     * **Validasi Masa Depan**: Tanggal setelah hari ini dinonaktifkan (berwarna redup dan tidak dapat diklik).
   * **Footer Aksi Cepat**:
     * Tombol `"Hari Ini"` untuk melompat cepat ke tanggal hari ini.
3. **Event Listener Callback**:
   * Begitu pengguna mengklik salah satu tanggal pada kalender, pop-up langsung tertutup dan memicu listener `onDateSelected(LocalDate selectedDate)`.

#### B. Penyempurnaan `AttendancePanel.java`
1. **Auto-Load Kelas**:
   * Dropdown kelas (`cbClass`) ditambahkan `ItemListener`/`ActionListener`.
   * Saat pengguna mengubah pilihan kelas, sistem langsung mengeksekusi `loadSheet()` tanpa perlu klik tombol "Tampilkan".
   * Tombol "Tampilkan" digantikan menjadi tombol **"Muat Ulang" (*Refresh*)** untuk memuat ulang data terbaru jika diperlukan.
2. **Integrasi DatePickerField**:
   * Menggantikan `JSpinner` lama dengan `DatePickerField`.
   * Saat tanggal diubah via kalender pop-up, lembar kelas langsung dimuat otomatis sesuai tanggal terpilih.
3. **Editor & Renderer Tabel**:
   * Opsi dropdown kolom status di tabel mencakup: `Belum Input`, `Hadir`, `Sakit`, `Izin`, `Alpa`.
   * Siswa yang belum diverifikasi memiliki badge netral bertuliskan *"Belum Input"*.
   * Tombol *"Setel Semua Hadir"* langsung mengubah semua baris menjadi *"Hadir"*, menghemat waktu petugas piket jika seluruh siswa di kelas hadir.

---

## 3. Rencana Pengujian Otomatis & Verifikasi

1. **Pengujian Unit Peran Baru**:
   * Memastikan pembuatan user dengan peran `Role.GURU_PIKET` tersimpan di database dan dapat login tanpa error CHECK constraint.
2. **Pengujian Lembar Presensi Default**:
   * Memastikan pemanggilan `attendanceService.getSheet(...)` pada tanggal yang belum tersimpan mengembalikan siswa dengan status `BELUM_INPUT`.
3. **Pengujian Validasi Simpan**:
   * Mencoba menyimpan lembar yang masih memuat `BELUM_INPUT` $\rightarrow$ diverifikasi memicu penolakan/peringatan.
   * Menyetel status menjadi `HADIR` lalu menyimpan $\rightarrow$ berhasil tersimpan dan terakumulasi di rekapitulasi.
4. **Pengujian Interaksi UI**:
   * Memilih kelas di dropdown $\rightarrow$ tabel langsung memuat seketika.
   * Membuka kalender pop-up dan memilih tanggal $\rightarrow$ tanggal terbarui dan lembar memuat otomatis.

---

## 4. Langkah Selanjutnya

Setelah dokumen spesifikasi revisi ini disetujui oleh pengguna:
1. Melakukan pembaruan pada `Role.java`, `AttendanceStatus.java`, `schema.sql`, dan `DatabaseConfig.java`.
2. Membuat komponen visual `DatePickerField.java`.
3. Memperbarui `AttendanceDao.java`, `AttendanceService.java`, dan `AttendancePanel.java`.
4. Menjalankan pengujian otomatis Maven (`mvn test`) dan verifikasi tampilan aplikasi via `mvn exec:java`.
