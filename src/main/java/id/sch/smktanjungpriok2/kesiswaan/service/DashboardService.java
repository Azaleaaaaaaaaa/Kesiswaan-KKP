package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.*;
import id.sch.smktanjungpriok2.kesiswaan.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Layanan khusus untuk agregasi data metrik, status, dan pantauan KPI Dashboard
 * sesuai dengan peran pengguna (Role-Tailored Dashboard).
 */
public class DashboardService {

    private final TeacherDao teacherDao;
    private final ClassRoomDao classRoomDao;
    private final StudentDao studentDao;
    private final AcademicYearDao academicYearDao;
    private final DisciplineService disciplineService;
    private final CounselingDao counselingDao;
    private final FeedbackDao feedbackDao;

    public DashboardService() {
        this.teacherDao = new TeacherDao();
        this.classRoomDao = new ClassRoomDao();
        this.studentDao = new StudentDao();
        this.academicYearDao = new AcademicYearDao();
        this.disciplineService = new DisciplineService();
        this.counselingDao = new CounselingDao();
        this.feedbackDao = new FeedbackDao();
    }

    // ==========================================
    // 1. DASHBOARD WALI KELAS / GURU
    // ==========================================

    public TeacherDashboardData getTeacherDashboardData(User user) {
        TeacherDashboardData data = new TeacherDashboardData();
        if (user == null) {
            return data;
        }

        Teacher teacher = teacherDao.findByUserId(user.getId());
        if (teacher == null && user.getFullName() != null && !user.getFullName().isBlank()) {
            // Fallback cari berdasarkan kemiripan nama
            List<Teacher> all = teacherDao.findAll();
            for (Teacher t : all) {
                if (t.getFullName().equalsIgnoreCase(user.getFullName()) ||
                    t.getFullName().toLowerCase().contains(user.getUsername().toLowerCase())) {
                    teacher = t;
                    break;
                }
            }
        }
        data.setTeacher(teacher);

        AcademicYear activeYear = academicYearDao.findActive();
        int academicYearId = (activeYear != null) ? activeYear.getId() : 1;
        data.setActiveAcademicYear(activeYear);

        if (teacher != null) {
            ClassRoom homeroomClass = classRoomDao.findByHomeroomTeacherId(teacher.getId());
            data.setHomeroomClass(homeroomClass);

            if (homeroomClass != null) {
                int classId = homeroomClass.getId();

                // Hitung total siswa & gender di kelas binaan
                loadClassStudentCounts(classId, academicYearId, data);

                // Hitung presensi hari ini
                loadTodayAttendance(classId, data);

                // Ambil daftar siswa kelas binaan yang membutuhkan perhatian (pelanggaran belum tuntas)
                List<StudentDisciplineSummary> summaries = disciplineService.getDisciplineSummaries(classId, academicYearId);
                List<StudentDisciplineSummary> attentionList = summaries.stream()
                        .filter(s -> s.getUnhandledViolations() > 0)
                        .sorted(Comparator.comparingInt(StudentDisciplineSummary::getTotalPoints).reversed())
                        .collect(Collectors.toList());
                data.setAttentionStudents(attentionList);
                data.setCountStudentsWithPoints((int) summaries.stream().filter(s -> s.getUnhandledViolations() > 0).count());
            }
        }

        return data;
    }

    private void loadClassStudentCounts(int classId, int academicYearId, TeacherDashboardData data) {
        String sql = "SELECT s.gender, COUNT(*) AS cnt "
                + "FROM class_enrollments ce "
                + "JOIN students s ON ce.student_id = s.id "
                + "WHERE ce.class_id = ? AND ce.academic_year_id = ? AND s.status = 'AKTIF' "
                + "GROUP BY s.gender";

        int total = 0;
        int male = 0;
        int female = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, academicYearId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String g = rs.getString("gender");
                    int count = rs.getInt("cnt");
                    total += count;
                    if ("L".equalsIgnoreCase(g)) male += count;
                    else if ("P".equalsIgnoreCase(g)) female += count;
                }
            }
        } catch (SQLException e) {
            // Log & biarkan default 0
        }

        data.setTotalStudents(total);
        data.setMaleCount(male);
        data.setFemaleCount(female);
    }

    private void loadTodayAttendance(int classId, TeacherDashboardData data) {
        String today = LocalDate.now().toString();
        String sql = "SELECT a.status, COUNT(*) AS cnt "
                + "FROM attendances a "
                + "JOIN class_enrollments ce ON a.enrollment_id = ce.id "
                + "WHERE ce.class_id = ? AND a.attendance_date = ? "
                + "GROUP BY a.status";

        int hadir = 0;
        int sakit = 0;
        int izin = 0;
        int alpa = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setString(2, today);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status");
                    int cnt = rs.getInt("cnt");
                    if ("HADIR".equalsIgnoreCase(st)) hadir = cnt;
                    else if ("SAKIT".equalsIgnoreCase(st)) sakit = cnt;
                    else if ("IZIN".equalsIgnoreCase(st)) izin = cnt;
                    else if ("ALPA".equalsIgnoreCase(st)) alpa = cnt;
                }
            }
        } catch (SQLException e) {
            // Log & biarkan default 0
        }

        data.setTodayHadir(hadir);
        data.setTodaySakit(sakit);
        data.setTodayIzin(izin);
        data.setTodayAlpa(alpa);

        int totalEnrolled = data.getTotalStudents();
        int totalRecorded = hadir + sakit + izin + alpa;
        data.setTodayBelumInput(Math.max(0, totalEnrolled - totalRecorded));

        double pct = (totalEnrolled > 0 && totalRecorded > 0)
                ? (hadir * 100.0) / totalEnrolled
                : 0.0;
        data.setAttendancePercentage(pct);
    }

    // ==========================================
    // 2. DASHBOARD GURU BK (Bimbingan Konseling)
    // ==========================================

    public BkDashboardData getBkDashboardData() {
        BkDashboardData data = new BkDashboardData();

        AcademicYear activeYear = academicYearDao.findActive();
        int academicYearId = (activeYear != null) ? activeYear.getId() : 1;
        data.setActiveAcademicYear(activeYear);

        // Agregasi kasus sanksi & siswa berisiko dari seluruh sekolah
        List<StudentDisciplineSummary> summaries = disciplineService.getDisciplineSummaries(null, academicYearId);

        int sp1 = 0;
        int sp2 = 0;
        int sp3 = 0;

        for (StudentDisciplineSummary s : summaries) {
            if (s.getUnhandledViolations() > 0) {
                if (s.getSanctionLevel() == SanctionLevel.PERINGATAN_SP1) sp1++;
                else if (s.getSanctionLevel() == SanctionLevel.PERINGATAN_SP2) sp2++;
                else if (s.getSanctionLevel() == SanctionLevel.PANGGILAN_ORANG_TUA) sp3++;
            }
        }

        data.setCountSp1(sp1);
        data.setCountSp2(sp2);
        data.setCountSp3(sp3);
        data.setTotalSpActive(sp1 + sp2 + sp3);

        // Kasus konseling aktif
        data.setActiveCounselings(counselingDao.countActiveCases());

        // Kasus selesai bulan ini
        data.setResolvedCounselingsThisMonth(countResolvedCounselingsThisMonth());

        // Pelanggaran baru minggu ini
        data.setTotalViolationsThisWeek(countViolationsThisWeek());

        // Top 5 Siswa dengan akumulasi poin tertinggi
        List<StudentDisciplineSummary> top5 = summaries.stream()
                .filter(s -> s.getTotalPoints() > 0)
                .sorted(Comparator.comparingInt(StudentDisciplineSummary::getTotalPoints).reversed())
                .limit(5)
                .collect(Collectors.toList());
        data.setTopRiskyStudents(top5);

        return data;
    }

    private int countResolvedCounselingsThisMonth() {
        String sql = "SELECT COUNT(*) FROM counselings "
                + "WHERE status = 'SELESAI' AND SUBSTR(session_date, 1, 7) = SUBSTR(date('now', 'localtime'), 1, 7)";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            // Ignore
        }
        return 0;
    }

    private int countViolationsThisWeek() {
        String sql = "SELECT COUNT(*) FROM violations "
                + "WHERE incident_date >= date('now', 'localtime', '-7 days')";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            // Ignore
        }
        return 0;
    }

    // ==========================================
    // 3. DASHBOARD ADMIN KESISWAAN
    // ==========================================

    public AdminDashboardData getAdminDashboardData() {
        AdminDashboardData data = new AdminDashboardData();

        data.setTotalStudents(studentDao.countTotal());
        data.setActiveStudents(studentDao.countActive());
        data.setTotalTeachers(teacherDao.countTotal());
        data.setTotalClasses(classRoomDao.countTotal());
        data.setPendingFeedbacks(feedbackDao.countUnread());

        AcademicYear activeYear = academicYearDao.findActive();
        int academicYearId = (activeYear != null) ? activeYear.getId() : 1;
        data.setActiveAcademicYear(activeYear);

        // Siswa berstatus sanksi aktif di sekolah (hanya dihitung jika masih memiliki pelanggaran belum tuntas)
        List<StudentDisciplineSummary> summaries = disciplineService.getDisciplineSummaries(null, academicYearId);
        int spCount = 0;
        for (StudentDisciplineSummary s : summaries) {
            if (s.getSanctionLevel() != null && s.getSanctionLevel() != SanctionLevel.AMAN) {
                if (s.getUnhandledViolations() > 0) {
                    spCount++;
                }
            }
        }
        data.setTotalActiveSp(spCount);

        // Pelanggaran hari ini
        String sqlToday = "SELECT COUNT(*) FROM violations WHERE incident_date = date('now', 'localtime')";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlToday)) {
            if (rs.next()) data.setTodayViolations(rs.getInt(1));
        } catch (SQLException ignored) {
        }

        return data;
    }

    // ==========================================
    // 4. DASHBOARD GURU PIKET
    // ==========================================

    public PiketDashboardData getPiketDashboardData() {
        PiketDashboardData data = new PiketDashboardData();
        AcademicYear activeYear = academicYearDao.findActive();
        data.setActiveAcademicYear(activeYear);
        data.setActiveStudents(studentDao.countActive());

        // Statistik Kehadiran Hari Ini
        String sqlTodayAtt = "SELECT "
                + "COALESCE(SUM(CASE WHEN a.status = 'HADIR' THEN 1 ELSE 0 END), 0) AS hadir, "
                + "COALESCE(SUM(CASE WHEN a.status = 'SAKIT' THEN 1 ELSE 0 END), 0) AS sakit, "
                + "COALESCE(SUM(CASE WHEN a.status = 'IZIN'  THEN 1 ELSE 0 END), 0) AS izin, "
                + "COALESCE(SUM(CASE WHEN a.status = 'ALPA'  THEN 1 ELSE 0 END), 0) AS alpa "
                + "FROM attendances a WHERE a.attendance_date = date('now', 'localtime')";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlTodayAtt)) {
            if (rs.next()) {
                data.setTodayHadir(rs.getInt("hadir"));
                data.setTodaySakit(rs.getInt("sakit"));
                data.setTodayIzin(rs.getInt("izin"));
                data.setTodayAlpa(rs.getInt("alpa"));
            }
        } catch (SQLException ignored) {}

        // Pelanggaran & Keterlambatan Hari Ini
        String todayStr = LocalDate.now().toString();
        List<Violation> todayViolations = disciplineService.findAllViolations(null, null, todayStr, todayStr);
        data.setTodayViolationsList(todayViolations);
        data.setTodayViolationsCount(todayViolations.size());

        int lateCount = 0;
        for (Violation v : todayViolations) {
            if (v.getViolationName() != null && v.getViolationName().toLowerCase().contains("terlambat")) {
                lateCount++;
            }
        }
        data.setTodayLateCount(lateCount);

        return data;
    }

    // ==========================================
    // DTO KELAS PENAMPUNG DATA
    // ==========================================

    public static class TeacherDashboardData {
        private Teacher teacher;
        private ClassRoom homeroomClass;
        private AcademicYear activeAcademicYear;
        private int totalStudents;
        private int maleCount;
        private int femaleCount;
        private int todayHadir;
        private int todaySakit;
        private int todayIzin;
        private int todayAlpa;
        private int todayBelumInput;
        private double attendancePercentage;
        private int countStudentsWithPoints;
        private List<StudentDisciplineSummary> attentionStudents = new ArrayList<>();

        public Teacher getTeacher() { return teacher; }
        public void setTeacher(Teacher teacher) { this.teacher = teacher; }

        public ClassRoom getHomeroomClass() { return homeroomClass; }
        public void setHomeroomClass(ClassRoom homeroomClass) { this.homeroomClass = homeroomClass; }

        public AcademicYear getActiveAcademicYear() { return activeAcademicYear; }
        public void setActiveAcademicYear(AcademicYear activeAcademicYear) { this.activeAcademicYear = activeAcademicYear; }

        public int getTotalStudents() { return totalStudents; }
        public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

        public int getMaleCount() { return maleCount; }
        public void setMaleCount(int maleCount) { this.maleCount = maleCount; }

        public int getFemaleCount() { return femaleCount; }
        public void setFemaleCount(int femaleCount) { this.femaleCount = femaleCount; }

        public int getTodayHadir() { return todayHadir; }
        public void setTodayHadir(int todayHadir) { this.todayHadir = todayHadir; }

        public int getTodaySakit() { return todaySakit; }
        public void setTodaySakit(int todaySakit) { this.todaySakit = todaySakit; }

        public int getTodayIzin() { return todayIzin; }
        public void setTodayIzin(int todayIzin) { this.todayIzin = todayIzin; }

        public int getTodayAlpa() { return todayAlpa; }
        public void setTodayAlpa(int todayAlpa) { this.todayAlpa = todayAlpa; }

        public int getTodayBelumInput() { return todayBelumInput; }
        public void setTodayBelumInput(int todayBelumInput) { this.todayBelumInput = todayBelumInput; }

        public double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }

        public int getCountStudentsWithPoints() { return countStudentsWithPoints; }
        public void setCountStudentsWithPoints(int countStudentsWithPoints) { this.countStudentsWithPoints = countStudentsWithPoints; }

        public List<StudentDisciplineSummary> getAttentionStudents() { return attentionStudents; }
        public void setAttentionStudents(List<StudentDisciplineSummary> attentionStudents) { this.attentionStudents = attentionStudents; }
    }

    public static class BkDashboardData {
        private AcademicYear activeAcademicYear;
        private int countSp1;
        private int countSp2;
        private int countSp3;
        private int totalSpActive;
        private int activeCounselings;
        private int resolvedCounselingsThisMonth;
        private int totalViolationsThisWeek;
        private List<StudentDisciplineSummary> topRiskyStudents = new ArrayList<>();

        public AcademicYear getActiveAcademicYear() { return activeAcademicYear; }
        public void setActiveAcademicYear(AcademicYear activeAcademicYear) { this.activeAcademicYear = activeAcademicYear; }

        public int getCountSp1() { return countSp1; }
        public void setCountSp1(int countSp1) { this.countSp1 = countSp1; }

        public int getCountSp2() { return countSp2; }
        public void setCountSp2(int countSp2) { this.countSp2 = countSp2; }

        public int getCountSp3() { return countSp3; }
        public void setCountSp3(int countSp3) { this.countSp3 = countSp3; }

        public int getTotalSpActive() { return totalSpActive; }
        public void setTotalSpActive(int totalSpActive) { this.totalSpActive = totalSpActive; }

        public int getActiveCounselings() { return activeCounselings; }
        public void setActiveCounselings(int activeCounselings) { this.activeCounselings = activeCounselings; }

        public int getResolvedCounselingsThisMonth() { return resolvedCounselingsThisMonth; }
        public void setResolvedCounselingsThisMonth(int resolvedCounselingsThisMonth) { this.resolvedCounselingsThisMonth = resolvedCounselingsThisMonth; }

        public int getTotalViolationsThisWeek() { return totalViolationsThisWeek; }
        public void setTotalViolationsThisWeek(int totalViolationsThisWeek) { this.totalViolationsThisWeek = totalViolationsThisWeek; }

        public List<StudentDisciplineSummary> getTopRiskyStudents() { return topRiskyStudents; }
        public void setTopRiskyStudents(List<StudentDisciplineSummary> topRiskyStudents) { this.topRiskyStudents = topRiskyStudents; }
    }

    public static class AdminDashboardData {
        private AcademicYear activeAcademicYear;
        private int totalStudents;
        private int activeStudents;
        private int totalTeachers;
        private int totalClasses;
        private int pendingFeedbacks;
        private int totalActiveSp;
        private int todayViolations;

        public AcademicYear getActiveAcademicYear() { return activeAcademicYear; }
        public void setActiveAcademicYear(AcademicYear activeAcademicYear) { this.activeAcademicYear = activeAcademicYear; }

        public int getTotalStudents() { return totalStudents; }
        public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

        public int getActiveStudents() { return activeStudents; }
        public void setActiveStudents(int activeStudents) { this.activeStudents = activeStudents; }

        public int getTotalTeachers() { return totalTeachers; }
        public void setTotalTeachers(int totalTeachers) { this.totalTeachers = totalTeachers; }

        public int getTotalClasses() { return totalClasses; }
        public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }

        public int getPendingFeedbacks() { return pendingFeedbacks; }
        public void setPendingFeedbacks(int pendingFeedbacks) { this.pendingFeedbacks = pendingFeedbacks; }

        public int getTotalActiveSp() { return totalActiveSp; }
        public void setTotalActiveSp(int totalActiveSp) { this.totalActiveSp = totalActiveSp; }

        public int getTodayViolations() { return todayViolations; }
        public void setTodayViolations(int todayViolations) { this.todayViolations = todayViolations; }
    }

    public static class PiketDashboardData {
        private AcademicYear activeAcademicYear;
        private int activeStudents;
        private int todayHadir;
        private int todaySakit;
        private int todayIzin;
        private int todayAlpa;
        private int todayLateCount;
        private int todayViolationsCount;
        private List<Violation> todayViolationsList = new ArrayList<>();

        public AcademicYear getActiveAcademicYear() { return activeAcademicYear; }
        public void setActiveAcademicYear(AcademicYear activeAcademicYear) { this.activeAcademicYear = activeAcademicYear; }

        public int getActiveStudents() { return activeStudents; }
        public void setActiveStudents(int activeStudents) { this.activeStudents = activeStudents; }

        public int getTodayHadir() { return todayHadir; }
        public void setTodayHadir(int todayHadir) { this.todayHadir = todayHadir; }

        public int getTodaySakit() { return todaySakit; }
        public void setTodaySakit(int todaySakit) { this.todaySakit = todaySakit; }

        public int getTodayIzin() { return todayIzin; }
        public void setTodayIzin(int todayIzin) { this.todayIzin = todayIzin; }

        public int getTodayAlpa() { return todayAlpa; }
        public void setTodayAlpa(int todayAlpa) { this.todayAlpa = todayAlpa; }

        public int getTodayLateCount() { return todayLateCount; }
        public void setTodayLateCount(int todayLateCount) { this.todayLateCount = todayLateCount; }

        public int getTodayViolationsCount() { return todayViolationsCount; }
        public void setTodayViolationsCount(int todayViolationsCount) { this.todayViolationsCount = todayViolationsCount; }

        public List<Violation> getTodayViolationsList() { return todayViolationsList; }
        public void setTodayViolationsList(List<Violation> todayViolationsList) { this.todayViolationsList = todayViolationsList; }
    }
}
