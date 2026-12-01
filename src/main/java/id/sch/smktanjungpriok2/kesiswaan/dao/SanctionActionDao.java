package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionAction;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk pencatatan sanksi dan tindakan tindak lanjut pelanggaran siswa.
 */
public class SanctionActionDao {

    public int insertSanction(SanctionAction sa) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return insertSanction(conn, sa);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencatat tindakan sanksi: " + e.getMessage(), e);
        }
    }

    public int insertSanction(Connection conn, SanctionAction sa) throws SQLException {
        String sql = "INSERT INTO sanction_actions (violation_id, action_type, notes, status, follow_up_date, handled_by_teacher_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sa.getViolationId());
            ps.setString(2, sa.getActionType());
            ps.setString(3, sa.getNotes());
            ps.setString(4, sa.getStatus() != null ? sa.getStatus().name() : SanctionStatus.PROSES.name());
            ps.setString(5, sa.getFollowUpDate());
            if (sa.getHandledByTeacherId() != null && sa.getHandledByTeacherId() > 0) {
                ps.setInt(6, sa.getHandledByTeacherId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    sa.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public List<SanctionAction> findByViolationId(int violationId) {
        List<SanctionAction> list = new ArrayList<>();
        String sql = "SELECT sa.id, sa.violation_id, sa.action_type, sa.notes, sa.status, "
                + "sa.follow_up_date, sa.handled_by_teacher_id, t.full_name AS handler_name "
                + "FROM sanction_actions sa "
                + "LEFT JOIN teachers t ON sa.handled_by_teacher_id = t.id "
                + "WHERE sa.violation_id = ? "
                + "ORDER BY sa.id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, violationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SanctionAction sa = new SanctionAction();
                    sa.setId(rs.getInt("id"));
                    sa.setViolationId(rs.getInt("violation_id"));
                    sa.setActionType(rs.getString("action_type"));
                    sa.setNotes(rs.getString("notes"));
                    sa.setStatus(SanctionStatus.fromString(rs.getString("status")));
                    sa.setFollowUpDate(rs.getString("follow_up_date"));
                    int hId = rs.getInt("handled_by_teacher_id");
                    if (!rs.wasNull()) {
                        sa.setHandledByTeacherId(hId);
                    }
                    sa.setHandlerName(rs.getString("handler_name") != null ? rs.getString("handler_name") : "-");
                    list.add(sa);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat sanksi pelanggaran: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updateStatus(int sanctionId, SanctionStatus status, String notes, String followUpDate, Integer handledByTeacherId) {
        String sql = "UPDATE sanction_actions SET status = ?, notes = ?, follow_up_date = ?, handled_by_teacher_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status != null ? status.name() : SanctionStatus.PROSES.name());
            ps.setString(2, notes);
            ps.setString(3, followUpDate);
            if (handledByTeacherId != null && handledByTeacherId > 0) {
                ps.setInt(4, handledByTeacherId);
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, sanctionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status sanksi: " + e.getMessage(), e);
        }
    }
}
