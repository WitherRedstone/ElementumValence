package com.chinaex123.elementum_valence.util;

import java.util.Locale;

public final class EnergyFormat {
    private static final String[] UNITS = {"", "K", "M", "G", "T", "P"};
    private static final double[] DIVISORS = {1.0, 1e3, 1e6, 1e9, 1e12, 1e15};

    public static String format(long energy) {
        long abs = Math.abs(energy);
        if (abs < 1000) {
            return Long.toString(energy);
        }
        int unit = 0;
        while (unit < UNITS.length - 1 && abs >= (long) DIVISORS[unit + 1]) {
            unit++;
        }
        double value = energy / DIVISORS[unit];
        if (Math.abs(value) >= 999.95 && unit < UNITS.length - 1) {
            unit++;
            value = energy / DIVISORS[unit];
        }
        return trim(value) + UNITS[unit];
    }

    private static String trim(double value) {
        String text = String.format(Locale.ROOT, "%.1f", value);
        if (text.endsWith(".0")) {
            return text.substring(0, text.length() - 2);
        }
        return text;
    }
}
