package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.AttendanceService;
import id.sch.smktanjungpriok2.kesiswaan.service.CounselingService;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian komprehensif untuk hak akses role KEPALA_SEKOLAH.
 * Memastikan prinsip Zero Data Mutation & Full Executive Visibility berjalan sesuai spesifikasi:
 * - Tidak boleh input/koreksi presensi harian
 * - Boleh membaca layanan BK (supervisi), tetapi dilarang input/update/delete sesi konseling
 * - Boleh membaca seluruh aspirasi (termasuk moderasi), tetapi dilarang input respons/ubah status
 * - Terdaftar dalam enum Role dan dapat dicari di UserService
 */
public class KepalaSekolahRoleTest {

    private static User kepsekUser;
    private static AttendanceService attendanceService;
    private static CounselingService counselingService;
    private static FeedbackService feedbackService;
    private static UserService userService;

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
        attendanceService = new AttendanceService();
        counselingService = new CounselingService();
        feedbackService = new FeedbackService();
        userService = new UserService();

        kepsekUser = new User(999, "kepsek_test", "Drs. H. Ahmad Fauzi (Kepsek Uji)", "hash", Role.KEPALA_SEKOLAH, false, true);
    }

    @Test
    public void testRoleDefinitionAndDisplay() {
        assertEquals("Kepala Sekolah", Role.KEPALA_SEKOLAH.getDisplayName());
        assertEquals(Role.KEPALA_SEKOLAH, Role.fromString("KEPALA_SEKOLAH"));
        assertEquals(Role.KEPALA_SEKOLAH, Role.fromString("kepala_sekolah"));
    }

    @Test
    public void testAttendanceAccessRestrictions() {
        // Dapat mengakses modul presensi untuk rekapitulasi bulanan
        assertTrue(attendanceService.canAccessModule(kepsekUser));

        // Dilarang input presensi harian
        assertFalse(attendanceService.canInputDailyAttendance(kepsekUser));

        // Dilarang memvalidasi penyimpanan lembar presensi (baik hari ini maupun lampau)
        LocalDate today = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(kepsekUser, 1, today));
        assertThrows(IllegalArgumentException.class, () ->
                attendanceService.validateEditAccess(kepsekUser, 1, today.minusDays(1)));
    }

    @Test
    public void testCounselingAccessRestrictions() {
        // Dapat mengakses modul BK untuk supervisi (canAccess = true)
        assertTrue(counselingService.canAccess(kepsekUser));

        // Dilarang menambah sesi konseling baru
        assertThrows(SecurityException.class, () ->
                counselingService.recordSession(null, kepsekUser));

        // Dilarang mengubah sesi konseling
        assertThrows(SecurityException.class, () ->
                counselingService.updateSession(null, kepsekUser));

        // Dilarang menghapus sesi konseling
        assertThrows(SecurityException.class, () ->
                counselingService.deleteSession(1, kepsekUser));
    }

    @Test
    public void testFeedbackAccessRestrictions() {
        // Boleh membaca inbox termasuk pesan yang disembunyikan/moderasi
        assertDoesNotThrow(() ->
                feedbackService.getInboxForStaff(null, null, null, null, null, true, kepsekUser));

        // Dilarang menulis tanggapan resmi
        assertThrows(SecurityException.class, () ->
                feedbackService.addOfficialResponse(1, "Tanggapan Uji", FeedbackStatus.SELESAI, kepsekUser));

        // Dilarang mengubah status aspirasi
        assertThrows(SecurityException.class, () ->
                feedbackService.updateStatus(1, FeedbackStatus.SELESAI, kepsekUser));

        // Dilarang memoderasi/menyembunyikan aspirasi (eksklusif Admin TU)
        assertThrows(SecurityException.class, () ->
                feedbackService.setHiddenModeration(1, true, kepsekUser));
    }

    @Test
    public void testDatabaseMigrationDefaultAccount() {
        // Verifikasi akun default kepsek hasil migrasi DatabaseConfig
        User defaultKepsek = new id.sch.smktanjungpriok2.kesiswaan.dao.UserDao().findByUsername("kepsek").orElse(null);
        assertNotNull(defaultKepsek, "Akun default kepsek harus tersedia di basis data.");
        assertEquals(Role.KEPALA_SEKOLAH, defaultKepsek.getRole());
        assertTrue(defaultKepsek.isActive());
    }
}
