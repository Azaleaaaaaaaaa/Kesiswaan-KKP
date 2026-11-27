# Dokumen Revisi Sprint 4: Pelapor Pelanggaran Otomatis dari Akun Login

## Aplikasi Manajemen Kesiswaan SMK Tanjung Priok 2 Berbasis Java

| | |
| --- | --- |
| **Tahap SDLC** | 4. Implementasi (Revisi Spesifikasi) |
| **Modul** | Kedisiplinan & BK, dialog **Catat Pelanggaran** |
| **Dokumen Acuan** | `08-sprint-4-discipline-spec.md` (Bagian 3.4, `ViolationEntryDialog`), `03-design.md` (tabel `violations`) |
| **Status Dokumen** | **Disetujui & Selesai Diimplementasikan** |

---

## 1. Latar Belakang

Di dialog **Catat Pelanggaran** ada dropdown **"Guru Pelapor / Piket"**. Petugas bisa memilih guru mana pun sebagai pelapor, termasuk guru lain. Akibatnya:

1. Catatan pelapor bisa tidak sesuai dengan orang yang benar-benar menginput.
2. Ada pilihan "-- Tidak Ada / Mandiri --" sehingga pelapor bisa kosong.
3. Akun yang tidak tertaut ke data guru (misalnya `admin`) tidak punya ID guru, jadi tidak bisa tercatat sebagai pelapor.

**Permintaan pengguna:** dropdown dihapus. Pelapor otomatis diambil dari akun yang sedang login.

---

## 2. Keputusan yang Sudah Disepakati

| No | Pertanyaan | Keputusan |
| --- | --- | --- |
| 1 | Akun yang tidak tertaut ke data guru | Tambah kolom baru `reported_by_user_id` di tabel `violations`. Pelapor selalu dicatat dari akun login. |
| 2 | Tampilan di form | Label baca-saja berisi nama akun + peran, misalnya **"Afrita Bachtiar (Guru BK)"**. |

---

## 3. Perubahan Basis Data

### 3.1 Kolom baru di `violations`

```sql
ALTER TABLE violations ADD COLUMN reported_by_user_id INTEGER
    REFERENCES users(id) ON DELETE SET NULL;
```

* Dijalankan sebagai **migrasi otomatis** di `DatabaseConfig.ensureDatabaseInitialized()`, sama seperti migrasi `incident_time` dan `evidence_photo_path` sebelumnya. Hanya dijalankan jika kolom belum ada.
* `schema.sql` juga diperbarui agar database baru langsung memiliki kolom ini.
* Kolom lama `reported_by_teacher_id` **tetap dipertahankan** (tidak dihapus). Data pelanggaran lama tidak berubah.

### 3.2 Aturan pengisian saat menyimpan pelanggaran baru

| Kolom | Nilai |
| --- | --- |
| `reported_by_user_id` | Selalu `currentUser.getId()` (akun login). |
| `reported_by_teacher_id` | ID guru yang tertaut ke akun login (`teachers.user_id = currentUser.id`). Jika akun tidak tertaut ke guru: `NULL`. |

Pengisian dilakukan di **`DisciplineService.recordViolation(...)`**, bukan di UI. Nilai pelapor yang dikirim dari form diabaikan, sehingga pelapor tidak bisa dipalsukan.

### 3.3 Aturan nama pelapor yang ditampilkan

Urutan prioritas pada query `ViolationDao` (`reporter_name`):

1. Nama akun pelapor: `COALESCE(NULLIF(users.full_name, ''), users.username)` lewat `reported_by_user_id`.
2. Jika kosong (data lama): nama guru lewat `reported_by_teacher_id`.
3. Jika keduanya kosong: `"Staf Kesiswaan"` (perilaku yang sudah ada).

Dengan aturan ini, data lama tetap menampilkan nama guru seperti sebelumnya.

---

## 4. Perubahan Kode (Rencana)

| Berkas | Perubahan |
| --- | --- |
| `schema.sql` | Tambah kolom `reported_by_user_id` pada `CREATE TABLE violations`. |
| `config/DatabaseConfig.java` | Migrasi otomatis kolom `reported_by_user_id` jika belum ada. |
| `model/Violation.java` | Tambah atribut `reportedByUserId` beserta getter/setter. |
| `dao/ViolationDao.java` | `insertViolation` menyimpan `reported_by_user_id`. Query `findAllViolations` dan `findViolationsByStudent` ditambah `LEFT JOIN users`, dan `reporter_name` mengikuti prioritas di Bagian 3.3. Filter `reporterTeacherId` yang sudah ada tetap dipertahankan. |
| `service/DisciplineService.java` | `recordViolation` mengisi `reportedByUserId` dan `reportedByTeacherId` dari akun login (Bagian 3.2). |
| `ui/discipline/ViolationEntryDialog.java` | Hapus `JComboBox<Teacher> cbTeacher` beserta pemuatan daftar guru. Ganti dengan label baca-saja **"Dilaporkan oleh"** berisi `Nama Pengguna (Peran)` dari akun login. |
| `DisciplineServiceTest.java` | Tambah pengujian: pelapor tersimpan sesuai akun login, termasuk akun admin yang tidak tertaut ke guru. |

**Tidak berubah:** tampilan tabel di Tab 1, laporan Excel/PDF, portal siswa, dan dashboard. Semuanya tetap memakai `getReporterName()`, sehingga otomatis menampilkan nama dari akun login.

---

## 5. Contoh Tampilan Form

```
Guru Pelapor / Piket   [ -- Pilih Guru --        v ]     <- SEBELUM (dropdown)

Dilaporkan oleh        Afrita Bachtiar (Guru BK)          <- SESUDAH (baca-saja)
```

---

## 6. Kriteria Penerimaan

1. Dialog **Catat Pelanggaran** tidak lagi memiliki dropdown guru pelapor.
2. Form menampilkan nama dan peran akun yang sedang login, dan tidak bisa diubah.
3. Pelanggaran yang dicatat oleh akun guru menyimpan `reported_by_user_id` dan `reported_by_teacher_id`.
4. Pelanggaran yang dicatat oleh akun `admin` (tidak tertaut ke guru) menyimpan `reported_by_user_id`, dan kolom **Guru Pelapor** di tabel menampilkan "Administrator TU".
5. Data pelanggaran lama tetap menampilkan nama guru pelapor seperti sebelumnya.
6. Seluruh unit test lama tetap lulus, ditambah pengujian baru di Bagian 4.
