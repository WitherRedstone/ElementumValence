package com.chinaex123.elementum_valence.common.util;

import java.util.Locale;

public final class AmountFormat {
    private static final String[] UNITS = {"", "K", "M", "G", "T", "P"};
    private static final double[] DIVISORS = {1.0, 1e3, 1e6, 1e9, 1e12, 1e15};

    public static String format(long value) {
        long abs = Math.abs(value);
        if (abs < 1000) {
            return Long.toString(value);
        }
        int unit = 0;
        while (unit < UNITS.length - 1 && abs >= (long) DIVISORS[unit + 1]) {
            unit++;
        }
        double scaled = value / DIVISORS[unit];
        if (Math.abs(scaled) >= 999.995 && unit < UNITS.length - 1) {
            unit++;
            scaled = value / DIVISORS[unit];
        }
        return trimTrailingZeros(String.format(Locale.ROOT, "%.2f", scaled)) + UNITS[unit];
    }

    private static String trimTrailingZeros(String text) {
        if (!text.contains(".")) {
            return text;
        }
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '0') {
            end--;
        }
        if (end > 0 && text.charAt(end - 1) == '.') {
            end--;
        }
        return text.substring(0, end);
    }
}
