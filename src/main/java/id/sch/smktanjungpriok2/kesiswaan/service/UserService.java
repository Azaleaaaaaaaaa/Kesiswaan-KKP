package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.util.SecurityUtil;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    private void ensureAdminAccess() {
        User currentUser = AppSession.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Akses ditolak: Hanya Administrator yang berhak mengelola akun pengguna.");
        }
    }

    public User getUserById(int id) {
        return userDao.findById(id).orElse(null);
    }

    public List<User> searchUsers(String keyword, String roleStr, String statusStr) {
        Role role = null;
        if (roleStr != null && !roleStr.isBlank() && !roleStr.equalsIgnoreCase("SEMUA ROLE")) {
            try {
                role = Role.fromString(roleStr);
            } catch (Exception ignored) {
            }
        }

        Boolean isActive = null;
        if (statusStr != null && !statusStr.isBlank() && !statusStr.equalsIgnoreCase("SEMUA STATUS")) {
            isActive = "AKTIF".equalsIgnoreCase(statusStr);
        }

        return userDao.search(keyword, role, isActive);
    }

    public User createUser(String username, String fullName, String rawPassword, Role role, boolean isFirstLogin, boolean isActive) {
        ensureAdminAccess();
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama Pengguna / Tampilan wajib diisi.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Unik Login (NIS / NIP / Email) wajib diisi.");
        }
        if (rawPassword == null || rawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Kata sandi minimal 6 karakter.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Silakan pilih peran (Role) untuk akun ini.");
        }

        Optional<User> existing = userDao.findByUsername(username.trim());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("ID Login '" + username.trim() + "' sudah digunakan oleh akun lain.");
        }

        String passwordHash = SecurityUtil.hashPassword(rawPassword.trim());
        User newUser = new User(0, username.trim(), fullName.trim(), passwordHash, role, isFirstLogin, isActive);
        int generatedId = userDao.createUser(newUser);
        newUser.setId(generatedId);
        return newUser;
    }

    public User createUser(String username, String rawPassword, Role role, boolean isFirstLogin, boolean isActive) {
        return createUser(username, username, rawPassword, role, isFirstLogin, isActive);
    }

    public boolean resetPassword(int userId, String newRawPassword) {
        ensureAdminAccess();
        if (newRawPassword == null || newRawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Kata sandi baru minimal 6 karakter.");
        }
        String passwordHash = SecurityUtil.hashPassword(newRawPassword.trim());
        return userDao.updatePassword(userId, passwordHash);
    }

    public boolean toggleStatus(int userId, boolean currentActive) {
        ensureAdminAccess();
        return userDao.updateStatus(userId, !currentActive);
    }

    public boolean updateRole(int userId, Role newRole, int currentLoggedInUserId) {
        ensureAdminAccess();
        if (newRole == null) {
            throw new IllegalArgumentException("Silakan pilih peran pengguna yang valid.");
        }
        if (userId == currentLoggedInUserId && newRole != Role.ADMIN) {
            throw new IllegalArgumentException("Anda tidak dapat mengubah peran akun yang sedang Anda gunakan saat ini.");
        }
        return userDao.updateRole(userId, newRole);
    }

    public boolean deleteUser(int userId, int currentLoggedInUserId) {
        ensureAdminAccess();
        if (userId == currentLoggedInUserId) {
            throw new IllegalArgumentException("Anda tidak dapat menghapus akun yang sedang Anda gunakan saat ini.");
        }
        return userDao.delete(userId);
    }
}
