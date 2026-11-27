package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.util.SecurityUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityUtilTest {

    @Test
    public void testHashAndVerifyPassword() {
        String rawPassword = "admin123";
        String hashed = SecurityUtil.hashPassword(rawPassword);

        assertNotNull(hashed);
        assertTrue(hashed.startsWith("$2a$") || hashed.startsWith("$2b$"));
        assertTrue(SecurityUtil.checkPassword(rawPassword, hashed));
        assertFalse(SecurityUtil.checkPassword("wrongpassword", hashed));
    }
}
