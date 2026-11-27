package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk pengelolaan master kategori aspirasi siswa (tabel feedback_categories).
 */
public class FeedbackCategoryDao {

    public List<FeedbackCategory> findAll() {
        ensureDefaultsIfEmpty();
        List<FeedbackCategory> list = new ArrayList<>();
        String sql = "SELECT id, name, default_target_role FROM feedback_categories ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar kategori aspirasi: " + e.getMessage(), e);
        }
        return list;
    }

    public FeedbackCategory findById(int id) {
        String sql = "SELECT id, name, default_target_role FROM feedback_categories WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kategori aspirasi ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    public int save(FeedbackCategory category) {
        String targetRoleStr = category.getDefaultTargetRole() != null
                ? category.getDefaultTargetRole().name()
                : Role.ADMIN.name();
        if (category.getId() > 0) {
            String sql = "UPDATE feedback_categories SET name = ?, default_target_role = ? WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, category.getName().trim());
                ps.setString(2, targetRoleStr);
                ps.setInt(3, category.getId());
                ps.executeUpdate();
                return category.getId();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal memperbarui kategori aspirasi: " + e.getMessage(), e);
            }
        } else {
            String sql = "INSERT INTO feedback_categories (name, default_target_role) VALUES (?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, category.getName().trim());
                ps.setString(2, targetRoleStr);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        category.setId(id);
                        return id;
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menambah kategori aspirasi: " + e.getMessage(), e);
            }
        }
        return 0;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM feedback_categories WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus kategori aspirasi: " + e.getMessage(), e);
        }
    }

    private void ensureDefaultsIfEmpty() {
        String countSql = "SELECT COUNT(*) FROM feedback_categories";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT OR IGNORE INTO feedback_categories (id, name, default_target_role) VALUES "
                        + "(1, 'Bimbingan, Konseling & Pribadi', 'GURU_BK'), "
                        + "(2, 'Kedisiplinan & Kelas', 'WALI_KELAS'), "
                        + "(3, 'Fasilitas & Layanan Sekolah', 'ADMIN')");
            }
        } catch (SQLException ignored) {
        }
    }

    private FeedbackCategory mapRow(ResultSet rs) throws SQLException {
        FeedbackCategory fc = new FeedbackCategory();
        fc.setId(rs.getInt("id"));
        fc.setName(rs.getString("name"));
        String roleStr = rs.getString("default_target_role");
        try {
            fc.setDefaultTargetRole(Role.fromString(roleStr));
        } catch (Exception e) {
            fc.setDefaultTargetRole(Role.ADMIN);
        }
        return fc;
    }
}
