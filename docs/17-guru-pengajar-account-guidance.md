# Dokumen Resolusi Operasional: Akun Guru Pengajar & Verifikasi Data Master

**Nomor Dokumen:** 17-GURU-PENGAJAR-ACCOUNT-GUIDANCE  
**Tanggal:** 22 Oktober 2026  
**Status:** Diselesaikan Melalui Ketentuan Operasional (*Resolved by Operational Standard - No Code Change Required*)  
**Fase SDLC:** Pengujian Penerimaan Pengguna (*User Acceptance Testing / UAT*)  

---

## 1. Konteks Temuan Pengujian

Pada sesi pengujian mandiri oleh tim, dilaporkan bahwa saat login menggunakan akun Guru Pengajar, catatan pelanggaran yang baru saja diinput tidak muncul di tabel menu Kedisiplinan & BK.

### Hasil Investigasi
1. Akun yang digunakan saat pengujian adalah akun uji coba *ad-hoc* (`username: 567890`, `nama: Rangga`).
2. Di dalam basis data master sekolah ([`teachers`](file:///G:/Kuliahan/KKP/database/kesiswaan.db)), tidak terdaftar guru dengan nama "Rangga".
3. Karena identitas guru pelapor tidak ditemukan di master data guru, sistem secara alami tidak dapat menautkan catatan pelanggaran tersebut ke ID guru yang sah (`reported_by_teacher_id = NULL`), dan tabel riwayat guru pengajar yang terisolasi menampilkan data kosong.

---

## 2. Ketentuan Operasional Sistem (*Operational Standard*)

Berdasarkan keputusan pengguna:
> *"tidak perlu implementasi, pada prakteknya semua akun akan berdasarkan data pada data guru maupun siswa, jadi akun dummy yang saya gunakan memang seharusnya tidak ada, jadi bug ini bisa diselesaikan dengan menggunakan akun berdasarkan data yang tercantum"*

### Aturan Baku Pembuatan Akun Guru di Aplikasi:
1. **Integritas Data Master**: Setiap akun dengan hak akses Guru (`Role.GURU`, `Role.WALI_KELAS`, `Role.GURU_PIKET`, `Role.GURU_BK`) **wajib didaftarkan berdasarkan profil guru resmi yang tercantum di Data Master Guru & Staf**.
2. **Kesesuaian Nama / ID Login**:
   - Kolom *Nama Pengguna (Tampilan)* pada form pembuatan akun pengguna **wajib diisi persis sama dengan Nama Lengkap Guru di Data Master** (atau menggunakan NIP guru sebagai Username).
   - Dengan kesesuaian ini, sistem secara otomatis mengunci identitas pelapor saat menginput pelanggaran dan menampilkan seluruh riwayat pelaporan guru bersangkutan secara presisi.

---

## 3. Data Guru Pengajar yang Tersedia untuk Pengujian Tim

Agar tim dapat melanjutkan pengujian peran Guru Pengajar (`Role.GURU`) secara valid, berikut adalah data guru pengajar dari master data sekolah yang siap digunakan:

| No | Data Master Guru di Sekolah | NIP Resmi | Rekomendasi Akun Login untuk Pengujian |
|---|---|---|---|
| 1 | **MINARSIH SALEH,S.PD** | `9655775676230322` | Nama: `MINARSIH SALEH,S.PD`<br>Username / NIP: `9655775676230322`<br>Role: `GURU` |
| 2 | **Siti Munarsih** | `8346761662230173` | Nama: `Siti Munarsih`<br>Username / NIP: `8346761662230173`<br>Role: `GURU` |

---

## 4. Panduan Tim Membuat Akun Guru Pengajar Resmi

1. Login sebagai **Administrator** (`admin` / `admin123`).
2. Masuk ke menu **Akun Pengguna** -> Klik **+ Tambah Akun**.
3. Masukkan data:
   - **Nama Pengguna**: `MINARSIH SALEH,S.PD` *(harus persis sama dengan nama di master guru)*
   - **ID Unik untuk Login**: `9655775676230322`
   - **Kata Sandi**: *(misal: `guru123`)*
   - **Peran Pengguna**: `GURU (Guru Pengajar)`
   - Centang **Akun Aktif**, lalu simpan.
4. Keluar sesi dan login kembali menggunakan akun guru resmi tersebut.
5. Catat pelanggaran pada menu *Kedisiplinan & BK*:
   - Dropdown guru pelapor akan otomatis terpilih dan terkunci atas nama `MINARSIH SALEH,S.PD`.
   - Seluruh pelanggaran yang dicatat otomatis langsung muncul di tabel riwayat.

---

## 5. Kesimpulan
Masalah telah terselesaikan secara konseptual dan operasional tanpa memerlukan perubahan kode program. Tim penguji dapat melanjutkan pengujian peran Guru Pengajar dengan akun yang mengacu pada data master guru yang sah.
