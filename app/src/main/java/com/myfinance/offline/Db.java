package com.myfinance.offline;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** All data access. Amounts are stored as integer minor units (paise/pence/cents). */
public class Db extends SQLiteOpenHelper {
    public static final int VERSION = 4;
    public static final String[] CUR = {"INR", "GBP", "USD"};
    public static final String[] METHODS = {"Cash", "UPI", "Card", "Cheque", "Bank transfer", "Other"};
    public static final String[] ACC_TYPES = {"Cash", "Savings bank", "Current bank", "UPI-linked", "Credit card", "Digital wallet", "Foreign wallet", "Custom"};

    public static class Opts {
        public ArrayList<Long> ids = new ArrayList<>();
        public ArrayList<String> names = new ArrayList<>();
    }

    static final String BASE = "SELECT t.*,a.name AS acc,c.name AS cat,a2.name AS acc2 FROM transactions t "
            + "JOIN accounts a ON a.id=t.account_id LEFT JOIN categories c ON c.id=t.category_id "
            + "LEFT JOIN accounts a2 ON a2.id=t.to_account_id ";

    final Context ctx;
    public Db(Context c) { super(c, "myfinance.db", null, VERSION); ctx = c.getApplicationContext(); }

    @Override public void onConfigure(SQLiteDatabase d) { d.setForeignKeyConstraintsEnabled(true); }

    @Override public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE accounts(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,type TEXT,currency TEXT NOT NULL,opening INTEGER NOT NULL DEFAULT 0,note TEXT)");
        d.execSQL("CREATE TABLE categories(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,type TEXT NOT NULL,deleted INTEGER NOT NULL DEFAULT 0)");
        d.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,amount INTEGER NOT NULL,currency TEXT NOT NULL,ts INTEGER NOT NULL,note TEXT,"
                + "category_id INTEGER REFERENCES categories(id),account_id INTEGER NOT NULL REFERENCES accounts(id),to_account_id INTEGER REFERENCES accounts(id),"
                + "to_amount INTEGER,method TEXT,deleted INTEGER NOT NULL DEFAULT 0,deleted_at INTEGER)");
        d.execSQL("CREATE TABLE rates(cur TEXT PRIMARY KEY,inr REAL NOT NULL)");
        d.execSQL("CREATE TABLE settings(k TEXT PRIMARY KEY,v TEXT)");
        d.execSQL("CREATE TABLE activity(id INTEGER PRIMARY KEY AUTOINCREMENT,ts INTEGER NOT NULL,action TEXT,detail TEXT)");
        d.execSQL("CREATE INDEX idx_tx_ts ON transactions(ts)");
        String[] inc = {"Salary", "Business income", "Freelance income", "Interest", "Investment income", "Gifts", "Other income"};
        String[] exp = {"Food", "Groceries", "Rent", "Electricity", "Transport", "Fuel", "Shopping", "Health", "Education", "Entertainment", "Travel", "Bills", "Subscriptions", "Other expenses"};
        for (String n : inc) d.execSQL("INSERT INTO categories(name,type) VALUES(?, 'INCOME')", new Object[]{n});
        for (String n : exp) d.execSQL("INSERT INTO categories(name,type) VALUES(?, 'EXPENSE')", new Object[]{n});
        // Placeholder rates: the user should set their own in More > Exchange rates.
        d.execSQL("INSERT INTO rates VALUES('INR',1),('GBP',105),('USD',83)");
        d.execSQL("INSERT INTO accounts(name,type,currency,opening) VALUES('Cash','Cash','INR',0)");
        createV2(d); createV3(d); createV4(d);
    }

    @Override public void onOpen(SQLiteDatabase d) {
        super.onOpen(d);
        try { d.execSQL("ALTER TABLE budgets ADD COLUMN color INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE budgets ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE upi ADD COLUMN receipt TEXT"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE upi ADD COLUMN receipt_name TEXT"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE transactions ADD COLUMN from_budget INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE goals ADD COLUMN completed INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE goals ADD COLUMN completed_at INTEGER"); d.execSQL("UPDATE goals SET completed=1, completed_at=? WHERE deleted=0 AND target>0 AND COALESCE((SELECT SUM(x.amount) FROM goal_tx x WHERE x.goal_id=goals.id),0)>=target", new Object[]{System.currentTimeMillis()}); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE budgets ADD COLUMN completed INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE budgets ADD COLUMN completed_at INTEGER"); } catch (Exception ignored) {}
        try { d.execSQL("ALTER TABLE goals ADD COLUMN color INTEGER NOT NULL DEFAULT 0"); } catch (Exception ignored) {}
        try { d.execSQL("CREATE TABLE IF NOT EXISTS budget_tx(id INTEGER PRIMARY KEY AUTOINCREMENT,cat_id INTEGER NOT NULL DEFAULT 0,amount INTEGER NOT NULL,currency TEXT NOT NULL,ts INTEGER NOT NULL,note TEXT)"); } catch (Exception ignored) {}
        try { d.execSQL("CREATE TABLE IF NOT EXISTS mod_log(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,ref_id INTEGER NOT NULL,old_amt INTEGER NOT NULL,new_amt INTEGER NOT NULL,currency TEXT NOT NULL,ts INTEGER NOT NULL,detail TEXT)"); } catch (Exception ignored) {}
    }

    @Override public void onUpgrade(SQLiteDatabase d, int oldV, int newV) {
        // Non-destructive, versioned migrations. Never drop user tables.
        if (oldV < 2) createV2(d);
        if (oldV < 3) createV3(d);
        if (oldV < 4) createV4(d);
    }

    // ---------- helpers ----------
    public static String s(Cursor c, String n) { int i = c.getColumnIndexOrThrow(n); return c.isNull(i) ? null : c.getString(i); }
    public static long l(Cursor c, String n) { return c.getLong(c.getColumnIndexOrThrow(n)); }
    public static String sym(String c) { return c.equals("INR") ? "₹" : c.equals("GBP") ? "£" : "$"; }
    public static String fmt(long minor, String cur) {
        return (minor < 0 ? "-" : "") + sym(cur) + String.format(Locale.US, "%,.2f", Math.abs(minor) / 100.0);
    }
    /** Returns minor units, or Long.MIN_VALUE if the text is not a valid number. */
    public static long parse(String s) {
        try { return new BigDecimal(s.trim().replace(",", "")).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValue(); }
        catch (Exception e) { return Long.MIN_VALUE; }
    }

    // ---------- settings, rates, log ----------
    public String get(String k, String def) {
        Cursor c = getReadableDatabase().rawQuery("SELECT v FROM settings WHERE k=?", new String[]{k});
        try { return c.moveToFirst() ? c.getString(0) : def; } finally { c.close(); }
    }
    public void set(String k, String v) {
        ContentValues cv = new ContentValues(); cv.put("k", k); cv.put("v", v);
        getWritableDatabase().insertWithOnConflict("settings", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public double rate(String cur) {
        Cursor c = getReadableDatabase().rawQuery("SELECT inr FROM rates WHERE cur=?", new String[]{cur});
        try { return c.moveToFirst() ? c.getDouble(0) : 1; } finally { c.close(); }
    }
    public void setRate(String cur, double r) {
        ContentValues cv = new ContentValues(); cv.put("cur", cur); cv.put("inr", r);
        getWritableDatabase().insertWithOnConflict("rates", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        log("Rate updated", "1 " + cur + " = " + r + " INR");
    }
    public long conv(long minor, String from, String to) {
        return from.equals(to) ? minor : Math.round(minor * rate(from) / rate(to));
    }
    public void log(String action, String detail) {
        ContentValues cv = new ContentValues(); cv.put("ts", System.currentTimeMillis()); cv.put("action", action); cv.put("detail", detail);
        getWritableDatabase().insert("activity", null, cv);
    }
    public Cursor logs() { return getReadableDatabase().rawQuery("SELECT * FROM activity ORDER BY id DESC LIMIT 200", null); }

    // ---------- accounts ----------
    public Opts accounts() {
        Opts o = new Opts();
        Cursor c = getReadableDatabase().rawQuery("SELECT id,name,currency FROM accounts ORDER BY name", null);
        while (c.moveToNext()) { o.ids.add(c.getLong(0)); o.names.add(c.getString(1) + " (" + c.getString(2) + ")"); }
        c.close(); return o;
    }
    public Cursor acc(long id) { return getReadableDatabase().rawQuery("SELECT * FROM accounts WHERE id=?", new String[]{"" + id}); }
    public String accCur(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT currency FROM accounts WHERE id=?", new String[]{"" + id});
        try { return c.moveToFirst() ? c.getString(0) : "INR"; } finally { c.close(); }
    }
    public String accName(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT name FROM accounts WHERE id=?", new String[]{"" + id});
        try { return c.moveToFirst() ? c.getString(0) : "?"; } finally { c.close(); }
    }
    public long balance(long id) {
        SQLiteDatabase d = getReadableDatabase(); String[] a = {"" + id};
        long b = 0;
        Cursor c = d.rawQuery("SELECT opening FROM accounts WHERE id=?", a);
        if (c.moveToFirst()) b = c.getLong(0); c.close();
        c = d.rawQuery("SELECT COALESCE(SUM(CASE kind WHEN 'INCOME' THEN amount ELSE -amount END),0) FROM transactions WHERE deleted=0 AND account_id=?", a);
        c.moveToFirst(); b += c.getLong(0); c.close();
        c = d.rawQuery("SELECT COALESCE(SUM(to_amount),0) FROM transactions WHERE deleted=0 AND kind='TRANSFER' AND to_account_id=?", a);
        c.moveToFirst(); b += c.getLong(0); c.close();
        // v3: money lent leaves the account, money borrowed enters it; repayments move it back. None of this is income/expense.
        c = d.rawQuery("SELECT (SELECT COALESCE(SUM(CASE kind WHEN 'BORROWED' THEN amount ELSE -amount END),0) FROM debts WHERE deleted=0 AND account_id=?)"
                + "+(SELECT COALESCE(SUM(CASE x.kind WHEN 'LENT' THEN r.amount ELSE -r.amount END),0) FROM repayments r JOIN debts x ON x.id=r.debt_id WHERE r.deleted=0 AND x.deleted=0 AND r.account_id=?)", new String[]{"" + id, "" + id});
        c.moveToFirst(); b += c.getLong(0); c.close();
        return b;
    }
    public int txCount(long acc) {
        Cursor c = getReadableDatabase().rawQuery("SELECT (SELECT COUNT(*) FROM transactions WHERE account_id=? OR to_account_id=?)+(SELECT COUNT(*) FROM recurring WHERE account_id=?)+(SELECT COUNT(*) FROM upi WHERE account_id=?)+(SELECT COUNT(*) FROM debts WHERE account_id=?)+(SELECT COUNT(*) FROM repayments WHERE account_id=?)", new String[]{"" + acc, "" + acc, "" + acc, "" + acc, "" + acc, "" + acc});
        try { c.moveToFirst(); return c.getInt(0); } finally { c.close(); }
    }
    public void saveAccount(final long id, final ContentValues cv) {
        tracked((id < 0 ? "Add account " : "Edit account ") + cv.getAsString("name"), "accounts", id, () -> {
            if (id < 0) return getWritableDatabase().insertOrThrow("accounts", null, cv);
            getWritableDatabase().update("accounts", cv, "id=?", new String[]{"" + id}); return id; });
        log(id < 0 ? "Added account" : "Edited account", cv.getAsString("name"));
    }
    public boolean deleteAccount(final long id) {
        if (txCount(id) > 0) return false;
        final String n = accName(id);
        tracked("Delete account " + n, "accounts", id, () -> { getWritableDatabase().delete("accounts", "id=?", new String[]{"" + id}); return id; });
        log("Deleted account", n); return true;
    }

    // ---------- categories ----------
    public Opts cats(String type) {
        Opts o = new Opts(); o.ids.add(0L); o.names.add("None");
        Cursor c = getReadableDatabase().rawQuery("SELECT id,name FROM categories WHERE deleted=0 AND type=? ORDER BY name", new String[]{type});
        while (c.moveToNext()) { o.ids.add(c.getLong(0)); o.names.add(c.getString(1)); }
        c.close(); return o;
    }
    public Cursor catList() { return getReadableDatabase().rawQuery("SELECT id,name,type FROM categories WHERE deleted=0 ORDER BY type,name", null); }
    public long findOrCreateCat(String name, String type) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) return 0L;
        Cursor c = getReadableDatabase().rawQuery("SELECT id FROM categories WHERE deleted=0 AND LOWER(name)=LOWER(?) AND type=? LIMIT 1", new String[]{clean, type});
        try { if (c.moveToFirst()) return c.getLong(0); } finally { c.close(); }
        final ContentValues cv = new ContentValues(); cv.put("name", clean); cv.put("type", type);
        long id = tracked("Add category " + clean, "categories", -1, () -> getWritableDatabase().insert("categories", null, cv));
        log("Added category", clean);
        return id;
    }
    public void saveCat(final long id, String name, String type) {
        final ContentValues cv = new ContentValues(); cv.put("name", name);
        tracked((id < 0 ? "Add category " : "Rename category ") + name, "categories", id, () -> {
            if (id < 0) { cv.put("type", type); return getWritableDatabase().insert("categories", null, cv); }
            getWritableDatabase().update("categories", cv, "id=?", new String[]{"" + id}); return id; });
        log(id < 0 ? "Added category" : "Renamed category", name);
    }
    public boolean deleteCat(final long id) {
        final ContentValues cv = new ContentValues(); cv.put("deleted", 1);
        tracked("Delete category #" + id, "categories", id, () -> { getWritableDatabase().update("categories", cv, "id=?", new String[]{"" + id}); return id; });
        log("Deleted category", "#" + id); return true;
    }

    // ---------- transactions ----------
    /** Advanced search filter (blueprint section 17). Null / 0 means "no restriction". Amounts are minor units. */
    public static class Filt {
        public String q, kind, cur, method; public long from, to, min, max, cat, acc;
        public boolean active() { return (q != null && !q.isEmpty()) || kind != null || cur != null || method != null || from > 0 || to > 0 || min > 0 || max > 0 || cat > 0 || acc > 0; }
        public void clear() { q = kind = cur = method = null; from = to = min = max = cat = acc = 0; }
    }
    public Cursor txList(String q, String kind, boolean deleted, int limit) { Filt f = new Filt(); f.q = q; f.kind = kind; return txList(f, deleted, limit); }
    public Cursor txList(Filt f, boolean deleted, int limit) {
        StringBuilder s = new StringBuilder(BASE + "WHERE t.deleted=" + (deleted ? 1 : 0));
        ArrayList<String> args = new ArrayList<>();
        if (f.q != null && f.q.length() > 0) {
            s.append(" AND (t.note LIKE ? OR c.name LIKE ? OR a.name LIKE ? OR t.method LIKE ? OR t.ref LIKE ? OR CAST(t.amount/100.0 AS TEXT) LIKE ?)");
            for (int i = 0; i < 6; i++) args.add("%" + f.q + "%");
        }
        if (f.kind != null) {
            if ("BUDGET".equals(f.kind)) s.append(" AND COALESCE(t.from_budget,0)=1");
            else { s.append(" AND t.kind=?"); args.add(f.kind); }
        }
        if (f.cur != null) { s.append(" AND t.currency=?"); args.add(f.cur); }
        if (f.method != null) { s.append(" AND t.method=?"); args.add(f.method); }
        if (f.from > 0) { s.append(" AND t.ts>=?"); args.add("" + f.from); }
        if (f.to > 0) { s.append(" AND t.ts<?"); args.add("" + f.to); }
        if (f.min > 0) { s.append(" AND t.amount>=?"); args.add("" + f.min); }
        if (f.max > 0) { s.append(" AND t.amount<=?"); args.add("" + f.max); }
        if (f.cat > 0) { s.append(" AND t.category_id=?"); args.add("" + f.cat); }
        if (f.acc > 0) { s.append(" AND (t.account_id=? OR t.to_account_id=?)"); args.add("" + f.acc); args.add("" + f.acc); }
        s.append(deleted ? " ORDER BY t.deleted_at DESC" : " ORDER BY t.ts DESC");
        if (limit > 0) s.append(" LIMIT ").append(limit);
        return getReadableDatabase().rawQuery(s.toString(), args.toArray(new String[0]));
    }
    public Cursor txOne(long id) { return getReadableDatabase().rawQuery(BASE + "WHERE t.id=?", new String[]{"" + id}); }

    /** Totals of income and expense in [from,to) converted to cur. Transfers are never included. */
    /** Total balance across all accounts just before tsLimit, converted to cur. */
    public long totalBalanceAt(long tsLimit, String cur) {
        SQLiteDatabase d = getReadableDatabase();
        long total = 0;
        Cursor ac = d.rawQuery("SELECT id,currency,opening FROM accounts", null);
        while (ac.moveToNext()) {
            long id = ac.getLong(0);
            String acur = ac.getString(1);
            long b = ac.getLong(2);
            String[] a = {"" + id, "" + tsLimit};
            Cursor c = d.rawQuery("SELECT COALESCE(SUM(CASE kind WHEN 'INCOME' THEN amount ELSE -amount END),0) FROM transactions WHERE deleted=0 AND account_id=? AND ts<?", a);
            if (c.moveToFirst()) b += c.getLong(0); c.close();
            c = d.rawQuery("SELECT COALESCE(SUM(to_amount),0) FROM transactions WHERE deleted=0 AND kind='TRANSFER' AND to_account_id=? AND ts<?", a);
            if (c.moveToFirst()) b += c.getLong(0); c.close();
            c = d.rawQuery("SELECT (SELECT COALESCE(SUM(CASE kind WHEN 'BORROWED' THEN amount ELSE -amount END),0) FROM debts WHERE deleted=0 AND account_id=? AND ts<?)"
                    + "+(SELECT COALESCE(SUM(CASE x.kind WHEN 'LENT' THEN r.amount ELSE -r.amount END),0) FROM repayments r JOIN debts x ON x.id=r.debt_id WHERE r.deleted=0 AND x.deleted=0 AND r.account_id=? AND r.ts<?)",
                    new String[]{"" + id, "" + tsLimit, "" + id, "" + tsLimit});
            if (c.moveToFirst()) b += c.getLong(0); c.close();
            total += conv(b, acur, cur);
        }
        ac.close();
        return total;
    }

    /** Projected recurring income [0] and expense [1] occurrences falling in [from, to), converted to cur. */
    public long[] recurringInRange(long from, long to, String cur) {
        long inc = 0, exp = 0;
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT r.kind,r.amount,r.freq,r.next_ts,r.end_ts,a.currency FROM recurring r JOIN accounts a ON a.id=r.account_id WHERE r.active=1", null);
        Calendar cal = Calendar.getInstance();
        while (c.moveToNext()) {
            String kind = c.getString(0), freq = c.getString(2), acur = c.getString(5);
            long amt = conv(c.getLong(1), acur, cur);
            long t = c.getLong(3);
            long end = c.isNull(4) ? 0 : c.getLong(4);
            if (t <= 0) continue;
            cal.setTimeInMillis(t);
            for (int step = 0; step < 400; step++) {
                long curTs = cal.getTimeInMillis();
                if (curTs >= to) break;
                if (end > 0 && curTs > end) break;
                if (curTs >= from) {
                    if ("INCOME".equals(kind)) inc += amt;
                    else exp += amt;
                }
                if ("WEEKLY".equals(freq)) cal.add(Calendar.DAY_OF_YEAR, 7);
                else if ("YEARLY".equals(freq)) cal.add(Calendar.YEAR, 1);
                else cal.add(Calendar.MONTH, 1);
            }
        }
        c.close();
        return new long[]{inc, exp};
    }

    public long[] totals(long from, long to, String cur) {
        long inc = 0, exp = 0;
        Cursor c = getReadableDatabase().rawQuery("SELECT kind,amount,currency FROM transactions WHERE deleted=0 AND kind<>'TRANSFER' AND ts>=? AND ts<?",
                new String[]{"" + from, "" + to});
        while (c.moveToNext()) {
            long v = conv(c.getLong(1), c.getString(2), cur);
            if (c.getString(0).equals("INCOME")) inc += v; else exp += v;
        }
        c.close(); return new long[]{inc, exp};
    }
    public void save(final long id, final ContentValues cv, String text) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try {
            tracked((id < 0 ? "Add " : "Edit ") + text, "transactions", id, () -> {
                if (id < 0) return getWritableDatabase().insertOrThrow("transactions", null, cv);
                getWritableDatabase().update("transactions", cv, "id=?", new String[]{"" + id}); return id; });
            log(id < 0 ? "Added" : "Edited", text);
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }
    /** Soft delete (to Recycle Bin) or restore. */
    public void trash(final long id, boolean del, String text) {
        final ContentValues cv = new ContentValues(); cv.put("deleted", del ? 1 : 0);
        if (del) cv.put("deleted_at", System.currentTimeMillis()); else cv.putNull("deleted_at");
        tracked((del ? "Delete " : "Restore ") + text, "transactions", id, () -> { getWritableDatabase().update("transactions", cv, "id=?", new String[]{"" + id}); return id; });
        log(del ? "Deleted (to bin)" : "Restored", text);
    }
    public void purge(long id, String text) {
        String rc = null; Cursor q = getReadableDatabase().rawQuery("SELECT receipt FROM transactions WHERE id=? AND deleted=1", new String[]{"" + id});
        if (q.moveToFirst() && !q.isNull(0)) rc = q.getString(0); q.close();
        getWritableDatabase().delete("transactions", "id=? AND deleted=1", new String[]{"" + id});
        if (rc != null) {   // remove the receipt file only when nothing else still refers to it
            Cursor r = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM transactions WHERE receipt=?", new String[]{rc}); r.moveToFirst(); int n = r.getInt(0); r.close();
            if (n == 0) new java.io.File(new java.io.File(ctx.getFilesDir(), "receipts"), rc).delete();
        }
        log("Permanently deleted", text);
    }

    // ================= v2: budgets, recurring, UPI, reports, backup =================
    static final String[] TABLES = {"accounts", "categories", "transactions", "rates", "settings", "activity", "budgets", "recurring", "upi", "debts", "repayments", "goals", "goal_tx"};
    public static final String[] UPI_APPS = {"Google Pay", "PhonePe", "Paytm", "BHIM", "Other"};
    public static final String[] UPI_STATUS = {"SUCCESS", "PENDING", "FAILED", "REFUNDED"};

    static void createV2(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE budgets(id INTEGER PRIMARY KEY AUTOINCREMENT,category_id INTEGER REFERENCES categories(id),amount INTEGER NOT NULL,currency TEXT NOT NULL,color INTEGER NOT NULL DEFAULT 0,sort_order INTEGER NOT NULL DEFAULT 0)");
        d.execSQL("CREATE TABLE recurring(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,amount INTEGER NOT NULL,category_id INTEGER REFERENCES categories(id),"
                + "account_id INTEGER NOT NULL REFERENCES accounts(id),freq TEXT NOT NULL,next_ts INTEGER NOT NULL,end_ts INTEGER,note TEXT,active INTEGER NOT NULL DEFAULT 1)");
        d.execSQL("CREATE TABLE upi(id INTEGER PRIMARY KEY AUTOINCREMENT,direction TEXT NOT NULL,amount INTEGER NOT NULL,currency TEXT NOT NULL,ts INTEGER NOT NULL,app TEXT,"
                + "account_id INTEGER NOT NULL REFERENCES accounts(id),vpa TEXT,utr TEXT,contact TEXT,note TEXT,status TEXT NOT NULL,tx_id INTEGER REFERENCES transactions(id) ON DELETE SET NULL)");
    }

    public static long[] monthRange(int offset) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.MONTH, offset); long s = c.getTimeInMillis(); c.add(Calendar.MONTH, 1);
        return new long[]{s, c.getTimeInMillis()};
    }

    public LinkedHashMap<String, Long> sums(String sql, String[] args, String cur) {
        LinkedHashMap<String, Long> m = new LinkedHashMap<>();
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) { String k = c.getString(0); long v = conv(c.getLong(1), c.getString(2), cur); Long o = m.get(k); m.put(k, (o == null ? 0 : o) + v); }
        c.close(); return m;
    }

    // ---------- budgets (category 0 = overall) ----------
    public Cursor budgets() {
        return getReadableDatabase().rawQuery("SELECT b.id,b.category_id,b.amount,b.currency,c.name,b.color,b.sort_order FROM budgets b LEFT JOIN categories c ON c.id=b.category_id WHERE COALESCE(b.completed,0)=0 ORDER BY b.sort_order ASC, b.id ASC", null);
    }
    public Cursor completedBudgets() {
        return getReadableDatabase().rawQuery("SELECT b.id,b.category_id,b.amount,b.currency,COALESCE(c.name,'Overall') AS name,b.color,b.completed_at FROM budgets b LEFT JOIN categories c ON c.id=b.category_id WHERE COALESCE(b.completed,0)=1 ORDER BY b.completed_at DESC, b.id DESC", null);
    }
    public Cursor budgetByCat(long catId) {
        if (catId <= 0) return getReadableDatabase().rawQuery("SELECT id,amount,currency,COALESCE(completed,0) AS completed,completed_at FROM budgets WHERE category_id IS NULL ORDER BY id DESC LIMIT 1", null);
        return getReadableDatabase().rawQuery("SELECT id,amount,currency,COALESCE(completed,0) AS completed,completed_at FROM budgets WHERE category_id=? ORDER BY id DESC LIMIT 1", new String[]{"" + catId});
    }
    public int totalActiveTxCount() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM transactions WHERE deleted=0", null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }
    public Cursor budgetExpenses() {
        return getReadableDatabase().rawQuery("SELECT t.id,t.amount,t.currency,t.ts,t.note,COALESCE(c.name,'Overall') AS cat_name,COALESCE(t.category_id,0) AS cat_id FROM transactions t LEFT JOIN categories c ON c.id=t.category_id WHERE t.deleted=0 AND t.kind='EXPENSE' ORDER BY t.ts DESC, t.id DESC LIMIT 200", null);
    }
    public void restoreBudgetByCategory(long catId) {
        ContentValues cv = new ContentValues(); cv.put("completed", 0); cv.putNull("completed_at");
        if (catId <= 0) getWritableDatabase().update("budgets", cv, "category_id IS NULL AND COALESCE(completed,0)=1", null);
        else getWritableDatabase().update("budgets", cv, "category_id=? AND COALESCE(completed,0)=1", new String[]{"" + catId});
    }
    public boolean checkAndCompleteBudgets() {
        long[] m = monthRange(0);
        Cursor c = budgets();
        boolean any = false;
        long now = System.currentTimeMillis();
        while (c.moveToNext()) {
            long bid = c.getLong(0), cat = c.isNull(1) ? 0 : c.getLong(1), amt = c.getLong(2);
            String cur = c.getString(3);
            if (amt > 0 && spent(cat, m[0], m[1], cur) >= amt) {
                getWritableDatabase().execSQL("UPDATE budgets SET completed=1, completed_at=? WHERE id=?", new Object[]{now, bid});
                any = true;
            }
        }
        c.close();
        return any;
    }
    public void restoreBudget(long id) {
        ContentValues cv = new ContentValues(); cv.put("completed", 0); cv.putNull("completed_at");
        getWritableDatabase().update("budgets", cv, "id=?", new String[]{"" + id});
        log("Budget restored", "id " + id);
    }
    public void deleteBudgetExpensePermanent(long txId) {
        getWritableDatabase().delete("transactions", "id=?", new String[]{"" + txId});
        log("Budget expense deleted", "tx #" + txId);
    }
    public void addBudgetTx(long catId, long amt, String cur, String note) {
        ContentValues cv = new ContentValues();
        cv.put("cat_id", catId);
        cv.put("amount", amt);
        cv.put("currency", cur);
        cv.put("ts", System.currentTimeMillis());
        cv.put("note", note == null ? "" : note);
        getWritableDatabase().insert("budget_tx", null, cv);
    }
    public Cursor budgetTopups() {
        return getReadableDatabase().rawQuery("SELECT b.id,b.amount,b.currency,b.ts,b.note,COALESCE(c.name,'Overall') AS cat_name,b.cat_id FROM budget_tx b LEFT JOIN categories c ON c.id=b.cat_id ORDER BY b.ts DESC, b.id DESC LIMIT 200", null);
    }
    public void deleteBudgetTopupPermanent(long id) {
        getWritableDatabase().delete("budget_tx", "id=?", new String[]{"" + id});
        log("Budget top-up deleted", "entry #" + id);
    }
    public void restoreBudgetTopup(long id, long catId, long amt) {
        SQLiteDatabase d = getWritableDatabase();
        d.delete("budget_tx", "id=?", new String[]{"" + id});
        if (catId <= 0) d.execSQL("UPDATE budgets SET amount=MAX(0, amount-?) WHERE category_id IS NULL", new Object[]{amt});
        else d.execSQL("UPDATE budgets SET amount=MAX(0, amount-?) WHERE category_id=?", new Object[]{amt, catId});
        log("Budget top-up restored", "cat #" + catId + " -" + amt);
    }
    public void logMod(String kind, long refId, long oldAmt, long newAmt, String cur, String detail) {
        ContentValues cv = new ContentValues();
        cv.put("kind", kind);
        cv.put("ref_id", refId);
        cv.put("old_amt", oldAmt);
        cv.put("new_amt", newAmt);
        cv.put("currency", cur);
        cv.put("ts", System.currentTimeMillis());
        cv.put("detail", detail == null ? "" : detail);
        getWritableDatabase().insert("mod_log", null, cv);
    }
    public int modCount(String kind, long refId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM mod_log WHERE kind=? AND ref_id=?", new String[]{kind, "" + refId});
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }
    public Cursor modLogs(String kind, long refId) {
        return getReadableDatabase().rawQuery("SELECT id,old_amt,new_amt,currency,ts,detail FROM mod_log WHERE kind=? AND ref_id=? ORDER BY ts DESC, id DESC", new String[]{kind, "" + refId});
    }
    public long spent(long cat, long from, long to, String cur) {
        Cursor c = getReadableDatabase().rawQuery("SELECT amount,currency FROM transactions WHERE deleted=0 AND kind='EXPENSE' AND ts>=? AND ts<?" + (cat > 0 ? " AND category_id=" + cat : ""),
                new String[]{"" + from, "" + to});
        long t = 0; while (c.moveToNext()) t += conv(c.getLong(0), c.getString(1), cur);
        c.close(); return t;
    }
    public void saveBudget(final long cat, long amt, String cur) { saveBudget(cat, amt, cur, 0); }
    public void saveBudget(final long cat, long amt, String cur, int color) {
        final SQLiteDatabase d = getWritableDatabase(); final ContentValues cv = new ContentValues();
        cv.put("amount", amt); cv.put("currency", cur); cv.put("color", color);
        Cursor q = d.rawQuery(cat == 0 ? "SELECT id FROM budgets WHERE category_id IS NULL" : "SELECT id FROM budgets WHERE category_id=" + cat, null);
        final long ex = q.moveToFirst() ? q.getLong(0) : -1; q.close();
        tracked("Set budget", "budgets", ex, () -> {
            if (ex >= 0) { d.update("budgets", cv, "id=?", new String[]{"" + ex}); return ex; }
            Cursor mx = d.rawQuery("SELECT COALESCE(MAX(sort_order),0)+1 FROM budgets", null);
            int nextOrd = mx.moveToFirst() ? mx.getInt(0) : 1; mx.close();
            cv.put("sort_order", nextOrd);
            if (cat > 0) cv.put("category_id", cat); return d.insert("budgets", null, cv); });
        log("Budget set", fmt(amt, cur) + (cat == 0 ? " overall" : " for category #" + cat));
    }
    public void saveBudgetColor(long id, int color) {
        if (id < 0 || color == 0) return;
        ContentValues cv = new ContentValues();
        cv.put("color", color);
        getWritableDatabase().update("budgets", cv, "id=?", new String[]{"" + id});
    }
    public void saveBudgetOrder(long[] ids) {
        if (ids == null) return;
        SQLiteDatabase d = getWritableDatabase();
        d.beginTransaction();
        try {
            for (int i = 0; i < ids.length; i++) {
                ContentValues cv = new ContentValues();
                cv.put("sort_order", i);
                d.update("budgets", cv, "id=?", new String[]{"" + ids[i]});
            }
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }
    public void swapBudgetOrder(long id1, long id2) {
        SQLiteDatabase d = getWritableDatabase();
        Cursor c = d.rawQuery("SELECT id,sort_order FROM budgets WHERE id IN (?,?)", new String[]{"" + id1, "" + id2});
        long o1 = -1, o2 = -1;
        while (c.moveToNext()) {
            long bid = c.getLong(0);
            long ord = c.getLong(1);
            if (bid == id1) o1 = ord;
            else if (bid == id2) o2 = ord;
        }
        c.close();
        if (o1 < 0 || o2 < 0) return;
        if (o1 == o2) { o1 = id1; o2 = id2; }
        ContentValues cv1 = new ContentValues(); cv1.put("sort_order", o2);
        ContentValues cv2 = new ContentValues(); cv2.put("sort_order", o1);
        d.update("budgets", cv1, "id=?", new String[]{"" + id1});
        d.update("budgets", cv2, "id=?", new String[]{"" + id2});
    }
    public ArrayList<Object[]> catBreakdown(String kind, long from, long to, String cur) {
        ArrayList<Object[]> list = new ArrayList<>();
        LinkedHashMap<Long, long[]> sumsMap = new LinkedHashMap<>();
        LinkedHashMap<Long, String> namesMap = new LinkedHashMap<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(t.category_id,0), COALESCE(c.name,'Uncategorised'), t.amount, t.currency FROM transactions t "
                + "LEFT JOIN categories c ON c.id=t.category_id "
                + "WHERE t.deleted=0 AND t.kind=? AND t.ts>=? AND t.ts<?",
                new String[]{kind, "" + from, "" + to});
        while (c.moveToNext()) {
            long cid = c.getLong(0);
            String cname = c.getString(1);
            long v = conv(c.getLong(2), c.getString(3), cur);
            long[] arr = sumsMap.get(cid);
            if (arr == null) { arr = new long[]{0}; sumsMap.put(cid, arr); namesMap.put(cid, cname); }
            arr[0] += v;
        }
        c.close();
        for (Long cid : sumsMap.keySet()) {
            list.add(new Object[]{cid, namesMap.get(cid), sumsMap.get(cid)[0]});
        }
        java.util.Collections.sort(list, (a, b) -> Long.compare((Long) b[2], (Long) a[2]));
        return list;
    }
    public void delBudget(final long id) { tracked("Remove budget", "budgets", id, () -> { getWritableDatabase().delete("budgets", "id=?", new String[]{"" + id}); return id; }); log("Budget removed", "#" + id); }

    // ---------- recurring ----------
    static final String RSQL = "SELECT r.*,c.name AS cat,a.name AS acc FROM recurring r JOIN accounts a ON a.id=r.account_id LEFT JOIN categories c ON c.id=r.category_id ";
    public Cursor recList() { return getReadableDatabase().rawQuery(RSQL + "WHERE r.active=1 ORDER BY r.next_ts", null); }
    public Cursor recOne(long id) { return getReadableDatabase().rawQuery(RSQL + "WHERE r.id=?", new String[]{"" + id}); }
    public void saveRec(final long id, final ContentValues cv) {
        tracked(id < 0 ? "Add recurring" : "Edit recurring", "recurring", id, () -> {
            if (id < 0) return getWritableDatabase().insertOrThrow("recurring", null, cv);
            getWritableDatabase().update("recurring", cv, "id=?", new String[]{"" + id}); return id; });
        log(id < 0 ? "Added recurring" : "Edited recurring", cv.getAsString("kind") + " " + fmt(cv.getAsLong("amount"), accCur(cv.getAsLong("account_id"))));
    }
    public void delRec(final long id) { tracked("Delete recurring", "recurring", id, () -> { getWritableDatabase().delete("recurring", "id=?", new String[]{"" + id}); return id; }); log("Deleted recurring", "#" + id); }
    public static long advance(long ts, String f) {
        Calendar c = Calendar.getInstance(); c.setTimeInMillis(ts);
        if (f.equals("WEEKLY")) c.add(Calendar.DAY_OF_MONTH, 7); else if (f.equals("YEARLY")) c.add(Calendar.YEAR, 1); else c.add(Calendar.MONTH, 1);
        return c.getTimeInMillis();
    }
    /** Records the due occurrence as a real transaction, then moves next_ts forward (so it cannot be recorded twice). */
    public void recordRec(long id) {
        Cursor c = recOne(id); if (!c.moveToFirst()) { c.close(); return; }
        String kind = s(c, "kind"), f = s(c, "freq"), note = s(c, "note");
        long amt = l(c, "amount"), acc = l(c, "account_id"), next = l(c, "next_ts");
        boolean hasCat = !c.isNull(c.getColumnIndexOrThrow("category_id")), hasEnd = !c.isNull(c.getColumnIndexOrThrow("end_ts"));
        long cat = hasCat ? l(c, "category_id") : 0, end = hasEnd ? l(c, "end_ts") : 0; c.close();
        String cur = accCur(acc);
        ContentValues t = new ContentValues();
        t.put("kind", kind); t.put("amount", amt); t.put("currency", cur); t.put("ts", next); t.put("note", note == null ? "" : note);
        t.put("account_id", acc); t.put("method", "Other"); if (hasCat) t.put("category_id", cat);
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try {
            save(-1, t, "Recurring " + kind + " " + fmt(amt, cur));
            long n = advance(next, f); ContentValues u = new ContentValues(); u.put("next_ts", n); if (hasEnd && n > end) u.put("active", 0);
            d.update("recurring", u, "id=?", new String[]{"" + id});
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }

    // ---------- UPI tracker ----------
    public Cursor upiList(String q, String status) {
        StringBuilder s = new StringBuilder("SELECT u.*,a.name AS acc FROM upi u JOIN accounts a ON a.id=u.account_id WHERE 1=1");
        ArrayList<String> a = new ArrayList<>();
        if (q != null && q.length() > 0) { s.append(" AND (u.contact LIKE ? OR u.vpa LIKE ? OR u.utr LIKE ? OR u.note LIKE ? OR CAST(u.amount/100.0 AS TEXT) LIKE ?)"); for (int i = 0; i < 5; i++) a.add("%" + q + "%"); }
        if (status != null) { s.append(" AND u.status=?"); a.add(status); }
        s.append(" ORDER BY u.ts DESC LIMIT 300");
        return getReadableDatabase().rawQuery(s.toString(), a.toArray(new String[0]));
    }
    public Cursor upiOne(long id) { return getReadableDatabase().rawQuery("SELECT * FROM upi WHERE id=?", new String[]{"" + id}); }
    /** Only SUCCESS payments create a linked transaction (for the amount not refunded). Returns an error text or null. */
    public String saveUpi(long id, ContentValues cv) {
        String utr = cv.getAsString("utr");
        if (utr != null && !utr.isEmpty()) {
            Cursor c = getWritableDatabase().rawQuery("SELECT COUNT(*) FROM upi WHERE utr=? AND id<>?", new String[]{utr, "" + id}); c.moveToFirst(); int n = c.getInt(0); c.close();
            if (n > 0) return "Possible duplicate: another record already uses this UTR.";
        }
        writeUpi(id, cv); return null;
    }
    void writeUpi(long id, ContentValues cv) {
        SQLiteDatabase d = getWritableDatabase();
        long txId = -1, refunded = cv.containsKey("refunded") ? cv.getAsLong("refunded") : 0;
        if (id >= 0) {
            Cursor c = upiOne(id);
            if (c.moveToFirst()) {
                if (!c.isNull(c.getColumnIndexOrThrow("tx_id"))) txId = l(c, "tx_id");
                if (!cv.containsKey("refunded")) refunded = l(c, "refunded");
            }
            c.close();
        }
        d.beginTransaction();
        try {
            long net = cv.getAsLong("amount") - refunded;
            if (cv.getAsString("status").equals("SUCCESS") && net > 0) {
                boolean sent = cv.getAsString("direction").equals("SENT"); String who = cv.getAsString("contact"), nt = cv.getAsString("note");
                ContentValues t = new ContentValues();
                t.put("kind", sent ? "EXPENSE" : "INCOME"); t.put("amount", net); t.put("currency", cv.getAsString("currency")); t.put("ts", cv.getAsLong("ts"));
                t.put("note", "UPI " + (sent ? "to " : "from ") + (who == null ? "" : who) + (nt == null || nt.isEmpty() ? "" : " - " + nt));
                t.put("account_id", cv.getAsLong("account_id")); t.put("method", "UPI"); t.put("deleted", 0); t.putNull("deleted_at");
                String ut = cv.getAsString("utr"); if (ut != null && !ut.isEmpty()) t.put("ref", ut);
                int n = txId > 0 ? d.update("transactions", t, "id=?", new String[]{"" + txId}) : 0;
                if (n == 0) txId = d.insertOrThrow("transactions", null, t);
            } else if (txId > 0) { d.delete("transactions", "id=?", new String[]{"" + txId}); txId = -1; }
            if (txId > 0) cv.put("tx_id", txId); else cv.putNull("tx_id");
            if (id < 0) d.insertOrThrow("upi", null, cv); else d.update("upi", cv, "id=?", new String[]{"" + id});
            log(id < 0 ? "UPI recorded" : "UPI edited", cv.getAsString("direction") + " " + fmt(cv.getAsLong("amount"), cv.getAsString("currency")) + " " + cv.getAsString("status"));
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }
    /** Refund linked to the original payment. Full refund -> status REFUNDED and the spending disappears; partial refund reduces the spending. */
    public String refundUpi(long id, long amt) {
        Cursor c = upiOne(id); if (!c.moveToFirst()) { c.close(); return "Record not found."; }
        ContentValues cv = new ContentValues(); android.database.DatabaseUtils.cursorRowToContentValues(c, cv); c.close(); cv.remove("id");
        if (!"SUCCESS".equals(cv.getAsString("status"))) return "Only successful payments can be refunded.";
        long left = cv.getAsLong("amount") - cv.getAsLong("refunded");
        if (amt <= 0 || amt > left) return "Refund must be between 0.01 and " + fmt(left, cv.getAsString("currency")) + ".";
        long nr = cv.getAsLong("refunded") + amt; cv.put("refunded", nr);
        if (nr >= cv.getAsLong("amount")) cv.put("status", "REFUNDED");
        writeUpi(id, cv); log("UPI refund", "#" + id + " refunded " + fmt(amt, cv.getAsString("currency")) + " of " + fmt(cv.getAsLong("amount"), cv.getAsString("currency")));
        return null;
    }
    public void setUpiReceipt(long id, String stored, String name) {
        ContentValues cv = new ContentValues();
        if (stored == null) { cv.putNull("receipt"); cv.putNull("receipt_name"); }
        else { cv.put("receipt", stored); cv.put("receipt_name", name); }
        getWritableDatabase().update("upi", cv, "id=?", new String[]{"" + id});
    }
    public void delUpi(long id) {
        SQLiteDatabase d = getWritableDatabase(); long tx = -1;
        Cursor c = upiOne(id); if (c.moveToFirst() && !c.isNull(c.getColumnIndexOrThrow("tx_id"))) tx = l(c, "tx_id"); c.close();
        d.beginTransaction();
        try {
            if (tx > 0) { ContentValues cv = new ContentValues(); cv.put("deleted", 1); cv.put("deleted_at", System.currentTimeMillis()); d.update("transactions", cv, "id=?", new String[]{"" + tx}); }
            d.delete("upi", "id=?", new String[]{"" + id}); log("UPI record deleted", "#" + id + (tx > 0 ? " (linked transaction moved to bin)" : ""));
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }
    /** {sent, received, pending} in cur; only SUCCESS counts as sent/received. */
    public long[] upiTotals(String cur) {
        long[] r = new long[3];
        Cursor c = getReadableDatabase().rawQuery("SELECT direction,status,amount,currency,refunded FROM upi", null);
        while (c.moveToNext()) {
            String st = c.getString(1);
            if (st.equals("SUCCESS")) { long v = conv(c.getLong(2) - c.getLong(4), c.getString(3), cur); r[c.getString(0).equals("SENT") ? 0 : 1] += v; }
            else if (st.equals("PENDING")) r[2] += conv(c.getLong(2), c.getString(3), cur);
        }
        c.close(); return r;
    }


    // ================= v3: undo/redo, debts, goals, calendar, import, reconciliation =================
    public interface Op { long run(); }
    public static final String[] HIST_TABLES = {"transactions", "accounts", "categories", "budgets", "recurring", "debts", "repayments", "goals", "goal_tx"};

    static void createV3(SQLiteDatabase d) {
        d.execSQL("ALTER TABLE transactions ADD COLUMN ref TEXT");
        d.execSQL("ALTER TABLE upi ADD COLUMN refunded INTEGER NOT NULL DEFAULT 0");
        d.execSQL("ALTER TABLE upi ADD COLUMN reconciled INTEGER NOT NULL DEFAULT 0");
        d.execSQL("CREATE TABLE debts(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,person TEXT NOT NULL,amount INTEGER NOT NULL,currency TEXT NOT NULL,ts INTEGER NOT NULL,due_ts INTEGER,note TEXT,"
                + "account_id INTEGER REFERENCES accounts(id),deleted INTEGER NOT NULL DEFAULT 0,deleted_at INTEGER)");
        d.execSQL("CREATE TABLE repayments(id INTEGER PRIMARY KEY AUTOINCREMENT,debt_id INTEGER NOT NULL REFERENCES debts(id),amount INTEGER NOT NULL,ts INTEGER NOT NULL,note TEXT,"
                + "account_id INTEGER REFERENCES accounts(id),deleted INTEGER NOT NULL DEFAULT 0,deleted_at INTEGER)");
        d.execSQL("CREATE TABLE goals(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,target INTEGER NOT NULL,currency TEXT NOT NULL,target_ts INTEGER,note TEXT,deleted INTEGER NOT NULL DEFAULT 0,deleted_at INTEGER)");
        d.execSQL("CREATE TABLE goal_tx(id INTEGER PRIMARY KEY AUTOINCREMENT,goal_id INTEGER NOT NULL REFERENCES goals(id),amount INTEGER NOT NULL,ts INTEGER NOT NULL,note TEXT)");
        d.execSQL("CREATE TABLE history(id INTEGER PRIMARY KEY AUTOINCREMENT,ts INTEGER NOT NULL,label TEXT,tbl TEXT NOT NULL,rec_id INTEGER NOT NULL,snap_before TEXT,snap_after TEXT,undone INTEGER NOT NULL DEFAULT 0)");
    }

    JSONObject rowJson(Cursor c) throws JSONException {
        JSONObject r = new JSONObject();
        for (int i = 0; i < c.getColumnCount(); i++) {
            int ty = c.getType(i);
            r.put(c.getColumnName(i), ty == Cursor.FIELD_TYPE_NULL ? JSONObject.NULL : ty == Cursor.FIELD_TYPE_INTEGER ? (Object) c.getLong(i) : ty == Cursor.FIELD_TYPE_FLOAT ? (Object) c.getDouble(i) : (Object) c.getString(i));
        }
        return r;
    }
    String snap(String t, long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM " + t + " WHERE id=?", new String[]{"" + id});
        try { return c.moveToFirst() ? rowJson(c).toString() : null; } catch (JSONException e) { return null; } finally { c.close(); }
    }
    void applyRow(String t, long id, String json, boolean allowInsert) throws JSONException {
        SQLiteDatabase d = getWritableDatabase();
        if (json == null) { d.delete(t, "id=?", new String[]{"" + id}); return; }
        JSONObject r = new JSONObject(json); ContentValues cv = new ContentValues(); Iterator<String> it = r.keys();
        while (it.hasNext()) {
            String k = it.next(); if (k.equals("id")) continue; Object x = r.get(k);
            if (x == JSONObject.NULL) cv.putNull(k); else if (x instanceof Integer || x instanceof Long) cv.put(k, ((Number) x).longValue());
            else if (x instanceof Double) cv.put(k, (Double) x); else cv.put(k, x.toString());
        }
        if (d.update(t, cv, "id=?", new String[]{"" + id}) == 0) {
            if (!allowInsert) throw new IllegalStateException("the record no longer exists (it was permanently deleted or removed by a UPI change)");
            cv.put("id", id); d.insertOrThrow(t, null, cv);
        }
    }
    /** Runs op in a database transaction and stores a before/after snapshot so the change can be undone, redone and reviewed. */
    public long tracked(String label, String t, long id, Op op) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try {
            String b = id >= 0 ? snap(t, id) : null;
            long rid = op.run(); if (rid < 0) rid = id;
            ContentValues h = new ContentValues(); h.put("ts", System.currentTimeMillis()); h.put("label", label); h.put("tbl", t); h.put("rec_id", rid);
            h.put("snap_before", b); h.put("snap_after", snap(t, rid));
            d.delete("history", "undone=1", null);
            d.insert("history", null, h);
            d.execSQL("DELETE FROM history WHERE id <= (SELECT MAX(id) FROM history)-300");
            d.setTransactionSuccessful(); return rid;
        } finally { d.endTransaction(); }
    }
    String tblClause(String[] tbls) {
        if (tbls == null || tbls.length == 0) return "";
        StringBuilder sb = new StringBuilder(" AND tbl IN (");
        for (int i = 0; i < tbls.length; i++) { if (i > 0) sb.append(','); sb.append("'").append(tbls[i]).append("'"); }
        return sb.append(')').toString();
    }
    public String undoLabel() { return undoLabel(null); }
    public String redoLabel() { return redoLabel(null); }
    public String undoLabel(String[] tbls) { return histLabel("SELECT label FROM history WHERE undone=0" + tblClause(tbls) + " ORDER BY id DESC LIMIT 1"); }
    public String redoLabel(String[] tbls) { return histLabel("SELECT label FROM history WHERE undone=1" + tblClause(tbls) + " ORDER BY id ASC LIMIT 1"); }
    private static String goalClause(long goalId) {
        String p1 = "%\"goal_id\":" + goalId + ",%";
        String p2 = "%\"goal_id\":" + goalId + "}%";
        return " AND ((tbl='goals' AND rec_id=" + goalId + ") OR (tbl='goal_tx' AND (snap_before LIKE '" + p1 + "' OR snap_before LIKE '" + p2 + "' OR snap_after LIKE '" + p1 + "' OR snap_after LIKE '" + p2 + "')))";
    }
    public String undoGoalLabel(long goalId) { return histLabel("SELECT label FROM history WHERE undone=0" + goalClause(goalId) + " ORDER BY id DESC LIMIT 1"); }
    public String redoGoalLabel(long goalId) { return histLabel("SELECT label FROM history WHERE undone=1" + goalClause(goalId) + " ORDER BY id ASC LIMIT 1"); }
    String histLabel(String sql) { Cursor c = getReadableDatabase().rawQuery(sql, null); try { return c.moveToFirst() ? c.getString(0) : null; } finally { c.close(); } }
    /** Returns null on success, otherwise the reason it could not be reversed (nothing is changed in that case). */
    public String undoRedo(boolean undo) { return undoRedo(undo, null); }
    public String undoRedoGoal(boolean undo, long goalId) {
        return undoRedoWithClause(undo, goalClause(goalId));
    }
    public String undoRedo(boolean undo, String[] tbls) {
        return undoRedoWithClause(undo, tblClause(tbls));
    }
    private String undoRedoWithClause(boolean undo, String extraClause) {
        SQLiteDatabase d = getWritableDatabase();
        Cursor c = d.rawQuery("SELECT * FROM history WHERE undone=" + (undo ? 0 : 1) + extraClause + " ORDER BY id " + (undo ? "DESC" : "ASC") + " LIMIT 1", null);
        if (!c.moveToFirst()) { c.close(); return "Nothing to " + (undo ? "undo" : "redo") + "."; }
        long hid = l(c, "id"), rid = l(c, "rec_id"); String t = s(c, "tbl"), label = s(c, "label"), snapJson = s(c, undo ? "snap_before" : "snap_after"), other = s(c, undo ? "snap_after" : "snap_before"); c.close();
        d.beginTransaction();
        try {
            applyRow(t, rid, snapJson, other == null);
            d.execSQL("UPDATE history SET undone=? WHERE id=?", new Object[]{undo ? 1 : 0, hid});
            log(undo ? "Undo" : "Redo", label);
            d.setTransactionSuccessful(); return null;
        } catch (Exception e) { return "Cannot " + (undo ? "undo" : "redo") + " \"" + label + "\" safely: later records depend on it (" + e.getMessage() + ")."; }
        finally { d.endTransaction(); }
    }
    public Cursor histList() { return getReadableDatabase().rawQuery("SELECT id,ts,label,snap_before,snap_after,undone FROM history ORDER BY id DESC LIMIT 100", null); }

    // ---------- debts ----------
    static final String DSQL = "SELECT d.*,a.name AS acc,COALESCE((SELECT SUM(r.amount) FROM repayments r WHERE r.debt_id=d.id AND r.deleted=0),0) AS repaid FROM debts d LEFT JOIN accounts a ON a.id=d.account_id ";
    public Cursor debts(String kind, boolean deleted) {
        return getReadableDatabase().rawQuery(DSQL + "WHERE d.deleted=" + (deleted ? 1 : 0) + (kind != null ? " AND d.kind='" + kind + "'" : "") + " ORDER BY " + (deleted ? "d.deleted_at" : "d.ts") + " DESC", null);
    }
    public Cursor debtOne(long id) { return getReadableDatabase().rawQuery(DSQL + "WHERE d.id=?", new String[]{"" + id}); }
    public void saveDebt(final long id, final ContentValues cv) {
        tracked((id < 0 ? "Add " : "Edit ") + cv.getAsString("kind").toLowerCase() + " record: " + cv.getAsString("person"), "debts", id, () -> {
            if (id < 0) return getWritableDatabase().insertOrThrow("debts", null, cv);
            getWritableDatabase().update("debts", cv, "id=?", new String[]{"" + id}); return id; });
        log(id < 0 ? "Debt added" : "Debt edited", cv.getAsString("person") + " " + fmt(cv.getAsLong("amount"), cv.getAsString("currency")));
    }
    public void trashDebt(final long id, boolean del, String text) {
        final ContentValues cv = new ContentValues(); cv.put("deleted", del ? 1 : 0); if (del) cv.put("deleted_at", System.currentTimeMillis()); else cv.putNull("deleted_at");
        tracked((del ? "Delete debt " : "Restore debt ") + text, "debts", id, () -> { getWritableDatabase().update("debts", cv, "id=?", new String[]{"" + id}); return id; });
        log(del ? "Debt deleted (to bin)" : "Debt restored", text);
    }
    public void purgeDebt(long id, String text) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try { d.delete("repayments", "debt_id=?", new String[]{"" + id}); d.delete("debts", "id=? AND deleted=1", new String[]{"" + id}); d.setTransactionSuccessful(); } finally { d.endTransaction(); }
        log("Debt permanently deleted", text);
    }
    public Cursor repayments(long debtId) { return getReadableDatabase().rawQuery("SELECT * FROM repayments WHERE debt_id=? AND deleted=0 ORDER BY ts DESC", new String[]{"" + debtId}); }
    public long outstanding(long debtId) {
        Cursor c = debtOne(debtId); try { return c.moveToFirst() ? l(c, "amount") - l(c, "repaid") : 0; } finally { c.close(); }
    }
    /** Returns an error text or null. Repayments are separate records and never exceed the outstanding balance. */
    public String addRepay(final ContentValues cv, String person) {
        long debt = cv.getAsLong("debt_id"), out = outstanding(debt), amt = cv.getAsLong("amount");
        if (amt <= 0) return "Enter a valid amount.";
        if (amt > out) return "That is more than the outstanding balance.";
        tracked("Repayment " + person, "repayments", -1, () -> getWritableDatabase().insertOrThrow("repayments", null, cv));
        log("Repayment recorded", person + " " + amt / 100.0); return null;
    }
    public void reverseRepay(final long id, String text) {
        final ContentValues cv = new ContentValues(); cv.put("deleted", 1); cv.put("deleted_at", System.currentTimeMillis());
        tracked("Reverse repayment " + text, "repayments", id, () -> { getWritableDatabase().update("repayments", cv, "id=?", new String[]{"" + id}); return id; });
        log("Repayment reversed", text);
    }
    /** {lent outstanding, borrowed outstanding} converted to cur. */
    public long[] debtTotals(String cur) {
        long[] r = new long[2];
        Cursor c = debts(null, false);
        while (c.moveToNext()) r[s(c, "kind").equals("LENT") ? 0 : 1] += conv(l(c, "amount") - l(c, "repaid"), s(c, "currency"), cur);
        c.close(); return r;
    }

    // ---------- savings goals (earmarks only: they never move money between accounts, so nothing is double-counted) ----------
    static final String GSQL = "SELECT g.*,COALESCE((SELECT SUM(x.amount) FROM goal_tx x WHERE x.goal_id=g.id),0) AS saved FROM goals g ";
    public Cursor goals(boolean deleted) {
        if (deleted) return getReadableDatabase().rawQuery(GSQL + "WHERE g.deleted=1 ORDER BY g.name", null);
        return getReadableDatabase().rawQuery(GSQL + "WHERE g.deleted=0 AND COALESCE(g.completed,0)=0 ORDER BY g.name", null);
    }
    public Cursor completedGoals() {
        return getReadableDatabase().rawQuery(GSQL + "WHERE g.deleted=0 AND COALESCE(g.completed,0)=1 ORDER BY g.completed_at DESC, g.id DESC", null);
    }
    public boolean checkAndCompleteGoal(long goalId) {
        Cursor c = goalOne(goalId);
        boolean done = false;
        if (c.moveToFirst()) {
            long sv = l(c, "saved"), tg = l(c, "target");
            int comp = c.getInt(c.getColumnIndexOrThrow("completed"));
            if (tg > 0 && sv >= tg && comp == 0) {
                getWritableDatabase().execSQL("UPDATE goals SET completed=1, completed_at=? WHERE id=?", new Object[]{System.currentTimeMillis(), goalId});
                done = true;
            }
        }
        c.close();
        return done;
    }
    public void restoreGoal(long id) {
        ContentValues cv = new ContentValues(); cv.put("completed", 0); cv.putNull("completed_at");
        getWritableDatabase().update("goals", cv, "id=?", new String[]{"" + id});
        log("Goal restored", "id " + id);
    }
    public void saveGoalColor(long id, int color) {
        if (id < 0 || color == 0) return;
        ContentValues cv = new ContentValues();
        cv.put("color", color);
        getWritableDatabase().update("goals", cv, "id=?", new String[]{"" + id});
    }
    public void deleteGoalTxPermanent(long tid) {
        getWritableDatabase().delete("goal_tx", "id=?", new String[]{"" + tid});
        log("Goal history entry deleted", "entry #" + tid);
    }
    public Cursor goalOne(long id) { return getReadableDatabase().rawQuery(GSQL + "WHERE g.id=?", new String[]{"" + id}); }
    public void saveGoal(final long id, final ContentValues cv) {
        tracked((id < 0 ? "Add goal " : "Edit goal ") + cv.getAsString("name"), "goals", id, () -> {
            if (id < 0) return getWritableDatabase().insertOrThrow("goals", null, cv);
            getWritableDatabase().update("goals", cv, "id=?", new String[]{"" + id}); return id; });
        log(id < 0 ? "Goal added" : "Goal edited", cv.getAsString("name"));
        if (id >= 0) checkAndCompleteGoal(id);
    }
    public void trashGoal(final long id, boolean del, String text) {
        final ContentValues cv = new ContentValues(); cv.put("deleted", del ? 1 : 0); if (del) cv.put("deleted_at", System.currentTimeMillis()); else cv.putNull("deleted_at");
        tracked((del ? "Delete goal " : "Restore goal ") + text, "goals", id, () -> { getWritableDatabase().update("goals", cv, "id=?", new String[]{"" + id}); return id; });
        log(del ? "Goal deleted (to bin)" : "Goal restored", text);
    }
    public void deleteCompletedGoalPermanent(long id, String text) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try { d.delete("goal_tx", "goal_id=?", new String[]{"" + id}); d.delete("goals", "id=?", new String[]{"" + id}); d.setTransactionSuccessful(); } finally { d.endTransaction(); }
        log("Completed goal deleted", text);
    }
    public void purgeGoal(long id, String text) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try { d.delete("goal_tx", "goal_id=?", new String[]{"" + id}); d.delete("goals", "id=? AND deleted=1", new String[]{"" + id}); d.setTransactionSuccessful(); } finally { d.endTransaction(); }
        log("Goal permanently deleted", text);
    }
    public Cursor goalTx(long goalId) { return getReadableDatabase().rawQuery("SELECT * FROM goal_tx WHERE goal_id=? ORDER BY ts DESC,id DESC", new String[]{"" + goalId}); }
    public Cursor allGoalTx() { return getReadableDatabase().rawQuery("SELECT x.id,x.goal_id,x.amount,x.ts,x.note,g.name AS goal_name,g.currency AS cur FROM goal_tx x JOIN goals g ON x.goal_id=g.id WHERE g.deleted=0 ORDER BY x.ts DESC,x.id DESC", null); }
    /** amt > 0 contribution, amt < 0 withdrawal. Returns an error text or null. */
    public String addGoalTx(final long goal, final long amt, final long ts, String note, String name) {
        Cursor c = goalOne(goal); long saved = c.moveToFirst() ? l(c, "saved") : 0; c.close();
        if (amt == 0) return "Enter a valid amount.";
        if (amt < 0 && -amt > saved) return "You can't withdraw more than the saved amount.";
        final ContentValues cv = new ContentValues(); cv.put("goal_id", goal); cv.put("amount", amt); cv.put("ts", ts); cv.put("note", note);
        tracked((amt > 0 ? "Contribute to " : "Withdraw from ") + name, "goal_tx", -1, () -> getWritableDatabase().insertOrThrow("goal_tx", null, cv));
        log(amt > 0 ? "Goal contribution" : "Goal withdrawal", name + " " + Math.abs(amt) / 100.0);
        checkAndCompleteGoal(goal);
        return null;
    }
    public void delGoalTx(final long id) { tracked("Remove goal entry", "goal_tx", id, () -> { getWritableDatabase().delete("goal_tx", "id=?", new String[]{"" + id}); return id; }); }

    // ---------- calendar ----------
    /** Index = day of month (1..31): {income, expense, count}, converted to cur. Transfers only add to count. */
    public long[][] dayTotals(long from, long to, String cur) {
        long[][] r = new long[32][3]; Calendar cal = Calendar.getInstance();
        Cursor c = getReadableDatabase().rawQuery("SELECT ts,kind,amount,currency FROM transactions WHERE deleted=0 AND ts>=? AND ts<?", new String[]{"" + from, "" + to});
        while (c.moveToNext()) {
            cal.setTimeInMillis(c.getLong(0)); int day = cal.get(Calendar.DAY_OF_MONTH); String k = c.getString(1); r[day][2]++;
            if (k.equals("INCOME")) r[day][0] += conv(c.getLong(2), c.getString(3), cur); else if (k.equals("EXPENSE")) r[day][1] += conv(c.getLong(2), c.getString(3), cur);
        }
        c.close(); return r;
    }

    // ---------- CSV import / reconciliation support ----------
    /** True if an equivalent transaction already exists (same non-empty reference, or same account, kind, amount and day). */
    public boolean possibleDuplicate(long acc, String kind, long amount, long ts, String ref) {
        SQLiteDatabase d = getReadableDatabase(); Cursor c;
        if (ref != null && !ref.isEmpty()) {
            c = d.rawQuery("SELECT (SELECT COUNT(*) FROM transactions WHERE deleted=0 AND ref=?)+(SELECT COUNT(*) FROM upi WHERE utr=?)", new String[]{ref, ref});
            c.moveToFirst(); int n = c.getInt(0); c.close(); if (n > 0) return true;
        }
        Calendar cal = Calendar.getInstance(); cal.setTimeInMillis(ts); cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
        long s0 = cal.getTimeInMillis(); cal.add(Calendar.DAY_OF_MONTH, 1);
        c = d.rawQuery("SELECT COUNT(*) FROM transactions WHERE deleted=0 AND account_id=? AND kind=? AND amount=? AND ts>=? AND ts<?", new String[]{"" + acc, kind, "" + amount, "" + s0, "" + cal.getTimeInMillis()});
        c.moveToFirst(); int n = c.getInt(0); c.close(); return n > 0;
    }
    public long catByName(String name, String kind) {
        if (name == null || name.isEmpty()) return 0;
        Cursor c = getReadableDatabase().rawQuery("SELECT id FROM categories WHERE deleted=0 AND type=? AND name=? COLLATE NOCASE", new String[]{kind, name});
        try { return c.moveToFirst() ? c.getLong(0) : 0; } finally { c.close(); }
    }
    /** All-or-nothing bulk insert of previously previewed and validated rows. */
    public int insertImported(List<ContentValues> rows, String source) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try {
            for (ContentValues cv : rows) d.insertOrThrow("transactions", null, cv);
            log("CSV import", rows.size() + " transactions from " + source);
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
        return rows.size();
    }
    /** Finds the UPI record matching a statement line: by UTR first, otherwise by direction, amount and day. Returns id or -1. */
    public long matchUpi(String ref, boolean credit, long amount, long ts) {
        SQLiteDatabase d = getReadableDatabase(); Cursor c;
        if (ref != null && !ref.isEmpty()) { c = d.rawQuery("SELECT id FROM upi WHERE utr=? LIMIT 1", new String[]{ref}); boolean f = c.moveToFirst(); long id = f ? c.getLong(0) : -1; c.close(); if (f) return id; }
        Calendar cal = Calendar.getInstance(); cal.setTimeInMillis(ts); cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
        long s0 = cal.getTimeInMillis(); cal.add(Calendar.DAY_OF_MONTH, 1);
        c = d.rawQuery("SELECT id FROM upi WHERE direction=? AND amount=? AND ts>=? AND ts<? ORDER BY reconciled LIMIT 1", new String[]{credit ? "RECEIVED" : "SENT", "" + amount, "" + s0, "" + cal.getTimeInMillis()});
        try { return c.moveToFirst() ? c.getLong(0) : -1; } finally { c.close(); }
    }
    public void markReconciled(Collection<Long> ids) {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try { for (long id : ids) d.execSQL("UPDATE upi SET reconciled=1 WHERE id=?", new Object[]{id}); log("UPI reconciled", ids.size() + " records matched to a statement"); d.setTransactionSuccessful(); } finally { d.endTransaction(); }
    }
    public Cursor upiUnreconciled(long from, long to) { return getReadableDatabase().rawQuery("SELECT * FROM upi WHERE reconciled=0 AND ts>=? AND ts<? ORDER BY ts", new String[]{"" + from, "" + to}); }

    // ================= v4: receipts, richer exports =================
    /** v4 migration: adds columns only. Existing rows and tables are untouched. */
    static void createV4(SQLiteDatabase d) {
        d.execSQL("ALTER TABLE transactions ADD COLUMN receipt TEXT");        // file name inside the app's private receipts folder
        d.execSQL("ALTER TABLE transactions ADD COLUMN receipt_name TEXT");   // original display name chosen by the user
    }
    public void setReceipt(final long txId, final String file, final String name) {
        final ContentValues cv = new ContentValues();
        if (file == null) { cv.putNull("receipt"); cv.putNull("receipt_name"); } else { cv.put("receipt", file); cv.put("receipt_name", name); }
        tracked((file == null ? "Remove receipt" : "Attach receipt") + " #" + txId, "transactions", txId, () -> { getWritableDatabase().update("transactions", cv, "id=?", new String[]{"" + txId}); return txId; });
        log(file == null ? "Receipt detached" : "Receipt attached", "transaction #" + txId + (name == null ? "" : " " + name));
    }
    /** Names of receipt files still referenced by any transaction (including deleted ones in the Recycle Bin). */
    public List<String> receiptFiles() {
        ArrayList<String> r = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT receipt FROM transactions WHERE receipt IS NOT NULL", null);
        while (c.moveToNext()) r.add(c.getString(0)); c.close(); return r;
    }

    /** Header row + data rows for a filtered transaction export. Original amounts and currencies; nothing is converted. */
    public List<String[]> txTable(Filt f) {
        ArrayList<String[]> t = new ArrayList<>();
        t.add(new String[]{"id", "date", "type", "amount", "currency", "account", "to_account", "received_amount", "category", "method", "reference", "note", "receipt"});
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        Cursor c = txList(f, false, 0);
        while (c.moveToNext()) {
            boolean tr = s(c, "kind").equals("TRANSFER");
            t.add(new String[]{"" + l(c, "id"), df.format(new Date(l(c, "ts"))), s(c, "kind"), String.format(Locale.US, "%.2f", l(c, "amount") / 100.0), s(c, "currency"),
                    nz(s(c, "acc")), tr ? nz(s(c, "acc2")) : "", tr ? String.format(Locale.US, "%.2f", l(c, "to_amount") / 100.0) : "",
                    nz(s(c, "cat")), nz(s(c, "method")), nz(s(c, "ref")), nz(s(c, "note")), nz(s(c, "receipt_name"))});
        }
        c.close(); return t;
    }
    static String nz(String v) { return v == null ? "" : v; }
    static String money(long v) { return String.format(Locale.US, "%.2f", v / 100.0); }

    /** UPI records (all, including failed/pending with their status so they stay distinguishable). */
    public List<String[]> upiTable() {
        ArrayList<String[]> t = new ArrayList<>(); SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        t.add(new String[]{"id", "date", "direction", "amount", "currency", "refunded", "status", "app", "account", "contact", "upi_id", "utr", "note", "reconciled"});
        Cursor c = upiList(null, null);
        while (c.moveToNext()) t.add(new String[]{"" + l(c, "id"), df.format(new Date(l(c, "ts"))), s(c, "direction"), money(l(c, "amount")), s(c, "currency"), money(l(c, "refunded")), s(c, "status"),
                nz(s(c, "app")), nz(s(c, "acc")), nz(s(c, "contact")), nz(s(c, "vpa")), nz(s(c, "utr")), nz(s(c, "note")), l(c, "reconciled") == 1 ? "yes" : "no"});
        c.close(); return t;
    }
    /** Debts with each repayment as its own row. */
    public List<String[]> debtTable() {
        ArrayList<String[]> t = new ArrayList<>(); SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        t.add(new String[]{"record", "debt_id", "kind", "person", "date", "currency", "amount", "outstanding", "due_date", "note"});
        Cursor c = debts(null, false);
        while (c.moveToNext()) {
            long id = l(c, "id"); String cur = s(c, "currency");
            t.add(new String[]{"debt", "" + id, s(c, "kind"), s(c, "person"), df.format(new Date(l(c, "ts"))), cur, money(l(c, "amount")), money(l(c, "amount") - l(c, "repaid")),
                    c.isNull(c.getColumnIndexOrThrow("due_ts")) ? "" : df.format(new Date(l(c, "due_ts"))), nz(s(c, "note"))});
            Cursor r = repayments(id);
            while (r.moveToNext()) t.add(new String[]{"repayment", "" + id, s(c, "kind"), s(c, "person"), df.format(new Date(l(r, "ts"))), cur, money(l(r, "amount")), "", "", nz(s(r, "note"))});
            r.close();
        }
        c.close(); return t;
    }
    public List<String[]> goalTable() {
        ArrayList<String[]> t = new ArrayList<>(); SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        t.add(new String[]{"goal", "currency", "target", "saved", "date", "entry_amount", "note"});
        Cursor c = goals(false);
        while (c.moveToNext()) {
            String n = s(c, "name"), cur = s(c, "currency");
            t.add(new String[]{n, cur, money(l(c, "target")), money(l(c, "saved")), "", "", "(summary)"});
            Cursor x = goalTx(l(c, "id"));
            while (x.moveToNext()) t.add(new String[]{n, cur, "", "", df.format(new Date(l(x, "ts"))), money(l(x, "amount")), nz(s(x, "note"))});
            x.close();
        }
        c.close(); return t;
    }
    public List<String[]> budgetTable() {
        ArrayList<String[]> t = new ArrayList<>(); long[] m = monthRange(0);
        t.add(new String[]{"budget", "currency", "amount", "spent_this_month", "remaining", "percent_used"});
        Cursor c = budgets();
        while (c.moveToNext()) {
            long amt = c.getLong(2); String cur = c.getString(3); long sp = spent(c.isNull(1) ? 0 : c.getLong(1), m[0], m[1], cur);
            t.add(new String[]{c.isNull(4) ? "Overall" : c.getString(4), cur, money(amt), money(sp), money(amt - sp), amt > 0 ? "" + (sp * 100 / amt) : "0"});
        }
        c.close(); return t;
    }
    public static String toCsv(List<String[]> t) {
        StringBuilder s = new StringBuilder();
        for (String[] r : t) { for (int i = 0; i < r.length; i++) { if (i > 0) s.append(','); s.append(r[i].matches("-?\\d+(\\.\\d+)?") ? r[i] : q(r[i])); } s.append('\n'); }
        return s.toString();
    }

    // ---------- backup / restore / csv ----------
    public JSONObject export() throws JSONException {
        JSONObject o = new JSONObject(); o.put("app", "MyFinance"); o.put("dbVersion", VERSION); o.put("created", System.currentTimeMillis());
        for (String t : TABLES) {
            JSONArray a = new JSONArray(); Cursor c = getReadableDatabase().rawQuery("SELECT * FROM " + t, null);
            while (c.moveToNext()) {
                JSONObject r = new JSONObject();
                for (int i = 0; i < c.getColumnCount(); i++) {
                    int ty = c.getType(i);
                    r.put(c.getColumnName(i), ty == Cursor.FIELD_TYPE_NULL ? JSONObject.NULL : ty == Cursor.FIELD_TYPE_INTEGER ? (Object) c.getLong(i) : ty == Cursor.FIELD_TYPE_FLOAT ? (Object) c.getDouble(i) : (Object) c.getString(i));
                }
                a.put(r);
            }
            c.close(); o.put(t, a);
        }
        return o;
    }
    Set<String> columns(String t) {
        HashSet<String> s = new HashSet<>(); Cursor c = getReadableDatabase().rawQuery("PRAGMA table_info(" + t + ")", null);
        while (c.moveToNext()) s.add(c.getString(1)); c.close(); return s;
    }
    /** Returns null if the backup is structurally valid, otherwise a plain-language problem. Changes nothing. */
    public String validate(JSONObject o) {
        try {
            if (!"MyFinance".equals(o.optString("app"))) return "This is not a My Finance backup file.";
            int v = o.optInt("dbVersion", 0);
            if (v < 1 || v > VERSION) return "Unsupported backup version (" + v + ").";
            HashSet<Long> acc = new HashSet<>(), cat = new HashSet<>();
            for (String t : TABLES) {
                JSONArray a = o.optJSONArray(t);
                if (a == null) {
                    boolean opt = (v < 2 && (t.equals("budgets") || t.equals("recurring") || t.equals("upi"))) || (v < 3 && (t.equals("debts") || t.equals("repayments") || t.equals("goals") || t.equals("goal_tx")));
                    if (opt) continue; return "Missing section: " + t; }
                Set<String> cols = columns(t);
                for (int i = 0; i < a.length(); i++) {
                    JSONObject r = a.optJSONObject(i); if (r == null) return "Damaged row in " + t;
                    Iterator<String> it = r.keys();
                    while (it.hasNext()) { String k = it.next(); if (!cols.contains(k)) return "Unknown field '" + k + "' in " + t; }
                    if (t.equals("accounts")) { if (!r.has("id") || r.optString("name").isEmpty() || !r.has("currency")) return "Invalid account record"; acc.add(r.getLong("id")); }
                    if (t.equals("categories")) { if (!r.has("id") || r.optString("name").isEmpty()) return "Invalid category record"; cat.add(r.getLong("id")); }
                }
            }
            JSONArray tx = o.getJSONArray("transactions");
            for (int i = 0; i < tx.length(); i++) {
                JSONObject r = tx.getJSONObject(i); String k = r.optString("kind"); String n = "Transaction " + (i + 1);
                if (!(k.equals("INCOME") || k.equals("EXPENSE") || k.equals("TRANSFER"))) return n + " has an invalid type";
                if (!r.has("amount") || !r.has("ts") || !r.has("currency") || !acc.contains(r.optLong("account_id", -1))) return n + " has missing data or a missing account";
                if (!r.isNull("category_id") && r.has("category_id") && !cat.contains(r.getLong("category_id"))) return n + " refers to a missing category";
                if (k.equals("TRANSFER") && (r.isNull("to_account_id") || !acc.contains(r.optLong("to_account_id", -1)))) return n + " refers to a missing destination account";
            }
            return null;
        } catch (Exception e) { return "Backup could not be read: " + e.getMessage(); }
    }
    /** Replaces all data atomically. If anything fails the transaction rolls back and nothing changes. */
    public void restore(JSONObject o) throws Exception {
        SQLiteDatabase d = getWritableDatabase(); d.beginTransaction();
        try {
            d.delete("history", null, null);   // undo snapshots refer to old record ids
            for (int i = TABLES.length - 1; i >= 0; i--) d.delete(TABLES[i], null, null);
            for (String t : TABLES) {
                JSONArray a = o.optJSONArray(t); if (a == null) continue;
                for (int i = 0; i < a.length(); i++) {
                    JSONObject r = a.getJSONObject(i); ContentValues cv = new ContentValues(); Iterator<String> it = r.keys();
                    while (it.hasNext()) {
                        String k = it.next(); Object x = r.get(k);
                        if (x == JSONObject.NULL) cv.putNull(k);
                        else if (x instanceof Integer || x instanceof Long) cv.put(k, ((Number) x).longValue());
                        else if (x instanceof Double) cv.put(k, (Double) x);
                        else cv.put(k, x.toString());
                    }
                    d.insertOrThrow(t, null, cv);
                }
            }
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
        log("Restored backup", "all data replaced from file");
    }
    static String q(String v) {
        if (v == null) return "";
        if (v.startsWith("=") || v.startsWith("+") || v.startsWith("-") || v.startsWith("@")) v = "'" + v;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
    /** Original amounts and currencies are exported; nothing is converted. */
    public String csv() { return toCsv(txTable(new Filt())); }
}
