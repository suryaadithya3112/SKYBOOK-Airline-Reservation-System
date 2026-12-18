package com.airline.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Centralized utility for formatting currency in Indian Rupees (INR / ₹).
 * Ensures consistent UTF-8 Rupee symbol representation across Admin and Customer portals.
 */
public final class CurrencyUtils {

    public static final String RUPEE_SYMBOL = "₹";

    private static final DecimalFormat RUPEE_FORMAT;
    private static final DecimalFormat RUPEE_NO_DECIMALS_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("en-IN"));
        symbols.setCurrencySymbol(RUPEE_SYMBOL);
        RUPEE_FORMAT = new DecimalFormat("₹#,##,##0.00", symbols);
        RUPEE_NO_DECIMALS_FORMAT = new DecimalFormat("₹#,##,##0", symbols);
    }

    private CurrencyUtils() {
        // Utility class
    }

    /**
     * Formats a BigDecimal amount as Indian Rupee with 2 decimal places (e.g., "₹1,000.00").
     */
    public static synchronized String format(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0.00";
        }
        return RUPEE_FORMAT.format(amount);
    }

    /**
     * Formats a double amount as Indian Rupee with 2 decimal places (e.g., "₹500.00").
     */
    public static synchronized String format(double amount) {
        return RUPEE_FORMAT.format(amount);
    }

    /**
     * Formats a BigDecimal amount without decimals (e.g., "₹1,000", "₹2,500").
     */
    public static synchronized String formatWithoutDecimals(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0";
        }
        return RUPEE_NO_DECIMALS_FORMAT.format(amount);
    }

    /**
     * Formats a double amount without decimals (e.g., "₹500").
     */
    public static synchronized String formatWithoutDecimals(double amount) {
        return RUPEE_NO_DECIMALS_FORMAT.format(amount);
    }
}

