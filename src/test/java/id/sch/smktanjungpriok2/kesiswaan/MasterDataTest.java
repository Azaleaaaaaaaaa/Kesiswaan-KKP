package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.StudentService;
import id.sch.smktanjungpriok2.kesiswaan.service.TeacherService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MasterDataTest {

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
    }

    @Test
    public void testMasterDataAndKpiStats() {
        MasterDataService service = new MasterDataService();
        assertNotNull(service.getActiveAcademicYear());
        assertFalse(service.getAllDepartments().isEmpty());

        Map<String, Integer> stats = service.getDashboardStats();
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalStudents"));
        assertTrue(stats.containsKey("totalTeachers"));
        assertTrue(stats.containsKey("totalClasses"));
    }

    @Test
    public void testTeacherCrud() {
        TeacherService teacherService = new TeacherService();
        String nipTest = "TEST_NIP_" + System.currentTimeMillis();

        Teacher t = new Teacher();
        t.setNip(nipTest);
        t.setFullName("Drs. Budi Santoso");
        t.setGender("L");
        t.setPhoneNumber("08123456789");
        t.setCounselor(true);

        assertTrue(teacherService.saveTeacher(t));
        assertTrue(t.getId() > 0);

        Teacher fetched = teacherService.getTeacherById(t.getId());
        assertNotNull(fetched);
        assertEquals("Drs. Budi Santoso", fetched.getFullName());
        assertTrue(fetched.isCounselor());

        // Update
        fetched.setFullName("Drs. Budi Santoso, M.Pd.");
        assertTrue(teacherService.saveTeacher(fetched));

        Teacher updated = teacherService.getTeacherById(t.getId());
        assertEquals("Drs. Budi Santoso, M.Pd.", updated.getFullName());

        // Clean up
        assertTrue(teacherService.deleteTeacher(t.getId()));
    }

    @Test
    public void testStudentCrudAndSearch() {
        StudentService studentService = new StudentService();
        String nisTest = "NIS_" + System.currentTimeMillis();

        Student s = new Student();
        s.setNis(nisTest);
        s.setNisn("005" + System.currentTimeMillis() % 10000000);
        s.setFullName("Ahmad Fauzi");
        s.setGender("L");
        s.setAddress("Jl. Warakas 4, Tanjung Priok");
        s.setPhoneNumber("085711223344");
        s.setParentName("H. Hendra");
        s.setStatus("AKTIF");

        assertTrue(studentService.saveStudent(s));
        assertTrue(s.getId() > 0);

        List<Student> results = studentService.searchStudents("Ahmad Fauzi", null, "AKTIF");
        assertFalse(results.isEmpty());
        assertEquals(s.getId(), results.get(0).getId());

        // Duplicate NIS should fail
        Student dup = new Student();
        dup.setNis(nisTest);
        dup.setFullName("Orang Lain");
        dup.setGender("L");
        assertThrows(IllegalArgumentException.class, () -> studentService.saveStudent(dup));

        // Clean up
        assertTrue(studentService.deleteStudent(s.getId()));
    }

    @Test
    public void testHomeroomClassResolution() {
        MasterDataService service = new MasterDataService();
        assertNull(service.getHomeroomClassForUser(null));

        User unknownUser = new User();
        unknownUser.setUsername("nonexistent_user");
        assertNull(service.getHomeroomClassForUser(unknownUser));

        List<ClassRoom> classes = service.getAllClasses();
        assertFalse(classes.isEmpty(), "Harus ada minimal satu rombel kelas");
        ClassRoom cr1 = classes.get(0);

        List<Teacher> teachers = new TeacherService().getAllTeachers();
        assertFalse(teachers.isEmpty(), "Harus ada minimal satu guru");
        Teacher testTeacher = teachers.get(0);

        // Pastikan kelas memiliki wali kelas terpasang
        cr1.setHomeroomTeacherId(testTeacher.getId());
        service.saveClass(cr1);

        User waliUser = new User();
        waliUser.setId(testTeacher.getUserId() != null ? testTeacher.getUserId() : 0);
        waliUser.setUsername(testTeacher.getNip());
        waliUser.setFullName(testTeacher.getFullName());
        waliUser.setRole(Role.WALI_KELAS);

        ClassRoom homeroom = service.getHomeroomClassForUser(waliUser);
        assertNotNull(homeroom, "Wali kelas harus berhasil memetakan rombel binaannya");
        assertEquals(cr1.getId(), homeroom.getId());
    }
}
