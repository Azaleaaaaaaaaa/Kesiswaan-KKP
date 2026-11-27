package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassRoomDao {

    public List<ClassRoom> findAll() {
        List<ClassRoom> list = new ArrayList<>();
        String sql = "SELECT c.id, c.department_id, c.homeroom_teacher_id, c.grade_level, c.class_name, "
                + "d.code AS dept_code, d.name AS dept_name, t.full_name AS teacher_name "
                + "FROM classes c "
                + "JOIN departments d ON c.department_id = d.id "
                + "LEFT JOIN teachers t ON c.homeroom_teacher_id = t.id "
                + "ORDER BY c.grade_level ASC, c.class_name ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data kelas: " + e.getMessage(), e);
        }
        return list;
    }

    public ClassRoom findById(int id) {
        String sql = "SELECT c.id, c.department_id, c.homeroom_teacher_id, c.grade_level, c.class_name, "
                + "d.code AS dept_code, d.name AS dept_name, t.full_name AS teacher_name "
                + "FROM classes c "
                + "JOIN departments d ON c.department_id = d.id "
                + "LEFT JOIN teachers t ON c.homeroom_teacher_id = t.id "
                + "WHERE c.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kelas berdasarkan ID: " + e.getMessage(), e);
        }
        return null;
    }

    public ClassRoom findByClassName(String className) {
        if (className == null || className.isBlank()) return null;
        String sql = "SELECT c.id, c.department_id, c.homeroom_teacher_id, c.grade_level, c.class_name, "
                + "d.code AS dept_code, d.name AS dept_name, t.full_name AS teacher_name "
                + "FROM classes c "
                + "JOIN departments d ON c.department_id = d.id "
                + "LEFT JOIN teachers t ON c.homeroom_teacher_id = t.id "
                + "WHERE UPPER(TRIM(c.class_name)) = UPPER(TRIM(?))";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kelas berdasarkan nama: " + e.getMessage(), e);
        }
        return null;
    }

    public ClassRoom findByHomeroomTeacherId(int teacherId) {
        String sql = "SELECT c.id, c.department_id, c.homeroom_teacher_id, c.grade_level, c.class_name, "
                + "d.code AS dept_code, d.name AS dept_name, t.full_name AS teacher_name "
                + "FROM classes c "
                + "JOIN departments d ON c.department_id = d.id "
                + "LEFT JOIN teachers t ON c.homeroom_teacher_id = t.id "
                + "WHERE c.homeroom_teacher_id = ? "
                + "LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kelas binaan wali kelas: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean create(ClassRoom cr) {
        String sql = "INSERT INTO classes (department_id, homeroom_teacher_id, grade_level, class_name) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cr.getDepartmentId());
            if (cr.getHomeroomTeacherId() != null) ps.setInt(2, cr.getHomeroomTeacherId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, cr.getGradeLevel());
            ps.setString(4, cr.getClassName().trim());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) cr.setId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambahkan kelas: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean update(ClassRoom cr) {
        String sql = "UPDATE classes SET department_id = ?, homeroom_teacher_id = ?, grade_level = ?, class_name = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cr.getDepartmentId());
            if (cr.getHomeroomTeacherId() != null) ps.setInt(2, cr.getHomeroomTeacherId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, cr.getGradeLevel());
            ps.setString(4, cr.getClassName().trim());
            ps.setInt(5, cr.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui kelas: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM classes WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data kelas: " + e.getMessage(), e);
        }
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM classes";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung total kelas: " + e.getMessage(), e);
        }
        return 0;
    }

    private ClassRoom mapResultSet(ResultSet rs) throws SQLException {
        int homeroomId = rs.getInt("homeroom_teacher_id");
        ClassRoom cr = new ClassRoom(
                rs.getInt("id"),
                rs.getInt("department_id"),
                rs.wasNull() ? null : homeroomId,
                rs.getString("grade_level"),
                rs.getString("class_name")
        );
        cr.setDepartmentCode(rs.getString("dept_code"));
        cr.setDepartmentName(rs.getString("dept_name"));
        cr.setHomeroomTeacherName(rs.getString("teacher_name"));
        return cr;
    }
}
