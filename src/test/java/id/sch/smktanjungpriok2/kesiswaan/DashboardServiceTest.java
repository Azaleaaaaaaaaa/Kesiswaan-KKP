package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.DashboardService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DashboardServiceTest {

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
    }

    @Test
    public void testAdminDashboardData() {
        DashboardService service = new DashboardService();
        DashboardService.AdminDashboardData data = service.getAdminDashboardData();

        assertNotNull(data, "AdminDashboardData tidak boleh null");
        assertTrue(data.getTotalStudents() >= 0);
        assertTrue(data.getActiveStudents() >= 0);
        assertTrue(data.getTotalTeachers() >= 0);
        assertTrue(data.getTotalClasses() >= 0);
        assertTrue(data.getPendingFeedbacks() >= 0);
        assertNotNull(data.getActiveAcademicYear());
        assertTrue(data.getTotalActiveSp() >= 0, "Jumlah SP aktif harus bernilai non-negatif");
    }

    @Test
    public void testBkDashboardData() {
        DashboardService service = new DashboardService();
        DashboardService.BkDashboardData data = service.getBkDashboardData();

        assertNotNull(data, "BkDashboardData tidak boleh null");
        assertTrue(data.getTotalSpActive() >= 0);
        assertTrue(data.getActiveCounselings() >= 0);
        assertTrue(data.getResolvedCounselingsThisMonth() >= 0);
        assertTrue(data.getTotalViolationsThisWeek() >= 0);
        assertNotNull(data.getTopRiskyStudents());
        assertTrue(data.getTopRiskyStudents().size() <= 5);
    }

    @Test
    public void testTeacherDashboardDataWithHomeroom() {
        DashboardService service = new DashboardService();
        TeacherDao teacherDao = new TeacherDao();
        ClassRoomDao classRoomDao = new ClassRoomDao();

        // Cari guru yang menjadi wali kelas dari database sampel
        Teacher teacher = teacherDao.findById(1);
        assertNotNull(teacher, "Guru sampel ID 1 harus ada");

        User user = new User();
        user.setId(9999);
        user.setUsername("guru_budi");
        user.setFullName(teacher.getFullName());
        user.setRole(Role.GURU);

        DashboardService.TeacherDashboardData data = service.getTeacherDashboardData(user);
        assertNotNull(data);
        assertNotNull(data.getTeacher());
        assertEquals(teacher.getId(), data.getTeacher().getId());

        ClassRoom homeroom = data.getHomeroomClass();
        if (homeroom != null) {
            assertEquals("X AKL 1", homeroom.getClassName());
            assertTrue(data.getTotalStudents() >= 0);
            assertNotNull(data.getAttentionStudents());
        }
    }

    @Test
    public void testTeacherDashboardDataWithoutHomeroom() {
        DashboardService service = new DashboardService();

        User user = new User();
        user.setId(8888);
        user.setUsername("guru_umum");
        user.setFullName("Guru Pengajar Umum Tanpa Rombel");
        user.setRole(Role.GURU);

        DashboardService.TeacherDashboardData data = service.getTeacherDashboardData(user);
        assertNotNull(data);
        assertNull(data.getHomeroomClass(), "Guru tanpa penugasan wali kelas tidak boleh memiliki homeroomClass");
    }

    @Test
    public void testPiketDashboardData() {
        DashboardService service = new DashboardService();
        DashboardService.PiketDashboardData data = service.getPiketDashboardData();

        assertNotNull(data, "PiketDashboardData tidak boleh null");
        assertTrue(data.getActiveStudents() >= 0);
        assertTrue(data.getTodayHadir() >= 0);
        assertTrue(data.getTodaySakit() >= 0);
        assertTrue(data.getTodayIzin() >= 0);
        assertTrue(data.getTodayAlpa() >= 0);
        assertTrue(data.getTodayLateCount() >= 0);
        assertTrue(data.getTodayViolationsCount() >= 0);
        assertNotNull(data.getTodayViolationsList());
    }
}
