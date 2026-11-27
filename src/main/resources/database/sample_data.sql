-- ========================================================
-- DATA SAMPEL UNTUK UJI COBA MODUL KESISWAAN
-- (Dapat dihapus langsung lewat menu aplikasi kapan saja)
-- ========================================================

-- 1. Guru Contoh (Wali Kelas)
INSERT OR IGNORE INTO teachers (id, nip, full_name, gender, phone_number, is_counselor) VALUES
(1, '198507122010011002', 'Budi Santoso, S.Pd.', 'L', '081234567890', 0),
(2, '199003152015022003', 'Siti Nurhaliza, S.Psi.', 'P', '081298765432', 1);

-- 2. Rombel Kelas Contoh
INSERT OR IGNORE INTO classes (id, department_id, homeroom_teacher_id, grade_level, class_name) VALUES
(1, 1, 1, 'X', 'X AKL 1'),
(2, 2, NULL, 'X', 'X ML 1'),
(3, 3, NULL, 'X', 'X MP 1');

-- 3. Siswa Contoh di Kelas X AKL 1
INSERT OR IGNORE INTO students (id, nis, nisn, full_name, gender, birth_place, birth_date, religion, address, phone_number, parent_name, parent_phone, status) VALUES
(1, '262710001', '0081234561', 'Ahmad Rizky Pratama', 'L', 'Jakarta', '2010-05-12', 'ISLAM', 'Jl. Warakas 3 No. 12, Tj. Priok', '081311112222', 'Hendra Pratama', '081288889991', 'AKTIF'),
(2, '262710002', '0081234562', 'Amanda Putri Lestari', 'P', 'Jakarta', '2010-08-20', 'ISLAM', 'Jl. Danau Sunter Barat No. 5', '081311112223', 'Bambang Lestari', '081288889992', 'AKTIF'),
(3, '262710003', '0081234563', 'Bayu Setiawan', 'L', 'Surabaya', '2009-12-05', 'ISLAM', 'Jl. Bugis No. 44, Tj. Priok', '081311112224', 'Surya Setiawan', '081288889993', 'AKTIF'),
(4, '262710004', '0081234564', 'Cantika Dewi', 'P', 'Bandung', '2010-02-14', 'KRISTEN', 'Jl. Kebon Bawang No. 18', '081311112225', 'Daniel', '081288889994', 'AKTIF'),
(5, '262710005', '0081234565', 'Dimas Anggara', 'L', 'Jakarta', '2010-10-30', 'ISLAM', 'Jl. Papanggo 2 No. 8', '081311112226', 'Agus Anggara', '081288889995', 'AKTIF');

-- 4. Pendaftaran Kelas Siswa (class_enrollments) pada Tahun Ajaran Aktif (id=1)
INSERT OR IGNORE INTO class_enrollments (student_id, class_id, academic_year_id) VALUES
(1, 1, 1),
(2, 1, 1),
(3, 1, 1),
(4, 1, 1),
(5, 1, 1);
