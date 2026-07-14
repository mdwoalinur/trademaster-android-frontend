package com.trademaster.mobile.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class NumberFormatUtil {

    private NumberFormatUtil() {
    }

    public static String formatWhole(Long value) {
        if (value == null) {
            return "";
        }
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    public static String formatQuantity(Number value) {
        if (value == null) {
            return "-";
        }
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    public static String formatDecimal(Double value) {
        if (value == null) {
            return "";
        }
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        numberFormat.setMinimumFractionDigits(0);
        numberFormat.setMaximumFractionDigits(2);
        return numberFormat.format(value);
    }

    public static String formatAmount(Double value) {
        return formatDecimal(value);
    }

    public static String formatAmount(BigDecimal value) {
        if (value == null) {
            return "";
        }
        return formatDecimal(value.doubleValue());
    }
}
