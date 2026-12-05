package com.gradegoal.util;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formats numbers for display. Formatting never changes stored values;
 * it is only used when text is shown on screen.
 */
public final class DisplayFormat {

    /** Shown wherever a value has not been entered yet. */
    public static final String EMPTY = "—";

    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(Locale.US);
    private static final DecimalFormat MARKS = new DecimalFormat("0.##", SYMBOLS);
    private static final DecimalFormat TWO_DECIMALS = new DecimalFormat("0.00", SYMBOLS);

    static {
        TWO_DECIMALS.setRoundingMode(RoundingMode.HALF_UP);
        MARKS.setRoundingMode(RoundingMode.HALF_UP);
    }

    private DisplayFormat() {
    }

    /** Marks or credits: "25.5", "86", "—" when missing. */
    public static String marks(Number value) {
        return value == null ? EMPTY : MARKS.format(value.doubleValue());
    }

    /** "47.5 / 50" style text. */
    public static String marksOutOf(Number value, int maximum) {
        return marks(value) + " / " + maximum;
    }

    /** SGPA / grade point averages: always two decimal places. */
    public static String sgpa(Number value) {
        return value == null ? EMPTY : TWO_DECIMALS.format(value.doubleValue());
    }

    /** "+0.42" / "-0.42" for differences. */
    public static String signed(Number value) {
        if (value == null) {
            return EMPTY;
        }
        double v = value.doubleValue();
        String text = TWO_DECIMALS.format(Math.abs(v));
        if (text.equals("0.00")) {
            return "0.00";
        }
        return (v > 0 ? "+" : "-") + text;
    }

    /** Text placed in an input field for editing ("" when missing). */
    public static String editable(Number value) {
        return value == null ? "" : MARKS.format(value.doubleValue());
    }
}
