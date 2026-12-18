package com.airline.service;

import com.airline.dao.CouponDAO;
import com.airline.model.Coupon;
import com.airline.model.DiscountType;
import com.airline.model.FareBreakdown;
import com.airline.util.CurrencyUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service managing coupon validations, backend fare recalculation, and usage tracking.
 */
public class CouponService {

    public static final BigDecimal TAX_AND_FEES_PER_PASSENGER = BigDecimal.valueOf(250.00);

    private final CouponDAO couponDAO;

    public CouponService() {
        this.couponDAO = new CouponDAO();
    }

    public CouponService(CouponDAO couponDAO) {
        this.couponDAO = couponDAO;
    }

    /**
     * Calculates transparent and verifiable fare breakdown in the backend.
     *
     * @param unitPrice      Flight base price per seat
     * @param passengerCount Number of passengers booked
     * @param couponCode     Promotional coupon code (optional, can be null or empty)
     * @param userId         Logged-in customer ID (for usage checking)
     * @return Computed FareBreakdown
     */
    public FareBreakdown calculateFareBreakdown(BigDecimal unitPrice, int passengerCount, String couponCode, int userId)
            throws SQLException, IllegalArgumentException {

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        if (passengerCount <= 0) {
            throw new IllegalArgumentException("Passenger count must be at least 1.");
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(passengerCount)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = TAX_AND_FEES_PER_PASSENGER.multiply(BigDecimal.valueOf(passengerCount)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon appliedCoupon = null;

        if (couponCode != null && !couponCode.trim().isEmpty()) {
            appliedCoupon = validateCoupon(couponCode.trim(), subtotal, userId);
            discountAmount = computeDiscount(appliedCoupon, subtotal);
        }

        BigDecimal payableAfterDiscount = subtotal.subtract(discountAmount);
        if (payableAfterDiscount.compareTo(BigDecimal.ZERO) < 0) {
            payableAfterDiscount = BigDecimal.ZERO;
        }

        BigDecimal finalAmount = payableAfterDiscount.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        return new FareBreakdown(unitPrice, passengerCount, subtotal, appliedCoupon, discountAmount, taxAmount, finalAmount);
    }

    /**
     * Validates that a coupon exists, is active, within validity dates, meets minimum spend,
     * and has not exceeded global or user usage limits.
     */
    public Coupon validateCoupon(String couponCode, BigDecimal bookingSubtotal, int userId)
            throws SQLException, IllegalArgumentException {

        if (couponCode == null || couponCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a coupon code.");
        }

        Coupon coupon = couponDAO.getCouponByCode(couponCode.trim());
        if (coupon == null) {
            throw new IllegalArgumentException("Invalid coupon code '" + couponCode.trim() + "'.");
        }

        if (!coupon.isActiveStatus()) {
            throw new IllegalArgumentException("Coupon '" + coupon.getCouponCode() + "' is currently inactive.");
        }

        LocalDate today = LocalDate.now();
        if (coupon.getValidFrom() != null && today.isBefore(coupon.getValidFrom())) {
            throw new IllegalArgumentException("Coupon '" + coupon.getCouponCode() + "' is not active yet (starts " + coupon.getValidFrom() + ").");
        }
        if (coupon.getValidUntil() != null && today.isAfter(coupon.getValidUntil())) {
            throw new IllegalArgumentException("Coupon '" + coupon.getCouponCode() + "' has expired on " + coupon.getValidUntil() + ".");
        }

        if (coupon.isUsageLimitReached()) {
            throw new IllegalArgumentException("Coupon '" + coupon.getCouponCode() + "' usage limit has been reached.");
        }

        if (coupon.getMinimumBookingAmount() != null && bookingSubtotal != null) {
            if (bookingSubtotal.compareTo(coupon.getMinimumBookingAmount()) < 0) {
                throw new IllegalArgumentException("Minimum booking amount of " +
                        CurrencyUtils.formatWithoutDecimals(coupon.getMinimumBookingAmount()) +
                        " required for coupon '" + coupon.getCouponCode() + "'. Current subtotal: " +
                        CurrencyUtils.formatWithoutDecimals(bookingSubtotal));
            }
        }

        if (userId > 0 && couponDAO.hasUserUsedCoupon(coupon.getId(), userId)) {
            throw new IllegalArgumentException("You have already used coupon '" + coupon.getCouponCode() + "'. Single use per customer.");
        }

        return coupon;
    }

    /**
     * Computes the discount value based on PERCENTAGE (with optional maximum cap) or FLAT.
     */
    public BigDecimal computeDiscount(Coupon coupon, BigDecimal subtotal) {
        if (coupon == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            // discount = subtotal * (rate / 100)
            BigDecimal rate = coupon.getDiscountValue().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            discount = subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);

            if (coupon.getMaximumDiscount() != null && coupon.getMaximumDiscount().compareTo(BigDecimal.ZERO) > 0) {
                if (discount.compareTo(coupon.getMaximumDiscount()) > 0) {
                    discount = coupon.getMaximumDiscount();
                }
            }
        } else {
            // Flat discount
            discount = coupon.getDiscountValue();
            if (discount.compareTo(subtotal) > 0) {
                discount = subtotal;
            }
        }

        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    public void recordUsage(Connection conn, int couponId, int userId, int bookingId, BigDecimal discount) throws SQLException {
        couponDAO.recordCouponUsage(conn, couponId, userId, bookingId, discount);
        couponDAO.incrementUsageCount(conn, couponId);
    }

    public List<Coupon> getAllCoupons() throws SQLException {
        return couponDAO.getAllCoupons();
    }

    public List<Coupon> getActiveCoupons() throws SQLException {
        return couponDAO.getActiveCoupons();
    }

    public void saveCoupon(Coupon coupon) throws SQLException, IllegalArgumentException {
        if (coupon == null) {
            throw new IllegalArgumentException("Coupon data cannot be null.");
        }
        if (coupon.getCouponCode() == null || coupon.getCouponCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Coupon code is required.");
        }
        if (coupon.getDiscountValue() == null || coupon.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount value must be greater than zero.");
        }
        if (coupon.getValidFrom() == null || coupon.getValidUntil() == null) {
            throw new IllegalArgumentException("Validity start and end dates are required.");
        }
        if (coupon.getValidUntil().isBefore(coupon.getValidFrom())) {
            throw new IllegalArgumentException("Validity end date cannot be before start date.");
        }

        if (coupon.getId() > 0) {
            couponDAO.updateCoupon(coupon);
        } else {
            Coupon existing = couponDAO.getCouponByCode(coupon.getCouponCode());
            if (existing != null) {
                throw new IllegalArgumentException("Coupon code '" + coupon.getCouponCode() + "' already exists.");
            }
            couponDAO.createCoupon(coupon);
        }
    }

    public boolean deleteCoupon(int id) throws SQLException {
        return couponDAO.deleteCoupon(id);
    }
}

