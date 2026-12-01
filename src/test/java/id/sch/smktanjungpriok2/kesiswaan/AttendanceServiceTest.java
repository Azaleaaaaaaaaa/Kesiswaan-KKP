package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.AttendanceDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;
import id.sch.smktanjungpriok2.kesiswaan.service.AttendanceService;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceServiceTest {

    private static AttendanceService attendanceService;
    private static MasterDataService masterDataService;
    private static ClassRoomDao classRoomDao;
    private static StudentDao studentDao;
    private static AcademicYear activeYear;
    private static User testGuruPiket;

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
        attendanceService = new AttendanceService();
        masterDataService = new MasterDataService();
        classRoomDao = new ClassRoomDao();
        studentDao = new StudentDao();
        activeYear = masterDataService.getActiveAcademicYear();
        assertNotNull(activeYear, "Tahun ajaran aktif harus tersedia.");

        id.sch.smktanjungpriok2.kesiswaan.dao.UserDao userDao = new id.sch.smktanjungpriok2.kesiswaan.dao.UserDao();
        testGuruPiket = userDao.findByUsername("piket_test").orElseGet(() -> {
            User u = new User(0, "piket_test", "Guru Piket Uji", "hash", Role.GURU_PIKET, false, true);
            int id = userDao.createUser(u);
            u.setId(id);
            return u;
        });
    }

    @Test
    public void testSheetDefaultBelumInputAndBatchSave() {
        // 1. Buat kelas uji
        ClassRoom cr = new ClassRoom();
        cr.setDepartmentId(1);
        cr.setGradeLevel("X");
        cr.setClassName("X TEST " + System.currentTimeMillis() % 10000);
        assertTrue(classRoomDao.create(cr));
        int classId = cr.getId();

        // 2. Buat 3 siswa uji dan daftarkan ke kelas
        long ts = System.currentTimeMillis();
        Student s1 = createTestStudent("NIS1_" + ts, "Siswa Uji Satu", classId);
        Student s2 = createTestStudent("NIS2_" + ts, "Siswa Uji Dua", classId);
        Student s3 = createTestStudent("NIS3_" + ts, "Siswa Uji Tiga", classId);

        LocalDate today = LocalDate.now();
        User guruPiket = testGuruPiket;

        // 3. Muat lembar: harus otomatis memuat 3 siswa dengan default BELUM_INPUT
        List<Attendance> sheet = attendanceService.getSheet(classId, today);
        assertEquals(3, sheet.size());
        for (Attendance a : sheet) {
            assertEquals(AttendanceStatus.BELUM_INPUT, a.getStatus());
            assertNull(a.getId(), "Baris baru belum disimpan di database.");
        }

        // Coba simpan saat masih ada yang BELUM_INPUT -> wajib ditolak
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.saveSheet(guruPiket, classId, today, sheet));

        // 4. Ubah status: s1 Hadir, s2 Sakit, s3 Alpa
        Attendance a1 = sheet.stream().filter(a -> a.getStudentId() == s1.getId()).findFirst().orElseThrow();
        Attendance a2 = sheet.stream().filter(a -> a.getStudentId() == s2.getId()).findFirst().orElseThrow();
        Attendance a3 = sheet.stream().filter(a -> a.getStudentId() == s3.getId()).findFirst().orElseThrow();

        a1.setStatus(AttendanceStatus.HADIR);
        a2.setStatus(AttendanceStatus.SAKIT);
        a2.setNotes("Surat Dokter");
        a3.setStatus(AttendanceStatus.ALPA);

        int savedCount = attendanceService.saveSheet(guruPiket, classId, today, sheet);
        assertEquals(3, savedCount);

        // 5. Muat ulang: harus tersimpan dengan id != null dan status sesuai
        List<Attendance> reloaded = attendanceService.getSheet(classId, today);
        assertEquals(3, reloaded.size());
        Attendance r1 = reloaded.stream().filter(a -> a.getStudentId() == s1.getId()).findFirst().orElseThrow();
        Attendance r2 = reloaded.stream().filter(a -> a.getStudentId() == s2.getId()).findFirst().orElseThrow();
        Attendance r3 = reloaded.stream().filter(a -> a.getStudentId() == s3.getId()).findFirst().orElseThrow();

        assertEquals(AttendanceStatus.HADIR, r1.getStatus());
        assertEquals(AttendanceStatus.SAKIT, r2.getStatus());
        assertEquals("Surat Dokter", r2.getNotes());
        assertEquals(AttendanceStatus.ALPA, r3.getStatus());
        assertNotNull(r1.getId());

        // 6. Uji Rekapitulasi Bulanan
        List<AttendanceSummary> recap = attendanceService.getMonthlyRecap(classId, YearMonth.from(today));
        assertEquals(3, recap.size());
        AttendanceSummary sum1 = recap.stream().filter(r -> r.getStudentId() == s1.getId()).findFirst().orElseThrow();
        AttendanceSummary sum2 = recap.stream().filter(r -> r.getStudentId() == s2.getId()).findFirst().orElseThrow();
        AttendanceSummary sum3 = recap.stream().filter(r -> r.getStudentId() == s3.getId()).findFirst().orElseThrow();

        assertEquals(1, sum1.getHadir());
        assertEquals(0, sum1.getAlpa());
        assertEquals(1, sum2.getSakit());
        assertEquals(1, sum3.getAlpa());

        // 7. Bersihkan data uji
        studentDao.delete(s1.getId());
        studentDao.delete(s2.getId());
        studentDao.delete(s3.getId());
        classRoomDao.delete(classId);
    }

    @Test
    public void testAuditLogOnCorrection() throws Exception {
        ClassRoom cr = new ClassRoom();
        cr.setDepartmentId(1);
        cr.setGradeLevel("X");
        cr.setClassName("X AUDIT " + System.currentTimeMillis() % 10000);
        assertTrue(classRoomDao.create(cr));
        int classId = cr.getId();

        Student s1 = createTestStudent("NISAUDIT_" + System.currentTimeMillis(), "Siswa Koreksi", classId);
        LocalDate today = LocalDate.now();
        User guruPiket = testGuruPiket;

        // Simpan awal: ALPA
        List<Attendance> sheet = attendanceService.getSheet(classId, today);
        sheet.get(0).setStatus(AttendanceStatus.ALPA);
        attendanceService.saveSheet(guruPiket, classId, today, sheet);

        // Koreksi: ubah menjadi IZIN
        List<Attendance> sheet2 = attendanceService.getSheet(classId, today);
        sheet2.get(0).setStatus(AttendanceStatus.IZIN);
        sheet2.get(0).setNotes("Surat izin ortu menyusul");
        attendanceService.saveSheet(guruPiket, classId, today, sheet2);

        // Periksa tabel audit_logs
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT change_details FROM audit_logs WHERE action_name = 'KOREKSI_PRESENSI' ORDER BY id DESC LIMIT 1")) {
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Harus ada entri di audit_logs.");
                String details = rs.getString(1);
                assertTrue(details.contains("ALPA -> IZIN"), "Detail audit harus memuat perubahan status.");
            }
        }

        // Clean up
        studentDao.delete(s1.getId());
        classRoomDao.delete(classId);
    }

    @Test
    public void testFutureDateValidation() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        User admin = new User(1, "admin", "Administrator TU", "hash", Role.ADMIN, false, true);
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(admin, 1, tomorrow));
    }

    @Test
    public void testRoleAccessRules() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        User student = new User(10, "siswa1", "Siswa", "hash", Role.SISWA, false, true);
        User guruMapel = new User(20, "guru1", "Guru Mapel", "hash", Role.GURU, false, true);
        User guruPiket = new User(21, "piket1", "Guru Piket", "hash", Role.GURU_PIKET, false, true);
        User admin = new User(1, "admin", "Admin", "hash", Role.ADMIN, false, true);

        // Siswa tidak boleh akses
        assertFalse(attendanceService.canAccessModule(student));
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(student, 1, today));

        // Guru Mapel biasa boleh hari ini, tetapi dilarang koreksi tanggal lampau
        assertTrue(attendanceService.canAccessModule(guruMapel));
        assertDoesNotThrow(() -> attendanceService.validateEditAccess(guruMapel, 1, today));
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(guruMapel, 1, yesterday));

        // Guru Piket boleh hari ini maupun lampau (mengisi backdate/koreksi)
        assertTrue(attendanceService.canAccessModule(guruPiket));
        assertDoesNotThrow(() -> attendanceService.validateEditAccess(guruPiket, 1, today));
        assertDoesNotThrow(() -> attendanceService.validateEditAccess(guruPiket, 1, yesterday));

        // Admin TIDAK boleh input presensi harian (hanya monitoring & rekap)
        assertTrue(attendanceService.canAccessModule(admin), "Admin tetap bisa akses modul presensi (rekap).");
        assertFalse(attendanceService.canInputDailyAttendance(admin), "Admin tidak boleh input presensi harian.");
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(admin, 1, today),
                "Admin harus ditolak saat mencoba input presensi hari ini.");
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(admin, 1, yesterday),
                "Admin harus ditolak saat mencoba koreksi presensi lampau.");

        // Kepala Sekolah TIDAK boleh input presensi harian (hanya monitoring & rekap)
        User kepsek = new User(2, "kepsek", "Kepala Sekolah", "hash", Role.KEPALA_SEKOLAH, false, true);
        assertTrue(attendanceService.canAccessModule(kepsek), "Kepala Sekolah bisa akses modul presensi (rekap).");
        assertFalse(attendanceService.canInputDailyAttendance(kepsek), "Kepala Sekolah tidak boleh input presensi harian.");
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(kepsek, 1, today),
                "Kepala Sekolah harus ditolak saat mencoba input presensi hari ini.");
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(kepsek, 1, yesterday),
                "Kepala Sekolah harus ditolak saat mencoba koreksi presensi lampau.");
    }

    private Student createTestStudent(String nis, String name, int classId) {
        Student s = new Student();
        s.setNis(nis);
        s.setNisn("00" + System.currentTimeMillis() % 100000000);
        s.setFullName(name);
        s.setGender("L");
        s.setCurrentClassId(classId);
        s.setStatus("AKTIF");
        assertTrue(studentDao.create(s, activeYear.getId()));
        return s;
    }
}
