-- ========================================================
-- SISTEM INFORMASI MANAJEMEN KESISWAAN SMK TANJUNG PRIOK 2
-- Skrip Data Awal / Seeder (seeder.sql)
-- ========================================================

-- 1. Pengaturan Sistem Standar
INSERT OR IGNORE INTO system_settings (setting_key, setting_value, description) VALUES
('school_name', 'SMK Tanjung Priok 2', 'Nama resmi institusi sekolah'),
('school_address', 'Jl. Danau Agung 2 No. 1, Tanjung Priok, Jakarta Utara', 'Alamat lengkap sekolah'),
('school_phone', '(021) 65834567', 'Nomor telepon resmi sekolah'),
('threshold_sp1_points', '30', 'Ambang batas poin pelanggaran untuk SP 1 / Peringatan'),
('threshold_sp2_points', '60', 'Ambang batas poin pelanggaran untuk SP 2 / Panggilan Ortu 1'),
('threshold_sp3_points', '100', 'Ambang batas poin pelanggaran untuk SP 3 / Panggilan Ortu Terakhir'),
('threshold_alpa_warning', '3', 'Ambang batas akumulasi alpa untuk notifikasi wali kelas');

-- 2. Tahun Ajaran Awal
INSERT OR IGNORE INTO academic_years (id, year_name, semester, is_active) VALUES
(1, '2026/2027', 'GANJIL', 1);

-- 3. Data Program Keahlian / Jurusan
INSERT OR IGNORE INTO departments (id, code, name) VALUES
(1, 'AKL', 'Akuntansi dan Keuangan Lembaga'),
(2, 'ML', 'Manajemen Logistik'),
(3, 'MP', 'Manajemen Perkantoran dan Layanan Bisnis');

-- 4. Kategori Masukan / Feedback Siswa & Guru
INSERT OR IGNORE INTO feedback_categories (id, name, default_target_role) VALUES
(1, 'Bimbingan, Konseling & Pribadi', 'GURU_BK'),
(2, 'Kedisiplinan & Kelas', 'WALI_KELAS'),
(3, 'Fasilitas & Layanan Sekolah', 'ADMIN'),
(4, 'Fasilitas & Sarana Prasarana Sekolah', 'ADMIN'),
(5, 'Kurikulum & Proses Pembelajaran', 'ADMIN'),
(6, 'Tata Tertib & Operasional Piket', 'ADMIN'),
(7, 'Usulan Kesejahteraan & Tata Kelola Guru', 'ADMIN');

-- 5. Master Jenis Pelanggaran Standar (Dikelompokkan Ringan, Sedang, Berat)
INSERT OR REPLACE INTO violation_types (id, name, points, severity_level, category) VALUES
-- Pelanggaran Ringan (5 - 10 Poin)
(1, 'Terlambat masuk sekolah / jam pertama (> 15 menit)', 5, 'RINGAN', 'Kedisiplinan Waktu'),
(2, 'Seragam atau atribut sekolah tidak lengkap (topi, dasi, ikat pinggang, badge)', 5, 'RINGAN', 'Kerapihan'),
(3, 'Rambut tidak rapi / diwarnai / tidak sesuai ketentuan tata tertib', 5, 'RINGAN', 'Kerapihan'),
(4, 'Membuang sampah sembarangan di lingkungan sekolah', 5, 'RINGAN', 'Kebersihan'),
(5, 'Memakai riasan / perhiasan / aksesoris berlebihan', 5, 'RINGAN', 'Kerapihan'),
(6, 'Meninggalkan kelas / jam pelajaran tanpa izin (bolos mata pelajaran)', 10, 'RINGAN', 'Kedisiplinan'),
(7, 'Menggunakan handphone saat KBM tanpa instruksi guru', 10, 'RINGAN', 'KBM'),
(8, 'Tidak mengikuti apel pagi / upacara bendera tanpa izin sah', 10, 'RINGAN', 'Kedisiplinan'),
-- Pelanggaran Sedang (15 - 35 Poin)
(9, 'Keluar lingkungan sekolah saat jam belajar / istirahat tanpa izin', 15, 'SEDANG', 'Ketertiban'),
(10, 'Membolos sekolah (tidak hadir tanpa keterangan selama jam sekolah)', 15, 'SEDANG', 'Kedisiplinan'),
(11, 'Melompat pagar atau jendela sekolah', 20, 'SEDANG', 'Ketertiban'),
(12, 'Merokok atau membawa rokok konvensional / vape di lingkungan sekolah', 25, 'SEDANG', 'Ketertiban & Kesehatan'),
(13, 'Bermain kartu / aktivitas yang mengarah ke perjudian di sekolah', 25, 'SEDANG', 'Ketertiban'),
(14, 'Memantik keributan / membuat onar di lingkungan sekolah', 30, 'SEDANG', 'Ketertiban'),
(15, 'Merusak fasilitas / sarana dan prasarana sekolah secara sengaja', 35, 'SEDANG', 'Kerusakan Fasilitas'),
-- Pelanggaran Berat (50 - 100 Poin)
(16, 'Melakukan perundungan (bullying) verbal, fisik, maupun siber', 50, 'BERAT', 'Norma & Etika'),
(17, 'Membawa barang terlarang (senjata tajam, miras, petasan berbahaya)', 50, 'BERAT', 'Keamanan'),
(18, 'Membawa, menyimpan, atau menyebarkan konten pornografi', 50, 'BERAT', 'Norma & Kesusilaan'),
(19, 'Melakukan pencurian, pemerasan, atau pemalakan di sekolah', 75, 'BERAT', 'Tindak Pidana'),
(20, 'Terlibat perkelahian / tawuran antar pelajar (dalam/luar sekolah)', 75, 'BERAT', 'Kekerasan'),
(21, 'Membawa, mengonsumsi, atau mengedarkan narkoba / zat adiktif terlarang', 100, 'BERAT', 'Kriminalitas Narkoba'),
(22, 'Melakukan tindakan asusila / pelecehan seksual', 100, 'BERAT', 'Tindak Pidana Kesusilaan');

-- 6. Akun Pengguna Awal (Password default: admin123, hash BCrypt autentik)
-- Hash untuk password 'admin123': $2a$10$188uysSWgQyJi0Yh5Hq7LuGgzdBhKjJ22k7fgMsFH5sChnqUlW.Ii
INSERT OR IGNORE INTO users (id, username, full_name, password_hash, role, is_first_login, is_active) VALUES
(1, 'admin', 'Administrator TU', '$2a$10$188uysSWgQyJi0Yh5Hq7LuGgzdBhKjJ22k7fgMsFH5sChnqUlW.Ii', 'ADMIN', 1, 1);
