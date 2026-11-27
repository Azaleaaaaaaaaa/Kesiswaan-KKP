package id.sch.smktanjungpriok2.kesiswaan.config;

import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;

import java.time.LocalDateTime;

public class AppSession {

    private static User currentUser;
    private static LocalDateTime loginTime;

    public static synchronized void setSession(User user) {
        currentUser = user;
        loginTime = LocalDateTime.now();
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    public static synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public static synchronized LocalDateTime getLoginTime() {
        return loginTime;
    }

    public static synchronized void clearSession() {
        currentUser = null;
        loginTime = null;
    }
}
