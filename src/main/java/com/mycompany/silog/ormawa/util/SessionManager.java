package com.mycompany.silog.ormawa.util;

import com.mycompany.silog.ormawa.model.Pengguna;

/**
 * Menyimpan sesi pengguna yang sedang aktif pada aplikasi desktop.
 */
public final class SessionManager {

    private static Pengguna currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(Pengguna user) {
        currentUser = user;
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "Admin".equalsIgnoreCase(currentUser.getPeran());
    }

    public static boolean isPetugas() {
        return currentUser != null && "Petugas".equalsIgnoreCase(currentUser.getPeran());
    }

    public static void clearSession() {
        currentUser = null;
    }
}
