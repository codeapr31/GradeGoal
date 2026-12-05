package com.gradegoal.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Exact decimal arithmetic for marks.
 *
 * Plain double addition can produce values such as 89.49999999999999 instead of 89.5,
 * which would then round to the wrong grade. Every mark calculation in the application
 * goes through these helpers, which use BigDecimal internally, so no unexpected
 * rounding happens in intermediate steps.
 */
public final class MarkMath {

    private MarkMath() {
    }

    /** Exact sum of any number of mark values. */
    public static double add(double... values) {
        BigDecimal sum = BigDecimal.ZERO;
        for (double value : values) {
            sum = sum.add(BigDecimal.valueOf(value));
        }
        return sum.doubleValue();
    }

    /** Exact a - b. */
    public static double subtract(double a, double b) {
        return BigDecimal.valueOf(a).subtract(BigDecimal.valueOf(b)).doubleValue();
    }

    /** Exact average of two values (division by 2 always terminates). */
    public static double average(double a, double b) {
        return BigDecimal.valueOf(a).add(BigDecimal.valueOf(b))
                .divide(BigDecimal.valueOf(2))
                .doubleValue();
    }

    /** Converts a double to an exact BigDecimal using its shortest decimal representation. */
    public static BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value);
    }

    /** a / b with 10 decimal places of precision (used for SGPA values). */
    public static double divide(BigDecimal a, BigDecimal b) {
        return a.divide(b, 10, RoundingMode.HALF_UP).doubleValue();
    }
}
