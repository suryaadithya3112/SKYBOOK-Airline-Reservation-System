package com.airline.model;

import com.airline.util.CurrencyUtils;
import java.math.BigDecimal;

/**
 * Value object encapsulating transparent, verifiable fare breakdown in SKYBOOK V2.0.
 */
public class FareBreakdown {

    private BigDecimal unitPrice;
    private int passengerCount;
    private BigDecimal subtotal;
    private Coupon appliedCoupon;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal finalPayableAmount;

    public FareBreakdown(BigDecimal unitPrice, int passengerCount, BigDecimal subtotal,
                         Coupon appliedCoupon, BigDecimal discountAmount, BigDecimal taxAmount,
                         BigDecimal finalPayableAmount) {
        this.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        this.passengerCount = passengerCount;
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
        this.appliedCoupon = appliedCoupon;
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.taxAmount = taxAmount != null ? taxAmount : BigDecimal.ZERO;
        this.finalPayableAmount = finalPayableAmount != null ? finalPayableAmount : BigDecimal.ZERO;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public Coupon getAppliedCoupon() {
        return appliedCoupon;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getFinalPayableAmount() {
        return finalPayableAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalPayableAmount;
    }

    public boolean hasCouponApplied() {
        return appliedCoupon != null && discountAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    public String getFormattedSubtotal() {
        return formatCurrency(subtotal);
    }

    public String getFormattedDiscount() {
        return formatCurrency(discountAmount);
    }

    public String getFormattedTax() {
        return formatCurrency(taxAmount);
    }

    public String getFormattedFinalAmount() {
        return formatCurrency(finalPayableAmount);
    }

    private String formatCurrency(BigDecimal amount) {
        return CurrencyUtils.format(amount);
    }
}

