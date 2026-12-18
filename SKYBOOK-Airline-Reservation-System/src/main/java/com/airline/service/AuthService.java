package com.airline.service;

import com.airline.dao.UserDAO;
import com.airline.model.Role;
import com.airline.model.User;
import com.airline.util.SessionManager;

import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Service handling authentication, user validation, and session management.
 */
public class AuthService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Authenticates credentials and initializes the user session upon success.
     */
    public User login(String username, String password) throws SQLException, IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        User user = userDAO.authenticate(username.trim(), password);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        SessionManager.setCurrentUser(user);
        return user;
    }

    /**
     * Registers a new customer with input validation.
     */
    public User registerCustomer(String username, String password, String confirmPassword,
                                 String fullName, String email, String phone) throws SQLException, IllegalArgumentException {

        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters long.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Please provide a valid email address (e.g., user@domain.com).");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        if (userDAO.isUsernameTaken(cleanUsername)) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' is already registered.");
        }
        if (userDAO.isEmailTaken(cleanEmail)) {
            throw new IllegalArgumentException("Email address '" + cleanEmail + "' is already in use.");
        }

        User newUser = new User(
                cleanUsername,
                "", // will be hashed in DAO
                "", // salt will be generated in DAO
                fullName.trim(),
                cleanEmail,
                phone != null ? phone.trim() : "",
                Role.CUSTOMER
        );

        boolean success = userDAO.register(newUser, password);
        if (!success) {
            throw new SQLException("Failed to create customer account.");
        }

        return newUser;
    }

    public void logout() {
        SessionManager.logout();
    }
}
