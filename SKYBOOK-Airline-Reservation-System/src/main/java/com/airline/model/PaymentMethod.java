package com.airline.model;

/**
 * Supported payment methods in the simulated payment gateway.
 */
public enum PaymentMethod {
    UPI("UPI (GPay / PhonePe / Paytm / BHIM)"),
    CREDIT_CARD("Credit Card (Visa / MasterCard / RuPay)"),
    DEBIT_CARD("Debit Card"),
    NET_BANKING("Net Banking"),
    WALLET("Mobile Wallet (Paytm / Amazon Pay)");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PaymentMethod fromString(String text) {
        if (text == null) return UPI;
        for (PaymentMethod pm : values()) {
            if (pm.name().equalsIgnoreCase(text.trim()) || pm.displayName.equalsIgnoreCase(text.trim())) {
                return pm;
            }
        }
        return UPI;
    }
}

