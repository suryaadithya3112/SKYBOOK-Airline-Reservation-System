package com.airline.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Database connection manager and JDBC transaction utility.
 * Configured via db.properties or environment variables.
 */
public class DBConnection {

    private static String url;
    private static String user;
    private static String password;
    private static String driver;

    // Optional override for testing (e.g., in-memory H2 database)
    private static Supplier<Connection> customConnectionSupplier = null;

    static {
        loadConfiguration();
    }

    /**
     * Loads database credentials with precedence:
     * 1. Environment variables (DB_URL, DB_USER, DB_PASSWORD)
     * 2. Project root db.properties
     * 3. Classpath db.properties
     */
    public static synchronized void loadConfiguration() {
        Properties props = new Properties();

        // 1. Try file in project root
        File rootFile = new File("db.properties");
        if (rootFile.exists()) {
            try (InputStream in = new FileInputStream(rootFile)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("[DBConnection] Warning: Could not read local db.properties: " + e.getMessage());
            }
        }

        // 2. Try classpath
        if (props.isEmpty()) {
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException e) {
                System.err.println("[DBConnection] Warning: Could not read classpath db.properties: " + e.getMessage());
            }
        }

        // Fallbacks with environment variable override
        url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) {
            url = props.getProperty("db.url",
                    "jdbc:mysql://localhost:3306/airline_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8");
        }

        user = System.getenv("DB_USER");
        if (user == null || user.isBlank()) {
            user = props.getProperty("db.user");
        }

        password = System.getenv("DB_PASSWORD");
        if (password == null) {
            password = props.getProperty("db.password");
        }

        driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConnection] Warning: JDBC Driver class not found: " + driver);
        }
    }

    /**
     * Sets a custom connection supplier (primarily used during automated tests).
     */
    public static void setCustomConnectionSupplier(Supplier<Connection> supplier) {
        customConnectionSupplier = supplier;
    }

    /**
     * Resets the custom connection supplier to use standard configuration.
     */
    public static void resetConnectionSupplier() {
        customConnectionSupplier = null;
    }

    /**
     * Retrieves an active JDBC Connection.
     *
     * @return Connection instance
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        if (customConnectionSupplier != null) {
            return customConnectionSupplier.get();
        }
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new SQLException(
                    "Database configuration missing or incomplete. Please ensure 'db.properties' exists with valid db.url, db.user, and db.password properties, or provide DB_URL, DB_USER, and DB_PASSWORD environment variables."
            );
        }
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Tests whether connection can be established.
     *
     * @return true if successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DBConnection] Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Starts an atomic database transaction on the connection.
     */
    public static void beginTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            conn.setAutoCommit(false);
        }
    }

    /**
     * Commits the active transaction and restores auto-commit.
     */
    public static void commit(Connection conn) throws SQLException {
        if (conn != null) {
            try {
                conn.commit();
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Rolls back any changes made during the active transaction.
     */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                System.err.println("[DBConnection] Error during rollback: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Safely closes one or more closeable resources without throwing checked
     * exceptions.
     */
    public static void closeQuietly(AutoCloseable... closeables) {
        if (closeables == null)
            return;
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * Checks if the required tables exist; if not, executes schema and seed data.
     */
    public static synchronized void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            boolean usersExist = false;
            try (ResultSet rs = stmt.executeQuery("SELECT 1 FROM users LIMIT 1")) {
                usersExist = rs.next();
            } catch (SQLException ignored) {
                usersExist = false;
            }

            if (!usersExist) {
                System.out.println("[DBConnection] Initializing database tables and sample data...");
                executeSqlScript(conn, "sql/schema.sql");
                executeSqlScript(conn, "sql/seed_data.sql");
                System.out.println("[DBConnection] Database initialization completed.");
            }

            // Version 2.0 Migration Check: Ensure aircraft_models, airports, coupons and
            // new columns exist
            boolean v2TablesExist = false;
            try (ResultSet rs = stmt.executeQuery("SELECT 1 FROM aircraft_models LIMIT 1")) {
                v2TablesExist = rs.next();
            } catch (SQLException ignored) {
                v2TablesExist = false;
            }

            if (!v2TablesExist) {
                System.out.println(
                        "[DBConnection] Upgrading schema to Version 2.0 (fleet, airports, coupons, payments)...");
                executeSqlScript(conn, "sql/migrations/v2_upgrade_schema.sql");
                executeSqlScript(conn, "sql/migrations/v2_seed_data.sql");
                System.out.println("[DBConnection] Version 2.0 upgrade completed successfully.");
            }

            // Ensure current week demonstration flight schedules (25 Nov - 01 Dec 2026) are present
            boolean novSchedulesExist = false;
            try (ResultSet rs = stmt.executeQuery("SELECT 1 FROM flights WHERE DATE(departure_time) = '2026-11-25' LIMIT 1")) {
                novSchedulesExist = rs.next();
            } catch (SQLException ignored) {
                novSchedulesExist = false;
            }

            if (!novSchedulesExist) {
                System.out.println("[DBConnection] Loading demonstration flight schedules (25 Nov - 01 Dec 2026)...");
                executeSqlScript(conn, "sql/update_schedules_nov2026.sql");
                System.out.println("[DBConnection] Demonstration flight schedules loaded successfully.");
            }

            // Ensure Unicode descriptions for promotional coupons are cleanly sanitized
            sanitizeCouponDescriptions(conn);
        } catch (SQLException e) {
            System.err.println("[DBConnection] Could not initialize database: " + e.getMessage());
        }
    }

    private static void sanitizeCouponDescriptions(Connection conn) {
        Map<String, String> standardDescriptions = Map.of(
                "WELCOME10", "10% discount for new customers (Max ₹1,000)",
                "FLY500", "Flat ₹500 discount on bookings over ₹3,000",
                "AIRLINE15", "15% discount on domestic flights (Max ₹2,000)",
                "STUDENT20", "20% special education discount (Max ₹2,500)",
                "TRAVEL1000", "Flat ₹1,000 discount on premium routes over ₹8,000");

        String updateSql = "UPDATE coupons SET description = ? WHERE coupon_code = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement("SELECT coupon_code, description FROM coupons");
                PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            try (ResultSet rs = checkStmt.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("coupon_code");
                    String desc = rs.getString("description");
                    String expected = standardDescriptions.get(code);
                    if (expected != null && (desc == null || !expected.equals(desc) || desc.contains("Ô")
                            || desc.contains("Ö") || desc.contains("?"))) {
                        updateStmt.setString(1, expected);
                        updateStmt.setString(2, code);
                        updateStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException ignored) {
            // Table may not exist yet on fresh setup before initial script execution
        }
    }

    private static void executeSqlScript(Connection conn, String scriptPath) {
        File f = new File(scriptPath);
        if (!f.exists()) {
            System.err.println("[DBConnection] SQL script not found at " + scriptPath);
            return;
        }

        try {
            List<String> lines = Files.readAllLines(Path.of(scriptPath), StandardCharsets.UTF_8);
            StringBuilder cleanSql = new StringBuilder();
            for (String line : lines) {
                String lineTrimmed = line.trim();
                if (!lineTrimmed.startsWith("--") && !lineTrimmed.startsWith("/*")) {
                    cleanSql.append(line).append("\n");
                }
            }

            String[] statements = cleanSql.toString().split(";\\s*(\\r?\\n|$)");
            try (Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    String trimmed = sql.trim();
                    if (!trimmed.isEmpty()) {
                        try {
                            stmt.execute(trimmed);
                        } catch (SQLException ex) {
                            // Ignore harmless duplicate / DB creation notices
                            if (!ex.getMessage().contains("already exists") && !ex.getMessage().contains("Duplicate")) {
                                System.err.println("[DBConnection] Notice on statement: " + ex.getMessage());
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[DBConnection] Failed reading script " + scriptPath + ": " + e.getMessage());
        }
    }

    // Getters for configuration metadata
    public static String getUrl() {
        return url;
    }

    public static String getUser() {
        return user;
    }
}
