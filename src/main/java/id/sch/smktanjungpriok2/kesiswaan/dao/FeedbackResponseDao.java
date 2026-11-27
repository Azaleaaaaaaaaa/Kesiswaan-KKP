package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackResponse;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tanggapan tertulis resmi atas aspirasi siswa (tabel feedback_responses).
 */
public class FeedbackResponseDao {

    public int insert(FeedbackResponse response) {
        String sql = "INSERT INTO feedback_responses (feedback_id, responder_user_id, response_text) "
                + "VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, response.getFeedbackId());
            ps.setInt(2, response.getResponderUserId());
            ps.setString(3, response.getResponseText().trim());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    response.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan tanggapan resmi aspirasi: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<FeedbackResponse> findByFeedbackId(int feedbackId) {
        List<FeedbackResponse> list = new ArrayList<>();
        String sql = "SELECT fr.id, fr.feedback_id, fr.responder_user_id, "
                + "COALESCE(NULLIF(u.full_name, ''), u.username) AS responder_name, "
                + "u.role AS responder_role, fr.response_text, fr.created_at "
                + "FROM feedback_responses fr "
                + "JOIN users u ON fr.responder_user_id = u.id "
                + "WHERE fr.feedback_id = ? "
                + "ORDER BY fr.created_at ASC, fr.id ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, feedbackId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FeedbackResponse r = new FeedbackResponse();
                    r.setId(rs.getInt("id"));
                    r.setFeedbackId(rs.getInt("feedback_id"));
                    r.setResponderUserId(rs.getInt("responder_user_id"));
                    r.setResponderName(rs.getString("responder_name"));
                    String roleStr = rs.getString("responder_role");
                    try {
                        r.setResponderRole(Role.fromString(roleStr));
                    } catch (Exception ignored) {
                    }
                    r.setResponseText(rs.getString("response_text"));
                    r.setCreatedAt(rs.getString("created_at"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat tanggapan aspirasi: " + e.getMessage(), e);
        }
        return list;
    }
}
