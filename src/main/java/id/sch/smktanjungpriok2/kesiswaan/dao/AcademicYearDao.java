package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AcademicYearDao {

    public AcademicYear findActive() {
        String sql = "SELECT id, year_name, semester, is_active FROM academic_years WHERE is_active = 1 LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil tahun ajaran aktif: " + e.getMessage(), e);
        }
        return null;
    }

    public List<AcademicYear> findAll() {
        List<AcademicYear> list = new ArrayList<>();
        String sql = "SELECT id, year_name, semester, is_active FROM academic_years ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar tahun ajaran: " + e.getMessage(), e);
        }
        return list;
    }

    private AcademicYear mapResultSet(ResultSet rs) throws SQLException {
        return new AcademicYear(
                rs.getInt("id"),
                rs.getString("year_name"),
                rs.getString("semester"),
                rs.getInt("is_active") == 1
        );
    }
}
