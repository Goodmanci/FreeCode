package com.myfinance.offline;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Spreadsheet (.xlsx) and executive vector PDF writers using only Android / Java platform classes. */
public class Exporter {

    // ---------------- XLSX ----------------
    static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '&') b.append("&amp;"); else if (ch == '<') b.append("&lt;"); else if (ch == '>') b.append("&gt;"); else if (ch == '"') b.append("&quot;");
            else if (ch >= 32 || ch == '\n' || ch == '\t') b.append(ch);
        }
        return b.toString();
    }
    static String colName(int i) { String s = ""; i++; while (i > 0) { int m = (i - 1) % 26; s = (char) ('A' + m) + s; i = (i - 1) / 26; } return s; }
    static boolean isNum(String v) { return v != null && v.matches("-?(0|[1-9]\\d{0,11})(\\.\\d+)?"); }

    public static void xlsx(List<String[]> table, String sheetName, OutputStream out) throws IOException {
        ZipOutputStream z = new ZipOutputStream(out);
        put(z, "[Content_Types].xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.workbook.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/></Types>");
        put(z, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
        String nm = esc(sheetName.length() > 31 ? sheetName.substring(0, 31) : sheetName);
        put(z, "xl/workbook.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"" + nm + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
        put(z, "xl/_rels/workbook.xml.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>");
        put(z, "xl/styles.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/><xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/></cellXfs></styleSheet>");
        StringBuilder s = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        for (int r = 0; r < table.size(); r++) {
            s.append("<row r=\"").append(r + 1).append("\">"); String[] row = table.get(r);
            for (int c = 0; c < row.length; c++) {
                String v = row[c] == null ? "" : row[c]; String ref = colName(c) + (r + 1);
                if (r > 0 && isNum(v)) s.append("<c r=\"").append(ref).append("\"><v>").append(v).append("</v></c>");
                else s.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"").append(r == 0 ? " s=\"1\"" : "").append("><is><t xml:space=\"preserve\">").append(esc(v)).append("</t></is></c>");
            }
            s.append("</row>");
        }
        s.append("</sheetData></worksheet>");
        put(z, "xl/worksheets/sheet1.xml", s.toString());
        z.finish(); z.flush();
    }
    static void put(ZipOutputStream z, String name, String data) throws IOException {
        z.putNextEntry(new ZipEntry(name)); z.write(data.getBytes(StandardCharsets.UTF_8)); z.closeEntry();
    }

    // ---------------- EXECUTIVE VECTOR PDF ----------------
    public static void pdf(String title, String subtitle, List<String[]> table, int[] cols, float[] weights, List<String> footer, OutputStream out) throws IOException {
        final int PW = 595, PH = 842, M = 32;
        final float CW = PW - 2f * M;
        final float ROW_H = 21f;
        final float HDR_H = 24f;
        final float FOOT_Y = PH - 26f;

        PdfDocument doc = new PdfDocument();
        Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setStyle(Paint.Style.STROKE);

        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(0xFFFFFFFF);
        titleP.setTextSize(18.5f);
        titleP.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        Paint subP = new Paint(Paint.ANTI_ALIAS_FLAG);
        subP.setColor(0xFFCBD5E1);
        subP.setTextSize(9.2f);

        Paint badgeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeP.setColor(0xFF38BDF8);
        badgeP.setTextSize(7.5f);
        badgeP.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        Paint thP = new Paint(Paint.ANTI_ALIAS_FLAG);
        thP.setColor(0xFFFFFFFF);
        thP.setTextSize(8.5f);
        thP.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        Paint tdP = new Paint(Paint.ANTI_ALIAS_FLAG);
        tdP.setColor(0xFF1E293B);
        tdP.setTextSize(8.8f);

        Paint tdBoldP = new Paint(Paint.ANTI_ALIAS_FLAG);
        tdBoldP.setColor(0xFF0F172A);
        tdBoldP.setTextSize(8.8f);
        tdBoldP.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        Paint mutedP = new Paint(Paint.ANTI_ALIAS_FLAG);
        mutedP.setColor(0xFF64748B);
        mutedP.setTextSize(8.0f);

        float wsum = 0;
        for (float w : weights) wsum += w;
        float[] x = new float[cols.length + 1];
        x[0] = M;
        for (int i = 0; i < cols.length; i++) x[i + 1] = x[i] + CW * weights[i] / wsum;

        // Detect right-aligned numeric columns from data rows
        boolean[] isNumCol = new boolean[cols.length];
        if (table.size() > 1) {
            String[] sample = table.get(1);
            for (int i = 0; i < cols.length; i++) {
                int ci = cols[i];
                String sv = ci < sample.length && sample[ci] != null ? sample[ci].trim() : "";
                isNumCol[i] = i > 0 && (isNum(sv) || sv.endsWith("%"));
            }
        }

        int pageNo = 1;
        PdfDocument.Page pg = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
        Canvas c = pg.getCanvas();

        // 1. Page 1 Executive Gradient Header Banner
        fillP.setShader(new LinearGradient(0, 0, PW, 104,
                new int[]{0xFF0B1120, 0xFF172554, 0xFF1E1B4B}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, PW, 102, fillP);
        fillP.setShader(null);

        // Decorative translucent rings in top-right
        fillP.setColor(0x1838BDF8);
        c.drawCircle(PW - 38, 22, 54, fillP);
        fillP.setColor(0x1410B981);
        c.drawCircle(PW - 92, 86, 36, fillP);

        // Accent bottom line
        fillP.setShader(new LinearGradient(0, 102, PW, 102, 0xFF38BDF8, 0xFF10B981, Shader.TileMode.CLAMP));
        c.drawRect(0, 100, PW, 103, fillP);
        fillP.setShader(null);

        // Brand pill
        fillP.setColor(0x2838BDF8);
        c.drawRoundRect(new RectF(M, 18, M + 128, 33), 7, 7, fillP);
        strokeP.setColor(0x6638BDF8);
        strokeP.setStrokeWidth(0.8f);
        c.drawRoundRect(new RectF(M, 18, M + 128, 33), 7, 7, strokeP);
        c.drawText("MYFINANCE · REPORT", M + 8, 28.2f, badgeP);

        String cleanTitle = title == null ? "Financial Report" : title.replace("My Finance – ", "");
        c.drawText(clip(cleanTitle, titleP, CW - 20), M, 60, titleP);
        c.drawText(clip(subtitle == null ? "" : subtitle, subP, CW - 20), M, 79, subP);

        float y = 118f;

        // 2. Summary KPI Cards parsed from footer tokens
        List<String[]> kpis = parseFooterKpis(footer);
        if (!kpis.isEmpty()) {
            int kCount = Math.min(3, kpis.size());
            float gap = 10f;
            float cardW = (CW - gap * (kCount - 1)) / kCount;
            float cardH = 46f;
            int[] accents = {0xFF10B981, 0xFF0EA5E9, 0xFFF59E0B};
            for (int i = 0; i < kCount; i++) {
                float cx0 = M + i * (cardW + gap);
                RectF kr = new RectF(cx0, y, cx0 + cardW, y + cardH);
                fillP.setColor(0xFFF8FAFC);
                c.drawRoundRect(kr, 7, 7, fillP);
                strokeP.setColor(0xFFE2E8F0);
                strokeP.setStrokeWidth(0.9f);
                c.drawRoundRect(kr, 7, 7, strokeP);

                int accCol = accents[i % accents.length];
                String lbl = kpis.get(i)[0], val = kpis.get(i)[1];
                if (lbl.toLowerCase(Locale.US).contains("expense")) accCol = 0xFFF43F5E;
                else if (lbl.toLowerCase(Locale.US).contains("income")) accCol = 0xFF10B981;
                else if (lbl.toLowerCase(Locale.US).contains("net")) accCol = val.contains("-") ? 0xFFF43F5E : 0xFF0EA5E9;

                fillP.setColor(accCol);
                c.drawRoundRect(new RectF(cx0, y + 6, cx0 + 3.5f, y + cardH - 6), 2, 2, fillP);

                c.drawText(clip(lbl.toUpperCase(Locale.US), mutedP, cardW - 18), cx0 + 11, y + 17, mutedP);
                tdBoldP.setTextSize(12.2f);
                tdBoldP.setColor(0xFF0F172A);
                c.drawText(clip(val, tdBoldP, cardW - 18), cx0 + 11, y + 36, tdBoldP);
                tdBoldP.setTextSize(8.8f);
            }
            y += cardH + 14f;
        }

        // 3. Vector Visual Chart Card (when table has >= 2 data rows and numeric columns)
        List<Integer> chartCols = new ArrayList<>();
        if (table.size() >= 3 && cols.length <= 6) {
            String[] hdr = table.get(0);
            for (int i = 0; i < cols.length; i++) {
                int ci = cols[i];
                String hName = ci < hdr.length && hdr[ci] != null ? hdr[ci].toLowerCase(Locale.US) : "";
                if (isNumCol[i] && !hName.contains("rate") && !hName.contains("%") && !hName.contains("transactions")) {
                    chartCols.add(ci);
                    if (chartCols.size() == 3) break;
                }
            }
        }
        if (!chartCols.isEmpty()) {
            float chH = 132f;
            RectF cr = new RectF(M, y, M + CW, y + chH);
            fillP.setColor(0xFFFFFFFF);
            c.drawRoundRect(cr, 8, 8, fillP);
            strokeP.setColor(0xFFE2E8F0);
            strokeP.setStrokeWidth(0.9f);
            c.drawRoundRect(cr, 8, 8, strokeP);

            drawVectorChart(c, cr, table, cols[0], chartCols, fillP, strokeP, mutedP, tdBoldP);
            y += chH + 14f;
        }

        // 4. Styled Data Table
        y = drawTableHeader(c, M, CW, y, HDR_H, table.get(0), cols, x, isNumCol, fillP, thP);

        for (int r = 1; r < table.size(); r++) {
            if (y + ROW_H > FOOT_Y - 16) {
                drawPageFooter(c, M, PW, FOOT_Y, pageNo, mutedP, strokeP);
                doc.finishPage(pg);
                pageNo++;
                pg = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
                c = pg.getCanvas();
                y = drawContinuationHeader(c, M, PW, CW, cleanTitle, fillP, tdBoldP, strokeP);
                y = drawTableHeader(c, M, CW, y, HDR_H, table.get(0), cols, x, isNumCol, fillP, thP);
            }

            if (r % 2 == 0) {
                fillP.setColor(0xFFF8FAFC);
                c.drawRect(M, y, M + CW, y + ROW_H, fillP);
            }
            strokeP.setColor(0xFFE2E8F0);
            strokeP.setStrokeWidth(0.6f);
            c.drawLine(M, y + ROW_H, M + CW, y + ROW_H, strokeP);

            String[] row = table.get(r);
            for (int i = 0; i < cols.length; i++) {
                int ci = cols[i];
                String val = ci < row.length && row[ci] != null ? row[ci] : "";
                float cellW = x[i + 1] - x[i] - 10;
                Paint p = (i == 0) ? tdBoldP : tdP;
                int colColor = 0xFF1E293B;
                if (i == 0) colColor = 0xFF0F172A;
                else if (val.startsWith("-") && isNumCol[i]) colColor = 0xFFE11D48;
                else if ("INCOME".equalsIgnoreCase(val)) colColor = 0xFF059669;
                else if ("EXPENSE".equalsIgnoreCase(val)) colColor = 0xFFE11D48;
                p.setColor(colColor);

                String txt = clip(val, p, cellW);
                float baseY = y + ROW_H * 0.66f;
                if (isNumCol[i]) {
                    p.setTextAlign(Paint.Align.RIGHT);
                    c.drawText(txt, x[i + 1] - 6, baseY, p);
                    p.setTextAlign(Paint.Align.LEFT);
                } else {
                    c.drawText(txt, x[i] + 6, baseY, p);
                }
            }
            y += ROW_H;
        }

        if (table.size() <= 1) {
            fillP.setColor(0xFFF8FAFC);
            c.drawRoundRect(new RectF(M, y + 6, M + CW, y + 40), 6, 6, fillP);
            c.drawText("No records for this period.", M + 12, y + 26, mutedP);
            y += 44;
        }

        // Remaining footer lines (if any weren't already rendered as KPI cards)
        if (footer != null && !footer.isEmpty() && kpis.isEmpty()) {
            y += 10f;
            for (String f : footer) {
                if (y + 16 > FOOT_Y - 12) {
                    drawPageFooter(c, M, PW, FOOT_Y, pageNo, mutedP, strokeP);
                    doc.finishPage(pg);
                    pageNo++;
                    pg = doc.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo).create());
                    c = pg.getCanvas();
                    y = drawContinuationHeader(c, M, PW, CW, cleanTitle, fillP, tdBoldP, strokeP);
                }
                tdBoldP.setColor(0xFF0F172A);
                c.drawText(clip(f, tdBoldP, CW), M, y + 10, tdBoldP);
                y += 16f;
            }
        }

        drawPageFooter(c, M, PW, FOOT_Y, pageNo, mutedP, strokeP);
        doc.finishPage(pg);
        try { doc.writeTo(out); out.flush(); } finally { doc.close(); }
    }

    static float drawContinuationHeader(Canvas c, float M, float PW, float CW, String title, Paint fillP, Paint titleP, Paint strokeP) {
        fillP.setColor(0xFF0F172A);
        c.drawRect(0, 0, PW, 36, fillP);
        titleP.setColor(0xFFFFFFFF);
        titleP.setTextSize(10f);
        c.drawText(clip("MYFINANCE  ·  " + title, titleP, CW), M, 22, titleP);
        titleP.setTextSize(8.8f);
        return 50f;
    }

    static float drawTableHeader(Canvas c, float M, float CW, float y, float h, String[] hdr, int[] cols, float[] x, boolean[] isNumCol, Paint fillP, Paint thP) {
        fillP.setColor(0xFF0F172A);
        c.drawRoundRect(new RectF(M, y, M + CW, y + h), 5, 5, fillP);
        for (int i = 0; i < cols.length; i++) {
            int ci = cols[i];
            String hTxt = ci < hdr.length && hdr[ci] != null ? hdr[ci] : "";
            float cellW = x[i + 1] - x[i] - 10;
            String txt = clip(hTxt, thP, cellW);
            float baseY = y + h * 0.66f;
            if (isNumCol[i]) {
                thP.setTextAlign(Paint.Align.RIGHT);
                c.drawText(txt, x[i + 1] - 6, baseY, thP);
                thP.setTextAlign(Paint.Align.LEFT);
            } else {
                c.drawText(txt, x[i] + 6, baseY, thP);
            }
        }
        return y + h + 2f;
    }

    static void drawPageFooter(Canvas c, float M, float PW, float footY, int pageNo, Paint mutedP, Paint strokeP) {
        strokeP.setColor(0xFFE2E8F0);
        strokeP.setStrokeWidth(0.8f);
        c.drawLine(M, footY - 12, PW - M, footY - 12, strokeP);
        c.drawText("Generated offline by MyFinance · All values in original/selected currency", M, footY, mutedP);
        mutedP.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Page " + pageNo, PW - M, footY, mutedP);
        mutedP.setTextAlign(Paint.Align.LEFT);
    }

    static void drawVectorChart(Canvas c, RectF box, List<String[]> table, int labelCol, List<Integer> valCols,
                                Paint fillP, Paint strokeP, Paint mutedP, Paint boldP) {
        int[] palette = {0xFF10B981, 0xFFF43F5E, 0xFF0EA5E9, 0xFFF59E0B};
        int maxRows = Math.min(12, table.size() - 1);
        double maxV = 1.0;
        for (int r = 1; r <= maxRows; r++) {
            String[] row = table.get(r);
            for (int vc : valCols) {
                if (vc < row.length) {
                    try { maxV = Math.max(maxV, Math.abs(Double.parseDouble(row[vc].trim()))); } catch (Exception ignored) {}
                }
            }
        }

        boldP.setColor(0xFF0F172A);
        boldP.setTextSize(8.5f);
        c.drawText("VISUAL SUMMARY", box.left + 12, box.top + 17, boldP);

        // Legend in top-right of chart card
        String[] hdr = table.get(0);
        float lx = box.right - 12;
        for (int s = valCols.size() - 1; s >= 0; s--) {
            String sn = valCols.get(s) < hdr.length ? hdr[valCols.get(s)] : "";
            int idxPar = sn.indexOf(" (");
            if (idxPar > 0) sn = sn.substring(0, idxPar);
            float tw = mutedP.measureText(sn);
            lx -= tw;
            c.drawText(sn, lx, box.top + 16, mutedP);
            lx -= 11;
            fillP.setColor(palette[s % palette.length]);
            c.drawRoundRect(new RectF(lx, box.top + 9.5f, lx + 7, box.top + 16.5f), 2, 2, fillP);
            lx -= 10;
        }

        float plotL = box.left + 44, plotR = box.right - 14, plotT = box.top + 28, plotB = box.bottom - 22;
        float plotW = plotR - plotL, plotH = plotB - plotT;

        strokeP.setColor(0xFFF1F5F9);
        strokeP.setStrokeWidth(0.8f);
        for (int g = 0; g <= 3; g++) {
            float gy = plotB - plotH * g / 3f;
            c.drawLine(plotL, gy, plotR, gy, strokeP);
            mutedP.setTextAlign(Paint.Align.RIGHT);
            c.drawText(compactNum(maxV * g / 3.0), plotL - 5, gy + 3, mutedP);
            mutedP.setTextAlign(Paint.Align.LEFT);
        }

        float grpW = plotW / maxRows;
        int ns = valCols.size();
        float barW = Math.min(18f, (grpW * 0.68f) / ns);
        for (int r = 1; r <= maxRows; r++) {
            String[] row = table.get(r);
            float cx = plotL + (r - 0.5f) * grpW;
            float totalBw = ns * barW + (ns - 1) * 2f;
            float bx = cx - totalBw / 2f;
            for (int s = 0; s < ns; s++) {
                double v = 0.0;
                int vc = valCols.get(s);
                if (vc < row.length) {
                    try { v = Math.abs(Double.parseDouble(row[vc].trim())); } catch (Exception ignored) {}
                }
                float bh = (float) (plotH * v / maxV);
                if (v > 0 && bh < 3f) bh = 3f;
                int bCol = (ns == 1) ? palette[(r - 1) % palette.length] : palette[s % palette.length];
                fillP.setColor(bCol);
                c.drawRoundRect(new RectF(bx, plotB - bh, bx + barW, plotB), 2.5f, 2.5f, fillP);
                bx += barW + 2f;
            }
            String lbl = labelCol < row.length && row[labelCol] != null ? row[labelCol] : "";
            mutedP.setTextAlign(Paint.Align.CENTER);
            c.drawText(clip(lbl, mutedP, grpW - 2), cx, plotB + 12, mutedP);
            mutedP.setTextAlign(Paint.Align.LEFT);
        }
        boldP.setTextSize(8.8f);
    }

    static List<String[]> parseFooterKpis(List<String> footer) {
        List<String[]> out = new ArrayList<>();
        if (footer == null) return out;
        for (String line : footer) {
            if (line == null) continue;
            String[] parts = line.split("\\s{2,}");
            for (String p : parts) {
                int idx = p.indexOf(':');
                if (idx > 0 && idx < p.length() - 1) {
                    out.add(new String[]{p.substring(0, idx).trim(), p.substring(idx + 1).trim()});
                }
            }
        }
        return out;
    }

    static String compactNum(double v) {
        if (v >= 10000000.0) return String.format(Locale.US, "%.1fCr", v / 10000000.0);
        if (v >= 100000.0) return String.format(Locale.US, "%.1fL", v / 100000.0);
        if (v >= 1000.0) return String.format(Locale.US, "%.1fK", v / 1000.0);
        return String.format(Locale.US, "%.0f", v);
    }

    static String clip(String s, Paint p, float w) {
        if (s == null) return ""; if (p.measureText(s) <= w) return s;
        int n = s.length(); while (n > 1 && p.measureText(s, 0, n) + p.measureText("…") > w) n--;
        return s.substring(0, n) + "…";
    }
}
