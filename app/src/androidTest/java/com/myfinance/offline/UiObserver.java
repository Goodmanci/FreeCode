package com.myfinance.offline;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Matcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Read-only UI observation helpers for ScreenshotTest. Nothing in here changes app state.
 *
 * Two kinds of snapshot text are produced:
 *  - pageAudit(Activity): reads the Activity's live view tree. Lists visible texts with dp
 *    position, text size (sp) and colour; clickable targets with dp size; tap rows (same
 *    vertical centre) with gaps and height differences; warnings for clipped nodes,
 *    overlapping touch targets, off-centre full-width items, truncated (ellipsized) text and
 *    text smaller than 10sp; the ScrollView offset and range.
 *  - dialogAudit(): AlertDialogs live in their own window, so this reads the active
 *    accessibility window instead and reports the same kind of layout facts for the dialog.
 */
final class UiObserver {

    static final String APP_PKG = "com.myfinance.offline";
    private static final float MIN_TAP_DP = 48f;
    private static final int MAX_TEXTS = 60;
    private static final int MAX_TAPS = 40;
    private static final int MAX_LIST = 10;

    private UiObserver() {
    }

    // ================================================================ page (Activity window)

    static String pageAudit(final Activity a) {
        if (a == null) return "  (activity reference missing - no page audit)\n";
        final String[] out = new String[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> out[0] = pageAuditOnMain(a));
        return out[0];
    }

    /** Called on the main thread. */
    static ScrollView firstScrollView(Activity a) {
        return a == null ? null : firstScrollViewOnMain(a.getWindow().getDecorView());
    }

    /** True when a shown, non-editable TextView on the page has exactly this text (or contains it). Main-thread safe. */
    static boolean pageHasText(final Activity a, final String query, final boolean contains) {
        if (a == null || query == null) return false;
        final boolean[] hit = new boolean[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            List<View> all = new ArrayList<View>();
            collectViews(a.getWindow().getDecorView(), all, 0);
            for (View v : all) {
                if (!(v instanceof TextView) || v instanceof EditText || !v.isShown() || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
                Rect vis = new Rect();
                if (!v.getGlobalVisibleRect(vis) || vis.isEmpty()) continue;
                CharSequence cs = ((TextView) v).getText();
                if (cs == null) continue;
                String s = cs.toString();
                if (contains ? s.contains(query) : s.equals(query)) {
                    hit[0] = true;
                    break;
                }
            }
        });
        return hit[0];
    }

    private static String pageAuditOnMain(Activity a) {
        DisplayMetrics dm = a.getResources().getDisplayMetrics();
        int sw = dm.widthPixels, sh = dm.heightPixels;
        float d = dm.density <= 0 ? 1f : dm.density;
        float sd = dm.scaledDensity <= 0 ? d : dm.scaledDensity;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US,
                "  screen %dx%d px | density %.2f | logical %.0fx%.0f dp | fontScale %.2f%n",
                sw, sh, d, sw / d, sh / d, sd / d));

        List<View> all = new ArrayList<View>();
        collectViews(a.getWindow().getDecorView(), all, 0);

        List<View> texts = new ArrayList<View>();
        List<View> clicks = new ArrayList<View>();
        List<String> clipped = new ArrayList<String>();
        List<String> tiny = new ArrayList<String>();
        List<String> overlaps = new ArrayList<String>();
        List<String> offCentre = new ArrayList<String>();
        List<String> truncated = new ArrayList<String>();
        List<String> smallText = new ArrayList<String>();
        int shown = 0;

        for (View v : all) {
            if (!v.isShown() || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            Rect vis = new Rect();
            if (!v.getGlobalVisibleRect(vis) || vis.isEmpty()) continue; // scrolled/clipped away
            shown++;
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            int l = loc[0], t = loc[1], r = l + v.getWidth(), b = t + v.getHeight();

            if (r > sw + 2 || l < -2) {
                clipped.add("" + labelOf(v) + " x=" + Math.round(l / d) + ".." + Math.round(r / d) + "dp (screen 0.." + Math.round(sw / d) + "dp)");
            }
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                CharSequence cs = tv.getText();
                if (cs != null && cs.length() > 0) {
                    texts.add(v);
                    float sp = tv.getTextSize() / sd;
                    if (sp < 10f - 0.05f) {
                        smallText.add(shorten(cs.toString(), 28) + " is " + String.format(Locale.US, "%.1f", sp) + "sp at y=" + Math.round(t / d) + "dp");
                    }
                    android.text.Layout lay = tv.getLayout();
                    int line = tv.getLineCount() - 1;
                    if (lay != null && line >= 0 && lay.getEllipsisCount(line) > 0) {
                        truncated.add(shorten(cs.toString(), 34) + " at y=" + Math.round(t / d) + "dp");
                    }
                }
            }
            if (v.isClickable()) {
                clicks.add(v);
                int wDp = Math.round(v.getWidth() / d), hDp = Math.round(v.getHeight() / d);
                if (wDp < MIN_TAP_DP - 0.5f || hDp < MIN_TAP_DP - 0.5f) {
                    tiny.add("" + labelOf(v) + " " + wDp + "x" + hDp + "dp at y=" + Math.round(t / d) + "dp");
                }
                if (v.getWidth() >= sw * 0.85f && l >= -2 && r <= sw + 2) {
                    int mL = l, mR = sw - r;
                    if (Math.abs(mL - mR) > 6) {
                        offCentre.add("" + labelOf(v) + " left margin=" + Math.round(mL / d) + "dp right margin=" + Math.round(mR / d) + "dp delta=" + Math.abs(mL - mR) + "px");
                    }
                }
            }
        }

        // clickables that contain another clickable (rows/cards) are skipped in the lists below
        List<View> leaf = new ArrayList<View>();
        for (View v : clicks) {
            boolean hasClickChild = false;
            for (View w : clicks) {
                if (w != v && contains(v, w)) {
                    hasClickChild = true;
                    break;
                }
            }
            if (!hasClickChild) leaf.add(v);
        }

        // overlapping touch targets that are not parent/child (or identical bounds)
        for (int i = 0; i < clicks.size(); i++) {
            View va = clicks.get(i);
            int[] la = new int[2];
            va.getLocationOnScreen(la);
            int al = la[0], at = la[1], ar = al + va.getWidth(), ab = at + va.getHeight();
            for (int j = i + 1; j < clicks.size(); j++) {
                View vb = clicks.get(j);
                if (contains(va, vb) || contains(vb, va)) continue;
                int[] lb = new int[2];
                vb.getLocationOnScreen(lb);
                int bl = lb[0], bt = lb[1], br = bl + vb.getWidth(), bb = bt + vb.getHeight();
                if (al == bl && at == bt && ar == br && ab == bb) continue;
                int ix = Math.min(ar, br) - Math.max(al, bl);
                int iy = Math.min(ab, bb) - Math.max(at, bt);
                if (ix <= 0 || iy <= 0) continue;
                long inter = (long) ix * iy;
                long amin = Math.min((long) (ar - al) * (ab - at), (long) (br - bl) * (bb - bt));
                if (amin > 0 && inter * 100 / amin >= 30) {
                    overlaps.add(labelOf(va) + " vs " + labelOf(vb) + " share " + (inter * 100 / amin) + "% of the smaller target");
                }
            }
        }

        sb.append("  views: total=").append(all.size()).append(" visible=").append(shown)
                .append(" text=").append(texts.size()).append(" clickable=").append(clicks.size()).append('\n');
        ScrollView sv = firstScrollViewOnMain(a.getWindow().getDecorView());
        if (sv != null) {
            int content = sv.getChildCount() == 0 ? 0 : sv.getChildAt(0).getHeight();
            int max = Math.max(0, content - sv.getHeight());
            sb.append("  scroll: ScrollView at top=").append(Math.round(topOf(sv, d))).append("dp, offset y=").append(sv.getScrollY())
                    .append("px, range 0..").append(max).append("px (content ").append(Math.round(content / d))
                    .append("dp, viewport ").append(Math.round(sv.getHeight() / d)).append("dp)\n");
        } else {
            sb.append("  scroll: no visible ScrollView\n");
        }

        appendList(sb, "warnings", collectWarnings(overlaps, offCentre, clipped));
        appendList(sb, "text truncated with ellipsis", truncated);
        appendList(sb, "texts smaller than 10sp", smallText);
        appendList(sb, "touch targets below 48dp", tiny);

        // rows of sibling tap targets: same vertical centre, gaps and height differences
        Collections.sort(leaf, (x, y) -> Integer.compare(centerY(x), centerY(y)));
        List<String> rows = new ArrayList<String>();
        boolean[] used = new boolean[leaf.size()];
        for (int i = 0; i < leaf.size(); i++) {
            if (used[i]) continue;
            View a0 = leaf.get(i);
            int cy = centerY(a0);
            List<View> row = new ArrayList<View>();
            row.add(a0);
            used[i] = true;
            for (int j = i + 1; j < leaf.size(); j++) {
                if (used[j]) continue;
                View b0 = leaf.get(j);
                if (Math.abs(centerY(b0) - cy) > 4) continue;
                // same row only if b0's horizontal span overlaps none of the members already in the row
                int bl = leftOf(b0), br = bl + b0.getWidth();
                boolean clash = false;
                for (View m : row) {
                    int ml = leftOf(m), mr = ml + m.getWidth();
                    if (!(br <= ml + 2 || bl >= mr - 2)) {
                        clash = true;
                        break;
                    }
                }
                if (!clash) {
                    row.add(b0);
                    used[j] = true;
                }
            }
            if (row.size() < 2 || row.size() > 6) continue;
            Collections.sort(row, (x, y) -> Integer.compare(leftOf(x), leftOf(y)));
            int minH = Integer.MAX_VALUE, maxH = 0, prevR = Integer.MIN_VALUE;
            StringBuilder rs = new StringBuilder();
            int minL = Integer.MAX_VALUE, maxR = Integer.MIN_VALUE;
            for (View v : row) {
                int vw = v.getWidth(), vh = v.getHeight();
                minH = Math.min(minH, vh);
                maxH = Math.max(maxH, vh);
                if (rs.length() > 0) rs.append(" | ");
                rs.append(labelOf(v)).append(' ').append(Math.round(vw / d)).append('x').append(Math.round(vh / d)).append("dp");
                int lx = leftOf(v);
                if (prevR != Integer.MIN_VALUE) rs.append(" gap ").append(Math.round((lx - prevR) / d)).append("dp");
                prevR = lx + vw;
                minL = Math.min(minL, lx);
                maxR = Math.max(maxR, lx + vw);
            }
            rows.add("y=" + Math.round(centerY(a0) / d) + "dp: " + rs + " | height delta " + (maxH - minH) + "px | span x="
                    + Math.round(minL / d) + ".." + Math.round(maxR / d) + "dp");
        }
        appendList(sb, "tap rows (same vertical centre, +/-4px)", rows);

        // visible texts (top -> bottom)
        Collections.sort(texts, (x, y) -> {
            int c = Integer.compare(topOf(x, d), topOf(y, d));
            return c != 0 ? c : Integer.compare(leftOf(x), leftOf(y));
        });
        sb.append("  visible texts (").append(texts.size()).append(", top to bottom):\n");
        int n = 0;
        for (View v : texts) {
            if (n >= MAX_TEXTS) {
                sb.append("    ... +").append(texts.size() - MAX_TEXTS).append(" more\n");
                break;
            }
            n++;
            TextView tv = (TextView) v;
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            sb.append(String.format(Locale.US, "    y=%4ddp x=%4d..%4ddp %5.1fsp #%06X %s%s%n",
                    Math.round(loc[1] / d), Math.round(loc[0] / d), Math.round((loc[0] + v.getWidth()) / d),
                    tv.getTextSize() / sd, 0xFFFFFF & tv.getCurrentTextColor(), shorten(tv.getText().toString(), 46),
                    v.isClickable() ? " [tappable]" : ""));
        }

        // leaf tap targets (top -> bottom)
        Collections.sort(leaf, (x, y) -> {
            int c = Integer.compare(topOf(x, d), topOf(y, d));
            return c != 0 ? c : Integer.compare(leftOf(x), leftOf(y));
        });
        sb.append("  tap targets (").append(leaf.size()).append(", top to bottom):\n");
        n = 0;
        for (View v : leaf) {
            if (n >= MAX_TAPS) {
                sb.append("    ... +").append(leaf.size() - MAX_TAPS).append(" more\n");
                break;
            }
            n++;
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            sb.append(String.format(Locale.US, "    y=%4ddp x=%4d..%4ddp %3dx%-3ddp %-12s %s%n",
                    Math.round(loc[1] / d), Math.round(loc[0] / d), Math.round((loc[0] + v.getWidth()) / d),
                    Math.round(v.getWidth() / d), Math.round(v.getHeight() / d),
                    v.getClass().getSimpleName(), labelOf(v)));
        }
        return sb.toString();
    }

    private static List<String> collectWarnings(List<String> overlaps, List<String> offCentre, List<String> clipped) {
        List<String> w = new ArrayList<String>();
        for (String s : overlaps) w.add("OVERLAP " + s);
        for (String s : offCentre) w.add("OFF-CENTRE " + s);
        for (String s : clipped) w.add("CLIPPED " + s);
        return w;
    }

    // ================================================================ dialog (accessibility window)

    static final class Node {
        String text, desc, cls, pkg;
        int l, t, r, b;
        boolean clickable, editable, inHScroll;
    }

    /** True when the active (topmost) window contains this exact text (or a text containing it). */
    static boolean activeWindowHasText(String query, boolean contains) {
        if (query == null) return false;
        AccessibilityNodeInfo root;
        try {
            root = InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow();
        } catch (Throwable t) {
            return false;
        }
        if (root == null) return false;
        List<Node> ns = new ArrayList<Node>();
        try {
            collectNodes(root, 0, false, ns);
        } catch (Throwable t) {
            return false;
        }
        for (Node n : ns) {
            if (n.text == null) continue;
            if (contains ? n.text.contains(query) : n.text.equals(query)) return true;
        }
        return false;
    }

    static String dialogAudit() {
        AccessibilityNodeInfo root;
        try {
            root = InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow();
        } catch (Throwable t) {
            return "  (accessibility root unavailable: " + t + ")\n";
        }
        if (root == null) return "  (no active accessibility window)\n";
        List<Node> ns = new ArrayList<Node>();
        try {
            collectNodes(root, 0, false, ns);
        } catch (Throwable t) {
            return "  (accessibility tree unavailable: " + t + ")\n";
        }
        Rect rb = new Rect();
        root.getBoundsInScreen(rb);
        DisplayMetrics dm = InstrumentationRegistry.getInstrumentation().getTargetContext().getResources().getDisplayMetrics();
        float d = dm.density <= 0 ? 1f : dm.density;
        int sw = dm.widthPixels;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "  dialog window: x=%d..%d y=%d..%d (%dx%d px = %.0fx%.0f dp) on a %dx%d px screen%n",
                rb.left, rb.right, rb.top, rb.bottom, rb.width(), rb.height(), rb.width() / d, rb.height() / d, sw, dm.heightPixels));
        int mL = rb.left, mR = sw - rb.right;
        sb.append("  dialog centring: left margin=").append(Math.round(mL / d)).append("dp right margin=").append(Math.round(mR / d))
                .append("dp delta=").append(Math.abs(mL - mR)).append("px\n");

        List<Node> app = new ArrayList<Node>();
        for (Node n : ns) if (APP_PKG.equals(n.pkg)) app.add(n);

        List<Node> texts = new ArrayList<Node>();
        List<Node> taps = new ArrayList<Node>();
        List<Node> fields = new ArrayList<Node>();
        List<String> clipped = new ArrayList<String>(), tiny = new ArrayList<String>(), overlaps = new ArrayList<String>(), offCentre = new ArrayList<String>();
        for (Node n : app) {
            if (n.text != null && n.text.length() > 0) texts.add(n);
            if (n.editable) fields.add(n);
            if (n.clickable) taps.add(n);
            if (!n.inHScroll && rb.width() > 0 && (n.l < rb.left - 2 || n.r > rb.right + 2)) {
                clipped.add(nlabel(n) + " x=" + Math.round((n.l - rb.left) / d) + ".." + Math.round((n.r - rb.left) / d) + "dp (window 0.." + Math.round(rb.width() / d) + "dp)");
            }
            if (n.clickable) {
                int wDp = Math.round((n.r - n.l) / d), hDp = Math.round((n.b - n.t) / d);
                if (wDp < MIN_TAP_DP - 0.5f || hDp < MIN_TAP_DP - 0.5f) {
                    tiny.add(nlabel(n) + " " + wDp + "x" + hDp + "dp at y=" + Math.round((n.t - rb.top) / d) + "dp");
                }
                if (rb.width() > 0 && (n.r - n.l) >= rb.width() * 0.85f) {
                    int lm = n.l - rb.left, rm = rb.right - n.r;
                    if (Math.abs(lm - rm) > 6) {
                        offCentre.add(nlabel(n) + " left margin=" + Math.round(lm / d) + "dp right margin=" + Math.round(rm / d) + "dp delta=" + Math.abs(lm - rm) + "px");
                    }
                }
            }
        }

        // leaf taps = clickable nodes with no clickable node inside them
        List<Node> leaf = new ArrayList<Node>();
        for (Node a : taps) {
            boolean hasChild = false;
            for (Node b : taps) {
                if (b == a) continue;
                if (a.l <= b.l && a.t <= b.t && a.r >= b.r && a.b >= b.b && !(a.l == b.l && a.t == b.t && a.r == b.r && a.b == b.b)) {
                    hasChild = true;
                    break;
                }
            }
            if (!hasChild) leaf.add(a);
        }
        for (int i = 0; i < leaf.size(); i++) {
            Node a = leaf.get(i);
            for (int j = i + 1; j < leaf.size(); j++) {
                Node b = leaf.get(j);
                int ix = Math.min(a.r, b.r) - Math.max(a.l, b.l);
                int iy = Math.min(a.b, b.b) - Math.max(a.t, b.t);
                if (ix <= 0 || iy <= 0) continue;
                long inter = (long) ix * iy;
                long amin = Math.min((long) (a.r - a.l) * (a.b - a.t), (long) (b.r - b.l) * (b.b - b.t));
                if (amin > 0 && inter * 100 / amin >= 30) overlaps.add(nlabel(a) + " vs " + nlabel(b) + " share " + (inter * 100 / amin) + "% of the smaller target");
            }
        }

        sb.append("  nodes: total=").append(ns.size()).append(" app=").append(app.size()).append(" text=").append(texts.size())
                .append(" clickable=").append(taps.size()).append(" editable=").append(fields.size()).append('\n');

        List<String> warnings = new ArrayList<String>();
        for (String s : overlaps) warnings.add("OVERLAP " + s);
        for (String s : offCentre) warnings.add("OFF-CENTRE " + s);
        for (String s : clipped) warnings.add("CLIPPED " + s);
        if (fields.size() > 1) {
            int minL = Integer.MAX_VALUE, maxL = Integer.MIN_VALUE;
            for (Node f : fields) {
                minL = Math.min(minL, f.l);
                maxL = Math.max(maxL, f.l);
            }
            if (maxL - minL > 4) warnings.add("FIELD-EDGES editable fields start at x=" + Math.round(minL / d) + "dp and x=" + Math.round(maxL / d) + "dp (delta " + (maxL - minL) + "px)");
        }
        appendList(sb, "warnings", warnings);
        appendList(sb, "touch targets below 48dp", tiny);

        // rows of taps in the dialog: same vertical centre, gaps and height differences
        Collections.sort(leaf, (x, y) -> Integer.compare((x.t + x.b) / 2, (y.t + y.b) / 2));
        List<String> rows = new ArrayList<String>();
        boolean[] used = new boolean[leaf.size()];
        for (int i = 0; i < leaf.size(); i++) {
            if (used[i]) continue;
            Node a0 = leaf.get(i);
            int cy = (a0.t + a0.b) / 2;
            List<Node> row = new ArrayList<Node>();
            row.add(a0);
            used[i] = true;
            for (int j = i + 1; j < leaf.size(); j++) {
                if (used[j]) continue;
                Node b0 = leaf.get(j);
                if (Math.abs((b0.t + b0.b) / 2 - cy) > 4) continue;
                // same row only if b0's horizontal span overlaps none of the members already in the row
                boolean clash = false;
                for (Node m : row) {
                    if (!(b0.r <= m.l + 2 || b0.l >= m.r - 2)) {
                        clash = true;
                        break;
                    }
                }
                if (!clash) {
                    row.add(b0);
                    used[j] = true;
                }
            }
            if (row.size() < 2 || row.size() > 6) continue;
            Collections.sort(row, (x, y) -> Integer.compare(x.l, y.l));
            int minH = Integer.MAX_VALUE, maxH = 0, prevR = Integer.MIN_VALUE;
            StringBuilder rs = new StringBuilder();
            for (Node v : row) {
                int vw = v.r - v.l, vh = v.b - v.t;
                minH = Math.min(minH, vh);
                maxH = Math.max(maxH, vh);
                if (rs.length() > 0) rs.append(" | ");
                rs.append(nlabel(v)).append(' ').append(Math.round(vw / d)).append('x').append(Math.round(vh / d)).append("dp");
                if (prevR != Integer.MIN_VALUE) rs.append(" gap ").append(Math.round((v.l - prevR) / d)).append("dp");
                prevR = v.r;
            }
            rows.add("y=" + Math.round((cy - rb.top) / d) + "dp: " + rs + " | height delta " + (maxH - minH) + "px");
        }
        appendList(sb, "tap rows (same vertical centre, +/-4px)", rows);

        if (!fields.isEmpty()) {
            Collections.sort(fields, (x, y) -> Integer.compare(x.t, y.t));
            sb.append("  editable fields (").append(fields.size()).append("):\n");
            for (Node f : fields) {
                sb.append(String.format(Locale.US, "    y=%4ddp x=%4d..%4ddp %3.0fx%-3.0fdp %s%n",
                        Math.round((f.t - rb.top) / d), Math.round((f.l - rb.left) / d), Math.round((f.r - rb.left) / d),
                        (f.r - f.l) / d, (f.b - f.t) / d, nlabel(f)));
            }
        }

        Collections.sort(texts, (x, y) -> {
            int c = Integer.compare(x.t, y.t);
            return c != 0 ? c : Integer.compare(x.l, y.l);
        });
        sb.append("  texts in dialog (").append(texts.size()).append(", top to bottom):\n");
        int n = 0;
        for (Node v : texts) {
            if (n >= MAX_TEXTS) {
                sb.append("    ... +").append(texts.size() - MAX_TEXTS).append(" more\n");
                break;
            }
            n++;
            sb.append(String.format(Locale.US, "    y=%4ddp x=%4d..%4ddp %-14s %s%n",
                    Math.round((v.t - rb.top) / d), Math.round((v.l - rb.left) / d), Math.round((v.r - rb.left) / d),
                    shortCls(v.cls), shorten(v.text, 46)));
        }

        Collections.sort(leaf, (x, y) -> {
            int c = Integer.compare(x.t, y.t);
            return c != 0 ? c : Integer.compare(x.l, y.l);
        });
        sb.append("  tap targets (").append(leaf.size()).append(", top to bottom):\n");
        n = 0;
        for (Node v : leaf) {
            if (n >= MAX_TAPS) {
                sb.append("    ... +").append(leaf.size() - MAX_TAPS).append(" more\n");
                break;
            }
            n++;
            sb.append(String.format(Locale.US, "    y=%4ddp x=%4d..%4ddp %3.0fx%-3.0fdp %-14s %s%n",
                    Math.round((v.t - rb.top) / d), Math.round((v.l - rb.left) / d), Math.round((v.r - rb.left) / d),
                    (v.r - v.l) / d, (v.b - v.t) / d, shortCls(v.cls), nlabel(v)));
        }
        return sb.toString();
    }

    private static void collectNodes(AccessibilityNodeInfo n, int depth, boolean inHScroll, List<Node> out) {
        if (n == null || depth > 60) return;
        CharSequence cls = n.getClassName();
        String clsS = cls == null ? "" : cls.toString();
        Rect rect = new Rect();
        n.getBoundsInScreen(rect);
        if (n.isVisibleToUser() && rect.width() > 0 && rect.height() > 0) {
            Node x = new Node();
            CharSequence cs = n.getText();
            x.text = cs == null ? null : cs.toString();
            CharSequence cd = n.getContentDescription();
            x.desc = cd == null ? null : cd.toString();
            x.cls = clsS;
            CharSequence pk = n.getPackageName();
            x.pkg = pk == null ? "" : pk.toString();
            x.l = rect.left;
            x.t = rect.top;
            x.r = rect.right;
            x.b = rect.bottom;
            x.clickable = n.isClickable();
            x.editable = n.isEditable();
            x.inHScroll = inHScroll;
            out.add(x);
        }
        boolean h = inHScroll || clsS.contains("HorizontalScrollView");
        int count = n.getChildCount();
        for (int i = 0; i < count; i++) collectNodes(n.getChild(i), depth + 1, h, out);
    }

    // ================================================================ sampling helpers (main-thread safe)

    /** {scrollY, maxScroll} of the page's visible ScrollView, or null. */
    static int[] scrollInfo(final Activity a) {
        if (a == null) return null;
        final int[][] out = new int[1][];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            ScrollView sv = firstScrollViewOnMain(a.getWindow().getDecorView());
            if (sv != null) {
                int content = sv.getChildCount() == 0 ? 0 : sv.getChildAt(0).getHeight();
                out[0] = new int[]{sv.getScrollY(), Math.max(0, content - sv.getHeight())};
            }
        });
        return out[0];
    }

    /** {alpha, translationY} of the page header title while its switch animation runs. */
    static float[] headerAnim(final Activity a) {
        if (!(a instanceof MainActivity)) return null;
        final MainActivity ma = (MainActivity) a;
        if (ma.hTitle == null) return null;
        final float[][] out = new float[1][];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            if (ma.hTitle != null) out[0] = new float[]{ma.hTitle.getAlpha(), ma.hTitle.getTranslationY()};
        });
        return out[0];
    }

    /** Screen centre {x, y} of the first shown view in the activity's tree matching the matcher, or null. */
    static int[] centerOf(final Activity a, final Matcher<View> m) {
        if (a == null) return null;
        final int[][] out = new int[1][];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            List<View> all = new ArrayList<View>();
            collectViews(a.getWindow().getDecorView(), all, 0);
            for (View v : all) {
                if (!v.isShown() || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
                try {
                    if (!m.matches(v)) continue;
                } catch (Throwable t) {
                    continue;
                }
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                out[0] = new int[]{loc[0] + v.getWidth() / 2, loc[1] + v.getHeight() / 2};
                break;
            }
        });
        return out[0];
    }

    /** Screen centre of an accessible node whose exact text matches, inside a vertical band, or null. */
    static int[] nodeCenter(String text, int minY, int maxY) {
        if (text == null) return null;
        AccessibilityNodeInfo root;
        try {
            root = InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow();
        } catch (Throwable t) {
            return null;
        }
        if (root == null) return null;
        List<Node> ns = new ArrayList<Node>();
        try {
            collectNodes(root, 0, false, ns);
        } catch (Throwable t) {
            return null;
        }
        for (Node n : ns) {
            if (!APP_PKG.equals(n.pkg)) continue;
            boolean match = (n.text != null && n.text.equals(text)) || (n.desc != null && n.desc.equals(text));
            if (!match) continue;
            int cy = (n.t + n.b) / 2;
            if (cy < minY || cy > maxY) continue;
            return new int[]{(n.l + n.r) / 2, cy};
        }
        return null;
    }

    /** Screen centre of the first accessible node whose class equals cls (e.g. android.widget.Spinner), or null. */
    static int[] nodeCenterByClass(String cls, int minY, int maxY) {
        if (cls == null) return null;
        AccessibilityNodeInfo root;
        try {
            root = InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow();
        } catch (Throwable t) {
            return null;
        }
        if (root == null) return null;
        List<Node> ns = new ArrayList<Node>();
        try {
            collectNodes(root, 0, false, ns);
        } catch (Throwable t) {
            return null;
        }
        for (Node n : ns) {
            if (!APP_PKG.equals(n.pkg)) continue;
            if (n.cls == null || !n.cls.equals(cls)) continue;
            int cy = (n.t + n.b) / 2;
            if (cy < minY || cy > maxY) continue;
            return new int[]{(n.l + n.r) / 2, cy};
        }
        return null;
    }

    /** True when the active (topmost) window contains an exact text match. */
    static boolean activeWindowHasExact(String text) {
        return activeWindowHasText(text, false);
    }

    /** Screen centre {x, y} of the page header title (the horizontal swipe zone), or null. */
    static int[] headerCenter(final Activity a) {
        if (!(a instanceof MainActivity)) return null;
        final MainActivity ma = (MainActivity) a;
        if (ma.hTitle == null) return null;
        final int[][] out = new int[1][];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            if (ma.hTitle == null) return;
            int[] loc = new int[2];
            ma.hTitle.getLocationOnScreen(loc);
            out[0] = new int[]{loc[0] + ma.hTitle.getWidth() / 2, loc[1] + ma.hTitle.getHeight() / 2};
        });
        return out[0];
    }

    /** {width, height} of the active window's accessibility root, or null (used to sample dialog open animations). */
    static int[] activeWindowBounds() {
        try {
            AccessibilityNodeInfo r = InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow();
            if (r == null) return null;
            Rect b = new Rect();
            r.getBoundsInScreen(b);
            if (b.width() <= 0 || b.height() <= 0) return null;
            return new int[]{b.width(), b.height()};
        } catch (Throwable t) {
            return null;
        }
    }

    // ================================================================ security audit (PackageManager)

    /** Plain-text summary of the app's install-time security flags, for observations.txt. */
    static String securityAudit(Context ctx) {
        StringBuilder sb = new StringBuilder();
        try {
            android.content.pm.PackageManager pm = ctx.getPackageManager();
            android.content.pm.PackageInfo pi = pm.getPackageInfo(ctx.getPackageName(), 0);
            android.content.pm.ApplicationInfo ai = pi.applicationInfo;
            boolean backup = (ai.flags & android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP) != 0;
            boolean debug = (ai.flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
            boolean cleartext = (ai.flags & android.content.pm.ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0;
            sb.append("  app: ").append(pi.packageName).append(" versionName=").append(pi.versionName)
                    .append(" targetSdk=").append(ai.targetSdkVersion).append(" minSdk=").append(ai.minSdkVersion).append('\n');
            sb.append("  allowBackup=").append(backup ? "YES (WARN: data could be copied by a backup)" : "no (clean)").append('\n');
            sb.append("  debuggable=").append(debug ? "yes (debug build - expected in CI)" : "no").append('\n');
            sb.append("  usesCleartextTraffic=").append(cleartext ? "YES (http:// allowed - needed for local NAS URLs; credentials are refused over http to non-local hosts)" : "no").append('\n');
            String[] perms = pi.requestedPermissions == null ? new String[0] : pi.requestedPermissions;
            sb.append("  permissions (").append(perms.length).append("):");
            for (String p : perms) sb.append(' ').append(p.substring(p.lastIndexOf('.') + 1));
            sb.append('\n');
            android.content.pm.PackageInfo pk = pm.getPackageInfo(ctx.getPackageName(),
                    android.content.pm.PackageManager.GET_ACTIVITIES | android.content.pm.PackageManager.GET_SERVICES
                            | android.content.pm.PackageManager.GET_RECEIVERS | android.content.pm.PackageManager.GET_PROVIDERS);
            int exported = 0, total = 0;
            String[] kinds = {"activity", "service", "receiver", "provider"};
            Object[][] lists = {pk.activities, pk.services, pk.receivers, pk.providers};
            for (int i = 0; i < lists.length; i++) {
                if (lists[i] == null) continue;
                for (Object o : lists[i]) {
                    android.content.pm.ComponentInfo ci = (android.content.pm.ComponentInfo) o;
                    total++;
                    if (ci.exported) {
                        exported++;
                        sb.append("  exported ").append(kinds[i]).append(": ").append(ci.name).append('\n');
                    }
                }
            }
            sb.append("  components: total=").append(total).append(" exported=").append(exported).append('\n');
        } catch (Throwable t) {
            sb.append("  (security audit failed: ").append(t).append(")\n");
        }
        return sb.toString();
    }

    // ================================================================ small helpers

    private static void collectViews(View v, List<View> out, int depth) {
        if (v == null || depth > 70) return;
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectViews(g.getChildAt(i), out, depth + 1);
        }
    }

    private static ScrollView firstScrollViewOnMain(View v) {
        if (v instanceof ScrollView && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0) return (ScrollView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ScrollView s = firstScrollViewOnMain(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    private static boolean contains(View ancestor, View v) {
        ViewParent p = v.getParent();
        while (p != null) {
            if (p == ancestor) return true;
            p = (p instanceof View) ? ((View) p).getParent() : null;
        }
        return false;
    }

    private static int topOf(View v, float d) {
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        return loc[1];
    }

    private static int leftOf(View v) {
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        return loc[0];
    }

    private static int centerY(View v) {
        return topOf(v, 1f) + v.getHeight() / 2;
    }

    private static String labelOf(View v) {
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && cs.length() > 0) return shorten(cs.toString(), 24);
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null && cd.length() > 0) return shorten(cd.toString(), 24);
        String t = firstDescendantText(v, 3);
        if (t != null) return shorten(t, 24);
        return "(no label " + v.getClass().getSimpleName() + ")";
    }

    private static String firstDescendantText(View v, int depth) {
        if (depth <= 0 || !(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c instanceof TextView) {
                CharSequence cs = ((TextView) c).getText();
                if (cs != null && cs.length() > 0) return cs.toString();
            }
            String t = firstDescendantText(c, depth - 1);
            if (t != null) return t;
        }
        return null;
    }

    private static String nlabel(Node n) {
        if (n.text != null && n.text.length() > 0) return shorten(n.text, 24);
        if (n.desc != null && n.desc.length() > 0) return shorten(n.desc, 24);
        return "(no label " + shortCls(n.cls) + ")";
    }

    private static String shortCls(String cls) {
        if (cls == null) return "";
        int i = cls.lastIndexOf('.');
        return i >= 0 && i + 1 < cls.length() ? cls.substring(i + 1) : cls;
    }

    private static String shorten(String s, int max) {
        if (s == null) return "";
        s = s.replace('\n', ' ').replace('\r', ' ').trim();
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 1)) + "...";
    }

    private static void appendList(StringBuilder sb, String title, List<String> items) {
        if (items.isEmpty()) return;
        sb.append("  ").append(title).append(" (").append(items.size()).append("):\n");
        int n = 0;
        for (String s : items) {
            if (n++ >= MAX_LIST) {
                sb.append("    ... +").append(items.size() - MAX_LIST).append(" more\n");
                break;
            }
            sb.append("    - ").append(s).append('\n');
        }
    }
}
