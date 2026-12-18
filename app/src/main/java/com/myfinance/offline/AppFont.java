package com.myfinance.offline;

import android.content.Context;
import android.graphics.Typeface;

/**
 * Typography system for My Finance.
 * - Soft Relief 2 (Themes 3): Inter across all weights.
 * - Soft Ledger (Theme 4 / NEO3): Manrope for display headings, KPIs, brand & titles;
 *   Inter for body copy, labels, inputs, metadata & list rows (matching HTML reference).
 * Both font families live in assets/fonts and fall back safely to system fonts if missing.
 */
final class AppFont {
    static final int REGULAR = 400, MEDIUM = 500, SEMIBOLD = 600, BOLD = 700, EXTRABOLD = 800;

    private static Typeface sRegular, sMedium, sSemiBold, sBold;
    private static Typeface sManrope, sMR, sMM, sMS, sMB, sMXB;

    private AppFont() { }

    private static Typeface manrope(Context ctx, int weight) {
        Typeface cached = weight >= EXTRABOLD ? sMXB
                : (weight >= BOLD ? sMB : (weight >= SEMIBOLD ? sMS : (weight >= MEDIUM ? sMM : sMR)));
        if (cached != null) return cached;
        try {
            if (sManrope == null) {
                Context app = ctx.getApplicationContext();
                sManrope = Typeface.createFromAsset((app != null ? app : ctx).getAssets(), "fonts/Manrope-Variable.ttf");
            }
            Typeface tf = android.os.Build.VERSION.SDK_INT >= 28
                    ? Typeface.create(sManrope, weight, false)
                    : Typeface.create(sManrope, weight >= SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL);
            if (weight >= EXTRABOLD) sMXB = tf;
            else if (weight >= BOLD) sMB = tf;
            else if (weight >= SEMIBOLD) sMS = tf;
            else if (weight >= MEDIUM) sMM = tf;
            else sMR = tf;
            return tf;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Typeface inter(Context ctx, int weight) {
        Typeface cached = weight >= BOLD ? sBold : (weight >= SEMIBOLD ? sSemiBold : (weight >= MEDIUM ? sMedium : sRegular));
        if (cached != null) return cached;
        String file = weight >= BOLD ? "fonts/Inter-Bold.ttf"
                : (weight >= SEMIBOLD ? "fonts/Inter-SemiBold.ttf"
                : (weight >= MEDIUM ? "fonts/Inter-Medium.ttf" : "fonts/Inter-Regular.ttf"));
        Typeface tf;
        try {
            Context app = ctx.getApplicationContext();
            tf = Typeface.createFromAsset((app != null ? app : ctx).getAssets(), file);
        } catch (Throwable t) {
            tf = null;
        }
        if (tf == null) {
            tf = Typeface.create("sans-serif", weight >= SEMIBOLD ? Typeface.BOLD : Typeface.NORMAL);
        }
        if (weight >= BOLD) sBold = tf;
        else if (weight >= SEMIBOLD) sSemiBold = tf;
        else if (weight >= MEDIUM) sMedium = tf;
        else sRegular = tf;
        return tf;
    }

    /** Display role: Manrope for Soft Ledger (Theme 4), Inter for Soft Relief 2. */
    static Typeface display(Context ctx, int weight) {
        if (MainActivity.NEO3) {
            Typeface m = manrope(ctx, weight);
            if (m != null) return m;
        }
        return inter(ctx, weight);
    }

    /** Body role: Inter across all themes (matches HTML --font-body). */
    static Typeface body(Context ctx, int weight) {
        return inter(ctx, weight);
    }

    /** Backwards-compatible default font lookup. */
    static Typeface get(Context ctx, int weight) {
        if (MainActivity.NEO3) {
            return weight >= BOLD ? display(ctx, weight) : body(ctx, weight);
        }
        return inter(ctx, weight);
    }

    /** Loads all required weights once so the first screen never stalls on font parsing. */
    static void preload(Context ctx) {
        inter(ctx, REGULAR);
        inter(ctx, MEDIUM);
        inter(ctx, SEMIBOLD);
        inter(ctx, BOLD);
        if (MainActivity.NEO3) {
            manrope(ctx, SEMIBOLD);
            manrope(ctx, BOLD);
            manrope(ctx, EXTRABOLD);
        }
    }
}
