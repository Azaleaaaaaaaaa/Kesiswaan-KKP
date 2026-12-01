package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.model.ViolationType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk master jenis pelanggaran dan transaksi kejadian pelanggaran siswa.
 */
public class ViolationDao {

    // ==========================================
    // 1. MASTER JENIS PELANGGARAN
    // ==========================================

    public List<ViolationType> findAllTypes() {
        List<ViolationType> list = new ArrayList<>();
        String sql = "SELECT id, name, points, severity_level, category FROM violation_types ORDER BY points ASC, id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ViolationType vt = new ViolationType();
                vt.setId(rs.getInt("id"));
                vt.setName(rs.getString("name"));
                vt.setPoints(rs.getInt("points"));
                vt.setSeverityLevel(SeverityLevel.fromString(rs.getString("severity_level")));
                vt.setCategory(rs.getString("category"));
                list.add(vt);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil master jenis pelanggaran: " + e.getMessage(), e);
        }
        return list;
    }

    public ViolationType findTypeById(int id) {
        String sql = "SELECT id, name, points, severity_level, category FROM violation_types WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ViolationType vt = new ViolationType();
                    vt.setId(rs.getInt("id"));
                    vt.setName(rs.getString("name"));
                    vt.setPoints(rs.getInt("points"));
                    vt.setSeverityLevel(SeverityLevel.fromString(rs.getString("severity_level")));
                    vt.setCategory(rs.getString("category"));
                    return vt;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil jenis pelanggaran ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    public int saveType(ViolationType type) {
        if (type.getId() > 0) {
            String sql = "UPDATE violation_types SET name = ?, points = ?, severity_level = ?, category = ? WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, type.getName());
                ps.setInt(2, type.getPoints());
                ps.setString(3, type.getSeverityLevel().name());
                ps.setString(4, type.getCategory());
                ps.setInt(5, type.getId());
                ps.executeUpdate();
                return type.getId();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal memperbarui jenis pelanggaran: " + e.getMessage(), e);
            }
        } else {
            String sql = "INSERT INTO violation_types (name, points, severity_level, category) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, type.getName());
                ps.setInt(2, type.getPoints());
                ps.setString(3, type.getSeverityLevel().name());
                ps.setString(4, type.getCategory());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        type.setId(id);
                        return id;
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menambah jenis pelanggaran: " + e.getMessage(), e);
            }
        }
        return 0;
    }

    public boolean deleteType(int id) {
        String sql = "DELETE FROM violation_types WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus jenis pelanggaran: " + e.getMessage(), e);
        }
    }

    // ==========================================
    // 2. TRANSAKSI PELANGGARAN SISWA
    // ==========================================

    public int insertViolation(Violation v) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return insertViolation(conn, v);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan transaksi pelanggaran: " + e.getMessage(), e);
        }
    }

    public int insertViolation(Connection conn, Violation v) throws SQLException {
        String sql = "INSERT INTO violations (student_id, violation_type_id, reported_by_teacher_id, reported_by_user_id, "
                + "academic_year_id, incident_date, incident_time, evidence_photo_path, description) "
                + "VALUES (?, ?, ?, (SELECT id FROM users WHERE id = ?), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getStudentId());
            ps.setInt(2, v.getViolationTypeId());
            if (v.getReportedByTeacherId() != null && v.getReportedByTeacherId() > 0) {
                ps.setInt(3, v.getReportedByTeacherId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            if (v.getReportedByUserId() != null && v.getReportedByUserId() > 0) {
                ps.setInt(4, v.getReportedByUserId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, v.getAcademicYearId());
            ps.setString(6, v.getIncidentDate());
            ps.setString(7, v.getIncidentTime() != null ? v.getIncidentTime() : "07:00");
            ps.setString(8, v.getEvidencePhotoPath());
            ps.setString(9, v.getDescription());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    v.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public boolean deleteViolation(int id) {
        String sql = "DELETE FROM violations WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data pelanggaran: " + e.getMessage(), e);
        }
    }

    public List<Violation> findAllViolations(Integer classId, String search, String startDate, String endDate) {
        return findAllViolations(classId, search, startDate, endDate, null);
    }

    public List<Violation> findAllViolations(Integer classId, String search, String startDate, String endDate, Integer reporterTeacherId) {
        List<Violation> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT v.id, v.student_id, s.nis, s.full_name AS student_name, c.class_name, "
                        + "v.violation_type_id, vt.name AS violation_name, vt.points, vt.severity_level, "
                        + "v.reported_by_teacher_id, v.reported_by_user_id, "
                        + "COALESCE(NULLIF(t.full_name, ''), NULLIF(u.full_name, ''), u.username) AS reporter_name, "
                        + "v.academic_year_id, ay.year_name AS academic_year_name, "
                        + "v.incident_date, v.incident_time, v.evidence_photo_path, v.description, v.created_at, "
                        + "(SELECT sa.status FROM sanction_actions sa WHERE sa.violation_id = v.id ORDER BY sa.id DESC LIMIT 1) AS sanction_status "
                        + "FROM violations v "
                        + "JOIN students s ON v.student_id = s.id "
                        + "JOIN violation_types vt ON v.violation_type_id = vt.id "
                        + "LEFT JOIN teachers t ON v.reported_by_teacher_id = t.id "
                        + "LEFT JOIN users u ON v.reported_by_user_id = u.id "
                        + "LEFT JOIN academic_years ay ON v.academic_year_id = ay.id "
                        + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id AND (ce.academic_year_id = v.academic_year_id OR ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1)) "
                        + "LEFT JOIN classes c ON ce.class_id = c.id "
                        + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (classId != null && classId > 0) {
            sql.append("AND ce.class_id = ? ");
            params.add(classId);
        }

        if (reporterTeacherId != null) {
            sql.append("AND v.reported_by_teacher_id = ? ");
            params.add(reporterTeacherId);
        }

        if (search != null && !search.isBlank()) {
            String q = "%" + search.trim() + "%";
            sql.append("AND (s.full_name LIKE ? OR s.nis LIKE ? OR vt.name LIKE ?) ");
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND v.incident_date >= ? ");
            params.add(startDate);
        }

        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND v.incident_date <= ? ");
            params.add(endDate);
        }

        sql.append("ORDER BY v.incident_date DESC, v.incident_time DESC, v.id DESC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapViolation(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data pelanggaran: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Violation> findViolationsByStudent(int studentId, int academicYearId) {
        List<Violation> list = new ArrayList<>();
        String sql = "SELECT v.id, v.student_id, s.nis, s.full_name AS student_name, c.class_name, "
                + "v.violation_type_id, vt.name AS violation_name, vt.points, vt.severity_level, "
                + "v.reported_by_teacher_id, v.reported_by_user_id, "
                + "COALESCE(NULLIF(t.full_name, ''), NULLIF(u.full_name, ''), u.username) AS reporter_name, "
                + "v.academic_year_id, ay.year_name AS academic_year_name, "
                + "v.incident_date, v.incident_time, v.evidence_photo_path, v.description, v.created_at, "
                + "(SELECT sa.status FROM sanction_actions sa WHERE sa.violation_id = v.id ORDER BY sa.id DESC LIMIT 1) AS sanction_status "
                + "FROM violations v "
                + "JOIN students s ON v.student_id = s.id "
                + "JOIN violation_types vt ON v.violation_type_id = vt.id "
                + "LEFT JOIN teachers t ON v.reported_by_teacher_id = t.id "
                + "LEFT JOIN users u ON v.reported_by_user_id = u.id "
                + "LEFT JOIN academic_years ay ON v.academic_year_id = ay.id "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id AND (ce.academic_year_id = v.academic_year_id OR ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1)) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE v.student_id = ? ";

        if (academicYearId > 0) {
            sql += "AND (v.academic_year_id = ? OR v.academic_year_id = 0) ";
        }
        sql += "ORDER BY v.incident_date DESC, v.incident_time DESC, v.id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (academicYearId > 0) {
                ps.setInt(2, academicYearId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapViolation(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat pelanggaran siswa: " + e.getMessage(), e);
        }
        return list;
    }

    public int calculateStudentPoints(int studentId, int academicYearId) {
        String sql = "SELECT COALESCE(SUM(vt.points), 0) FROM violations v "
                + "JOIN violation_types vt ON v.violation_type_id = vt.id "
                + "WHERE v.student_id = ? ";
        if (academicYearId > 0) {
            sql += "AND (v.academic_year_id = ? OR v.academic_year_id = 0) ";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (academicYearId > 0) {
                ps.setInt(2, academicYearId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung poin siswa: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<StudentDisciplineSummary> getDisciplineSummaries(Integer classId, int academicYearId) {
        int targetAy = academicYearId > 0 ? academicYearId : 1;
        List<StudentDisciplineSummary> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.id AS student_id, s.nis, s.full_name AS student_name, "
                        + "c.id AS class_id, c.class_name, "
                        + "COUNT(v.id) AS total_violations, "
                        + "COALESCE(SUM(vt.points), 0) AS total_points, "
                        + "MAX(v.incident_date) AS last_incident_date, "
                        + "SUM(CASE WHEN v.id IS NULL THEN 0 "
                        + "         WHEN (SELECT sa.status FROM sanction_actions sa WHERE sa.violation_id = v.id ORDER BY sa.id DESC LIMIT 1) = 'SELESAI' THEN 0 "
                        + "         ELSE 1 END) AS unhandled_violations "
                        + "FROM students s "
                        + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                        + "    AND (ce.academic_year_id = ? OR ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1)) "
                        + "LEFT JOIN classes c ON ce.class_id = c.id "
                        + "LEFT JOIN violations v ON s.id = v.student_id "
                        + "    AND (v.academic_year_id = ? OR v.academic_year_id = 0 OR v.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1)) "
                        + "LEFT JOIN violation_types vt ON v.violation_type_id = vt.id "
                        + "WHERE s.status = 'AKTIF' "
        );

        List<Object> params = new ArrayList<>();
        params.add(targetAy);
        params.add(targetAy);

        if (classId != null && classId > 0) {
            sql.append("AND ce.class_id = ? ");
            params.add(classId);
        }

        sql.append("GROUP BY s.id, s.nis, s.full_name, c.id, c.class_name ");
        sql.append("ORDER BY total_points DESC, s.full_name ASC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentDisciplineSummary s = new StudentDisciplineSummary();
                    s.setStudentId(rs.getInt("student_id"));
                    s.setNis(rs.getString("nis"));
                    s.setStudentName(rs.getString("student_name"));
                    s.setClassId(rs.getInt("class_id"));
                    s.setClassName(rs.getString("class_name") != null ? rs.getString("class_name") : "-");
                    s.setTotalViolations(rs.getInt("total_violations"));
                    s.setTotalPoints(rs.getInt("total_points"));
                    s.setLastIncidentDate(rs.getString("last_incident_date"));
                    s.setUnhandledViolations(rs.getInt("unhandled_violations"));
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil ringkasan kedisiplinan: " + e.getMessage(), e);
        }
        return list;
    }

    private Violation mapViolation(ResultSet rs) throws SQLException {
        Violation v = new Violation();
        v.setId(rs.getInt("id"));
        v.setStudentId(rs.getInt("student_id"));
        v.setStudentNis(rs.getString("nis"));
        v.setStudentName(rs.getString("student_name"));
        v.setClassName(rs.getString("class_name") != null ? rs.getString("class_name") : "-");
        v.setViolationTypeId(rs.getInt("violation_type_id"));
        v.setViolationName(rs.getString("violation_name"));
        v.setPoints(rs.getInt("points"));
        v.setSeverityLevel(SeverityLevel.fromString(rs.getString("severity_level")));
        int repId = rs.getInt("reported_by_teacher_id");
        if (!rs.wasNull()) {
            v.setReportedByTeacherId(repId);
        }
        int repUserId = rs.getInt("reported_by_user_id");
        if (!rs.wasNull()) {
            v.setReportedByUserId(repUserId);
        }
        v.setReporterName(rs.getString("reporter_name") != null ? rs.getString("reporter_name") : "Staf Kesiswaan");
        v.setAcademicYearId(rs.getInt("academic_year_id"));
        v.setAcademicYearName(rs.getString("academic_year_name"));
        v.setIncidentDate(rs.getString("incident_date"));
        v.setIncidentTime(rs.getString("incident_time") != null ? rs.getString("incident_time") : "07:00");
        v.setEvidencePhotoPath(rs.getString("evidence_photo_path"));
        v.setDescription(rs.getString("description"));
        v.setCreatedAt(rs.getString("created_at"));
        String st = rs.getString("sanction_status");
        v.setSanctionStatus(st != null ? SanctionStatus.fromString(st) : SanctionStatus.PROSES);
        return v;
    }
}
