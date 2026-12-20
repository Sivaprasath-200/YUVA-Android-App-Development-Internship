package com.sivaprasath.pocketspend.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.sivaprasath.pocketspend.R;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Formatting and category styling helpers shared across all PocketSpend screens.
 */
public final class FormatUtils {

    private static final Locale IN_LOCALE = Locale.forLanguageTag("en-IN");

    private FormatUtils() {
    }

    /** Formats e.g. 2485.0 as "₹2,485.00" (always 2 decimals for hero/banner totals). */
    public static String formatCurrencyFull(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(IN_LOCALE);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "₹" + nf.format(amount);
    }

    /** Formats whole rupees compactly (e.g. "₹120") and fractional amounts with 2 decimals. */
    public static String formatCurrencyCompact(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(IN_LOCALE);
        if (Math.abs(amount - Math.rint(amount)) < 0.005) {
            nf.setMinimumFractionDigits(0);
            nf.setMaximumFractionDigits(0);
        } else {
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);
        }
        return "₹" + nf.format(amount);
    }

    /** Converts ISO date "yyyy-MM-dd" to readable "20 Dec 2026". */
    public static String formatDisplayDate(String isoDate) {
        SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat outFmt = new SimpleDateFormat("dd MMM yyyy", Locale.US);
        try {
            Date parsed = inFmt.parse(isoDate);
            if (parsed != null) {
                return outFmt.format(parsed);
            }
        } catch (ParseException ignored) {
            // Fall through to raw string
        }
        return isoDate;
    }

    public static String getTodayIso() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String getCategoryBadgeLetter(String category) {
        if (category == null) return "O";
        switch (category) {
            case "Food":     return "F";
            case "Travel":   return "T";
            case "Study":    return "S";
            case "Bills":    return "B";
            case "Shopping": return "Sh";
            default:         return "O";
        }
    }

    public static int getCategoryBgColor(Context ctx, String category) {
        if (category == null) return ContextCompat.getColor(ctx, R.color.cat_other_bg);
        switch (category) {
            case "Food":     return ContextCompat.getColor(ctx, R.color.cat_food_bg);
            case "Travel":   return ContextCompat.getColor(ctx, R.color.cat_travel_bg);
            case "Study":    return ContextCompat.getColor(ctx, R.color.cat_study_bg);
            case "Bills":    return ContextCompat.getColor(ctx, R.color.cat_bills_bg);
            case "Shopping": return ContextCompat.getColor(ctx, R.color.cat_shopping_bg);
            default:         return ContextCompat.getColor(ctx, R.color.cat_other_bg);
        }
    }

    public static int getCategoryFgColor(Context ctx, String category) {
        if (category == null) return ContextCompat.getColor(ctx, R.color.cat_other_fg);
        switch (category) {
            case "Food":     return ContextCompat.getColor(ctx, R.color.cat_food_fg);
            case "Travel":   return ContextCompat.getColor(ctx, R.color.cat_travel_fg);
            case "Study":    return ContextCompat.getColor(ctx, R.color.cat_study_fg);
            case "Bills":    return ContextCompat.getColor(ctx, R.color.cat_bills_fg);
            case "Shopping": return ContextCompat.getColor(ctx, R.color.cat_shopping_fg);
            default:         return ContextCompat.getColor(ctx, R.color.cat_other_fg);
        }
    }
}
