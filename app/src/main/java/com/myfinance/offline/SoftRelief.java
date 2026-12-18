package com.myfinance.offline;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.LruCache;

/**
 * Soft Relief 2 renderer.
 *
 * Copies the reference HTML box-shadow rules exactly:
 *   light surface #EBECF2, dark surface #23262B,
 *   level 1: -2/-2 blur 4 (+2/+2), level 2: -6/-6 blur 12 (+6/+6),
 *   level 3: -10/-10 blur 20 (+10/+10), wide: -5/-5 blur 10 (+5/+5),
 *   feature card: -8/-8 blur 18 (+8/+8), sunken: +6/+6 blur 14,
 *   field: +3/+3 blur 7 (focus +4/+4 blur 9),
 *   circles: convex/flat/concave.
 *
 * Every element face uses the page surface colour. Only the two soft shadows
 * (white top-left highlight and grey bottom-right shadow) give the raised or
 * pressed look. Pressed / sunken elements use the matching inner shadows.
 * Shadows are blurred rounded-rect masks (CSS blur radius -> Gaussian sigma = blur / 2).
 */
final class SoftRelief {
    private SoftRelief() { }

    static final int L_SURFACE = 0xFFEBECF2, D_SURFACE = 0xFF23262B;
    /** Neumorphic 3 swaps the page surface to the website's Soft Ledger canvas. */
    static int SURFACE_L = L_SURFACE, SURFACE_D = D_SURFACE;

    // Outer shadow styles
    static final int OUT_1 = 1, OUT_2 = 2, OUT_3 = 3, OUT_WIDE = 4, OUT_FEATURE = 5,
            OUT_CIRCLE_CONVEX = 6, OUT_CIRCLE_FLAT = 7, OUT_CIRCLE_CONCAVE = 8, OUT_THUMB = 9;
    // Face styles
    static final int FACE_SURFACE = 0,
            FACE_PRESS_1 = 11, FACE_PRESS_2 = 12, FACE_PRESS_3 = 13, FACE_PRESS_WIDE = 14,
            FACE_FIELD = 21, FACE_FIELD_FOCUS = 22, FACE_SUNKEN = 23, FACE_SWITCH_TRACK = 24,
            FACE_CIRCLE_CONVEX = 31, FACE_CIRCLE_FLAT = 32, FACE_CIRCLE_CONCAVE = 33, FACE_THUMB = 34;

    static int outerStyleForTier(int tier) {
        if (tier <= 1) return OUT_1;
        if (tier == 2) return OUT_2;
        if (tier == 3) return OUT_3;
        if (tier == 4) return OUT_WIDE;
        return OUT_FEATURE;
    }

    static int pressedFaceForTier(int tier) {
        if (tier <= 1) return FACE_PRESS_1;
        if (tier == 2) return FACE_PRESS_2;
        if (tier == 3) return FACE_PRESS_3;
        if (tier == 4) return FACE_PRESS_WIDE;
        return FACE_PRESS_2;
    }

    static int circleOuterStyle(int style) {
        return style == 1 ? OUT_CIRCLE_FLAT : (style == 2 ? OUT_CIRCLE_CONCAVE : OUT_CIRCLE_CONVEX);
    }

    static int circleFaceStyle(int style) {
        return style == 1 ? FACE_CIRCLE_FLAT : (style == 2 ? FACE_CIRCLE_CONCAVE : FACE_CIRCLE_CONVEX);
    }

    // ---------------- specs (in dp; multiplied by density) ----------------

    private static float[] outerDp(int style) {
        switch (style) {
            case OUT_1: return new float[]{2f, 4f};
            case OUT_2: return new float[]{6f, 12f};
            case OUT_3: return new float[]{10f, 20f};
            case OUT_WIDE: return new float[]{5f, 10f};
            case OUT_FEATURE: return new float[]{8f, 18f};
            case OUT_CIRCLE_FLAT:
            case OUT_THUMB: return new float[]{2f, 5f};
            default: return new float[]{6f, 12f}; // convex / concave circles
        }
    }

    private static int rgba(int r, int g, int b, float a) {
        int ai = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (ai << 24) | (r << 16) | (g << 8) | b;
    }

    private static int outerHiColor(int style, boolean light) {
        float a;
        switch (style) {
            case OUT_CIRCLE_FLAT: a = light ? 0.72f : 0.03f; break;
            case OUT_CIRCLE_CONVEX: a = light ? 0.92f : 0.055f; break;
            case OUT_CIRCLE_CONCAVE: a = light ? 0.92f : 0.05f; break;
            case OUT_THUMB: a = light ? 0.95f : 0.06f; break;
            case OUT_3: a = light ? 0.94f : 0.06f; break;
            case OUT_FEATURE: a = light ? 0.94f : 0.055f; break;
            default: a = light ? 0.88f : 0.055f; break;
        }
        return rgba(255, 255, 255, a);
    }

    private static int outerShColor(int style, boolean light) {
        if (light) {
            float a;
            switch (style) {
                case OUT_1: a = 0.32f; break;
                case OUT_CIRCLE_FLAT: a = 0.22f; break;
                case OUT_THUMB: a = 0.45f; break;
                case OUT_3: a = 0.48f; break;
                case OUT_FEATURE: a = 0.45f; break;
                case OUT_CIRCLE_CONVEX:
                case OUT_CIRCLE_CONCAVE: a = 0.45f; break;
                default: a = 0.42f; break;
            }
            return rgba(163, 171, 191, a);
        }
        int r = 10, g = 11, b = 14;
        float a;
        switch (style) {
            case OUT_1: a = 0.48f; break;
            case OUT_CIRCLE_FLAT: r = 8; g = 9; b = 12; a = 0.35f; break;
            case OUT_THUMB: r = 8; g = 9; b = 12; a = 0.72f; break;
            case OUT_3: r = 8; g = 9; b = 12; a = 0.72f; break;
            case OUT_FEATURE: r = 8; g = 9; b = 12; a = 0.68f; break;
            case OUT_CIRCLE_CONVEX:
            case OUT_CIRCLE_CONCAVE: r = 8; g = 9; b = 12; a = 0.68f; break;
            default: a = 0.62f; break;
        }
        return rgba(r, g, b, a);
    }

    private static boolean isInsetFace(int faceStyle) {
        return (faceStyle >= FACE_PRESS_1 && faceStyle <= FACE_PRESS_WIDE)
                || faceStyle == FACE_FIELD || faceStyle == FACE_FIELD_FOCUS
                || faceStyle == FACE_SUNKEN || faceStyle == FACE_SWITCH_TRACK;
    }

    private static float[] insetDp(int faceStyle) {
        switch (faceStyle) {
            case FACE_PRESS_1: return new float[]{2f, 4f};
            case FACE_PRESS_2: return new float[]{6f, 12f};
            case FACE_PRESS_3: return new float[]{10f, 20f};
            case FACE_PRESS_WIDE: return new float[]{5f, 10f};
            case FACE_FIELD: return new float[]{3f, 7f};
            case FACE_FIELD_FOCUS: return new float[]{4f, 9f};
            case FACE_SWITCH_TRACK: return new float[]{3f, 6f};
            default: return new float[]{6f, 14f}; // FACE_SUNKEN
        }
    }

    private static int insetHiColor(int faceStyle, boolean light) {
        float a;
        if (light) {
            switch (faceStyle) {
                case FACE_PRESS_1: a = 0.88f; break;
                case FACE_PRESS_2: a = 0.88f; break;
                case FACE_PRESS_3: a = 0.92f; break;
                case FACE_PRESS_WIDE: a = 0.88f; break;
                case FACE_FIELD: a = 0.90f; break;
                case FACE_FIELD_FOCUS: a = 0.95f; break;
                case FACE_SWITCH_TRACK: a = 0.90f; break;
                default: a = 0.90f; break; // sunken
            }
        } else {
            switch (faceStyle) {
                case FACE_PRESS_1: a = 0.055f; break;
                case FACE_PRESS_2: a = 0.055f; break;
                case FACE_PRESS_3: a = 0.06f; break;
                case FACE_PRESS_WIDE: a = 0.055f; break;
                case FACE_FIELD: a = 0.05f; break;
                case FACE_FIELD_FOCUS: a = 0.075f; break;
                case FACE_SWITCH_TRACK: a = 0.05f; break;
                default: a = 0.05f; break; // sunken
            }
        }
        return rgba(255, 255, 255, a);
    }

    private static int insetShColor(int faceStyle, boolean light) {
        if (light) {
            if (faceStyle == FACE_FIELD_FOCUS) return rgba(145, 155, 180, 0.52f);
            if (faceStyle == FACE_SWITCH_TRACK) return rgba(163, 171, 191, 0.42f);
            float a;
            switch (faceStyle) {
                case FACE_PRESS_1: a = 0.32f; break;
                case FACE_PRESS_2: a = 0.42f; break;
                case FACE_PRESS_3: a = 0.48f; break;
                case FACE_PRESS_WIDE: a = 0.42f; break;
                case FACE_FIELD: a = 0.42f; break;
                default: a = 0.42f; break; // sunken
            }
            return rgba(163, 171, 191, a);
        }
        if (faceStyle == FACE_FIELD_FOCUS) return rgba(6, 7, 10, 0.78f);
        if (faceStyle == FACE_PRESS_3) return rgba(8, 9, 12, 0.72f);
        if (faceStyle == FACE_PRESS_1) return rgba(10, 11, 14, 0.48f);
        if (faceStyle == FACE_PRESS_2 || faceStyle == FACE_PRESS_WIDE) return rgba(10, 11, 14, 0.62f);
        if (faceStyle == FACE_FIELD) return rgba(8, 9, 12, 0.68f);
        if (faceStyle == FACE_SWITCH_TRACK) return rgba(8, 9, 12, 0.68f);
        return rgba(8, 9, 12, 0.65f); // sunken
    }

    // ---------------- caches ----------------

    private static final class Outer {
        final Bitmap bm;
        final int margin;
        Outer(Bitmap bm, int margin) { this.bm = bm; this.margin = margin; }
    }

    private static final LruCache<String, Outer> OUTERS = new LruCache<String, Outer>(14 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Outer o) { return o.bm.getByteCount(); }
    };

    private static final LruCache<String, Bitmap> FACES = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Bitmap b) { return b.getByteCount(); }
    };

    private static final Paint sPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Rect sDst = new Rect();

    // ---------------- blur mask ----------------

    private static float sdRR(float px, float py, float hbX, float hbY, float r) {
        float qx = Math.abs(px) - hbX;
        float qy = Math.abs(py) - hbY;
        float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
        return (float) Math.hypot(ox, oy) + Math.min(Math.max(qx, qy), 0f) - r;
    }

    /** Rounded-rect coverage mask (low-res) blurred with 3 box passes (sigma approx Gaussian). */
    private static float[] blurredMask(int outW, int outH, int ds, float left, float top, float w, float h,
                                       float rad, float sigma) {
        int lw = Math.max(2, (outW + ds - 1) / ds);
        int lh = Math.max(2, (outH + ds - 1) / ds);
        float[] buf = new float[lw * lh];
        float l = left / ds, t = top / ds, r = (left + w) / ds, b = (top + h) / ds;
        float cx = (l + r) * 0.5f, cy = (t + b) * 0.5f;
        float halfW = Math.max(0f, (r - l) * 0.5f);
        float halfH = Math.max(0f, (b - t) * 0.5f);
        float rr = Math.min(rad / ds, Math.min(halfW, halfH));
        float hbX = Math.max(0f, halfW - rr), hbY = Math.max(0f, halfH - rr);
        for (int y = 0; y < lh; y++) {
            float py = y + 0.5f - cy;
            int base = y * lw;
            for (int x = 0; x < lw; x++) {
                float px = x + 0.5f - cx;
                float cov = 0.5f - sdRR(px, py, hbX, hbY, rr);
                if (cov > 0f) buf[base + x] = cov > 1f ? 1f : cov;
            }
        }
        int br = Math.round(sigma / ds);
        if (br >= 1) {
            boxH(buf, lw, lh, br);
            boxV(buf, lw, lh, br);
            boxH(buf, lw, lh, br);
            boxV(buf, lw, lh, br);
            boxH(buf, lw, lh, br);
            boxV(buf, lw, lh, br);
        }
        return buf;
    }

    private static void boxH(float[] a, int w, int h, int r) {
        float inv = 1f / (2 * r + 1);
        float[] tmp = new float[w];
        for (int y = 0; y < h; y++) {
            int base = y * w;
            float sum = 0f;
            for (int i = 0; i <= r && i < w; i++) sum += a[base + i];
            for (int x = 0; x < w; x++) {
                tmp[x] = sum * inv;
                int add = x + r;
                int rem = x - r - 1;
                if (add < w) sum += a[base + add];
                if (rem >= 0) sum -= a[base + rem];
            }
            System.arraycopy(tmp, 0, a, base, w);
        }
    }

    private static void boxV(float[] a, int w, int h, int r) {
        float inv = 1f / (2 * r + 1);
        float[] tmp = new float[h];
        for (int x = 0; x < w; x++) {
            float sum = 0f;
            for (int i = 0; i <= r && i < h; i++) sum += a[i * w + x];
            for (int y = 0; y < h; y++) {
                tmp[y] = sum * inv;
                int add = y + r;
                int rem = y - r - 1;
                if (add < h) sum += a[add * w + x];
                if (rem >= 0) sum -= a[rem * w + x];
            }
            for (int y = 0; y < h; y++) a[y * w + x] = tmp[y];
        }
    }

    // ---------------- outer shadow ----------------

    private static Outer outerBitmap(boolean light, int w, int h, float radPx, int style, float density) {
        if (density <= 0f) return null;
        float[] dp = outerDp(style);
        float off = dp[0] * density;
        float blur = dp[1] * density;
        float sig = blur * 0.5f;
        float r = Math.max(0f, Math.min(radPx, Math.min(w, h) * 0.5f));
        int margin = (int) Math.ceil(off + sig * 2.5f + 1.5f);
        int outW = w + margin * 2, outH = h + margin * 2;
        if (outW > 4096 || outH > 4096) return null;
        String key = "O" + (light ? "L" : "D") + "|" + outW + "x" + outH + "|" + Math.round(r) + "|" + style
                + "|" + Math.round(density * 100f);
        Outer hit = OUTERS.get(key);
        if (hit == null) {
            long area = (long) outW * outH;
            int ds = area > 900000L ? 3 : (area > 200000L ? 2 : 1);
            int lw = Math.max(2, (outW + ds - 1) / ds), lh = Math.max(2, (outH + ds - 1) / ds);
            float[] hiM = blurredMask(outW, outH, ds, margin - off, margin - off, w, h, r, sig);
            float[] shM = blurredMask(outW, outH, ds, margin + off, margin + off, w, h, r, sig);
            int hc = outerHiColor(style, light), sc = outerShColor(style, light);
            float ha = ((hc >>> 24) & 0xFF) / 255f, sa = ((sc >>> 24) & 0xFF) / 255f;
            int hcr = (hc >>> 16) & 0xFF, hcg = (hc >>> 8) & 0xFF, hcb = hc & 0xFF;
            int scr = (sc >>> 16) & 0xFF, scg = (sc >>> 8) & 0xFF, scb = sc & 0xFF;
            int[] px = new int[lw * lh];
            for (int i = 0; i < px.length; i++) {
                float aH = hiM[i] * ha, aS = shM[i] * sa;
                float outA = aH + aS * (1f - aH);
                if (outA <= 0.003f) { px[i] = 0; continue; }
                float inv = 1f / outA;
                int rr = Math.min(255, Math.max(0, Math.round((hcr * aH + scr * aS * (1f - aH)) * inv)));
                int gg = Math.min(255, Math.max(0, Math.round((hcg * aH + scg * aS * (1f - aH)) * inv)));
                int bb = Math.min(255, Math.max(0, Math.round((hcb * aH + scb * aS * (1f - aH)) * inv)));
                px[i] = (Math.min(255, Math.round(outA * 255f)) << 24) | (rr << 16) | (gg << 8) | bb;
            }
            Bitmap bm = Bitmap.createBitmap(px, lw, lh, Bitmap.Config.ARGB_8888);
            hit = new Outer(bm, margin);
            OUTERS.put(key, hit);
        }
        return hit;
    }

    static void drawOuterShadow(Canvas c, float left, float top, float w, float h, float radPx, int style,
                                boolean light, float density, float alpha) {
        if (w < 2f || h < 2f || alpha <= 0.004f) return;
        Outer o = outerBitmap(light, Math.max(2, Math.round(w)), Math.max(2, Math.round(h)), radPx, style, density);
        if (o == null) return;
        sPaint.setShader(null);
        sPaint.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
        sDst.set(Math.round(left - o.margin), Math.round(top - o.margin),
                Math.round(left + w + o.margin), Math.round(top + h + o.margin));
        c.drawBitmap(o.bm, null, sDst, sPaint);
    }

    // ---------------- faces ----------------

    private static Bitmap faceBitmap(boolean light, int w, int h, float rad, int faceStyle, float density) {
        if (w < 2 || h < 2 || density <= 0f) return null;
        float r = Math.max(0f, Math.min(rad, Math.min(w, h) * 0.5f));
        String key = "F" + (light ? "L" : "D") + "|" + w + "x" + h + "|" + Math.round(r) + "|" + faceStyle
                + "|" + Math.round(density * 100f);
        Bitmap hit = FACES.get(key);
        if (hit != null) return hit;
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, w, h), r, r, Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (faceStyle == FACE_PRESS_3) {
            fp.setShader(new LinearGradient(0, 0, w, h,
                    light ? 0xFFE3E5EC : 0xFF1F2227, light ? 0xFFF2F3F8 : 0xFF272A30, Shader.TileMode.CLAMP));
        } else if (faceStyle == FACE_CIRCLE_CONCAVE) {
            fp.setShader(new LinearGradient(0, 0, w, h,
                    light ? 0xFFDCE0EA : 0xFF1B1D22, light ? 0xFFF7F8FC : 0xFF2B2F36, Shader.TileMode.CLAMP));
        } else {
            fp.setColor(light ? SURFACE_L : SURFACE_D);
        }
        c.drawRect(0, 0, w, h, fp);
        if (isInsetFace(faceStyle)) {
            float[] dp = insetDp(faceStyle);
            float off = dp[0] * density;
            float sig = dp[1] * density * 0.5f;
            drawInnerShadow(c, w, h, r, -off, -off, sig, insetHiColor(faceStyle, light));
            drawInnerShadow(c, w, h, r, off, off, sig, insetShColor(faceStyle, light));
        }
        c.restore();
        FACES.put(key, bm);
        return bm;
    }

    private static void drawInnerShadow(Canvas c, int w, int h, float rad, float dx, float dy, float sig, int color) {
        int ds = (w * (long) h > 160000L) ? 2 : 1;
        int lw = Math.max(2, (w + ds - 1) / ds), lh = Math.max(2, (h + ds - 1) / ds);
        float[] mask = blurredMask(w, h, ds, dx, dy, w, h, rad, sig);
        int a = (color >>> 24) & 0xFF;
        int rgb = color & 0xFFFFFF;
        int[] px = new int[lw * lh];
        for (int i = 0; i < px.length; i++) {
            float covered = 1f - mask[i];
            if (covered <= 0.004f) { px[i] = 0; continue; }
            int pa = Math.round(Math.min(1f, covered) * a);
            px[i] = (pa << 24) | rgb;
        }
        Bitmap bm = Bitmap.createBitmap(px, lw, lh, Bitmap.Config.ARGB_8888);
        sPaint.setShader(null);
        sPaint.setAlpha(255);
        sDst.set(0, 0, w, h);
        c.drawBitmap(bm, null, sDst, sPaint);
        bm.recycle();
    }

    static void drawFace(Canvas c, float left, float top, float w, float h, float radPx, int faceStyle,
                         boolean light, float density, float alpha) {
        if (w < 2f || h < 2f || alpha <= 0.004f) return;
        float r = Math.max(0f, Math.min(radPx, Math.min(w, h) * 0.5f));
        if (isInsetFace(faceStyle)) {
            Bitmap bm = faceBitmap(light, Math.max(2, Math.round(w)), Math.max(2, Math.round(h)), r, faceStyle, density);
            if (bm == null) return;
            sPaint.setShader(null);
            sPaint.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
            sDst.set(Math.round(left), Math.round(top), Math.round(left + w), Math.round(top + h));
            c.drawBitmap(bm, null, sDst, sPaint);
            return;
        }
        Paint p = sPaint;
        p.setShader(null);
        if (faceStyle == FACE_CIRCLE_CONCAVE) {
            p.setShader(new LinearGradient(left, top, left + w, top + h,
                    light ? 0xFFDCE0EA : 0xFF1B1D22, light ? 0xFFF7F8FC : 0xFF2B2F36, Shader.TileMode.CLAMP));
        } else if (faceStyle == FACE_THUMB) {
            p.setColor(MainActivity.NEO3 ? (light ? 0xFFEEF1F6 : 0xFF282B31) : (light ? 0xFFF1F2F7 : 0xFF282B31));
        } else {
            p.setColor(light ? SURFACE_L : SURFACE_D);
        }
        p.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255f))));
        c.drawRoundRect(new RectF(left, top, left + w, top + h), r, r, p);
        p.setShader(null);
    }

    // ---------------- standalone helpers (elements outside a relief host) ----------------

    private static int fitMargin(int w, int h, int outerStyle, float density) {
        float[] dp = outerDp(outerStyle);
        float ext = dp[0] * density + dp[1] * density * 1.25f + 2f;
        return (int) Math.min(ext, Math.min(w, h) * 0.18f);
    }

    static void drawStandaloneRaised(Canvas c, int w, int h, int rDp, int tier, boolean light, float density) {
        int style = outerStyleForTier(tier);
        int margin = fitMargin(w, h, style, density);
        float fl = margin, ft = margin, fw = w - margin * 2f, fh = h - margin * 2f;
        if (fw < 2f || fh < 2f) return;
        float rad = Math.min(rDp * density, Math.min(fw, fh) * 0.5f);
        drawOuterShadow(c, fl, ft, fw, fh, rad, style, light, density, 1f);
        drawFace(c, fl, ft, fw, fh, rad, FACE_SURFACE, light, density, 1f);
    }

    static void drawStandaloneInset(Canvas c, int w, int h, int rDp, boolean compact, boolean focused, int pressTier,
                                    boolean light, float density) {
        if (w < 2 || h < 2) return;
        float rad = Math.min(rDp * density, Math.min(w, h) * 0.5f);
        int fs = pressTier > 0 ? pressedFaceForTier(pressTier)
                : (compact ? (focused ? FACE_FIELD_FOCUS : FACE_FIELD) : FACE_SUNKEN);
        Bitmap bm = faceBitmap(light, w, h, rad, fs, density);
        if (bm == null) return;
        sPaint.setShader(null);
        sPaint.setAlpha(255);
        sDst.set(0, 0, w, h);
        c.drawBitmap(bm, null, sDst, sPaint);
    }

    /** Toggle switch track: pill with the reference inset shadow (3/6). */
    static void drawSwitchTrack(Canvas c, int left, int top, int w, int h, boolean light, float density) {
        if (w < 2 || h < 2) return;
        Bitmap bm = faceBitmap(light, w, h, h * 0.5f, FACE_SWITCH_TRACK, density);
        if (bm == null) return;
        sPaint.setShader(null);
        sPaint.setAlpha(255);
        sDst.set(left, top, left + w, top + h);
        c.drawBitmap(bm, null, sDst, sPaint);
    }

    /** Toggle switch thumb: 22dp raised circle, surface-alt colour, 2/5 shadow. */
    static void drawSwitchThumb(Canvas c, float left, float top, float size, boolean light, float density) {
        if (size < 2f) return;
        drawOuterShadow(c, left, top, size, size, size * 0.5f, OUT_THUMB, light, density, 1f);
        drawFace(c, left, top, size, size, size * 0.5f, FACE_THUMB, light, density, 1f);
    }

    static void drawStandaloneCircle(Canvas c, int w, int h, int style, boolean light, float density) {
        int os = circleOuterStyle(style);
        int margin = fitMargin(w, h, os, density);
        float fl = margin, ft = margin, fw = w - margin * 2f, fh = h - margin * 2f;
        if (fw < 2f || fh < 2f) return;
        float rad = Math.min(fw, fh) * 0.5f;
        drawOuterShadow(c, fl, ft, fw, fh, rad, os, light, density, 1f);
        drawFace(c, fl, ft, fw, fh, rad, circleFaceStyle(style), light, density, 1f);
    }
}
