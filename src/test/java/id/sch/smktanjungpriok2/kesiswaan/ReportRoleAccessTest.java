package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingDetailItem;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.report.ReportPanel;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelReportGenerator;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfReportGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReportRoleAccessTest {

    private static ReportService reportService;
    private static UserDao userDao;
    private static ClassRoomDao classRoomDao;
    private static TeacherDao teacherDao;

    private static User adminUser;
    private static User bkUser;
    private static User kepsekUser;
    private static User guruUser;
    private static User piketUser;

    @BeforeAll
    public static void setUp() {
        reportService = new ReportService();
        userDao = new UserDao();
        classRoomDao = new ClassRoomDao();
        teacherDao = new TeacherDao();

        adminUser = userDao.findByUsername("admin").orElse(null);
        bkUser = userDao.findByUsername("bk").orElse(null);
        kepsekUser = userDao.findByUsername("kepsek").orElse(null);

        // Fallbacks for testing in case DB doesn't have default rows
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setId(1);
            adminUser.setUsername("admin");
            adminUser.setRole(Role.ADMIN);
        }
        id.sch.smktanjungpriok2.kesiswaan.config.AppSession.setSession(adminUser);
        if (bkUser == null) {
            bkUser = new User();
            bkUser.setId(2);
            bkUser.setUsername("bk");
            bkUser.setRole(Role.GURU_BK);
        }
        if (kepsekUser == null) {
            kepsekUser = new User();
            kepsekUser.setId(3);
            kepsekUser.setUsername("kepsek");
            kepsekUser.setRole(Role.KEPALA_SEKOLAH);
        }

        guruUser = new User();
        guruUser.setId(881);
        guruUser.setUsername("guru_mapel_test");
        guruUser.setFullName("Guru Mapel Test");
        guruUser.setRole(Role.GURU);

        piketUser = new User();
        piketUser.setId(882);
        piketUser.setUsername("guru_piket_test");
        piketUser.setFullName("Guru Piket Test");
        piketUser.setRole(Role.GURU_PIKET);
    }

    @Test
    public void testAdminBkAndKepsekHaveFullAccess() {
        // Admin
        assertDoesNotThrow(() -> {
            Integer authorizedClassId = reportService.authorizeDisciplineAccess(adminUser, null);
            assertNull(authorizedClassId, "Admin harus diizinkan meminta seluruh kelas (null).");
            reportService.getViolationReport(adminUser, null, null, null, null);
            reportService.getDisciplineSummaryReport(adminUser, null, null);
        });

        // Guru BK
        assertDoesNotThrow(() -> {
            Integer authorizedClassId = reportService.authorizeDisciplineAccess(bkUser, null);
            assertNull(authorizedClassId, "Guru BK harus diizinkan meminta seluruh kelas (null).");
            reportService.getViolationReport(bkUser, null, null, null, null);
            reportService.getDisciplineSummaryReport(bkUser, null, null);
        });

        // Kepala Sekolah
        assertDoesNotThrow(() -> {
            Integer authorizedClassId = reportService.authorizeDisciplineAccess(kepsekUser, null);
            assertNull(authorizedClassId, "Kepala Sekolah harus diizinkan meminta seluruh kelas (null).");
            reportService.getViolationReport(kepsekUser, null, null, null, null);
            reportService.getDisciplineSummaryReport(kepsekUser, null, null);
        });
    }

    @Test
    public void testGuruAndPiketAreDeniedFromDisciplineReports() {
        // Guru Mapel harus mendapat SecurityException
        SecurityException exGuru = assertThrows(SecurityException.class, () -> {
            reportService.authorizeDisciplineAccess(guruUser, null);
        });
        assertTrue(exGuru.getMessage().contains("tidak memiliki izin"));

        assertThrows(SecurityException.class, () -> {
            reportService.getViolationReport(guruUser, null, null, null, null);
        });
        assertThrows(SecurityException.class, () -> {
            reportService.getDisciplineSummaryReport(guruUser, null, null);
        });

        // Guru Piket harus mendapat SecurityException
        SecurityException exPiket = assertThrows(SecurityException.class, () -> {
            reportService.authorizeDisciplineAccess(piketUser, null);
        });
        assertTrue(exPiket.getMessage().contains("tidak memiliki izin"));

        assertThrows(SecurityException.class, () -> {
            reportService.getViolationReport(piketUser, null, null, null, null);
        });
        assertThrows(SecurityException.class, () -> {
            reportService.getDisciplineSummaryReport(piketUser, null, null);
        });
    }

    @Test
    public void testWaliKelasScopedAccessAndDenialOnOtherClass() {
        // Buat user & teacher sementara untuk wali kelas
        long ts = System.currentTimeMillis();
        UserService userService = new UserService();
        User waliUser = null;
        Teacher teacher = null;
        ClassRoom classRoom = null;

        try {
            waliUser = userService.createUser("wali_test_" + ts, "Wali Kelas Test " + ts, "password123", Role.WALI_KELAS, false, true);

            teacher = new Teacher();
            teacher.setNip("NIP_" + ts);
            teacher.setFullName("Wali Kelas Test " + ts);
            teacher.setUserId(waliUser.getId());
            teacher.setGender("L");
            teacher.setPhoneNumber("08123456789");
            teacherDao.create(teacher);
            int teacherId = teacher.getId();

            classRoom = new ClassRoom();
            classRoom.setDepartmentId(1);
            classRoom.setClassName("TEST_ROMBEL_" + ts);
            classRoom.setGradeLevel("X");
            classRoom.setHomeroomTeacherId(teacherId);
            classRoomDao.create(classRoom);
            int classId = classRoom.getId();

            // 1. Wali kelas mengakses rombel binaannya -> Berhasil
            Integer authorizedId = reportService.authorizeDisciplineAccess(waliUser, classId);
            assertEquals(classId, authorizedId);

            final User finalWali = waliUser;
            final int finalClassId = classId;
            assertDoesNotThrow(() -> {
                reportService.getViolationReport(finalWali, finalClassId, null, null, null);
                reportService.getDisciplineSummaryReport(finalWali, finalClassId, null);
            });

            // 2. Wali kelas mencoba meminta seluruh kelas (null) -> ditolak SecurityException
            assertThrows(SecurityException.class, () -> {
                reportService.authorizeDisciplineAccess(finalWali, 999999);
            });

        } finally {
            if (classRoom != null && classRoom.getId() > 0) {
                try {
                    classRoomDao.delete(classRoom.getId());
                } catch (Exception ignored) {
                }
            }
            if (teacher != null && teacher.getId() > 0) {
                try {
                    teacherDao.delete(teacher.getId());
                } catch (Exception ignored) {
                }
            }
            if (waliUser != null && waliUser.getId() > 0) {
                try {
                    userService.deleteUser(waliUser.getId(), -1);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Test
    public void testReportPanelRolePermissionsAndUiLockCard() {
        // Admin
        ReportPanel adminPanel = new ReportPanel(adminUser);
        assertTrue(adminPanel.canAccessFullDisciplineReport());
        assertTrue(adminPanel.canViewDisciplineReportCard());

        // Guru BK
        ReportPanel bkPanel = new ReportPanel(bkUser);
        assertTrue(bkPanel.canAccessFullDisciplineReport());
        assertTrue(bkPanel.canViewDisciplineReportCard());

        // Kepala Sekolah
        ReportPanel kepsekPanel = new ReportPanel(kepsekUser);
        assertTrue(kepsekPanel.canAccessFullDisciplineReport());
        assertTrue(kepsekPanel.canViewDisciplineReportCard());

        // Guru Mapel -> Harusnya tidak canViewDisciplineReportCard (akan menampilkan UI-A Lock Card)
        ReportPanel guruPanel = new ReportPanel(guruUser);
        assertFalse(guruPanel.canAccessFullDisciplineReport());
        assertFalse(guruPanel.canAccessHomeroomDisciplineReport());
        assertFalse(guruPanel.canViewDisciplineReportCard(), "Guru mapel harus memicu kartu akses terbatas UI-A.");

        // Guru Piket -> Harusnya tidak canViewDisciplineReportCard
        ReportPanel piketPanel = new ReportPanel(piketUser);
        assertFalse(piketPanel.canAccessFullDisciplineReport());
        assertFalse(piketPanel.canAccessHomeroomDisciplineReport());
        assertFalse(piketPanel.canViewDisciplineReportCard(), "Guru piket harus memicu kartu akses terbatas UI-A.");
    }

    @Test
    public void testHomeroomReassignmentLifecycleAndRoleSynchronization() {
        long ts = System.currentTimeMillis();
        UserService userService = new UserService();
        id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService masterDataService = new id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService();

        User userA = null;
        User userB = null;
        Teacher teacherA = null;
        Teacher teacherB = null;
        ClassRoom classRoom = null;

        try {
            // 1. Buat Guru A dan Guru B dengan peran awal GURU (Pengajar)
            userA = userService.createUser("guru_a_" + ts, "Guru A " + ts, "password123", Role.GURU, false, true);
            teacherA = new Teacher();
            teacherA.setNip("NIP_A_" + ts);
            teacherA.setFullName("Guru A " + ts);
            teacherA.setUserId(userA.getId());
            teacherA.setGender("L");
            teacherDao.create(teacherA);

            userB = userService.createUser("guru_b_" + ts, "Guru B " + ts, "password123", Role.GURU, false, true);
            teacherB = new Teacher();
            teacherB.setNip("NIP_B_" + ts);
            teacherB.setFullName("Guru B " + ts);
            teacherB.setUserId(userB.getId());
            teacherB.setGender("P");
            teacherDao.create(teacherB);

            // Awal: keduanya adalah GURU
            assertEquals(Role.GURU, userDao.findById(userA.getId()).get().getRole());
            assertEquals(Role.GURU, userDao.findById(userB.getId()).get().getRole());

            // 2. Buat kelas baru dan assign Guru A sebagai Wali Kelas
            classRoom = new ClassRoom();
            classRoom.setDepartmentId(1);
            classRoom.setClassName("KELAS_LIFECYCLE_" + ts);
            classRoom.setGradeLevel("XI");
            classRoom.setHomeroomTeacherId(teacherA.getId());
            masterDataService.saveClass(classRoom);
            assertTrue(classRoom.getId() > 0);

            // Verifikasi Guru A otomatis naik menjadi WALI_KELAS
            User refreshedUserA = userDao.findById(userA.getId()).get();
            assertEquals(Role.WALI_KELAS, refreshedUserA.getRole(), "Guru A harus otomatis dipromosikan ke WALI_KELAS.");

            // Verifikasi ReportPanel Guru A mengenali hak akses wali kelas
            ReportPanel panelA = new ReportPanel(refreshedUserA);
            assertTrue(panelA.canAccessHomeroomDisciplineReport(), "Guru A harus dapat mengakses laporan rombel binaan.");
            assertTrue(panelA.canViewDisciplineReportCard());

            // 3. Pergantian Wali Kelas: Admin mengubah wali kelas dari Guru A ke Guru B
            classRoom.setHomeroomTeacherId(teacherB.getId());
            masterDataService.saveClass(classRoom);

            // Verifikasi Guru B otomatis naik menjadi WALI_KELAS
            User refreshedUserB = userDao.findById(userB.getId()).get();
            assertEquals(Role.WALI_KELAS, refreshedUserB.getRole(), "Guru B harus otomatis dipromosikan ke WALI_KELAS.");

            // Verifikasi Guru A otomatis turun kembali menjadi GURU
            User downgradedUserA = userDao.findById(userA.getId()).get();
            assertEquals(Role.GURU, downgradedUserA.getRole(), "Guru A harus otomatis kembali ke GURU karena sudah tidak memegang kelas.");

            // Verifikasi hak akses Guru A langsung terkunci di ReportPanel
            ReportPanel demotedPanelA = new ReportPanel(downgradedUserA);
            assertFalse(demotedPanelA.canAccessHomeroomDisciplineReport(), "Guru A harus kehilangan akses wali kelas setelah diganti.");
            assertFalse(demotedPanelA.canViewDisciplineReportCard());

            // Verifikasi hak akses Guru B terbuka di ReportPanel
            ReportPanel panelB = new ReportPanel(refreshedUserB);
            assertTrue(panelB.canAccessHomeroomDisciplineReport(), "Guru B harus memiliki akses wali kelas setelah ditunjuk.");
            assertTrue(panelB.canViewDisciplineReportCard());

            // 4. Penghapusan Kelas: Hapus kelas dari sistem
            masterDataService.deleteClass(classRoom.getId());

            // Verifikasi Guru B otomatis turun kembali menjadi GURU
            User downgradedUserB = userDao.findById(userB.getId()).get();
            assertEquals(Role.GURU, downgradedUserB.getRole(), "Guru B harus kembali menjadi GURU setelah kelas dihapus.");

            ReportPanel demotedPanelB = new ReportPanel(downgradedUserB);
            assertFalse(demotedPanelB.canAccessHomeroomDisciplineReport());
            assertFalse(demotedPanelB.canViewDisciplineReportCard());

        } finally {
            if (classRoom != null && classRoom.getId() > 0) {
                try {
                    classRoomDao.delete(classRoom.getId());
                } catch (Exception ignored) {
                }
            }
            if (teacherA != null && teacherA.getId() > 0) {
                try {
                    teacherDao.delete(teacherA.getId());
                } catch (Exception ignored) {
                }
            }
            if (teacherB != null && teacherB.getId() > 0) {
                try {
                    teacherDao.delete(teacherB.getId());
                } catch (Exception ignored) {
                }
            }
            if (userA != null && userA.getId() > 0) {
                try {
                    userService.deleteUser(userA.getId(), -1);
                } catch (Exception ignored) {
                }
            }
            if (userB != null && userB.getId() > 0) {
                try {
                    userService.deleteUser(userB.getId(), -1);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Test
    public void testCounselingDetailReportAccessAndGeneration() throws Exception {
        // 1. Admin, BK, dan Kepala Sekolah dapat mengakses getCounselingDetailReport tanpa exception
        List<CounselingDetailItem> adminItems = reportService.getCounselingDetailReport(adminUser, null, null, null, null);
        assertNotNull(adminItems, "Admin harus berhasil mengambil list detail kasus BK.");

        List<CounselingDetailItem> bkItems = reportService.getCounselingDetailReport(bkUser, null, null, null, null);
        assertNotNull(bkItems, "Guru BK harus berhasil mengambil list detail kasus BK.");

        List<CounselingDetailItem> kepsekItems = reportService.getCounselingDetailReport(kepsekUser, null, null, null, null);
        assertNotNull(kepsekItems, "Kepala Sekolah harus berhasil mengambil list detail kasus BK.");

        // 2. Role GURU dan GURU_PIKET tidak boleh mengakses detail (harus melempar SecurityException)
        assertThrows(SecurityException.class, () -> {
            reportService.getCounselingDetailReport(guruUser, null, null, null, null);
        }, "Guru pengajar tidak boleh mengakses laporan detail kasus siswa.");

        assertThrows(SecurityException.class, () -> {
            reportService.getCounselingDetailReport(piketUser, null, null, null, null);
        }, "Guru piket tidak boleh mengakses laporan detail kasus siswa.");

        // 3. Uji pembuatan berkas resmi PDF & Excel untuk Laporan Detail BK
        File tempPdf = File.createTempFile("test_counseling_detail_", ".pdf");
        tempPdf.deleteOnExit();
        PdfReportGenerator.exportCounselingDetailPdf(tempPdf, "Kelas: Semua | Status: Semua | Periode: Uji Coba", adminItems);
        assertTrue(tempPdf.exists(), "Berkas PDF detail BK harus berhasil dibuat.");
        assertTrue(tempPdf.length() > 0, "Ukuran berkas PDF detail BK tidak boleh kosong.");

        File tempExcel = File.createTempFile("test_counseling_detail_", ".xlsx");
        tempExcel.deleteOnExit();
        ExcelReportGenerator.exportCounselingDetailExcel(tempExcel, "Kelas: Semua | Status: Semua | Periode: Uji Coba", adminItems);
        assertTrue(tempExcel.exists(), "Berkas Excel detail BK harus berhasil dibuat.");
        assertTrue(tempExcel.length() > 0, "Ukuran berkas Excel detail BK tidak boleh kosong.");
    }

    @Test
    public void testFeedbackReportAccessAndGeneration() throws Exception {
        User waliUser = new User(883, "wali_test", "Wali Kelas Test", "hash", Role.WALI_KELAS, false, true);
        User siswaUser = new User(884, "siswa_test", "Siswa Test", "hash", Role.SISWA, false, true);

        // 1. Admin dan Kepala Sekolah dapat mengakses getFeedbackReport tanpa exception
        List<Feedback> adminFeedbacks = reportService.getFeedbackReport(adminUser, "SEMUA", null, null, null, null);
        assertNotNull(adminFeedbacks, "Admin harus berhasil mengambil list laporan aspirasi.");

        List<Feedback> kepsekFeedbacks = reportService.getFeedbackReport(kepsekUser, "SEMUA", null, null, null, null);
        assertNotNull(kepsekFeedbacks, "Kepala Sekolah harus berhasil mengambil list laporan aspirasi.");

        // 2. Role GURU, GURU_PIKET, WALI_KELAS, GURU_BK, SISWA tidak boleh mengakses laporan aspirasi (SecurityException)
        assertThrows(SecurityException.class, () ->
                reportService.getFeedbackReport(guruUser, "SEMUA", null, null, null, null),
                "Guru pengajar tidak boleh mengakses laporan aspirasi.");

        assertThrows(SecurityException.class, () ->
                reportService.getFeedbackReport(piketUser, "SEMUA", null, null, null, null),
                "Guru piket tidak boleh mengakses laporan aspirasi.");

        assertThrows(SecurityException.class, () ->
                reportService.getFeedbackReport(waliUser, "SEMUA", null, null, null, null),
                "Wali kelas tidak boleh mengakses laporan aspirasi.");

        assertThrows(SecurityException.class, () ->
                reportService.getFeedbackReport(bkUser, "SEMUA", null, null, null, null),
                "Guru BK tidak boleh mengakses laporan aspirasi.");

        assertThrows(SecurityException.class, () ->
                reportService.getFeedbackReport(siswaUser, "SEMUA", null, null, null, null),
                "Siswa tidak boleh mengakses laporan aspirasi.");

        // 3. Verifikasi canAccessFeedbackReport pada ReportPanel
        ReportPanel adminPanel = new ReportPanel(adminUser);
        assertTrue(adminPanel.canAccessFeedbackReport(), "Admin harus memiliki akses laporan aspirasi di ReportPanel.");

        ReportPanel kepsekPanel = new ReportPanel(kepsekUser);
        assertTrue(kepsekPanel.canAccessFeedbackReport(), "Kepala Sekolah harus memiliki akses laporan aspirasi di ReportPanel.");

        ReportPanel guruPanel = new ReportPanel(guruUser);
        assertFalse(guruPanel.canAccessFeedbackReport(), "Guru tidak boleh memiliki akses laporan aspirasi di ReportPanel.");

        ReportPanel piketPanel = new ReportPanel(piketUser);
        assertFalse(piketPanel.canAccessFeedbackReport(), "Guru piket tidak boleh memiliki akses laporan aspirasi di ReportPanel.");

        ReportPanel bkPanel = new ReportPanel(bkUser);
        assertFalse(bkPanel.canAccessFeedbackReport(), "Guru BK tidak boleh memiliki akses laporan aspirasi di ReportPanel.");

        ReportPanel waliPanel = new ReportPanel(waliUser);
        assertFalse(waliPanel.canAccessFeedbackReport(), "Wali kelas tidak boleh memiliki akses laporan aspirasi di ReportPanel.");

        // 4. Uji pembuatan berkas resmi PDF & Excel untuk Laporan Aspirasi Masuk
        File tempPdf = File.createTempFile("test_feedback_report_", ".pdf");
        tempPdf.deleteOnExit();
        PdfReportGenerator.exportFeedbackReportPdf(tempPdf, "Tipe: Semua | Kategori: Semua | Status: Semua | Periode: Uji Coba", adminFeedbacks);
        assertTrue(tempPdf.exists(), "Berkas PDF laporan aspirasi harus berhasil dibuat.");
        assertTrue(tempPdf.length() > 0, "Ukuran berkas PDF laporan aspirasi tidak boleh kosong.");

        File tempExcel = File.createTempFile("test_feedback_report_", ".xlsx");
        tempExcel.deleteOnExit();
        ExcelReportGenerator.exportFeedbackReport(tempExcel, "Tipe: Semua | Kategori: Semua | Status: Semua | Periode: Uji Coba", adminFeedbacks);
        assertTrue(tempExcel.exists(), "Berkas Excel laporan aspirasi harus berhasil dibuat.");
        assertTrue(tempExcel.length() > 0, "Ukuran berkas Excel laporan aspirasi tidak boleh kosong.");
    }
}
