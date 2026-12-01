package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportExecutionSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportPreviewResult;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.StudentImportRow;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.TeacherImportRow;
import org.apache.poi.ss.usermodel.*;
import org.mindrot.jbcrypt.BCrypt;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Service untuk memproses pratinjau dan eksekusi import massal data dari berkas Microsoft Excel (.xlsx).
 */
public class DataImportService {

    private final StudentDao studentDao;
    private final TeacherDao teacherDao;
    private final ClassRoomDao classRoomDao;
    private final AcademicYearDao academicYearDao;
    private final UserDao userDao;

    public DataImportService() {
        this.studentDao = new StudentDao();
        this.teacherDao = new TeacherDao();
        this.classRoomDao = new ClassRoomDao();
        this.academicYearDao = new AcademicYearDao();
        this.userDao = new UserDao();
    }

    // ==========================================
    // 1. SISWA (STUDENTS) IMPORT LOGIC
    // ==========================================

    /**
     * Membaca dan memvalidasi berkas Excel siswa sebelum commit ke database.
     */
    public ImportPreviewResult<StudentImportRow> previewStudentImport(File file) throws Exception {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("Berkas Excel tidak ditemukan.");
        }

        ImportPreviewResult<StudentImportRow> result = new ImportPreviewResult<>();
        List<ClassRoom> classes = classRoomDao.findAll();
        Map<String, ClassRoom> classMap = new HashMap<>();
        for (ClassRoom c : classes) {
            classMap.put(normalizeText(c.getClassName()), c);
        }

        // Preload seluruh siswa eksisting sekali untuk menghindari N+1 query per baris Excel
        Map<String, Student> existingByNisMap = new HashMap<>();
        for (Student existingStudent : studentDao.search(null, null, null)) {
            if (existingStudent.getNis() != null && !existingStudent.getNis().isBlank()) {
                existingByNisMap.put(existingStudent.getNis().trim(), existingStudent);
            }
        }

        DataFormatter formatter = new DataFormatter();
        Set<String> seenNisInFile = new HashSet<>();

        try (Workbook workbook = WorkbookFactory.create(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Lembar kerja Excel kosong.");
            }

            // Cari baris header (mencari baris yang mengandung 'NIS')
            int headerRowIdx = -1;
            Map<String, Integer> colMap = new HashMap<>();

            for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 10); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                for (int c = 0; c < row.getLastCellNum(); c++) {
                    String val = normalizeHeader(formatter.formatCellValue(row.getCell(c)));
                    if (val.contains("NIS")) {
                        headerRowIdx = r;
                        break;
                    }
                }
                if (headerRowIdx != -1) {
                    for (int c = 0; c < row.getLastCellNum(); c++) {
                        String hVal = normalizeHeader(formatter.formatCellValue(row.getCell(c)));
                        boolean isContact = hVal.contains("HP") || hVal.contains("TELP") || hVal.contains("TELEPON") || hVal.contains("KONTAK");
                        boolean isParent = hVal.contains("ORANGTUA") || hVal.contains("ORTU") || hVal.contains("WALI") || hVal.contains("AYAH") || hVal.contains("IBU");

                        if (hVal.contains("NISN")) {
                            colMap.put("nisn", c);
                        } else if (hVal.startsWith("NIS")) {
                            colMap.put("nis", c);
                        } else if (hVal.contains("NAMA") && (hVal.contains("LENGKAP") || hVal.contains("SISWA") || (!isParent && !hVal.contains("KELAS")))) {
                            colMap.put("name", c);
                        } else if (hVal.contains("L/P") || hVal.contains("KELAMIN") || hVal.contains("JENIS")) {
                            colMap.put("gender", c);
                        } else if (hVal.contains("KELAS") || hVal.contains("ROMBEL")) {
                            colMap.put("class", c);
                        } else if (hVal.contains("TEMPAT")) {
                            colMap.put("birthPlace", c);
                        } else if (hVal.contains("TANGGAL") || hVal.contains("LAHIR")) {
                            colMap.put("birthDate", c);
                        } else if (hVal.contains("AGAMA")) {
                            colMap.put("religion", c);
                        } else if (hVal.contains("ALAMAT")) {
                            colMap.put("address", c);
                        } else if (isContact && isParent) {
                            colMap.put("parentPhone", c);
                        } else if (isContact && !isParent) {
                            colMap.put("phone", c);
                        } else if (isParent && !isContact) {
                            colMap.put("parentName", c);
                        }
                    }
                    break;
                }
            }

            if (headerRowIdx == -1 || !colMap.containsKey("nis") || !colMap.containsKey("name") || !colMap.containsKey("class")) {
                throw new IllegalArgumentException("Struktur berkas Excel tidak sesuai template resmi Data Siswa. Kolom wajib: NIS, Nama Lengkap, L/P, Kelas.");
            }

            // Baca baris data
            for (int r = headerRowIdx + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String nis = getCellText(row, colMap.get("nis"), formatter);
                String fullName = getCellText(row, colMap.get("name"), formatter);
                if ((nis == null || nis.isBlank()) && (fullName == null || fullName.isBlank())) {
                    continue; // Baris kosong dilewati
                }

                StudentImportRow importRow = new StudentImportRow();
                importRow.setRowNum(r + 1);
                importRow.setNis(nis != null ? nis.trim() : "");
                importRow.setNisn(getCellText(row, colMap.get("nisn"), formatter));
                importRow.setFullName(fullName != null ? fullName.trim() : "");
                importRow.setGender(normalizeGender(getCellText(row, colMap.get("gender"), formatter)));
                importRow.setClassName(getCellText(row, colMap.get("class"), formatter));
                importRow.setBirthPlace(getCellText(row, colMap.get("birthPlace"), formatter));
                importRow.setBirthDate(getCellText(row, colMap.get("birthDate"), formatter));
                importRow.setReligion(getCellText(row, colMap.get("religion"), formatter));
                importRow.setAddress(getCellText(row, colMap.get("address"), formatter));
                importRow.setPhoneNumber(getCellText(row, colMap.get("phone"), formatter));
                importRow.setParentName(getCellText(row, colMap.get("parentName"), formatter));
                importRow.setParentPhone(getCellText(row, colMap.get("parentPhone"), formatter));

                // Validasi data baris
                validateStudentRow(importRow, classMap, seenNisInFile, existingByNisMap);
                result.addRow(importRow, importRow.getValidationStatus());
            }
        }

        return result;
    }

    private void validateStudentRow(StudentImportRow row, Map<String, ClassRoom> classMap, Set<String> seenNisInFile, Map<String, Student> existingByNisMap) {
        if (row.getFullName().toUpperCase().contains("(CONTOH")) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Baris contoh template, mohon hapus atau ganti dengan data riil.");
            return;
        }

        if (row.getNis().isBlank()) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("NIS wajib diisi.");
            return;
        }

        if (row.getFullName().isBlank()) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Nama Lengkap wajib diisi.");
            return;
        }

        if (!row.getGender().equals("L") && !row.getGender().equals("P")) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Jenis kelamin harus 'L' atau 'P'.");
            return;
        }

        if (row.getClassName() == null || row.getClassName().isBlank()) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Nama Kelas / Rombel wajib diisi.");
            return;
        }

        ClassRoom matchedClass = classMap.get(normalizeText(row.getClassName()));
        if (matchedClass == null) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Kelas '" + row.getClassName() + "' tidak terdaftar di sistem.");
            return;
        }
        row.setClassId(matchedClass.getId());

        // Cek duplikasi di berkas yang sama
        if (seenNisInFile.contains(row.getNis())) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("NIS " + row.getNis() + " terduplikasi di dalam berkas Excel ini.");
            return;
        }
        seenNisInFile.add(row.getNis());

        // Cek duplikasi di basis data (lookup in-memory O(1))
        Student existing = existingByNisMap.get(row.getNis());
        if (existing != null) {
            row.setValidationStatus(ImportStatus.DUPLICATE);
            row.setExistingStudentId(existing.getId());
            row.setValidationMessage("NIS sudah terdaftar: " + existing.getFullName() + " (" + (existing.getCurrentClassName() != null ? existing.getCurrentClassName() : "-") + ")");
            return;
        }

        row.setValidationStatus(ImportStatus.VALID);
        row.setValidationMessage("Siap disimpan");
    }

    /**
     * Mengeksekusi import data siswa ke database dalam 1 transaksi ACID.
     */
    public ImportExecutionSummary executeStudentImport(List<StudentImportRow> rows, boolean updateExisting, boolean autoCreateAccounts) {
        ImportExecutionSummary summary = new ImportExecutionSummary();
        if (rows == null || rows.isEmpty()) {
            summary.setSuccess(false);
            summary.setErrorMessage("Tidak ada data siswa untuk di-import.");
            return summary;
        }

        AcademicYear activeYear = academicYearDao.findActive();
        int activeYearId = activeYear != null ? activeYear.getId() : 1;

        String insertStudentSql = "INSERT INTO students (user_id, nis, nisn, full_name, gender, birth_place, "
                + "birth_date, religion, address, phone_number, parent_name, parent_phone, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String updateStudentSql = "UPDATE students SET nisn = ?, full_name = ?, gender = ?, birth_place = ?, "
                + "birth_date = ?, religion = ?, address = ?, phone_number = ?, parent_name = ?, parent_phone = ?, "
                + "status = ? WHERE id = ?";

        String upsertEnrollSql = "INSERT INTO class_enrollments (student_id, class_id, academic_year_id) VALUES (?, ?, ?) "
                + "ON CONFLICT(student_id, academic_year_id) DO UPDATE SET class_id = excluded.class_id";

        String insertUserSql = "INSERT INTO users (username, full_name, password_hash, role, is_first_login, is_active) "
                + "VALUES (?, ?, ?, 'SISWA', 0, 1)";

        String updateUserSql = "UPDATE students SET user_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (StudentImportRow row : rows) {
                    if (row.getValidationStatus() == ImportStatus.ERROR) {
                        summary.incrementSkipped();
                        continue;
                    }

                    if (row.getValidationStatus() == ImportStatus.DUPLICATE) {
                        if (!updateExisting) {
                            summary.incrementSkipped();
                            continue;
                        }

                        // Update data siswa yang sudah ada
                        try (PreparedStatement ps = conn.prepareStatement(updateStudentSql)) {
                            ps.setString(1, nullIfBlank(row.getNisn()));
                            ps.setString(2, row.getFullName().trim());
                            ps.setString(3, row.getGender());
                            ps.setString(4, nullIfBlank(row.getBirthPlace()));
                            ps.setString(5, nullIfBlank(row.getBirthDate()));
                            ps.setString(6, nullIfBlank(row.getReligion()));
                            ps.setString(7, nullIfBlank(row.getAddress()));
                            ps.setString(8, nullIfBlank(row.getPhoneNumber()));
                            ps.setString(9, nullIfBlank(row.getParentName()));
                            ps.setString(10, nullIfBlank(row.getParentPhone()));
                            ps.setString(11, "AKTIF");
                            ps.setInt(12, row.getExistingStudentId());
                            ps.executeUpdate();
                        }

                        // Upsert kelas enrollment
                        if (row.getClassId() != null && row.getClassId() > 0) {
                            try (PreparedStatement psEnroll = conn.prepareStatement(upsertEnrollSql)) {
                                psEnroll.setInt(1, row.getExistingStudentId());
                                psEnroll.setInt(2, row.getClassId());
                                psEnroll.setInt(3, activeYearId);
                                psEnroll.executeUpdate();
                            }
                        }

                        // Auto-create akun jika belum punya
                        if (autoCreateAccounts) {
                            createStudentAccountIfNeeded(conn, row.getExistingStudentId(), row.getNis(), row.getFullName(), insertUserSql, updateUserSql, summary);
                        }

                        summary.incrementUpdated();
                    } else if (row.getValidationStatus() == ImportStatus.VALID) {
                        int newStudentId = 0;
                        try (PreparedStatement ps = conn.prepareStatement(insertStudentSql, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setNull(1, Types.INTEGER); // user_id diset nanti jika autoCreate
                            ps.setString(2, row.getNis().trim());
                            ps.setString(3, nullIfBlank(row.getNisn()));
                            ps.setString(4, row.getFullName().trim());
                            ps.setString(5, row.getGender());
                            ps.setString(6, nullIfBlank(row.getBirthPlace()));
                            ps.setString(7, nullIfBlank(row.getBirthDate()));
                            ps.setString(8, nullIfBlank(row.getReligion()));
                            ps.setString(9, nullIfBlank(row.getAddress()));
                            ps.setString(10, nullIfBlank(row.getPhoneNumber()));
                            ps.setString(11, nullIfBlank(row.getParentName()));
                            ps.setString(12, nullIfBlank(row.getParentPhone()));
                            ps.setString(13, "AKTIF");
                            ps.executeUpdate();

                            try (ResultSet rs = ps.getGeneratedKeys()) {
                                if (rs.next()) {
                                    newStudentId = rs.getInt(1);
                                }
                            }
                        }

                        // Enroll ke rombel kelas
                        if (newStudentId > 0 && row.getClassId() != null && row.getClassId() > 0) {
                            try (PreparedStatement psEnroll = conn.prepareStatement(upsertEnrollSql)) {
                                psEnroll.setInt(1, newStudentId);
                                psEnroll.setInt(2, row.getClassId());
                                psEnroll.setInt(3, activeYearId);
                                psEnroll.executeUpdate();
                            }
                        }

                        // Auto-create akun login
                        if (autoCreateAccounts && newStudentId > 0) {
                            createStudentAccountIfNeeded(conn, newStudentId, row.getNis(), row.getFullName(), insertUserSql, updateUserSql, summary);
                        }

                        summary.incrementInserted();
                    }
                }

                conn.commit();
                summary.setSuccess(true);
            } catch (Exception ex) {
                conn.rollback();
                summary.setSuccess(false);
                summary.setErrorMessage("Gagal memproses transaksi import: " + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            summary.setSuccess(false);
            summary.setErrorMessage("Koneksi database bermasalah: " + e.getMessage());
        }

        return summary;
    }

    private void createStudentAccountIfNeeded(Connection conn, int studentId, String nis, String fullName,
                                              String insertUserSql, String updateUserSql,
                                              ImportExecutionSummary summary) throws SQLException {
        // Cek apakah siswa sudah punya user_id
        String checkSql = "SELECT user_id FROM students WHERE id = ?";
        Integer existingUserId = null;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int uid = rs.getInt(1);
                    if (!rs.wasNull()) existingUserId = uid;
                }
            }
        }

        if (existingUserId != null && existingUserId > 0) {
            return; // Sudah memiliki akun
        }

        // Cek apakah akun dengan username = NIS sudah ada
        String checkUserSql = "SELECT id FROM users WHERE username = ?";
        Integer userIdFromUsername = null;
        try (PreparedStatement ps = conn.prepareStatement(checkUserSql)) {
            ps.setString(1, nis.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    userIdFromUsername = rs.getInt(1);
                }
            }
        }

        if (userIdFromUsername != null) {
            // Tautkan user yang sudah ada
            try (PreparedStatement ps = conn.prepareStatement(updateUserSql)) {
                ps.setInt(1, userIdFromUsername);
                ps.setInt(2, studentId);
                ps.executeUpdate();
            }
            return;
        }

        // Buat akun baru: default password = NIS
        String passwordHash = BCrypt.hashpw(nis.trim(), BCrypt.gensalt(10));
        int newUserId = 0;
        try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nis.trim());
            ps.setString(2, fullName.trim());
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) newUserId = rs.getInt(1);
            }
        }

        if (newUserId > 0) {
            try (PreparedStatement ps = conn.prepareStatement(updateUserSql)) {
                ps.setInt(1, newUserId);
                ps.setInt(2, studentId);
                ps.executeUpdate();
            }
            summary.incrementUserAccounts();
        }
    }

    // ==========================================
    // 2. GURU (TEACHERS) IMPORT LOGIC
    // ==========================================

    /**
     * Membaca dan memvalidasi berkas Excel guru sebelum commit ke database.
     */
    public ImportPreviewResult<TeacherImportRow> previewTeacherImport(File file) throws Exception {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("Berkas Excel tidak ditemukan.");
        }

        ImportPreviewResult<TeacherImportRow> result = new ImportPreviewResult<>();
        DataFormatter formatter = new DataFormatter();
        Set<String> seenNipInFile = new HashSet<>();

        try (Workbook workbook = WorkbookFactory.create(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Lembar kerja Excel kosong.");
            }

            int headerRowIdx = -1;
            Map<String, Integer> colMap = new HashMap<>();

            for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 10); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                for (int c = 0; c < row.getLastCellNum(); c++) {
                    String val = normalizeHeader(formatter.formatCellValue(row.getCell(c)));
                    if (val.contains("NIP")) {
                        headerRowIdx = r;
                        break;
                    }
                }
                if (headerRowIdx != -1) {
                    for (int c = 0; c < row.getLastCellNum(); c++) {
                        String hVal = normalizeHeader(formatter.formatCellValue(row.getCell(c)));
                        if (hVal.startsWith("NIP")) colMap.put("nip", c);
                        else if (hVal.contains("NAMA")) colMap.put("name", c);
                        else if (hVal.contains("L/P") || hVal.contains("KELAMIN")) colMap.put("gender", c);
                        else if (hVal.contains("HP") || hVal.contains("TELEPON") || hVal.contains("KONTAK")) colMap.put("phone", c);
                        else if (hVal.contains("PERAN") || hVal.contains("TUGAS") || hVal.contains("ROLE") || hVal.contains("BK") || hVal.contains("KONSELOR") || hVal.contains("PIKET")) colMap.put("role", c);
                    }
                    break;
                }
            }

            if (headerRowIdx == -1 || !colMap.containsKey("nip") || !colMap.containsKey("name")) {
                throw new IllegalArgumentException("Struktur berkas Excel tidak sesuai template resmi Data Guru. Kolom wajib: NIP, Nama Lengkap, L/P, Peran/Tugas.");
            }

            for (int r = headerRowIdx + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String nip = getCellText(row, colMap.get("nip"), formatter);
                String fullName = getCellText(row, colMap.get("name"), formatter);
                if ((nip == null || nip.isBlank()) && (fullName == null || fullName.isBlank())) {
                    continue;
                }

                TeacherImportRow importRow = new TeacherImportRow();
                importRow.setRowNum(r + 1);
                importRow.setNip(nip != null ? nip.trim() : "");
                importRow.setFullName(fullName != null ? fullName.trim() : "");
                importRow.setGender(normalizeGender(getCellText(row, colMap.get("gender"), formatter)));
                importRow.setPhoneNumber(getCellText(row, colMap.get("phone"), formatter));

                String roleStr = null;
                if (colMap.containsKey("role")) {
                    roleStr = getCellText(row, colMap.get("role"), formatter);
                } else if (colMap.containsKey("counselor")) {
                    roleStr = getCellText(row, colMap.get("counselor"), formatter);
                }

                Role parsedRole = Role.GURU;
                boolean isCounselor = false;
                if (roleStr != null && !roleStr.isBlank()) {
                    String upper = roleStr.trim().toUpperCase();
                    if (upper.contains("PIKET")) {
                        parsedRole = Role.GURU_PIKET;
                    } else if (upper.contains("BK") || upper.contains("KONSELOR") || upper.equals("YA") || upper.equals("YES") || upper.equals("1")) {
                        parsedRole = Role.GURU_BK;
                        isCounselor = true;
                    }
                }
                importRow.setRole(parsedRole);
                importRow.setCounselor(isCounselor);

                validateTeacherRow(importRow, seenNipInFile);
                result.addRow(importRow, importRow.getValidationStatus());
            }
        }

        return result;
    }

    private void validateTeacherRow(TeacherImportRow row, Set<String> seenNipInFile) {
        if (row.getFullName().toUpperCase().contains("(CONTOH")) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Baris contoh template, mohon hapus atau ganti dengan data riil.");
            return;
        }

        if (row.getNip().isBlank()) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("NIP wajib diisi.");
            return;
        }

        if (row.getFullName().isBlank()) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Nama Lengkap guru wajib diisi.");
            return;
        }

        if (!row.getGender().equals("L") && !row.getGender().equals("P")) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("Jenis kelamin harus 'L' atau 'P'.");
            return;
        }

        if (seenNipInFile.contains(row.getNip())) {
            row.setValidationStatus(ImportStatus.ERROR);
            row.setValidationMessage("NIP " + row.getNip() + " terduplikasi di dalam berkas Excel ini.");
            return;
        }
        seenNipInFile.add(row.getNip());

        Teacher existing = teacherDao.findByNip(row.getNip());
        if (existing != null) {
            row.setValidationStatus(ImportStatus.DUPLICATE);
            row.setExistingTeacherId(existing.getId());
            row.setValidationMessage("NIP sudah terdaftar: " + existing.getFullName() + (existing.isCounselor() ? " (Guru BK)" : " (Guru Pengajar)"));
            return;
        }

        row.setValidationStatus(ImportStatus.VALID);
        row.setValidationMessage("Siap disimpan");
    }

    /**
     * Mengeksekusi import data guru ke database dalam 1 transaksi ACID.
     */
    public ImportExecutionSummary executeTeacherImport(List<TeacherImportRow> rows, boolean updateExisting, boolean autoCreateAccounts) {
        ImportExecutionSummary summary = new ImportExecutionSummary();
        if (rows == null || rows.isEmpty()) {
            summary.setSuccess(false);
            summary.setErrorMessage("Tidak ada data guru untuk di-import.");
            return summary;
        }

        String insertTeacherSql = "INSERT INTO teachers (user_id, nip, full_name, gender, phone_number, is_counselor) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String updateTeacherSql = "UPDATE teachers SET full_name = ?, gender = ?, phone_number = ?, is_counselor = ? "
                + "WHERE id = ?";

        String insertUserSql = "INSERT INTO users (username, full_name, password_hash, role, is_first_login, is_active) "
                + "VALUES (?, ?, ?, ?, 0, 1)";

        String updateUserSql = "UPDATE teachers SET user_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (TeacherImportRow row : rows) {
                    if (row.getValidationStatus() == ImportStatus.ERROR) {
                        summary.incrementSkipped();
                        continue;
                    }

                    if (row.getValidationStatus() == ImportStatus.DUPLICATE) {
                        if (!updateExisting) {
                            summary.incrementSkipped();
                            continue;
                        }

                        try (PreparedStatement ps = conn.prepareStatement(updateTeacherSql)) {
                            ps.setString(1, row.getFullName().trim());
                            ps.setString(2, row.getGender());
                            ps.setString(3, nullIfBlank(row.getPhoneNumber()));
                            ps.setInt(4, row.isCounselor() ? 1 : 0);
                            ps.setInt(5, row.getExistingTeacherId());
                            ps.executeUpdate();
                        }

                        if (autoCreateAccounts) {
                            createTeacherAccountIfNeeded(conn, row.getExistingTeacherId(), row.getNip(), row.getFullName(), row.getRole(), row.isCounselor(), insertUserSql, updateUserSql, summary);
                        }

                        summary.incrementUpdated();
                    } else if (row.getValidationStatus() == ImportStatus.VALID) {
                        int newTeacherId = 0;
                        try (PreparedStatement ps = conn.prepareStatement(insertTeacherSql, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setNull(1, Types.INTEGER);
                            ps.setString(2, row.getNip().trim());
                            ps.setString(3, row.getFullName().trim());
                            ps.setString(4, row.getGender());
                            ps.setString(5, nullIfBlank(row.getPhoneNumber()));
                            ps.setInt(6, row.isCounselor() ? 1 : 0);
                            ps.executeUpdate();

                            try (ResultSet rs = ps.getGeneratedKeys()) {
                                if (rs.next()) {
                                    newTeacherId = rs.getInt(1);
                                }
                            }
                        }

                        if (autoCreateAccounts && newTeacherId > 0) {
                            createTeacherAccountIfNeeded(conn, newTeacherId, row.getNip(), row.getFullName(), row.getRole(), row.isCounselor(), insertUserSql, updateUserSql, summary);
                        }

                        summary.incrementInserted();
                    }
                }

                conn.commit();
                summary.setSuccess(true);
            } catch (Exception ex) {
                conn.rollback();
                summary.setSuccess(false);
                summary.setErrorMessage("Gagal memproses transaksi import guru: " + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            summary.setSuccess(false);
            summary.setErrorMessage("Koneksi database bermasalah: " + e.getMessage());
        }

        return summary;
    }

    private void createTeacherAccountIfNeeded(Connection conn, int teacherId, String nip, String fullName, Role assignedRole, boolean isCounselor,
                                              String insertUserSql, String updateUserSql,
                                              ImportExecutionSummary summary) throws SQLException {
        if (assignedRole == null) {
            assignedRole = isCounselor ? Role.GURU_BK : Role.GURU;
        }

        String checkSql = "SELECT user_id FROM teachers WHERE id = ?";
        Integer existingUserId = null;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int uid = rs.getInt(1);
                    if (!rs.wasNull()) existingUserId = uid;
                }
            }
        }

        if (existingUserId != null && existingUserId > 0) {
            String updateUserRoleSql = "UPDATE users SET role = ? WHERE id = ?";
            try (PreparedStatement psRole = conn.prepareStatement(updateUserRoleSql)) {
                psRole.setString(1, assignedRole.name());
                psRole.setInt(2, existingUserId);
                psRole.executeUpdate();
            }
            return;
        }

        String checkUserSql = "SELECT id FROM users WHERE username = ?";
        Integer userIdFromUsername = null;
        try (PreparedStatement ps = conn.prepareStatement(checkUserSql)) {
            ps.setString(1, nip.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    userIdFromUsername = rs.getInt(1);
                }
            }
        }

        if (userIdFromUsername != null) {
            try (PreparedStatement ps = conn.prepareStatement(updateUserSql)) {
                ps.setInt(1, userIdFromUsername);
                ps.setInt(2, teacherId);
                ps.executeUpdate();
            }
            String updateUserRoleSql = "UPDATE users SET role = ? WHERE id = ?";
            try (PreparedStatement psRole = conn.prepareStatement(updateUserRoleSql)) {
                psRole.setString(1, assignedRole.name());
                psRole.setInt(2, userIdFromUsername);
                psRole.executeUpdate();
            }
            return;
        }

        String passwordHash = BCrypt.hashpw(nip.trim(), BCrypt.gensalt(10));
        int newUserId = 0;
        try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nip.trim());
            ps.setString(2, fullName.trim());
            ps.setString(3, passwordHash);
            ps.setString(4, assignedRole.name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) newUserId = rs.getInt(1);
            }
        }

        if (newUserId > 0) {
            try (PreparedStatement ps = conn.prepareStatement(updateUserSql)) {
                ps.setInt(1, newUserId);
                ps.setInt(2, teacherId);
                ps.executeUpdate();
            }
            summary.incrementUserAccounts();
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private static String getCellText(Row row, Integer colIdx, DataFormatter formatter) {
        if (colIdx == null || row == null) return "";
        Cell cell = row.getCell(colIdx);
        if (cell == null) return "";
        return formatter.formatCellValue(cell).trim();
    }

    private static String normalizeHeader(String text) {
        if (text == null) return "";
        return text.toUpperCase().replaceAll("[^A-Z0-9/]", "");
    }

    private static String normalizeText(String text) {
        if (text == null) return "";
        return text.toUpperCase().replaceAll("\\s+", " ").trim();
    }

    private static String normalizeGender(String text) {
        if (text == null) return "";
        String t = text.trim().toUpperCase();
        if (t.startsWith("L") || t.equals("PRIA") || t.equals("LAKI-LAKI")) return "L";
        if (t.startsWith("P") || t.equals("WANITA") || t.equals("PEREMPUAN")) return "P";
        return t;
    }

    private static String nullIfBlank(String val) {
        if (val == null || val.isBlank()) return null;
        return val.trim();
    }
}
