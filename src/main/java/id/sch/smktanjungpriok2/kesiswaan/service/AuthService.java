package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.util.SecurityUtil;

import java.util.Optional;

public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Memproses otentikasi pengguna, memvalidasi password BCrypt, dan menetapkan sesi aktif.
     */
    public User login(String username, String rawPassword) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }

        Optional<User> userOpt = userDao.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            throw new Exception("Username atau kata sandi tidak sesuai.");
        }

        User user = userOpt.get();

        if (!user.isActive()) {
            throw new Exception("Akun ini telah dinonaktifkan. Silakan hubungi Administrator.");
        }

        boolean passwordMatch = SecurityUtil.checkPassword(rawPassword, user.getPasswordHash());
        if (!passwordMatch) {
            throw new Exception("Username atau kata sandi tidak sesuai.");
        }

        // Set Sesi Aktif
        AppSession.setSession(user);
        return user;
    }

    /**
     * Memproses keluar sistem (logout) dan menghapus sesi aktif.
     */
    public void logout() {
        AppSession.clearSession();
    }

    /**
     * Mengubah kata sandi mandiri oleh pengguna.
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws Exception {
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Kata sandi baru minimal harus 6 karakter.");
        }

        Optional<User> userOpt = userDao.findById(userId);
        if (userOpt.isEmpty()) {
            throw new Exception("Pengguna tidak ditemukan.");
        }

        User user = userOpt.get();
        if (!SecurityUtil.checkPassword(oldPassword, user.getPasswordHash())) {
            throw new Exception("Kata sandi lama yang Anda masukkan salah.");
        }

        String newHash = SecurityUtil.hashPassword(newPassword.trim());
        boolean success = userDao.updatePassword(userId, newHash);
        if (success) {
            user.setPasswordHash(newHash);
            user.setFirstLogin(false);
            if (AppSession.getCurrentUser() != null && AppSession.getCurrentUser().getId() == userId) {
                AppSession.getCurrentUser().setPasswordHash(newHash);
                AppSession.getCurrentUser().setFirstLogin(false);
            }
        }
        return success;
    }
}
