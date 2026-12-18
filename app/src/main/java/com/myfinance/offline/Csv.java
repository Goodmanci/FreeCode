package com.myfinance.offline;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.*;

/** Offline CSV reading, column detection and row validation for statement import / reconciliation. */
public class Csv {
    public static final int MAX_ROWS = 5000;
    // Field indexes used in the column map.
    public static final int DATE = 0, AMOUNT = 1, DEBIT = 2, CREDIT = 3, TYPE = 4, DESC = 5, REF = 6, CAT = 7, NFIELDS = 8;
    public static final String[] FIELD_NAMES = {"Date", "Amount", "Debit (money out)", "Credit (money in)", "Type (Dr/Cr)", "Description", "Reference / UTR", "Category"};

    public static class Row {
        public int line; public long ts, amount; public boolean credit; public String note = "", ref = "", category = "", error;
        public boolean dup;
    }

    /** RFC 4180 style parser: quoted fields, doubled quotes, commas/semicolons/tabs auto-detected from the header. */
    public static List<String[]> parse(String text) {
        if (text.length() > 0 && text.charAt(0) == '﻿') text = text.substring(1);
        int nl = text.indexOf('\n'); String first = nl < 0 ? text : text.substring(0, nl);
        char sep = ','; int best = count(first, ','); if (count(first, ';') > best) { sep = ';'; best = count(first, ';'); } if (count(first, '\t') > best) sep = '\t';
        List<String[]> rows = new ArrayList<>(); ArrayList<String> cur = new ArrayList<>(); StringBuilder f = new StringBuilder(); boolean q = false, any = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (q) {
                if (ch == '"') { if (i + 1 < text.length() && text.charAt(i + 1) == '"') { f.append('"'); i++; } else q = false; } else f.append(ch);
            } else if (ch == '"') { q = true; any = true; }
            else if (ch == sep) { cur.add(f.toString().trim()); f.setLength(0); any = true; }
            else if (ch == '\n' || ch == '\r') {
                if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                if (any || f.length() > 0) { cur.add(f.toString().trim()); f.setLength(0); rows.add(cur.toArray(new String[0])); }
                cur = new ArrayList<>(); any = false;
            } else f.append(ch);
        }
        if (any || f.length() > 0) { cur.add(f.toString().trim()); rows.add(cur.toArray(new String[0])); }
        return rows;
    }
    static int count(String s, char c) { int n = 0; for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++; return n; }

    /** Guess which header column feeds which field. -1 = not found. */
    public static int[] autoMap(String[] h) {
        int[] m = new int[NFIELDS]; Arrays.fill(m, -1);
        String[][] keys = {
            {"date", "txn date", "transaction date", "value date", "time"},
            {"amount", "amt", "value"},
            {"debit", "withdrawal", "money out", "paid out", "dr amount"},
            {"credit", "deposit", "money in", "paid in", "cr amount"},
            {"dr/cr", "cr/dr", "type", "direction", "transaction type"},
            {"description", "narration", "particulars", "details", "remarks", "note", "payee", "name"},
            {"utr", "reference", "ref no", "ref", "txn id", "transaction id", "cheque"},
            {"category"}};
        for (int f = 0; f < NFIELDS; f++) {
            outer:
            for (String k : keys[f]) for (int i = 0; i < h.length; i++) {
                String x = h[i].toLowerCase(Locale.ROOT).trim(); boolean used = false; for (int g = 0; g < f; g++) if (m[g] == i) used = true;
                if (!used && (x.equals(k) || (k.length() > 3 && x.contains(k)))) { m[f] = i; break outer; }
            }
        }
        return m;
    }

    static final String[] DATE_FORMATS = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd", "dd/MM/yyyy HH:mm:ss", "dd/MM/yyyy HH:mm", "dd/MM/yyyy", "dd-MM-yyyy HH:mm", "dd-MM-yyyy",
            "dd MMM yyyy", "dd-MMM-yyyy", "dd MMM yy", "dd-MMM-yy", "dd/MM/yy", "yyyy/MM/dd", "dd.MM.yyyy", "d MMM yyyy", "MMM d, yyyy"};
    /** Returns epoch millis, or -1 when the text is not a valid date. Day-first is assumed for numeric dates. */
    public static long parseDate(String s) {
        if (s == null || s.trim().isEmpty()) return -1;
        s = s.trim();
        for (String f : DATE_FORMATS) {
            SimpleDateFormat d = new SimpleDateFormat(f, Locale.ENGLISH); d.setLenient(false);
            ParsePosition p = new ParsePosition(0); Date r = d.parse(s, p);
            if (r != null && p.getIndex() == s.length()) { Calendar c = Calendar.getInstance(); c.setTime(r); if (c.get(Calendar.YEAR) >= 1990 && c.get(Calendar.YEAR) <= 2100) return r.getTime(); }
        }
        return -1;
    }

    /** Minor units (always >= 0 in the first element, sign in the second), or null when invalid. */
    static long[] money(String s) {
        if (s == null) return null; s = s.trim(); if (s.isEmpty()) return null;
        boolean neg = s.startsWith("(") && s.endsWith(")") || s.startsWith("-") || s.endsWith("-");
        String t = s.replaceAll("(?i)inr|rs\\.?|gbp|usd|[₹£$()\\s]", "").replace(",", "");
        if (t.endsWith("-")) t = t.substring(0, t.length() - 1); if (t.startsWith("-")) t = t.substring(1);
        String u = t.toUpperCase(Locale.ROOT); boolean cr = false, dr = false;
        if (u.endsWith("CR")) { cr = true; t = t.substring(0, t.length() - 2); } else if (u.endsWith("DR")) { dr = true; t = t.substring(0, t.length() - 2); }
        if (t.isEmpty() || !t.matches("\\d+(\\.\\d+)?|\\.\\d+")) return null;
        long v = Db.parse(t); if (v == Long.MIN_VALUE) return null;
        return new long[]{v, neg ? -1 : cr ? 2 : dr ? -2 : 1};
    }

    /** Validates every data row (row 0 is the header). Nothing questionable is hidden: bad rows carry an error text. */
    public static List<Row> build(List<String[]> data, int[] m) {
        List<Row> out = new ArrayList<>();
        for (int i = 1; i < data.size() && i <= MAX_ROWS; i++) {
            String[] r = data.get(i); Row w = new Row(); w.line = i + 1;
            w.ts = parseDate(get(r, m[DATE])); w.note = get(r, m[DESC]); w.ref = get(r, m[REF]); w.category = get(r, m[CAT]);
            if (w.ts < 0) { w.error = "Invalid or missing date \"" + get(r, m[DATE]) + "\""; out.add(w); continue; }
            long[] dr = money(get(r, m[DEBIT])), cr = money(get(r, m[CREDIT])), am = money(get(r, m[AMOUNT]));
            boolean haveDr = dr != null && dr[0] > 0, haveCr = cr != null && cr[0] > 0;
            if (m[DEBIT] >= 0 || m[CREDIT] >= 0) {
                if (haveDr && haveCr) w.error = "Both debit and credit have values";
                else if (haveDr) { w.amount = dr[0]; w.credit = false; }
                else if (haveCr) { w.amount = cr[0]; w.credit = true; }
                else if (am == null) w.error = "No valid debit, credit or amount";
            }
            if (w.error == null && w.amount == 0 && m[AMOUNT] >= 0) {
                if (am == null) w.error = "Invalid amount \"" + get(r, m[AMOUNT]) + "\"";
                else if (am[0] == 0) w.error = "Amount is zero";
                else {
                    w.amount = am[0];
                    String ty = get(r, m[TYPE]).toLowerCase(Locale.ROOT);
                    if (!ty.isEmpty()) {
                        if (ty.matches(".*(^|[^a-z])(dr|debit|sent|paid|withdraw|expense|out)([^a-z]|$).*") || ty.contains("debit") || ty.contains("withdraw")) w.credit = false;
                        else if (ty.matches(".*(^|[^a-z])(cr|credit|received|deposit|income|in)([^a-z]|$).*") || ty.contains("credit") || ty.contains("deposit")) w.credit = true;
                        else w.error = "Unknown type \"" + ty + "\"";
                    } else if (am[1] == 2) w.credit = true; else if (am[1] == -2 || am[1] == -1) w.credit = false;
                    else w.error = "Cannot tell whether this is money in or out (no type column and the amount has no sign)";
                }
            } else if (w.error == null && w.amount == 0) w.error = "No amount column mapped";
            out.add(w);
        }
        return out;
    }
    static String get(String[] r, int i) { return i < 0 || i >= r.length ? "" : r[i]; }
}
