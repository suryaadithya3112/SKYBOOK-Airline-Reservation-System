package com.airline.dao;

import com.airline.model.Role;
import com.airline.model.User;
import com.airline.util.DBConnection;
import com.airline.util.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Data Access Object for User operations using Prepared Statements.
 */
public class UserDAO {

    /**
     * Authenticates a user by username and plaintext password.
     *
     * @return User object if credentials are valid, null otherwise
     */
    public User authenticate(String username, String password) throws SQLException {
        if (username == null || password == null) return null;

        String sql = "SELECT id, username, password_hash, salt, full_name, email, phone, role, created_at " +
                "FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String salt = rs.getString("salt");
                    String storedHash = rs.getString("password_hash");

                    if (PasswordUtils.verifyPassword(password, salt, storedHash)) {
                        User authenticatedUser = mapResultSetToUser(rs);
                        // Transparent migration: upgrade legacy SHA-256 hash to PBKDF2WithHmacSHA256
                        if (PasswordUtils.isLegacyHash(storedHash)) {
                            upgradePasswordToPbkdf2(authenticatedUser.getId(), password, salt);
                        }
                        return authenticatedUser;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Registers a new user with salted password hashing.
     */
    public boolean register(User user, String plaintextPassword) throws SQLException {
        String salt = PasswordUtils.generateSalt();
        String passwordHash = PasswordUtils.hashPassword(plaintextPassword, salt);

        String sql = "INSERT INTO users (username, password_hash, salt, full_name, email, phone, role) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername().trim());
            stmt.setString(2, passwordHash);
            stmt.setString(3, salt);
            stmt.setString(4, user.getFullName().trim());
            stmt.setString(5, user.getEmail().trim());
            stmt.setString(6, user.getPhone() != null ? user.getPhone().trim() : null);
            stmt.setString(7, user.getRole() != null ? user.getRole().name() : Role.CUSTOMER.name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setId(generatedKeys.getInt(1));
                    }
                }
                user.setSalt(salt);
                user.setPasswordHash(passwordHash);
                return true;
            }
        }
        return false;
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt, full_name, email, phone, role, created_at " +
                "FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt, full_name, email, phone, role, created_at " +
                "FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public boolean isUsernameTaken(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isEmailTaken(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void upgradePasswordToPbkdf2(int userId, String plaintextPassword, String salt) {
        String newHash = PasswordUtils.hashPassword(plaintextPassword, salt);
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHash);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[UserDAO] Deferred password upgrade for user " + userId + ": " + e.getMessage());
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;

        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("salt"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                Role.fromString(rs.getString("role")),
                createdAt
        );
    }
}
