package com.airline.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrencyUtilsTest {

    @Test
    @DisplayName("Format BigDecimal with Rupee symbol and two decimal places")
    void testFormatBigDecimal() {
        assertEquals("₹500.00", CurrencyUtils.format(BigDecimal.valueOf(500)));
        assertEquals("₹1,000.00", CurrencyUtils.format(BigDecimal.valueOf(1000)));
        assertEquals("₹2,500.00", CurrencyUtils.format(BigDecimal.valueOf(2500)));
        assertEquals("₹0.00", CurrencyUtils.format((BigDecimal) null));
    }

    @Test
    @DisplayName("Format double with Rupee symbol and two decimal places")
    void testFormatDouble() {
        assertEquals("₹500.00", CurrencyUtils.format(500.0));
        assertEquals("₹1,000.00", CurrencyUtils.format(1000.0));
        assertEquals("₹8,000.00", CurrencyUtils.format(8000.0));
    }

    @Test
    @DisplayName("Format without decimals for promo cards and discount tags")
    void testFormatWithoutDecimals() {
        assertEquals("₹500", CurrencyUtils.formatWithoutDecimals(BigDecimal.valueOf(500)));
        assertEquals("₹1,000", CurrencyUtils.formatWithoutDecimals(BigDecimal.valueOf(1000)));
        assertEquals("₹2,500", CurrencyUtils.formatWithoutDecimals(BigDecimal.valueOf(2500)));
        assertEquals("₹0", CurrencyUtils.formatWithoutDecimals((BigDecimal) null));
    }

    @Test
    @DisplayName("Ensure Rupee symbol is exactly Unicode U+20B9")
    void testRupeeSymbolConstant() {
        assertEquals("\u20B9", CurrencyUtils.RUPEE_SYMBOL);
        assertTrue(CurrencyUtils.format(BigDecimal.valueOf(100)).startsWith("\u20B9"));
    }
}

