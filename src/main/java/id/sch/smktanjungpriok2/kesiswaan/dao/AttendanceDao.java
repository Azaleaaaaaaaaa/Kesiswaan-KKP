package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Attendance;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Akses data presensi harian (tabel attendances) beserta jejak audit koreksi (audit_logs).
 * Tanggal disimpan sebagai TEXT ISO-8601 (yyyy-MM-dd) agar dapat dibandingkan secara leksikal.
 */
public class AttendanceDao {

    /**
     * Lembar presensi satu kelas pada satu tanggal. Seluruh siswa AKTIF yang terdaftar di kelas
     * (tahun ajaran terkait) selalu ikut tampil; siswa yang belum dicatat diberi status default HADIR
     * dengan id = null (belum tersimpan).
     */
    public List<Attendance> getSheet(int classId, int academicYearId, LocalDate date) {
        String sql = "SELECT ce.id AS enrollment_id, s.id AS student_id, s.nis, s.full_name, s.gender, "
                + "a.id AS attendance_id, a.status, a.notes, a.updated_at, "
                + "COALESCE(NULLIF(u.full_name, ''), u.username) AS updated_by_name "
                + "FROM class_enrollments ce "
                + "JOIN students s ON s.id = ce.student_id "
                + "LEFT JOIN attendances a ON a.enrollment_id = ce.id AND a.attendance_date = ? "
                + "LEFT JOIN users u ON u.id = a.updated_by "
                + "WHERE ce.class_id = ? AND ce.academic_year_id = ? AND s.status = 'AKTIF' "
                + "ORDER BY s.full_name ASC";

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date.toString());
            ps.setInt(2, classId);
            ps.setInt(3, academicYearId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setEnrollmentId(rs.getInt("enrollment_id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setStudentNis(rs.getString("nis"));
                    a.setStudentName(rs.getString("full_name"));
                    a.setGender(rs.getString("gender"));
                    a.setAttendanceDate(date);

                    int attId = rs.getInt("attendance_id");
                    if (!rs.wasNull()) {
                        a.setId(attId);
                        a.setStatus(AttendanceStatus.fromString(rs.getString("status")));
                        a.setNotes(rs.getString("notes"));
                        a.setUpdatedAt(rs.getString("updated_at"));
                        a.setUpdatedByName(rs.getString("updated_by_name"));
                    } else {
                        a.setStatus(AttendanceStatus.BELUM_INPUT);
                    }
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat lembar presensi: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Menyimpan seluruh baris lembar presensi dalam satu transaksi atomik (UPSERT).
     * Baris yang sudah ada dan statusnya berubah dicatat ke audit_logs sebagai koreksi.
     *
     * @return jumlah baris yang disimpan
     */
    public int saveBatch(List<Attendance> rows, LocalDate date, Integer userId) {
        String selectOld = "SELECT id, status FROM attendances WHERE enrollment_id = ? AND attendance_date = ?";
        String upsert = "INSERT INTO attendances (enrollment_id, attendance_date, status, notes, updated_at, updated_by) "
                + "VALUES (?, ?, ?, ?, DATETIME('now', 'localtime'), ?) "
                + "ON CONFLICT(enrollment_id, attendance_date) DO UPDATE SET "
                + "status = excluded.status, notes = excluded.notes, "
                + "updated_at = excluded.updated_at, updated_by = excluded.updated_by";
        String audit = "INSERT INTO audit_logs (user_id, action_name, table_affected, record_id, change_details) "
                + "VALUES (?, 'KOREKSI_PRESENSI', 'attendances', ?, ?)";

        String dateText = date.toString();
        int saved = 0;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psOld = conn.prepareStatement(selectOld);
                 PreparedStatement psUpsert = conn.prepareStatement(upsert);
                 PreparedStatement psAudit = conn.prepareStatement(audit)) {

                for (Attendance row : rows) {
                    // Abaikan baris yang berstatus BELUM_INPUT (belum ditentukan)
                    if (row.getStatus() == AttendanceStatus.BELUM_INPUT) {
                        continue;
                    }

                    // 1. Ambil status lama (jika ada) untuk keperluan audit
                    Integer oldId = null;
                    String oldStatus = null;
                    psOld.setInt(1, row.getEnrollmentId());
                    psOld.setString(2, dateText);
                    try (ResultSet rs = psOld.executeQuery()) {
                        if (rs.next()) {
                            oldId = rs.getInt("id");
                            oldStatus = rs.getString("status");
                        }
                    }

                    // 2. Simpan / perbarui
                    String notes = row.getNotes() != null && !row.getNotes().isBlank() ? row.getNotes().trim() : null;
                    psUpsert.setInt(1, row.getEnrollmentId());
                    psUpsert.setString(2, dateText);
                    psUpsert.setString(3, row.getStatus().name());
                    psUpsert.setString(4, notes);
                    if (userId != null) psUpsert.setInt(5, userId);
                    else psUpsert.setNull(5, Types.INTEGER);
                    psUpsert.executeUpdate();
                    saved++;

                    // 3. Catat koreksi jika status berubah
                    if (oldId != null && !row.getStatus().name().equals(oldStatus)) {
                        if (userId != null) psAudit.setInt(1, userId);
                        else psAudit.setNull(1, Types.INTEGER);
                        psAudit.setInt(2, oldId);
                        psAudit.setString(3, String.format("Siswa %s (%s) tanggal %s: %s -> %s",
                                row.getStudentName(), row.getStudentNis(), dateText,
                                oldStatus, row.getStatus().name()));
                        psAudit.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan presensi: " + e.getMessage(), e);
        }
        return saved;
    }

    /**
     * Rekap H/S/I/A per siswa AKTIF di suatu kelas dalam rentang tanggal (inklusif).
     */
    public List<AttendanceSummary> getRecapByClass(int classId, int academicYearId, LocalDate from, LocalDate to) {
        String sql = "SELECT s.id, s.nis, s.full_name, "
                + "SUM(CASE WHEN a.status = 'HADIR' THEN 1 ELSE 0 END) AS hadir, "
                + "SUM(CASE WHEN a.status = 'SAKIT' THEN 1 ELSE 0 END) AS sakit, "
                + "SUM(CASE WHEN a.status = 'IZIN'  THEN 1 ELSE 0 END) AS izin, "
                + "SUM(CASE WHEN a.status = 'ALPA'  THEN 1 ELSE 0 END) AS alpa "
                + "FROM class_enrollments ce "
                + "JOIN students s ON s.id = ce.student_id "
                + "LEFT JOIN attendances a ON a.enrollment_id = ce.id "
                + "    AND a.attendance_date BETWEEN ? AND ? "
                + "WHERE ce.class_id = ? AND ce.academic_year_id = ? AND s.status = 'AKTIF' "
                + "GROUP BY s.id, s.nis, s.full_name "
                + "ORDER BY s.full_name ASC";

        List<AttendanceSummary> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            ps.setInt(3, classId);
            ps.setInt(4, academicYearId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AttendanceSummary sum = new AttendanceSummary();
                    sum.setStudentId(rs.getInt("id"));
                    sum.setStudentNis(rs.getString("nis"));
                    sum.setStudentName(rs.getString("full_name"));
                    sum.setHadir(rs.getInt("hadir"));
                    sum.setSakit(rs.getInt("sakit"));
                    sum.setIzin(rs.getInt("izin"));
                    sum.setAlpa(rs.getInt("alpa"));
                    list.add(sum);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat rekap presensi: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Statistik alpa per siswa dalam satu tahun ajaran/semester untuk deteksi peringatan dini.
     *
     * @return map studentId -> int[]{totalAlpa, alpaBeruntunTerpanjang}
     *         (beruntun dihitung berdasarkan urutan hari yang tercatat presensinya)
     */
    public Map<Integer, int[]> getAlpaStatsByClass(int classId, int academicYearId) {
        String sql = "SELECT ce.student_id, a.status "
                + "FROM attendances a "
                + "JOIN class_enrollments ce ON ce.id = a.enrollment_id "
                + "WHERE ce.class_id = ? AND ce.academic_year_id = ? "
                + "ORDER BY ce.student_id ASC, a.attendance_date ASC";

        Map<Integer, int[]> result = new HashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, academicYearId);
            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, Integer> currentRun = new HashMap<>();
                while (rs.next()) {
                    int studentId = rs.getInt("student_id");
                    boolean alpa = AttendanceStatus.ALPA.name().equals(rs.getString("status"));
                    int[] stat = result.computeIfAbsent(studentId, k -> new int[2]);
                    int run = alpa ? currentRun.getOrDefault(studentId, 0) + 1 : 0;
                    currentRun.put(studentId, run);
                    if (alpa) stat[0]++;
                    stat[1] = Math.max(stat[1], run);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung statistik alpa: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * ID kelas yang diampu sebagai wali kelas oleh pengguna (melalui teachers.user_id).
     */
    public Set<Integer> findHomeroomClassIds(int userId) {
        String sql = "SELECT c.id FROM classes c "
                + "JOIN teachers t ON t.id = c.homeroom_teacher_id "
                + "WHERE t.user_id = ?";
        Set<Integer> ids = new HashSet<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat kelas binaan wali kelas: " + e.getMessage(), e);
        }
        return ids;
    }

    /**
     * Membaca pengaturan numerik dari system_settings; mengembalikan nilai default jika tidak ada/invalid.
     */
    public int getIntSetting(String key, int defaultValue) {
        String sql = "SELECT setting_value FROM system_settings WHERE setting_key = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Integer.parseInt(rs.getString(1).trim());
            }
        } catch (SQLException | NumberFormatException e) {
            return defaultValue;
        }
        return defaultValue;
    }

    /**
     * Riwayat presensi harian seorang siswa pada tahun ajaran berjalan (untuk Portal Siswa).
     */
    public List<Attendance> findByStudent(int studentId, int academicYearId) {
        String sql = "SELECT a.id AS attendance_id, ce.id AS enrollment_id, s.id AS student_id, "
                + "s.nis, s.full_name, s.gender, a.attendance_date, a.status, a.notes, a.updated_at, "
                + "COALESCE(NULLIF(u.full_name, ''), u.username) AS updated_by_name "
                + "FROM attendances a "
                + "JOIN class_enrollments ce ON ce.id = a.enrollment_id "
                + "JOIN students s ON s.id = ce.student_id "
                + "LEFT JOIN users u ON u.id = a.updated_by "
                + "WHERE ce.student_id = ? ";
        if (academicYearId > 0) {
            sql += "AND ce.academic_year_id = ? ";
        }
        sql += "ORDER BY a.attendance_date DESC";

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (academicYearId > 0) {
                ps.setInt(2, academicYearId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setId(rs.getInt("attendance_id"));
                    a.setEnrollmentId(rs.getInt("enrollment_id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setStudentNis(rs.getString("nis"));
                    a.setStudentName(rs.getString("full_name"));
                    a.setGender(rs.getString("gender"));
                    String dt = rs.getString("attendance_date");
                    if (dt != null && !dt.isBlank()) {
                        try {
                            a.setAttendanceDate(LocalDate.parse(dt));
                        } catch (Exception ignored) {
                        }
                    }
                    a.setStatus(AttendanceStatus.fromString(rs.getString("status")));
                    a.setNotes(rs.getString("notes"));
                    a.setUpdatedAt(rs.getString("updated_at"));
                    a.setUpdatedByName(rs.getString("updated_by_name"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat riwayat presensi siswa: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Ringkasan rekapitulasi kehadiran seorang siswa pada tahun ajaran berjalan.
     */
    public AttendanceSummary getSummaryByStudent(int studentId, int academicYearId) {
        String sql = "SELECT s.id, s.nis, s.full_name, "
                + "COALESCE(SUM(CASE WHEN a.status = 'HADIR' THEN 1 ELSE 0 END), 0) AS hadir, "
                + "COALESCE(SUM(CASE WHEN a.status = 'SAKIT' THEN 1 ELSE 0 END), 0) AS sakit, "
                + "COALESCE(SUM(CASE WHEN a.status = 'IZIN'  THEN 1 ELSE 0 END), 0) AS izin, "
                + "COALESCE(SUM(CASE WHEN a.status = 'ALPA'  THEN 1 ELSE 0 END), 0) AS alpa "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON ce.student_id = s.id "
                + (academicYearId > 0 ? "AND ce.academic_year_id = ? " : "")
                + "LEFT JOIN attendances a ON a.enrollment_id = ce.id "
                + "WHERE s.id = ? "
                + "GROUP BY s.id, s.nis, s.full_name";

        AttendanceSummary sum = new AttendanceSummary();
        sum.setStudentId(studentId);
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (academicYearId > 0) {
                ps.setInt(idx++, academicYearId);
            }
            ps.setInt(idx, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sum.setStudentId(rs.getInt("id"));
                    sum.setStudentNis(rs.getString("nis"));
                    sum.setStudentName(rs.getString("full_name"));
                    sum.setHadir(rs.getInt("hadir"));
                    sum.setSakit(rs.getInt("sakit"));
                    sum.setIzin(rs.getInt("izin"));
                    sum.setAlpa(rs.getInt("alpa"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat ringkasan presensi siswa: " + e.getMessage(), e);
        }
        return sum;
    }
}
