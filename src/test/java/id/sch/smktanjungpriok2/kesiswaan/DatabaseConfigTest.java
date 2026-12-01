package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.util.SecurityUtil;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseConfigTest {

    @Test
    public void testDatabaseInitializationAndAdminUser() throws Exception {
        // 1. Pastikan inisialisasi basis data berjalan tanpa exception
        assertDoesNotThrow(DatabaseConfig::ensureDatabaseInitialized);

        // 2. Pastikan koneksi dapat dibuka
        try (Connection conn = DatabaseConfig.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }

        // 3. Pastikan data seeder user admin berhasil terbaca
        UserDao userDao = new UserDao();
        Optional<User> adminOpt = userDao.findByUsername("admin");
        assertTrue(adminOpt.isPresent(), "User admin default harus tersedia di database setelah seeder dijalankan");

        User admin = adminOpt.get();
        assertEquals("admin", admin.getUsername());
        assertEquals(Role.ADMIN, admin.getRole());
        assertTrue(admin.isActive());
        assertTrue(admin.isFirstLogin());

        // Verifikasi kata sandi 'admin123' cocok dengan hash di database
        assertTrue(SecurityUtil.checkPassword("admin123", admin.getPasswordHash()),
                "Kata sandi default 'admin123' harus terverifikasi cocok dengan hash BCrypt di database");

        // Verifikasi AuthService login sukses
        id.sch.smktanjungpriok2.kesiswaan.service.AuthService authService = new id.sch.smktanjungpriok2.kesiswaan.service.AuthService();
        User loggedInUser = authService.login("admin", "admin123");
        assertNotNull(loggedInUser);
        assertEquals("admin", loggedInUser.getUsername());
    }

    @Test
    public void testIsolatedTestDatabaseAndPortableUploadsPath() {
        java.io.File dbFile = DatabaseConfig.getDatabaseFile();
        assertTrue(dbFile.getAbsolutePath().contains("test-db"),
                "Unit test harus berjalan di database terisolasi (target/test-db), bukan database lokal produksi.");

        java.io.File uploadsDir = DatabaseConfig.getUploadsDirectory("violations");
        assertTrue(uploadsDir.exists() && uploadsDir.isDirectory());

        java.io.File resolved = DatabaseConfig.resolveStoredFile("uploads/violations/dummy.jpg");
        assertNotNull(resolved);
        assertEquals("dummy.jpg", resolved.getName());
    }
}
