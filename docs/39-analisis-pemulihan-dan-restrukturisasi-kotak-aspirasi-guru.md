# Analisis Kebutuhan & Perancangan Restrukturisasi Kotak Aspirasi untuk Guru Pengajar, Guru Piket, dan Wali Kelas

## 1. Konteks & Latar Belakang Masalah

Pada modul **Kotak Aspirasi Siswa (`FeedbackPanel.java`)**, sebelumnya terdapat pembatasan akses navigasi di bilah sisi (*sidebar*) yang hanya mengizinkan `Role.ADMIN`, `Role.GURU_BK`, dan `Role.KEPALA_SEKOLAH`.

Berdasarkan evaluasi dan masukan tim sekolah:
1. **Pemulihan Menu untuk Wali Kelas:**
   - Wali Kelas harus memiliki kembali akses ke menu Kotak Aspirasi.
   - Wali Kelas memiliki peran ganda:
     - **Sebagai Penanggung Jawab (*Person In Charge*):** Membaca dan menanggapi aspirasi/keluhan yang dikirimkan oleh siswa dari rombel binaannya.
     - **Sebagai Pendidik:** Dapat membuat dan mengirimkan aspirasi/masukan kedinasan kepada pihak sekolah.
2. **Kebutuhan Kotak Aspirasi bagi Guru Pengajar & Guru Piket:**
   - Guru Pengajar dan Guru Piket selama ini tidak memiliki saluran resmi di aplikasi untuk menyampaikan aspirasi, usulan perbaikan sarana belajar, operasional piket, kurikulum, maupun ketertiban sekolah kepada manajemen sekolah.
   - Oleh karena itu, menu Kotak Aspirasi perlu dibuka untuk Guru Pengajar dan Guru Piket, namun **peran mereka adalah sebagai pengirim aspirasi internal**.
3. **Batasan Hak Akses Ketat demi Privasi & Wewenang:**
   - Guru Pengajar dan Guru Piket **TIDAK memiliki wewenang** untuk membuka, membaca, menanggapi, atau menyelesaikan aspirasi yang dibuat oleh siswa maupun guru lain.
   - Daftar aspirasi yang muncul pada akun Guru Pengajar dan Guru Piket **hanya aspirasi yang dibuat oleh dirinya sendiri** (*isolated personal inbox*).
   - Daftar lengkap aspirasi sekolah hanya dapat diakses oleh **Administrator TU**, **Kepala Sekolah**, serta **Role Penanggung Jawab** yang relevan (Guru BK untuk bimbingan konseling, Wali Kelas untuk aduan kelas binaannya).

---

## 2. Matriks Hak Akses & Wewenang Kotak Aspirasi (Baru)

| Peran (*Role*) | Akses Menu Sidebar | Visibilitas Daftar Aspirasi (*Table View*) | Hak Membuat Aspirasi | Hak Membalas / Menanggapi | Hak Menyelesaikan / Moderasi |
|---|:---:|---|:---:|:---:|:---:|
| **Administrator (`ADMIN`)** |  Aktif | **Seluruh Aspirasi Sekolah** (Siswa & Guru/Staf) |  Bisa |  Bisa (Balasan Resmi Sekolah) |  Bisa (Tandai Selesai & Moderasi) |
| **Kepala Sekolah (`KEPALA_SEKOLAH`)** |  Aktif | **Seluruh Aspirasi Sekolah** (Supervisi Eksekutif) |  Bisa |  Bisa (Disposisi / Arahan Pimpinan) |  Read-Only Supervisi |
| **Guru BK (`GURU_BK`)** |  Aktif | Aspirasi Siswa kategori BK (`GURU_BK`) + Aspirasi Pribadinya |  Bisa (Form Guru) |  Bisa (Khusus Aspirasi Konseling/BK) |  Bisa (Selesaikan Kasus BK) |
| **Wali Kelas (`WALI_KELAS`)** |  Aktif | Aspirasi Siswa kategori Wali Kelas rombel binaannya + Aspirasi Pribadinya |  Bisa (Form Guru) |  Bisa (Khusus Siswa Rombel Binaannya) |  Bisa (Selesaikan Masalah Rombel) |
| **Guru Pengajar (`GURU`)** |  Aktif | **Hanya Aspirasi Milik Sendiri** (`sender_user_id = my_id`) |  Bisa (Form Guru) |  **Tidak Boleh** (Read-Only Detail) |  **Tidak Boleh** |
| **Guru Piket (`GURU_PIKET`)** |  Aktif | **Hanya Aspirasi Milik Sendiri** (`sender_user_id = my_id`) |  Bisa (Form Guru Piket) |  **Tidak Boleh** (Read-Only Detail) |  **Tidak Boleh** |
| **Siswa (`SISWA`)** |  (Via Portal) | Hanya Aspirasi Milik Sendiri (Via Portal Siswa) |  Bisa (Form Siswa) |  **Tidak Boleh** |  **Tidak Boleh** |

---

## 3. Analisis & Penyesuaian Skema Basis Data

Saat ini, tabel `feedbacks` memiliki batasan:
- `student_id INTEGER NOT NULL`: Memaksa setiap aspirasi harus memiliki ID siswa.
- Belum memiliki pencatatan `sender_user_id` dan `sender_role`.

### 3.1. Rencana Migrasi Tabel `feedbacks`
Struktur tabel `feedbacks` diperbarui agar mendukung pengirim dari kalangan guru maupun siswa:
```sql
CREATE TABLE IF NOT EXISTS feedbacks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER,                     -- NULL jika pengirim adalah Guru / Staf
    sender_user_id INTEGER NOT NULL,        -- Akun pengguna pengirim (User ID)
    sender_role TEXT NOT NULL DEFAULT 'SISWA', -- Peran saat mengirim (SISWA, GURU, GURU_PIKET, WALI_KELAS)
    category_id INTEGER NOT NULL,           -- Kategori aspirasi
    subject TEXT NOT NULL,
    content TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'DIBACA', 'DIPROSES', 'SELESAI')),
    is_hidden INTEGER NOT NULL DEFAULT 0 CHECK (is_hidden IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES feedback_categories(id) ON DELETE RESTRICT
);
```

### 3.2. Penambahan Kategori Aspirasi Guru/Staf
Pada tabel `feedback_categories`, ditambahkan kategori aspirasi internal pendidik dengan target penanganan Administrator / Kepala Sekolah:
1. `Fasilitas & Sarana Prasarana Sekolah` (Target: `ADMIN`)
2. `Kurikulum & Proses Pembelajaran` (Target: `ADMIN`)
3. `Tata Tertib, Ketertiban Gerbang & Piket` (Target: `ADMIN`)
4. `Usulan Kesejahteraan & Tata Kelola Guru` (Target: `ADMIN`)

---

## 4. Perancangan Antarmuka Pengguna (UI/UX)

### 4.1. Navigasi Sidebar (`MainLayoutFrame.java`)
Semua peran pendidik (`ADMIN`, `KEPALA_SEKOLAH`, `GURU_BK`, `WALI_KELAS`, `GURU`, `GURU_PIKET`) diberikan tombol navigasi:
- `createNavButton("FEEDBACK", "Kotak Aspirasi", "support_agent")`

### 4.2. Penyesuaian `FeedbackPanel.java` Berdasarkan Peran
1. **Untuk Guru Pengajar (`GURU`) & Guru Piket (`GURU_PIKET`):**
   - **Judul Header:** *"Kotak Aspirasi Guru & Staf"*.
   - **Subjudul:** *"Sampaikan usulan sarana pembelajaran, masukan operasional piket, dan aspirasi kedinasan kepada pihak sekolah."*
   - **Tabel:** Hanya menampilkan kolom: `No`, `Tanggal Pengajuan`, `Kategori`, `Subjek Aspirasi`, `Status Penanganan`, `Tanggapan Sekolah`.
   - **Tombol Aksi:**
     - `+ Buat Aspirasi Guru` (Tombol Utama Biru).
     - `Buka Detail & Baca Tanggapan` (Melihat isi pesan dan jawaban resmi sekolah).
   - **Disembunyikan:** Tombol *Tandai Selesai*, tombol *Moderasi*, dan tombol *Kategori Aspirasi*.

2. **Untuk Wali Kelas (`WALI_KELAS`):**
   - Menampilkan tab / toggle atau daftar terpadu:
     - **Aspirasi Masuk Siswa Kelas Binaan:** Aspirasi dari siswa di rombel binaannya yang ditujukan kepada Wali Kelas. Tombol *Buka & Tanggapi* dan *Tandai Selesai* aktif.
     - **Aspirasi Pribadi Wali Kelas:** Aspirasi yang dibuat sendiri oleh Wali Kelas.
   - Tombol `+ Buat Aspirasi Guru` tersedia untuk mengirimkan aspirasi internal ke sekolah.

3. **Untuk Administrator & Kepala Sekolah:**
   - Menampilkan seluruh aspirasi sekolah dengan indikator pengirim (Badge: `Siswa`, `Guru Mapel`, `Guru Piket`, `Wali Kelas`).
   - Admin memiliki wewenang penuh moderasi, pengelolaan kategori, dan pemberian tanggapan.
   - Kepala Sekolah memiliki akses supervisi dan pemberian arahan pimpinan.

### 4.3. Dialog Formulir Aspirasi Guru (`TeacherFeedbackSubmissionDialog.java`)
Formulir khusus yang dirancang sesuai konteks guru:
- **Pengirim (Read-Only):** Nama lengkap guru, NIP, dan Peran Aktif (`Guru Pengajar`, `Guru Piket`, atau `Wali Kelas`).
- **Kategori Masukan:** Pilihan kategori aspirasi fasilitas/kurikulum/sarpras.
- **Judul / Subjek:** Input ringkas usulan masukan.
- **Uraian Pesan / Aspirasi:** Text area multi-baris untuk penjelasan detail.
- **Validasi:** Subjek dan isi tidak boleh kosong.

### 4.4. Dialog Detail Aspirasi (`FeedbackDetailDialog.java`)
- Jika dibuka oleh pembuat aspirasi (Guru Pengajar / Guru Piket):
  - Area pesan guru dan riwayat tanggapan resmi dari pihak sekolah ditampilkan secara jelas.
  - Form input penulisan balasan dinonaktifkan / disembunyikan (*Read-Only Mode*).
- Jika dibuka oleh Admin, Kepala Sekolah, Guru BK, atau Wali Kelas penanggung jawab:
### 4.5. Analisis Tampilan untuk Wali Kelas & Guru BK: Menyatu vs Tab Terpisah

Untuk menjawab pertanyaan operasional: *"Apakah list aspirasi siswa dan aspirasi pribadi guru sebaiknya menyatu atau dipisah?"*

| Karakteristik | Opsi A: Tab Terpisah (Dual-Tab / Rekomendasi Utama) | Opsi B: Tabel Menyatu dengan Filter / Badge |
|---|---|---|
| **Struktur UI** | **Tab 1:** `Kotak Masuk Siswa` (Tugas Penanganan)<br>**Tab 2:** `Aspirasi Saya ke Sekolah` (Usulan Pribadi Guru) | 1 Tabel gabungan dengan kolom **Tipe Asal** (`[Aspirasi Siswa]` vs `[Aspirasi Saya]`) |
| **Beban Kognitif Guru** | **Sangat Rendah / Jelas.** Guru tidak akan bingung membedakan aduan siswa yang wajib dijawab dengan usulan kedinasan yang sedang ia ajukan ke pimpinan. | **Rentan Tertukar.** Guru bisa bingung melihat baris aduan siswa bercampur dengan usulan pribadi. |
| **Perilaku Tombol Aksi** | **Konsisten di Tiap Tab:**<br>- Pada Tab 1: Tombol `Buka & Balas` dan `Tandai Selesai`.<br>- Pada Tab 2: Tombol `Buat Aspirasi` dan `Baca Tanggapan Sekolah`. | **Ambigu:** Tombol di bawah tabel harus berubah dinamis tergantung baris mana yang sedang diklik. |
| **Tampilan Role Lain** | - **Guru Pengajar & Guru Piket:** Hanya melihat Tab Tunggal (*Aspirasi Saya*).<br>- **Admin & Kepala Sekolah:** Tab 1 (*Aspirasi Siswa*) & Tab 2 (*Aspirasi Guru/Staf*). | - **Guru Pengajar & Piket:** Tabel tersaring hanya milik sendiri.<br>- **Admin & Kepsek:** Seluruh data dalam 1 tabel. |

**Rekomendasi Terbaik:** **Opsi A (Sistem Tab Terpisah)**. Pendekatan ini sangat bersih (*clean architecture*), memisahkan wewenang tugas kedinasan (*inbox handling*) dengan hak suara pribadi guru (*outbox submissions*).

---

## 5. Rencana Pengujian (Testing Strategy)

1. **Uji Otentikasi & Otorisasi Service Layer (`FeedbackServiceTest`):**
   - Guru pengajar & piket hanya dapat membaca aspirasi miliknya sendiri. Upaya membaca aspirasi orang lain melempar `SecurityException`.
   - Admin & Kepala Sekolah dapat membaca seluruh aspirasi.
   - Wali kelas hanya dapat membaca aspirasi rombel binaannya dan aspirasi miliknya sendiri.
2. **Uji Pengiriman Aspirasi Guru:**
   - Validasi penyimpanan aspirasi guru tanpa `student_id` (tersimpan dengan `sender_user_id` dan `sender_role`).
3. **Uji UI Sidebar:**
   - Login sebagai `guru`, `guru_piket`, dan `wali_kelas`, memastikan menu *Kotak Aspirasi* muncul di sidebar masing-masing.
4. **Uji UI Detail Dialog:**
   - Guru pengajar hanya dapat membaca balasan tanpa bisa menulis tanggapan balik yang memodifikasi status.
