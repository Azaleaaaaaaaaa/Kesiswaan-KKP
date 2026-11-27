package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk transaksi kotak aspirasi dan masukan siswa/guru (tabel feedbacks).
 */
public class FeedbackDao {

    private static final String BASE_SELECT =
            "SELECT f.id, f.student_id, f.sender_user_id, f.sender_role, "
            + "COALESCE(s.nis, t.nip, u.username, '-') AS sender_identity_number, "
            + "COALESCE(s.full_name, t.full_name, u.full_name, u.username, 'Anonim') AS sender_display_name, "
            + "s.nis AS student_nis, s.full_name AS student_name, "
            + "COALESCE(c.class_name, '-') AS class_name, "
            + "f.category_id, fc.name AS category_name, fc.default_target_role, "
            + "f.subject, f.content, f.status, f.is_hidden, f.created_at, "
            + "(SELECT COUNT(*) FROM feedback_responses fr WHERE fr.feedback_id = f.id) AS response_count, "
            + "(SELECT fr.response_text FROM feedback_responses fr WHERE fr.feedback_id = f.id ORDER BY fr.id DESC LIMIT 1) AS latest_response_text, "
            + "(SELECT COALESCE(NULLIF(ur.full_name, ''), ur.username) FROM feedback_responses fr "
            + " JOIN users ur ON ur.id = fr.responder_user_id WHERE fr.feedback_id = f.id ORDER BY fr.id DESC LIMIT 1) AS latest_responder_name "
            + "FROM feedbacks f "
            + "LEFT JOIN students s ON f.student_id = s.id "
            + "LEFT JOIN users u ON f.sender_user_id = u.id "
            + "LEFT JOIN teachers t ON (u.username = t.nip OR u.id = t.user_id) "
            + "JOIN feedback_categories fc ON f.category_id = fc.id "
            + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
            + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
            + "LEFT JOIN classes c ON ce.class_id = c.id ";

    public int insert(Feedback f) {
        String sql = "INSERT INTO feedbacks (student_id, sender_user_id, sender_role, category_id, subject, content, status, is_hidden) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (f.getStudentId() > 0) {
                ps.setInt(1, f.getStudentId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            if (f.getSenderUserId() != null && f.getSenderUserId() > 0) {
                ps.setInt(2, f.getSenderUserId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, f.getSenderRole() != null ? f.getSenderRole() : "SISWA");
            ps.setInt(4, f.getCategoryId());
            ps.setString(5, f.getSubject().trim());
            ps.setString(6, f.getContent().trim());
            ps.setString(7, f.getStatus() != null ? f.getStatus().name() : FeedbackStatus.BARU.name());
            ps.setInt(8, f.isHidden() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    f.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan aspirasi: " + e.getMessage(), e);
        }
        return 0;
    }

    public Feedback findById(int id) {
        String sql = BASE_SELECT + "WHERE f.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat detail aspirasi ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    public List<Feedback> findAll(Integer categoryId,
                                  String status,
                                  String keyword,
                                  String startDate,
                                  String endDate,
                                  boolean includeHidden) {
        return findFeedbacks(categoryId, status, keyword, startDate, endDate, includeHidden, null, null, null, null);
    }

    public List<Feedback> findFeedbacks(Integer categoryId,
                                        String status,
                                        String keyword,
                                        String startDate,
                                        String endDate,
                                        boolean includeHidden,
                                        String senderType,
                                        Integer senderUserId,
                                        Integer homeroomClassId,
                                        Role defaultTargetRole) {
        List<Feedback> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (!includeHidden) {
            sql.append("AND f.is_hidden = 0 ");
        }

        if ("SISWA".equalsIgnoreCase(senderType)) {
            sql.append("AND (f.sender_role = 'SISWA' OR (f.sender_role IS NULL AND f.student_id IS NOT NULL)) ");
        } else if ("TEACHER".equalsIgnoreCase(senderType)) {
            sql.append("AND (f.sender_role != 'SISWA' AND f.student_id IS NULL) ");
        }

        if (senderUserId != null && senderUserId > 0) {
            sql.append("AND f.sender_user_id = ? ");
            params.add(senderUserId);
        }

        if (homeroomClassId != null && homeroomClassId > 0) {
            sql.append("AND (c.id = ? OR fc.default_target_role = 'WALI_KELAS') ");
            params.add(homeroomClassId);
        }

        if (defaultTargetRole != null) {
            sql.append("AND fc.default_target_role = ? ");
            params.add(defaultTargetRole.name());
        }

        if (categoryId != null && categoryId > 0) {
            sql.append("AND f.category_id = ? ");
            params.add(categoryId);
        }

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("SEMUA")) {
            sql.append("AND f.status = ? ");
            params.add(status.trim().toUpperCase());
        }

        if (keyword != null && !keyword.isBlank()) {
            String k = "%" + keyword.trim() + "%";
            sql.append("AND (f.subject LIKE ? OR f.content LIKE ? OR s.full_name LIKE ? OR s.nis LIKE ? OR t.full_name LIKE ? OR t.nip LIKE ?) ");
            params.add(k);
            params.add(k);
            params.add(k);
            params.add(k);
            params.add(k);
            params.add(k);
        }

        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND SUBSTR(f.created_at, 1, 10) >= ? ");
            params.add(startDate.trim());
        }

        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND SUBSTR(f.created_at, 1, 10) <= ? ");
            params.add(endDate.trim());
        }

        sql.append("ORDER BY f.created_at DESC, f.id DESC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar aspirasi: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Feedback> findByStudentId(int studentId) {
        List<Feedback> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE f.student_id = ? AND f.is_hidden = 0 ORDER BY f.created_at DESC, f.id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat aspirasi siswa: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Feedback> findBySenderUserId(int senderUserId) {
        List<Feedback> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE f.sender_user_id = ? AND f.is_hidden = 0 ORDER BY f.created_at DESC, f.id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, senderUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat aspirasi pengirim: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updateStatus(int feedbackId, FeedbackStatus status) {
        String sql = "UPDATE feedbacks SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, feedbackId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status aspirasi: " + e.getMessage(), e);
        }
    }

    public boolean setHidden(int feedbackId, boolean hidden) {
        String sql = "UPDATE feedbacks SET is_hidden = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hidden ? 1 : 0);
            ps.setInt(2, feedbackId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status moderasi aspirasi: " + e.getMessage(), e);
        }
    }

    public int countUnread() {
        return countUnreadBySenderType(null);
    }

    public int countUnreadBySenderType(String senderType) {
        String sql;
        if ("SISWA".equalsIgnoreCase(senderType)) {
            sql = "SELECT COUNT(*) FROM feedbacks WHERE status = 'BARU' AND is_hidden = 0 AND (sender_role = 'SISWA' OR student_id IS NOT NULL)";
        } else if ("TEACHER".equalsIgnoreCase(senderType)) {
            sql = "SELECT COUNT(*) FROM feedbacks WHERE status = 'BARU' AND is_hidden = 0 AND (sender_role != 'SISWA' AND student_id IS NULL)";
        } else {
            sql = "SELECT COUNT(*) FROM feedbacks WHERE status = 'BARU' AND is_hidden = 0";
        }
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            return 0;
        }
        return 0;
    }

    private Feedback mapRow(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setId(rs.getInt("id"));
        f.setStudentId(rs.getInt("student_id"));
        int senderUid = rs.getInt("sender_user_id");
        if (!rs.wasNull()) {
            f.setSenderUserId(senderUid);
        }
        f.setSenderRole(rs.getString("sender_role") != null ? rs.getString("sender_role") : "SISWA");
        f.setSenderIdentityNumber(rs.getString("sender_identity_number"));
        f.setSenderDisplayName(rs.getString("sender_display_name"));

        f.setStudentNis(rs.getString("student_nis") != null ? rs.getString("student_nis") : "-");
        f.setStudentName(rs.getString("student_name") != null ? rs.getString("student_name") : rs.getString("sender_display_name"));
        f.setClassName(rs.getString("class_name") != null ? rs.getString("class_name") : "-");
        f.setCategoryId(rs.getInt("category_id"));
        f.setCategoryName(rs.getString("category_name"));
        String roleStr = rs.getString("default_target_role");
        try {
            f.setDefaultTargetRole(Role.fromString(roleStr));
        } catch (Exception e) {
            f.setDefaultTargetRole(Role.ADMIN);
        }
        f.setSubject(rs.getString("subject"));
        f.setContent(rs.getString("content"));
        f.setStatus(FeedbackStatus.fromString(rs.getString("status")));
        f.setHidden(rs.getInt("is_hidden") == 1);
        f.setCreatedAt(rs.getString("created_at"));
        f.setResponseCount(rs.getInt("response_count"));
        f.setLatestResponseText(rs.getString("latest_response_text"));
        f.setLatestResponderName(rs.getString("latest_responder_name"));
        return f;
    }
}
