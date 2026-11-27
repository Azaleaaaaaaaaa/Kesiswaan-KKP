package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.FeedbackCategoryDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackDetailDialog;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.TeacherFeedbackSubmissionDialog;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TeacherFeedbackRestructureTest {

    private static FeedbackService feedbackService;
    private static FeedbackCategoryDao categoryDao;
    private static StudentDao studentDao;

    private static User adminUser;
    private static User kepsekUser;
    private static User guruBkUser;
    private static User waliKelasUser;
    private static User guruPengajarUser;
    private static User guruPiketUser;
    private static User siswaUser;
    private static Student testStudent;

    @BeforeAll
    public static void setup() {
        System.setProperty("java.awt.headless", "true");
        DatabaseConfig.ensureDatabaseInitialized();

        feedbackService = new FeedbackService();
        categoryDao = new FeedbackCategoryDao();
        studentDao = new StudentDao();

        adminUser = new User(1, "admin", "Administrator TU", "hash", Role.ADMIN, false, true);
        kepsekUser = new User(2, "kepsek", "Kepala Sekolah", "hash", Role.KEPALA_SEKOLAH, false, true);
        guruBkUser = new User(3, "bk_user", "Guru BK Konselor", "hash", Role.GURU_BK, false, true);
        waliKelasUser = new User(4, "wali_user", "Wali Kelas X AKL 1", "hash", Role.WALI_KELAS, false, true);
        guruPengajarUser = new User(5, "guru_mapel", "Guru Pengajar Matematika", "hash", Role.GURU, false, true);
        guruPiketUser = new User(6, "guru_piket", "Guru Piket Gerbang", "hash", Role.GURU_PIKET, false, true);

        long ts = System.currentTimeMillis();
        String nis = "NIS_TFB_" + ts;
        testStudent = new Student();
        testStudent.setNis(nis);
        testStudent.setNisn("008" + (ts % 10000000));
        testStudent.setFullName("Siswa Pengujian Aspirasi");
        testStudent.setGender("L");
        testStudent.setStatus("AKTIF");
        studentDao.create(testStudent, 1);

        siswaUser = new User(998, nis, "Siswa Pengujian Aspirasi", "hash", Role.SISWA, false, true);
    }

    @AfterAll
    public static void tearDown() {
        if (testStudent != null && testStudent.getId() > 0) {
            try {
                studentDao.delete(testStudent.getId());
            } catch (Exception ignored) {
            }
        }
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM feedbacks WHERE subject LIKE 'Uji Aspirasi Guru%' OR subject LIKE 'Uji Aspirasi Siswa%'");
        } catch (Exception ignored) {
        }
    }

    @Test
    public void testTeacherFeedbackSubmissionSuccess() {
        List<FeedbackCategory> categories = feedbackService.getTeacherCategories();
        assertFalse(categories.isEmpty(), "Kategori aspirasi guru harus tersedia.");

        int catId = categories.get(0).getId();
        int fbId = feedbackService.submitTeacherFeedback(
                catId,
                "Uji Aspirasi Guru: Pengajuan Alat Peraga Matematika",
                "Mohon pengadaan alat peraga geometri untuk ruang kelas X dan XI.",
                guruPengajarUser
        );
        assertTrue(fbId > 0, "ID aspirasi guru yang baru harus bernilai positif.");

        Feedback fb = feedbackService.getFeedbackById(fbId, guruPengajarUser);
        assertNotNull(fb);
        assertEquals(0, fb.getStudentId());
        assertEquals(guruPengajarUser.getId(), fb.getSenderUserId());
        assertEquals(Role.GURU.name(), fb.getSenderRole());
        assertFalse(fb.isStudentSender());
        assertEquals(FeedbackStatus.BARU, fb.getStatus());
        assertEquals("Uji Aspirasi Guru: Pengajuan Alat Peraga Matematika", fb.getSubject());
    }

    @Test
    public void testTeacherCategoriesExcludeBkAndWaliKelas() {
        List<FeedbackCategory> teacherCats = feedbackService.getTeacherCategories();
        assertFalse(teacherCats.isEmpty(), "Kategori aspirasi guru harus tersedia.");
        for (FeedbackCategory fc : teacherCats) {
            assertNotEquals(Role.GURU_BK, fc.getDefaultTargetRole(), "Kategori BK tidak boleh ada di daftar guru.");
            assertNotEquals(Role.WALI_KELAS, fc.getDefaultTargetRole(), "Kategori Wali Kelas tidak boleh ada di daftar guru.");
        }

        // Prioritas peran
        List<FeedbackCategory> piketCats = feedbackService.getCategoriesForTeacherRole(Role.GURU_PIKET);
        assertTrue(piketCats.get(0).getName().toLowerCase().contains("piket") ||
                   piketCats.get(0).getName().toLowerCase().contains("tertib"),
                "Kategori teratas guru piket harus berkaitan dengan piket / tata tertib");

        List<FeedbackCategory> guruCats = feedbackService.getCategoriesForTeacherRole(Role.GURU);
        assertTrue(guruCats.get(0).getName().toLowerCase().contains("kurikulum") ||
                   guruCats.get(0).getName().toLowerCase().contains("pembelajaran"),
                "Kategori teratas guru pengajar harus berkaitan dengan kurikulum / pembelajaran");
    }

    @Test
    public void testTeacherSubmittingStudentCategoryThrowsException() {
        List<FeedbackCategory> all = feedbackService.getAllCategories();
        FeedbackCategory bkCat = all.stream()
                .filter(c -> c.getDefaultTargetRole() == Role.GURU_BK)
                .findFirst().orElse(null);
        FeedbackCategory waliCat = all.stream()
                .filter(c -> c.getDefaultTargetRole() == Role.WALI_KELAS)
                .findFirst().orElse(null);

        if (bkCat != null) {
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(bkCat.getId(), "Subjek", "Konten", guruPengajarUser));
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(bkCat.getId(), "Subjek", "Konten", guruPiketUser));
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(bkCat.getId(), "Subjek", "Konten", waliKelasUser));
        }

        if (waliCat != null) {
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(waliCat.getId(), "Subjek", "Konten", guruPengajarUser));
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(waliCat.getId(), "Subjek", "Konten", guruPiketUser));
            assertThrows(IllegalArgumentException.class, () ->
                    feedbackService.submitTeacherFeedback(waliCat.getId(), "Subjek", "Konten", waliKelasUser));
        }
    }

    @Test
    public void testGuruPengajarAndPiketCannotReplyOrChangeStatus() {
        int catId = feedbackService.getTeacherCategories().get(0).getId();
        int fbId = feedbackService.submitTeacherFeedback(
                catId,
                "Uji Aspirasi Guru: Masukan Jadwal Piket",
                "Perlu penyesuaian rotasi piket guru saat jam pulang sekolah.",
                guruPiketUser
        );
        assertTrue(fbId > 0);

        // Guru Pengajar tidak boleh membalas / menanggapi resmi
        assertThrows(SecurityException.class, () ->
                feedbackService.addOfficialResponse(fbId, "Tanggapan ilegal guru", FeedbackStatus.SELESAI, guruPengajarUser)
        );

        // Guru Piket tidak boleh membalas / menanggapi resmi
        assertThrows(SecurityException.class, () ->
                feedbackService.addOfficialResponse(fbId, "Tanggapan ilegal piket", FeedbackStatus.SELESAI, guruPiketUser)
        );

        // Guru Pengajar & Guru Piket tidak boleh mengubah status
        assertThrows(SecurityException.class, () ->
                feedbackService.updateStatus(fbId, FeedbackStatus.SELESAI, guruPengajarUser)
        );
        assertThrows(SecurityException.class, () ->
                feedbackService.updateStatus(fbId, FeedbackStatus.SELESAI, guruPiketUser)
        );

        // Kepala sekolah hanya read-only, tidak boleh membalas atau ubah status langsung
        assertThrows(SecurityException.class, () ->
                feedbackService.addOfficialResponse(fbId, "Tanggapan kepsek", FeedbackStatus.SELESAI, kepsekUser)
        );
        assertThrows(SecurityException.class, () ->
                feedbackService.updateStatus(fbId, FeedbackStatus.SELESAI, kepsekUser)
        );

        // Admin berhak memberikan tanggapan resmi dan menyelesaikan
        int respId = feedbackService.addOfficialResponse(
                fbId,
                "Usulan piket diterima dan akan dijadwalkan ulang oleh Wakil Kepala Sekolah.",
                FeedbackStatus.SELESAI,
                adminUser
        );
        assertTrue(respId > 0);

        Feedback resolved = feedbackService.getFeedbackById(fbId, guruPiketUser);
        assertEquals(FeedbackStatus.SELESAI, resolved.getStatus());
        assertEquals(1, resolved.getResponseCount());
    }

    @Test
    public void testGuruCannotViewOtherGuruOrStudentFeedbacks() {
        int studentCatId = feedbackService.getAllCategories().get(0).getId();
        int teacherCatId = feedbackService.getTeacherCategories().get(0).getId();

        // 1. Buat aspirasi siswa
        int studentFbId = feedbackService.submitFeedback(
                testStudent.getId(),
                studentCatId,
                "Uji Aspirasi Siswa: Kipas Angin",
                "Kipas angin mati.",
                siswaUser
        );
        assertTrue(studentFbId > 0);

        // 2. Buat aspirasi Guru Pengajar A
        int guruFbId = feedbackService.submitTeacherFeedback(
                teacherCatId,
                "Uji Aspirasi Guru: Ruang Guru",
                "Usulan AC baru.",
                guruPengajarUser
        );
        assertTrue(guruFbId > 0);

        // Guru Pengajar lain (misal guruPiketUser) dilarang membuka aspirasi milik guruPengajarUser
        assertThrows(SecurityException.class, () ->
                feedbackService.getFeedbackById(guruFbId, guruPiketUser)
        );

        // Guru Pengajar dilarang membuka aspirasi siswa secara sembarangan
        assertThrows(SecurityException.class, () ->
                feedbackService.getFeedbackById(studentFbId, guruPengajarUser)
        );

        // Guru Pengajar di Tab Aspirasi Siswa menghasilkan daftar kosong
        List<Feedback> studentFbs = feedbackService.getStudentFeedbacksForStaff(null, null, null, null, null, false, guruPengajarUser);
        assertTrue(studentFbs.isEmpty(), "Guru Pengajar tidak boleh melihat kotak masuk aspirasi siswa.");

        // Guru Pengajar hanya melihat aspirasi miliknya sendiri
        List<Feedback> myFbs = feedbackService.getTeacherFeedbacksForStaff(null, null, null, null, null, false, guruPengajarUser);
        for (Feedback f : myFbs) {
            assertEquals(guruPengajarUser.getId(), f.getSenderUserId());
        }
    }

    @Test
    public void testAdminAndKepsekSeeAllAspirations() {
        List<Feedback> allStudentFbs = feedbackService.getStudentFeedbacksForStaff(null, null, null, null, null, false, adminUser);
        assertNotNull(allStudentFbs);

        List<Feedback> allTeacherFbs = feedbackService.getTeacherFeedbacksForStaff(null, null, null, null, null, false, adminUser);
        assertNotNull(allTeacherFbs);

        List<Feedback> kepsekStudentFbs = feedbackService.getStudentFeedbacksForStaff(null, null, null, null, null, false, kepsekUser);
        assertNotNull(kepsekStudentFbs);

        List<Feedback> kepsekTeacherFbs = feedbackService.getTeacherFeedbacksForStaff(null, null, null, null, null, false, kepsekUser);
        assertNotNull(kepsekTeacherFbs);
    }

    @Test
    public void testUiDialogsAndPanelInstantiation() {
        assertDoesNotThrow(() -> {
            // Test Panel untuk Guru Pengajar (Single-table)
            FeedbackPanel guruPanel = new FeedbackPanel(guruPengajarUser);
            assertNotNull(guruPanel);
            guruPanel.refreshData();

            // Test Panel untuk Wali Kelas (Dual-Tab)
            FeedbackPanel waliPanel = new FeedbackPanel(waliKelasUser);
            assertNotNull(waliPanel);
            waliPanel.refreshData();

            // Test Panel untuk Guru BK (Dual-Tab)
            FeedbackPanel bkPanel = new FeedbackPanel(guruBkUser);
            assertNotNull(bkPanel);
            bkPanel.refreshData();

            // Test Panel untuk Admin (Dual-Tab)
            FeedbackPanel adminPanel = new FeedbackPanel(adminUser);
            assertNotNull(adminPanel);
            adminPanel.refreshData();

            // Test Dialog Pengajuan Aspirasi Guru
            TeacherFeedbackSubmissionDialog submissionDialog = new TeacherFeedbackSubmissionDialog(null, guruPengajarUser);
            assertNotNull(submissionDialog);

            // Test Dialog Detail dalam read-only mode untuk guru pembuat
            int catId = feedbackService.getTeacherCategories().get(0).getId();
            int fbId = feedbackService.submitTeacherFeedback(
                    catId,
                    "Uji Aspirasi Guru: Dialog Test",
                    "Isi pesan dialog test.",
                    guruPengajarUser
            );
            FeedbackDetailDialog detailDialog = new FeedbackDetailDialog(null, fbId, guruPengajarUser);
            assertNotNull(detailDialog);
        });
    }

    @Test
    public void testMainLayoutFrameFeedbackNavigationForAllStaffRoles() {
        User[] staffRoles = new User[] { guruPengajarUser, guruPiketUser, waliKelasUser, guruBkUser, adminUser, kepsekUser };
        for (User u : staffRoles) {
            assertDoesNotThrow(() -> {
                id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.MainLayoutFrame frame =
                        new id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.MainLayoutFrame(u);
                frame.navigateTo("FEEDBACK");
                java.lang.reflect.Field fbField = frame.getClass().getDeclaredField("feedbackPanel");
                fbField.setAccessible(true);
                Object fbPanel = fbField.get(frame);
                assertNotNull(fbPanel, "feedbackPanel tidak boleh null untuk role: " + u.getRole());
                frame.dispose();
            }, "Gagal inisialisasi / navigasi FEEDBACK untuk role: " + u.getRole());
        }
    }
}
