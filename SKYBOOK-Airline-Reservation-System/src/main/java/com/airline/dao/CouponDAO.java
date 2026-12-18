package com.airline.dao;

import com.airline.model.Coupon;
import com.airline.model.DiscountType;
import com.airline.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Coupons and Promotional Discount Codes.
 */
public class CouponDAO {

    public Coupon getCouponByCode(String code) throws SQLException {
        if (code == null || code.isBlank()) return null;

        String sql = "SELECT * FROM coupons WHERE UPPER(coupon_code) = UPPER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCoupon(rs);
                }
            }
        }
        return null;
    }

    public Coupon getCouponById(int id) throws SQLException {
        String sql = "SELECT * FROM coupons WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCoupon(rs);
                }
            }
        }
        return null;
    }

    public List<Coupon> getAllCoupons() throws SQLException {
        List<Coupon> list = new ArrayList<>();
        String sql = "SELECT * FROM coupons ORDER BY active_status DESC, valid_until DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToCoupon(rs));
            }
        }
        return list;
    }

    public List<Coupon> getActiveCoupons() throws SQLException {
        List<Coupon> list = new ArrayList<>();
        String sql = "SELECT * FROM coupons WHERE active_status = TRUE AND valid_until >= CURRENT_DATE() " +
                "ORDER BY discount_value DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToCoupon(rs));
            }
        }
        return list;
    }

    public boolean createCoupon(Coupon coupon) throws SQLException {
        String sql = "INSERT INTO coupons (coupon_code, description, discount_type, discount_value, " +
                "maximum_discount, minimum_booking_amount, valid_from, valid_until, usage_limit, " +
                "used_count, active_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, coupon.getCouponCode());
            stmt.setString(2, coupon.getDescription());
            stmt.setString(3, coupon.getDiscountType().name());
            stmt.setBigDecimal(4, coupon.getDiscountValue());
            stmt.setBigDecimal(5, coupon.getMaximumDiscount());
            stmt.setBigDecimal(6, coupon.getMinimumBookingAmount());
            stmt.setDate(7, Date.valueOf(coupon.getValidFrom()));
            stmt.setDate(8, Date.valueOf(coupon.getValidUntil()));
            stmt.setInt(9, coupon.getUsageLimit());
            stmt.setInt(10, coupon.getUsedCount());
            stmt.setBoolean(11, coupon.isActiveStatus());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        coupon.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateCoupon(Coupon coupon) throws SQLException {
        String sql = "UPDATE coupons SET coupon_code = ?, description = ?, discount_type = ?, " +
                "discount_value = ?, maximum_discount = ?, minimum_booking_amount = ?, " +
                "valid_from = ?, valid_until = ?, usage_limit = ?, used_count = ?, active_status = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, coupon.getCouponCode());
            stmt.setString(2, coupon.getDescription());
            stmt.setString(3, coupon.getDiscountType().name());
            stmt.setBigDecimal(4, coupon.getDiscountValue());
            stmt.setBigDecimal(5, coupon.getMaximumDiscount());
            stmt.setBigDecimal(6, coupon.getMinimumBookingAmount());
            stmt.setDate(7, Date.valueOf(coupon.getValidFrom()));
            stmt.setDate(8, Date.valueOf(coupon.getValidUntil()));
            stmt.setInt(9, coupon.getUsageLimit());
            stmt.setInt(10, coupon.getUsedCount());
            stmt.setBoolean(11, coupon.isActiveStatus());
            stmt.setInt(12, coupon.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteCoupon(int id) throws SQLException {
        String sql = "DELETE FROM coupons WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public void incrementUsageCount(Connection conn, int couponId) throws SQLException {
        String sql = "UPDATE coupons SET used_count = used_count + 1 WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, couponId);
            stmt.executeUpdate();
        }
    }

    public void recordCouponUsage(Connection conn, int couponId, int userId, int bookingId, BigDecimal discountApplied)
            throws SQLException {
        String sql = "INSERT INTO coupon_usage (coupon_id, user_id, booking_id, discount_applied) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, couponId);
            stmt.setInt(2, userId);
            stmt.setInt(3, bookingId);
            stmt.setBigDecimal(4, discountApplied);
            stmt.executeUpdate();
        }
    }

    public boolean hasUserUsedCoupon(int couponId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM coupon_usage WHERE coupon_id = ? AND user_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, couponId);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ignoreTableMissing) {
            return false;
        }
    }

    private Coupon mapResultSetToCoupon(ResultSet rs) throws SQLException {
        Date vf = rs.getDate("valid_from");
        Date vu = rs.getDate("valid_until");
        Timestamp ts = rs.getTimestamp("created_at");

        return new Coupon(
                rs.getInt("id"),
                rs.getString("coupon_code"),
                rs.getString("description"),
                DiscountType.fromString(rs.getString("discount_type")),
                rs.getBigDecimal("discount_value"),
                rs.getBigDecimal("maximum_discount"),
                rs.getBigDecimal("minimum_booking_amount"),
                vf != null ? vf.toLocalDate() : null,
                vu != null ? vu.toLocalDate() : null,
                rs.getInt("usage_limit"),
                rs.getInt("used_count"),
                rs.getBoolean("active_status"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }
}

