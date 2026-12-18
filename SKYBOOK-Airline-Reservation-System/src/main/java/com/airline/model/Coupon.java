package com.airline.model;

import com.airline.util.CurrencyUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Coupon entity representing a promotional discount code in SKYBOOK V2.0.
 */
public class Coupon {
    private int id;
    private String couponCode;
    private String description;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private BigDecimal maximumDiscount;
    private BigDecimal minimumBookingAmount;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private int usageLimit;
    private int usedCount;
    private boolean activeStatus;
    private LocalDateTime createdAt;

    public Coupon() {
        this.discountType = DiscountType.PERCENTAGE;
        this.minimumBookingAmount = BigDecimal.ZERO;
        this.usageLimit = 1000;
        this.usedCount = 0;
        this.activeStatus = true;
    }

    public Coupon(int id, String couponCode, String description, DiscountType discountType,
                  BigDecimal discountValue, BigDecimal maximumDiscount, BigDecimal minimumBookingAmount,
                  LocalDate validFrom, LocalDate validUntil, int usageLimit, int usedCount,
                  boolean activeStatus, LocalDateTime createdAt) {
        this.id = id;
        this.couponCode = couponCode;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.maximumDiscount = maximumDiscount;
        this.minimumBookingAmount = minimumBookingAmount != null ? minimumBookingAmount : BigDecimal.ZERO;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.usageLimit = usageLimit;
        this.usedCount = usedCount;
        this.activeStatus = activeStatus;
        this.createdAt = createdAt;
    }

    public Coupon(String couponCode, String description, DiscountType discountType,
                  BigDecimal discountValue, BigDecimal maximumDiscount, BigDecimal minimumBookingAmount,
                  LocalDate validFrom, LocalDate validUntil) {
        this();
        this.couponCode = couponCode;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.maximumDiscount = maximumDiscount;
        this.minimumBookingAmount = minimumBookingAmount != null ? minimumBookingAmount : BigDecimal.ZERO;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCouponCode() {
        return couponCode != null ? couponCode.toUpperCase().trim() : null;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode != null ? couponCode.toUpperCase().trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public BigDecimal getMaximumDiscount() {
        return maximumDiscount;
    }

    public void setMaximumDiscount(BigDecimal maximumDiscount) {
        this.maximumDiscount = maximumDiscount;
    }

    public BigDecimal getMinimumBookingAmount() {
        return minimumBookingAmount;
    }

    public void setMinimumBookingAmount(BigDecimal minimumBookingAmount) {
        this.minimumBookingAmount = minimumBookingAmount;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public boolean isActiveStatus() {
        return activeStatus;
    }

    public void setActiveStatus(boolean activeStatus) {
        this.activeStatus = activeStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isExpired() {
        LocalDate today = LocalDate.now();
        return validUntil != null && today.isAfter(validUntil);
    }

    public boolean isNotStartedYet() {
        LocalDate today = LocalDate.now();
        return validFrom != null && today.isBefore(validFrom);
    }

    public boolean isUsageLimitReached() {
        return usageLimit > 0 && usedCount >= usageLimit;
    }

    public String getFormattedDiscount() {
        if (discountType == DiscountType.PERCENTAGE) {
            String str = discountValue.stripTrailingZeros().toPlainString() + "% OFF";
            if (maximumDiscount != null && maximumDiscount.compareTo(BigDecimal.ZERO) > 0) {
                str += " (Max " + CurrencyUtils.formatWithoutDecimals(maximumDiscount) + ")";
            }
            return str;
        } else {
            return "Flat " + CurrencyUtils.formatWithoutDecimals(discountValue) + " OFF";
        }
    }

    @Override
    public String toString() {
        return getCouponCode() + " - " + getFormattedDiscount();
    }
}

