package com.airline.service;

import com.airline.dao.CouponDAO;
import com.airline.model.Coupon;
import com.airline.model.DiscountType;
import com.airline.model.FareBreakdown;
import com.airline.util.DBConnection;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CouponServiceTest {

    private static JdbcDataSource dataSource;
    private CouponDAO couponDAO;
    private CouponService couponService;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:coupon_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        DBConnection.setCustomConnectionSupplier(() -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS coupons (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "coupon_code VARCHAR(30) NOT NULL UNIQUE, " +
                    "description VARCHAR(255), " +
                    "discount_type VARCHAR(20) NOT NULL, " +
                    "discount_value DECIMAL(10, 2) NOT NULL, " +
                    "maximum_discount DECIMAL(10, 2), " +
                    "minimum_booking_amount DECIMAL(10, 2) DEFAULT 0.00, " +
                    "valid_from DATE NOT NULL, " +
                    "valid_until DATE NOT NULL, " +
                    "usage_limit INT DEFAULT 1000, " +
                    "used_count INT DEFAULT 0, " +
                    "active_status BOOLEAN DEFAULT TRUE, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS coupon_usage (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "coupon_id INT NOT NULL, " +
                    "user_id INT NOT NULL, " +
                    "booking_id INT NOT NULL, " +
                    "discount_applied DECIMAL(10, 2) NOT NULL, " +
                    "used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void setupTestData() throws SQLException {
        couponDAO = new CouponDAO();
        couponService = new CouponService(couponDAO);

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM coupon_usage");
            stmt.execute("DELETE FROM coupons");

            // Seed required coupons
            stmt.execute("INSERT INTO coupons (coupon_code, description, discount_type, discount_value, maximum_discount, minimum_booking_amount, valid_from, valid_until, usage_limit, used_count, active_status) VALUES " +
                    "('WELCOME10', '10% discount for new customers (Max ₹1,000)', 'PERCENTAGE', 10.00, 1000.00, 0.00, '2026-01-01', '2028-12-31', 5000, 0, TRUE), " +
                    "('FLY500', 'Flat ₹500 discount on bookings over ₹3,000', 'FLAT', 500.00, 500.00, 3000.00, '2026-01-01', '2028-12-31', 2000, 0, TRUE), " +
                    "('AIRLINE15', '15% discount (Max ₹2,000)', 'PERCENTAGE', 15.00, 2000.00, 4000.00, '2026-01-01', '2028-12-31', 3000, 0, TRUE), " +
                    "('STUDENT20', '20% discount (Max ₹2,500)', 'PERCENTAGE', 20.00, 2500.00, 2000.00, '2026-01-01', '2028-12-31', 1500, 0, TRUE), " +
                    "('TRAVEL1000', 'Flat ₹1,000 discount on bookings over ₹8,000', 'FLAT', 1000.00, 1000.00, 8000.00, '2026-01-01', '2028-12-31', 1000, 0, TRUE)");
        }
    }

    @Test
    void testWelcome10PercentageAndCapCalculation() throws SQLException {
        // Base price: ₹8,000, Passengers: 2 -> Subtotal: ₹16,000
        // WELCOME10: 10% of ₹16,000 = ₹1,600 -> Capped at ₹1,000
        // Taxes: 2 * ₹250 = ₹500
        // Final Payable: 16,000 - 1,000 + 500 = ₹15,500
        FareBreakdown fb = couponService.calculateFareBreakdown(
                BigDecimal.valueOf(8000), 2, "WELCOME10", 1);

        assertNotNull(fb);
        assertEquals(new BigDecimal("16000.00"), fb.getSubtotal());
        assertEquals(new BigDecimal("1000.00"), fb.getDiscountAmount());
        assertEquals(new BigDecimal("500.00"), fb.getTaxAmount());
        assertEquals(new BigDecimal("15500.00"), fb.getFinalPayableAmount());
        assertTrue(fb.hasCouponApplied());
    }

    @Test
    void testWelcome10WithoutReachingCap() throws SQLException {
        // Base price: ₹4,000, Passengers: 1 -> Subtotal: ₹4,000
        // 10% of ₹4,000 = ₹400 (under ₹1,000 cap)
        // Taxes: ₹250
        // Final: 4,000 - 400 + 250 = ₹3,850
        FareBreakdown fb = couponService.calculateFareBreakdown(
                BigDecimal.valueOf(4000), 1, "WELCOME10", 1);

        assertEquals(new BigDecimal("4000.00"), fb.getSubtotal());
        assertEquals(new BigDecimal("400.00"), fb.getDiscountAmount());
        assertEquals(new BigDecimal("3850.00"), fb.getFinalPayableAmount());
    }

    @Test
    void testFly500MinimumBookingAmountEnforcement() {
        // Subtotal: ₹2,000 (minimum is ₹3,000)
        assertThrows(IllegalArgumentException.class, () ->
                couponService.calculateFareBreakdown(BigDecimal.valueOf(2000), 1, "FLY500", 1));

        // Subtotal: ₹3,500 (meets minimum ₹3,000)
        assertDoesNotThrow(() -> {
            FareBreakdown fb = couponService.calculateFareBreakdown(
                    BigDecimal.valueOf(3500), 1, "FLY500", 1);
            assertEquals(new BigDecimal("500.00"), fb.getDiscountAmount());
            assertEquals(new BigDecimal("3250.00"), fb.getFinalPayableAmount()); // 3500 - 500 + 250 = 3250
        });
    }

    @Test
    void testTravel1000FlatDiscount() throws SQLException {
        FareBreakdown fb = couponService.calculateFareBreakdown(
                BigDecimal.valueOf(9000), 1, "TRAVEL1000", 1);

        assertEquals(new BigDecimal("9000.00"), fb.getSubtotal());
        assertEquals(new BigDecimal("1000.00"), fb.getDiscountAmount());
        assertEquals(new BigDecimal("8250.00"), fb.getFinalPayableAmount());
    }

    @Test
    void testInvalidAndExpiredCoupons() throws SQLException {
        // Unknown coupon code
        assertThrows(IllegalArgumentException.class, () ->
                couponService.validateCoupon("FAKEDISCOUNT", BigDecimal.valueOf(5000), 1));

        // Create expired coupon
        Coupon expired = new Coupon("EXPIRED50", "Expired 50%", DiscountType.PERCENTAGE,
                BigDecimal.valueOf(50), null, BigDecimal.ZERO,
                LocalDate.now().minusMonths(6), LocalDate.now().minusDays(1));
        couponDAO.createCoupon(expired);

        assertThrows(IllegalArgumentException.class, () ->
                couponService.validateCoupon("EXPIRED50", BigDecimal.valueOf(5000), 1));

        // Create inactive coupon
        Coupon inactive = new Coupon("INACTIVE", "Inactive 10%", DiscountType.PERCENTAGE,
                BigDecimal.valueOf(10), null, BigDecimal.ZERO,
                LocalDate.now().minusDays(1), LocalDate.now().plusMonths(1));
        inactive.setActiveStatus(false);
        couponDAO.createCoupon(inactive);

        assertThrows(IllegalArgumentException.class, () ->
                couponService.validateCoupon("INACTIVE", BigDecimal.valueOf(5000), 1));
    }

    @Test
    void testSingleUsePerCustomer() throws SQLException {
        Coupon c = couponDAO.getCouponByCode("WELCOME10");
        assertNotNull(c);

        try (Connection conn = dataSource.getConnection()) {
            couponService.recordUsage(conn, c.getId(), 42, 101, BigDecimal.valueOf(1000));
        }

        // Customer 42 should not be able to reuse WELCOME10
        assertThrows(IllegalArgumentException.class, () ->
                couponService.validateCoupon("WELCOME10", BigDecimal.valueOf(5000), 42));

        // Another customer (e.g. 99) can still use WELCOME10
        assertDoesNotThrow(() ->
                couponService.validateCoupon("WELCOME10", BigDecimal.valueOf(5000), 99));
    }

    @Test
    void testCalculateWithoutCoupon() throws SQLException {
        FareBreakdown fb = couponService.calculateFareBreakdown(
                BigDecimal.valueOf(5000), 2, null, 1);

        assertEquals(new BigDecimal("10000.00"), fb.getSubtotal());
        assertEquals(BigDecimal.ZERO, fb.getDiscountAmount());
        assertEquals(new BigDecimal("500.00"), fb.getTaxAmount());
        assertEquals(new BigDecimal("10500.00"), fb.getFinalPayableAmount());
        assertFalse(fb.hasCouponApplied());
    }
}

