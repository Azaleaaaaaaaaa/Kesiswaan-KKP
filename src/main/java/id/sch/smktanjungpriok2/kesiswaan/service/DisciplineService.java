package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.SanctionActionDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ViolationDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Layanan aturan bisnis kedisiplinan siswa, kalkulasi akumulasi poin,
 * evaluasi ambang batas sanksi (SP 1, SP 2, SP 3), dan tindak lanjut.
 */
public class DisciplineService {

    public static final int DEFAULT_SP1_THRESHOLD = 30;
    public static final int DEFAULT_SP2_THRESHOLD = 60;
    public static final int DEFAULT_SP3_THRESHOLD = 100;

    private final ViolationDao violationDao;
    private final SanctionActionDao sanctionActionDao;
    private final AcademicYearDao academicYearDao;
    private final TeacherDao teacherDao;

    private int sp1Threshold = DEFAULT_SP1_THRESHOLD;
    private int sp2Threshold = DEFAULT_SP2_THRESHOLD;
    private int sp3Threshold = DEFAULT_SP3_THRESHOLD;

    public DisciplineService() {
        this(new ViolationDao(), new SanctionActionDao(), new AcademicYearDao(), new TeacherDao());
    }

    public DisciplineService(ViolationDao violationDao, SanctionActionDao sanctionActionDao, AcademicYearDao academicYearDao) {
        this(violationDao, sanctionActionDao, academicYearDao, new TeacherDao());
    }

    public DisciplineService(ViolationDao violationDao, SanctionActionDao sanctionActionDao, AcademicYearDao academicYearDao, TeacherDao teacherDao) {
        this.violationDao = violationDao;
        this.sanctionActionDao = sanctionActionDao;
        this.academicYearDao = academicYearDao;
        this.teacherDao = teacherDao;
    }

    public int getSp1Threshold() {
        return sp1Threshold;
    }

    public void setSp1Threshold(int sp1Threshold) {
        this.sp1Threshold = sp1Threshold;
    }

    public int getSp2Threshold() {
        return sp2Threshold;
    }

    public void setSp2Threshold(int sp2Threshold) {
        this.sp2Threshold = sp2Threshold;
    }

    public int getSp3Threshold() {
        return sp3Threshold;
    }

    public void setSp3Threshold(int sp3Threshold) {
        this.sp3Threshold = sp3Threshold;
    }

    // ==========================================
    // 1. PENCATATAN PELANGGARAN & EVALUASI POIN
    // ==========================================

    /**
     * Mencatat pelanggaran baru, memvalidasi otorisasi, dan mengevaluasi ambang batas sanksi.
     */
    public RecordResult recordViolation(Violation violation, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Pengguna tidak terautentikasi.");
        }
        if (currentUser.getRole() == Role.SISWA) {
            throw new SecurityException("Siswa tidak memiliki hak mencatat pelanggaran.");
        }
        if (violation == null) {
            throw new IllegalArgumentException("Data pelanggaran tidak boleh kosong.");
        }
        if (violation.getStudentId() <= 0) {
            throw new IllegalArgumentException("Siswa pelanggar wajib dipilih.");
        }
        if (violation.getViolationTypeId() <= 0) {
            throw new IllegalArgumentException("Jenis pelanggaran wajib dipilih.");
        }

        // Validasi tanggal kejadian (tidak boleh masa depan)
        validateIncidentDate(violation.getIncidentDate());

        // Hubungkan otomatis pelapor dengan akun pengguna yang sedang login
        if (currentUser.getId() > 0) {
            violation.setReportedByUserId(currentUser.getId());
        }
        if (violation.getReportedByTeacherId() == null || violation.getReportedByTeacherId() <= 0) {
            Teacher loggedInTeacher = null;
            if (currentUser.getId() > 0) {
                loggedInTeacher = teacherDao.findByUserId(currentUser.getId());
            }
            if (loggedInTeacher == null && currentUser.getFullName() != null && !currentUser.getFullName().isBlank()) {
                for (Teacher t : teacherDao.findAll()) {
                    if (t.getFullName().equalsIgnoreCase(currentUser.getFullName().trim())) {
                        loggedInTeacher = t;
                        break;
                    }
                }
            }
            if (loggedInTeacher != null) {
                violation.setReportedByTeacherId(loggedInTeacher.getId());
                violation.setReporterName(loggedInTeacher.getFullName());
            } else {
                violation.setReporterName(currentUser.getDisplayName());
            }
        } else if (violation.getReporterName() == null || violation.getReporterName().isBlank()) {
            Teacher repT = teacherDao.findById(violation.getReportedByTeacherId());
            violation.setReporterName(repT != null ? repT.getFullName() : currentUser.getDisplayName());
        }

        // Tahun ajaran aktif otomatis jika belum ditentukan
        if (violation.getAcademicYearId() <= 0) {
            AcademicYear activeAy = academicYearDao.findActive();
            if (activeAy != null) {
                violation.setAcademicYearId(activeAy.getId());
            } else {
                violation.setAcademicYearId(1);
            }
        }

        // Hitung poin sebelum pelanggaran
        int previousPoints = violationDao.calculateStudentPoints(violation.getStudentId(), violation.getAcademicYearId());
        SanctionLevel prevLevel = determineSanctionLevel(previousPoints);

        // Simpan transaksi pelanggaran dan sanksi awal secara atomik dalam 1 transaksi JDBC
        int violationId;
        try (java.sql.Connection conn = id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                violationId = violationDao.insertViolation(conn, violation);
                violation.setId(violationId);

                SanctionAction sa = new SanctionAction();
                sa.setViolationId(violationId);
                sa.setActionType("Pencatatan Poin & Pembinaan Awal");
                sa.setStatus(SanctionStatus.PROSES);
                sa.setFollowUpDate(violation.getIncidentDate());
                sa.setHandledByTeacherId(violation.getReportedByTeacherId());
                sa.setNotes("Pelanggaran dicatat oleh guru/petugas.");
                sanctionActionDao.insertSanction(conn, sa);

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Gagal menyimpan pelanggaran dan tindak lanjut awal: " + e.getMessage(), e);
        }

        // Hitung poin total terbaru
        int newTotalPoints = violationDao.calculateStudentPoints(violation.getStudentId(), violation.getAcademicYearId());
        SanctionLevel newLevel = determineSanctionLevel(newTotalPoints);

        boolean triggered = newLevel != prevLevel && newLevel != SanctionLevel.AMAN;
        String alertMsg = null;
        if (triggered) {
            alertMsg = "PERHATIAN: Akumulasi poin siswa mencapai " + newTotalPoints + " poin. Status sanksi meningkat menjadi "
                    + newLevel.getDisplayName() + "!";
        }

        return new RecordResult(violation, previousPoints, newTotalPoints, prevLevel, newLevel, triggered, alertMsg);
    }

    public boolean deleteViolation(int violationId, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Pengguna tidak terautentikasi.");
        }
        if (currentUser.getRole() == Role.SISWA) {
            throw new SecurityException("Siswa tidak memiliki wewenang menghapus data pelanggaran.");
        }
        return violationDao.deleteViolation(violationId);
    }

    public int getStudentTotalPoints(int studentId, int academicYearId) {
        return violationDao.calculateStudentPoints(studentId, academicYearId);
    }

    public SanctionLevel determineSanctionLevel(int totalPoints) {
        return SanctionLevel.fromPoints(totalPoints, sp1Threshold, sp2Threshold, sp3Threshold);
    }

    public List<StudentDisciplineSummary> getDisciplineSummaries(Integer classId, int academicYearId) {
        if (academicYearId <= 0) {
            AcademicYear ay = academicYearDao.findActive();
            academicYearId = (ay != null) ? ay.getId() : 1;
        }
        List<StudentDisciplineSummary> summaries = violationDao.getDisciplineSummaries(classId, academicYearId);
        for (StudentDisciplineSummary s : summaries) {
            s.setSanctionLevel(determineSanctionLevel(s.getTotalPoints()));
        }
        return summaries;
    }

    public List<Violation> findAllViolations(Integer classId, String search, String startDate, String endDate) {
        return violationDao.findAllViolations(classId, search, startDate, endDate, null);
    }

    public List<Violation> findAllViolations(Integer classId, String search, String startDate, String endDate, Integer reporterTeacherId) {
        return violationDao.findAllViolations(classId, search, startDate, endDate, reporterTeacherId);
    }

    public List<Violation> findViolationsByStudent(int studentId, int academicYearId) {
        return violationDao.findViolationsByStudent(studentId, academicYearId);
    }

    public List<ViolationType> findAllTypes() {
        return violationDao.findAllTypes();
    }

    public ViolationType findTypeById(int id) {
        return violationDao.findTypeById(id);
    }

    public int saveType(ViolationType type, User currentUser) {
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK)) {
            throw new SecurityException("Hanya Administrator atau Guru BK yang berhak mengelola master jenis pelanggaran.");
        }
        if (type == null || type.getName() == null || type.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama jenis pelanggaran tidak boleh kosong.");
        }
        if (type.getPoints() <= 0) {
            throw new IllegalArgumentException("Bobot poin pelanggaran minimal 1 poin.");
        }
        return violationDao.saveType(type);
    }

    public boolean deleteType(int id, User currentUser) {
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK)) {
            throw new SecurityException("Hanya Administrator atau Guru BK yang berhak menghapus jenis pelanggaran.");
        }
        return violationDao.deleteType(id);
    }

    // ==========================================
    // 2. TINDAK LANJUT / SANKSI
    // ==========================================

    public List<SanctionAction> getSanctionsForViolation(int violationId) {
        return sanctionActionDao.findByViolationId(violationId);
    }

    public int recordSanctionFollowUp(SanctionAction action, User currentUser) {
        if (currentUser == null || currentUser.getRole() == Role.SISWA) {
            throw new SecurityException("Pengguna tidak berhak mencatat tindak lanjut sanksi.");
        }
        if (action == null || action.getViolationId() <= 0) {
            throw new IllegalArgumentException("Data sanksi tidak valid.");
        }
        return sanctionActionDao.insertSanction(action);
    }

    public boolean resolveSanction(int sanctionId, String notes, String followUpDate, Integer teacherId, User currentUser) {
        if (currentUser == null || currentUser.getRole() == Role.SISWA) {
            throw new SecurityException("Pengguna tidak berhak menyelesaikan sanksi.");
        }
        return sanctionActionDao.updateStatus(sanctionId, SanctionStatus.SELESAI, notes, followUpDate, teacherId);
    }

    // ==========================================
    // VALIDASI HELPER
    // ==========================================

    private void validateIncidentDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Tanggal kejadian tidak boleh kosong.");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD: " + dateStr);
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal kejadian tidak boleh di masa depan (" + dateStr + ").");
        }
    }

    // ==========================================
    // KELAS DTO HASIL PENCATATAN
    // ==========================================

    public static class RecordResult {
        private final Violation violation;
        private final int previousPoints;
        private final int newTotalPoints;
        private final SanctionLevel previousSanctionLevel;
        private final SanctionLevel newSanctionLevel;
        private final boolean thresholdTriggered;
        private final String alertMessage;

        public RecordResult(Violation violation, int previousPoints, int newTotalPoints,
                            SanctionLevel previousSanctionLevel, SanctionLevel newSanctionLevel,
                            boolean thresholdTriggered, String alertMessage) {
            this.violation = violation;
            this.previousPoints = previousPoints;
            this.newTotalPoints = newTotalPoints;
            this.previousSanctionLevel = previousSanctionLevel;
            this.newSanctionLevel = newSanctionLevel;
            this.thresholdTriggered = thresholdTriggered;
            this.alertMessage = alertMessage;
        }

        public Violation getViolation() {
            return violation;
        }

        public int getPreviousPoints() {
            return previousPoints;
        }

        public int getNewTotalPoints() {
            return newTotalPoints;
        }

        public SanctionLevel getPreviousSanctionLevel() {
            return previousSanctionLevel;
        }

        public SanctionLevel getNewSanctionLevel() {
            return newSanctionLevel;
        }

        public boolean isThresholdTriggered() {
            return thresholdTriggered;
        }

        public String getAlertMessage() {
            return alertMessage;
        }
    }
}
