# Dokumen Analisis & Perancangan Teknis: Perbaikan UI Laporan Statistik & Modul Aspirasi

**Nomor Dokumen:** 26-ANALISIS-DAN-PERANCANGAN-PERBAIKAN-UI-LAPORAN-DAN-ASPIRASI  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending Approval for Implementation*)  
**Fase SDLC:** Analisis Kebutuhan & Perancangan Teknis (*Requirements Analysis & Technical Design Phase*)  

---

## 1. Latar Belakang & Masukan Tim Penguji

Berdasarkan hasil pengujian lapangan dan umpan balik (*feedback*) dari tim penguji, ditemukan 3 (tiga) catatan perbaikan pada antarmuka pengguna (UI/UX):

1. **Pusat Laporan (Kartu 4 - Laporan Statistik BK)**:
   - Kolom isian *"Rentang Tanggal"* terpotong secara horizontal pada layar beresolusi standar atau ketika DPI scaling aktif (125%/150%).
2. **Menu Kotak Aspirasi Siswa (Role Admin)**:
   - Pada akun Administrator TU, tombol *"Input Aspirasi Siswa"* masih ditampilkan di toolbar aksi. Administrator seharusnya hanya bertugas mengelola, merespons, dan memoderasi aspirasi yang masuk, bukan menginput aspirasi atas nama siswa.
3. **Dialog Rincian Aspirasi (`FeedbackDetailDialog`)**:
   - Saat pengguna melakukan klik dua kali pada baris aspirasi untuk membuka rincian, tombol *"Ubah Status Saja"* dan tombol *"Tutup"* saling bertabrakan (*overlap* / tumpang tindih) di baris bawah dialog.

---

## 2. Analisis Akar Masalah (*Root Cause Analysis*)

### 2.1. Masalah 1: Kolom Rentang Tanggal Terpotong di Laporan Statistik BK
- **Berkas Terkait:** [ReportPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPanel.java) (baris 216–250).
- **Akar Masalah:**
  - Komponen pemilih tanggal `dpBkStart` dan `dpBkEnd` masing-masing memiliki ukuran preferensi bawaan lebar `210px`.
  - Keduanya digabungkan bersama label pemisah `"s/d"` dalam satu baris `FlowLayout`:
    $$\text{Total Lebar} = 210\text{px} + 6\text{px} + 20\text{px} + 6\text{px} + 210\text{px} \approx 452\text{px}$$
  - Pada tata letak kartu Grid 2x2, kolom isian input hanya dialokasikan 68% dari lebar kartu (sekitar 300–340px pada jendela normal). Akibatnya, komponen `dpBkEnd` (tanggal akhir) meluap dan terpotong di tepi kanan kartu.

### 2.2. Masalah 2: Tombol Input Aspirasi Muncul pada Role Admin
- **Berkas Terkait:** [FeedbackPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java) (baris 190–200).
- **Akar Masalah:**
  - Tombol `btnAddFeedback` ("Input Aspirasi Siswa") ditambahkan langsung ke `actionRow` tanpa pengkondisian peran pengguna:
    ```java
    actionRow.add(btnReply);
    actionRow.add(btnMarkDone);
    actionRow.add(btnAddFeedback); // Muncul untuk semua role termasuk ADMIN
    ```
  - Sesuai spesifikasi tata kelola sistem, aspirasi merupakan hak peserta didik (*student self-service*). Administrator sekolah hanya bertindak sebagai pengelola (*moderator & manager*).

### 2.3. Masalah 3: Tumpang Tindih Tombol Tutup dan Ubah Status di Dialog Rincian
- **Berkas Terkait:** [FeedbackDetailDialog.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackDetailDialog.java) (baris 160–210).
- **Akar Masalah:**
  - Area footer `replyCard` menggunakan `BorderLayout(8, 0)` satu baris:
    - `BorderLayout.WEST`: Panel `leftStatus` (Label + Dropdown Status + Tombol "Ubah Status Saja") $\approx 436\text{px}$.
    - `BorderLayout.EAST`: Panel `rightBtns` (Tombol "Tutup" + Tombol "Kirim Tanggapan Resmi") $\approx 303\text{px}$.
    - Total kebutuhan lebar: $436\text{px} + 303\text{px} = 739\text{px}$.
  - Lebar efektif kontainer dialog di layar standar hanya berkisar 700–740px. Ketika ruang horizontal tidak mencukupi, `BorderLayout` memaksa komponen WEST dan EAST saling bertumpukan di tengah, sehingga tombol *"Ubah Status Saja"* menimpa tombol *"Tutup"*.

---

## 3. Rencana Perbaikan & Perancangan Teknis (*Design Specification*)

### 3.1. Perbaikan Kartu 4 Laporan Statistik BK ([ReportPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/report/ReportPanel.java))
Alih-alih menjejalkan dua kalender dalam satu baris horizontal sempit, form Kartu 4 diubah menjadi 3 (tiga) baris terstruktur:
1. **Baris 0:** `Filter Periode:` $\rightarrow$ Checkbox `chkBkDate` (*"Saring Rentang Tanggal Sesi"*).
2. **Baris 1:** `Tanggal Mulai:` $\rightarrow$ `dpBkStart` (mengisi penuh lebar kolom input, responsif).
3. **Baris 2:** `Tanggal Selesai:` $\rightarrow$ `dpBkEnd` (mengisi penuh lebar kolom input, responsif).

**Keunggulan Desain:**
- Selaras dengan Kartu 3 (Kedisiplinan) yang juga memiliki 3 baris form input, menciptakan harmoni visual 2x2 yang simetris.
- Teks tanggal Indonesia yang panjang (contoh: *"Senin, 25 Okt 2026"*) dapat terbaca utuh tanpa terpotong.
- Bebas dari pemotongan elemen di semua variasi resolusi layar.

---

### 3.2. Penyesuaian Hak Akses Toolbar Aspirasi ([FeedbackPanel.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackPanel.java))
Menambahkan pengkondisian peran pada penambahan tombol `btnAddFeedback`:
```java
// Hanya tampilkan tombol input jika bukan Administrator TU
if (currentUser != null && currentUser.getRole() != Role.ADMIN) {
    actionRow.add(btnAddFeedback);
}
```
**Hasil yang Diharapkan:**
- Untuk **Role ADMIN**, toolbar aksi hanya menampilkan:
  1. *"Buka & Tanggapi Aspirasi"* (Primer)
  2. *"Tandai Selesai"* (Sukses)
  3. *"Sembunyikan / Moderasi"* (Bahaya/Moderasi)
  4. *"Kategori Aspirasi"* (Manajemen Kategori)
- Tidak ada lagi tombol input aspirasi siswa di tampilan Admin.

---

### 3.3. Penataan Ulang Tata Letak Tombol Dialog Rincian ([FeedbackDetailDialog.java](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/ui/feedback/FeedbackDetailDialog.java))
Mengubah area kontrol bawah `replyCard` dari 1 baris yang padat menjadi **2 baris terpisah** yang terorganisir rapi (*2-tier footer action*):

```
┌────────────────────────────────────────────────────────────────────────┐
│ [Area Teks Tanggapan Resmi Sekolah: JTextArea taReply]                 │
├────────────────────────────────────────────────────────────────────────┤
│ Baris 1 (Status Handler):                                              │
│ Status Aspirasi: [ Dropdown Status ▼ ]  [ Ubah Status Saja ]           │
├────────────────────────────────────────────────────────────────────────┤
│ Baris 2 (Dialog Action):                                               │
│                                      [ Tutup ]  [ Kirim Tanggapan ]    │
└────────────────────────────────────────────────────────────────────────┘
```

**Detail Implementasi:**
1. **Wadah Utama Footer (`footerContainer`)**: `JPanel` dengan `GridLayout(2, 1, 0, 10)` atau `BorderLayout`.
2. **Baris Atas (Kontrol Status)**:
   - Panel kiri: Label *"Perbarui Status:"* + Dropdown `cbTargetStatus` + Tombol *"Ubah Status Saja"*.
3. **Baris Bawah (Aksi Dialog)**:
   - Tombol *"Tutup"* diletakkan di sebelah tombol *"Kirim Tanggapan Resmi"* dengan `FlowLayout(FlowLayout.RIGHT, 10, 0)`.
4. **Pencegahan Overlap**: Karena status dan tombol aksi berada pada baris vertikal yang berbeda, tidak ada lagi kemungkinan tumpang tindih elemen (*zero overlap*).

---

## 4. Rencana Verifikasi & Pengujian (*Testing Plan*)

| No | Komponen yang Diuji | Skenario Pengujian | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Pusat Laporan - Kartu 4 | Membuka tab Pusat Laporan, mengaktifkan checkbox filter tanggal. | Form tanggal mulai dan tanggal selesai tampil penuh, rapi, dan tidak ada teks/ikon kalender yang terpotong. |
| 2 | Menu Aspirasi - Role ADMIN | Login sebagai akun `admin`, membuka menu Kotak Aspirasi. | Toolbar aksi tidak memuat tombol "Input Aspirasi Siswa". Tombol aksi moderasi dan respon tetap berfungsi normal. |
| 3 | Dialog Rincian Aspirasi | Klik dua kali pada baris aspirasi untuk membuka `FeedbackDetailDialog`. | Tombol "Ubah Status Saja" berada di baris kontrol status, sedangkan tombol "Tutup" dan "Kirim Tanggapan" berada di baris aksi terpisah tanpa tumpang tindih. |
| 4 | Suite Pengujian Otomatis | Menjalankan `run_test.bat` (Maven Surefire). | Seluruh 43 pengujian otomatis tetap lulus 100%. |
| 5 | Executable Packaging | Menjalankan `run_package.bat`. | Shaded uber-JAR `target/kesiswaan-app-1.0.0.jar` ter-update tanpa regresi. |

---

## 5. Status Tahapan SDLC & Konfirmasi

Dokumen analisis dan perancangan teknis ini telah selesai disusun. Sesuai aturan SDLC bertahap:
- **Belum ada kode aplikasi yang diubah pada tahap ini.**
- Mohon tinjau rencana perancangan di atas. Jika Anda menyatakan **"disetujui, lanjut implementasi"**, pekerjaan akan langsung dilanjutkan ke tahap penulisan kode, pengujian, dan pembaruan berkas JAR.
