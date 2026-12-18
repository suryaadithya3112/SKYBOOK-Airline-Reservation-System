package com.airline.util;

import com.airline.model.Role;
import com.airline.model.User;

/**
 * Manages user authentication state and session context across the application.
 */
public class SessionManager {
    private static User currentUser = null;

    public static synchronized void setCurrentUser(User user) {
        currentUser = user;
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public static synchronized boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    public static synchronized boolean isCustomer() {
        return currentUser != null && currentUser.getRole() == Role.CUSTOMER;
    }

    public static synchronized void logout() {
        currentUser = null;
    }

    public static synchronized void clearSession() {
        logout();
    }
}
