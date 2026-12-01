package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.AttendanceDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ViolationDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingDetailItem;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Layanan agregator data untuk Pusat Pelaporan Eksekutif Terpadu (LAP-01 s/d LAP-06).
 */
public class ReportService {

    private final StudentDao studentDao;
    private final ClassRoomDao classRoomDao;
    private final AcademicYearDao academicYearDao;
    private final AttendanceDao attendanceDao;
    private final ViolationDao violationDao;
    private final DisciplineService disciplineService;
    private final FeedbackService feedbackService;

    public ReportService() {
        this.studentDao = new StudentDao();
        this.classRoomDao = new ClassRoomDao();
        this.academicYearDao = new AcademicYearDao();
        this.attendanceDao = new AttendanceDao();
        this.violationDao = new ViolationDao();
        this.disciplineService = new DisciplineService();
        this.feedbackService = new FeedbackService();
    }

    /**
     * 1. Data Laporan Induk Kesiswaan (LAP-02).
     */
    public List<Student> getMasterStudentReport(Integer classId, String status) {
        return studentDao.search(null, classId, status);
    }

    /**
     * 2. Data Laporan Rekapitulasi Presensi Bulanan (LAP-03).
     */
    public List<AttendanceSummary> getAttendanceRecapReport(Integer classId, int year, int month) {
        AcademicYear active = academicYearDao.findActive();
        int ayId = active != null ? active.getId() : 1;
        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();
        int alpaThreshold = attendanceDao.getIntSetting("threshold_alpa_warning", 3);

        List<AttendanceSummary> result = new ArrayList<>();
        if (classId != null && classId > 0) {
            List<AttendanceSummary> rows = attendanceDao.getRecapByClass(classId, ayId, from, to);
            Map<Integer, int[]> stats = attendanceDao.getAlpaStatsByClass(classId, ayId);
            for (AttendanceSummary s : rows) {
                int[] st = stats.getOrDefault(s.getStudentId(), new int[]{0, 0});
                boolean warn = s.getAlpa() >= alpaThreshold || st[0] >= alpaThreshold
                        || (s.getTotalRecorded() > 0 && s.getAttendancePercentage() < 80.0);
                s.setAlpaWarning(warn);
            }
            result.addAll(rows);
        } else {
            for (ClassRoom cr : classRoomDao.findAll()) {
                List<AttendanceSummary> rows = attendanceDao.getRecapByClass(cr.getId(), ayId, from, to);
                for (AttendanceSummary s : rows) {
                    boolean warn = s.getAlpa() >= alpaThreshold
                            || (s.getTotalRecorded() > 0 && s.getAttendancePercentage() < 80.0);
                    s.setAlpaWarning(warn);
                }
                result.addAll(rows);
            }
        }
        return result;
    }

    /**
     * 3a. Data Laporan Riwayat Kejadian Pelanggaran (LAP-04) dengan otorisasi peran pengguna.
     */
    public List<Violation> getViolationReport(User user,
                                              Integer classId,
                                              SeverityLevel severityFilter,
                                              String startDate,
                                              String endDate) {
        Integer targetClassId = authorizeDisciplineAccess(user, classId);
        List<Violation> list = violationDao.findAllViolations(targetClassId, null, startDate, endDate);
        if (severityFilter != null) {
            return list.stream()
                    .filter(v -> v.getSeverityLevel() == severityFilter)
                    .collect(Collectors.toList());
        }
        return list;
    }

    public List<Violation> getViolationReport(Integer classId,
                                              SeverityLevel severityFilter,
                                              String startDate,
                                              String endDate) {
        return getViolationReport(null, classId, severityFilter, startDate, endDate);
    }

    /**
     * 3b. Data Laporan Saldo Poin & Ambang Sanksi Siswa (LAP-04) dengan otorisasi peran pengguna.
     */
    public List<StudentDisciplineSummary> getDisciplineSummaryReport(User user,
                                                                    Integer classId,
                                                                    SanctionLevel filterLevel) {
        Integer targetClassId = authorizeDisciplineAccess(user, classId);
        AcademicYear active = academicYearDao.findActive();
        int ayId = active != null ? active.getId() : 1;
        List<StudentDisciplineSummary> summaries = violationDao.getDisciplineSummaries(targetClassId, ayId);
        for (StudentDisciplineSummary s : summaries) {
            s.setSanctionLevel(disciplineService.determineSanctionLevel(s.getTotalPoints()));
        }
        if (filterLevel != null) {
            return summaries.stream()
                    .filter(s -> s.getSanctionLevel() == filterLevel)
                    .collect(Collectors.toList());
        }
        return summaries;
    }

    public List<StudentDisciplineSummary> getDisciplineSummaryReport(Integer classId, SanctionLevel filterLevel) {
        return getDisciplineSummaryReport(null, classId, filterLevel);
    }

    /**
     * Memvalidasi otorisasi hak akses terhadap laporan kedisiplinan dan sanksi.
     * - ADMIN, GURU_BK, KEPALA_SEKOLAH: Bebas mengakses semua kelas (classId null) atau kelas spesifik.
     * - WALI_KELAS: Hanya berhak mengakses kelas binaannya sendiri. classId dipaksa ke homeroomClass ID.
     * - GURU, GURU_PIKET, SISWA: Akses ditolak (SecurityException).
     */
    public Integer authorizeDisciplineAccess(User user, Integer requestedClassId) {
        if (user == null) {
            throw new SecurityException("Akses ditolak: Pengguna tidak terautentikasi.");
        }
        Role role = user.getRole();
        if (role == Role.ADMIN || role == Role.GURU_BK || role == Role.KEPALA_SEKOLAH) {
            return requestedClassId;
        }
        ClassRoom hr = new MasterDataService().getHomeroomClassForUser(user);
        if (role == Role.WALI_KELAS || hr != null) {
            if (hr == null) {
                throw new SecurityException("Akses ditolak: Akun Wali Kelas (" + user.getDisplayName()
                        + ") belum ditugaskan pada rombel binaan aktif.");
            }
            if (requestedClassId != null && !requestedClassId.equals(hr.getId())) {
                throw new SecurityException("Akses ditolak: Wali kelas hanya berhak mengakses rombel binaannya ("
                        + hr.getClassName() + ").");
            }
            return hr.getId();
        }
        throw new SecurityException("Akses ditolak: Peran " + (role != null ? role.getDisplayName() : "Pengguna")
                + " tidak memiliki izin untuk mengekspor laporan kedisiplinan dan poin sanksi sekolah.");
    }

    /**
     * 4. Data Laporan Statistik Bimbingan Konseling Non-Konfidensial (LAP-05).
     * Mengagregasi frekuensi kasus per kategori masalah dan status penyelesaian
     * tanpa membocorkan isi diskusi/catatan rahasia konseling.
     */
    public List<CounselingCategoryStat> getCounselingStatistics(String startDate, String endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT problem_category, "
                + "COUNT(*) AS total_cases, "
                + "SUM(CASE WHEN status = 'BARU' THEN 1 ELSE 0 END) AS new_count, "
                + "SUM(CASE WHEN status = 'PROSES' THEN 1 ELSE 0 END) AS progress_count, "
                + "SUM(CASE WHEN status = 'SELESAI' THEN 1 ELSE 0 END) AS resolved_count "
                + "FROM counselings WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND session_date >= ? ");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND session_date <= ? ");
            params.add(endDate.trim());
        }
        sql.append("GROUP BY problem_category ORDER BY total_cases DESC, problem_category ASC");

        List<CounselingCategoryStat> stats = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CounselingCategoryStat st = new CounselingCategoryStat(
                            rs.getString("problem_category"),
                            rs.getInt("total_cases"),
                            rs.getInt("new_count"),
                            rs.getInt("progress_count"),
                            rs.getInt("resolved_count")
                    );
                    stats.add(st);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung statistik bimbingan konseling: " + e.getMessage(), e);
        }
        return stats;
    }

    /**
     * 4b. Data Laporan Detail Kasus Bimbingan Konseling & Pelanggaran Siswa (LAP-05B).
     * Menggabungkan catatan insiden pelanggaran siswa dan catatan sesi konseling BK
     * dengan otorisasi hak akses (Wali Kelas hanya rombel binaan, Admin/BK/Kepala Sekolah semua kelas).
     */
    public List<CounselingDetailItem> getCounselingDetailReport(User user,
                                                               Integer classId,
                                                               String statusFilter,
                                                               String startDate,
                                                               String endDate) {
        Integer targetClassId = authorizeDisciplineAccess(user, classId);

        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        // Bagian 1: Pelanggaran Siswa (violations)
        sql.append("SELECT ")
           .append("v.id AS record_id, ")
           .append("v.incident_date AS event_date, ")
           .append("s.nis, ")
           .append("s.full_name AS student_name, ")
           .append("COALESCE(cl.class_name, '-') AS class_name, ")
           .append("vt.category AS violation_category, ")
           .append("vt.name AS violation_name, ")
           .append("vt.points AS points, ")
           .append("COALESCE(t.full_name, 'Petugas Piket') AS handler_name, ")
           .append("COALESCE(sa.status, 'BARU') AS case_status, ")
           .append("'PELANGGARAN' AS source_type ")
           .append("FROM violations v ")
           .append("JOIN students s ON v.student_id = s.id ")
           .append("JOIN violation_types vt ON v.violation_type_id = vt.id ")
           .append("LEFT JOIN class_enrollments ce ON s.id = ce.student_id ")
           .append("    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) ")
           .append("LEFT JOIN classes cl ON ce.class_id = cl.id ")
           .append("LEFT JOIN teachers t ON v.reported_by_teacher_id = t.id ")
           .append("LEFT JOIN sanction_actions sa ON sa.violation_id = v.id ")
           .append("WHERE 1=1 ");

        if (targetClassId != null && targetClassId > 0) {
            sql.append("AND ce.class_id = ? ");
            params.add(targetClassId);
        }
        if (statusFilter != null && !statusFilter.isBlank() && !statusFilter.equalsIgnoreCase("SEMUA") && !statusFilter.startsWith("SEMUA")) {
            sql.append("AND COALESCE(sa.status, 'BARU') = ? ");
            params.add(statusFilter.toUpperCase().trim());
        }
        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND v.incident_date >= ? ");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND v.incident_date <= ? ");
            params.add(endDate.trim());
        }

        sql.append(" UNION ALL ");

        // Bagian 2: Sesi Bimbingan Konseling (counselings)
        sql.append("SELECT ")
           .append("c.id AS record_id, ")
           .append("c.session_date AS event_date, ")
           .append("s.nis, ")
           .append("s.full_name AS student_name, ")
           .append("COALESCE(cl.class_name, '-') AS class_name, ")
           .append("c.problem_category AS violation_category, ")
           .append("c.discussion_summary AS violation_name, ")
           .append("COALESCE((SELECT SUM(vt2.points) FROM violations v2 ")
           .append("          JOIN violation_types vt2 ON v2.violation_type_id = vt2.id ")
           .append("          WHERE v2.student_id = s.id), 0) AS points, ")
           .append("COALESCE(t.full_name, 'Guru BK') AS handler_name, ")
           .append("c.status AS case_status, ")
           .append("'KONSELING' AS source_type ")
           .append("FROM counselings c ")
           .append("JOIN students s ON c.student_id = s.id ")
           .append("JOIN teachers t ON c.counselor_teacher_id = t.id ")
           .append("LEFT JOIN class_enrollments ce ON s.id = ce.student_id ")
           .append("    AND ce.academic_year_id = (SELECT id FROM academic_years WHERE is_active = 1 LIMIT 1) ")
           .append("LEFT JOIN classes cl ON ce.class_id = cl.id ")
           .append("WHERE 1=1 ");

        if (targetClassId != null && targetClassId > 0) {
            sql.append("AND ce.class_id = ? ");
            params.add(targetClassId);
        }
        if (statusFilter != null && !statusFilter.isBlank() && !statusFilter.equalsIgnoreCase("SEMUA") && !statusFilter.startsWith("SEMUA")) {
            sql.append("AND c.status = ? ");
            params.add(statusFilter.toUpperCase().trim());
        }
        if (startDate != null && !startDate.isBlank()) {
            sql.append("AND c.session_date >= ? ");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.isBlank()) {
            sql.append("AND c.session_date <= ? ");
            params.add(endDate.trim());
        }

        sql.append("ORDER BY event_date DESC, student_name ASC");

        List<CounselingDetailItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    CounselingDetailItem item = new CounselingDetailItem(
                            no++,
                            rs.getString("event_date"),
                            rs.getString("nis"),
                            rs.getString("student_name"),
                            rs.getString("class_name"),
                            rs.getString("violation_category"),
                            rs.getString("violation_name"),
                            rs.getInt("points"),
                            rs.getString("handler_name"),
                            rs.getString("case_status"),
                            rs.getString("source_type")
                    );
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data laporan detail bimbingan konseling: " + e.getMessage(), e);
        }
        return list;
    }

    public List<CounselingDetailItem> getCounselingDetailReport(Integer classId,
                                                               String statusFilter,
                                                               String startDate,
                                                               String endDate) {
        return getCounselingDetailReport(null, classId, statusFilter, startDate, endDate);
    }

    /**
     * 5. Data Laporan Rekapitulasi Aspirasi dan Usulan Sekolah (LAP-06).
     * Khusus Administrator dan Kepala Sekolah.
     */
    public List<Feedback> getFeedbackReport(User user,
                                           String senderType,
                                           Integer categoryId,
                                           String status,
                                           String startDate,
                                           String endDate) {
        return feedbackService.getFeedbackReportData(senderType, categoryId, status, null, startDate, endDate, user);
    }

    /**
     * DTO ringkasan statistik kasus Bimbingan Konseling per kategori masalah (Non-Confidential).
     */
    public static class CounselingCategoryStat {
        private final String category;
        private final int totalCases;
        private final int newCount;
        private final int inProgressCount;
        private final int resolvedCount;

        public CounselingCategoryStat(String category, int totalCases, int newCount, int inProgressCount, int resolvedCount) {
            this.category = category;
            this.totalCases = totalCases;
            this.newCount = newCount;
            this.inProgressCount = inProgressCount;
            this.resolvedCount = resolvedCount;
        }

        public String getCategory() {
            return category;
        }

        public int getTotalCases() {
            return totalCases;
        }

        public int getNewCount() {
            return newCount;
        }

        public int getInProgressCount() {
            return inProgressCount;
        }

        public int getResolvedCount() {
            return resolvedCount;
        }
    }
}
