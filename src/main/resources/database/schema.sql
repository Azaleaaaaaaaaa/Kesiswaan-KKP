-- ========================================================
-- SISTEM INFORMASI MANAJEMEN KESISWAAN SMK TANJUNG PRIOK 2
-- Skrip DDL Basis Data SQLite (schema.sql)
-- ========================================================

PRAGMA foreign_keys = ON;

-- 1. Tabel Pengguna (users)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL DEFAULT '',
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('ADMIN', 'KEPALA_SEKOLAH', 'GURU', 'GURU_PIKET', 'WALI_KELAS', 'GURU_BK', 'SISWA')),
    is_first_login INTEGER NOT NULL DEFAULT 1 CHECK (is_first_login IN (0, 1)),
    is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime'))
);

-- 2. Tabel Siswa (students)
CREATE TABLE IF NOT EXISTS students (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER UNIQUE,
    nis TEXT NOT NULL UNIQUE,
    nisn TEXT UNIQUE,
    full_name TEXT NOT NULL,
    gender TEXT NOT NULL CHECK (gender IN ('L', 'P')),
    birth_place TEXT,
    birth_date TEXT,
    religion TEXT,
    address TEXT,
    phone_number TEXT,
    parent_name TEXT,
    parent_phone TEXT,
    status TEXT NOT NULL DEFAULT 'AKTIF' CHECK (status IN ('AKTIF', 'LULUS', 'PINDAH', 'DROPOUT')),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 3. Tabel Guru / Staf (teachers)
CREATE TABLE IF NOT EXISTS teachers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER UNIQUE,
    nip TEXT UNIQUE,
    full_name TEXT NOT NULL,
    gender TEXT NOT NULL CHECK (gender IN ('L', 'P')),
    phone_number TEXT,
    is_counselor INTEGER NOT NULL DEFAULT 0 CHECK (is_counselor IN (0, 1)),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 4. Tabel Jurusan / Program Keahlian (departments)
CREATE TABLE IF NOT EXISTS departments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    code TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL
);

-- 5. Tabel Kelas (classes)
CREATE TABLE IF NOT EXISTS classes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    department_id INTEGER NOT NULL,
    homeroom_teacher_id INTEGER,
    grade_level TEXT NOT NULL CHECK (grade_level IN ('X', 'XI', 'XII')),
    class_name TEXT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT,
    FOREIGN KEY (homeroom_teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
);

-- 6. Tabel Tahun Ajaran (academic_years)
CREATE TABLE IF NOT EXISTS academic_years (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    year_name TEXT NOT NULL,
    semester TEXT NOT NULL CHECK (semester IN ('GANJIL', 'GENAP')),
    is_active INTEGER NOT NULL DEFAULT 0 CHECK (is_active IN (0, 1)),
    UNIQUE (year_name, semester)
);

-- 7. Tabel Penempatan Kelas Siswa (class_enrollments)
CREATE TABLE IF NOT EXISTS class_enrollments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    class_id INTEGER NOT NULL,
    academic_year_id INTEGER NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE RESTRICT,
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id) ON DELETE RESTRICT,
    UNIQUE (student_id, academic_year_id)
);

-- 8. Tabel Presensi Harian (attendances)
CREATE TABLE IF NOT EXISTS attendances (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    enrollment_id INTEGER NOT NULL,
    attendance_date TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('HADIR', 'SAKIT', 'IZIN', 'ALPA')),
    notes TEXT,
    updated_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    updated_by INTEGER,
    FOREIGN KEY (enrollment_id) REFERENCES class_enrollments(id) ON DELETE CASCADE,
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE (enrollment_id, attendance_date)
);

-- 9. Tabel Master Jenis Pelanggaran (violation_types)
CREATE TABLE IF NOT EXISTS violation_types (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    points INTEGER NOT NULL CHECK (points >= 0),
    severity_level TEXT NOT NULL CHECK (severity_level IN ('RINGAN', 'SEDANG', 'BERAT')),
    category TEXT NOT NULL
);

-- 10. Tabel Transaksi Pelanggaran Siswa (violations)
CREATE TABLE IF NOT EXISTS violations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    violation_type_id INTEGER NOT NULL,
    reported_by_teacher_id INTEGER,
    reported_by_user_id INTEGER,
    academic_year_id INTEGER NOT NULL,
    incident_date TEXT NOT NULL,
    incident_time TEXT NOT NULL DEFAULT '07:00',
    evidence_photo_path TEXT,
    description TEXT,
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (violation_type_id) REFERENCES violation_types(id) ON DELETE RESTRICT,
    FOREIGN KEY (reported_by_teacher_id) REFERENCES teachers(id) ON DELETE SET NULL,
    FOREIGN KEY (reported_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id) ON DELETE RESTRICT
);

-- 11. Tabel Tindak Lanjut & Sanksi (sanction_actions)
CREATE TABLE IF NOT EXISTS sanction_actions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    violation_id INTEGER NOT NULL,
    action_type TEXT NOT NULL,
    notes TEXT,
    status TEXT NOT NULL DEFAULT 'PROSES' CHECK (status IN ('PROSES', 'SELESAI')),
    follow_up_date TEXT,
    handled_by_teacher_id INTEGER,
    FOREIGN KEY (violation_id) REFERENCES violations(id) ON DELETE CASCADE,
    FOREIGN KEY (handled_by_teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
);

-- 12. Tabel Catatan Kasus Bimbingan Konseling (counselings)
CREATE TABLE IF NOT EXISTS counselings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    counselor_teacher_id INTEGER NOT NULL,
    session_date TEXT NOT NULL,
    problem_category TEXT NOT NULL,
    discussion_summary TEXT NOT NULL,
    action_plan TEXT,
    status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'PROSES', 'SELESAI')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (counselor_teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT
);

-- 13. Tabel Kategori Feedback Siswa (feedback_categories)
CREATE TABLE IF NOT EXISTS feedback_categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    default_target_role TEXT NOT NULL CHECK (default_target_role IN ('GURU_BK', 'WALI_KELAS', 'ADMIN'))
);

-- 14. Tabel Data Feedback / Aspirasi Siswa & Guru (feedbacks)
CREATE TABLE IF NOT EXISTS feedbacks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER,
    sender_user_id INTEGER,
    sender_role TEXT NOT NULL DEFAULT 'SISWA',
    category_id INTEGER NOT NULL,
    subject TEXT NOT NULL,
    content TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'DIBACA', 'DIPROSES', 'SELESAI')),
    is_hidden INTEGER NOT NULL DEFAULT 0 CHECK (is_hidden IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES feedback_categories(id) ON DELETE RESTRICT
);

-- 15. Tabel Tanggapan Resmi Feedback (feedback_responses)
CREATE TABLE IF NOT EXISTS feedback_responses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    feedback_id INTEGER NOT NULL,
    responder_user_id INTEGER NOT NULL,
    response_text TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (feedback_id) REFERENCES feedbacks(id) ON DELETE CASCADE,
    FOREIGN KEY (responder_user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 16. Tabel Prestasi Siswa (achievements)
CREATE TABLE IF NOT EXISTS achievements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    event_name TEXT NOT NULL,
    category TEXT NOT NULL CHECK (category IN ('AKADEMIK', 'NON_AKADEMIK')),
    level TEXT NOT NULL,
    rank_position TEXT NOT NULL,
    achievement_date TEXT NOT NULL,
    proof_certificate TEXT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- 17. Tabel Mutasi & Status Siswa (student_mutations)
CREATE TABLE IF NOT EXISTS student_mutations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    mutation_type TEXT NOT NULL CHECK (mutation_type IN ('MASUK_PINDAHAN', 'PINDAH_KELUAR', 'DROPOUT', 'LULUS')),
    mutation_date TEXT NOT NULL,
    reason TEXT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- 18. Tabel Pengaturan Sistem & Profil Sekolah (system_settings)
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL,
    description TEXT
);

-- 19. Tabel Log Audit Aktivitas Sistem (audit_logs)
CREATE TABLE IF NOT EXISTS audit_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    action_name TEXT NOT NULL,
    table_affected TEXT,
    record_id INTEGER,
    change_details TEXT,
    created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);
