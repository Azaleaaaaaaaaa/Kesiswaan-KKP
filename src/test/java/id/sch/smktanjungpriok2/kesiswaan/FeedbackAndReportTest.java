package id.sch.smktanjungpriok2.kesiswaan;

import com.lowagie.text.pdf.PdfReader;
import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackResponse;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService.CounselingCategoryStat;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.portal.StudentPortalPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.report.ReportPanel;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelReportGenerator;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfReportGenerator;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackAndReportTest {

    private static FeedbackService feedbackService;
    private static ReportService reportService;
    private static StudentDao studentDao;

    private static User adminUser;
    private static User bkUser;
    private static User siswaUser;
    private static Student testStudent;

    @BeforeAll
    public static void setup() {
        System.setProperty("java.awt.headless", "true");
        DatabaseConfig.ensureDatabaseInitialized();

        feedbackService = new FeedbackService();
        reportService = new ReportService();
        studentDao = new StudentDao();

        adminUser = new User(1, "admin", "Administrator TU", "hash", Role.ADMIN, false, true);
        bkUser = new User(1, "admin", "Guru BK Test", "hash", Role.GURU_BK, false, true);

        long ts = System.currentTimeMillis();
        String nis = "NIS_FDB_" + ts;
        testStudent = new Student();
        testStudent.setNis(nis);
        testStudent.setNisn("009" + (ts % 10000000));
        testStudent.setFullName("Siswa Uji Aspirasi");
        testStudent.setGender("P");
        testStudent.setStatus("AKTIF");
        studentDao.create(testStudent, 1);

        siswaUser = new User(999, nis, "Siswa Uji Aspirasi", "hash", Role.SISWA, false, true);
    }

    @org.junit.jupiter.api.AfterAll
    public static void tearDown() {
        if (testStudent != null && testStudent.getId() > 0) {
            try {
                studentDao.delete(testStudent.getId());
            } catch (Exception ignored) {
            }
        }
        try (java.sql.Connection conn = DatabaseConfig.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM students WHERE nis LIKE 'NIS_FDB_%' OR nis LIKE 'NIS_D%'");
        } catch (Exception ignored) {
        }
    }

    @Test
    public void testSubmitAndReadAndReplyFeedback() {
        List<FeedbackCategory> categories = feedbackService.getAllCategories();
        assertFalse(categories.isEmpty(), "Harus ada minimal 3 kategori aspirasi bawaan.");

        int catId = categories.get(0).getId();
        int feedbackId = feedbackService.submitFeedback(
                testStudent.getId(),
                catId,
                "Usulan Perbaikan Kipas Angin Kelas",
                "Mohon perbaikan kipas angin di ruang kelas X AKL 1 karena mati.",
                siswaUser
        );
        assertTrue(feedbackId > 0, "ID aspirasi baru harus > 0");

        Feedback created = feedbackService.getFeedbackById(feedbackId, siswaUser);
        assertNotNull(created);
        assertEquals(FeedbackStatus.BARU, created.getStatus());
        assertEquals("Usulan Perbaikan Kipas Angin Kelas", created.getSubject());

        // Petugas membuka aspirasi -> otomatis berubah menjadi DIBACA
        feedbackService.markAsReadIfNew(feedbackId, adminUser);
        Feedback afterRead = feedbackService.getFeedbackById(feedbackId, adminUser);
        assertEquals(FeedbackStatus.DIBACA, afterRead.getStatus());

        // Petugas mengirim tanggapan resmi -> status berubah menjadi SELESAI
        int respId = feedbackService.addOfficialResponse(
                feedbackId,
                "Terima kasih atas masukannya. Teknisi sarana prasarana akan memperbaiki besok pagi.",
                FeedbackStatus.SELESAI,
                adminUser
        );
        assertTrue(respId > 0);

        Feedback afterReply = feedbackService.getFeedbackById(feedbackId, siswaUser);
        assertEquals(FeedbackStatus.SELESAI, afterReply.getStatus());
        assertEquals(1, afterReply.getResponseCount());

        List<FeedbackResponse> responses = feedbackService.getResponses(feedbackId);
        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getResponseText().contains("Teknisi sarana prasarana"));
    }

    @Test
    public void testFeedbackRbacAndModeration() {
        int catId = feedbackService.getAllCategories().get(0).getId();
        int feedbackId = feedbackService.submitFeedback(
                testStudent.getId(),
                catId,
                "Pesan Uji Moderasi",
                "Konten pesan untuk uji moderasi admin.",
                siswaUser
        );

        // Siswa tidak boleh mengirim tanggapan resmi sekolah
        assertThrows(SecurityException.class, () ->
                feedbackService.addOfficialResponse(feedbackId, "Balasan ilegal siswa", FeedbackStatus.SELESAI, siswaUser)
        );

        // Guru BK (bukan Admin) tidak boleh menyembunyikan pesan moderasi
        assertThrows(SecurityException.class, () ->
                feedbackService.setHiddenModeration(feedbackId, true, bkUser)
        );

        // Admin berhasil menyembunyikan pesan
        assertTrue(feedbackService.setHiddenModeration(feedbackId, true, adminUser));
        Feedback hiddenFb = feedbackService.getFeedbackById(feedbackId, adminUser);
        assertTrue(hiddenFb.isHidden());

        // Kembalikan status tampil
        assertTrue(feedbackService.setHiddenModeration(feedbackId, false, adminUser));
    }

    @Test
    public void testExcelReportExports() throws Exception {
        File dir = Files.createTempDirectory("kkp_excel_test").toFile();

        List<Student> students = reportService.getMasterStudentReport(null, "AKTIF");
        File f1 = new File(dir, "master_siswa.xlsx");
        ExcelReportGenerator.exportMasterStudents(f1, "Semua Kelas", students);
        assertTrue(f1.exists() && f1.length() > 0);
        try (FileInputStream fis = new FileInputStream(f1); XSSFWorkbook wb = new XSSFWorkbook(fis)) {
            assertEquals(1, wb.getNumberOfSheets());
        }

        List<AttendanceSummary> att = reportService.getAttendanceRecapReport(null, LocalDate.now().getYear(), LocalDate.now().getMonthValue());
        File f2 = new File(dir, "rekap_presensi.xlsx");
        ExcelReportGenerator.exportAttendanceRecap(f2, "Semua Kelas", "Oktober 2026", att);
        assertTrue(f2.exists() && f2.length() > 0);

        List<Violation> violations = reportService.getViolationReport(adminUser, null, null, null, null);
        List<StudentDisciplineSummary> discSummaries = reportService.getDisciplineSummaryReport(adminUser, null, null);
        File f3 = new File(dir, "laporan_disiplin.xlsx");
        ExcelReportGenerator.exportViolationReport(f3, "Semua Kelas", violations, discSummaries);
        assertTrue(f3.exists() && f3.length() > 0);
        try (FileInputStream fis = new FileInputStream(f3); XSSFWorkbook wb = new XSSFWorkbook(fis)) {
            assertEquals(2, wb.getNumberOfSheets());
        }

        List<CounselingCategoryStat> bkStats = reportService.getCounselingStatistics(null, null);
        File f4 = new File(dir, "statistik_bk.xlsx");
        ExcelReportGenerator.exportCounselingStats(f4, "Semester Ganjil", bkStats);
        assertTrue(f4.exists() && f4.length() > 0);
    }

    @Test
    public void testPdfReportExports() throws Exception {
        File dir = Files.createTempDirectory("kkp_pdf_test").toFile();

        List<Student> students = reportService.getMasterStudentReport(null, "AKTIF");
        File p1 = new File(dir, "master_siswa.pdf");
        PdfReportGenerator.exportMasterStudentsPdf(p1, "Semua Kelas", students);
        assertTrue(p1.exists() && p1.length() > 0);
        PdfReader r1 = new PdfReader(p1.getAbsolutePath());
        assertTrue(r1.getNumberOfPages() >= 1);
        r1.close();

        List<AttendanceSummary> att = reportService.getAttendanceRecapReport(null, LocalDate.now().getYear(), LocalDate.now().getMonthValue());
        File p2 = new File(dir, "rekap_presensi.pdf");
        PdfReportGenerator.exportAttendanceRecapPdf(p2, "Semua Kelas", "Oktober 2026", att);
        assertTrue(p2.exists() && p2.length() > 0);

        List<Violation> violations = reportService.getViolationReport(adminUser, null, null, null, null);
        List<StudentDisciplineSummary> discSummaries = reportService.getDisciplineSummaryReport(adminUser, null, null);
        File p3 = new File(dir, "laporan_disiplin.pdf");
        PdfReportGenerator.exportViolationReportPdf(p3, "Semua Kelas", violations, discSummaries);
        assertTrue(p3.exists() && p3.length() > 0);

        List<CounselingCategoryStat> bkStats = reportService.getCounselingStatistics(null, null);
        File p4 = new File(dir, "statistik_bk.pdf");
        PdfReportGenerator.exportCounselingStatsPdf(p4, "Semester Ganjil", bkStats);
        assertTrue(p4.exists() && p4.length() > 0);
    }

    @Test
    public void testSprint5PanelsInstantiationAndRefresh() {
        assertDoesNotThrow(() -> {
            FeedbackPanel feedbackPanel = new FeedbackPanel(adminUser);
            feedbackPanel.refreshData();

            ReportPanel reportPanel = new ReportPanel();
            reportPanel.refreshData();

            StudentPortalPanel portalPanel = new StudentPortalPanel(siswaUser);
            portalPanel.refreshData();
            portalPanel.showTab(1);
            portalPanel.showTab(2);
            portalPanel.showTab(0);
        });
    }

    @Test
    public void testResolveStudentForUserByNisnAndAutoLinking() {
        long ts = System.currentTimeMillis();
        String nis = "NIS_TEST_" + ts;
        String nisn = "010" + (ts % 10000000);
        Student s = new Student();
        s.setNis(nis);
        s.setNisn(nisn);
        s.setFullName("Siswa Resolusi NISN Test");
        s.setGender("L");
        s.setStatus("AKTIF");
        studentDao.create(s, 1);

        UserService userService = new UserService();
        id.sch.smktanjungpriok2.kesiswaan.config.AppSession.setSession(adminUser);
        User createdUser = null;
        try {
            // Akun login dengan username = NISN (berbeda dengan NIS)
            createdUser = userService.createUser(nisn, "Siswa Resolusi NISN Test", "password123", Role.SISWA, false, true);

            Student resolved = feedbackService.resolveStudentForUser(createdUser);
            assertNotNull(resolved, "Harus dapat menemukan siswa berdasarkan username = NISN.");
            assertEquals(s.getId(), resolved.getId());
            assertEquals(nis, resolved.getNis());
            assertEquals(nisn, resolved.getNisn());

            // Verifikasi auto-link user_id
            Student linked = studentDao.findByUserId(createdUser.getId());
            assertNotNull(linked, "User ID harus otomatis terhubung di tabel students.");
            assertEquals(s.getId(), linked.getId());
        } finally {
            studentDao.delete(s.getId());
            if (createdUser != null && createdUser.getId() > 0) {
                try {
                    userService.deleteUser(createdUser.getId(), -1);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Test
    public void testResolveStudentForUserByFullName() {
        long ts = System.currentTimeMillis();
        String nis = "NIS_FN_" + ts;
        String uniqueName = "Siswa Unik Nama " + ts;
        Student s = new Student();
        s.setNis(nis);
        s.setNisn("011" + (ts % 10000000));
        s.setFullName(uniqueName);
        s.setGender("P");
        s.setStatus("AKTIF");
        studentDao.create(s, 1);

        try {
            int testUserId = (int) ((ts + 1) % 100000);
            // Akun login dengan username kustom, tetapi fullName sama
            User nameUser = new User(testUserId, "custom_user_" + ts, uniqueName, "hash", Role.SISWA, false, true);

            Student resolved = feedbackService.resolveStudentForUser(nameUser);
            assertNotNull(resolved, "Harus dapat menemukan siswa berdasarkan Full Name.");
            assertEquals(s.getId(), resolved.getId());
        } finally {
            studentDao.delete(s.getId());
        }
    }

    @Test
    public void testResolveStudentForUserUnlinked() {
        long ts = System.currentTimeMillis();
        User unlinkedUser = new User(99999, "unlinked_" + ts, "Akun Belum Ada Siswa", "hash", Role.SISWA, false, true);

        Student resolved = feedbackService.resolveStudentForUser(unlinkedUser);
        assertNull(resolved, "Akun yang tidak memiliki kecocokan di master data siswa harus mengembalikan null.");

        assertDoesNotThrow(() -> {
            StudentPortalPanel portal = new StudentPortalPanel(unlinkedUser);
            portal.refreshData();
        }, "StudentPortalPanel harus menangani akun tak terhubung dengan anggun tanpa melempar NullPointerException.");
    }
}

