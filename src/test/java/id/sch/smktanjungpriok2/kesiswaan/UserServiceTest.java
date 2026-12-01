package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.AuthService;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    private User adminSessionUser;

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
    }

    @BeforeEach
    public void setAdminSession() {
        adminSessionUser = new User(1, "admin", "Administrator TU", "", Role.ADMIN, false, true);
        AppSession.setSession(adminSessionUser);
    }

    @Test
    public void testUserLifecycleAndAuthentication() throws Exception {
        UserService userService = new UserService();
        AuthService authService = new AuthService();

        String testLoginId = "nis_" + System.currentTimeMillis();
        String testFullName = "Muhammad Rizky Pratama";
        String initialPass = "password123";

        // 1. Create User with 3 parameters: Login ID, Full Name, Password
        User created = userService.createUser(testLoginId, testFullName, initialPass, Role.SISWA, true, true);
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(Role.SISWA, created.getRole());
        assertEquals(testFullName, created.getFullName());
        assertEquals(testFullName, created.getDisplayName());

        // 2. Test Login using unique Login ID
        User loggedIn = authService.login(testLoginId, initialPass);
        assertNotNull(loggedIn);
        assertEquals(testLoginId, loggedIn.getUsername());
        assertEquals(testFullName, loggedIn.getFullName());

        // 3. Search User by Full Name
        List<User> searchResults = userService.searchUsers("Rizky", "SISWA", "AKTIF");
        assertFalse(searchResults.isEmpty());
        assertEquals(created.getId(), searchResults.get(0).getId());

        // 4. Reset Password (kembalikan sesi Admin setelah uji login siswa)
        AppSession.setSession(adminSessionUser);
        String newPass = "newsecret456";
        assertTrue(userService.resetPassword(created.getId(), newPass));

        // 5. Test Login with New Password
        User loginWithNew = authService.login(testLoginId, newPass);
        assertNotNull(loginWithNew);

        // 6. Toggle Status (kembalikan sesi Admin)
        AppSession.setSession(adminSessionUser);
        assertTrue(userService.toggleStatus(created.getId(), true));
        assertThrows(Exception.class, () -> authService.login(testLoginId, newPass));

        // 7. Cleanup / Delete
        AppSession.setSession(adminSessionUser);
        assertTrue(userService.deleteUser(created.getId(), 999999));
    }

    @Test
    public void testUpdateRoleAndSelfDemotionProtection() {
        UserService userService = new UserService();

        String testUsername = "guru_test_" + System.currentTimeMillis();
        User testUser = userService.createUser(testUsername, "Bapak Test Guru", "guru123456", Role.GURU, false, true);
        assertNotNull(testUser);
        assertEquals(Role.GURU, testUser.getRole());

        // 1. Update Role to GURU_PIKET
        boolean updatedToPiket = userService.updateRole(testUser.getId(), Role.GURU_PIKET, 1);
        assertTrue(updatedToPiket);

        User fetched = userService.getUserById(testUser.getId());
        assertNotNull(fetched);
        assertEquals(Role.GURU_PIKET, fetched.getRole());

        // 2. Update Role to GURU_BK
        boolean updatedToBk = userService.updateRole(testUser.getId(), Role.GURU_BK, 1);
        assertTrue(updatedToBk);
        assertEquals(Role.GURU_BK, userService.getUserById(testUser.getId()).getRole());

        // 3. Update Role to KEPALA_SEKOLAH
        boolean updatedToKepsek = userService.updateRole(testUser.getId(), Role.KEPALA_SEKOLAH, 1);
        assertTrue(updatedToKepsek);
        assertEquals(Role.KEPALA_SEKOLAH, userService.getUserById(testUser.getId()).getRole());

        // 4. Self-demotion protection: Current logged-in admin cannot demote themselves to non-ADMIN
        int currentAdminId = testUser.getId();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.updateRole(currentAdminId, Role.GURU_PIKET, currentAdminId);
        });
        assertTrue(ex.getMessage().contains("tidak dapat mengubah peran akun yang sedang Anda gunakan"));

        // Cleanup
        userService.deleteUser(testUser.getId(), 999999);
    }

    @Test
    public void testNonAdminOrUnauthenticatedUserRejected() {
        UserService userService = new UserService();

        // 1. Tanpa sesi login -> wajib ditolak (fail-closed)
        AppSession.clearSession();
        assertThrows(SecurityException.class, () ->
                userService.createUser("unauth_user", "Unauth", "password123", Role.SISWA, false, true));

        // 2. Sesi non-admin (GURU) -> wajib ditolak
        User nonAdmin = new User(99, "guru_biasa", "Guru Biasa", "", Role.GURU, false, true);
        AppSession.setSession(nonAdmin);
        assertThrows(SecurityException.class, () ->
                userService.resetPassword(1, "password123"));
        assertThrows(SecurityException.class, () ->
                userService.deleteUser(2, nonAdmin.getId()));
    }
}
