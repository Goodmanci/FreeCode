package com.myfinance.offline;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Sleek, dependency-free interactive charts matching the dark plum & mint/lime/rose fintech theme.
 */
public class Charts {
    public static final int[] PALETTE = {
            0xFFA3E635, // vibrant lime
            0xFF22C55E, // emerald green
            0xFF2DD4BF, // mint teal
            0xFFF43F5E, // coral rose
            0xFFEC4899, // hot pink
            0xFFA855F7, // electric purple
            0xFF38BDF8, // sky cyan
            0xFFFBBF24, // amber
            0xFF94A3B8  // slate
    };

    public interface Formatter {
        String format(long minor);
    }

    /** Soft Relief 2 uses the bundled Inter font in charts too; every other theme keeps its old font. */
    static Typeface appTf(Context c, boolean bold) {
        return MainActivity.RELIEF2 ? AppFont.get(c, bold ? AppFont.BOLD : AppFont.MEDIUM)
                : Typeface.create("sans-serif-medium", bold ? Typeface.BOLD : Typeface.NORMAL);
    }

    static Paint paint(int color, float stroke, boolean fill) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        if (fill) {
            p.setStyle(Paint.Style.FILL);
        } else {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
        return p;
    }

    static int alpha(int c, int a) {
        return (a << 24) | (c & 0xFFFFFF);
    }

    static String compactAxis(long minor) {
        double v = minor / 100.0;
        double abs = Math.abs(v);
        if (abs >= 10_000_000) return String.format(java.util.Locale.US, "%.1fCr", v / 10_000_000.0);
        if (abs >= 100_000) return String.format(java.util.Locale.US, "%.1fL", v / 100_000.0);
        if (abs >= 1_000) return String.format(java.util.Locale.US, "%.1fK", v / 1_000.0);
        return String.format(java.util.Locale.US, "%.0f", v);
    }

    static abstract class Anim extends View {
        float prog = 0f;
        float livePhase = 0f;
        boolean played = false;
        ValueAnimator liveAnim;

        Anim(Context c) {
            super(c);
        }

        long entranceDuration() { return 1050L; }
        long startDelay() { return 60L; }

        public void replay() {
            prog = 0f;
            played = true;
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(entranceDuration());
            va.setInterpolator(new DecelerateInterpolator(2.3f));
            va.addUpdateListener(a -> { prog = (float) a.getAnimatedValue(); invalidate(); });
            va.start();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!played) {
                played = true;
                ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
                va.setDuration(entranceDuration());
                long sd = startDelay();
                if (sd > 0) va.setStartDelay(sd);
                va.setInterpolator(new DecelerateInterpolator(2.3f));
                va.addUpdateListener(a -> {
                    prog = (float) a.getAnimatedValue();
                    invalidate();
                });
                va.start();
            } else {
                prog = 1f;
            }
            if (liveAnim == null) {
                liveAnim = ValueAnimator.ofFloat(0f, 1f);
                liveAnim.setDuration(2800);
                liveAnim.setRepeatCount(ValueAnimator.INFINITE);
                liveAnim.setRepeatMode(ValueAnimator.RESTART);
                liveAnim.setInterpolator(new android.view.animation.LinearInterpolator());
                liveAnim.addUpdateListener(a -> {
                    livePhase = (float) a.getAnimatedValue();
                    invalidate();
                });
                liveAnim.start();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (liveAnim != null) {
                liveAnim.cancel();
                liveAnim = null;
            }
        }
    }

    static int platCol(int def, int aur, int neoL) {
        String t = MainActivity.THEME;
        if ("aurora".equals(t) || "neodark".equals(t)) return aur;
        if ("neolight".equals(t)) return neoL;
        return def;
    }

    static int darken(int col, float f) {
        return (col & 0xFF000000) | (Math.round(((col >> 16) & 0xFF) * f) << 16) | (Math.round(((col >> 8) & 0xFF) * f) << 8) | Math.round((col & 0xFF) * f);
    }

    /** Extruded expense pie with tap-to-inspect readout. Static after a single entrance animation (no continuous redraw loop). */
    public static class Pie extends View {
        final long[] v; final int[] col; final String[] labels; final int textColor, dimColor, face; final Formatter fmt;
        int selected = -1; float selProg = 1f, prog = 0f; boolean played = false; long ptot = 0; boolean hasNeg = false;

        public Pie(Context c, long[] v, int[] col, String[] labels, int textColor, int dimColor, int face, Formatter fmt) {
            super(c);
            this.v = v; this.col = col; this.labels = labels; this.textColor = textColor; this.dimColor = dimColor; this.face = face; this.fmt = fmt;
            for (long x : v) { if (x > 0) ptot += x; else if (x < 0) hasNeg = true; }
            StringBuilder sb = new StringBuilder("Expense breakdown pie chart. ");
            for (int i = 0; i < v.length; i++) if (v[i] > 0 && ptot > 0)
                sb.append(labels[i]).append(' ').append(fmt.format(v[i])).append(", ").append(String.format(java.util.Locale.US, "%.1f%%", 100.0 * v[i] / ptot)).append(". ");
            setContentDescription(sb.toString());
        }

        public void selectIndex(int idx) {
            if (idx < 0 || idx >= v.length || v[idx] <= 0) return;
            selected = (selected == idx) ? -1 : idx;
            ValueAnimator sa = ValueAnimator.ofFloat(0f, 1f);
            sa.setDuration(260);
            sa.setInterpolator(new android.view.animation.OvershootInterpolator(1.4f));
            sa.addUpdateListener(a -> { selProg = (float) a.getAnimatedValue(); invalidate(); });
            sa.start();
        }

        @Override protected void onMeasure(int w, int h) {
            float d = getResources().getDisplayMetrics().density;
            int s = MeasureSpec.getSize(w);
            setMeasuredDimension(s, (int) Math.min(300 * d, Math.max(230 * d, s * 0.82f)));
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!played) {
                played = true;
                ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
                va.setDuration(700);
                va.setInterpolator(new DecelerateInterpolator(2f));
                va.addUpdateListener(a -> { prog = (float) a.getAnimatedValue(); invalidate(); });
                va.start();
            } else prog = 1f;
        }

        float radius(float d) {
            float readout = 46 * d;
            return Math.max(20 * d, Math.min(getWidth() * 0.34f, (getHeight() - readout) / 2f - 14 * d));
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                performClick();
                float d = getResources().getDisplayMetrics().density;
                float cx = getWidth() / 2f, cy = (getHeight() - 46 * d) / 2f;
                float dx = e.getX() - cx, dy = e.getY() - cy;
                if (ptot > 0 && Math.hypot(dx, dy) <= radius(d) * 1.12f) {
                    double deg = Math.toDegrees(Math.atan2(dy, dx)) + 90.0;
                    if (deg < 0) deg += 360.0;
                    double acc = 0;
                    for (int i = 0; i < v.length; i++) {
                        if (v[i] <= 0) continue;
                        double seg = 360.0 * v[i] / ptot;
                        if (deg >= acc && deg < acc + seg) { selectIndex(i); return true; }
                        acc += seg;
                    }
                } else if (selected != -1) { selected = -1; invalidate(); }
            }
            return true;
        }

        @Override public boolean performClick() { return super.performClick(); }

        @Override protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            if (ptot <= 0) return;
            float r = radius(d) * (0.9f + 0.1f * prog);
            float cx = getWidth() / 2f, cy = (getHeight() - 46 * d) / 2f;
            float depth = 8 * d * prog;
            // soft ground shadow
            c.drawOval(new RectF(cx - r * 0.98f, cy + depth + r * 0.80f, cx + r * 0.98f, cy + depth + r * 1.10f), paint(0x26000000, 0, true));
            c.drawOval(new RectF(cx - r * 0.84f, cy + depth + r * 0.86f, cx + r * 0.84f, cy + depth + r * 1.04f), paint(0x26000000, 0, true));
            int cnt = 0;
            for (long x : v) if (x > 0) cnt++;
            float total = 360f * prog, used = 0f, start = -90f;
            float[] st = new float[v.length], sw = new float[v.length];
            for (int i = 0; i < v.length; i++) {
                if (v[i] <= 0) continue;
                float seg = 360f * v[i] / ptot;
                st[i] = start; sw[i] = Math.min(seg, Math.max(0f, total - used));
                used += seg; start += seg;
            }
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < v.length; i++) {
                    if (v[i] <= 0 || sw[i] <= 0f) continue;
                    boolean isSel = i == selected;
                    float mid = (float) Math.toRadians(st[i] + (360f * v[i] / ptot) / 2f);
                    float pop = isSel ? 7 * d * selProg : 0f;
                    float ox = (float) Math.cos(mid) * pop, oy = (float) Math.sin(mid) * pop;
                    RectF rf = new RectF(cx - r + ox, cy - r + oy, cx + r + ox, cy + r + oy);
                    int base = col[i % col.length];
                    boolean dim = selected >= 0 && !isSel;
                    if (pass == 0) {
                        RectF side = new RectF(rf.left, rf.top + depth, rf.right, rf.bottom + depth);
                        Paint sp = paint(darken(base, 0.62f), 0, true);
                        if (dim) sp.setAlpha(0x70);
                        c.drawArc(side, st[i], sw[i], true, sp);
                    } else {
                        Paint fp = paint(base, 0, true);
                        if (dim) fp.setAlpha(0x88);
                        c.drawArc(rf, st[i], sw[i], true, fp);
                        if (cnt > 1) {
                            Paint gp = paint(face, 2.2f * d, false);
                            gp.setStrokeJoin(Paint.Join.ROUND);
                            c.drawArc(rf, st[i], sw[i], true, gp);
                        }
                    }
                }
            }
            Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
            sheen.setShader(new android.graphics.RadialGradient(cx - r * 0.35f, cy - r * 0.4f, r * 1.1f, new int[]{0x2EFFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, r, sheen);

            String line;
            if (selected >= 0 && selected < v.length && v[selected] > 0) {
                line = labels[selected] + " \u00B7 " + fmt.format(v[selected]) + " \u00B7 " + String.format(java.util.Locale.US, "%.1f%%", 100.0 * v[selected] / ptot);
            } else line = "Tap a slice for category, amount and share";
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setTextAlign(Paint.Align.CENTER);
            tp.setColor(selected >= 0 ? textColor : dimColor);
            tp.setTextSize((selected >= 0 ? 14f : 12f) * d);
            tp.setTypeface(appTf(getContext(), selected >= 0));
            float ty = getHeight() - 26 * d;
            while (tp.measureText(line) > getWidth() - 16 * d && tp.getTextSize() > 9 * d) tp.setTextSize(tp.getTextSize() - d * 0.5f);
            c.drawText(line, getWidth() / 2f, ty, tp);
            if (hasNeg) {
                Paint np = new Paint(Paint.ANTI_ALIAS_FLAG); np.setTextAlign(Paint.Align.CENTER); np.setColor(dimColor); np.setTextSize(10 * d);
                c.drawText("Refund/negative categories are not shown as slices", getWidth() / 2f, getHeight() - 8 * d, np);
            }
        }
    }

    /** Segmented donut chart with tap-to-inspect slice readout in the center. */
    public static class Donut extends Anim {
        final long[] v;
        final int[] col;
        final String[] labels;
        final String centerTitle, centerValue;
        final int textColor, dimColor, bg;
        final Formatter fmt;
        int selected = -1;
        float selProg = 1f;

        public Donut(Context c, long[] v, int[] col, String centerValue, int textColor, int bg) {
            this(c, v, col, null, "TOTAL", centerValue, textColor, alpha(textColor, 0x99), bg, null);
        }

        public Donut(Context c, long[] v, int[] col, String[] labels, String centerTitle, String centerValue,
                     int textColor, int dimColor, int bg, Formatter fmt) {
            super(c);
            this.v = v;
            this.col = col;
            this.labels = labels;
            this.centerTitle = centerTitle;
            this.centerValue = centerValue;
            this.textColor = textColor;
            this.dimColor = dimColor;
            this.bg = bg;
            this.fmt = fmt;
        }

        @Override
        protected void onMeasure(int w, int h) {
            int s = MeasureSpec.getSize(w);
            setMeasuredDimension(s, Math.min(s, (int) (235 * getResources().getDisplayMetrics().density)));
        }

        public void selectIndex(int idx) {
            selected = (selected == idx) ? -1 : idx;
            ValueAnimator sa = ValueAnimator.ofFloat(0f, 1f);
            sa.setDuration(320);
            sa.setInterpolator(new android.view.animation.OvershootInterpolator(1.6f));
            sa.addUpdateListener(a -> { selProg = (float) a.getAnimatedValue(); invalidate(); });
            sa.start();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP && v.length > 0) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float dx = e.getX() - cx, dy = e.getY() - cy;
                float dist = (float) Math.hypot(dx, dy);
                float d = getResources().getDisplayMetrics().density;
                float size = Math.min(getWidth(), getHeight()) - 28 * d;
                float outer = size / 2f + 12 * d, inner = size / 2f - size * 0.25f - 12 * d;
                if (dist >= inner && dist <= outer) {
                    double deg = Math.toDegrees(Math.atan2(dy, dx)) + 90.0;
                    if (deg < 0) deg += 360.0;
                    long tot = 0;
                    for (long x : v) tot += x;
                    if (tot > 0) {
                        double acc = 0;
                        int hit = -1;
                        for (int i = 0; i < v.length; i++) {
                            double seg = 360.0 * v[i] / tot;
                            if (deg >= acc && deg < acc + seg) {
                                hit = i;
                                break;
                            }
                            acc += seg;
                        }
                        if (hit >= 0) {
                            selected = (selected == hit) ? -1 : hit;
                            ValueAnimator sa = ValueAnimator.ofFloat(0f, 1f);
                            sa.setDuration(320);
                            sa.setInterpolator(new android.view.animation.OvershootInterpolator(1.6f));
                            sa.addUpdateListener(a -> { selProg = (float) a.getAnimatedValue(); invalidate(); });
                            sa.start();
                            return true;
                        }
                    }
                } else if (selected != -1) {
                    selected = -1;
                    invalidate();
                    return true;
                }
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float scale = 0.86f + 0.14f * prog;
            float size = (Math.min(getWidth(), getHeight()) - 34 * d) * scale;
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float sw = size * 0.145f;
            RectF in = new RectF(cx - size / 2 + sw / 2, cy - size / 2 + sw / 2, cx + size / 2 - sw / 2, cy + size / 2 - sw / 2);
            long tot = 0;
            for (long x : v) tot += x;

            Paint track = paint(alpha(textColor, 0x16), sw, false);
            track.setStrokeCap(Paint.Cap.BUTT);
            c.drawArc(in, 0, 360, false, track);

            if (tot > 0) {
                float gap = v.length > 1 ? 6f : 0f;
                float start = -90f;
                float total = 360f * prog;
                float used = 0f;
                for (int i = 0; i < v.length; i++) {
                    float seg = 360f * v[i] / tot;
                    float draw = Math.min(seg, Math.max(0f, total - used));
                    used += seg;
                    if (draw <= 0f) break;
                    boolean isSel = (i == selected);
                    float a = Math.max(0.2f, draw - gap);
                    float midRad = (float) Math.toRadians(start + seg / 2f);
                    float pop = isSel ? 6f * d * selProg : 0f;
                    float dx = (float) Math.cos(midRad) * pop;
                    float dy = (float) Math.sin(midRad) * pop;
                    RectF arcRect = isSel ? new RectF(in.left + dx, in.top + dy, in.right + dx, in.bottom + dy) : in;
                    int baseC = col[i % col.length];
                    if (isSel) {
                        Paint glow = paint(alpha(baseC, (int) (0x38 * selProg)), sw * 1.48f, false);
                        glow.setStrokeCap(Paint.Cap.ROUND);
                        c.drawArc(arcRect, start + gap / 2f, a, false, glow);
                    }
                    Paint arc = paint(baseC, isSel ? sw * (1f + 0.18f * selProg) : sw, false);
                    arc.setStrokeCap(Paint.Cap.ROUND);
                    if (selected >= 0 && !isSel) {
                        arc.setAlpha(0x4D);
                    }
                    c.drawArc(arcRect, start + gap / 2f, a, false, arc);
                    if (isSel) {
                        float pulse = 0.5f + 0.5f * (float) Math.sin(livePhase * Math.PI * 2.0);
                        Paint aura = paint(alpha(baseC, (int) (0x24 + 0x26 * pulse)), sw * (1.55f + 0.18f * pulse), false);
                        aura.setStrokeCap(Paint.Cap.ROUND);
                        c.drawArc(arcRect, start + gap / 2f, a, false, aura);
                    }
                    start += seg;
                }
                if (prog > 0.95f) {
                    float shimStart = -90f + livePhase * 360f;
                    Paint shim = paint(alpha(0xFFFFFFFF, 0x2E), sw * 0.45f, false);
                    shim.setStrokeCap(Paint.Cap.ROUND);
                    c.drawArc(in, shimStart, 36f, false, shim);
                }
            }

            String topLbl = centerTitle;
            String mainVal = (prog < 0.99f && fmt != null && tot > 0) ? fmt.format((long) (tot * prog)) : centerValue;
            if (selected >= 0 && selected < v.length) {
                topLbl = (labels != null && selected < labels.length) ? labels[selected].toUpperCase(java.util.Locale.US) : "SELECTED";
                mainVal = fmt != null ? fmt.format(v[selected]) : compactAxis(v[selected]);
            }

            Paint tl = new Paint(Paint.ANTI_ALIAS_FLAG);
            tl.setColor(dimColor);
            tl.setTextAlign(Paint.Align.CENTER);
            tl.setTextSize(10.5f * d);
            tl.setLetterSpacing(0.10f);
            tl.setTypeface(appTf(getContext(), true));
            if (topLbl != null && !topLbl.isEmpty()) {
                c.drawText(topLbl, cx, cy - 10 * d, tl);
            }

            Paint tv = new Paint(Paint.ANTI_ALIAS_FLAG);
            tv.setColor(textColor);
            tv.setTextAlign(Paint.Align.CENTER);
            tv.setTextSize(20 * d);
            tv.setTypeface(appTf(getContext(), true));
            c.drawText(mainVal, cx, cy + 13 * d, tv);
        }
    }

    /** Grouped vertical bar chart with Y-axis labels and tap-a-bar readout. */
    public static class Bars extends Anim {
        final String[] lab;
        final long[] a, b;
        final int ca, cb, textColor;
        final Formatter fmt;
        int selected = -1;

        public Bars(Context c, String[] lab, long[] a, long[] b, int ca, int cb, int textColor) {
            this(c, lab, a, b, ca, cb, textColor, null);
        }

        public Bars(Context c, String[] lab, long[] a, long[] b, int ca, int cb, int textColor, Formatter fmt) {
            super(c);
            this.lab = lab;
            this.a = a;
            this.b = b;
            this.ca = ca;
            this.cb = cb;
            this.textColor = textColor;
            this.fmt = fmt;
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), (int) (220 * getResources().getDisplayMetrics().density));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (lab.length == 0) return true;
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float d = getResources().getDisplayMetrics().density;
                float leftPad = 6 * d, rightPad = 44 * d;
                float chartW = getWidth() - leftPad - rightPad;
                if (chartW > 0) {
                    int idx = Math.max(0, Math.min(lab.length - 1, (int) ((e.getX() - leftPad) / (chartW / lab.length))));
                    if (selected != idx) {
                        selected = idx;
                        invalidate();
                    }
                }
                return true;
            } else if (act == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float leftPad = 6 * d, rightPad = 44 * d;
            float top = 26 * d, base = H - 24 * d;
            float chartW = Math.max(1f, W - leftPad - rightPad);

            long mx = 1;
            for (int i = 0; i < a.length; i++) mx = Math.max(mx, Math.max(a[i], b[i]));

            Paint grid = paint(alpha(textColor, 0x1A), 1 * d, false);
            Paint yLbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            yLbl.setColor(alpha(textColor, 0x77));
            yLbl.setTextAlign(Paint.Align.LEFT);
            yLbl.setTextSize(9.5f * d);
            for (int g = 0; g <= 3; g++) {
                float y = base - (base - top) * g / 3f;
                c.drawLine(leftPad, y, W - rightPad, y, grid);
                c.drawText(compactAxis(mx * g / 3), W - rightPad + 6 * d, y + 3.5f * d, yLbl);
            }

            if (selected >= 0 && selected < lab.length) {
                String incS = fmt != null ? fmt.format(a[selected]) : compactAxis(a[selected]);
                String expS = fmt != null ? fmt.format(b[selected]) : compactAxis(b[selected]);
                String msg = lab[selected] + "  ·  In " + incS + "  |  Out " + expS;
                Paint tip = new Paint(Paint.ANTI_ALIAS_FLAG);
                tip.setColor(textColor);
                tip.setTextAlign(Paint.Align.CENTER);
                tip.setTextSize(11f * d);
                tip.setTypeface(appTf(getContext(), true));
                float tw = tip.measureText(msg) + 20 * d;
                RectF pill = new RectF(W / 2f - tw / 2f, 1 * d, W / 2f + tw / 2f, 21 * d);
                c.drawRoundRect(pill, 10 * d, 10 * d, paint(alpha(textColor, 0x1A), 0, true));
                c.drawText(msg, W / 2f, 14.5f * d, tip);
            } else {
                Paint hint = new Paint(Paint.ANTI_ALIAS_FLAG);
                hint.setColor(alpha(textColor, 0x66));
                hint.setTextAlign(Paint.Align.CENTER);
                hint.setTextSize(10 * d);
                c.drawText("Drag or tap across bars to scrub monthly cash flow", W / 2f, 15 * d, hint);
            }

            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setTextAlign(Paint.Align.CENTER);
            t.setTextSize(10.5f * d);
            float slot = chartW / Math.max(1, lab.length);
            float bw = Math.min(slot * 0.28f, 13 * d);
            float r = Math.min(bw / 2f, 5 * d);
            Paint pa = paint(ca, 0, true), pb = paint(cb, 0, true);
            Paint selBg = paint(alpha(textColor, 0x16), 0, true);
            int nBars = Math.max(1, lab.length);
            float stagger = Math.min(0.08f, 0.45f / nBars);

            for (int i = 0; i < lab.length; i++) {
                float x = leftPad + slot * i + slot / 2f;
                if (i == selected) {
                    c.drawRoundRect(new RectF(leftPad + slot * i + 2 * d, top - 4 * d, leftPad + slot * (i + 1) - 2 * d, base + 2 * d), 10 * d, 10 * d, selBg);
                }
                float rawP = Math.max(0f, Math.min(1f, (prog * (1f + (nBars - 1) * stagger) - i * stagger)));
                float springP = rawP <= 0f ? 0f : (rawP >= 1f ? 1f : (float) (rawP + 0.045f * Math.sin(rawP * Math.PI)));
                int al = selected >= 0 && i != selected ? 0x55 : 0xFF;
                float ha = (base - top) * a[i] / mx * springP;
                float hb = (base - top) * b[i] / mx * springP;
                float wave = 0.5f + 0.5f * (float) Math.sin((livePhase * 2.0 - i * 0.25) * Math.PI);
                if (ha > 0.5f) {
                    RectF ra = new RectF(x - bw - 1.5f * d, base - ha, x - 1.5f * d, base);
                    if (i == selected) {
                        Paint glA = paint(alpha(ca, (int) (0x24 + 0x26 * wave)), 4f * d, false);
                        c.drawRoundRect(ra, r, r, glA);
                    }
                    pa.setShader(new LinearGradient(0, base - ha, 0, base, alpha(ca, al), alpha(ca, (int) (al * (0.48f + 0.18f * wave))), Shader.TileMode.CLAMP));
                    c.drawRoundRect(ra, r, r, pa);
                }
                if (hb > 0.5f) {
                    RectF rb = new RectF(x + 1.5f * d, base - hb, x + bw + 1.5f * d, base);
                    if (i == selected) {
                        Paint glB = paint(alpha(cb, (int) (0x24 + 0x26 * wave)), 4f * d, false);
                        c.drawRoundRect(rb, r, r, glB);
                    }
                    pb.setShader(new LinearGradient(0, base - hb, 0, base, alpha(cb, al), alpha(cb, (int) (al * (0.48f + 0.18f * wave))), Shader.TileMode.CLAMP));
                    c.drawRoundRect(rb, r, r, pb);
                }
                t.setColor(i == selected ? textColor : alpha(textColor, 0x88));
                t.setTypeface(i == selected ? appTf(getContext(), true) : Typeface.DEFAULT);
                c.drawText(lab[i], x, H - 5 * d, t);
            }
        }
    }

    /** Semi-circular arc gauge for Budget Cycle Summary. */
    public static class ArcGauge extends Anim {
        final float ratio;
        final int color, trackColor, textColor, dimColor;
        final String topLabel, mainValue, subLabel;

        public ArcGauge(Context c, float ratio, int color, int trackColor, int textColor, int dimColor,
                        String topLabel, String mainValue, String subLabel) {
            super(c);
            this.ratio = Math.max(0f, Math.min(1f, ratio));
            this.color = color;
            this.trackColor = trackColor;
            this.textColor = textColor;
            this.dimColor = dimColor;
            this.topLabel = topLabel;
            this.mainValue = mainValue;
            this.subLabel = subLabel;
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), (int) (165 * getResources().getDisplayMetrics().density));
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float sw = 13 * d;
            float radius = Math.min(W * 0.36f, H - 36 * d);
            float cx = W / 2f, cy = H - 22 * d;
            RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

            Paint tr = paint(trackColor, sw, false);
            tr.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(oval, 180f, 180f, false, tr);

            if (ratio > 0f) {
                Paint fg = paint(color, sw, false);
                fg.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(oval, 180f, 180f * ratio * prog, false, fg);
            }

            Paint tl = new Paint(Paint.ANTI_ALIAS_FLAG);
            tl.setColor(dimColor);
            tl.setTextAlign(Paint.Align.CENTER);
            tl.setTextSize(10 * d);
            tl.setLetterSpacing(0.09f);
            tl.setTypeface(appTf(getContext(), true));
            c.drawText(topLabel, cx, cy - radius * 0.44f, tl);

            Paint mv = new Paint(Paint.ANTI_ALIAS_FLAG);
            mv.setColor(textColor);
            mv.setTextAlign(Paint.Align.CENTER);
            mv.setTextSize(25 * d);
            mv.setTypeface(appTf(getContext(), true));
            c.drawText(mainValue, cx, cy - radius * 0.12f, mv);

            if (subLabel != null && !subLabel.isEmpty()) {
                Paint sl = new Paint(Paint.ANTI_ALIAS_FLAG);
                sl.setColor(dimColor);
                sl.setTextAlign(Paint.Align.CENTER);
                sl.setTextSize(11 * d);
                c.drawText(subLabel, cx, cy + 12 * d, sl);
            }
        }
    }

    /** Compact circular ring progress indicator. */
    public static class RingProgress extends Anim {
        final int pct;
        final int color, trackColor, textColor;
        final String label;

        public RingProgress(Context c, int pct, int color, int trackColor, int textColor, String label) {
            super(c);
            this.pct = Math.max(0, Math.min(999, pct));
            this.color = color;
            this.trackColor = trackColor;
            this.textColor = textColor;
            this.label = label;
        }

        @Override
        protected void onMeasure(int w, int h) {
            int def = (int) (50 * getResources().getDisplayMetrics().density);
            int mw = MeasureSpec.getMode(w) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(w) : def;
            int mh = MeasureSpec.getMode(h) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(h) : def;
            int sz = Math.min(mw, mh);
            setMeasuredDimension(sz, sz);
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float cx = W * 0.5f, cy = H * 0.5f;
            float size = Math.min(W, H);
            float sw = 5f * d;
            float pad = sw * 0.5f + 2f * d;
            float ringR = size * 0.5f - pad;
            RectF oval = new RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR);

            Paint tr = paint(trackColor, sw, false);
            c.drawArc(oval, 0, 360, false, tr);

            float sweep = Math.min(1f, pct / 100f) * 360f * prog;
            if (sweep > 0.5f) {
                Paint fg = paint(color, sw, false);
                fg.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(oval, -90f, sweep, false, fg);
            }

            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(textColor);
            t.setTextAlign(Paint.Align.CENTER);
            t.setTextSize(11.5f * d);
            t.setTypeface(appTf(getContext(), true));
            Paint.FontMetrics fm = t.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) * 0.5f;
            c.drawText(label != null ? label : (pct + "%"), cx, textY, t);
        }
    }

    /** Circular budget progress ring with an inner card-tinted circle and centered icon. */
    public static class BudgetRing extends Anim {
        final int pct;
        final int ringColor, innerColor, innerStrokeColor, trackColor, iconRes;

        @Override long entranceDuration() { return 460L; }
        @Override long startDelay() { return 0L; }

        public BudgetRing(Context c, int pct, int ringColor, int innerColor, int innerStrokeColor, int trackColor, int iconRes) {
            super(c);
            this.pct = Math.max(0, Math.min(999, pct));
            this.ringColor = ringColor;
            this.innerColor = innerColor;
            this.innerStrokeColor = innerStrokeColor;
            this.trackColor = trackColor;
            this.iconRes = iconRes;
        }

        @Override
        protected void onMeasure(int w, int h) {
            int def = (int) (54 * getResources().getDisplayMetrics().density);
            int mw = MeasureSpec.getMode(w) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(w) : def;
            int mh = MeasureSpec.getMode(h) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(h) : def;
            int sz = Math.min(mw, mh);
            setMeasuredDimension(sz, sz);
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float cx = W * 0.5f, cy = H * 0.5f;
            float size = Math.min(W, H);
            if (MainActivity.RELIEF2) {
                // Soft Relief 2: the round raised face comes from the tray behind this view.
                // Draw only the progress ring and the icon here; no square plate, no tinted disk.
                float sw2 = Math.max(4f * d, size * 0.066f);
                float rr = size * 0.5f - sw2 * 0.5f - size * 0.085f;
                RectF ro = new RectF(cx - rr, cy - rr, cx + rr, cy + rr);
                c.drawArc(ro, 0, 360, false, paint(trackColor, sw2, false));
                float sweep2 = Math.min(1f, pct / 100f) * 360f * prog;
                if (sweep2 > 0.5f) {
                    Paint fg2 = paint(ringColor, sw2, false);
                    fg2.setStrokeCap(Paint.Cap.ROUND);
                    c.drawArc(ro, -90f, sweep2, false, fg2);
                }
                if (iconRes != 0) {
                    android.graphics.drawable.Drawable dr2 = getResources().getDrawable(iconRes, null);
                    if (dr2 != null) {
                        int isz2 = Math.round(rr * 1.02f);
                        int l2 = Math.round(cx - isz2 * 0.5f), t2 = Math.round(cy - isz2 * 0.5f);
                        dr2 = dr2.mutate();
                        dr2.setTint(ringColor);
                        dr2.setBounds(l2, t2, l2 + isz2, t2 + isz2);
                        dr2.draw(c);
                    }
                }
                return;
            }
            float sw = Math.max(4.5f * d, size * 0.082f);
            float pad = sw * 0.5f + 2.5f * d;
            float ringR = size * 0.5f - pad;
            RectF oval = new RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR);

            if (MainActivity.neo()) {
                // Strictly concentric outer bevel & inner rim highlight (same cx, cy so zero visual shift)
                c.drawCircle(cx, cy, ringR + sw * 0.10f, paint(MainActivity.LIGHT ? 0x2664748B : 0x6607090D, sw * 1.18f, false));
                c.drawCircle(cx, cy, ringR, paint(MainActivity.LIGHT ? 0x55FFFFFF : 0x24475569, sw * 1.04f, false));
            }
            Paint tr = paint(trackColor, sw, false);
            c.drawArc(oval, 0, 360, false, tr);

            float sweep = Math.min(1f, pct / 100f) * 360f * prog;
            if (sweep > 0.5f) {
                Paint fg = paint(ringColor, sw, false);
                fg.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(oval, -90f, sweep, false, fg);
            }

            float outerInnerR = ringR - sw * 0.5f;
            float innerR = Math.max(8f * d, outerInnerR - 3f * d);
            Paint innerP = paint(innerColor, 0, true);
            c.drawCircle(cx, cy, innerR, innerP);
            if (innerStrokeColor != 0) {
                Paint innerSt = paint(innerStrokeColor, Math.max(1f, 1.2f * d), false);
                c.drawCircle(cx, cy, innerR, innerSt);
            }

            if (iconRes != 0) {
                android.graphics.drawable.Drawable dr = getResources().getDrawable(iconRes, null);
                if (dr != null) {
                    int isz = Math.round(innerR * (MainActivity.neo() ? 1.15f : 1.35f));
                    float dx = MainActivity.neo() ? 0f : (-1.5f * isz / 48f);
                    float dy = MainActivity.neo() ? 0f : (1.25f * isz / 48f);
                    int left = Math.round(cx + dx - isz * 0.5f);
                    int top = Math.round(cy + dy - isz * 0.5f);
                    if (MainActivity.neo()) {
                        android.graphics.drawable.Drawable sh = dr.getConstantState() != null ? dr.getConstantState().newDrawable().mutate() : dr.mutate();
                        int shCol = MainActivity.LIGHT ? 0x3864748B : 0x80000000;
                        sh.setTint(shCol);
                        int off = Math.max(1, Math.round(0.9f * d));
                        sh.setBounds(left + off, top + off, left + isz + off, top + isz + off);
                        sh.draw(c);
                        dr = dr.mutate();
                        dr.setTint(ringColor);
                    }
                    dr.setBounds(left, top, left + isz, top + isz);
                    dr.draw(c);
                }
            }
        }
    }



    /** Living 3D Crystal Multi-Series Bar Chart with interactive bulging trend line, full left wall, Indian units (Cr/L/K), beveled glowing base, and fast smooth settle. */
    public static class Bar3D extends Anim {
        final String[] xLabels;
        final String[] seriesNames;
        final long[][] values; // [series][xIndex]
        final int[] seriesColors;
        final int textColor;
        final Formatter fmt;

        static final float DEFAULT_YAW = -0.58f;
        static final float DEFAULT_PITCH = 0.44f;
        static final float DEFAULT_ZOOM = 1.0f;

        static final float YAW_MIN = -1.32f;
        static final float YAW_MAX = 0.32f;
        static final float PITCH_MIN = 0.18f;
        static final float PITCH_MAX = 0.92f;

        float yaw = DEFAULT_YAW;
        float pitch = DEFAULT_PITCH;
        float zoom = DEFAULT_ZOOM;
        float downX, downY, lastX, lastY;
        float velYaw = 0f, velPitch = 0f;
        boolean dragging = false;
        boolean scrubbingLine = false;
        int scrubPointerId = -1;
        boolean orbitingWithSecondFinger = false;
        int orbitPointerId = -1;
        float activeSlowDrift = 0f;
        float targetScrubPos = -1f;
        float smoothScrubPos = -1f;
        float lineBulge = 0f;
        ValueAnimator lineReleaseAnim;

        long lastTapTs = 0L;
        int lastTapS = -1, lastTapX = -1;
        int selS = -1, selX = -1;

        float selProg = 0f;
        float rippleProg = 1f;
        float focusCleanProg = 0f;
        boolean focusClean = false;
        boolean deselecting = false;
        ValueAnimator selAnim;
        ValueAnimator rippleAnim;
        ValueAnimator focusAnim;
        float slowRotPhase = 0f;
        ValueAnimator slowRotAnim;
        ValueAnimator resetAnim;
        final Runnable autoResetTask = this::smoothReturnToOrigin;
        Runnable pendingSingleTap = null;
        final ScaleGestureDetector scaleDet;

        static class BarHit {
            int s, x;
            float cx, topY, minX, maxX, minY, maxY, depth;
        }
        final java.util.ArrayList<BarHit> hits = new java.util.ArrayList<>();
        float lastTrendLayerDepth = Float.MAX_VALUE;
        final java.util.ArrayList<float[]> lastTrendScreenPts = new java.util.ArrayList<>();

        public Bar3D(Context c, String[] xLabels, String[] seriesNames, long[][] values,
                     int[] seriesColors, int textColor, Formatter fmt) {
            super(c);
            this.xLabels = xLabels;
            this.seriesNames = seriesNames;
            this.values = values;
            this.seriesColors = seriesColors;
            this.textColor = textColor;
            this.fmt = fmt;
            scaleDet = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector det) {
                    cancelAutoReset();
                    zoom = Math.max(0.55f, Math.min(2.35f, zoom * det.getScaleFactor()));
                    invalidate();
                    return true;
                }
            });
        }

        @Override
        long entranceDuration() {
            return 1850L;
        }

        void cancelAutoReset() {
            removeCallbacks(autoResetTask);
            if (resetAnim != null) {
                resetAnim.cancel();
                resetAnim = null;
            }
        }

        void scheduleAutoReset() {
            removeCallbacks(autoResetTask);
            postDelayed(autoResetTask, 8000L);
        }

        void smoothReturnToOrigin() {
            if (dragging || scrubbingLine) return;
            final float startY = yaw, startP = pitch, startZ = zoom;
            if (Math.abs(startY - DEFAULT_YAW) < 0.01f && Math.abs(startP - DEFAULT_PITCH) < 0.01f && Math.abs(startZ - DEFAULT_ZOOM) < 0.01f) {
                return;
            }
            if (resetAnim != null) resetAnim.cancel();
            resetAnim = ValueAnimator.ofFloat(0f, 1f);
            resetAnim.setDuration(2800L);
            resetAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            resetAnim.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                yaw = startY + (DEFAULT_YAW - startY) * t;
                pitch = startP + (DEFAULT_PITCH - startP) * t;
                zoom = startZ + (DEFAULT_ZOOM - startZ) * t;
                invalidate();
            });
            resetAnim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    resetAnim = null;
                }
            });
            resetAnim.start();
        }

        void animateFocusClean(boolean clean) {
            focusClean = clean;
            if (focusAnim != null) focusAnim.cancel();
            focusAnim = ValueAnimator.ofFloat(focusCleanProg, clean ? 1f : 0f);
            focusAnim.setDuration(900L);
            focusAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            focusAnim.addUpdateListener(a -> {
                focusCleanProg = (float) a.getAnimatedValue();
                invalidate();
            });
            focusAnim.start();
        }

        void triggerRippleWave() {
            if (rippleAnim != null) rippleAnim.cancel();
            rippleProg = 0f;
            rippleAnim = ValueAnimator.ofFloat(0f, 1f);
            rippleAnim.setDuration(2000L);
            rippleAnim.setInterpolator(new DecelerateInterpolator(1.25f));
            rippleAnim.addUpdateListener(a -> {
                rippleProg = (float) a.getAnimatedValue();
                invalidate();
            });
            rippleAnim.start();
        }

        void triggerSelectionReveal() {
            deselecting = false;
            if (focusClean) animateFocusClean(false);
            triggerRippleWave();
            if (selAnim != null) selAnim.cancel();
            // Always start from 0f so switching from one floating bar to another still animates smoothly!
            selProg = 0f;
            selAnim = ValueAnimator.ofFloat(0f, 1f);
            selAnim.setDuration(2000L);
            selAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            selAnim.addUpdateListener(a -> {
                selProg = (float) a.getAnimatedValue();
                invalidate();
            });
            selAnim.start();
        }

        public void clearSelection() {
            if (selS >= 0 && !deselecting) triggerDeselectSettle();
        }

        void triggerDeselectSettle() {
            if (selS < 0) return;
            deselecting = true;
            if (focusClean) animateFocusClean(false);
            triggerRippleWave();
            if (selAnim != null) selAnim.cancel();
            final float startP = selProg;
            selAnim = ValueAnimator.ofFloat(startP, 0f);
            selAnim.setDuration(1150L); // responsive smooth settle back to floor
            selAnim.setInterpolator(new DecelerateInterpolator(1.8f));
            selAnim.addUpdateListener(a -> {
                selProg = (float) a.getAnimatedValue();
                invalidate();
            });
            selAnim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    if (deselecting) {
                        selS = -1;
                        selX = -1;
                        deselecting = false;
                        selProg = 0f;
                        invalidate();
                    }
                }
            });
            selAnim.start();
        }

        void releaseTrendLine() {
            scrubbingLine = false;
            if (lineReleaseAnim != null) lineReleaseAnim.cancel();
            final float startB = lineBulge;
            lineReleaseAnim = ValueAnimator.ofFloat(startB, 0f);
            lineReleaseAnim.setDuration(1100L);
            lineReleaseAnim.setInterpolator(new DecelerateInterpolator(2.0f));
            lineReleaseAnim.addUpdateListener(a -> {
                lineBulge = (float) a.getAnimatedValue();
                invalidate();
            });
            lineReleaseAnim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    targetScrubPos = -1f;
                    smoothScrubPos = -1f;
                    lineBulge = 0f;
                    invalidate();
                }
            });
            lineReleaseAnim.start();
        }

        void drawTrendLine3D(Canvas c, float d, int nx, int trendSeries, float[][] trendPts, float showNumbers) {
            lastTrendScreenPts.clear();
            int tCol = seriesColors[trendSeries % seriesColors.length];
            Path tPath = new Path();
            for (int ix = 0; ix < nx; ix++) {
                if (trendPts[ix] == null) continue;
                lastTrendScreenPts.add(trendPts[ix]);
                if (ix == 0) tPath.moveTo(trendPts[ix][0], trendPts[ix][1]);
                else tPath.lineTo(trendPts[ix][0], trendPts[ix][1]);
            }
            c.drawPath(tPath, paint(alpha(tCol, Math.round(0x36 * showNumbers)), 4.5f * d, false));
            c.drawPath(tPath, paint(alpha(lightenColor(tCol, 0.35f), Math.round(0xFF * showNumbers)), (1.8f + 0.9f * lineBulge) * d, false));
            for (int ix = 0; ix < nx; ix++) {
                if (trendPts[ix] == null) continue;
                c.drawCircle(trendPts[ix][0], trendPts[ix][1], 3.0f * d, paint(alpha(tCol, Math.round(0xFF * showNumbers)), 0, true));
                c.drawCircle(trendPts[ix][0], trendPts[ix][1], 1.4f * d, paint(alpha(0xFFFFFFFF, Math.round(0xFF * showNumbers)), 0, true));
            }
        }

        float findLineScrubPos(float tx, float ty, float hitThresh) {
            if (lastTrendScreenPts.size() < 2) return -1f;
            float bestDist = hitThresh;
            float bestPos = -1f;
            for (int i = 0; i < lastTrendScreenPts.size() - 1; i++) {
                float[] p0 = lastTrendScreenPts.get(i);
                float[] p1 = lastTrendScreenPts.get(i + 1);
                float vx = p1[0] - p0[0], vy = p1[1] - p0[1];
                float len2 = vx * vx + vy * vy;
                float t = len2 > 0.001f ? Math.max(0f, Math.min(1f, ((tx - p0[0]) * vx + (ty - p0[1]) * vy) / len2)) : 0f;
                float px = p0[0] + t * vx, py = p0[1] + t * vy;
                float dist = (float) Math.hypot(tx - px, ty - py);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestPos = i + t;
                }
            }
            return bestPos;
        }

        float projectScrubX(float tx) {
            if (lastTrendScreenPts.size() < 2) return 0f;
            float x0 = lastTrendScreenPts.get(0)[0];
            float xN = lastTrendScreenPts.get(lastTrendScreenPts.size() - 1)[0];
            if (Math.abs(xN - x0) < 1f) return 0f;
            float u = (tx - x0) / (xN - x0);
            return Math.max(0f, Math.min(lastTrendScreenPts.size() - 1, u * (lastTrendScreenPts.size() - 1)));
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (slowRotAnim != null) slowRotAnim.cancel();
            slowRotAnim = ValueAnimator.ofFloat(0f, 1f);
            slowRotAnim.setDuration(10500L);
            slowRotAnim.setRepeatCount(ValueAnimator.INFINITE);
            slowRotAnim.setInterpolator(new android.view.animation.LinearInterpolator());
            slowRotAnim.addUpdateListener(a -> {
                slowRotPhase = (float) a.getAnimatedValue();
                if (scrubbingLine && targetScrubPos >= 0f) {
                    if (smoothScrubPos < 0f) smoothScrubPos = targetScrubPos;
                    else smoothScrubPos += (targetScrubPos - smoothScrubPos) * 0.24f;
                    lineBulge += (1f - lineBulge) * 0.20f;
                    invalidate();
                } else if (!dragging && (Math.abs(velYaw) > 0.0004f || Math.abs(velPitch) > 0.0004f)) {
                    yaw = Math.max(YAW_MIN, Math.min(YAW_MAX, yaw + velYaw));
                    pitch = Math.max(PITCH_MIN, Math.min(PITCH_MAX, pitch + velPitch));
                    velYaw *= 0.90f;
                    velPitch *= 0.90f;
                    invalidate();
                } else if (!dragging && resetAnim == null) {
                    invalidate();
                }
            });
            slowRotAnim.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            removeCallbacks(autoResetTask);
            if (pendingSingleTap != null) { removeCallbacks(pendingSingleTap); pendingSingleTap = null; }
            if (selAnim != null) { selAnim.cancel(); selAnim = null; }
            if (rippleAnim != null) { rippleAnim.cancel(); rippleAnim = null; }
            if (focusAnim != null) { focusAnim.cancel(); focusAnim = null; }
            if (lineReleaseAnim != null) { lineReleaseAnim.cancel(); lineReleaseAnim = null; }
            if (slowRotAnim != null) { slowRotAnim.cancel(); slowRotAnim = null; }
            if (resetAnim != null) { resetAnim.cancel(); resetAnim = null; }
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), (int) (430 * getResources().getDisplayMetrics().density));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!scrubbingLine) {
                scaleDet.onTouchEvent(e);
                if (scaleDet.isInProgress()) {
                    dragging = true;
                    return true;
                }
            }
            float d = getResources().getDisplayMetrics().density;
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                cancelAutoReset();
                velYaw = 0f;
                velPitch = 0f;
                downX = lastX = e.getX();
                downY = lastY = e.getY();
                dragging = false;
                float hitSp = findLineScrubPos(downX, downY, 24f * d);
                if (hitSp >= 0f) {
                    scrubbingLine = true;
                    scrubPointerId = e.getPointerId(0);
                    targetScrubPos = hitSp;
                    if (lineReleaseAnim != null) lineReleaseAnim.cancel();
                    invalidate();
                } else {
                    scrubbingLine = false;
                }
                return true;
            } else if (act == MotionEvent.ACTION_POINTER_DOWN) {
                if (scrubbingLine && !orbitingWithSecondFinger) {
                    int downIdx = e.getActionIndex();
                    orbitPointerId = e.getPointerId(downIdx);
                    lastX = e.getX(downIdx);
                    lastY = e.getY(downIdx);
                    orbitingWithSecondFinger = true;
                    cancelAutoReset();
                    return true;
                }
            } else if (act == MotionEvent.ACTION_POINTER_UP) {
                int upIdx = e.getActionIndex();
                int upId = e.getPointerId(upIdx);
                if (upId == orbitPointerId) {
                    orbitingWithSecondFinger = false;
                    orbitPointerId = -1;
                    scheduleAutoReset();
                    return true;
                }
                if (scrubbingLine && upId == scrubPointerId) {
                    releaseTrendLine();
                    scrubPointerId = -1;
                    if (orbitingWithSecondFinger) {
                        orbitingWithSecondFinger = false;
                        orbitPointerId = -1;
                        dragging = true;
                    }
                    return true;
                }
            } else if (act == MotionEvent.ACTION_MOVE) {
                if (scrubbingLine) {
                    int pi = scrubPointerId >= 0 ? e.findPointerIndex(scrubPointerId) : 0;
                    if (pi >= 0) {
                        float px = e.getX(pi), py = e.getY(pi);
                        float sp = findLineScrubPos(px, py, Float.MAX_VALUE);
                        targetScrubPos = sp >= 0f ? sp : projectScrubX(px);
                    }
                    if (orbitingWithSecondFinger && orbitPointerId >= 0) {
                        int oi = e.findPointerIndex(orbitPointerId);
                        if (oi >= 0) {
                            float dx = e.getX(oi) - lastX;
                            float dy = e.getY(oi) - lastY;
                            float dYaw = -dx * 0.0085f;
                            float dPitch = dy * 0.0065f;
                            yaw = Math.max(YAW_MIN, Math.min(YAW_MAX, yaw + dYaw));
                            pitch = Math.max(PITCH_MIN, Math.min(PITCH_MAX, pitch + dPitch));
                            velYaw = dYaw * 0.60f;
                            velPitch = dPitch * 0.60f;
                            lastX = e.getX(oi);
                            lastY = e.getY(oi);
                        }
                    }
                    invalidate();
                    return true;
                }
                if (e.getPointerCount() > 1) return true;
                float dx = e.getX() - lastX;
                float dy = e.getY() - lastY;
                if (!dragging && Math.hypot(e.getX() - downX, e.getY() - downY) > 6f * d) {
                    dragging = true;
                }
                if (dragging) {
                    float dYaw = -dx * 0.0085f;
                    float dPitch = dy * 0.0065f;
                    yaw = Math.max(YAW_MIN, Math.min(YAW_MAX, yaw + dYaw));
                    pitch = Math.max(PITCH_MIN, Math.min(PITCH_MAX, pitch + dPitch));
                    velYaw = dYaw * 0.60f;
                    velPitch = dPitch * 0.60f;
                    lastX = e.getX();
                    lastY = e.getY();
                    invalidate();
                }
                return true;
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                if (orbitingWithSecondFinger) {
                    orbitingWithSecondFinger = false;
                    orbitPointerId = -1;
                    scheduleAutoReset();
                }
                if (scrubbingLine) {
                    releaseTrendLine();
                    scrubPointerId = -1;
                    return true;
                }
                if (dragging) {
                    scheduleAutoReset();
                } else {
                    long now = System.currentTimeMillis();
                    boolean hitBar = false;
                    float tx = e.getX(), ty = e.getY();
                    for (int i = hits.size() - 1; i >= 0; i--) {
                        BarHit bh = hits.get(i);
                        if (tx >= bh.minX - 6 * d && tx <= bh.maxX + 6 * d && ty >= bh.minY - 8 * d && ty <= bh.maxY + 6 * d) {
                            hitBar = true;
                            final int hitS = bh.s, hitX = bh.x;
                            boolean isDoubleOnSame = (now - lastTapTs < 300) && (lastTapS == hitS && lastTapX == hitX);
                            if (pendingSingleTap != null) {
                                removeCallbacks(pendingSingleTap);
                                pendingSingleTap = null;
                            }
                            if (isDoubleOnSame) {
                                if (selS != hitS || selX != hitX || deselecting) {
                                    selS = hitS; selX = hitX;
                                    triggerSelectionReveal();
                                }
                                animateFocusClean(!focusClean);
                                lastTapTs = 0L;
                            } else if (selS == hitS && selX == hitX && !deselecting) {
                                pendingSingleTap = () -> {
                                    pendingSingleTap = null;
                                    triggerDeselectSettle();
                                };
                                postDelayed(pendingSingleTap, 270L);
                                lastTapTs = now;
                                lastTapS = hitS;
                                lastTapX = hitX;
                            } else {
                                selS = hitS; selX = hitX;
                                triggerSelectionReveal();
                                lastTapTs = now;
                                lastTapS = hitS;
                                lastTapX = hitX;
                            }
                            break;
                        }
                    }
                    if (!hitBar) {
                        if (selS >= 0 && !deselecting) {
                            triggerDeselectSettle();
                        }
                        if (now - lastTapTs < 280) {
                            cancelAutoReset();
                            smoothReturnToOrigin();
                        }
                        lastTapTs = now;
                        lastTapS = -1;
                        lastTapX = -1;
                    }
                }
                dragging = false;
                return true;
            } else if (act == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                dragging = false;
                if (scrubbingLine) releaseTrendLine();
                else scheduleAutoReset();
            }
            return true;
        }

        static int shadeColor(int col, float factor) {
            int a = (col >>> 24) & 0xFF;
            int r = Math.min(255, Math.max(0, Math.round(((col >> 16) & 0xFF) * factor)));
            int g = Math.min(255, Math.max(0, Math.round(((col >> 8) & 0xFF) * factor)));
            int b = Math.min(255, Math.max(0, Math.round((col & 0xFF) * factor)));
            return (a << 24) | (r << 16) | (g << 8) | b;
        }

        static int lightenColor(int col, float amt) {
            int a = (col >>> 24) & 0xFF;
            int r = Math.min(255, Math.round(((col >> 16) & 0xFF) + (255 - ((col >> 16) & 0xFF)) * amt));
            int g = Math.min(255, Math.round(((col >> 8) & 0xFF) + (255 - ((col >> 8) & 0xFF)) * amt));
            int b = Math.min(255, Math.round((col & 0xFF) + (255 - (col & 0xFF)) * amt));
            return (a << 24) | (r << 16) | (g << 8) | b;
        }

        static int blendColor(int c1, int c2, float t) {
            int a = Math.round(((c1 >>> 24) & 0xFF) * (1 - t) + ((c2 >>> 24) & 0xFF) * t);
            int r = Math.round(((c1 >> 16) & 0xFF) * (1 - t) + ((c2 >> 16) & 0xFF) * t);
            int g = Math.round(((c1 >> 8) & 0xFF) * (1 - t) + ((c2 >> 8) & 0xFF) * t);
            int b = Math.round((c1 & 0xFF) * (1 - t) + (c2 & 0xFF) * t);
            return (a << 24) | (r << 16) | (g << 8) | b;
        }

        float[] proj(float x, float y, float z, float cx, float cy, float effYaw, float effPitch, float d) {
            float cyw = (float) Math.cos(effYaw), syw = (float) Math.sin(effYaw);
            float cph = (float) Math.cos(effPitch), sph = (float) Math.sin(effPitch);
            float x1 = x * cyw - z * syw;
            float z1 = x * syw + z * cyw;
            float y2 = y * cph - z1 * sph;
            float z2 = y * sph + z1 * cph;
            float persp = 1f / Math.max(0.65f, 1f - z2 / (520f * d));
            return new float[]{cx + x1 * persp, cy - y2 * persp, z2};
        }

        float faceLightFactor(int f, float effYaw) {
            float nx = (f == 1) ? 1f : ((f == 3) ? -1f : 0f);
            float nz = (f == 2) ? 1f : ((f == 0) ? -1f : 0f);
            float rx = nx * (float) Math.cos(effYaw) - nz * (float) Math.sin(effYaw);
            float rz = nx * (float) Math.sin(effYaw) + nz * (float) Math.cos(effYaw);
            float dot = rx * (-0.42f) + rz * 0.90f;
            return 0.60f + 0.40f * (0.5f + 0.5f * dot);
        }

        static Paint textPaint(int color, float sizePx, Paint.Align align) {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
            tp.setColor(color);
            tp.setTextSize(sizePx);
            tp.setTextAlign(align);
            return tp;
        }

        void neoChartText(Paint tp, float d) {
            if (!MainActivity.neo()) return;
            tp.setFontFeatureSettings("tnum");
            tp.setShadowLayer(0.85f * d, 0.35f * d, 0.85f * d, MainActivity.LIGHT ? 0xDCFFFFFF : 0xCC05070B);
        }

        @Override
        protected void onDraw(Canvas c) {
            if (xLabels == null || values == null || values.length == 0 || xLabels.length == 0) return;
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            c.save();
            c.clipRect(0, 0, W, H);
            int nx = xLabels.length;
            int ns = values.length;

            // Smooth entrance sweep + slow bounded idle rotation
            float enterEase = 1f - (float) Math.pow(1f - Math.min(1f, prog), 3.2);
            boolean autoSpinActive = !dragging && !scrubbingLine && resetAnim == null && Math.abs(velYaw) < 0.0015f;
            if (autoSpinActive) {
                activeSlowDrift = 0.14f * (float) Math.sin(slowRotPhase * Math.PI * 2.0);
            }
            float effYaw = Math.max(YAW_MIN - 0.25f, Math.min(YAW_MAX + 0.20f,
                    yaw - 0.34f * (1f - enterEase) + activeSlowDrift));
            float effPitch = pitch + 0.18f * (1f - enterEase);

            float rawRise = (selS >= 0) ? Math.max(0f, Math.min(1f, (selProg - 0.14f) / 0.72f)) : 0f;
            float liftProgress = (float) (0.5 - 0.5 * Math.cos(rawRise * Math.PI));
            float upperFade = Math.max(0f, Math.min(1f, 1f - liftProgress));
            float rawInfo = (selS >= 0) ? Math.max(0f, Math.min(1f, (selProg - 0.36f) / 0.64f)) : 0f;
            float infoP = (float) (0.5 - 0.5 * Math.cos(rawInfo * Math.PI));
            float showNumbers = Math.max(0f, 1f - focusCleanProg);

            int activeCol = (selS >= 0)
                    ? seriesColors[(ns == 1 && seriesColors.length > 1 ? Math.max(0, selX) : selS) % seriesColors.length]
                    : textColor;

            // Subtle hint at top (no clipped cross-series pill!)
            if (selS < 0 && lineBulge < 0.05f) {
                Paint hintP = textPaint(alpha(textColor, Math.round(0x70 * enterEase)), 9.5f * d, Paint.Align.CENTER);
                if (MainActivity.neo()) hintP.setTypeface(appTf(getContext(), false));
                neoChartText(hintP, d);
                c.drawText("Drag to tilt · Pinch to zoom · Tap bar", W / 2f - 10 * d, 16 * d, hintP);
            }

            // Live 3D XYZ orientation triad in top-right corner
            float tx0 = W - 26 * d, ty0 = 32 * d, tLen = 13 * d * enterEase;
            float[] axX = proj(tLen, 0, 0, tx0, ty0, effYaw, effPitch, d);
            float[] axY = proj(0, tLen, 0, tx0, ty0, effYaw, effPitch, d);
            float[] axZ = proj(0, 0, tLen, tx0, ty0, effYaw, effPitch, d);
            int triA = Math.round(255 * enterEase);
            c.drawLine(tx0, ty0, axX[0], axX[1], paint(alpha(0xFF38BDF8, triA), 1.4f * d, false));
            c.drawLine(tx0, ty0, axY[0], axY[1], paint(alpha(0xFF22C55E, triA), 1.4f * d, false));
            c.drawLine(tx0, ty0, axZ[0], axZ[1], paint(alpha(0xFFF43F5E, triA), 1.4f * d, false));
            Paint triP = textPaint(0xFF38BDF8, 8f * d, Paint.Align.CENTER);
            triP.setColor(alpha(0xFF38BDF8, triA)); c.drawText("X", axX[0] + (axX[0] - tx0) * 0.35f, axX[1] + 3 * d, triP);
            triP.setColor(alpha(0xFF22C55E, triA)); c.drawText("Y", axY[0], axY[1] - 3 * d, triP);
            triP.setColor(alpha(0xFFF43F5E, triA)); c.drawText("Z", axZ[0] + (axZ[0] - tx0) * 0.35f, axZ[1] + 3 * d, triP);

            long maxVal = 1;
            for (int s = 0; s < ns; s++) {
                for (int x = 0; x < nx; x++) {
                    if (x < values[s].length) maxVal = Math.max(maxVal, Math.abs(values[s][x]));
                }
            }

            float cx = W / 2f + 6f * d;
            float cy = H * 0.75f + (1f - enterEase) * 14f * d;
            float enterScale = 0.86f + 0.14f * enterEase;
            float spanX = Math.min(W * 0.43f, nx * 28f * d) * zoom * enterScale;
            float spanZ = Math.min(W * 0.28f, Math.max(1, ns) * 30f * d) * zoom * enterScale;
            float maxH = H * 0.28f * zoom * enterScale;
            float stepX = nx > 1 ? spanX / (nx - 1) : 0f;
            float stepZ = ns > 1 ? spanZ / (ns - 1) : 0f;
            float bw = Math.min(10f * d * zoom, (nx > 1 ? stepX * 0.34f : 12f * d * zoom)) * enterScale;
            float bd = Math.min(10f * d * zoom, (ns > 1 ? stepZ * 0.34f : 12f * d * zoom)) * enterScale;

            float xMin = -spanX / 2f - bw * 1.6f, xMax = spanX / 2f + bw * 1.6f;
            float zMin = -spanZ / 2f - bd * 1.6f, zMax = spanZ / 2f + bd * 1.6f;

            // Rich Beveled 3D Base Platform with Glowing Trim & Corner Anchor Pins
            float boxPVal = Math.min(1f, prog / 0.40f);
            float slabDepth = 6.5f * d * zoom;
            float[][] floor = {
                    proj(xMin, 0, zMin, cx, cy, effYaw, effPitch, d), proj(xMax, 0, zMin, cx, cy, effYaw, effPitch, d),
                    proj(xMax, 0, zMax, cx, cy, effYaw, effPitch, d), proj(xMin, 0, zMax, cx, cy, effYaw, effPitch, d)
            };
            float[][] slabBot = {
                    proj(xMin, -slabDepth, zMin, cx, cy, effYaw, effPitch, d), proj(xMax, -slabDepth, zMin, cx, cy, effYaw, effPitch, d),
                    proj(xMax, -slabDepth, zMax, cx, cy, effYaw, effPitch, d), proj(xMin, -slabDepth, zMax, cx, cy, effYaw, effPitch, d)
            };
            float slabCenterDepth = proj(0f, 0f, 0f, cx, cy, effYaw, effPitch, d)[2];
            float[] rimDepths = new float[4];
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                rimDepths[i] = (floor[i][2] + floor[j][2]) * 0.5f;
            }
            for (int pass = 0; pass < 2; pass++) {
                if (pass == 1) {
                    Path floorDeck = new Path();
                    floorDeck.moveTo(floor[0][0], floor[0][1]); floorDeck.lineTo(floor[1][0], floor[1][1]);
                    floorDeck.lineTo(floor[2][0], floor[2][1]); floorDeck.lineTo(floor[3][0], floor[3][1]);
                    floorDeck.close();
                    Paint deckP = new Paint(Paint.ANTI_ALIAS_FLAG);
                    deckP.setStyle(Paint.Style.FILL);
                    deckP.setShader(new LinearGradient(floor[0][0], floor[0][1], floor[2][0], floor[2][1],
                            alpha(platCol(0xFF131C35, 0xFF262B4D, 0xFFDDE4EC), Math.round(0xB8 * boxPVal)), alpha(platCol(0xFF0A0F20, 0xFF15182E, 0xFFD2DAE5), Math.round(0xD8 * boxPVal)), Shader.TileMode.CLAMP));
                    c.drawPath(floorDeck, deckP);
                }
                for (int i = 0; i < 4; i++) {
                    boolean isFront = rimDepths[i] > slabCenterDepth;
                    if ((pass == 0 && !isFront) || (pass == 1 && isFront)) {
                        int j = (i + 1) % 4;
                        Path rim = new Path();
                        rim.moveTo(floor[i][0], floor[i][1]); rim.lineTo(floor[j][0], floor[j][1]);
                        rim.lineTo(slabBot[j][0], slabBot[j][1]); rim.lineTo(slabBot[i][0], slabBot[i][1]);
                        rim.close();
                        int rimCol = (i % 2 == 0) ? platCol(0xFF293548, 0xFF2F3563, 0xFFC9D2DF) : platCol(0xFF1E293B, 0xFF222749, 0xFFBFC9D8);
                        c.drawPath(rim, paint(alpha(rimCol, Math.round(0xCC * boxPVal)), 0, true));
                        c.drawLine(slabBot[i][0], slabBot[i][1], slabBot[j][0], slabBot[j][1],
                                paint(alpha(platCol(0xFF38BDF8, 0xFF9675FF, 0xFF647FEA), Math.round(0x44 * boxPVal)), 1.0f * d, false));
                        c.drawLine(floor[i][0], floor[i][1], slabBot[i][0], slabBot[i][1],
                                paint(alpha(platCol(0xFF38BDF8, 0xFF9675FF, 0xFF647FEA), Math.round(0x36 * boxPVal)), 0.9f * d, false));
                    }
                }
            }

            // Glowing perimeter bevel & corner anchor pins on floor platform
            Paint floorEdgeP = paint(alpha(platCol(0xFF38BDF8, 0xFF9675FF, 0xFF647FEA), Math.round(0x44 * boxPVal)), 1.15f * d, false);
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                c.drawLine(floor[i][0], floor[i][1], floor[j][0], floor[j][1], floorEdgeP);
                c.drawCircle(floor[i][0], floor[i][1], 2.2f * d * boxPVal, paint(alpha(platCol(0xFF38BDF8, 0xFF9675FF, 0xFF647FEA), Math.round(0xAA * boxPVal)), 0, true));
            }

            // X x Z floor grid + subtle intersection node dots
            Paint gridP = paint(alpha(textColor, Math.round(0x22 * boxPVal)), 0.9f * d, false);
            for (int ix = 0; ix < nx; ix++) {
                float wx = nx > 1 ? -spanX / 2f + ix * stepX : 0f;
                float[] p1 = proj(wx, 0, zMin, cx, cy, effYaw, effPitch, d), p2 = proj(wx, 0, zMax, cx, cy, effYaw, effPitch, d);
                c.drawLine(p1[0], p1[1], p2[0], p2[1], gridP);
            }
            for (int s = 0; s < ns; s++) {
                float wz = ns > 1 ? -spanZ / 2f + s * stepZ : 0f;
                float[] p1 = proj(xMin, 0, wz, cx, cy, effYaw, effPitch, d), p2 = proj(xMax, 0, wz, cx, cy, effYaw, effPitch, d);
                c.drawLine(p1[0], p1[1], p2[0], p2[1], gridP);
            }
            for (int s = 0; s < ns; s++) {
                float wz = ns > 1 ? -spanZ / 2f + s * stepZ : 0f;
                for (int ix = 0; ix < nx; ix++) {
                    float wx = nx > 1 ? -spanX / 2f + ix * stepX : 0f;
                    float[] gp = proj(wx, 0, wz, cx, cy, effYaw, effPitch, d);
                    c.drawCircle(gp[0], gp[1], 1.2f * d, paint(alpha(platCol(0xFF38BDF8, 0xFF9675FF, 0xFF647FEA), Math.round(0x40 * boxPVal)), 0, true));
                }
            }

            // WHOLE LEFT WALL (front-left pillar, back-left pillar, top-left rail, and 3 left-wall elevation lines) stays visible!
            float[][] ceil = {
                    proj(xMin, maxH * boxPVal, zMin, cx, cy, effYaw, effPitch, d), proj(xMax, maxH * boxPVal, zMin, cx, cy, effYaw, effPitch, d),
                    proj(xMax, maxH * boxPVal, zMax, cx, cy, effYaw, effPitch, d), proj(xMin, maxH * boxPVal, zMax, cx, cy, effYaw, effPitch, d)
            };
            int leftWallCol = blendColor(textColor, lightenColor(activeCol, 0.35f), liftProgress);
            int leftWallA = Math.round((0x38 + (0xBB - 0x38) * liftProgress) * boxPVal);
            Paint leftWallP = paint(alpha(leftWallCol, leftWallA), (1.05f + 0.6f * liftProgress) * d, false);
            if (liftProgress > 0.04f) {
                Paint leftGlow = paint(alpha(activeCol, Math.round(0x33 * liftProgress * boxPVal)), 3.6f * d, false);
                c.drawLine(floor[3][0], floor[3][1], ceil[3][0], ceil[3][1], leftGlow);
                c.drawLine(floor[0][0], floor[0][1], ceil[0][0], ceil[0][1], leftGlow);
                c.drawLine(ceil[3][0], ceil[3][1], ceil[0][0], ceil[0][1], leftGlow);
            }
            c.drawLine(floor[3][0], floor[3][1], ceil[3][0], ceil[3][1], leftWallP);
            c.drawLine(floor[0][0], floor[0][1], ceil[0][0], ceil[0][1], leftWallP);
            c.drawLine(ceil[3][0], ceil[3][1], ceil[0][0], ceil[0][1], leftWallP);

            Paint leftElevP = paint(alpha(leftWallCol, Math.round((0x20 + (0x55 - 0x20) * liftProgress) * boxPVal)), 0.95f * d, false);
            for (int lv = 1; lv <= 3; lv++) {
                float yh = maxH * lv / 3f * boxPVal;
                float[] b0 = proj(xMin, yh, zMin, cx, cy, effYaw, effPitch, d);
                float[] b2 = proj(xMin, yh, zMax, cx, cy, effYaw, effPitch, d);
                c.drawLine(b2[0], b2[1], b0[0], b0[1], leftElevP);
            }
            // Extra vertical & half-step horizontal grid lines on the left wall: appear & lightly illuminate ONLY when bar is floating
            if (liftProgress > 0.02f) {
                int innerCol = lightenColor(activeCol, 0.35f);
                Paint innerV = paint(alpha(innerCol, Math.round(0x2E * liftProgress * boxPVal)), 0.85f * d, false);
                int vSteps = Math.max(4, ns + 2);
                for (int vi = 1; vi < vSteps; vi++) {
                    float wz = zMin + (zMax - zMin) * vi / (float) vSteps;
                    float[] vb = proj(xMin, 0, wz, cx, cy, effYaw, effPitch, d);
                    float[] vt = proj(xMin, maxH * boxPVal, wz, cx, cy, effYaw, effPitch, d);
                    c.drawLine(vb[0], vb[1], vt[0], vt[1], innerV);
                }
                Paint innerH = paint(alpha(innerCol, Math.round(0x22 * liftProgress * boxPVal)), 0.8f * d, false);
                for (int lv = 1; lv <= 5; lv += 2) {
                    float yh = maxH * lv / 6f * boxPVal;
                    float[] h0 = proj(xMin, yh, zMin, cx, cy, effYaw, effPitch, d);
                    float[] h2 = proj(xMin, yh, zMax, cx, cy, effYaw, effPitch, d);
                    c.drawLine(h2[0], h2[1], h0[0], h0[1], innerH);
                }
            }

            // Back/Right cage lines fade smoothly when a bar is selected
            if (upperFade > 0.02f) {
                Paint upperBoxP = paint(alpha(textColor, Math.round(0x28 * boxPVal * upperFade)), 1f * d, false);
                c.drawLine(ceil[0][0], ceil[0][1], ceil[1][0], ceil[1][1], upperBoxP);
                c.drawLine(ceil[1][0], ceil[1][1], ceil[2][0], ceil[2][1], upperBoxP);
                c.drawLine(ceil[2][0], ceil[2][1], ceil[3][0], ceil[3][1], upperBoxP);
                c.drawLine(floor[1][0], floor[1][1], ceil[1][0], ceil[1][1], upperBoxP);
                c.drawLine(floor[2][0], floor[2][1], ceil[2][0], ceil[2][1], upperBoxP);

                Paint backElevP = paint(alpha(textColor, Math.round(0x18 * boxPVal * upperFade)), 0.9f * d, false);
                for (int lv = 1; lv <= 3; lv++) {
                    float yh = maxH * lv / 3f * boxPVal;
                    float[] b0 = proj(xMin, yh, zMin, cx, cy, effYaw, effPitch, d);
                    float[] b1 = proj(xMax, yh, zMin, cx, cy, effYaw, effPitch, d);
                    c.drawLine(b0[0], b0[1], b1[0], b1[1], backElevP);
                }
            }

            // Collect & depth-sort all 3D bars (back to front)
            class BarItem {
                int s, x;
                float wx, wz, baseY, h, depth, waveGlow;
            }
            java.util.ArrayList<BarItem> list = new java.util.ArrayList<>();
            int totalBars = nx * ns;
            float stagger = Math.min(0.055f, 0.50f / Math.max(1, totalBars));
            float[][] trendPts = new float[nx][];
            int trendSeries = (selS >= 0 && selS < ns) ? selS : 0;

            float floatHover = 3.2f * d * zoom * (float) Math.sin(slowRotPhase * Math.PI * 2.0);
            for (int s = 0; s < ns; s++) {
                for (int ix = 0; ix < nx; ix++) {
                    BarItem bi = new BarItem();
                    bi.s = s; bi.x = ix;
                    bi.wx = nx > 1 ? -spanX / 2f + ix * stepX : 0f;
                    bi.wz = ns > 1 ? -spanZ / 2f + s * stepZ : 0f;
                    int orderIdx = s * nx + ix;
                    float barStage = Math.max(0f, (prog - 0.12f) / 0.88f);
                    float rawP = Math.max(0f, Math.min(1f, barStage * (1f + (totalBars - 1) * stagger) - orderIdx * stagger));
                    float springP = rawP <= 0f ? 0f : (rawP >= 1f ? 1f : (float) (1f - Math.pow(1f - rawP, 2.5)));

                    float waveBoost = 0f;
                    float waveGlow = 0f;
                    if (rippleProg > 0f && rippleProg < 1f && selS >= 0 && selX >= 0) {
                        float dist = (float) Math.hypot(ix - selX, s - selS);
                        float waveFront = rippleProg * 4.6f - dist * 0.52f;
                        if (waveFront > 0f) {
                            float damp = (float) Math.exp(-waveFront * 0.42) * (1f - rippleProg);
                            float crest = (float) Math.sin(Math.min(Math.PI * 2.6, waveFront * Math.PI));
                            waveBoost = crest * damp * 8.5f * d * zoom;
                            waveGlow = Math.max(0f, crest) * damp * 1.35f;
                        }
                    }
                    bi.waveGlow = Math.min(1f, waveGlow);

                    boolean isSel = (s == selS && ix == selX);
                    float liftTarget = 13f * d * zoom;
                    bi.baseY = isSel ? (liftTarget * liftProgress + floatHover * liftProgress) : Math.max(0f, waveBoost * 0.55f);
                    long val = ix < values[s].length ? Math.abs(values[s][ix]) : 0L;
                    float breathe = (val > 0 && prog > 0.95f) ? (0.015f * (float) Math.sin(slowRotPhase * Math.PI * 2.0 + orderIdx * 0.7)) : 0f;
                    float minBarH = val > 0 ? (8.0f * d * zoom * springP) : (2.5f * d);
                    bi.h = Math.max(minBarH, maxH * val / maxVal * springP * (1f + breathe) + Math.max(0f, waveBoost));
                    bi.depth = proj(bi.wx, bi.baseY, bi.wz, cx, cy, effYaw, effPitch, d)[2];
                    list.add(bi);
                    if (s == trendSeries) {
                        // Slight bulge on trend line right under the user's sliding finger
                        float bulgeY = 0f;
                        if (lineBulge > 0.01f && smoothScrubPos >= 0f) {
                            float dIdx = ix - smoothScrubPos;
                            bulgeY = 14f * d * zoom * lineBulge * (float) Math.exp(-(dIdx * dIdx) / 0.48);
                        }
                        trendPts[ix] = proj(bi.wx, bi.baseY + bi.h + bulgeY, bi.wz, cx, cy, effYaw, effPitch, d);
                    }
                }
            }
            java.util.Collections.sort(list, (a1, a2) -> Float.compare(a1.depth, a2.depth));

            hits.clear();
            float calloutX = 0, calloutY = 0;
            String calloutTxt = null;
            int calloutCol = textColor;
            java.util.ArrayList<float[]> colLabels = new java.util.ArrayList<>();

            float shDx = (float) Math.cos(effYaw) * 6f * d * zoom;
            float shDz = (float) Math.sin(effYaw) * 6f * d * zoom;

            boolean trendDrawn = false;
            float trendLayerDepth = Float.MAX_VALUE;
            if (nx >= 2 && prog > 0.35f && showNumbers > 0.02f) {
                float maxTrendDepth = -Float.MAX_VALUE;
                for (BarItem bi : list) {
                    if (bi.s == trendSeries && bi.depth > maxTrendDepth) {
                        maxTrendDepth = bi.depth;
                    }
                }
                if (maxTrendDepth > -Float.MAX_VALUE / 2f) {
                    trendLayerDepth = maxTrendDepth + 0.5f;
                }
            }
            lastTrendLayerDepth = trendLayerDepth;
            for (BarItem bi : list) {
                if (!trendDrawn && nx >= 2 && prog > 0.35f && showNumbers > 0.02f && bi.depth >= trendLayerDepth) {
                    drawTrendLine3D(c, d, nx, trendSeries, trendPts, showNumbers);
                    trendDrawn = true;
                }
                int baseCol = seriesColors[(ns == 1 && seriesColors.length > 1 ? bi.x : bi.s) % seriesColors.length];
                boolean isSel = (bi.s == selS && bi.x == selX);
                float pulse = isSel ? (0.5f + 0.5f * (float) Math.sin(livePhase * Math.PI * 2.0)) : 0f;
                int col = lightenColor(baseCol, (isSel ? (0.20f * liftProgress + 0.06f * pulse) : 0f) + 0.28f * bi.waveGlow);

                float shScale = isSel ? (1f + 0.18f * liftProgress) : 1f;
                float[][] floorPts = {
                        proj(bi.wx - bw * shScale + shDx, 0, bi.wz - bd * shScale + shDz, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw * shScale + shDx, 0, bi.wz - bd * shScale + shDz, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw * shScale + shDx, 0, bi.wz + bd * shScale + shDz, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx - bw * shScale + shDx, 0, bi.wz + bd * shScale + shDz, cx, cy, effYaw, effPitch, d)
                };
                Path flPath = new Path();
                flPath.moveTo(floorPts[0][0], floorPts[0][1]); flPath.lineTo(floorPts[1][0], floorPts[1][1]);
                flPath.lineTo(floorPts[2][0], floorPts[2][1]); flPath.lineTo(floorPts[3][0], floorPts[3][1]);
                flPath.close();
                c.drawPath(flPath, paint(isSel ? 0x58000000 : 0x36000000, 0, true));

                float padGlow = isSel ? Math.max(bi.waveGlow, liftProgress) : bi.waveGlow;
                if (padGlow > 0.02f) {
                    float[][] padPts = {
                            proj(bi.wx - bw, 0, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + bw, 0, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + bw, 0, bi.wz + bd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx - bw, 0, bi.wz + bd, cx, cy, effYaw, effPitch, d)
                    };
                    Path padP = new Path();
                    padP.moveTo(padPts[0][0], padPts[0][1]); padP.lineTo(padPts[1][0], padPts[1][1]);
                    padP.lineTo(padPts[2][0], padPts[2][1]); padP.lineTo(padPts[3][0], padPts[3][1]);
                    padP.close();
                    c.drawPath(padP, paint(alpha(baseCol, Math.round(0x32 * padGlow)), 0, true));
                    c.drawPath(padP, paint(alpha(baseCol, Math.round(0x99 * padGlow)), 1.3f * d, false));
                }

                float[][] bPts = {
                        proj(bi.wx - bw, bi.baseY, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw, bi.baseY, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw, bi.baseY, bi.wz + bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx - bw, bi.baseY, bi.wz + bd, cx, cy, effYaw, effPitch, d)
                };
                float[][] tPts = {
                        proj(bi.wx - bw, bi.baseY + bi.h, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw, bi.baseY + bi.h, bi.wz - bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx + bw, bi.baseY + bi.h, bi.wz + bd, cx, cy, effYaw, effPitch, d),
                        proj(bi.wx - bw, bi.baseY + bi.h, bi.wz + bd, cx, cy, effYaw, effPitch, d)
                };

                BarHit bh = new BarHit();
                bh.s = bi.s; bh.x = bi.x;
                bh.minX = Float.MAX_VALUE; bh.maxX = -Float.MAX_VALUE;
                bh.minY = Float.MAX_VALUE; bh.maxY = -Float.MAX_VALUE;
                for (int k = 0; k < 4; k++) {
                    bh.minX = Math.min(bh.minX, Math.min(bPts[k][0], tPts[k][0]));
                    bh.maxX = Math.max(bh.maxX, Math.max(bPts[k][0], tPts[k][0]));
                    bh.minY = Math.min(bh.minY, Math.min(bPts[k][1], tPts[k][1]));
                    bh.maxY = Math.max(bh.maxY, Math.max(bPts[k][1], tPts[k][1]));
                }
                float[] topCtr = proj(bi.wx, bi.baseY + bi.h, bi.wz, cx, cy, effYaw, effPitch, d);
                bh.cx = topCtr[0]; bh.topY = topCtr[1];
                bh.depth = bi.depth;
                hits.add(bh);

                if (bi.baseY > 1f * d) {
                    Path botCap = new Path();
                    botCap.moveTo(bPts[0][0], bPts[0][1]); botCap.lineTo(bPts[1][0], bPts[1][1]);
                    botCap.lineTo(bPts[2][0], bPts[2][1]); botCap.lineTo(bPts[3][0], bPts[3][1]);
                    botCap.close();
                    c.drawPath(botCap, paint(shadeColor(col, 0.34f), 0, true));
                }

                class Face { int idx, i0, i1; float z; }
                Face[] faces = new Face[4];
                for (int f = 0; f < 4; f++) {
                    faces[f] = new Face();
                    faces[f].idx = f;
                    faces[f].i0 = f; faces[f].i1 = (f + 1) % 4;
                    faces[f].z = (bPts[faces[f].i0][2] + bPts[faces[f].i1][2]) * 0.5f;
                }
                java.util.Arrays.sort(faces, (f1, f2) -> Float.compare(f1.z, f2.z));

                float auraStrength = isSel ? Math.max(bi.waveGlow * 1.15f, liftProgress) : (bi.waveGlow * 1.05f);
                if (auraStrength > 0.04f) {
                    float gw = bw * 1.16f, gd = bd * 1.16f;
                    float[][] gb = {
                            proj(bi.wx - gw, bi.baseY - 1.2f * d, bi.wz - gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + gw, bi.baseY - 1.2f * d, bi.wz - gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + gw, bi.baseY - 1.2f * d, bi.wz + gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx - gw, bi.baseY - 1.2f * d, bi.wz + gd, cx, cy, effYaw, effPitch, d)
                    };
                    float[][] gt = {
                            proj(bi.wx - gw, bi.baseY + bi.h + 1.2f * d, bi.wz - gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + gw, bi.baseY + bi.h + 1.2f * d, bi.wz - gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx + gw, bi.baseY + bi.h + 1.2f * d, bi.wz + gd, cx, cy, effYaw, effPitch, d),
                            proj(bi.wx - gw, bi.baseY + bi.h + 1.2f * d, bi.wz + gd, cx, cy, effYaw, effPitch, d)
                    };
                    int shellA = Math.min(255, Math.round((0x3E + 0x16 * pulse) * auraStrength));
                    Paint shellP = paint(alpha(lightenColor(baseCol, 0.38f), shellA), 0, true);
                    for (int fi = 2; fi < 4; fi++) {
                        Face f = faces[fi];
                        Path gp = new Path();
                        gp.moveTo(gb[f.i0][0], gb[f.i0][1]); gp.lineTo(gb[f.i1][0], gb[f.i1][1]);
                        gp.lineTo(gt[f.i1][0], gt[f.i1][1]); gp.lineTo(gt[f.i0][0], gt[f.i0][1]);
                        gp.close();
                        c.drawPath(gp, shellP);
                    }
                    Path gTop = new Path();
                    gTop.moveTo(gt[0][0], gt[0][1]); gTop.lineTo(gt[1][0], gt[1][1]);
                    gTop.lineTo(gt[2][0], gt[2][1]); gTop.lineTo(gt[3][0], gt[3][1]);
                    gTop.close();
                    c.drawPath(gTop, shellP);
                }

                for (int fi = 2; fi < 4; fi++) {
                    Face f = faces[fi];
                    Path fp = new Path();
                    fp.moveTo(bPts[f.i0][0], bPts[f.i0][1]);
                    fp.lineTo(bPts[f.i1][0], bPts[f.i1][1]);
                    fp.lineTo(tPts[f.i1][0], tPts[f.i1][1]);
                    fp.lineTo(tPts[f.i0][0], tPts[f.i0][1]);
                    fp.close();
                    float shade = faceLightFactor(f.idx, effYaw);
                    Paint pSide = new Paint(Paint.ANTI_ALIAS_FLAG);
                    pSide.setStyle(Paint.Style.FILL);
                    pSide.setShader(new LinearGradient(0, bh.minY, 0, bh.maxY,
                            shadeColor(col, shade), shadeColor(col, shade * 0.50f), Shader.TileMode.CLAMP));
                    c.drawPath(fp, pSide);
                    if (isSel && liftProgress > 0.04f) {
                        c.drawPath(fp, paint(alpha(lightenColor(baseCol, 0.55f), Math.round(0x88 * liftProgress)), 1.1f * d, false));
                    }
                }

                Path topCap = new Path();
                topCap.moveTo(tPts[0][0], tPts[0][1]);
                topCap.lineTo(tPts[1][0], tPts[1][1]);
                topCap.lineTo(tPts[2][0], tPts[2][1]);
                topCap.lineTo(tPts[3][0], tPts[3][1]);
                topCap.close();
                c.drawPath(topCap, paint(lightenColor(col, isSel ? 0.42f : 0.30f), 0, true));
                c.drawPath(topCap, paint(alpha(0xFFFFFFFF, isSel ? 0xEE : 0x3C), (isSel ? 1.6f : 0.85f) * d, false));

                if (isSel) {
                    calloutX = topCtr[0];
                    calloutY = topCtr[1];
                    long val = bi.x < values[bi.s].length ? values[bi.s][bi.x] : 0L;
                    String sLbl = (seriesNames != null && bi.s < seriesNames.length && ns > 1) ? (seriesNames[bi.s] + " · ") : "";
                    calloutTxt = xLabels[bi.x] + " " + sLbl + (fmt != null ? fmt.format(val) : compactAxis(val));
                    calloutCol = baseCol;
                } else if (selX >= 0 && bi.x == selX && infoP > 0.05f && showNumbers > 0.05f) {
                    long val = bi.x < values[bi.s].length ? values[bi.s][bi.x] : 0L;
                    colLabels.add(new float[]{topCtr[0], topCtr[1] - 6 * d, val, baseCol});
                }
            }
            if (!trendDrawn && nx >= 2 && prog > 0.35f && showNumbers > 0.02f) {
                drawTrendLine3D(c, d, nx, trendSeries, trendPts, showNumbers);
                trendDrawn = true;
            }


            // Synced axis illumination & bolding across Y, X, and Z axes
            Typeface axisTf = (liftProgress > 0.35f)
                    ? appTf(getContext(), true)
                    : (MainActivity.neo() ? appTf(getContext(), false) : Typeface.DEFAULT);

            if (showNumbers > 0.02f) {
                int yLblCol = blendColor(textColor, lightenColor(activeCol, 0.45f), liftProgress * 0.65f);
                Paint yTickP = textPaint(alpha(yLblCol, Math.round((0xBA + (0xFF - 0xBA) * liftProgress) * boxPVal * showNumbers)), 8.5f * d, Paint.Align.RIGHT);
                yTickP.setTypeface(axisTf); neoChartText( yTickP, d);
                float yPillarZ = (floor[0][0] < floor[3][0]) ? zMin : zMax;
                for (int lv = 1; lv <= 3; lv++) {
                    float yh = maxH * lv / 3f * boxPVal;
                    float[] b2 = proj(xMin, yh, yPillarZ, cx, cy, effYaw, effPitch, d);
                    String yStr = compactAxis(maxVal * lv / 3);
                    float lx = Math.max(yTickP.measureText(yStr) + 6 * d, b2[0] - 6 * d);
                    c.drawText(yStr, lx, b2[1] + 3 * d, yTickP);
                }
            }

            if (!colLabels.isEmpty() && infoP > 0.05f && showNumbers > 0.05f) {
                Paint sibP = textPaint(0xFFFFFFFF, 8.5f * d, Paint.Align.CENTER);
                sibP.setTypeface(appTf(getContext(), true));
                float aF = infoP * showNumbers;
                for (float[] cl : colLabels) {
                    String vs = compactAxis((long) cl[2]);
                    float tw = sibP.measureText(vs) + 10 * d;
                    RectF pill = new RectF(cl[0] - tw / 2f, cl[1] - 12 * d, cl[0] + tw / 2f, cl[1] + 2 * d);
                    c.drawRoundRect(pill, 5 * d, 5 * d, paint(alpha(0xFF0F172A, Math.round(0xCC * aF)), 0, true));
                    c.drawRoundRect(pill, 5 * d, 5 * d, paint(alpha((int) cl[3], Math.round(0xBB * aF)), 1f * d, false));
                    sibP.setColor(alpha(0xFFFFFFFF, Math.round(255 * aF)));
                    c.drawText(vs, cl[0], cl[1] - 2 * d, sibP);
                }
            }

            int xLblCol = blendColor(textColor, lightenColor(activeCol, 0.40f), liftProgress * 0.55f);
            Paint lblP = textPaint(alpha(xLblCol, Math.round((0xA2 + (0xFF - 0xA2) * liftProgress) * enterEase)), 9f * d, Paint.Align.CENTER);
            lblP.setTypeface(axisTf); neoChartText( lblP, d);
            for (int ix = 0; ix < nx; ix++) {
                float wx = nx > 1 ? -spanX / 2f + ix * stepX : 0f;
                float[] lp = proj(wx, 0, zMax + 14f * d, cx, cy, effYaw, effPitch, d);
                String s = xLabels[ix].length() > 6 ? xLabels[ix].substring(0, 5) + "…" : xLabels[ix];
                c.drawText(s, lp[0], lp[1] + 4f * d, lblP);
            }

            if (seriesNames != null && ns > 1) {
                float rawZFade = Math.max(0f, Math.min(1f, (effYaw + 1.08f) / 0.30f));
                float zLblFade = rawZFade * rawZFade * (3f - 2f * rawZFade);
                if (zLblFade > 0.02f) {
                    int zLblCol = blendColor(textColor, lightenColor(activeCol, 0.40f), liftProgress * 0.55f);
                    Paint zLblP = textPaint(alpha(zLblCol, Math.round((0x98 + (0xFF - 0x98) * liftProgress) * enterEase * zLblFade)), 8.5f * d, Paint.Align.LEFT);
                    zLblP.setTypeface(axisTf); neoChartText( zLblP, d);
                    for (int s = 0; s < ns; s++) {
                        float wz = ns > 1 ? -spanZ / 2f + s * stepZ : 0f;
                        float[] zp = proj(xMax + 8f * d, 0, wz, cx, cy, effYaw, effPitch, d);
                        c.drawText(seriesNames[s], Math.min(W - 52 * d, zp[0]), zp[1] + 3 * d, zLblP);
                    }
                }
            }

            if (seriesNames != null && ns > 1) {
                float legW = ns * 78f * d;
                float lx = (W - legW) / 2f + 10f * d;
                Paint lDot = new Paint(Paint.ANTI_ALIAS_FLAG);
                Paint lTxt = textPaint(alpha(textColor, Math.round(0xCC * enterEase)), 9.5f * d, Paint.Align.LEFT);
                lTxt.setTypeface(axisTf); neoChartText( lTxt, d);
                for (int s = 0; s < ns; s++) {
                    lDot.setColor(alpha(seriesColors[s % seriesColors.length], Math.round(255 * enterEase)));
                    c.drawRoundRect(new RectF(lx, H - 15 * d, lx + 9 * d, H - 6 * d), 2.5f * d, 2.5f * d, lDot);
                    c.drawText(seriesNames[s], lx + 13 * d, H - 7 * d, lTxt);
                    lx += 80f * d;
                }
            }

            // Floating white callout badge above selected 3D bar
            if (calloutTxt != null && infoP > 0.03f && showNumbers > 0.03f) {
                float cF = infoP * showNumbers;
                Paint ct = textPaint(0xFF0F172A, 10f * d, Paint.Align.CENTER);
                ct.setTypeface(appTf(getContext(), true));
                float fullTw = ct.measureText(calloutTxt) + 18f * d;
                float bx = Math.max(fullTw / 2f + 6 * d, Math.min(W - fullTw / 2f - 6 * d, calloutX));
                float targetBy = Math.max(24 * d, calloutY - 14f * d);
                float curBy = calloutY + (targetBy - calloutY) * infoP;
                float curTw = fullTw * (0.60f + 0.40f * infoP);
                float curH = 20f * d * (0.68f + 0.32f * infoP);
                float topBox = curBy - curH + 2 * d;
                RectF cardR = new RectF(bx - curTw / 2f, topBox, bx + curTw / 2f, curBy + 2 * d);

                float lxEnd = calloutX + (bx - calloutX) * infoP;
                float lyEnd = calloutY + (curBy + 2 * d - calloutY) * infoP;
                c.drawLine(calloutX, calloutY, lxEnd, lyEnd,
                        paint(alpha(0xFFFFFFFF, Math.round(0xCC * cF)), 1.4f * d, false));

                c.drawRoundRect(cardR, 8 * d, 8 * d, paint(alpha(0xFFFFFFFF, Math.round(0xF5 * cF)), 0, true));
                c.drawRoundRect(cardR, 8 * d, 8 * d, paint(alpha(calloutCol, Math.round(0xFF * cF)), 1.5f * d, false));

                float txtAlphaP = Math.max(0f, Math.min(1f, (infoP - 0.20f) / 0.80f)) * showNumbers;
                if (txtAlphaP > 0.02f) {
                    ct.setColor(alpha(0x0F172A, Math.round(255 * txtAlphaP)));
                    c.drawText(calloutTxt, bx, curBy - 4.5f * d + (1f - txtAlphaP) * 3f * d, ct);
                }
            }
            c.restore();
        }
    }

    /** Interactive morphing chart that transitions smoothly from a line chart into a full radar chart (and back on tap). */
    public static class MorphRadar extends Anim {
        final String[] lab;
        final long[] v, v2;
        final int color, color2, textColor;
        final Formatter fmt;
        int selected = -1;
        float morphProg = 0f;
        boolean toRadar = true;
        ValueAnimator morphAnim;

        public MorphRadar(Context c, String[] lab, long[] v, long[] v2, int color, int color2, int textColor, Formatter fmt) {
            super(c);
            this.lab = lab;
            this.v = v;
            this.v2 = v2;
            this.color = color;
            this.color2 = color2;
            this.textColor = textColor;
            this.fmt = fmt;
        }

        public void toggleMorph() {
            toRadar = !toRadar;
            startMorph(morphProg, toRadar ? 1f : 0f, 1100);
        }

        public boolean isRadar() {
            return toRadar;
        }

        void startMorph(float from, float to, long dur) {
            if (morphAnim != null) morphAnim.cancel();
            morphAnim = ValueAnimator.ofFloat(from, to);
            morphAnim.setDuration(dur);
            morphAnim.setInterpolator(new DecelerateInterpolator(2.2f));
            morphAnim.addUpdateListener(a -> {
                morphProg = (float) a.getAnimatedValue();
                invalidate();
            });
            morphAnim.start();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (toRadar && morphProg < 0.05f) {
                postDelayed(() -> {
                    if (isAttachedToWindow()) startMorph(0f, 1f, 1300);
                }, 750);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (morphAnim != null) { morphAnim.cancel(); morphAnim = null; }
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), (int) (255 * getResources().getDisplayMetrics().density));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (v.length == 0) return true;
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float d = getResources().getDisplayMetrics().density;
                int n = v.length;
                if (morphProg > 0.5f) {
                    float cx = getWidth() / 2f, cy = getHeight() / 2f + 8 * d;
                    double ang = Math.atan2(e.getY() - cy, e.getX() - cx) + Math.PI / 2.0;
                    if (ang < 0) ang += Math.PI * 2.0;
                    int idx = (int) Math.round(ang / (Math.PI * 2.0) * n) % n;
                    if (selected != idx) { selected = idx; invalidate(); }
                } else {
                    float leftPad = 14 * d, rightPad = 14 * d;
                    float chartW = Math.max(1f, getWidth() - leftPad - rightPad);
                    int idx = Math.max(0, Math.min(n - 1, (int) ((e.getX() - leftPad) / (chartW / n))));
                    if (selected != idx) { selected = idx; invalidate(); }
                }
                return true;
            } else if (act == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            int n = v.length;
            if (n == 0) return;
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float leftPad = 16 * d, rightPad = 16 * d;
            float top = 30 * d, bot = H - 26 * d;
            float chartW = Math.max(1f, W - leftPad - rightPad);

            long mx = 1, mn = 0;
            for (int i = 0; i < n; i++) {
                mx = Math.max(mx, v[i]);
                mn = Math.min(mn, v[i]);
                if (v2 != null && i < v2.length) {
                    mx = Math.max(mx, v2[i]);
                    mn = Math.min(mn, v2[i]);
                }
            }
            float range = Math.max(1f, mx - mn);

            // HUD readout pill at top
            if (selected >= 0 && selected < n) {
                String s1 = fmt != null ? fmt.format(v[selected]) : compactAxis(v[selected]);
                String msg = lab[selected] + " · " + s1;
                if (v2 != null && selected < v2.length) {
                    String s2 = fmt != null ? fmt.format(v2[selected]) : compactAxis(v2[selected]);
                    msg = lab[selected] + " · In " + s1 + " | Out " + s2;
                }
                Paint tip = new Paint(Paint.ANTI_ALIAS_FLAG);
                tip.setColor(textColor);
                tip.setTextAlign(Paint.Align.CENTER);
                tip.setTextSize(11f * d);
                tip.setTypeface(appTf(getContext(), true));
                float tw = tip.measureText(msg) + 20 * d;
                c.drawRoundRect(new RectF(W / 2f - tw / 2f, 2 * d, W / 2f + tw / 2f, 22 * d), 10 * d, 10 * d,
                        paint(alpha(color, 0x26), 0, true));
                c.drawText(msg, W / 2f, 15.5f * d, tip);
            } else {
                Paint hint = new Paint(Paint.ANTI_ALIAS_FLAG);
                hint.setColor(alpha(textColor, 0x66));
                hint.setTextAlign(Paint.Align.CENTER);
                hint.setTextSize(10 * d);
                c.drawText("Drag around radar or line to inspect · Tap Morph to switch", W / 2f, 15.5f * d, hint);
            }

            float cx = W / 2f, cy = (top + bot) / 2f + 4 * d;
            float maxR = Math.min(W, bot - top) * 0.37f;

            // Fade out horizontal gridlines as morphProg -> 1
            if (morphProg < 0.98f) {
                Paint hGrid = paint(alpha(textColor, (int) (0x1A * (1f - morphProg))), 1 * d, false);
                for (int g = 0; g <= 3; g++) {
                    float gy = top + (bot - top) * g / 3f;
                    c.drawLine(leftPad, gy, W - rightPad, gy, hGrid);
                }
            }

            // Fade & scale in concentric radar web rings + spokes as morphProg -> 1
            if (morphProg > 0.05f && n >= 3) {
                int webA = (int) (0x24 * morphProg);
                Paint webP = paint(alpha(textColor, webA), 1 * d, false);
                for (int ring = 1; ring <= 3; ring++) {
                    float rr = maxR * (ring / 3f) * (0.4f + 0.6f * morphProg);
                    Path wp = new Path();
                    for (int i = 0; i < n; i++) {
                        double ang = -Math.PI / 2.0 + 2.0 * Math.PI * i / n;
                        float wx = cx + (float) Math.cos(ang) * rr;
                        float wy = cy + (float) Math.sin(ang) * rr;
                        if (i == 0) wp.moveTo(wx, wy); else wp.lineTo(wx, wy);
                    }
                    wp.close();
                    c.drawPath(wp, webP);
                }
                for (int i = 0; i < n; i++) {
                    double ang = -Math.PI / 2.0 + 2.0 * Math.PI * i / n;
                    float wx = cx + (float) Math.cos(ang) * maxR * morphProg;
                    float wy = cy + (float) Math.sin(ang) * maxR * morphProg;
                    c.drawLine(cx, cy, wx, wy, webP);
                }
            }

            // Compute morphed vertex coordinates for series 1 (and optional series 2)
            float[] xs = new float[n], ys = new float[n];
            float[] xs2 = (v2 != null) ? new float[n] : null;
            float[] ys2 = (v2 != null) ? new float[n] : null;
            float slot = chartW / Math.max(1, n);

            Paint lblP = new Paint(Paint.ANTI_ALIAS_FLAG);
            lblP.setTextSize(10f * d);
            lblP.setTextAlign(Paint.Align.CENTER);

            for (int i = 0; i < n; i++) {
                float lx = leftPad + slot * i + slot / 2f;
                float norm1 = (v[i] - mn) / range;
                float ly = bot - (bot - top) * norm1 * prog;

                double ang = -Math.PI / 2.0 + 2.0 * Math.PI * i / Math.max(1, n);
                float r1 = maxR * (0.18f + 0.82f * norm1) * prog;
                float rx = cx + (float) Math.cos(ang) * r1;
                float ry = cy + (float) Math.sin(ang) * r1;

                xs[i] = lx + (rx - lx) * morphProg;
                ys[i] = ly + (ry - ly) * morphProg;

                if (v2 != null && i < v2.length) {
                    float norm2 = (v2[i] - mn) / range;
                    float ly2 = bot - (bot - top) * norm2 * prog;
                    float r2 = maxR * (0.18f + 0.82f * norm2) * prog;
                    float rx2 = cx + (float) Math.cos(ang) * r2;
                    float ry2 = cy + (float) Math.sin(ang) * r2;
                    xs2[i] = lx + (rx2 - lx) * morphProg;
                    ys2[i] = ly2 + (ry2 - ly2) * morphProg;
                }

                // Morph label position from bottom X-axis to outer radar perimeter
                float labRx = cx + (float) Math.cos(ang) * (maxR + 16 * d);
                float labRy = cy + (float) Math.sin(ang) * (maxR + 14 * d) + 3.5f * d;
                float labX = lx + (labRx - lx) * morphProg;
                float labY = (H - 5 * d) + (labRy - (H - 5 * d)) * morphProg;
                lblP.setColor(i == selected ? textColor : alpha(textColor, 0x99));
                lblP.setTypeface(i == selected ? appTf(getContext(), true) : Typeface.DEFAULT);
                String shortLbl = lab[i].length() > 8 ? lab[i].substring(0, 7) + "…" : lab[i];
                c.drawText(shortLbl, labX, labY, lblP);
            }

            // Draw series 2 first if dual-series
            if (xs2 != null) {
                drawMorphSeries(c, xs2, ys2, n, color2, d);
            }
            drawMorphSeries(c, xs, ys, n, color, d);
        }

        void drawMorphSeries(Canvas c, float[] xs, float[] ys, int n, int col, float d) {
            Path path = new Path();
            path.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) {
                path.lineTo(xs[i], ys[i]);
            }
            if (morphProg > 0.72f && n >= 3) {
                path.close();
                Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
                fillP.setStyle(Paint.Style.FILL);
                int fa = (int) (0x46 * ((morphProg - 0.72f) / 0.28f));
                fillP.setColor(alpha(col, fa));
                c.drawPath(path, fillP);
            }
            c.drawPath(path, paint(alpha(col, 0x33), 6f * d, false));
            c.drawPath(path, paint(col, 2.6f * d, false));

            Paint dot = paint(col, 0, true), core = paint(0xFFFFFFFF, 0, true);
            for (int i = 0; i < n; i++) {
                if (i == selected) {
                    float rip = livePhase;
                    c.drawCircle(xs[i], ys[i], (6f + 8f * rip) * d, paint(alpha(col, (int) (0x55 * (1f - rip))), 1.5f * d, false));
                }
                float rad = (i == selected ? 6f : 4f) * d;
                c.drawCircle(xs[i], ys[i], rad, dot);
                c.drawCircle(xs[i], ys[i], rad * 0.45f, core);
            }
        }
    }

    /** Smooth gradient line chart with tap-a-point readout. */
    public static class Line extends Anim {
        final String[] lab;
        final long[] v;
        final int color, textColor;
        final Formatter fmt;
        int selected = -1;

        public Line(Context c, String[] lab, long[] v, int color, int textColor) {
            this(c, lab, v, color, textColor, null);
        }

        public Line(Context c, String[] lab, long[] v, int color, int textColor, Formatter fmt) {
            super(c);
            this.lab = lab;
            this.v = v;
            this.color = color;
            this.textColor = textColor;
            this.fmt = fmt;
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), (int) (185 * getResources().getDisplayMetrics().density));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (v.length == 0) return true;
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float d = getResources().getDisplayMetrics().density;
                float leftPad = 6 * d, rightPad = 44 * d;
                float chartW = getWidth() - leftPad - rightPad;
                if (chartW > 0) {
                    int idx = Math.max(0, Math.min(v.length - 1, (int) ((e.getX() - leftPad) / (chartW / v.length))));
                    if (selected != idx) {
                        selected = idx;
                        invalidate();
                    }
                }
                return true;
            } else if (act == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            float W = getWidth(), H = getHeight();
            float leftPad = 6 * d, rightPad = 44 * d;
            float top = 24 * d, bot = H - 24 * d;
            float chartW = Math.max(1f, W - leftPad - rightPad);

            long mx = 1, mn = 0;
            for (long x : v) {
                mx = Math.max(mx, x);
                mn = Math.min(mn, x);
            }
            float range = Math.max(1f, mx - mn);
            float zero = top + (bot - top) * mx / range;
            c.drawLine(leftPad, zero, W - rightPad, zero, paint(alpha(textColor, 0x26), 1 * d, false));

            if (selected >= 0 && selected < v.length) {
                String valS = fmt != null ? fmt.format(v[selected]) : compactAxis(v[selected]);
                String msg = lab[selected] + "  ·  " + valS;
                Paint tip = new Paint(Paint.ANTI_ALIAS_FLAG);
                tip.setColor(textColor);
                tip.setTextAlign(Paint.Align.CENTER);
                tip.setTextSize(11f * d);
                tip.setTypeface(appTf(getContext(), true));
                float tw = tip.measureText(msg) + 20 * d;
                RectF pill = new RectF(W / 2f - tw / 2f, 0.5f * d, W / 2f + tw / 2f, 20 * d);
                c.drawRoundRect(pill, 10 * d, 10 * d, paint(alpha(color, 0x26), 0, true));
                c.drawText(msg, W / 2f, 14 * d, tip);
            } else {
                Paint hint = new Paint(Paint.ANTI_ALIAS_FLAG);
                hint.setColor(alpha(textColor, 0x66));
                hint.setTextAlign(Paint.Align.CENTER);
                hint.setTextSize(10 * d);
                c.drawText("Drag or tap along curve to inspect savings", W / 2f, 14 * d, hint);
            }

            Paint yLbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            yLbl.setColor(alpha(textColor, 0x77));
            yLbl.setTextAlign(Paint.Align.LEFT);
            yLbl.setTextSize(9.5f * d);
            c.drawText(compactAxis(mx), W - rightPad + 6 * d, top + 4 * d, yLbl);
            c.drawText("0", W - rightPad + 6 * d, zero + 4 * d, yLbl);

            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(alpha(textColor, 0x88));
            t.setTextAlign(Paint.Align.CENTER);
            t.setTextSize(10.5f * d);
            int n = v.length;
            float slot = chartW / Math.max(1, n);
            float[] xs = new float[n], ys = new float[n];
            for (int i = 0; i < n; i++) {
                xs[i] = leftPad + slot * i + slot / 2f;
                ys[i] = top + (bot - top) * (mx - v[i]) / range;
                c.drawText(lab[i], xs[i], H - 5 * d, t);
            }
            Path p = new Path();
            p.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) {
                float mxm = (xs[i - 1] + xs[i]) / 2f;
                p.cubicTo(mxm, ys[i - 1], mxm, ys[i], xs[i], ys[i]);
            }
            Path fill = new Path(p);
            fill.lineTo(xs[n - 1], zero);
            fill.lineTo(xs[0], zero);
            fill.close();
            Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
            fp.setStyle(Paint.Style.FILL);
            fp.setShader(new LinearGradient(0, top, 0, bot, alpha(color, (int) (0x55 * prog)), alpha(color, 0x00), Shader.TileMode.CLAMP));
            c.drawPath(fill, fp);

            android.graphics.PathMeasure pm = new android.graphics.PathMeasure(p, false);
            float pLen = pm.getLength();
            Path drawn = new Path();
            pm.getSegment(0f, pLen * prog, drawn, true);
            c.drawPath(drawn, paint(alpha(color, 0x33), 6.5f * d, false));
            c.drawPath(drawn, paint(color, 2.8f * d, false));

            if (pLen > 0f) {
                float orbT = (prog < 0.99f) ? prog : livePhase;
                float[] pos = new float[2];
                pm.getPosTan(pLen * orbT, pos, null);
                c.drawCircle(pos[0], pos[1], 9f * d, paint(alpha(color, 0x38), 0, true));
                c.drawCircle(pos[0], pos[1], 4.5f * d, paint(color, 0, true));
                c.drawCircle(pos[0], pos[1], 2.2f * d, paint(0xFFFFFFFF, 0, true));
            }

            Paint ring = paint(color, 0, true), core = paint(0xFFFFFFFF, 0, true);
            for (int i = 0; i < n; i++) {
                float thr = n > 1 ? (float) i / (n - 1) : 0f;
                float np = Math.max(0f, Math.min(1f, (prog - thr * 0.85f) / 0.15f));
                if (np <= 0.02f) continue;
                float pop = np < 1f ? (float) (np + 0.25f * Math.sin(np * Math.PI)) : 1f;
                float rad = ((i == selected) ? 6.5f * d : 4.5f * d) * pop;
                if (i == selected) {
                    float rip = livePhase;
                    c.drawCircle(xs[i], ys[i], (7f + 9f * rip) * d, paint(alpha(color, (int) (0x55 * (1f - rip))), 1.5f * d, false));
                    c.drawCircle(xs[i], ys[i], 10.5f * d, paint(alpha(color, 0x33), 0, true));
                }
                c.drawCircle(xs[i], ys[i], rad, ring);
                c.drawCircle(xs[i], ys[i], rad * 0.45f, core);
            }
        }
    }
}
