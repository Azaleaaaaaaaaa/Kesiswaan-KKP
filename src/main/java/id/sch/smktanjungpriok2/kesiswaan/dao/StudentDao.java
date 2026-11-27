package id.sch.smktanjungpriok2.kesiswaan.dao;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    public List<Student> search(String keyword, Integer classId, String status) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                        + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                        + "ce.class_id, c.class_name "
                        + "FROM students s "
                        + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                        + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                        + "LEFT JOIN classes c ON ce.class_id = c.id "
                        + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String k = "%" + keyword.trim() + "%";
            sql.append("AND (s.nis LIKE ? OR s.nisn LIKE ? OR s.full_name LIKE ?) ");
            params.add(k);
            params.add(k);
            params.add(k);
        }

        if (classId != null && classId > 0) {
            sql.append("AND ce.class_id = ? ");
            params.add(classId);
        }

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("SEMUA")) {
            sql.append("AND s.status = ? ");
            params.add(status.toUpperCase().trim());
        }

        sql.append("ORDER BY s.full_name ASC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari data siswa: " + e.getMessage(), e);
        }
        return list;
    }

    public Student findById(int id) {
        String sql = "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                + "ce.class_id, c.class_name "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE s.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari siswa berdasarkan ID: " + e.getMessage(), e);
        }
        return null;
    }

    public Student findByNis(String nis) {
        if (nis == null || nis.isBlank()) return null;
        String sql = "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                + "ce.class_id, c.class_name "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE s.nis = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nis.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari siswa berdasarkan NIS: " + e.getMessage(), e);
        }
        return null;
    }

    public Student findByUserId(int userId) {
        if (userId <= 0) return null;
        String sql = "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                + "ce.class_id, c.class_name "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE s.user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari siswa berdasarkan User ID: " + e.getMessage(), e);
        }
        return null;
    }

    public Student findByNisn(String nisn) {
        if (nisn == null || nisn.isBlank()) return null;
        String sql = "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                + "ce.class_id, c.class_name "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE s.nisn = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nisn.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari siswa berdasarkan NISN: " + e.getMessage(), e);
        }
        return null;
    }

    public Student findByFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) return null;
        String sql = "SELECT s.id, s.user_id, s.nis, s.nisn, s.full_name, s.gender, s.birth_place, s.birth_date, "
                + "s.religion, s.address, s.phone_number, s.parent_name, s.parent_phone, s.status, "
                + "ce.class_id, c.class_name "
                + "FROM students s "
                + "LEFT JOIN class_enrollments ce ON s.id = ce.student_id "
                + "    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) "
                + "LEFT JOIN classes c ON ce.class_id = c.id "
                + "WHERE LOWER(TRIM(s.full_name)) = LOWER(TRIM(?))";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari siswa berdasarkan Nama: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean updateUserId(int studentId, int userId) {
        if (studentId <= 0 || userId <= 0) return false;
        String sql = "UPDATE students SET user_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui User ID siswa: " + e.getMessage(), e);
        }
    }

    public boolean create(Student s, int academicYearId) {
        String insertStudent = "INSERT INTO students (user_id, nis, nisn, full_name, gender, birth_place, "
                + "birth_date, religion, address, phone_number, parent_name, parent_phone, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertEnroll = "INSERT INTO class_enrollments (student_id, class_id, academic_year_id) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertStudent, Statement.RETURN_GENERATED_KEYS)) {
                if (s.getUserId() != null) ps.setInt(1, s.getUserId());
                else ps.setNull(1, Types.INTEGER);

                ps.setString(2, s.getNis().trim());
                ps.setString(3, s.getNisn() != null && !s.getNisn().isBlank() ? s.getNisn().trim() : null);
                ps.setString(4, s.getFullName().trim());
                ps.setString(5, s.getGender());
                ps.setString(6, s.getBirthPlace());
                ps.setString(7, s.getBirthDate());
                ps.setString(8, s.getReligion());
                ps.setString(9, s.getAddress());
                ps.setString(10, s.getPhoneNumber());
                ps.setString(11, s.getParentName());
                ps.setString(12, s.getParentPhone());
                ps.setString(13, s.getStatus() != null ? s.getStatus() : "AKTIF");

                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) s.setId(keys.getInt(1));
                }
            }

            if (s.getCurrentClassId() != null && s.getCurrentClassId() > 0 && academicYearId > 0) {
                try (PreparedStatement ps2 = conn.prepareStatement(insertEnroll)) {
                    ps2.setInt(1, s.getId());
                    ps2.setInt(2, s.getCurrentClassId());
                    ps2.setInt(3, academicYearId);
                    ps2.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan data siswa baru: " + e.getMessage(), e);
        }
    }

    public boolean update(Student s, int academicYearId) {
        String updateStudent = "UPDATE students SET nis = ?, nisn = ?, full_name = ?, gender = ?, "
                + "birth_place = ?, birth_date = ?, religion = ?, address = ?, phone_number = ?, "
                + "parent_name = ?, parent_phone = ?, status = ? WHERE id = ?";

        String upsertEnroll = "INSERT INTO class_enrollments (student_id, class_id, academic_year_id) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT(student_id, academic_year_id) DO UPDATE SET class_id = excluded.class_id";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(updateStudent)) {
                ps.setString(1, s.getNis().trim());
                ps.setString(2, s.getNisn() != null && !s.getNisn().isBlank() ? s.getNisn().trim() : null);
                ps.setString(3, s.getFullName().trim());
                ps.setString(4, s.getGender());
                ps.setString(5, s.getBirthPlace());
                ps.setString(6, s.getBirthDate());
                ps.setString(7, s.getReligion());
                ps.setString(8, s.getAddress());
                ps.setString(9, s.getPhoneNumber());
                ps.setString(10, s.getParentName());
                ps.setString(11, s.getParentPhone());
                ps.setString(12, s.getStatus());
                ps.setInt(13, s.getId());
                ps.executeUpdate();
            }

            if (s.getCurrentClassId() != null && s.getCurrentClassId() > 0 && academicYearId > 0) {
                try (PreparedStatement ps2 = conn.prepareStatement(upsertEnroll)) {
                    ps2.setInt(1, s.getId());
                    ps2.setInt(2, s.getCurrentClassId());
                    ps2.setInt(3, academicYearId);
                    ps2.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data siswa: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus siswa: " + e.getMessage(), e);
        }
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung total siswa: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countActive() {
        String sql = "SELECT COUNT(*) FROM students WHERE status = 'AKTIF'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung siswa aktif: " + e.getMessage(), e);
        }
        return 0;
    }

    private Student mapResultSet(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        int userId = rs.getInt("user_id");
        s.setUserId(rs.wasNull() ? null : userId);
        s.setNis(rs.getString("nis"));
        s.setNisn(rs.getString("nisn"));
        s.setFullName(rs.getString("full_name"));
        s.setGender(rs.getString("gender"));
        s.setBirthPlace(rs.getString("birth_place"));
        s.setBirthDate(rs.getString("birth_date"));
        s.setReligion(rs.getString("religion"));
        s.setAddress(rs.getString("address"));
        s.setPhoneNumber(rs.getString("phone_number"));
        s.setParentName(rs.getString("parent_name"));
        s.setParentPhone(rs.getString("parent_phone"));
        s.setStatus(rs.getString("status"));

        int classId = rs.getInt("class_id");
        if (!rs.wasNull()) {
            s.setCurrentClassId(classId);
            s.setCurrentClassName(rs.getString("class_name"));
        }
        return s;
    }
}
