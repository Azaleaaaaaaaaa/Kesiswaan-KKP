package id.sch.smktanjungpriok2.kesiswaan.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String username;     // ID Unik untuk login (NIS / NIP / Email / username)
    private String fullName;     // Nama Pengguna / Tampilan di Dashboard
    private String passwordHash;
    private Role role;
    private boolean isFirstLogin;
    private boolean isActive;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String username, String fullName, String passwordHash, Role role, boolean isFirstLogin, boolean isActive) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isFirstLogin = isFirstLogin;
        this.isActive = isActive;
    }

    public User(int id, String username, String passwordHash, Role role, boolean isFirstLogin, boolean isActive) {
        this(id, username, username, passwordHash, role, isFirstLogin, isActive);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName != null ? fullName : "";
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Mengembalikan nama tampilan yang ramah. Jika fullName terisi, gunakan fullName.
     * Jika tidak, gunakan username sebagai fallback.
     */
    public String getDisplayName() {
        if (fullName != null && !fullName.isBlank()) {
            return fullName;
        }
        return username != null ? username : "";
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isFirstLogin() {
        return isFirstLogin;
    }

    public void setFirstLogin(boolean firstLogin) {
        isFirstLogin = firstLogin;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", isFirstLogin=" + isFirstLogin +
                ", isActive=" + isActive +
                '}';
    }
}
