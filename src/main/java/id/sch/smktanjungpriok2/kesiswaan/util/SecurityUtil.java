package id.sch.smktanjungpriok2.kesiswaan.util;

import org.mindrot.jbcrypt.BCrypt;

public class SecurityUtil {

    private static final int LOG_ROUNDS = 10;

    /**
     * Menghasilkan hash BCrypt aman dari plain text password.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(LOG_ROUNDS));
    }

    /**
     * Memverifikasi apakah plain password cocok dengan BCrypt hash yang tersimpan.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}
