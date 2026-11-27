package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingSession;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk sesi bimbingan konseling privat Guru BK.
 */
public class CounselingDao {

    public int insertCounseling(CounselingSession cs) {
        String sql = "INSERT INTO counselings (student_id, counselor_teacher_id, session_date, "
                + "problem_category, discussion_summary, action_plan, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cs.getStudentId());
            ps.setInt(2, cs.getCounselorTeacherId());
            ps.setString(3, cs.getSessionDate());
            ps.setString(4, cs.getProblemCategory());
            ps.setString(5, cs.getDiscussionSummary());
            ps.setString(6, cs.getActionPlan());
            ps.setString(7, cs.getStatus() != null ? cs.getStatus().name() : CounselingStatus.BARU.name());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    cs.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan sesi konseling BK: " + e.getMessage(), e);
        }
        return 0;
    }

    public boolean updateCounseling(CounselingSession cs) {
        String sql = "UPDATE counselings SET session_date = ?, problem_category = ?, "
                + "discussion_summary = ?, action_plan = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cs.getSessionDate());
            ps.setString(2, cs.getProblemCategory());
            ps.setString(3, cs.getDiscussionSummary());
            ps.setString(4, cs.getActionPlan());
            ps.setString(5, cs.getStatus() != null ? cs.getStatus().name() : CounselingStatus.PROSES.name());
            ps.setInt(6, cs.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui sesi konseling BK: " + e.getMessage(), e);
        }
    }

    public boolean deleteCounseling(int id) {
        String sql = "DELETE FROM counselings WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus sesi konseling BK: " + e.getMessage(), e);
        }
    }

    public List<CounselingSession> findAllSessions(Integer studentId, String status, String startDate, String endDate) {
        List<CounselingSession> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.id, c.student_id, s.nis, s.full_name AS student_name, "
                        + "cl.class_name, c.counselor_teacher_id, t.full_name AS counselor_name, "
                        + "c.session_date, c.problem_category, c.discussion_summary, c.action_plan, c.status "
                        + "FROM counselings c "
                        + "JOIN students s ON c.student_id = s.id "
                        + "JOIN teachers t ON c.counselor_teacher_id = t.id "
                        + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                        + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                        + "LEFT JOIN classes cl ON ce.class_id = cl.id "
                        + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (studentId != null && studentId > 0) {
            sql.append("AND c.student_id = ? ");
            params.add(studentId);
        }

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("SEMUA")) {
            sql.append("AND c.status = ? ");
            params.add(status.toUpperCase().trim());
        }

        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND c.session_date >= ? ");
            params.add(startDate);
        }

        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND c.session_date <= ? ");
            params.add(endDate);
        }

        sql.append("ORDER BY c.session_date DESC, c.id DESC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CounselingSession cs = new CounselingSession();
                    cs.setId(rs.getInt("id"));
                    cs.setStudentId(rs.getInt("student_id"));
                    cs.setStudentNis(rs.getString("nis"));
                    cs.setStudentName(rs.getString("student_name"));
                    cs.setClassName(rs.getString("class_name") != null ? rs.getString("class_name") : "-");
                    cs.setCounselorTeacherId(rs.getInt("counselor_teacher_id"));
                    cs.setCounselorName(rs.getString("counselor_name"));
                    cs.setSessionDate(rs.getString("session_date"));
                    cs.setProblemCategory(rs.getString("problem_category"));
                    cs.setDiscussionSummary(rs.getString("discussion_summary"));
                    cs.setActionPlan(rs.getString("action_plan"));
                    cs.setStatus(CounselingStatus.fromString(rs.getString("status")));
                    list.add(cs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil sesi konseling BK: " + e.getMessage(), e);
        }
        return list;
    }

    public int countActiveCases() {
        String sql = "SELECT COUNT(*) FROM counselings WHERE status IN ('BARU', 'PROSES')";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung kasus aktif BK: " + e.getMessage(), e);
        }
        return 0;
    }
}
