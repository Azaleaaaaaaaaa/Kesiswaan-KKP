# Dokumen Analisis Teknis: Penyempurnaan Indikator Kehadiran Siswa (Card Presensi Semester Ini)

**Nomor Dokumen:** 15-STUDENT-ATTENDANCE-KPI-CARD-ANALYSIS  
**Tanggal:** 21 Oktober 2026  
**Status:** Selesai Diimplementasikan & Lolos Verifikasi (*Verified & Completed*)  
**Fase SDLC:** Implementasi & Pengujian  

---

## 1. Latar Belakang & Identifikasi Permasalahan (*Problem Statement*)

Pengguna menyampaikan kebutuhan penyempurnaan pada kartu indikator presensi di Dashboard Portal Mandiri Siswa (`Role.SISWA`):
> *"pada dashboard untuk card kehadiran semester ini info jumlah yang muncul hanya untuk hadir dan alfa saja, kurang untuk sakit, coba di betulkan"*

### Kondisi Eksisting di Kode Program
Pada file [`StudentPortalPanel.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/portal/StudentPortalPanel.java) baris 344–346:
```java
AttendanceSummary attSum = attendanceDao.getSummaryByStudent(activeStudent.getId(), ayId);
double pct = attSum.getTotalRecorded() == 0 ? 100.0 : attSum.getAttendancePercentage();
lblKpiAttendance.setText(String.format("%.1f%% (H:%d A:%d)", pct, attSum.getHadir(), attSum.getAlpa()));
```

**Temuan Analisis:**
1. **Data di Backend Sebenarnya Sudah Lengkap**:
   Pada model [`AttendanceSummary.java`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/model/AttendanceSummary.java) dan query DAO [`AttendanceDao.getSummaryByStudent`](file:///G:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/dao/AttendanceDao.java#L320-L350), sistem sudah menghitung secara akurat akumulasi keempat status:
   - `attSum.getHadir()`
   - `attSum.getSakit()`
   - `attSum.getIzin()`
   - `attSum.getAlpa()`
2. **Keterbatasan Format Tampilan**:
   String format saat ini hanya menyertakan `(H:%d A:%d)` sehingga informasi siswa yang tidak masuk karena **Sakit (S)** (yang biasanya telah diverifikasi dengan surat dokter) tidak tampak pada ringkasan dashboard, meskipun tercantum pada tabel riwayat presensi di tab bawah.
3. **Faktor Batasan Lebar Kartu (*Card Width & Layout*)**:
   Kartu KPI berada dalam tata letak `GridLayout(1, 4, 14, 0)` bersama 3 kartu lainnya (Saldo Poin, Status Sanksi, dan Aspirasi). Di layar laptop atau monitor standar, lebar teks kartu terbatas (~150px–180px ruang teks efektif). Jika string terlalu panjang dengan ukuran font besar (15.5f), teks berisiko terpotong (*truncated*) menjadi tanda elipsis (`...`).

---

## 2. Opsi Solusi Desain Tampilan

Berikut adalah 3 opsi perancangan yang dapat dipilih untuk menyempurnakan kartu tersebut:

### Opsi A: Tiga Status Sesuai Permintaan Langsung (Hadir, Sakit, Alpa)
- **Format Teks:** `String.format("%.1f%% (H:%d S:%d A:%d)", pct, attSum.getHadir(), attSum.getSakit(), attSum.getAlpa())`
- **Contoh Tampilan:** `95.0% (H:19 S:1 A:0)`
- **Penyesuaian Font:** Ukuran font `lblKpiAttendance` disesuaikan dari `15.5f` ke `13f` (bold) agar teks muat dengan nyaman di semua resolusi layar tanpa terpotong.
- **Kelebihan:** Langsung memenuhi permintaan pengguna dengan ringkas dan hemat ruang horizontal.

---

### Opsi B: Empat Status Lengkap Standar Presensi Sekolah (Hadir, Sakit, Izin, Alpa) *(Direkomendasikan)*
- **Format Teks:** `String.format("%.1f%% (H:%d S:%d I:%d A:%d)", pct, attSum.getHadir(), attSum.getSakit(), attSum.getIzin(), attSum.getAlpa())`
- **Contoh Tampilan:** `95.0% (H:19 S:1 I:0 A:0)`
- **Penyesuaian Font & Tooltip:**
  - Ukuran font `lblKpiAttendance` disesuaikan ke `12.5f` (bold).
  - Menambahkan *hover tooltip* interaktif pada kartu:  
    `"Kehadiran Semester Ini: Hadir %d hari, Sakit %d hari, Izin %d hari, Alpa %d hari"`
- **Kelebihan:** Standar baku buku induk/rapor SMK mencakup 4 status resmi (H/S/I/A). Siswa dapat melihat rekapitulasi izin resmi maupun sakit sekaligus.

---

### Opsi C: Tata Letak Dua Baris Modern (Persentase Besar + Subteks Rincian)
- **Desain:**
  - Baris 1: Judul *"Kehadiran Semester Ini"*
  - Baris 2: Nilai persentase besar yang menonjol: `95.0%` (font `16f` bold warna `UiTheme.SUCCESS`)
  - Baris 3: Subteks rincian elegan di bawahnya: `H: 19  •  S: 1  •  A: 0` (atau `H: 19 • S: 1 • I: 0 • A: 0`) dengan warna teks abu-abu sekunder (font `11f`).
- **Kelebihan:** Tampilan visual paling modern, mudah dibaca sekilas (*high scannability*), dan tidak ada risiko teks panjang terpotong.

---

## 3. Rencana Modifikasi File

Perubahan hanya memerlukan penyesuaian pada lapisan antarmuka pengguna:
- **File:** `src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/portal/StudentPortalPanel.java`
  - Memperbarui method `refreshData()` pada baris pemformatan `lblKpiAttendance`.
  - Menyesuaikan ukuran font atau tata letak teks pada kartu KPI kehadiran sesuai opsi yang disetujui.

---

## 4. Opsi Terpilih & Rencana Implementasi

Berdasarkan konfirmasi pengguna, opsi yang dipilih untuk diimplementasikan adalah:
**Opsi B: Format lengkap 4 status H/S/I/A dilengkapi tooltip rincian.**

- **Format Teks:**
  ```java
  lblKpiAttendance.setText(String.format("%.1f%% (H:%d S:%d I:%d A:%d)",
          pct, attSum.getHadir(), attSum.getSakit(), attSum.getIzin(), attSum.getAlpa()));
  lblKpiAttendance.setFont(UiTheme.font(Font.BOLD, 12.5f));
  lblKpiAttendance.setToolTipText(String.format(
          "Kehadiran Semester Ini: Hadir %d hari, Sakit %d hari, Izin %d hari, Alpa %d hari (Total %d hari)",
          attSum.getHadir(), attSum.getSakit(), attSum.getIzin(), attSum.getAlpa(), attSum.getTotalRecorded()));
  ```
- **Jika profil siswa belum terhubung (`activeStudent == null`):**
  ```java
  lblKpiAttendance.setText("-");
  lblKpiAttendance.setToolTipText(null);
  ```

---

## 5. Status Persetujuan & Pelaksanaan

- **Pilihan Opsi:** Opsi B (Format lengkap 4 status H/S/I/A + Tooltip).
- **Persetujuan Pengguna:** Diberikan pada 21 Oktober 2026 (*"lanjut"*).
- **Status Eksekusi:** Selesai Diimplementasikan & Lolos Seluruh Pengujian Unit.

---

## 6. Hasil Pengujian & Verifikasi

1. **Uji Nyata Akun Siswa Aktif (Hanifa Aulia Makaila - User ID: 46)**:
   - Data presensi di DB: Hadir: 1 hari, Sakit: 1 hari, Izin: 0 hari, Alpa: 1 hari (Total 3 hari).
   - Tampilan teks kartu KPI: **`33,3% (H:1 S:1 I:0 A:1)`**.
   - Ukuran font: `12.5f` bold proporsional dan tidak terpotong pada grid kartu 4 kolom.
   - Tooltip kartu: *"Kehadiran Semester Ini: Hadir 1 hari, Sakit 1 hari, Izin 0 hari, Alpa 1 hari (Total 3 hari)"*.
2. **Uji Nyata Akun Siswa Tak Terhubung (Badar - User ID: 34)**:
   - Teks kartu: **`-`**.
   - Tooltip: `null`.
   - Tidak terjadi error (*safe fallback*).
3. **Pengujian Regresi Otomatis (Maven Test Suite)**:
   - **38 pengujian unit (unit tests)** dijalankan via Maven JUnit 5.
   - **Hasil: 38 PASS, 0 FAILURES, 0 ERRORS (100% Lolos)**.
   - Artefak executable shaded JAR diperbarui: `target/kesiswaan-app-1.0.0.jar`.

