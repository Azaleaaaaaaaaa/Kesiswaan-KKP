package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDao {

    public List<Teacher> findAll() {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT t.id, t.user_id, t.nip, t.full_name, t.gender, t.phone_number, t.is_counselor, u.role AS user_role "
                + "FROM teachers t LEFT JOIN users u ON t.user_id = u.id ORDER BY t.full_name ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data guru: " + e.getMessage(), e);
        }
        return list;
    }

    public Teacher findById(int id) {
        String sql = "SELECT t.id, t.user_id, t.nip, t.full_name, t.gender, t.phone_number, t.is_counselor, u.role AS user_role "
                + "FROM teachers t LEFT JOIN users u ON t.user_id = u.id WHERE t.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari guru berdasarkan ID: " + e.getMessage(), e);
        }
        return null;
    }

    public Teacher findByNip(String nip) {
        if (nip == null || nip.isBlank()) return null;
        String sql = "SELECT t.id, t.user_id, t.nip, t.full_name, t.gender, t.phone_number, t.is_counselor, u.role AS user_role "
                + "FROM teachers t LEFT JOIN users u ON t.user_id = u.id WHERE t.nip = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nip.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari guru berdasarkan NIP: " + e.getMessage(), e);
        }
        return null;
    }

    public Teacher findByUserId(int userId) {
        String sql = "SELECT t.id, t.user_id, t.nip, t.full_name, t.gender, t.phone_number, t.is_counselor, u.role AS user_role "
                + "FROM teachers t LEFT JOIN users u ON t.user_id = u.id WHERE t.user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari guru berdasarkan User ID: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean create(Teacher teacher) {
        String sql = "INSERT INTO teachers (user_id, nip, full_name, gender, phone_number, is_counselor) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (teacher.getUserId() != null) ps.setInt(1, teacher.getUserId());
            else ps.setNull(1, Types.INTEGER);

            ps.setString(2, teacher.getNip() != null && !teacher.getNip().isBlank() ? teacher.getNip().trim() : null);
            ps.setString(3, teacher.getFullName().trim());
            ps.setString(4, teacher.getGender());
            ps.setString(5, teacher.getPhoneNumber());
            ps.setInt(6, teacher.isCounselor() ? 1 : 0);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) teacher.setId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambahkan data guru: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean update(Teacher teacher) {
        String sql = "UPDATE teachers SET nip = ?, full_name = ?, gender = ?, phone_number = ?, is_counselor = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacher.getNip() != null && !teacher.getNip().isBlank() ? teacher.getNip().trim() : null);
            ps.setString(2, teacher.getFullName().trim());
            ps.setString(3, teacher.getGender());
            ps.setString(4, teacher.getPhoneNumber());
            ps.setInt(5, teacher.isCounselor() ? 1 : 0);
            ps.setInt(6, teacher.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data guru: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM teachers WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data guru: " + e.getMessage(), e);
        }
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM teachers";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung total guru: " + e.getMessage(), e);
        }
        return 0;
    }

    public boolean updateUserId(int teacherId, int userId) {
        if (teacherId <= 0 || userId <= 0) return false;
        String sql = "UPDATE teachers SET user_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, teacherId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui User ID guru: " + e.getMessage(), e);
        }
    }

    private Teacher mapResultSet(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        Teacher t = new Teacher(
                rs.getInt("id"),
                rs.wasNull() ? null : userId,
                rs.getString("nip"),
                rs.getString("full_name"),
                rs.getString("gender"),
                rs.getString("phone_number"),
                rs.getInt("is_counselor") == 1
        );
        try {
            String roleStr = rs.getString("user_role");
            if (roleStr != null && !roleStr.isBlank()) {
                t.setUserRole(Role.fromString(roleStr));
            }
        } catch (SQLException ignored) {
        }
        return t;
    }
}
