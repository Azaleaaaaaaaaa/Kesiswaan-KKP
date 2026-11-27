package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Department;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDao {

    public List<Department> findAll() {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT id, code, name FROM departments ORDER BY code ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data jurusan: " + e.getMessage(), e);
        }
        return list;
    }

    public Department findById(int id) {
        String sql = "SELECT id, code, name FROM departments WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari jurusan berdasarkan ID: " + e.getMessage(), e);
        }
        return null;
    }

    private Department mapResultSet(ResultSet rs) throws SQLException {
        return new Department(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("name")
        );
    }
}
