package com.example.pennytrack.utils;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class CurrencyUtils {

    private CurrencyUtils() {}

    private static DecimalFormat df(String pattern) {
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US));
    }

    private static String number(double value) {
        String pattern = value == Math.floor(value) ? "#,##0" : "#,##0.##";
        return df(pattern).format(value);
    }

    /** 34200 -> "Rs. 34,200"  |  1250.5 -> "Rs. 1,250.5" */
    public static String format(double value) {
        return "Rs. " + number(value);
    }

    /** "+Rs. 5,000" for income, "-Rs. 2,400" for expense. */
    public static String signed(double value, boolean income) {
        return (income ? "+" : "-") + format(value);
    }

    /**
     * Same text as {@link #format(double)}, but the "Rs. " prefix is rendered
     * smaller so the numeric amount carries the visual weight.
     */
    public static CharSequence styled(double value) {
        return styledAmount("", value);
    }

    /** Styled variant of {@link #signed(double, boolean)}. */
    public static CharSequence styledSigned(double value, boolean income) {
        return styledAmount(income ? "+" : "-", value);
    }

    private static CharSequence styledAmount(String sign, double value) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (!sign.isEmpty()) sb.append(sign);
        int prefixStart = sb.length();
        sb.append("Rs. ");
        sb.setSpan(new RelativeSizeSpan(0.72f), prefixStart, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append(number(value));
        return sb;
    }

    /** 34200 -> "34.2k" (used in charts). */
    public static String compact(double value) {
        if (Math.abs(value) >= 1000) {
            return String.format(Locale.US, "%.1fk", value / 1000.0);
        }
        return String.format(Locale.US, "%.0f", value);
    }
}
