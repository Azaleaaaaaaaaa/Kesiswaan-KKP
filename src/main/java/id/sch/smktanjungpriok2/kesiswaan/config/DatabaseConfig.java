package id.sch.smktanjungpriok2.kesiswaan.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConfig {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());
    private static volatile boolean initialized = false;

    /**
     * Mendeteksi direktori lokasi aplikasi berjalan.
     * Jika aplikasi dikemas dalam berkas JAR, direktori adalah folder tempat berkas JAR berada.
     * Jika berjalan dari IDE / terminal Maven, direktori adalah user.dir (root proyek).
     */
    public static File getApplicationDirectory() {
        try {
            URI uri = DatabaseConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            File sourceFile = new File(uri);
            if (sourceFile.isFile()) {
                File parent = sourceFile.getParentFile();
                if (parent != null && "target".equalsIgnoreCase(parent.getName())) {
                    return parent.getParentFile();
                }
                return parent;
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Menggunakan user.dir sebagai fallback direktori aplikasi", e);
        }
        return new File(System.getProperty("user.dir"));
    }

    /**
     * Mengembalikan berkas fisik basis data SQLite.
     * Jika system property {@code kesiswaan.db.path} disetel (mis. saat unit test),
     * path tersebut digunakan agar database lokal/produksi tidak tercemar.
     * Jika tidak, berkas berada di subfolder database/ di samping JAR/proyek.
     */
    public static File getDatabaseFile() {
        String customPath = System.getProperty("kesiswaan.db.path");
        if (customPath != null && !customPath.isBlank()) {
            File customFile = new File(customPath.trim());
            File parent = customFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            return customFile;
        }
        File appDir = getApplicationDirectory();
        File dbDir = new File(appDir, "database");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
        return new File(dbDir, "kesiswaan.db");
    }

    /**
     * Mengembalikan direktori unggahan (mis. uploads/violations) yang terikat
     * ke direktori aplikasi/JAR agar portabel saat dijalankan di PC lain.
     */
    public static File getUploadsDirectory(String subFolder) {
        File uploadsRoot = new File(getApplicationDirectory(), "uploads");
        File targetDir = (subFolder != null && !subFolder.isBlank())
                ? new File(uploadsRoot, subFolder.trim())
                : uploadsRoot;
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }
        return targetDir;
    }

    /**
     * Menyelesaikan path berkas lampiran yang tersimpan di database terhadap
     * direktori aplikasi/JAR, dengan fallback ke path mentah agar kompatibel
     * dengan berkas lama.
     */
    public static File resolveStoredFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return null;
        }
        String normalized = storedPath.trim();
        File direct = new File(normalized);
        if (direct.isAbsolute()) {
            return direct;
        }
        File appRelative = new File(getApplicationDirectory(), normalized);
        if (appRelative.exists()) {
            return appRelative;
        }
        return direct;
    }

    /**
     * Mengembalikan URL JDBC SQLite absolut.
     */
    public static String getJdbcUrl() {
        return "jdbc:sqlite:" + getDatabaseFile().getAbsolutePath();
    }

    /**
     * Membuka koneksi JDBC ke database SQLite mandiri.
     */
    public static Connection getConnection() throws SQLException {
        ensureDatabaseInitialized();
        Connection conn = DriverManager.getConnection(getJdbcUrl());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    /**
     * Memastikan file database, folder, skema tabel, dan data awal telah terinisialisasi.
     */
    public static synchronized void ensureDatabaseInitialized() {
        if (initialized) {
            return;
        }

        try {
            File dbFile = getDatabaseFile();
            LOGGER.info("Lokasi berkas basis data SQLite: " + dbFile.getAbsolutePath());

            // Register SQLite Driver
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = DriverManager.getConnection(getJdbcUrl())) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("PRAGMA foreign_keys = ON;");
                    stmt.execute("PRAGMA journal_mode = WAL;");
                    stmt.execute("PRAGMA synchronous = NORMAL;");
                    stmt.execute("PRAGMA busy_timeout = 5000;");
                }

                if (!isTableExists(conn, "users")) {
                    LOGGER.info("Tabel belum ditemukan. Menjalankan skrip schema.sql...");
                    executeSqlScript(conn, "/database/schema.sql");
                    LOGGER.info("Skema berhasil dimuat. Menjalankan seeder.sql...");
                    executeSqlScript(conn, "/database/seeder.sql");
                    LOGGER.info("Inisialisasi awal skema & seeder SQLite selesai.");
                }

                // Jalankan migrasi idempoten & data awal tambahan (termasuk pada database baru di PC lain)
                {
                    // Migrasi otomatis: pastikan kolom full_name tersedia di tabel users
                    boolean hasFullName = false;
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("PRAGMA table_info(users)")) {
                        while (rs.next()) {
                            if ("full_name".equalsIgnoreCase(rs.getString("name"))) {
                                hasFullName = true;
                                break;
                            }
                        }
                    }
                    if (!hasFullName) {
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("ALTER TABLE users ADD COLUMN full_name TEXT NOT NULL DEFAULT '';");
                            stmt.execute("UPDATE users SET full_name = 'Administrator TU' WHERE username = 'admin' AND (full_name IS NULL OR full_name = '');");
                            LOGGER.info("Migrasi kolom users.full_name berhasil diterapkan.");
                        }
                    }

                    // Migrasi otomatis: pastikan peran GURU_PIKET dan KEPALA_SEKOLAH didukung di CHECK constraint tabel users
                    String userTableSql = "";
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT sql FROM sqlite_master WHERE type='table' AND name='users'")) {
                        if (rs.next()) {
                            userTableSql = rs.getString("sql");
                        }
                    }
                    if (userTableSql != null && (!userTableSql.contains("GURU_PIKET") || !userTableSql.contains("KEPALA_SEKOLAH"))) {
                        LOGGER.info("Memperbarui CHECK constraint tabel users untuk mendukung peran KEPALA_SEKOLAH dan GURU_PIKET...");
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("PRAGMA foreign_keys = OFF;");
                            stmt.execute("CREATE TABLE IF NOT EXISTS users_temp ("
                                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                    + "username TEXT NOT NULL UNIQUE, "
                                    + "full_name TEXT NOT NULL DEFAULT '', "
                                    + "password_hash TEXT NOT NULL, "
                                    + "role TEXT NOT NULL CHECK (role IN ('ADMIN', 'KEPALA_SEKOLAH', 'GURU', 'GURU_PIKET', 'WALI_KELAS', 'GURU_BK', 'SISWA')), "
                                    + "is_first_login INTEGER NOT NULL DEFAULT 1 CHECK (is_first_login IN (0, 1)), "
                                    + "is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)), "
                                    + "created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')));");
                            stmt.execute("INSERT INTO users_temp (id, username, full_name, password_hash, role, is_first_login, is_active, created_at) "
                                    + "SELECT id, username, COALESCE(full_name, ''), password_hash, role, is_first_login, is_active, created_at FROM users;");
                            stmt.execute("DROP TABLE users;");
                            stmt.execute("ALTER TABLE users_temp RENAME TO users;");
                            stmt.execute("PRAGMA foreign_keys = ON;");
                            LOGGER.info("Tabel users berhasil diperbarui dengan peran KEPALA_SEKOLAH dan GURU_PIKET.");
                        }
                    }

                    // Buat akun default Kepala Sekolah jika belum ada
                    try (PreparedStatement checkStmt = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = 'kepsek'")) {
                        try (ResultSet rs = checkStmt.executeQuery()) {
                            if (rs.next() && rs.getInt(1) == 0) {
                                try (PreparedStatement insertStmt = conn.prepareStatement(
                                        "INSERT INTO users (username, full_name, password_hash, role, is_first_login, is_active) "
                                                + "VALUES ('kepsek', 'Drs. H. Ahmad Fauzi, M.Pd. (Kepala Sekolah)', '$2a$10$188uysSWgQyJi0Yh5Hq7LuGgzdBhKjJ22k7fgMsFH5sChnqUlW.Ii', 'KEPALA_SEKOLAH', 0, 1)")) {
                                    insertStmt.executeUpdate();
                                    LOGGER.info("Akun default Kepala Sekolah (username: kepsek) berhasil dibuat.");
                                }
                            }
                        }
                    }

                    // Muat data sampel kelas & siswa jika tabel kelas masih kosong
                    boolean hasClasses = false;
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM classes")) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            hasClasses = true;
                        }
                    }
                    if (!hasClasses) {
                        LOGGER.info("Tabel kelas kosong. Memuat data sampel kelas dan siswa...");
                        executeSqlScript(conn, "/database/sample_data.sql");
                        LOGGER.info("Data sampel kelas & siswa berhasil dimuat.");
                    }

                    // Pastikan daftar master jenis pelanggaran lengkap (22 jenis: Ringan, Sedang, Berat)
                    boolean needMoreViolations = false;
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM violation_types")) {
                        if (rs.next() && rs.getInt(1) < 22) {
                            needMoreViolations = true;
                        }
                    }
                    if (needMoreViolations) {
                        LOGGER.info("Memperbarui master jenis pelanggaran standar (Ringan, Sedang, Berat)...");
                        executeSqlScript(conn, "/database/seeder.sql");
                    }

                    // Pastikan tabel violations memiliki kolom incident_time, evidence_photo_path, dan reported_by_user_id
                    if (isTableExists(conn, "violations")) {
                        boolean hasIncidentTime = false;
                        boolean hasEvidencePhoto = false;
                        boolean hasReportedByUserId = false;
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("PRAGMA table_info(violations)")) {
                            while (rs.next()) {
                                String colName = rs.getString("name");
                                if ("incident_time".equalsIgnoreCase(colName)) {
                                    hasIncidentTime = true;
                                }
                                if ("evidence_photo_path".equalsIgnoreCase(colName)) {
                                    hasEvidencePhoto = true;
                                }
                                if ("reported_by_user_id".equalsIgnoreCase(colName)) {
                                    hasReportedByUserId = true;
                                }
                            }
                        }
                        if (!hasIncidentTime) {
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute("ALTER TABLE violations ADD COLUMN incident_time TEXT NOT NULL DEFAULT '07:00'");
                                LOGGER.info("Kolom incident_time berhasil ditambahkan ke tabel violations.");
                            }
                        }
                        if (!hasEvidencePhoto) {
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute("ALTER TABLE violations ADD COLUMN evidence_photo_path TEXT");
                                LOGGER.info("Kolom evidence_photo_path berhasil ditambahkan ke tabel violations.");
                            }
                        }
                        if (!hasReportedByUserId) {
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute("ALTER TABLE violations ADD COLUMN reported_by_user_id INTEGER REFERENCES users(id) ON DELETE SET NULL");
                                LOGGER.info("Kolom reported_by_user_id berhasil ditambahkan ke tabel violations.");
                            }
                        }
                    }

                    // Migrasi otomatis: pastikan tabel feedbacks mendukung sender_user_id dan sender_role
                    if (isTableExists(conn, "feedbacks")) {
                        boolean hasSenderUserId = false;
                        boolean hasSenderRole = false;
                        boolean studentIdNullable = false;
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("PRAGMA table_info(feedbacks)")) {
                            while (rs.next()) {
                                String colName = rs.getString("name");
                                if ("sender_user_id".equalsIgnoreCase(colName)) {
                                    hasSenderUserId = true;
                                }
                                if ("sender_role".equalsIgnoreCase(colName)) {
                                    hasSenderRole = true;
                                }
                                if ("student_id".equalsIgnoreCase(colName)) {
                                    if (rs.getInt("notnull") == 0) {
                                        studentIdNullable = true;
                                    }
                                }
                            }
                        }

                        boolean needMigration = !hasSenderUserId || !hasSenderRole || !studentIdNullable;
                        String feedbackSql = "";
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("SELECT sql FROM sqlite_master WHERE type='table' AND name='feedbacks'")) {
                            if (rs.next()) {
                                feedbackSql = rs.getString("sql");
                            }
                        }
                        if (feedbackSql != null && feedbackSql.contains("FOREIGN KEY (sender_user_id)")) {
                            needMigration = true;
                        }

                        if (needMigration) {
                            LOGGER.info("Memperbarui skema tabel feedbacks agar mendukung pengirim Guru/Staf...");
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute("PRAGMA foreign_keys = OFF;");
                                stmt.execute("CREATE TABLE IF NOT EXISTS feedbacks_temp ("
                                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                        + "student_id INTEGER, "
                                        + "sender_user_id INTEGER, "
                                        + "sender_role TEXT NOT NULL DEFAULT 'SISWA', "
                                        + "category_id INTEGER NOT NULL, "
                                        + "subject TEXT NOT NULL, "
                                        + "content TEXT NOT NULL, "
                                        + "status TEXT NOT NULL DEFAULT 'BARU' CHECK (status IN ('BARU', 'DIBACA', 'DIPROSES', 'SELESAI')), "
                                        + "is_hidden INTEGER NOT NULL DEFAULT 0 CHECK (is_hidden IN (0, 1)), "
                                        + "created_at TEXT NOT NULL DEFAULT (DATETIME('now', 'localtime')), "
                                        + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, "
                                        + "FOREIGN KEY (category_id) REFERENCES feedback_categories(id) ON DELETE RESTRICT);");

                                stmt.execute("INSERT INTO feedbacks_temp (id, student_id, sender_user_id, sender_role, category_id, subject, content, status, is_hidden, created_at) "
                                        + "SELECT f.id, f.student_id, "
                                        + "f.sender_user_id, "
                                        + "COALESCE(f.sender_role, 'SISWA'), "
                                        + "f.category_id, f.subject, f.content, f.status, f.is_hidden, f.created_at FROM feedbacks f;");

                                stmt.execute("DROP TABLE feedbacks;");
                                stmt.execute("ALTER TABLE feedbacks_temp RENAME TO feedbacks;");
                                stmt.execute("PRAGMA foreign_keys = ON;");
                                LOGGER.info("Skema tabel feedbacks berhasil dimigrasi.");
                            }
                        }

                        // Pastikan master kategori aspirasi guru terisi
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("INSERT OR IGNORE INTO feedback_categories (id, name, default_target_role) VALUES "
                                    + "(4, 'Fasilitas & Sarana Prasarana Sekolah', 'ADMIN'), "
                                    + "(5, 'Kurikulum & Proses Pembelajaran', 'ADMIN'), "
                                    + "(6, 'Tata Tertib & Operasional Piket', 'ADMIN'), "
                                    + "(7, 'Usulan Kesejahteraan & Tata Kelola Guru', 'ADMIN');");
                        }
                    }
                }
            }

            initialized = true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal menginisialisasi basis data SQLite: " + e.getMessage(), e);
            throw new RuntimeException("Inisialisasi database gagal: " + e.getMessage(), e);
        }
    }

    private static boolean isTableExists(Connection conn, String tableName) {
        String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static void executeSqlScript(Connection conn, String resourcePath) throws Exception {
        InputStream is = DatabaseConfig.class.getResourceAsStream(resourcePath);
        if (is == null) {
            LOGGER.warning("Berkas SQL tidak ditemukan di classpath: " + resourcePath);
            return;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sb.append(line).append(" ");
                if (line.endsWith(";")) {
                    String query = sb.toString().trim();
                    if (!query.isEmpty()) {
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute(query);
                        }
                    }
                    sb.setLength(0);
                }
            }
        }
    }

    /**
     * Uji koneksi basis data.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            LOGGER.warning("Uji koneksi database gagal: " + e.getMessage());
            return false;
        }
    }
}
