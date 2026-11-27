# Dokumen Analisis Akar Penyebab (RCA): Bug Data Orang Tua & Nomor HP pada Import Siswa

**Nomor Dokumen:** 21-IMPORT-DATA-PARENT-AND-PHONE-BUG-ANALYSIS  
**Tanggal:** 25 Oktober 2026  
**Status:** Menunggu Persetujuan Pengguna (*Pending Approval*)  
**Fase SDLC:** Analisis Masalah & Investigasi (*Bug Root Cause Analysis*)  

---

## 1. Deskripsi Permasalahan

**Laporan Pengguna:**  
> *"terdapat beberapa bug dalam import data, nama orang tua dan nomor hp pada data siswa tidak ikut terimport"*

Saat Admin melakukan import data siswa melalui berkas Excel (`.xlsx`), data identitas siswa (NIS, NISN, Nama, L/P, Kelas, Tempat/Tgl Lahir, Agama, Alamat) berhasil masuk, namun:
1. **Nama Orang Tua / Wali** tidak terisi (bernilai kosong/null).
2. **Nomor HP Orang Tua** tidak terisi (bernilai kosong/null).
3. **Nomor HP Siswa** berpotensi tidak terisi jika format judul kolom Excel berupa `"No. HP"`, `"Nomor HP"`, `"No. Telp"`, atau `"No. Telepon Siswa"`.

---

## 2. Investigasi & Akar Penyebab (*Root Cause Analysis*)

Investigasi pada berkas [`DataImportService.java`](file:///g:/Kuliahan/KKP/src/main/java/id/sch/smktanjungpriok2/kesiswaan/service/DataImportService.java) menemukan dua akar penyebab utama:

### 2.1. Ketidakcocokan String Akibat Normalisasi Header (Penyebab Utama Data Ortu Hilang)
Pada baris 712–715, terdapat fungsi utilitas untuk membersihkan teks header:
```java
private static String normalizeHeader(String text) {
    if (text == null) return "";
    return text.toUpperCase().replaceAll("[^A-Z0-9/]", "");
}
```
Fungsi ini menghapus **seluruh spasi** dan simbol selain huruf/angka. Akibatnya:
- Header `"Nama Orang Tua"` diubah menjadi: `"NAMAORANGTUA"` *(tanpa spasi)*.
- Header `"No. HP Orang Tua"` diubah menjadi: `"NOHPORANGTUA"` *(tanpa spasi)*.

Namun, pada deteksi kolom baris 110–111:
```java
else if (hVal.contains("ORANG TUA") && !hVal.contains("HP")) colMap.put("parentName", c);
else if (hVal.contains("HP") && (hVal.contains("ORTU") || hVal.contains("ORANG TUA"))) colMap.put("parentPhone", c);
```
Pengecekan mengevaluasi literal string `"ORANG TUA"` **dengan spasi**.
Karena `"NAMAORANGTUA"` dan `"NOHPORANGTUA"` tidak memiliki spasi:
- `"NAMAORANGTUA".contains("ORANG TUA")` bernilai **`false`**.
- `"NOHPORANGTUA".contains("ORANG TUA")` bernilai **`false`**.

Akibatnya, indeks kolom `parentName` dan `parentPhone` tidak pernah tercatat di `colMap` (`colMap.get("parentName") == null`), sehingga sistem membaca string kosong `""` dan menyimpannya sebagai `NULL` di database.

### 2.2. Pola Deteksi Nomor Telepon Terlalu Kaku (Penyebab Nomor HP Siswa Hilang)
Pada baris 109:
```java
else if (hVal.contains("HP") && hVal.contains("SISWA")) colMap.put("phone", c);
```
Pengecekan ini mewajibkan kata kunci `"HP"` **DAN** `"SISWA"`.
Kelemahannya:
1. Jika file Excel dari Dapodik/TU menulis judul kolom seperti `"No. HP"`, `"Nomor HP"`, `"No. Telp"`, atau `"No. Telepon"` (tanpa kata *"Siswa"*), kolom diabaikan.
2. Jika file Excel menulis `"No. Telepon Siswa"`, teks normalisasinya adalah `"NOTELEPONSISWA"` (tidak mengandung kata `"HP"`), sehingga kolom juga diabaikan.

---

## 3. Rencana Solusi & Perbaikan (*Proposed Solution*)

Kami mengusulkan perbaikan komprehensif pada metode pemetaan header di `DataImportService.java`:

### 3.1. Normalisasi Logika Pemetaan Kolom Fleksibel:
```java
// 1. Nomor HP Orang Tua / Wali
// Mendeteksi kata kunci kontak (HP, TELP, TELEPON, KONTAK) DAN kata kunci ortu (ORANGTUA, ORTU, WALI)
boolean isContact = hVal.contains("HP") || hVal.contains("TELP") || hVal.contains("TELEPON") || hVal.contains("KONTAK");
boolean isParent = hVal.contains("ORANGTUA") || hVal.contains("ORTU") || hVal.contains("WALI") || hVal.contains("AYAH") || hVal.contains("IBU");

if (isContact && isParent) {
    colMap.put("parentPhone", c);
}
// 2. Nomor HP / Telepon Siswa
// Mendeteksi kata kunci kontak yang BUKAN milik ortu
else if (isContact && !isParent) {
    colMap.put("phone", c);
}
// 3. Nama Orang Tua / Wali
// Mendeteksi kata kunci ortu yang BUKAN nomor kontak
else if (isParent && !isContact) {
    colMap.put("parentName", c);
}
```

### 3.2. Variasi Format Header yang Otomatis Didukung:
| Data Target | Contoh Header yang Berhasil Dikenali |
|---|---|
| **Nama Orang Tua** | `Nama Orang Tua`, `Nama Ortu`, `Orang Tua / Wali`, `Nama Wali`, `Nama Ayah / Ibu` |
| **No. HP Orang Tua** | `No. HP Orang Tua`, `No. HP Ortu`, `No. Telp Ortu`, `Telepon Wali`, `HP Wali`, `Kontak Ortu` |
| **No. HP Siswa** | `No. HP Siswa`, `No. HP`, `Nomor HP`, `No. Telp`, `No. Telepon`, `Telepon Siswa`, `Kontak Siswa` |

### 3.3. Pengujian Otomatis (*Unit Test*):
Memperbarui unit test [`DataImportServiceTest.java`](file:///g:/Kuliahan/KKP/src/test/java/id/sch/smktanjungpriok2/kesiswaan/DataImportServiceTest.java) untuk memverifikasi secara ketat bahwa nilai `parentName`, `parentPhone`, dan `phoneNumber` benar-benar terisi dan cocok di database setelah eksekusi import.

---

## 4. Langkah Selanjutnya

Sesuai aturan alur SDLC bertahap:
- Dokumen analisis akar penyebab ini disajikan untuk ditinjau.
- Kami **berhenti** dan menunggu persetujuan Anda sebelum menerapkan perubahan kode.
- Jika Anda menyetujui rencana perbaikan ini, silakan balas dengan:  
  **`disetujui, lanjut implementasi`**
