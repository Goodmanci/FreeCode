package com.myfinance.offline;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.app.Dialog;
import android.graphics.drawable.InsetDrawable;
import android.net.Uri;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static int BG = 0xFF050712, BG2 = 0xFF0A0F24, CARD = 0x9E0D0A1D, CARD2 = 0x7A16122E, STROKE = 0x44A855F7, TRACK = 0x22FFFFFF, GREEN = 0xFF2DD4BF, RED = 0xFFFB7185, GOLD = 0xFFA855F7, CYAN = 0xFF38BDF8, TXT = 0xFFF8FAFC, DIM = 0xFF94A3B8;
    static int HERO1 = 0xFF7C3AED, HERO2 = 0xFF2563EB; static boolean LIGHT = false; static String THEME = "neolight";
    static boolean RELIEF = false, RELIEF2 = false, NEO3 = false; // Soft Relief / Soft Relief 2 / Neumorphic 3 (THEME stays neolight/neodark so charts, ripple and home drop-up/down are untouched)
    static void applyTheme(String mode) {
        NEO3 = mode != null && mode.startsWith("neumorphic3");
        RELIEF = mode != null && (mode.startsWith("softrelief") || mode.startsWith("neumorphic3"));
        RELIEF2 = (mode != null && mode.startsWith("softrelief2")) || NEO3;
        if (RELIEF || NEO3) mode = mode.endsWith("dark") ? "neodark" : "neolight";
        if (!"amoled".equals(mode) && !"light".equals(mode) && !"neolight".equals(mode) && !"neodark".equals(mode)) mode = "neolight";
        THEME = mode;
        LIGHT = "light".equals(mode) || "neolight".equals(mode);
        if ("neolight".equals(mode)) {
            BG = 0xFFECF0F5; BG2 = 0xFFECF0F5; CARD = 0xFFECF0F5; CARD2 = 0xFFE3E8F0; STROKE = 0xFFD4DCE7; TRACK = 0xFFDDE3EC;
            GREEN = 0xFF16A34A; RED = 0xFFEF4444; GOLD = 0xFF5B6FE6; CYAN = 0xFF3B82F6; TXT = 0xFF1F2937; DIM = 0xFF64748B; HERO1 = 0xFF5B6FE6; HERO2 = 0xFF4356C9;
        } else if ("neodark".equals(mode)) {
            BG = 0xFF23262B; BG2 = 0xFF212429; CARD = 0xFF23262B; CARD2 = 0xFF1C1F24; STROKE = 0xFF2E3239; TRACK = 0xFF181B20;
            GREEN = 0xFF34D399; RED = 0xFFFB7185; GOLD = 0xFF818CF8; CYAN = 0xFF38BDF8; TXT = 0xFFF1F5F9; DIM = 0xFF94A3B8; HERO1 = 0xFF5A6FD6; HERO2 = 0xFF3F52B8;
        } else if (LIGHT) {
            BG = 0xFFF7F6FC; BG2 = 0xFFEDE9FE; CARD = 0xFFFFFFFF; CARD2 = 0xFFF3EEFF; STROKE = 0xFFDAD0FA; TRACK = 0xFFE6E0FA;
            GREEN = 0xFF0D9488; RED = 0xFFE11D48; GOLD = 0xFF7C3AED; CYAN = 0xFF0891B2; TXT = 0xFF1A0F2E; DIM = 0xFF6B5D85; HERO1 = 0xFF7C3AED; HERO2 = 0xFF2563EB;
        } else if ("aurora".equals(mode)) {
            BG = 0xFF101225; BG2 = 0xFF171A30; CARD = 0xFF20243D; CARD2 = 0xFF1B1F36; STROKE = 0xFF353B63; TRACK = 0xFF2A2F4D;
            GREEN = 0xFF42D6A4; RED = 0xFFFF718B; GOLD = 0xFF9675FF; CYAN = 0xFF36C9E8; TXT = 0xFFF5F5FF; DIM = 0xFFA9ABCB; HERO1 = 0xFF9675FF; HERO2 = 0xFF536DFA;
        } else if ("amoled".equals(mode)) {
            BG = 0xFF000000; BG2 = 0xFF050508; CARD = 0xFF0B0B10; CARD2 = 0xFF14141C; STROKE = 0xFF262634; TRACK = 0xFF1C1C26;
            GREEN = 0xFF2DD4BF; RED = 0xFFFB7185; GOLD = 0xFFA855F7; CYAN = 0xFF38BDF8; TXT = 0xFFFFFFFF; DIM = 0xFFA1A1AA; HERO1 = 0xFF6D28D9; HERO2 = 0xFF2563EB;
        } else {
            BG = 0xFF050712; BG2 = 0xFF0A0F24; CARD = 0x9E0D0A1D; CARD2 = 0x7A16122E; STROKE = 0x44A855F7; TRACK = 0x22FFFFFF;
            GREEN = 0xFF2DD4BF; RED = 0xFFFB7185; GOLD = 0xFFA855F7; CYAN = 0xFF38BDF8; TXT = 0xFFF8FAFC; DIM = 0xFF94A3B8; HERO1 = 0xFF7C3AED; HERO2 = 0xFF2563EB;
        }
        if (RELIEF) {
            if (LIGHT) {
                BG = 0xFFEBECF2; BG2 = 0xFFEBECF2; CARD = 0xFFEBECF2; CARD2 = 0xFFF1F2F7; STROKE = 0xFFD4D7E3; TRACK = 0xFFE3E5EC;
                GREEN = 0xFF6B998B; RED = 0xFFB07882; GOLD = 0xFF7D8AA6; CYAN = 0xFF8495AE;
                TXT = 0xFF4B5060; DIM = 0xFF6C7284; HERO1 = 0xFFE3E5EC; HERO2 = 0xFFEBECF2;
            } else {
                BG = 0xFF23262B; BG2 = 0xFF23262B; CARD = 0xFF23262B; CARD2 = 0xFF282B31; STROKE = 0xFF2E3239; TRACK = 0xFF1F2227;
                GREEN = 0xFF6FA898; RED = 0xFFC88A94; GOLD = 0xFF8E9BB8; CYAN = 0xFF94A6C2;
                TXT = 0xFFC2C6D1; DIM = 0xFF8B909E; HERO1 = 0xFF1F2227; HERO2 = 0xFF272A30;
            }
        }
        if (NEO3) {
            // Neumorphic 3: the website's Soft Ledger palette (raised plates on a cool canvas).
            if (LIGHT) {
                BG = 0xFFE4E9F0; BG2 = 0xFFE4E9F0; CARD = 0xFFE4E9F0; CARD2 = 0xFFEEF2F7; STROKE = 0xFFCFD7E3; TRACK = 0xFFD7DEE8;
                GREEN = 0xFF176B53; RED = 0xFFB2373D; GOLD = 0xFF4C6BF5; CYAN = 0xFF3C8DBF;
                TXT = 0xFF1D232E; DIM = 0xFF535D72; HERO1 = 0xFF4C6BF5; HERO2 = 0xFF3049C9;
                SoftRelief.SURFACE_L = 0xFFE4E9F0;
            } else {
                BG = 0xFF1B1E23; BG2 = 0xFF1B1E23; CARD = 0xFF23262B; CARD2 = 0xFF282B31; STROKE = 0xFF333842; TRACK = 0xFF1E2126;
                GREEN = 0xFF65D4B0; RED = 0xFFFF9797; GOLD = 0xFF8C9FFF; CYAN = 0xFF6FB6E3;
                TXT = 0xFFE7EAF1; DIM = 0xFFA4ABBB; HERO1 = 0xFF4B65E8; HERO2 = 0xFF334BCB;
                SoftRelief.SURFACE_D = 0xFF23262B;
            }
        } else {
            SoftRelief.SURFACE_L = SoftRelief.L_SURFACE;
            SoftRelief.SURFACE_D = SoftRelief.D_SURFACE;
        }
    }
    static boolean solidDark() { return "amoled".equals(THEME) || "aurora".equals(THEME) || "neodark".equals(THEME); }
    static boolean neo() { return "neolight".equals(THEME) || "neodark".equals(THEME); }
    static boolean auroraLike() { return "aurora".equals(THEME); }
    static String NEO_PREF = "";
    static String neoPref() { return NEO_PREF; }
    // Theme 4 (Soft Ledger) unified motion specification: calm, responsive, zero overshoot.
    static final int SL_DUR_FAST = 140, SL_DUR_MED = 220, SL_DUR_PAGE = 280, SL_DUR_SHEET = 260, SL_DUR_PROGRESS = 550;
    static final android.view.animation.Interpolator SL_EASE = new android.view.animation.PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f);
    boolean reducedMotion() {
        try {
            return android.provider.Settings.Global.getFloat(getContentResolver(), android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }
    static final int DEC = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
    static final String[] PERIODS = {"Today", "This week", "This month", "Previous month", "This year", "Custom range\u2026"};

    interface Pick { void on(int i); }

    Db db; LinearLayout body, nav, hdNormal, hdSearch, searchResults; FrameLayout searchOverlay; View hBack, hUndo, hRedo; ImageButton hFilter; TextView hTitle;
    ImageView[] navIc = new ImageView[4]; TextView[] navTx = new TextView[4]; LinearLayout[] navItem = new LinearLayout[4];
    int navSel = -1; long lastTotal = 0; EditText hSearch; boolean debtFromHome = false, searchOpen = false, debtExpanded = false, homeBudgetsExpanded = false, homeSavingsExpanded = false; View activeDebtBox = null; Runnable activeDebtCollapse = null; ScrollView scroll; TextView budScrollFab;
    final java.util.HashMap<String, Integer> pageScrollY = new java.util.HashMap<>();
    final java.util.HashMap<String, Long> pageLeftAt = new java.util.HashMap<>();
    static final long PAGE_RESUME_MS = 10_000L;
    String lastMoreSub = null; long lastMoreLeftAt = 0L;
    String lastHomeSub = null, lastHomeDebtFilter = null; long lastHomeLeftAt = 0L;
    String lastBudSub = null; int lastBudSubTab = 0; long lastBudLeftAt = 0L;
    int goalHistFilter = 0, budHistFilter = 0, homeSort = 0, budSort = 0, goalSort = 0, txSort = 0, goalHistSort = 0, budHistSort = 0, debtSort = 0, insListSort = 0;
    String goalHistQuery = "", budHistQuery = "";
    float glowPhase = 0f; android.animation.ValueAnimator glowAnim; LinearLayout rootView; final ArrayList<View> glowViews = new ArrayList<>();
    int tab = 0, period = 2, budOff = 0, budFilter = 0, budSubTab = 0, planMode = 2, planDay = 0, insRange = 1, insPeriod = 2; long insCustomFrom = 0, insCustomTo = 0;
    boolean insAdv1 = false, insAdv2 = false, insAdv3 = false, insAdv4 = false, insAdvUnified = false, insLineCumulative = false;
    boolean startupBackupChecked = false;
    int insChartStyle = 2; // 2 = 3D Bar
    boolean insPieIncome = false;
    int insTab = 0;
    int insBarMonths = 6, insLineMonths = 6, insExpSort = 0, insPayMode = 0;
    List<String[]> insExpTable = null; String insExpTitle = "Insights", insExpSub = "", insExpSheet = "Insights"; List<String> insExpFoot = null; String sub = null, debtKindFilter = null, lastRenderedKey = ""; AlertDialog activeFilterDlg = null;
    Db.Filt flt = new Db.Filt();
    long debtId = -1, goalId = -1; int calOff = 0, calDay = 0;
    long csvAcc = 0; List<String[]> csvData; int[] csvMap; String csvName = "file";
    final SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
    final SimpleDateFormat dtf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
    final HashMap<String, String> pageSearch = new HashMap<>();

    @Override protected void onCreate(Bundle b) {
        String tMode = getSharedPreferences("ui", MODE_PRIVATE).getString("theme", "neumorphic3");
        if (!"amoled".equals(tMode) && !"light".equals(tMode) && !tMode.startsWith("softrelief") && !tMode.startsWith("neumorphic3")) {
            tMode = "neumorphic3";
            getSharedPreferences("ui", MODE_PRIVATE).edit().putString("theme", tMode).apply();
        }
        NEO_PREF = tMode;
        if ("softrelief".equals(tMode) || "softrelief2".equals(tMode) || "neumorphic3".equals(tMode)) {
            boolean nightNow = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            tMode = tMode + (nightNow ? "dark" : "light");
        }
        applyTheme(tMode);
        boolean light = LIGHT;
        setTheme(NEO3 ? (light ? R.style.MF_Theme_SoftLedger_Light : R.style.MF_Theme_SoftLedger_Dark) : (light ? R.style.MF_Theme_Light : R.style.MF_Theme_Dark));
        super.onCreate(b);
        if (RELIEF2) AppFont.preload(this);
        db = new Db(this);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(light ? (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (android.os.Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0)) : 0);
        applySecure();

        LinearLayout root = new LinearLayout(this);
        rootView = root;
        root.setOrientation(LinearLayout.VERTICAL);
        if ("liquid".equals(THEME)) {
            root.setBackground(ambientBackdrop());
        } else if ("aurora".equals(THEME)) {
            root.setBackground(auroraBackdrop());
        } else {
            root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG, BG2, BG}));
        }
        root.setFitsSystemWindows(true); root.setClipChildren(true); root.setClipToPadding(true);

        // Sticky top header bar (clean hairline separation and zero scroll bleed)
        LinearLayout hd = new LinearLayout(this); hd.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable hdBg = new GradientDrawable(); hdBg.setColor("aurora".equals(THEME) ? 0xE6101225 : BG);
        hd.setBackground(hdBg);
        hd.setPadding(dp(14), dp(10), dp(14), dp(10)); hd.setClickable(true); hd.setFocusable(true);
        if (!RELIEF) shadow(hd, 8, LIGHT ? 0xFF2B3A8F : 0xFF000000);

        hdNormal = RELIEF2 ? new ReliefHostLinearLayout(this) : new LinearLayout(this); hdNormal.setGravity(Gravity.CENTER_VERTICAL);
        if (neo()) { hd.setClipChildren(false); hd.setClipToPadding(false); hdNormal.setClipChildren(false); }
        hBack = iconBtn(neoRes(R.drawable.ic_back, R.drawable.ic_neo_back), x -> goBack());
        hTitle = tv("MY FINANCE", 18, TXT); hTitle.setTypeface(fontBold()); hTitle.setLetterSpacing(RELIEF2 ? 0.012f : 0.04f); hTitle.setIncludeFontPadding(false); hTitle.setGravity(Gravity.CENTER_VERTICAL);
        hTitle.setMaxLines(1); hTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            hTitle.setAutoSizeTextTypeUniformWithConfiguration(12, 18, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        hUndo = iconBtn(neoRes(R.drawable.ic_undo, R.drawable.ic_neo_undo), x -> doUndo(true));
        hRedo = iconBtn(neoRes(R.drawable.ic_redo, R.drawable.ic_neo_redo), x -> doUndo(false));

        LinearLayout hdPill = new LinearLayout(this); hdPill.setGravity(Gravity.CENTER_VERTICAL);
        hdPill.setPadding(dp(RELIEF ? 14 : (neo() ? 10 : 8)), dp(RELIEF ? 8 : (neo() ? 5 : 4)), dp(RELIEF ? 14 : (neo() ? 10 : 8)), dp(RELIEF ? 8 : (neo() ? 5 : 4)));
        hdPill.setBackground(RELIEF ? neoRaisedTier25D(22, 1) : (neo() ? neoRaised(22, true) : glassGrad(22, true)));
        if (neo()) hdPill.setClipChildren(false);
        hFilter = iconBtn(neoRes(R.drawable.ic_filter, R.drawable.ic_neo_filter), x -> openPageFilter());
        View hSearchBtn = iconBtn(neoRes(R.drawable.ic_search, R.drawable.ic_neo_search), x -> { if (searchOpen) closeSearch(); else openSearch(); });
        View hTxBtn = iconBtn(neoRes(R.drawable.ic_swap, R.drawable.ic_neo_transactions), x -> { saveTabLeaveState(); if (tab == 4) { tab = 0; sub = null; } else { tab = 4; sub = null; } debtFromHome = false; render(); });
        View hMoreBtn = iconBtn(neoRes(R.drawable.ic_settings, R.drawable.ic_neo_settings), x -> {
            saveTabLeaveState();
            if (tab == 5 && !debtFromHome) {
                tab = 0; sub = null;
            } else {
                tab = 5; debtFromHome = false;
                sub = (System.currentTimeMillis() - lastMoreLeftAt <= PAGE_RESUME_MS) ? lastMoreSub : null;
            }
            render();
        });
        View[] pillBtns = {hFilter, hSearchBtn, hTxBtn, hMoreBtn};
        for (int pi = 0; pi < pillBtns.length; pi++) {
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(30), dp(30));
            pLp.setMargins(dp(pi == 0 ? 0 : 2), 0, dp(pi == pillBtns.length - 1 ? 0 : 2), 0);
            hdPill.addView(pillBtns[pi], pLp);
        }

        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(32), dp(32));
        bLp.setMargins(0, 0, dp(6), 0);
        hdNormal.addView(hBack, bLp);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, -2, 1); tLp.setMargins(dp(2), 0, dp(6), 0);
        hdNormal.addView(hTitle, tLp);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        uLp.setMargins(0, 0, dp(2), 0);
        hdNormal.addView(hUndo, uLp);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        rLp.setMargins(0, 0, dp(6), 0);
        hdNormal.addView(hRedo, rLp);
        hdNormal.addView(hdPill, new LinearLayout.LayoutParams(-2, -2));

        hdSearch = new LinearLayout(this); hdSearch.setGravity(Gravity.CENTER_VERTICAL); hdSearch.setVisibility(View.GONE);
        View sBack = iconBtn(neoRes(R.drawable.ic_back, R.drawable.ic_neo_back), x -> closeSearch());
        hSearch = edit("Search transactions, debts, goals, accounts…", InputType.TYPE_CLASS_TEXT);
        hSearch.setSingleLine(true); hSearch.setTextSize(14);
        hSearch.setBackground(neo() ? neoInset(24, true) : new InsetDrawable(fieldShape(24, true), 0, dp(2), 0, dp(2)));
        hSearch.setPadding(dp(14), 0, dp(14), 0);
        android.graphics.drawable.Drawable sIc = neo() ? neoShadowDrawable(R.drawable.ic_neo_search, GOLD) : getResources().getDrawable(R.drawable.ic_search).mutate(); if (!neo()) sIc.setTint(GOLD); sIc.setBounds(0, 0, dp(18), dp(18));
        hSearch.setCompoundDrawables(sIc, null, null, null); hSearch.setCompoundDrawablePadding(dp(8));
        hSearch.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        View sClear = iconBtn(neoRes(R.drawable.ic_close, R.drawable.ic_neo_close), x -> { if (hSearch.getText().length() > 0) { hSearch.setText(""); hSearch.requestFocus(); } else closeSearch(); });
        hSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence a, int b, int c, int d) {}
            public void onTextChanged(CharSequence a, int b, int c, int d) {}
            public void afterTextChanged(Editable e) { if (searchOpen) updateSearchOverlay(e.toString()); }
        });
        hSearch.setOnEditorActionListener((v, a, e) -> { updateSearchOverlay(hSearch.getText().toString()); return true; });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(dp(32), dp(32)); sbLp.setMargins(0, 0, dp(6), 0);
        hdSearch.addView(sBack, sbLp);
        hdSearch.addView(hSearch, new LinearLayout.LayoutParams(0, dp(40), 1));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(dp(32), dp(32)); scLp.setMargins(dp(6), 0, 0, 0);
        hdSearch.addView(sClear, scLp);

        hd.addView(hdNormal, new LinearLayout.LayoutParams(-1, -2));
        hd.addView(hdSearch, new LinearLayout.LayoutParams(-1, -2));
        View hdSep = new View(this); hdSep.setBackgroundColor(neo() ? (LIGHT ? 0x33A3B1C6 : 0x22000000) : LIGHT ? 0x187C3AED : 0x1FFFFFFF);
        root.addView(hd, new LinearLayout.LayoutParams(-1, -2));
        root.addView(hdSep, new LinearLayout.LayoutParams(-1, dp(1)));

        // Content stack below sticky header: main area + touch-blocking search overlay
        FrameLayout contentStack = new FrameLayout(this);
        contentStack.setClipChildren(true); contentStack.setClipToPadding(true);

        LinearLayout mainArea = new LinearLayout(this);
        mainArea.setOrientation(LinearLayout.VERTICAL);
        mainArea.setClipChildren(true); mainArea.setClipToPadding(true);
        scroll = new ScrollView(this); scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipChildren(true); scroll.setClipToPadding(false);
        body = RELIEF2 ? new ReliefHostLinearLayout(this) : new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(RELIEF ? (RELIEF2 ? 16 : 10) : 16), dp(RELIEF2 ? 18 : (RELIEF ? 4 : 8)), dp(RELIEF ? (RELIEF2 ? 16 : 10) : 16), dp(RELIEF2 ? 26 : (RELIEF ? 18 : 20)));
        body.setClipChildren(!neo()); body.setClipToPadding(!neo());
        scroll.addView(body); scroll.setFocusableInTouchMode(true);
        scroll.setDescendantFocusability(android.view.ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        attachSwipeUpHideKeyboard(scroll);
        mainArea.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = new LinearLayout(this); nav.setPadding(dp(5), dp(5), dp(5), dp(5)); nav.setClipChildren(!neo());
        if ("liquid".equals(THEME)) {
            nav.setBackground(liquidGlassDrawable(26, true, true));
            glowViews.add(nav);
        } else if ("aurora".equals(THEME)) {
            nav.setBackground(auroraGlass(26, true, true));
        } else if (neo()) {
            nav.setBackground(RELIEF ? (RELIEF2 ? neoRaisedTier25D(28, 2) : neoRaised25D(28, false)) : neoRaised(28, false));
            nav.setPadding(dp(RELIEF ? 14 : 10), dp(RELIEF ? 11 : 9), dp(RELIEF ? 14 : 10), dp(RELIEF ? 11 : 9));
        } else {
            GradientDrawable ng = new GradientDrawable(GradientDrawable.Orientation.TL_BR, LIGHT ? new int[]{0xF9FFFFFF, 0xF7F3EEFF} : new int[]{0xF90B0B10, 0xF9050508});
            ng.setCornerRadius(dp(26)); ng.setStroke(dp(1), LIGHT ? 0x20000000 : 0xFF262634); nav.setBackground(ng);
        }
        if (!neo()) shadow(nav, LIGHT ? 10 : 14, LIGHT ? 0xFF2B3A8F : 0xFF000000);
        String[] names = {"Home", "Budgets", "Insights", "Profile"};
        int[] icons = neo() ? new int[]{R.drawable.ic_neo_home, R.drawable.ic_neo_budget, R.drawable.ic_neo_chart, R.drawable.ic_neo_profile} : new int[]{R.drawable.ic_home, R.drawable.ic_budget, R.drawable.ic_chart, R.drawable.ic_profile};
        for (int i = 0; i < 4; i++) {
            final int t = i;
            LinearLayout it = new LinearLayout(this); it.setOrientation(LinearLayout.VERTICAL); it.setGravity(Gravity.CENTER); it.setPadding(0, dp(7), 0, dp(7));
            ImageView ic = new ImageView(this); ic.setImageResource(icons[i]);
            TextView v = tv(names[i], 11, DIM); v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setIncludeFontPadding(false); v.setTypeface(RELIEF2 ? AppFont.get(this, AppFont.MEDIUM) : fontSemi()); v.setEllipsize(android.text.TextUtils.TruncateAt.END); v.setPadding(0, dp(3), 0, 0);
            it.addView(ic, new LinearLayout.LayoutParams(dp(20), dp(20))); it.addView(v, new LinearLayout.LayoutParams(-2, -2));
            it.setOnClickListener(x -> {
                long now = System.currentTimeMillis();
                if (t == tab && !debtFromHome && sub == null) return;
                saveTabLeaveState();
                if (t == 0 && (now - lastHomeLeftAt <= PAGE_RESUME_MS) && lastHomeSub != null) {
                    tab = 5; sub = lastHomeSub; debtFromHome = true; debtKindFilter = lastHomeDebtFilter;
                } else if (t == 1 && (now - lastBudLeftAt <= PAGE_RESUME_MS)) {
                    tab = 1; budSubTab = lastBudSubTab; sub = lastBudSub; debtFromHome = false;
                } else {
                    tab = t; sub = null; debtFromHome = false;
                }
                render();
            });
            press(it); navIc[i] = ic; navTx[i] = v; navItem[i] = it;
            nav.addView(it, new LinearLayout.LayoutParams(0, -2, 1));
        }
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(-1, -2);
        navLp.setMargins(dp(RELIEF2 ? 16 : (RELIEF ? 8 : 14)), dp(RELIEF2 ? 12 : (RELIEF ? 4 : 6)), dp(RELIEF2 ? 16 : (RELIEF ? 8 : 14)), dp(RELIEF2 ? 18 : (RELIEF ? 8 : 10)));
        if (RELIEF2) {
            ReliefHostFrameLayout navHost = new ReliefHostFrameLayout(this);
            navHost.addView(nav, navLp);
            mainArea.addView(navHost, new LinearLayout.LayoutParams(-1, -2));
        } else {
            mainArea.addView(nav, navLp);
        }
        contentStack.addView(mainArea, new FrameLayout.LayoutParams(-1, -1));

        // Theme 4 (Soft Ledger): scroll-aware compact top-left '+' button for Budgets & Savings
        if (NEO3) {
            budScrollFab = new TextView(this);
            budScrollFab.setText("+");
            budScrollFab.setTextSize(22);
            budScrollFab.setTextColor(LIGHT ? 0xFF2E46BD : 0xFFB5C2FF);
            budScrollFab.setTypeface(AppFont.display(this, AppFont.BOLD));
            budScrollFab.setGravity(Gravity.CENTER);
            budScrollFab.setIncludeFontPadding(false);
            budScrollFab.setContentDescription("Add");
            budScrollFab.setBackground(neoRipple(18, GOLD, neoRaisedTier(18, 1)));
            press(budScrollFab);
            budScrollFab.setOnClickListener(x -> {
                if (tab == 1 && sub == null) {
                    if (budSubTab == 1) goalDialog(-1);
                    else budDialog(-1, 0, 0, db.get("disp", "INR"));
                }
            });
            budScrollFab.setVisibility(View.GONE);
            budScrollFab.setAlpha(0f);
            budScrollFab.setTranslationY(-dp(10));
            FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.TOP | Gravity.START);
            fabLp.setMargins(dp(16), dp(12), 0, 0);
            contentStack.addView(budScrollFab, fabLp);
            final boolean[] fabShown = {false};
            scroll.setOnScrollChangeListener((v, sx, sy, osx, osy) -> {
                if (budScrollFab == null) return;
                boolean want = (tab == 1 && sub == null && sy > dp(52));
                if (want == fabShown[0]) return;
                fabShown[0] = want;
                budScrollFab.animate().cancel();
                if (want) {
                    budScrollFab.setContentDescription(budSubTab == 1 ? "Add goal" : "Add budget");
                    budScrollFab.setVisibility(View.VISIBLE);
                    budScrollFab.animate().alpha(1f).translationY(0f).setDuration(reducedMotion() ? 0 : SL_DUR_FAST).setInterpolator(SL_EASE).start();
                } else {
                    budScrollFab.animate().alpha(0f).translationY(-dp(10)).setDuration(reducedMotion() ? 0 : SL_DUR_FAST).setInterpolator(SL_EASE).withEndAction(() -> {
                        if (!fabShown[0] && budScrollFab != null) budScrollFab.setVisibility(View.GONE);
                    }).start();
                }
            });
        }

        // Touch-blocking full-screen search overlay (covers scroll + nav so underlying UI never interacts)
        searchOverlay = new FrameLayout(this);
        searchOverlay.setBackgroundColor(BG);
        searchOverlay.setClickable(true); searchOverlay.setFocusable(true);
        searchOverlay.setVisibility(View.GONE);
        ScrollView searchScroll = new ScrollView(this); searchScroll.setVerticalScrollBarEnabled(false);
        searchResults = new LinearLayout(this); searchResults.setOrientation(LinearLayout.VERTICAL);
        searchResults.setPadding(dp(16), dp(10), dp(16), dp(28));
        searchScroll.addView(searchResults);
        searchOverlay.addView(searchScroll, new FrameLayout.LayoutParams(-1, -1));
        contentStack.addView(searchOverlay, new FrameLayout.LayoutParams(-1, -1));

        root.addView(contentStack, new LinearLayout.LayoutParams(-1, 0, 1));
        frame = new FrameLayout(this); frame.setBackgroundColor(BG); frame.addView(root, new FrameLayout.LayoutParams(-1, -1));
        setContentView(frame);
        render();
        startGlowAnim();
        if (Security.hasPin(this) && !skipLockOnce) showLock(); else { autoBackupIfDue(false); if (!skipLockOnce) checkStartupBackupPrompt(); }
        skipLockOnce = false;
    }

    String pageKey() {
        if (tab == 1) return "1:" + budSubTab + ":" + nz(sub, "") + ("goald".equals(sub) ? ":" + goalId : "");
        if ("goald".equals(sub)) return tab + ":goald:" + goalId;
        if ("debtd".equals(sub)) return tab + ":debtd:" + debtId;
        return tab + ":" + nz(sub, "");
    }
    void saveTabLeaveState() {
        long now = System.currentTimeMillis();
        if (tab == 5 && debtFromHome) {
            lastHomeSub = sub; lastHomeDebtFilter = debtKindFilter; lastHomeLeftAt = now;
        } else if (tab == 5) {
            lastMoreSub = sub; lastMoreLeftAt = now;
        } else if (tab == 1) {
            lastBudSub = sub; lastBudSubTab = budSubTab; lastBudLeftAt = now;
        } else if (tab == 0) {
            lastHomeSub = null; lastHomeLeftAt = now;
        }
    }

    void openSearch() {
        searchOpen = true;
        hdNormal.setVisibility(View.GONE);
        hdSearch.setVisibility(View.VISIBLE);
        searchOverlay.setVisibility(View.VISIBLE);
        String saved = pageSearch.get(pageKey());
        hSearch.setText(saved == null ? "" : saved);
        if (hSearch.getText().length() > 0) hSearch.setSelection(hSearch.getText().length());
        updateSearchOverlay(hSearch.getText().toString());
        hSearch.requestFocus();
        hSearch.post(() -> {
            android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (im != null) im.showSoftInput(hSearch, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        });
    }

    void closeSearch() {
        searchOpen = false;
        pageSearch.remove(pageKey());
        hSearch.setText("");
        hdSearch.setVisibility(View.GONE);
        hdNormal.setVisibility(View.VISIBLE);
        searchOverlay.setVisibility(View.GONE);
        searchResults.removeAllViews();
        scroll.requestFocus();
        android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(hSearch.getWindowToken(), 0);
    }

    long lastHomeBackMs = 0L;
    @Override public void onBackPressed() {
        if (!goBack()) {
            long now = System.currentTimeMillis();
            if (now - lastHomeBackMs < 2200L) {
                finish();
            } else {
                lastHomeBackMs = now;
                toast("Press back once more to exit");
            }
        }
    }
    GestureDetector swipe;
    View activeChartArea = null;
    View activeDockScroll = null;
    Charts.Bar3D activeBar3D = null;
    LinearLayout activeInsDetailCard = null;
    boolean touchStartedInChart = false;
    float chartTapDownX = 0f, chartTapDownY = 0f;
    boolean debtOutsideDown = false, debtOutsideMoved = false;
    float debtDownX = 0f, debtDownY = 0f;
    boolean isTouchInView(View v, MotionEvent ev) {
        if (v == null || !v.isAttachedToWindow()) return false;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        float rx = ev.getRawX(), ry = ev.getRawY();
        return rx >= loc[0] && rx <= loc[0] + v.getWidth()
                && ry >= loc[1] && ry <= loc[1] + v.getHeight();
    }
    boolean isTouchInChartArea(MotionEvent ev) {
        return isTouchInView(activeChartArea, ev) || isTouchInView(activeDockScroll, ev);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent ev) {
        handleKeyboardTouch(getWindow().getDecorView(), getCurrentFocus(), ev);
        int act = ev.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_UP) {
        }
        if (act == MotionEvent.ACTION_DOWN) {
            debtOutsideDown = false;
            debtOutsideMoved = false;
            if (activeDebtBox != null && activeDebtCollapse != null) {
                int[] loc = new int[2];
                activeDebtBox.getLocationOnScreen(loc);
                float x = ev.getRawX(), y = ev.getRawY();
                if (x < loc[0] || x > loc[0] + activeDebtBox.getWidth() || y < loc[1] || y > loc[1] + activeDebtBox.getHeight()) {
                    debtOutsideDown = true;
                    debtDownX = x;
                    debtDownY = y;
                }
            }
        } else if (act == MotionEvent.ACTION_MOVE && debtOutsideDown) {
            if (Math.hypot(ev.getRawX() - debtDownX, ev.getRawY() - debtDownY) > dp(10)) {
                debtOutsideMoved = true;
            }
        } else if ((act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) && debtOutsideDown) {
            boolean wasTap = (act == MotionEvent.ACTION_UP) && !debtOutsideMoved;
            debtOutsideDown = false;
            debtOutsideMoved = false;
            if (wasTap && activeDebtBox != null && activeDebtCollapse != null) {
                activeDebtCollapse.run();
                MotionEvent cancel = MotionEvent.obtain(ev);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);
                cancel.recycle();
                return true;
            }
        }
        if (swipe == null) swipe = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null || b == null || lockView != null || searchOpen || sub != null || tab > 3 || getCurrentFocus() instanceof EditText) return false;
                float dx = b.getX() - a.getX(), dy = b.getY() - a.getY();
                if (Math.abs(dx) < dp(90) || Math.abs(dx) < Math.abs(dy) * 2f || Math.abs(vx) < dp(300)) return false;
                int nt = dx < 0 ? tab + 1 : tab - 1;
                if (nt < 0 || nt > 3) return false;
                tab = nt; sub = null; debtFromHome = false; render(); return true;
            }
        });
        if (act == MotionEvent.ACTION_DOWN) {
            touchStartedInChart = isTouchInChartArea(ev);
            chartTapDownX = ev.getRawX();
            chartTapDownY = ev.getRawY();
        }
        if (!touchStartedInChart) {
            swipe.onTouchEvent(ev);
        }
        if (act == MotionEvent.ACTION_UP) {
            if (activeBar3D != null && activeBar3D.isAttachedToWindow()
                    && Math.hypot(ev.getRawX() - chartTapDownX, ev.getRawY() - chartTapDownY) < dp(10)) {
                int[] bloc = new int[2];
                activeBar3D.getLocationOnScreen(bloc);
                float rx = ev.getRawX(), ry = ev.getRawY();
                boolean inBarView = rx >= bloc[0] && rx <= bloc[0] + activeBar3D.getWidth()
                        && ry >= bloc[1] && ry <= bloc[1] + activeBar3D.getHeight();
                if (!inBarView) {
                    activeBar3D.clearSelection();
                }
            }
            touchStartedInChart = false;
        } else if (act == MotionEvent.ACTION_CANCEL) {
            touchStartedInChart = false;
        }
        return super.dispatchTouchEvent(ev);
    }
    boolean goBack() {
        if (searchOpen) { closeSearch(); return true; }
        if (tab == 1 && budSubTab == 0 && "budhist".equals(sub)) {
            sub = null; render(); return true;
        }
        if (tab == 1 && budSubTab == 1) {
            if ("goalhist".equals(sub) || "goald".equals(sub)) sub = null;
            else budSubTab = 0;
            render(); return true;
        }
        if (tab == 4) { saveTabLeaveState(); tab = 0; sub = null; render(); return true; }
        if (tab == 5) {
            if (sub != null) {
                saveTabLeaveState();
                if (sub.equals("debt") && debtFromHome) { debtFromHome = false; tab = 0; sub = null; debtKindFilter = null; }
                else if (sub.equals("debtd")) sub = "debt";
                else if (sub.equals("goald") || sub.equals("goalhist")) sub = (tab == 1 ? null : "goal");
                else sub = null;
                render(); return true;
            }
            saveTabLeaveState(); tab = 0; render(); return true;
        }
        if (tab > 0 && tab <= 3) {
            saveTabLeaveState();
            tab = tab - 1;
            sub = null;
            debtFromHome = false;
            render();
            return true;
        }
        return false;
    }

    void render() {
        activeChartArea = null;
        activeBar3D = null;
        activeInsDetailCard = null;
        activeDebtBox = null; activeDebtCollapse = null;
        if (budScrollFab != null) { budScrollFab.animate().cancel(); budScrollFab.setVisibility(View.GONE); budScrollFab.setAlpha(0f); budScrollFab.setTranslationY(-dp(10)); }
        if (searchOpen) closeSearch();
        glowViews.clear();
        if (nav != null) glowViews.add(nav);
        if (lastRenderedKey != null && !lastRenderedKey.isEmpty() && scroll != null) {
            pageScrollY.put(lastRenderedKey, scroll.getScrollY());
            pageLeftAt.put(lastRenderedKey, System.currentTimeMillis());
        }
        body.removeAllViews(); undoBar();
        updateNav();
        if (tab == 0) home();
        else if (tab == 1) budPage();
        else if (tab == 2) repPage();
        else if (tab == 3) accPage();
        else if (tab == 4) txPage();
        else if (sub == null) more();
        else if (sub.equals("cat")) catPage();
        else if (sub.equals("acc")) accountsManagePage();
        else if (sub.equals("bin")) binPage();
        else if (sub.equals("rec")) recPage();
        else if (sub.equals("upi")) upiPage();
        else if (sub.equals("bak")) bakPage();
        else if (sub.equals("debt")) debtPage();
        else if (sub.equals("debtd")) debtDetail();
        else if (sub.equals("goal")) goalPage();
        else if (sub.equals("goald")) goalDetail();
        else if (sub.equals("goalhist")) goalHistoryPage();
        else if (sub.equals("budhist")) budgetHistoryPage();
        else if (sub.equals("cal")) calPage();
        else if (sub.equals("sec")) secPage();
        else if (sub.equals("exp")) expPage();
        else if (sub.equals("rates")) ratesPage();
        else logPage();
        String curKey = pageKey();
        if (!curKey.equals(lastRenderedKey)) {
            Long leftAt = pageLeftAt.get(curKey);
            Integer savedY = pageScrollY.get(curKey);
            if (leftAt != null && savedY != null && (System.currentTimeMillis() - leftAt) <= PAGE_RESUME_MS) {
                final int ty = savedY;
                scroll.post(() -> scroll.scrollTo(0, ty));
            } else {
                scroll.scrollTo(0, 0);
            }
            if (hTitle != null) {
                hTitle.setAlpha(0.35f); hTitle.setTranslationY(dp(4));
                hTitle.animate().alpha(1f).translationY(0f).setDuration(190).setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f)).start();
            }
            animateIn(); lastRenderedKey = curKey;
        }
        if (RELIEF2 && body != null) { body.invalidate(); body.post(() -> { if (body != null) body.invalidate(); }); }
        View curFocus = getCurrentFocus();
        if (curFocus != null && curFocus != scroll) curFocus.clearFocus();
        scroll.requestFocus();
        android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(scroll.getWindowToken(), 0);
    }

    // ---------- UI helpers ----------
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
    String nz(String s, String d) { return s == null || s.isEmpty() ? d : s; }
    void neoText(TextView t, float sp, int color) {
        if (!neo() || t == null) return;
        t.setFontFeatureSettings("tnum");
        if (RELIEF) {
            // Soft Relief and Soft Relief 2 handle depth themselves; never layer the platform text shadow on top.
            t.setShadowLayer(0f, 0f, 0f, 0);
            return;
        }
        int lum = (int) (0.299f * android.graphics.Color.red(color) + 0.587f * android.graphics.Color.green(color) + 0.114f * android.graphics.Color.blue(color));
        boolean isLightText = android.graphics.Color.alpha(color) > 64 && lum > 185;
        if (LIGHT) {
            if (isLightText) {
                t.setShadowLayer(dpf(sp >= 20 ? 3.5f : 2.0f), 0f, dpf(sp >= 20 ? 1.5f : 1.0f), 0x4C0A1436);
            } else {
                t.setShadowLayer(dpf(sp >= 20 ? 1.1f : 0.8f), dpf(0.35f), dpf(sp >= 20 ? 1.15f : 0.9f), sp >= 20 ? 0xF0FFFFFF : 0xDCFFFFFF);
            }
        } else {
            t.setShadowLayer(dpf(sp >= 20 ? 2.4f : 1.5f), dpf(0.4f), dpf(sp >= 20 ? 1.3f : 1.0f), 0xD805070B);
        }
    }
    TextView tv(String s, int sp, int color) {
        TextView t = RELIEF2 ? new DepthText(this) : new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        if (neo()) {
            if (RELIEF2) {
                if (sp >= 20) { t.setTypeface(AppFont.get(this, AppFont.BOLD)); t.setLetterSpacing(-0.02f); }
                else if (sp >= 15) { t.setTypeface(AppFont.get(this, AppFont.SEMIBOLD)); t.setLetterSpacing(-0.004f); }
                else if (sp >= 12) { t.setTypeface(AppFont.get(this, AppFont.SEMIBOLD)); t.setLetterSpacing(0f); }
                else { t.setTypeface(AppFont.get(this, AppFont.MEDIUM)); t.setLetterSpacing(0.008f); }
            } else {
                if (sp >= 20) { t.setTypeface(fontBold()); t.setLetterSpacing(-0.015f); }
                else if (sp >= 13) { t.setTypeface(fontSemi()); t.setLetterSpacing(0.005f); }
                else { t.setTypeface(Typeface.create(RELIEF ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL)); t.setLetterSpacing(0.015f); }
            }
            neoText(t, sp, color);
        }
        return t;
    }
    void h(String s) { if (hTitle != null) hTitle.setText(s.toUpperCase(Locale.getDefault())); }

    void updateSearchOverlay(String rawQ) {
        searchResults.removeAllViews();
        String q = rawQ == null ? "" : rawQ.trim();
        if (q.isEmpty()) {
            pageSearch.remove(pageKey());
            String scopeLabel = tab == 1 ? "budgets" : (tab == 2 ? "categories & payment methods" : (tab == 3 ? "accounts" : (tab == 4 ? "transactions" : ("upi".equals(sub) ? "UPI records" : ("debt".equals(sub) || "debtd".equals(sub) ? "debts" : ("goal".equals(sub) || "goald".equals(sub) ? "saving goals" : ("cat".equals(sub) ? "categories" : ("rec".equals(sub) ? "recurring items" : "this page"))))))));
            LinearLayout hint = card();
            TextView ht = tv("Type to search " + scopeLabel + ".", 14, DIM);
            ht.setGravity(Gravity.CENTER); ht.setPadding(dp(8), dp(14), dp(8), dp(14));
            hint.addView(ht); searchResults.addView(hint);
            return;
        }
        pageSearch.put(pageKey(), q);
        String like = "%" + q + "%";
        int totalFound = 0;
        boolean searchAll = (tab == 0 || (tab == 5 && sub == null));
        boolean doTx = searchAll || tab == 4;
        boolean doDebt = searchAll || (tab == 5 && ("debt".equals(sub) || "debtd".equals(sub)));
        boolean doGoal = searchAll || (tab == 5 && ("goal".equals(sub) || "goald".equals(sub)));
        boolean doAcc = (tab == 3);
        boolean doUpi = searchAll || (tab == 5 && "upi".equals(sub));

        if (tab == 1) {
            Cursor bc = db.budgets();
            LinearLayout cd = card(); cd.addView(tv("Budgets", 13, GOLD));
            int bn = 0;
            while (bc.moveToNext()) {
                String nm = bc.isNull(4) ? "Overall" : bc.getString(4);
                if (nm.toLowerCase(Locale.getDefault()).contains(q.toLowerCase(Locale.getDefault()))) {
                    final long bid = bc.getLong(0), bcat = bc.isNull(1) ? 0 : bc.getLong(1), bamt = bc.getLong(2);
                    final String bcur = bc.getString(3);
                    LinearLayout r = row(nm, Db.fmt(bamt, bcur), GOLD);
                    r.setOnClickListener(x -> { closeSearch(); budDialog(bid, bcat, bamt, bcur); });
                    cd.addView(r); bn++; totalFound++;
                }
            }
            bc.close();
            if (bn > 0) searchResults.addView(cd);
        }

        if (tab == 2 || (tab == 5 && "cat".equals(sub))) {
            Cursor cc = db.catList();
            LinearLayout cd = card(); cd.addView(tv("Categories", 13, GOLD));
            int cn = 0;
            while (cc.moveToNext()) {
                String nm = cc.getString(1), ty = cc.getString(2);
                if (nm.toLowerCase(Locale.getDefault()).contains(q.toLowerCase(Locale.getDefault()))) {
                    final long cid = cc.getLong(0);
                    LinearLayout r = row(nm, cap(ty), ty.equals("INCOME") ? GREEN : RED);
                    r.setOnClickListener(x -> { closeSearch(); catDialog(cid, nm, ty); });
                    cd.addView(r); cn++; totalFound++;
                }
            }
            cc.close();
            if (cn > 0) searchResults.addView(cd);
        }

        if (tab == 5 && "rec".equals(sub)) {
            Cursor rc = db.recList();
            LinearLayout cd = card(); cd.addView(tv("Recurring", 13, GOLD));
            int rn = 0;
            while (rc.moveToNext()) {
                String nm = nz(Db.s(rc, "note"), nz(Db.s(rc, "cat"), "Recurring"));
                if (nm.toLowerCase(Locale.getDefault()).contains(q.toLowerCase(Locale.getDefault()))) {
                    final long rid = Db.l(rc, "id");
                    LinearLayout r = row(nm, Db.fmt(Db.l(rc, "amount"), Db.s(rc, "cur")), Db.s(rc, "kind").equals("INCOME") ? GREEN : RED);
                    r.setOnClickListener(x -> { closeSearch(); recDialog(rid); });
                    cd.addView(r); rn++; totalFound++;
                }
            }
            rc.close();
            if (rn > 0) searchResults.addView(cd);
        }

        // 1. Transactions
        Cursor tc = doTx ? db.txList(q, null, false, 20) : null;
        if (tc != null) {
        if (tc.getCount() > 0) {
            LinearLayout cd = card(); cd.addView(tv("Transactions", 13, GOLD));
            while (tc.moveToNext()) {
                final long txId = Db.l(tc, "id");
                View r = txRow(tc, false);
                r.setOnClickListener(x -> { closeSearch(); tab = 4; sub = null; render(); txActions(txId, false); });
                cd.addView(r); totalFound++;
            }
            searchResults.addView(cd);
        }
        tc.close(); }

        // 2. Debts (Money Lent & Borrowed)
        Cursor dc = doDebt ? db.getReadableDatabase().rawQuery(Db.DSQL + "WHERE d.deleted=0 AND (d.person LIKE ? OR d.note LIKE ?) ORDER BY d.ts DESC LIMIT 15", new String[]{like, like}) : null;
        if (dc != null) {
        if (dc.getCount() > 0) {
            LinearLayout cd = card(); cd.addView(tv("Debts (Lent & Borrowed)", 13, GOLD));
            while (dc.moveToNext()) {
                final long id = Db.l(dc, "id"), amt = Db.l(dc, "amount"), rp = Db.l(dc, "repaid");
                final String kind = Db.s(dc, "kind"), cur = Db.s(dc, "currency"), person = Db.s(dc, "person");
                LinearLayout r = row(person + " · " + (kind.equals("LENT") ? "Lent" : "Borrowed"), Db.fmt(amt - rp, cur) + " left", kind.equals("LENT") ? GREEN : RED);
                r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(x -> { closeSearch(); debtId = id; tab = 5; sub = "debtd"; render(); });
                cd.addView(r); totalFound++;
            }
            searchResults.addView(cd);
        }
        dc.close(); }

        // 3. Savings Goals
        Cursor gc = doGoal ? db.getReadableDatabase().rawQuery(Db.GSQL + "WHERE g.deleted=0 AND (g.name LIKE ? OR g.note LIKE ?) ORDER BY g.id DESC LIMIT 15", new String[]{like, like}) : null;
        if (gc != null) {
        if (gc.getCount() > 0) {
            LinearLayout cd = card(); cd.addView(tv("Saving Goals", 13, GOLD));
            while (gc.moveToNext()) {
                final long id = Db.l(gc, "id"), sv = Db.l(gc, "saved"), tg = Db.l(gc, "target");
                String cur = Db.s(gc, "currency");
                LinearLayout r = row(Db.s(gc, "name"), Db.fmt(sv, cur) + " / " + Db.fmt(tg, cur), GREEN);
                r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(x -> { closeSearch(); goalId = id; tab = 5; sub = "goald"; render(); });
                cd.addView(r); totalFound++;
            }
            searchResults.addView(cd);
        }
        gc.close(); }

        // 4. Accounts
        Cursor ac = doAcc ? db.getReadableDatabase().rawQuery("SELECT id,name,currency FROM accounts WHERE name LIKE ? ORDER BY name LIMIT 15", new String[]{like}) : null;
        if (ac != null) {
        if (ac.getCount() > 0) {
            LinearLayout cd = card(); cd.addView(tv("Accounts", 13, GOLD));
            while (ac.moveToNext()) {
                final long id = ac.getLong(0); long bal = db.balance(id);
                LinearLayout r = row(ac.getString(1), Db.fmt(bal, ac.getString(2)), bal >= 0 ? GREEN : RED);
                r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(x -> { closeSearch(); tab = 3; sub = null; render(); accDialog(id); });
                cd.addView(r); totalFound++;
            }
            searchResults.addView(cd);
        }
        ac.close(); }

        // 5. UPI Records
        Cursor uc = doUpi ? db.upiList(q, null) : null;
        if (uc != null) {
        if (uc.getCount() > 0) {
            LinearLayout cd = card(); cd.addView(tv("UPI Records", 13, GOLD));
            int n = 0;
            while (uc.moveToNext() && n < 15) {
                final long id = Db.l(uc, "id");
                View r = upiRow(uc);
                r.setOnClickListener(x -> { closeSearch(); tab = 5; sub = "upi"; render(); upiMenu(id); });
                cd.addView(r); totalFound++; n++;
            }
            searchResults.addView(cd);
        }
        uc.close(); }

        if (totalFound == 0) {
            LinearLayout empty = card();
            TextView et = tv("No matching records found for \"" + q + "\".", 14, DIM);
            et.setGravity(Gravity.CENTER); et.setPadding(dp(8), dp(14), dp(8), dp(14));
            empty.addView(et); searchResults.addView(empty);
        }
    }

    // ----- modern look helpers: rounded shapes, tints, shadows, press feedback -----
    int tint(int c, int a) { return (a << 24) | (c & 0xFFFFFF); }
    GradientDrawable rr(int color, int rDp) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(rDp)); return g; }
    void shadow(View v, int elevDp, int color) {
        // Soft Relief 2 draws its own rounded shadows. A system elevation shadow would draw a grey
        // silhouette behind the transparent relief faces and clip to straight edges, so switch it off.
        if (RELIEF2) { v.setElevation(0f); v.setTranslationZ(0f); return; }
        v.setElevation(dp(elevDp));
        if (android.os.Build.VERSION.SDK_INT >= 28) { v.setOutlineAmbientShadowColor(color); v.setOutlineSpotShadowColor(color); }
    }
    /** Gives a view a rounded outline so a system elevation shadow follows the corners and not a square box. */
    void roundOutline(final View v, final float radiusPx) {
        v.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override public void getOutline(View view, android.graphics.Outline outline) {
                if (view.getWidth() > 0 && view.getHeight() > 0) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
                }
            }
        });
    }
    android.graphics.drawable.Drawable ripple(int rippleColor, android.graphics.drawable.Drawable content, int rDp) {
        android.graphics.drawable.RippleDrawable rd = new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(rippleColor), content, rr(0xFF000000, rDp));
        ReliefSpec sp = reliefSpecOf(content);
        if (sp != null) RELIEF_SPEC.put(rd, sp);
        return rd;
    }
    android.graphics.drawable.Drawable neoRipple(int rDp, int accent, android.graphics.drawable.Drawable content) {
        android.graphics.drawable.Drawable mask = new InsetDrawable(rr(0xFF000000, rDp), dp(4)) {
            @Override public boolean getPadding(android.graphics.Rect padding) { return false; }
        };
        android.graphics.drawable.RippleDrawable rd = new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(tint(RELIEF ? GOLD : accent, LIGHT ? 0x22 : 0x30)),
                content,
                mask) {
            @Override public boolean getPadding(android.graphics.Rect padding) { return false; }
        };
        Boolean s = reliefSurfaceState(content);
        if (s != null) RELIEF_DRAWABLE_SUNKEN.put(rd, s);
        ReliefSpec sp = reliefSpecOf(content);
        if (sp != null) RELIEF_SPEC.put(rd, sp);
        return rd;
    }
    android.graphics.drawable.Drawable rowRipple() {
        return new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(tint(TXT, 0x16)), null, new android.graphics.drawable.ColorDrawable(0xFF000000));
    }
    final java.util.WeakHashMap<View, float[]> lastTouchPt = new java.util.WeakHashMap<>();
    void press(View v) {
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked();
            boolean isTouch = e.getToolType(0) != MotionEvent.TOOL_TYPE_MOUSE
                    && !e.isFromSource(android.view.InputDevice.SOURCE_MOUSE);
            if (a == MotionEvent.ACTION_DOWN) {
                if (isTouch) lastTouchPt.put(x, new float[]{e.getX(), e.getY()});
                else lastTouchPt.remove(x);
                x.animate().cancel();
                float downScale = NEO3 ? 0.98f : (RELIEF2 ? 0.975f : 0.962f);
                long downDur = (NEO3 && reducedMotion()) ? 1 : (NEO3 ? 90 : (RELIEF2 ? 85 : 70));
                android.view.ViewPropertyAnimator paDown = x.animate().scaleX(downScale).scaleY(downScale)
                        .setDuration(downDur).setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(1.5f));
                if (RELIEF2) paDown.setUpdateListener(va -> { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); });
                paDown.start();
                if (RELIEF2) { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); }
                x.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            } else if (a == MotionEvent.ACTION_UP) {
                if (isTouch && e.getX() >= 0 && e.getX() <= x.getWidth() && e.getY() >= 0 && e.getY() <= x.getHeight()) {
                    lastTouchPt.put(x, new float[]{e.getX(), e.getY()});
                    x.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
                } else {
                    lastTouchPt.remove(x);
                }
                x.animate().cancel();
                long upDur = (NEO3 && reducedMotion()) ? 1 : (NEO3 ? SL_DUR_FAST : (RELIEF2 ? 270 : 240));
                android.view.animation.Interpolator upInterp = NEO3 ? SL_EASE : new android.view.animation.OvershootInterpolator(RELIEF2 ? 2.2f : 1.9f);
                android.view.ViewPropertyAnimator paUp = x.animate().scaleX(1f).scaleY(1f)
                        .setDuration(upDur).setInterpolator(upInterp);
                if (RELIEF2) paUp.setUpdateListener(va -> { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); });
                paUp.start();
                if (RELIEF2) { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); }
            } else if (a == MotionEvent.ACTION_CANCEL) {
                lastTouchPt.remove(x);
                x.animate().cancel();
                android.view.ViewPropertyAnimator paCancel = x.animate().scaleX(1f).scaleY(1f)
                        .setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator());
                if (RELIEF2) paCancel.setUpdateListener(va -> { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); });
                paCancel.start();
                if (RELIEF2) { ReliefHost h = findReliefHostForView(x); if (h != null) h.invalidateReliefHost(); }
            }
            return false;
        });
    }
    GradientDrawable fieldShape(int rDp, boolean focused) {
        if (neo()) {
            GradientDrawable ng = rr(LIGHT ? (focused ? 0xFFDDE4EC : 0xFFE2E8EF) : (focused ? 0xFF171A21 : 0xFF1A1E26), rDp);
            ng.setStroke(dp(1), focused ? tint(GOLD, 0x99) : (LIGHT ? 0x44A3B1C6 : 0x440D1015));
            return ng;
        }
        int bg = LIGHT ? (focused ? 0xFFFFFFFF : 0xFFF3EEFF) : ("liquid".equals(THEME) ? (focused ? 0x3828224A : 0x241B1638) : ("aurora".equals(THEME) ? (focused ? 0xFF2A2F55 : 0xFF1B1F3A) : (focused ? 0xFF1A1A26 : 0xFF12121A)));
        int st = focused ? (LIGHT ? 0x997C3AED : ("liquid".equals(THEME) ? 0x8838BDF8 : ("aurora".equals(THEME) ? 0xCC9675FF : 0x88A855F7))) : (LIGHT ? 0x267C3AED : ("aurora".equals(THEME) ? 0x44536DFA : 0x1EFFFFFF));
        GradientDrawable g = rr(bg, rDp); g.setStroke(dp(1), st); return g;
    }
    Typeface fontBold() { return NEO3 ? AppFont.display(this, AppFont.BOLD) : (RELIEF2 ? AppFont.get(this, AppFont.BOLD) : Typeface.create("sans-serif-medium", Typeface.BOLD)); }
    Typeface fontSemi() { return NEO3 ? AppFont.body(this, AppFont.SEMIBOLD) : (RELIEF2 ? AppFont.get(this, AppFont.SEMIBOLD) : Typeface.create("sans-serif-medium", Typeface.NORMAL)); }
    Typeface medium() { return fontSemi(); }

    Button btn(String s, View.OnClickListener l) {
        boolean primary = s.startsWith("+ ") || s.equals("Unlock");
        Button b = RELIEF ? new ReliefButton(this) : new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(13); b.setTypeface(medium()); if (neo()) { b.setLetterSpacing(0.01f); neoText(b, 13, (primary && !RELIEF) ? 0xFFFFFFFF : TXT); }
        b.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{DIM, (primary && !RELIEF) ? 0xFFFFFFFF : TXT}));
        android.graphics.drawable.Drawable fill;
        if (primary) { GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{HERO2, HERO1}); g.setCornerRadius(dp(22)); fill = g; }
        else { GradientDrawable g = rr(LIGHT ? CARD2 : 0x1AFFFFFF, 22); g.setStroke(dp(1), LIGHT ? STROKE : 0x26FFFFFF); fill = g; }
        boolean neoSec = neo() && (!primary || RELIEF);
        if (neoSec) {
            int btnR = RELIEF2 ? 16 : 22;
            b.setBackground(neoRipple(btnR, GOLD, RELIEF ? reliefPressDrawable(btnR, 1, true) : neoRaised(22, true)));
        } else {
            b.setBackground(new InsetDrawable(ripple(tint(primary ? 0xFFFFFFFF : GOLD, 0x33), fill, 22), dp(3)));
        }
        b.setMinHeight(0); b.setMinimumHeight(dp(RELIEF ? 48 : (neoSec ? 50 : 44))); b.setPadding(dp(RELIEF ? 20 : 14), dp(RELIEF ? 13 : 8), dp(RELIEF ? 20 : 14), dp(RELIEF ? 13 : 8)); b.setStateListAnimator(null); press(b);
        if (RELIEF2) { LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2); blp.setMargins(0, dp(8), 0, dp(8)); b.setLayoutParams(blp); }
        if (primary && LIGHT && !RELIEF) shadow(b, 6, tint(HERO1, 0xFF));
        if (l != null) b.setOnClickListener(l); return b;
    }
    TextView label(String s) { TextView t = tv(s, 12, DIM); t.setTypeface(NEO3 ? AppFont.body(this, AppFont.SEMIBOLD) : medium()); t.setIncludeFontPadding(false); t.setPadding(dp(neo() ? 4 : 2), dp(NEO3 ? 12 : (RELIEF ? (RELIEF2 ? 14 : 9) : 14)), 0, dp(NEO3 ? 4 : (RELIEF ? (RELIEF2 ? 5 : 2) : 4))); return t; }
    EditText edit(String hint, int type) {
        EditText e = RELIEF ? new ReliefEditText(this) : new EditText(this); e.setHint(hint); e.setInputType(type); e.setTextColor(TXT); e.setHintTextColor(DIM); e.setTextSize(15); if (neo()) { e.setTypeface(RELIEF2 ? AppFont.get(this, AppFont.MEDIUM) : medium()); e.setLetterSpacing(0.005f); neoText(e, 15, TXT); }
        e.setGravity(Gravity.CENTER_VERTICAL);
        int fieldR = RELIEF2 ? 999 : 14;
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable() {
            @Override protected boolean onStateChange(int[] stateSet) {
                boolean ch = super.onStateChange(stateSet);
                if (RELIEF2) { ReliefHost h = findReliefHost(this); if (h != null) h.invalidateReliefHost(); }
                return ch;
            }
        };
        if (neo()) {
            sl.addState(new int[]{android.R.attr.state_focused}, neoInsetFocused(fieldR, true));
            sl.addState(new int[]{}, neoInset(fieldR, true));
        } else {
            sl.addState(new int[]{android.R.attr.state_focused}, fieldShape(fieldR, true)); sl.addState(new int[]{}, fieldShape(fieldR, false));
        }
        e.setBackground(new InsetDrawable(sl, 0, dp(4), 0, dp(4))); e.setPadding(dp(16), dp(14), dp(16), dp(14));
        if (RELIEF2) { LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2); elp.setMargins(0, 0, 0, dp(4)); e.setLayoutParams(elp); }
        return e;
    }

    EditText heroAmount(String hint, long amt) {
        EditText e = edit(hint, DEC);
        e.setTextSize(26);
        e.setTypeface(fontBold());
        e.setGravity(Gravity.CENTER);
        e.setPadding(dp(16), dp(14), dp(16), dp(14));
        if (amt > 0) e.setText(String.format(Locale.US, "%.2f", amt / 100.0));
        return e;
    }

    LinearLayout dateField(final long[] ts, final String emptyLabel, final boolean allowClear) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final Button b = btn(ts[0] > 0 ? df.format(new Date(ts[0])) : emptyLabel, null);
        b.setOnClickListener(x -> {
            if (ts[0] == 0) ts[0] = System.currentTimeMillis();
            pickDate(ts, b);
        });
        if (allowClear) b.setOnLongClickListener(x -> { ts[0] = 0; b.setText(emptyLabel); return true; });
        ImageButton pen = iconBtn(neoRes(R.drawable.ic_edit, R.drawable.ic_neo_edit), x -> manualDateDialog(ts, b, emptyLabel));
        pen.setBackground(RELIEF ? neoRipple(22, GOLD, reliefCirclePress(0)) : (neo() ? neoRaised(14, true) : fieldShape(14, false)));
        row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(44), dp(44));
        plp.setMargins(dp(6), 0, 0, 0);
        row.addView(pen, plp);
        return row;
    }

    void manualDateDialog(final long[] ts, final Button b, final String emptyLabel) {
        Calendar cur = Calendar.getInstance();
        if (ts[0] > 0) cur.setTimeInMillis(ts[0]);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText ed = edit("DD (1-31)", InputType.TYPE_CLASS_NUMBER); ed.setText("" + cur.get(Calendar.DAY_OF_MONTH));
        final EditText em = edit("MM (1-12)", InputType.TYPE_CLASS_NUMBER); em.setText("" + (cur.get(Calendar.MONTH) + 1));
        final EditText ey = edit("YYYY (e.g. 2026)", InputType.TYPE_CLASS_NUMBER); ey.setText("" + cur.get(Calendar.YEAR));
        LinearLayout row = new LinearLayout(this);
        row.addView(ed, w1()); row.addView(em, w1()); row.addView(ey, w1());
        f.addView(label("Day / Month / Year")); f.addView(row);
        new TB().setTitle("Enter date manually").setView(wrap(f)).setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", (d, w) -> {
                    try {
                        int dd = Integer.parseInt(ed.getText().toString().trim());
                        int mm = Integer.parseInt(em.getText().toString().trim());
                        int yy = Integer.parseInt(ey.getText().toString().trim());
                        if (dd < 1 || dd > 31 || mm < 1 || mm > 12 || yy < 1900 || yy > 2100) throw new NumberFormatException();
                        Calendar cal = Calendar.getInstance();
                        if (ts[0] > 0) cal.setTimeInMillis(ts[0]);
                        cal.setLenient(false);
                        cal.set(Calendar.YEAR, yy);
                        cal.set(Calendar.MONTH, mm - 1);
                        cal.set(Calendar.DAY_OF_MONTH, dd);
                        ts[0] = cal.getTimeInMillis();
                        b.setText(df.format(new Date(ts[0])));
                    } catch (Exception e) { toast("Enter a valid date"); }
                }).show();
    }

    LinearLayout pillSelector(final String[] options, final int[] sel, final int cols, final Runnable onChange) {
        return pillSelector(options, sel, cols, null, onChange);
    }

    LinearLayout pillSelector(final String[] options, final int[] sel, final int cols, final int[] accents, final Runnable onChange) {
        boolean segmented = (options.length <= 2 && cols == 2);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        if (segmented) {
            box.setPadding(dp(4), dp(4), dp(4), dp(4));
            if (neo()) {
                box.setBackground(neoInset(18, true));
            } else {
                GradientDrawable trackBg = rr(LIGHT ? 0xFFEDE9FE : ("liquid".equals(THEME) ? 0x33120D28 : 0xFF14141C), 18);
                trackBg.setStroke(dp(1), LIGHT ? 0x1F7C3AED : 0x1AFFFFFF);
                box.setBackground(trackBg);
            }
        } else {
            box.setPadding(0, dp(4), 0, dp(4));
        }
        final ArrayList<TextView> pills = new ArrayList<>();
        final Runnable refresh = () -> {
            for (int i = 0; i < pills.size(); i++) {
                boolean on = (i == sel[0]);
                TextView tvp = pills.get(i);
                int ac = (accents != null && i < accents.length) ? accents[i] : ("liquid".equals(THEME) ? CYAN : GOLD);
                if (on) {
                    GradientDrawable g = segmented
                            ? new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                                    accents != null ? new int[]{tint(ac, 0xCC), tint(ac, 0x99)} : new int[]{HERO2, HERO1})
                            : new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                                    new int[]{tint(ac, LIGHT ? 0x26 : 0x3A), tint(HERO1, LIGHT ? 0x18 : 0x2A)});
                    g.setCornerRadius(dp(segmented ? 14 : 16));
                    if (!segmented) g.setStroke(dp(1), tint(ac, LIGHT ? 0x66 : 0x77));
                    if (RELIEF && segmented) { tvp.setBackground(neoRaisedTier25D(14, 1)); }
                    else if (neo() && !segmented) { tvp.setBackground(neoInset(16, true)); }
                    else { tvp.setBackground(g); }
                    int pOnCol = RELIEF ? TXT : (segmented ? 0xFFFFFFFF : (LIGHT ? ac : (neo() ? ac : 0xFFFFFFFF)));
                    tvp.setTextColor(pOnCol);
                    tvp.setTypeface(RELIEF2 ? AppFont.get(this, AppFont.SEMIBOLD) : medium());
                    if (neo()) { tvp.setLetterSpacing(0.01f); neoText(tvp, cols >= 3 ? 12 : 13, pOnCol); }
                } else {
                    if (segmented) {
                        tvp.setBackground(null);
                    } else if (neo()) {
                        tvp.setBackground(RELIEF ? reliefPressDrawable(16, 1, true) : neoRaised(16, true));
                    } else {
                        GradientDrawable g = rr(LIGHT ? 0xFFF3EEFF : ("liquid".equals(THEME) ? 0x20FFFFFF : 0xFF15151E), 16);
                        g.setStroke(dp(1), LIGHT ? 0x1A7C3AED : 0x14FFFFFF);
                        tvp.setBackground(g);
                    }
                    tvp.setTextColor(DIM);
                    tvp.setTypeface(neo() ? (RELIEF2 ? AppFont.get(this, AppFont.MEDIUM) : medium()) : Typeface.DEFAULT);
                    if (neo()) { tvp.setLetterSpacing(0.01f); neoText(tvp, cols >= 3 ? 12 : 13, DIM); }
                }
            }
        };
        int rows = (options.length + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            if (r > 0) {
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.setMargins(0, dp(6), 0, 0);
                row.setLayoutParams(rlp);
            }
            for (int c = 0; c < cols; c++) {
                final int idx = r * cols + c;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
                if (!segmented) lp.setMargins(c == 0 ? 0 : dp(3), 0, c == cols - 1 ? 0 : dp(3), 0);
                if (idx < options.length) {
                    TextView pill = RELIEF2 ? new DepthText(this) : new TextView(this);
                    pill.setText(options[idx]);
                    pill.setTextSize(cols >= 3 ? 12 : 13);
                    pill.setGravity(Gravity.CENTER);
                    pill.setMaxLines(1);
                    if (android.os.Build.VERSION.SDK_INT < 26) pill.setSingleLine(true);
                    pill.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    pill.setIncludeFontPadding(false);
                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        pill.setAutoSizeTextTypeUniformWithConfiguration(8, cols >= 3 ? 12 : 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
                    }
                    int ph = dp(RELIEF ? (cols >= 3 ? 6 : 10) : 8);
                    pill.setPadding(ph, dp(RELIEF ? 12 : 11), ph, dp(RELIEF ? 12 : 11));
                    pill.setMinimumHeight(dp(40));
                    pill.setOnClickListener(v -> {
                        sel[0] = idx;
                        refresh.run();
                        if (onChange != null) onChange.run();
                    });
                    press(pill);
                    pills.add(pill);
                    row.addView(pill, lp);
                } else {
                    View spacer = new View(this);
                    row.addView(spacer, lp);
                }
            }
            box.addView(row);
        }
        refresh.run();
        return box;
    }
    Spinner spin(String[] items) {
        Spinner s = new Spinner(this, Spinner.MODE_DROPDOWN);
        s.setFocusable(false);
        s.setFocusableInTouchMode(false);
        ArrayAdapter<String> a = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @Override public View getView(int p, View cv, android.view.ViewGroup parent) { TextView t = (TextView) super.getView(p, cv, parent); t.setTextColor(TXT); t.setTextSize(15); t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setIncludeFontPadding(false); if (NEO3) t.setTypeface(AppFont.body(MainActivity.this, AppFont.MEDIUM)); if (RELIEF && !RELIEF2) { t.setShadowLayer(dpf(0.75f), dpf(0.55f), dpf(0.70f), LIGHT ? 0x484B5060 : 0xA806070A); } return t; }
            @Override public View getDropDownView(int p, View cv, android.view.ViewGroup parent) { TextView t = (TextView) super.getDropDownView(p, cv, parent); t.setTextColor(TXT); t.setTextSize(14.5f); t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setIncludeFontPadding(false); t.setGravity(Gravity.CENTER_VERTICAL); t.setMinimumHeight(dp(48)); if (NEO3) t.setTypeface(AppFont.body(MainActivity.this, AppFont.MEDIUM)); t.setPadding(dp(18), dp(12), dp(18), dp(12)); return t; }
        };
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); s.setAdapter(a);
        android.graphics.drawable.Drawable chev = (neo() && !NEO3) ? neoShadowDrawable(R.drawable.ic_neo_expand, DIM) : getResources().getDrawable(R.drawable.ic_expand).mutate(); if (!neo() || NEO3) chev.setTint(DIM);
        int spinR = RELIEF2 ? 999 : 14;
        android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{neo() ? neoInset(spinR, true) : fieldShape(spinR, false), chev});
        ld.setLayerGravity(1, Gravity.END | Gravity.CENTER_VERTICAL); ld.setLayerWidth(1, dp(24)); ld.setLayerHeight(1, dp(24)); ld.setLayerInsetRight(1, dp(10));
        s.setBackground(new InsetDrawable(ld, 0, dp(4), 0, dp(4))); s.setPadding(dp(neo() ? 16 : 14), dp(14), dp(neo() ? 42 : 40), dp(14));
        GradientDrawable pop = rr("liquid".equals(THEME) ? 0xFF141028 : (NEO3 ? (LIGHT ? 0xFFE9EDF2 : 0xFF23262B) : (RELIEF ? BG : (LIGHT ? 0xFFFFFFFF : 0xFF101018))), NEO3 ? 18 : 16);
        pop.setStroke(Math.max(1, dp(1)), "liquid".equals(THEME) ? 0xCCA855F7 : (NEO3 ? (LIGHT ? 0x1A1D232E : 0x1AFFFFFF) : STROKE));
        s.setPopupBackgroundDrawable(pop);
        return s;
    }
    android.graphics.drawable.Drawable ambientBackdrop() {
        return new android.graphics.drawable.Drawable() {
            final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override public void draw(android.graphics.Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                if (w < 6 || h < 6) return;
                double ang = glowPhase * Math.PI * 2.0;
                float sx = (float) Math.sin(ang), cx = (float) Math.cos(ang);
                p.setShader(new android.graphics.LinearGradient(0, 0, 0, h, new int[]{0xFF050712, 0xFF080B1A, 0xFF04050E}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                // Moving upper-right magenta & violet ambient glow
                float x1 = w * (0.82f + 0.14f * cx), y1 = h * (0.16f + 0.09f * sx), r1 = w * 0.76f;
                p.setShader(new android.graphics.RadialGradient(x1, y1, r1, new int[]{0x75C026D3, 0x407C3AED, 0x007C3AED}, new float[]{0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x1, y1, r1, p);
                // Moving bottom-left electric blue & cyan illumination
                float x2 = w * (0.16f - 0.14f * cx), y2 = h * (0.80f - 0.09f * sx), r2 = w * 0.78f;
                p.setShader(new android.graphics.RadialGradient(x2, y2, r2, new int[]{0x752563EB, 0x3306B6D4, 0x002563EB}, new float[]{0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x2, y2, r2, p);
                // Center drifting indigo aura
                float x3 = w * (0.50f + 0.08f * sx), y3 = h * (0.46f + 0.06f * cx), r3 = w * 0.65f;
                p.setShader(new android.graphics.RadialGradient(x3, y3, r3, new int[]{0x386366F1, 0x006366F1}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x3, y3, r3, p);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
        };
    }

    android.graphics.drawable.Drawable liquidGlassDrawable(final int rDp, final boolean compact) {
        return liquidGlassDrawable(rDp, compact, false);
    }

    android.graphics.drawable.Drawable liquidGlassDrawable(final int rDp, final boolean compact, final boolean highOpacity) {
        return new android.graphics.drawable.Drawable() {
            final android.graphics.Paint fillP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint specP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint haloP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint edgeP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Matrix mat = new android.graphics.Matrix();
            final android.graphics.RectF rect = new android.graphics.RectF();
            final android.graphics.RectF specRect = new android.graphics.RectF();
            final int[] sweepCols = new int[]{0x77A855F7, 0x6638BDF8, 0x44FFFFFF, 0x26A855F7, 0x77A855F7};

            @Override public void draw(android.graphics.Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                if (w <= 0 || h <= 0) return;
                float rad = dp(rDp);
                float pad = dp(2);
                rect.set(pad, pad, w - pad, h - pad);

                // Layered translucent midnight-navy glass body
                fillP.setStyle(android.graphics.Paint.Style.FILL);
                int[] cols = highOpacity
                        ? new int[]{0xF414102B, 0xF20E142C}
                        : (compact ? new int[]{0xBA14112B, 0xAE0F152D} : new int[]{0xA6110E24, 0x9C0D1229, 0xA6150E2A});
                fillP.setShader(new android.graphics.LinearGradient(0, 0, w, h, cols, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, rad, rad, fillP);

                // Subtle top-edge specular reflection across full concentric rounded rect
                specP.setStyle(android.graphics.Paint.Style.FILL);
                specP.setShader(new android.graphics.LinearGradient(0, rect.top, 0, rect.top + h * 0.45f,
                        new int[]{0x22FFFFFF, 0x05FFFFFF, 0x00FFFFFF}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, rad, rad, specP);

                // Slow-moving luminous edge reflection
                android.graphics.SweepGradient sg = new android.graphics.SweepGradient(w / 2f, h / 2f, sweepCols, null);
                mat.setRotate(glowPhase * 360f, w / 2f, h / 2f);
                sg.setLocalMatrix(mat);

                edgeP.setStyle(android.graphics.Paint.Style.STROKE);
                edgeP.setStrokeWidth(dp(1));
                edgeP.setShader(sg);
                edgeP.setAlpha(0xCC);
                c.drawRoundRect(rect, rad, rad, edgeP);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    android.graphics.drawable.Drawable auroraBackdrop() {
        return new android.graphics.drawable.Drawable() {
            final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override public void draw(android.graphics.Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                if (w <= 0 || h <= 0) return;
                double ang = glowPhase * Math.PI * 2.0;
                float sx = (float) Math.sin(ang), cx = (float) Math.cos(ang);
                p.setShader(new android.graphics.LinearGradient(0, 0, 0, h, new int[]{0xFF14123A, 0xFF101225, 0xFF0C1626}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                // Violet aurora band, upper right
                float x1 = w * (0.85f + 0.04f * cx), y1 = h * (0.10f + 0.03f * sx), r1 = w * 0.95f;
                p.setShader(new android.graphics.RadialGradient(x1, y1, r1, new int[]{0x889675FF, 0x449675FF, 0x00 << 24 | 0x9675FF}, new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x1, y1, r1, p);
                // Electric blue sweep, middle left
                float x2 = w * (0.05f - 0.04f * cx), y2 = h * (0.48f + 0.03f * sx), r2 = w * 0.85f;
                p.setShader(new android.graphics.RadialGradient(x2, y2, r2, new int[]{0x66536DFA, 0x30536DFA, 0x00536DFA}, new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x2, y2, r2, p);
                // Cyan glow, bottom
                float x3 = w * (0.70f + 0.05f * sx), y3 = h * (0.97f - 0.02f * cx), r3 = w * 0.90f;
                p.setShader(new android.graphics.RadialGradient(x3, y3, r3, new int[]{0x6636C9E8, 0x2236C9E8, 0x0036C9E8}, new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(x3, y3, r3, p);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
        };
    }

    android.graphics.drawable.Drawable auroraGlass(final int rDp, final boolean compact, final boolean solid) {
        return new android.graphics.drawable.Drawable() {
            final android.graphics.Paint fillP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint edgeP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.RectF rect = new android.graphics.RectF();
            @Override public void draw(android.graphics.Canvas c) {
                int w = getBounds().width(), h = getBounds().height();
                if (w <= 0 || h <= 0) return;
                float rad = dp(rDp), pad = dp(1);
                rect.set(pad, pad, w - pad, h - pad);
                int[] cols = solid ? new int[]{0xF2302F66, 0xF2181D3C}
                        : (compact ? new int[]{0xD92E2F66, 0xD9191E3E} : new int[]{0xC82D2F66, 0xC81C2142, 0xC8172046});
                fillP.setStyle(android.graphics.Paint.Style.FILL);
                fillP.setShader(new android.graphics.LinearGradient(0, 0, w, h, cols, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, rad, rad, fillP);
                // soft top highlight
                fillP.setShader(new android.graphics.LinearGradient(0, rect.top, 0, rect.top + h * 0.5f, new int[]{0x20FFFFFF, 0x00FFFFFF}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, rad, rad, fillP);
                // violet -> blue -> cyan hairline border
                edgeP.setStyle(android.graphics.Paint.Style.STROKE);
                edgeP.setStrokeWidth(dp(1));
                edgeP.setShader(new android.graphics.LinearGradient(0, 0, w, h, new int[]{0xAA9675FF, 0x66536DFA, 0x7736C9E8}, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, rad, rad, edgeP);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    float dpf(float v) { return v * getResources().getDisplayMetrics().density; }
    android.graphics.drawable.Drawable neoRaised(final int rDp, final boolean compact) {
        return neoRaisedTier(rDp, compact ? 2 : 3);
    }
    android.graphics.drawable.Drawable neoRaised25D(final int rDp, final boolean compact) {
        return neoRaisedTier25D(rDp, compact ? 2 : 3);
    }
    android.graphics.drawable.Drawable neoRaisedWide(final int rDp) {
        return neoRaisedTier25D(rDp, 4);
    }
    android.graphics.drawable.Drawable neoRaisedTier25D(final int rDp, final int tier) {
        if (!RELIEF) return neoRaisedTier(rDp, tier);
        android.graphics.drawable.Drawable d = new android.graphics.drawable.Drawable() {
            @Override public void draw(android.graphics.Canvas c) {
                if (RELIEF2 && findReliefHost(this) != null) return;
                int w = getBounds().width(), h = getBounds().height();
                if (w > 0 && h > 0) reliefRaised25D(c, w, h, rDp, tier);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        RELIEF_DRAWABLE_SUNKEN.put(d, Boolean.FALSE);
        RELIEF_SPEC.put(d, new ReliefSpec(SPEC_RAISED, rDp, tier, tier <= 2, false, true));
        if (!RELIEF2) return d;
        // Soft Relief 2: a state-aware wrapper lets the host redraw the pressed (inner shadow)
        // face the moment the element is pressed, and the raised face again on release.
        android.graphics.drawable.StateListDrawable w = new android.graphics.drawable.StateListDrawable() {
            @Override protected boolean onStateChange(int[] stateSet) {
                boolean ch = super.onStateChange(stateSet);
                ReliefHost h = findReliefHost(this);
                if (h != null) h.invalidateReliefHost();
                return ch;
            }
        };
        w.addState(new int[]{}, d);
        RELIEF_DRAWABLE_SUNKEN.put(w, Boolean.FALSE);
        RELIEF_SPEC.put(w, new ReliefSpec(SPEC_RAISED, rDp, tier, tier <= 2, false, true));
        return w;
    }

    android.graphics.drawable.Drawable neoRaisedTier(final int rDp, final int tier) {
        android.graphics.drawable.Drawable d = new android.graphics.drawable.Drawable() {
            final android.graphics.Paint sp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint fp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint ep = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.RectF r = new android.graphics.RectF();
            final android.graphics.RectF r2 = new android.graphics.RectF();
            @Override public void draw(android.graphics.Canvas c) {
                if (RELIEF2 && findReliefHost(this) != null) return;
                int w = getBounds().width(), h = getBounds().height();
                if (w <= 0 || h <= 0) return;
                if (RELIEF) { reliefRaised25D(c, w, h, rDp, tier); return; }
                // 3-tier spec from reference sheet: subtle (-2/2/4), medium (-6/6/12 -> 3.0/6), elevated (-10/10/20 -> 4.6/10)
                float pad = dpf(tier == 1 ? 2.5f : (tier == 2 ? 4.4f : 6.0f));
                float off = dpf(tier == 1 ? 1.4f : (tier == 2 ? 2.8f : 4.4f));
                float spread = dpf(tier == 1 ? 0.30f : (tier == 2 ? 0.56f : 0.85f));
                float rad = dpf(rDp);
                r.set(pad, pad, w - pad, h - pad);
                int dark = LIGHT ? 0x8C9BB0 : 0x0A0C0F, hi = LIGHT ? 0xFFFFFF : 0x3A404A;
                // 25% opacity dark & soft light highlight per reference spec
                int aD = LIGHT ? 0x40 : 0x4C, aH = LIGHT ? 0x80 : 0x40;
                sp.setStyle(android.graphics.Paint.Style.FILL);
                for (int i = 7; i >= 0; i--) {
                    float gr = i * spread;
                    float fall = (1f - i / 8f); fall = fall * fall;
                    r2.set(r.left - gr + off, r.top - gr + off, r.right + gr + off, r.bottom + gr + off);
                    sp.setColor((Math.round(aD * fall) << 24) | dark);
                    c.drawRoundRect(r2, rad + gr, rad + gr, sp);
                    r2.set(r.left - gr - off, r.top - gr - off, r.right + gr - off, r.bottom + gr - off);
                    sp.setColor((Math.round(aH * fall) << 24) | hi);
                    c.drawRoundRect(r2, rad + gr, rad + gr, sp);
                }
                int surf = LIGHT ? 0xFFECF0F5 : 0xFF23262B;
                int surfHi = LIGHT ? 0xFFF1F4F8 : 0xFF262A30;
                int surfLo = LIGHT ? 0xFFE7ECF2 : 0xFF202328;
                fp.setStyle(android.graphics.Paint.Style.FILL);
                fp.setShader(new android.graphics.LinearGradient(r.left, r.top, r.right, r.bottom,
                        new int[]{surfHi, surf, surfLo}, new float[]{0f, 0.50f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(r, rad, rad, fp);
                ep.setStyle(android.graphics.Paint.Style.STROKE); ep.setStrokeWidth(dpf(0.75f));
                ep.setShader(new android.graphics.LinearGradient(r.left, r.top, r.right, r.bottom,
                        LIGHT ? 0x66FFFFFF : 0x1AFFFFFF, LIGHT ? 0x1094A3B8 : 0x18000000, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(r, rad, rad, ep);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        if (RELIEF) {
            RELIEF_DRAWABLE_SUNKEN.put(d, Boolean.FALSE);
            RELIEF_SPEC.put(d, new ReliefSpec(SPEC_RAISED, rDp, tier, tier <= 2, false, false));
        }
        return d;
    }

    android.graphics.drawable.Drawable neoInset(final int rDp, final boolean compact) {
        return neoInsetInternal(rDp, compact, false);
    }

    android.graphics.drawable.Drawable neoInsetFocused(final int rDp, final boolean compact) {
        return neoInsetInternal(rDp, compact, true);
    }

    android.graphics.drawable.Drawable neoInsetInternal(final int rDp, final boolean compact, final boolean focused) {
        android.graphics.drawable.Drawable d = new android.graphics.drawable.Drawable() {
            final android.graphics.Paint fp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint sp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint ep = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.RectF r = new android.graphics.RectF();
            final android.graphics.Path clipP = new android.graphics.Path();
            @Override public void draw(android.graphics.Canvas c) {
                if (RELIEF2 && findReliefHost(this) != null) return;
                int w = getBounds().width(), h = getBounds().height();
                if (w <= 0 || h <= 0) return;
                if (RELIEF) { reliefInset(c, w, h, rDp, compact, focused); return; }
                float pad = dpf(compact ? 2f : 3f), rad = dpf(rDp);
                r.set(pad, pad, w - pad, h - pad);
                int top = LIGHT ? 0xFFE3E8F0 : 0xFF1D2025, bot = LIGHT ? 0xFFF0F4F8 : 0xFF262A30;
                fp.setStyle(android.graphics.Paint.Style.FILL);
                fp.setShader(new android.graphics.LinearGradient(r.left, r.top, r.right, r.bottom, top, bot, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(r, rad, rad, fp);

                clipP.reset();
                clipP.addRoundRect(r, rad, rad, android.graphics.Path.Direction.CW);
                c.save();
                c.clipPath(clipP);
                sp.setStyle(android.graphics.Paint.Style.STROKE);
                float sw = dpf(compact ? 3.2f : 4.8f);
                sp.setStrokeWidth(sw);
                sp.setColor(LIGHT ? 0x408C9BB0 : 0x520A0C0F);
                c.drawRoundRect(new android.graphics.RectF(r.left - dpf(1), r.top - dpf(1), r.right + dpf(3.2f), r.bottom + dpf(3.2f)), rad, rad, sp);
                sp.setColor(LIGHT ? 0x80FFFFFF : 0x383A404A);
                c.drawRoundRect(new android.graphics.RectF(r.left - dpf(3.2f), r.top - dpf(3.2f), r.right + dpf(1), r.bottom + dpf(1)), rad, rad, sp);
                c.restore();

                ep.setStyle(android.graphics.Paint.Style.STROKE);
                ep.setStrokeWidth(dpf(focused ? 1.3f : 0.75f));
                ep.setColor(focused ? tint(GOLD, 0x99) : (LIGHT ? 0x22A3B1C6 : 0x22000000));
                c.drawRoundRect(r, rad, rad, ep);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        if (RELIEF) {
            RELIEF_DRAWABLE_SUNKEN.put(d, Boolean.TRUE);
            RELIEF_SPEC.put(d, new ReliefSpec(SPEC_INSET, rDp, 0, compact, focused, false));
        }
        return d;
    }


    // ================= Soft Relief Theme (Faded Light Neumorphic) =================
    static final java.util.WeakHashMap<android.graphics.drawable.Drawable, Boolean> RELIEF_DRAWABLE_SUNKEN = new java.util.WeakHashMap<>();
    static final int SPEC_RAISED = 0, SPEC_INSET = 1, SPEC_CIRCLE = 2;
    static final class ReliefSpec {
        final int kind, rDp, tier;
        final boolean compact, focused, pressInvert;
        ReliefSpec(int kind, int rDp, int tier, boolean compact, boolean focused, boolean pressInvert) {
            this.kind = kind; this.rDp = rDp; this.tier = tier;
            this.compact = compact; this.focused = focused; this.pressInvert = pressInvert;
        }
    }
    static final java.util.WeakHashMap<android.graphics.drawable.Drawable, ReliefSpec> RELIEF_SPEC = new java.util.WeakHashMap<>();

    static ReliefSpec reliefSpecOf(android.graphics.drawable.Drawable d) {
        if (d == null) return null;
        ReliefSpec direct = RELIEF_SPEC.get(d);
        if (direct != null) return direct;
        if (d instanceof android.graphics.drawable.InsetDrawable) {
            return reliefSpecOf(((android.graphics.drawable.InsetDrawable) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            return reliefSpecOf(d.getCurrent());
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable ld = (android.graphics.drawable.LayerDrawable) d;
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                ReliefSpec s = reliefSpecOf(ld.getDrawable(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    interface ReliefHost {
        void invalidateReliefHost();
    }

    static ReliefHost findReliefHostForView(View v) {
        if (!RELIEF2 || v == null) return null;
        android.view.ViewParent p = v.getParent();
        for (int depth = 0; depth < 16 && p != null; depth++) {
            if (p instanceof ReliefHost) return (ReliefHost) p;
            if (p instanceof android.widget.ScrollView || p instanceof android.widget.HorizontalScrollView || p instanceof android.widget.ListView) return null;
            p = p.getParent();
        }
        return null;
    }

    static ReliefHost findReliefHost(android.graphics.drawable.Drawable d) {
        if (!RELIEF2 || d == null) return null;
        android.graphics.drawable.Drawable.Callback cb = d.getCallback();
        int guard = 0;
        while (cb instanceof android.graphics.drawable.Drawable && guard++ < 8) {
            cb = ((android.graphics.drawable.Drawable) cb).getCallback();
        }
        if (!(cb instanceof View)) return null;
        return findReliefHostForView((View) cb);
    }

    static Boolean reliefSurfaceState(android.graphics.drawable.Drawable d) {
        if (d == null) return null;
        Boolean direct = RELIEF_DRAWABLE_SUNKEN.get(d);
        if (direct != null) return direct;
        if (d instanceof android.graphics.drawable.InsetDrawable) {
            return reliefSurfaceState(((android.graphics.drawable.InsetDrawable) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            return reliefSurfaceState(d.getCurrent());
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable ld = (android.graphics.drawable.LayerDrawable) d;
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                Boolean s = reliefSurfaceState(ld.getDrawable(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    static Boolean reliefSurfaceStateAt(View v) {
        View cur = v;
        for (int depth = 0; depth < 12 && cur != null; depth++) {
            Boolean s = reliefSurfaceState(cur.getBackground());
            if (s != null) return s;
            android.view.ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }
        return null;
    }

    static boolean isOnSunkenRelief(View v) {
        Boolean s = reliefSurfaceStateAt(v);
        return s != null && s;
    }

    int reliefTint(int col) {
        if (!RELIEF) return col;
        if (col == 0xFFFFFFFF || col == 0xCCFFFFFF || col == 0xB3FFFFFF) return TXT;
        if (col == GREEN) return GREEN;
        if (col == RED) return RED;
        if (col == CYAN) return CYAN;
        if (col == DIM) return DIM;
        if (col == TXT) return TXT;
        return GOLD;
    }

    static int reliefMix(int c1, int c2, float t) {
        if (t <= 0f) return c1;
        if (t >= 1f) return c2;
        int a = Math.round(((c1 >>> 24) & 0xFF) + (((c2 >>> 24) & 0xFF) - ((c1 >>> 24) & 0xFF)) * t);
        int r = Math.round(((c1 >>> 16) & 0xFF) + (((c2 >>> 16) & 0xFF) - ((c1 >>> 16) & 0xFF)) * t);
        int g = Math.round(((c1 >>> 8) & 0xFF) + (((c2 >>> 8) & 0xFF) - ((c1 >>> 8) & 0xFF)) * t);
        int b = Math.round((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    final android.graphics.Paint reliefBmpPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);

    /** Dual-direction 2.5D inverse content depth for Soft Relief text (Part 4: Light & Dark). */
    void drawReliefText(View v, android.text.TextPaint p, Runnable drawSuper, float k) {
        Boolean st = reliefSurfaceStateAt(v);
        if (st == null) {
            p.clearShadowLayer();
            drawSuper.run();
            return;
        }
        int darkMicro = LIGHT ? 0x5A4B5060 : 0xCC050608;
        int hiMicro = LIGHT ? 0xEBFFFFFF : 0x20FFFFFF;
        if (st) {
            // SUNKEN parent -> RAISED / EMBOSSED text: crisp highlight upper-left, dark micro-shadow lower-right
            p.setShadowLayer(dpf(0.35f * k), -dpf(0.60f * k), -dpf(0.70f * k), hiMicro);
            drawSuper.run();
            p.setShadowLayer(dpf(0.85f * k), dpf(0.70f * k), dpf(0.85f * k), darkMicro);
            drawSuper.run();
        } else {
            // RAISED parent -> ENGRAVED / RECESSED text: dark micro-shadow upper-left, crisp highlight lower-right
            p.setShadowLayer(dpf(0.35f * k), -dpf(0.65f * k), -dpf(0.75f * k), darkMicro);
            drawSuper.run();
            p.setShadowLayer(dpf(0.35f * k), dpf(0.60f * k), dpf(0.70f * k), hiMicro);
            drawSuper.run();
        }
    }

    @android.annotation.TargetApi(33)
    static final class AgslRelief {
        static final String SRC_RAISED =
            "uniform float2 uSize;\n" +
            "uniform float uRad, uPad, uOff, uSig;\n" +
            "uniform float4 uFace, uSkirtHi, uSkirtSh;\n" +
            "float sdRR(float2 p, float2 hb, float r) {\n" +
            "  float2 q = abs(p) - hb;\n" +
            "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n" +
            "}\n" +
            "float gauss(float d, float s) {\n" +
            "  float z = clamp(1.7 * d / max(0.5, s), -16.0, 16.0);\n" +
            "  return 1.0 / (1.0 + exp(z));\n" +
            "}\n" +
            "half4 main(float2 fc) {\n" +
            "  float2 c = uSize * 0.5;\n" +
            "  float2 hb = max(float2(0.0), c - float2(uPad + uRad));\n" +
            "  float2 p = fc - c;\n" +
            "  float d = sdRR(p, hb, uRad);\n" +
            "  if (d >= uPad) return half4(0.0);\n" +
            "  float fade = clamp(1.0 - max(0.0, d) / max(1.0, uPad), 0.0, 1.0);\n" +
            "  fade = fade * fade * (3.0 - 2.0 * fade);\n" +
            "  float dHi = sdRR(p - float2(-uOff, -uOff), hb, uRad);\n" +
            "  float dSh = sdRR(p - float2(uOff, uOff), hb, uRad);\n" +
            "  float aHi = uSkirtHi.a * gauss(dHi, uSig) * fade;\n" +
            "  float aSh = uSkirtSh.a * gauss(dSh, uSig) * fade;\n" +
            "  float outA = aHi + aSh * (1.0 - aHi);\n" +
            "  float3 outRGB = uSkirtHi.rgb * aHi + uSkirtSh.rgb * aSh * (1.0 - aHi);\n" +
            "  half4 skirt = half4(half3(outRGB), half(outA));\n" +
            "  float cov = clamp(0.5 - d, 0.0, 1.0);\n" +
            "  if (cov <= 0.001) return skirt;\n" +
            "  float n = (fract(sin(dot(fc, float2(12.9898, 78.233))) * 43758.5453) - 0.5) * 0.005;\n" +
            "  half4 face = half4(half3(clamp(uFace.rgb + n, 0.0, 1.0)), 1.0);\n" +
            "  return mix(skirt, face, half(cov));\n" +
            "}\n";

        static final String SRC_INSET =
            "uniform float2 uSize;\n" +
            "uniform float uRad, uPad, uOff, uSig;\n" +
            "uniform float4 uFloorHi, uFloorLo, uInSh, uInHi;\n" +
            "float sdRR(float2 p, float2 hb, float r) {\n" +
            "  float2 q = abs(p) - hb;\n" +
            "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n" +
            "}\n" +
            "float gauss(float d, float s) {\n" +
            "  float z = clamp(1.7 * d / max(0.5, s), -16.0, 16.0);\n" +
            "  return 1.0 / (1.0 + exp(z));\n" +
            "}\n" +
            "half4 main(float2 fc) {\n" +
            "  float2 c = uSize * 0.5;\n" +
            "  float2 hb = max(float2(0.0), c - float2(uPad + uRad));\n" +
            "  float2 p = fc - c;\n" +
            "  float d = sdRR(p, hb, uRad);\n" +
            "  float cov = clamp(0.5 - d, 0.0, 1.0);\n" +
            "  if (cov <= 0.001) return half4(0.0);\n" +
            "  float diag = clamp((fc.x + fc.y) / max(1.0, uSize.x + uSize.y), 0.0, 1.0);\n" +
            "  float4 col = mix(uFloorHi, uFloorLo, diag);\n" +
            "  float dSh = sdRR(p - float2(uOff, uOff), hb, uRad);\n" +
            "  float dHi = sdRR(p - float2(-uOff, -uOff), hb, uRad);\n" +
            "  float mSh = clamp(gauss(-dSh, uSig) * uInSh.a, 0.0, 1.0);\n" +
            "  float mHi = clamp(gauss(-dHi, uSig) * uInHi.a, 0.0, 1.0);\n" +
            "  col.rgb = mix(col.rgb, uInSh.rgb, mSh);\n" +
            "  col.rgb = mix(col.rgb, uInHi.rgb, mHi);\n" +
            "  float n = (fract(sin(dot(fc, float2(12.9898, 78.233))) * 43758.5453) - 0.5) * 0.005;\n" +
            "  half3 rgb = half3(clamp(col.rgb + n, 0.0, 1.0));\n" +
            "  return half4(rgb * half(cov), half(cov));\n" +
            "}\n";

        static final String SRC_CIRCLE =
            "uniform float2 uSize;\n" +
            "uniform float uRad, uPad, uOff, uSig;\n" +
            "uniform float4 uFaceHi, uFaceLo, uSkirtHi, uSkirtSh;\n" +
            "float gauss(float d, float s) {\n" +
            "  float z = clamp(1.7 * d / max(0.5, s), -16.0, 16.0);\n" +
            "  return 1.0 / (1.0 + exp(z));\n" +
            "}\n" +
            "half4 main(float2 fc) {\n" +
            "  float2 c = uSize * 0.5;\n" +
            "  float2 p = fc - c;\n" +
            "  float d = length(p) - uRad;\n" +
            "  if (d >= uPad) return half4(0.0);\n" +
            "  float fade = clamp(1.0 - max(0.0, d) / max(1.0, uPad), 0.0, 1.0);\n" +
            "  fade = fade * fade * (3.0 - 2.0 * fade);\n" +
            "  float dHi = length(p - float2(-uOff, -uOff)) - uRad;\n" +
            "  float dSh = length(p - float2(uOff, uOff)) - uRad;\n" +
            "  float aHi = uSkirtHi.a * gauss(dHi, uSig) * fade;\n" +
            "  float aSh = uSkirtSh.a * gauss(dSh, uSig) * fade;\n" +
            "  float outA = aHi + aSh * (1.0 - aHi);\n" +
            "  float3 outRGB = uSkirtHi.rgb * aHi + uSkirtSh.rgb * aSh * (1.0 - aHi);\n" +
            "  half4 skirt = half4(half3(outRGB), half(outA));\n" +
            "  float cov = clamp(0.5 - d, 0.0, 1.0);\n" +
            "  if (cov <= 0.001) return skirt;\n" +
            "  float diag = clamp((p.x + p.y) / max(1.0, uRad * 2.0) + 0.5, 0.0, 1.0);\n" +
            "  float4 col = mix(uFaceHi, uFaceLo, diag);\n" +
            "  float n = (fract(sin(dot(fc, float2(12.9898, 78.233))) * 43758.5453) - 0.5) * 0.005;\n" +
            "  half4 face = half4(half3(clamp(col.rgb + n, 0.0, 1.0)), 1.0);\n" +
            "  return mix(skirt, face, half(cov));\n" +
            "}\n";

        static final String SRC_SHADOW_ONLY =
            "uniform float2 uSize;\n" +
            "uniform float uRad, uPad, uOff, uSig;\n" +
            "uniform float4 uSkirtHi, uSkirtSh;\n" +
            "float sdRR(float2 p, float2 hb, float r) {\n" +
            "  float2 q = abs(p) - hb;\n" +
            "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n" +
            "}\n" +
            "float gauss(float d, float s) {\n" +
            "  float z = clamp(1.7 * d / max(0.5, s), -16.0, 16.0);\n" +
            "  return 1.0 / (1.0 + exp(z));\n" +
            "}\n" +
            "half4 main(float2 fc) {\n" +
            "  float2 c = uSize * 0.5;\n" +
            "  float2 hb = max(float2(0.0), c - float2(uPad + uRad));\n" +
            "  float2 p = fc - c;\n" +
            "  float d = sdRR(p, hb, uRad);\n" +
            "  if (d >= uPad || d <= -1.5) return half4(0.0);\n" +
            "  float fade = clamp(1.0 - max(0.0, d) / max(1.0, uPad), 0.0, 1.0);\n" +
            "  fade = fade * fade * (3.0 - 2.0 * fade);\n" +
            "  float dHi = sdRR(p - float2(-uOff, -uOff), hb, uRad);\n" +
            "  float dSh = sdRR(p - float2(uOff, uOff), hb, uRad);\n" +
            "  float aHi = uSkirtHi.a * gauss(dHi, uSig) * fade;\n" +
            "  float aSh = uSkirtSh.a * gauss(dSh, uSig) * fade;\n" +
            "  float outA = aHi + aSh * (1.0 - aHi);\n" +
            "  float3 outRGB = uSkirtHi.rgb * aHi + uSkirtSh.rgb * aSh * (1.0 - aHi);\n" +
            "  return half4(half3(outRGB), half(outA));\n" +
            "}\n";

        static final String SRC_CIRCLE_SHADOW_ONLY =
            "uniform float2 uSize;\n" +
            "uniform float uRad, uPad, uOff, uSig;\n" +
            "uniform float4 uSkirtHi, uSkirtSh;\n" +
            "float gauss(float d, float s) {\n" +
            "  float z = clamp(1.7 * d / max(0.5, s), -16.0, 16.0);\n" +
            "  return 1.0 / (1.0 + exp(z));\n" +
            "}\n" +
            "half4 main(float2 fc) {\n" +
            "  float2 c = uSize * 0.5;\n" +
            "  float2 p = fc - c;\n" +
            "  float d = length(p) - uRad;\n" +
            "  if (d >= uPad || d <= -1.5) return half4(0.0);\n" +
            "  float fade = clamp(1.0 - max(0.0, d) / max(1.0, uPad), 0.0, 1.0);\n" +
            "  fade = fade * fade * (3.0 - 2.0 * fade);\n" +
            "  float dHi = length(p - float2(-uOff, -uOff)) - uRad;\n" +
            "  float dSh = length(p - float2(uOff, uOff)) - uRad;\n" +
            "  float aHi = uSkirtHi.a * gauss(dHi, uSig) * fade;\n" +
            "  float aSh = uSkirtSh.a * gauss(dSh, uSig) * fade;\n" +
            "  float outA = aHi + aSh * (1.0 - aHi);\n" +
            "  float3 outRGB = uSkirtHi.rgb * aHi + uSkirtSh.rgb * aSh * (1.0 - aHi);\n" +
            "  return half4(half3(outRGB), half(outA));\n" +
            "}\n";

        static android.graphics.RuntimeShader sRaised, sInset, sCircle, sShadowOnly, sCircleShadowOnly;
        static final android.graphics.Paint sPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        static void setCol(android.graphics.RuntimeShader sh, String name, int argb) {
            sh.setFloatUniform(name,
                ((argb >>> 16) & 0xFF) / 255f,
                ((argb >>> 8) & 0xFF) / 255f,
                (argb & 0xFF) / 255f,
                ((argb >>> 24) & 0xFF) / 255f);
        }

        static void drawRaised(android.graphics.Canvas c, int w, int h, float rad, float pad, float off, float sig,
                               int face, int skirtHi, int skirtSh) {
            if (sRaised == null) sRaised = new android.graphics.RuntimeShader(SRC_RAISED);
            sRaised.setFloatUniform("uSize", (float) w, (float) h);
            sRaised.setFloatUniform("uRad", rad);
            sRaised.setFloatUniform("uPad", pad);
            sRaised.setFloatUniform("uOff", off);
            sRaised.setFloatUniform("uSig", sig);
            setCol(sRaised, "uFace", face);
            setCol(sRaised, "uSkirtHi", skirtHi);
            setCol(sRaised, "uSkirtSh", skirtSh);
            sPaint.setShader(null);
            sPaint.setShader(sRaised);
            c.drawRect(0f, 0f, w, h, sPaint);
        }

        static void drawInset(android.graphics.Canvas c, int w, int h, float rad, float pad, float off, float sig,
                              int floorHi, int floorLo, int inSh, int inHi) {
            if (sInset == null) sInset = new android.graphics.RuntimeShader(SRC_INSET);
            sInset.setFloatUniform("uSize", (float) w, (float) h);
            sInset.setFloatUniform("uRad", rad);
            sInset.setFloatUniform("uPad", pad);
            sInset.setFloatUniform("uOff", off);
            sInset.setFloatUniform("uSig", sig);
            setCol(sInset, "uFloorHi", floorHi);
            setCol(sInset, "uFloorLo", floorLo);
            setCol(sInset, "uInSh", inSh);
            setCol(sInset, "uInHi", inHi);
            sPaint.setShader(null);
            sPaint.setShader(sInset);
            c.drawRect(0f, 0f, w, h, sPaint);
        }

        static void drawCircle(android.graphics.Canvas c, int w, int h, float rad, float pad, float off, float sig,
                               int faceHi, int faceLo, int skirtHi, int skirtSh) {
            if (sCircle == null) sCircle = new android.graphics.RuntimeShader(SRC_CIRCLE);
            sCircle.setFloatUniform("uSize", (float) w, (float) h);
            sCircle.setFloatUniform("uRad", rad);
            sCircle.setFloatUniform("uPad", pad);
            sCircle.setFloatUniform("uOff", off);
            sCircle.setFloatUniform("uSig", sig);
            setCol(sCircle, "uFaceHi", faceHi);
            setCol(sCircle, "uFaceLo", faceLo);
            setCol(sCircle, "uSkirtHi", skirtHi);
            setCol(sCircle, "uSkirtSh", skirtSh);
            sPaint.setShader(null);
            sPaint.setShader(sCircle);
            c.drawRect(0f, 0f, w, h, sPaint);
        }

        static void drawShadowOnly(android.graphics.Canvas c, float left, float top, float totalW, float totalH,
                                   float rad, float pad, float off, float sig, int skirtHi, int skirtSh) {
            if (sShadowOnly == null) sShadowOnly = new android.graphics.RuntimeShader(SRC_SHADOW_ONLY);
            sShadowOnly.setFloatUniform("uSize", totalW, totalH);
            sShadowOnly.setFloatUniform("uRad", rad);
            sShadowOnly.setFloatUniform("uPad", pad);
            sShadowOnly.setFloatUniform("uOff", off);
            sShadowOnly.setFloatUniform("uSig", sig);
            setCol(sShadowOnly, "uSkirtHi", skirtHi);
            setCol(sShadowOnly, "uSkirtSh", skirtSh);
            sPaint.setShader(null);
            sPaint.setShader(sShadowOnly);
            c.save();
            c.translate(left, top);
            c.drawRect(0f, 0f, totalW, totalH, sPaint);
            c.restore();
        }

        static void drawCircleShadowOnly(android.graphics.Canvas c, float left, float top, float totalW, float totalH,
                                         float rad, float pad, float off, float sig, int skirtHi, int skirtSh) {
            if (sCircleShadowOnly == null) sCircleShadowOnly = new android.graphics.RuntimeShader(SRC_CIRCLE_SHADOW_ONLY);
            sCircleShadowOnly.setFloatUniform("uSize", totalW, totalH);
            sCircleShadowOnly.setFloatUniform("uRad", rad);
            sCircleShadowOnly.setFloatUniform("uPad", pad);
            sCircleShadowOnly.setFloatUniform("uOff", off);
            sCircleShadowOnly.setFloatUniform("uSig", sig);
            setCol(sCircleShadowOnly, "uSkirtHi", skirtHi);
            setCol(sCircleShadowOnly, "uSkirtSh", skirtSh);
            sPaint.setShader(null);
            sPaint.setShader(sCircleShadowOnly);
            c.save();
            c.translate(left, top);
            c.drawRect(0f, 0f, totalW, totalH, sPaint);
            c.restore();
        }
    }

    static float reliefSdRR(float px, float py, float hbX, float hbY, float r) {
        float qx = Math.abs(px) - hbX;
        float qy = Math.abs(py) - hbY;
        float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
        return (float) Math.hypot(ox, oy) + Math.min(Math.max(qx, qy), 0f) - r;
    }

    static float reliefGauss(float d, float sig) {
        float z = Math.max(-16f, Math.min(16f, 1.7f * d / Math.max(0.5f, sig)));
        return 1f / (1f + (float) Math.exp(z));
    }

    /** Dual-offset Gaussian SDF Soft Relief raised surface (AGSL GPU on API 33+, matching CPU fallback on API 24-32). */
    void reliefRaised25D(android.graphics.Canvas c, int w, int h, int rDp, int tier) {
        if (w < 6 || h < 6) return;
        if (RELIEF2) { SoftRelief.drawStandaloneRaised(c, w, h, rDp, tier, LIGHT, getResources().getDisplayMetrics().density); return; }
        float basePad = dpf(tier == 1 ? 5.0f : (tier == 4 ? 6.5f : (tier == 2 ? 7.5f : 9.5f)));
        // Soft Relief 2 uses the exact CSS reference levels: -2/2 blur 4, -6/6 blur 12, -10/10 blur 20, wide -5/5 blur 10.
        float baseOff = dpf(RELIEF2 ? (tier == 1 ? 2.0f : (tier == 4 ? 5.0f : (tier == 2 ? 6.0f : 10.0f)))
                                   : (tier == 1 ? 1.8f : (tier == 4 ? 2.6f : (tier == 2 ? 3.2f : 4.4f))));
        float baseSig = dpf(RELIEF2 ? (tier == 1 ? 2.0f : (tier == 4 ? 5.0f : (tier == 2 ? 6.0f : 10.0f)))
                                   : (tier == 1 ? 1.8f : (tier == 4 ? 2.5f : (tier == 2 ? 2.9f : 3.8f))));
        float minDim = Math.min(w, h);
        float scale = minDim > 0 && basePad * 2.8f > minDim ? Math.max(0.38f, (minDim * 0.24f) / basePad) : 1f;
        float pad = Math.max(2f, basePad * scale);
        if (pad * 2f >= minDim - 4f) pad = Math.max(1.5f, (minDim - 4f) * 0.30f);
        float off = Math.max(0.9f, baseOff * scale);
        float sig = Math.max(1.0f, baseSig * scale);
        float rad = Math.min(dpf(rDp), Math.max(2f, (minDim - pad * 2f) * 0.5f));
        int face = BG;
        int skirtHi = RELIEF2
                ? (LIGHT ? (tier == 3 ? 0xF0FFFFFF : 0xE0FFFFFF) : (tier == 3 ? 0x0FFFFFFF : 0x0EFFFFFF))
                : (LIGHT ? (tier == 3 ? 0xF0FFFFFF : 0xE2FFFFFF) : (tier == 1 ? 0x0EFFFFFF : (tier == 3 ? 0x12FFFFFF : 0x10FFFFFF)));
        int skirtSh = RELIEF2
                ? (LIGHT ? (tier == 1 ? 0x52A3ABBF : ((tier == 2 || tier == 4) ? 0x6BA3ABBF : 0x7AA3ABBF))
                         : (tier == 1 ? 0x7A0A0B0E : ((tier == 2 || tier == 4) ? 0x9E0A0B0E : 0xB808090C)))
                : (LIGHT ? (tier == 1 ? 0x57A3ABBF : ((tier == 2 || tier == 4) ? 0x70A3ABBF : 0x7CA3ABBF))
                         : (tier == 1 ? 0x800A0B0E : ((tier == 2 || tier == 4) ? 0xA20A0B0E : 0xB508090C)));
        if (android.os.Build.VERSION.SDK_INT >= 33 && c.isHardwareAccelerated()) {
            AgslRelief.drawRaised(c, w, h, rad, pad, off, sig, face, skirtHi, skirtSh);
            return;
        }
        String key = "SR_CSS_R_" + BG + "_" + w + "x" + h + "_" + rDp + "_" + tier + (RELIEF2 ? "_R2" : "");
        android.graphics.Bitmap bm = N2C.get(key);
        if (bm == null) {
            float ds = (w * (long) h > 120000L) ? 0.5f : 1f;
            int sw = Math.max(6, Math.round(w * ds)), sh = Math.max(6, Math.round(h * ds));
            float sPad = pad * ds, sOff = off * ds, sSig = Math.max(0.75f, sig * ds), sRad = rad * ds;
            float cx = sw * 0.5f, cy = sh * 0.5f;
            float hbX = Math.max(0f, cx - sPad - sRad), hbY = Math.max(0f, cy - sPad - sRad);
            int[] px = new int[sw * sh];
            float hiA0 = ((skirtHi >>> 24) & 0xFF) / 255f;
            float shA0 = ((skirtSh >>> 24) & 0xFF) / 255f;
            int hiR = (skirtHi >>> 16) & 0xFF, hiG = (skirtHi >>> 8) & 0xFF, hiB = skirtHi & 0xFF;
            int shR = (skirtSh >>> 16) & 0xFF, shG = (skirtSh >>> 8) & 0xFF, shB = skirtSh & 0xFF;
            int fR = (face >>> 16) & 0xFF, fG = (face >>> 8) & 0xFF, fB = face & 0xFF;
            for (int y = 0; y < sh; y++) {
                float py = y - cy;
                for (int x = 0; x < sw; x++) {
                    float px0 = x - cx;
                    float d = reliefSdRR(px0, py, hbX, hbY, sRad);
                    if (d >= sPad) { px[y * sw + x] = 0; continue; }
                    float fade = Math.max(0f, Math.min(1f, 1f - Math.max(0f, d) / Math.max(1f, sPad)));
                    fade = fade * fade * (3f - 2f * fade);
                    float aHi = hiA0 * reliefGauss(reliefSdRR(px0 + sOff, py + sOff, hbX, hbY, sRad), sSig) * fade;
                    float aSh = shA0 * reliefGauss(reliefSdRR(px0 - sOff, py - sOff, hbX, hbY, sRad), sSig) * fade;
                    float outA = aHi + aSh * (1f - aHi);
                    float invA = outA > 1e-4f ? 1f / outA : 0f;
                    float sR = (hiR * aHi + shR * aSh * (1f - aHi)) * invA;
                    float sG = (hiG * aHi + shG * aSh * (1f - aHi)) * invA;
                    float sB = (hiB * aHi + shB * aSh * (1f - aHi)) * invA;
                    float cov = Math.max(0f, Math.min(1f, 0.5f - d));
                    if (cov <= 0.001f) {
                        px[y * sw + x] = (Math.round(outA * 255f) << 24) | (Math.round(sR) << 16) | (Math.round(sG) << 8) | Math.round(sB);
                    } else {
                        float finA = outA + (1f - outA) * cov;
                        int r = Math.round(sR * (1f - cov) + fR * cov);
                        int g = Math.round(sG * (1f - cov) + fG * cov);
                        int b = Math.round(sB * (1f - cov) + fB * cov);
                        px[y * sw + x] = (Math.round(finA * 255f) << 24) | (r << 16) | (g << 8) | b;
                    }
                }
            }
            bm = android.graphics.Bitmap.createBitmap(px, sw, sh, android.graphics.Bitmap.Config.ARGB_8888);
            N2C.put(key, bm);
        }
        n2dst.set(0, 0, w, h);
        c.drawBitmap(bm, null, n2dst, reliefBmpPaint);
    }

    /** Dual-offset Gaussian SDF Soft Relief inset / sunken / input surface (AGSL GPU on API 33+, matching CPU fallback). */
    void reliefInset(android.graphics.Canvas c, int w, int h, int rDp, boolean compact, boolean focused) {
        if (w < 6 || h < 6) return;
        if (RELIEF2) { SoftRelief.drawStandaloneInset(c, w, h, rDp, compact, focused, 0, LIGHT, getResources().getDisplayMetrics().density); return; }
        float pad = dpf(compact ? 1.5f : 2.0f);
        float off = dpf(compact ? (focused ? 3.4f : 2.8f) : 4.6f);
        float sig = dpf(compact ? (focused ? 3.2f : 2.6f) : 4.2f);
        int floorHi = compact ? BG : (LIGHT ? 0xFFE3E5EC : 0xFF1F2227);
        int floorLo = compact ? BG : (LIGHT ? 0xFFF2F3F8 : 0xFF272A30);
        int inSh = LIGHT ? (compact ? (focused ? 0x948C97B2 : 0x72A3ABBF) : 0x7CA3ABBF)
                         : (compact ? (focused ? 0xD406070A : 0xB808090C) : 0xBA08090C);
        int inHi = LIGHT ? (compact ? 0xE8FFFFFF : 0xECFFFFFF)
                         : (compact ? (focused ? 0x22FFFFFF : 0x16FFFFFF) : 0x14FFFFFF);
        reliefInsetCore(c, w, h, rDp, pad, off, sig, floorHi, floorLo, inSh, inHi, compact, focused, 0);
    }

    /** Soft Relief 2 pressed (inner shadow) spec: HTML levels 1-3 and wide. */
    void reliefPressInset(android.graphics.Canvas c, int w, int h, int rDp, int tier) {
        if (w < 6 || h < 6 || !RELIEF2) return;
        SoftRelief.drawStandaloneInset(c, w, h, rDp, true, false, tier, LIGHT, getResources().getDisplayMetrics().density);
    }

    void reliefInsetCore(android.graphics.Canvas c, int w, int h, int rDp, float pad, float off, float sig,
                         int floorHi, int floorLo, int inSh, int inHi, boolean compact, boolean focused, int pressTier) {
        float minDim = Math.min(w, h);
        float rad = Math.min(dpf(rDp), Math.max(2f, (minDim - pad * 2f) * 0.5f));
        if (android.os.Build.VERSION.SDK_INT >= 33 && c.isHardwareAccelerated()) {
            AgslRelief.drawInset(c, w, h, rad, pad, off, sig, floorHi, floorLo, inSh, inHi);
            return;
        }
        String key = "SR_CSS_I_" + BG + "_" + w + "x" + h + "_" + rDp + "_" + (compact ? 1 : 0) + "_" + (focused ? 1 : 0)
                + (RELIEF2 ? "_R2_" + pressTier + "_" + floorHi + "_" + floorLo + "_" + inSh + "_" + inHi : "");
        android.graphics.Bitmap bm = N2C.get(key);
        if (bm == null) {
            float ds = (w * (long) h > 120000L) ? 0.5f : 1f;
            int sw = Math.max(6, Math.round(w * ds)), sh = Math.max(6, Math.round(h * ds));
            float sPad = pad * ds, sRad = rad * ds, sOff = off * ds, sSig = Math.max(0.75f, sig * ds);
            float cx = sw * 0.5f, cy = sh * 0.5f;
            float hbX = Math.max(0f, cx - sPad - sRad), hbY = Math.max(0f, cy - sPad - sRad);
            int[] px = new int[sw * sh];
            float shA0 = ((inSh >>> 24) & 0xFF) / 255f, hiA0 = ((inHi >>> 24) & 0xFF) / 255f;
            float invDiag = 1f / Math.max(1f, sw + sh);
            for (int y = 0; y < sh; y++) {
                float py = y - cy;
                for (int x = 0; x < sw; x++) {
                    float px0 = x - cx;
                    float d = reliefSdRR(px0, py, hbX, hbY, sRad);
                    float cov = Math.max(0f, Math.min(1f, 0.5f - d));
                    if (cov <= 0.001f) { px[y * sw + x] = 0; continue; }
                    int col = reliefMix(floorHi, floorLo, (x + y) * invDiag);
                    float mSh = Math.min(1f, reliefGauss(-reliefSdRR(px0 - sOff, py - sOff, hbX, hbY, sRad), sSig) * shA0);
                    float mHi = Math.min(1f, reliefGauss(-reliefSdRR(px0 + sOff, py + sOff, hbX, hbY, sRad), sSig) * hiA0);
                    col = reliefMix(col, (0xFF000000 | (inSh & 0xFFFFFF)), mSh);
                    col = reliefMix(col, (0xFF000000 | (inHi & 0xFFFFFF)), mHi);
                    px[y * sw + x] = (Math.round(cov * 255f) << 24) | (col & 0xFFFFFF);
                }
            }
            bm = android.graphics.Bitmap.createBitmap(px, sw, sh, android.graphics.Bitmap.Config.ARGB_8888);
            N2C.put(key, bm);
        }
        n2dst.set(0, 0, w, h);
        c.drawBitmap(bm, null, n2dst, reliefBmpPaint);
    }

    /** Soft Relief 2 pressed-state drawable using the reference inner-shadow level for the matching tier. */
    android.graphics.drawable.Drawable reliefInsetTier(final int rDp, final int tier) {
        android.graphics.drawable.Drawable d = new android.graphics.drawable.Drawable() {
            @Override public void draw(android.graphics.Canvas c) {
                if (RELIEF2 && findReliefHost(this) != null) return;
                int w = getBounds().width(), h = getBounds().height();
                if (w > 0 && h > 0) reliefPressInset(c, w, h, rDp, tier);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        RELIEF_DRAWABLE_SUNKEN.put(d, Boolean.TRUE);
        RELIEF_SPEC.put(d, new ReliefSpec(SPEC_INSET, rDp, tier, true, false, true));
        return d;
    }

    /** Interactive Soft Relief press-to-sunken StateListDrawable (preserves ripple when wrapped in neoRipple). */
    android.graphics.drawable.Drawable reliefPressDrawable(final int rDp, final int tier, final boolean compact) {
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable() {
            @Override protected boolean onStateChange(int[] stateSet) {
                boolean ch = super.onStateChange(stateSet);
                if (RELIEF2) { ReliefHost h = findReliefHost(this); if (h != null) h.invalidateReliefHost(); }
                return ch;
            }
        };
        sl.addState(new int[]{android.R.attr.state_pressed}, RELIEF2 ? reliefInsetTier(rDp, tier) : neoInset(rDp, compact));
        sl.addState(new int[]{}, neoRaisedTier25D(rDp, tier));
        RELIEF_DRAWABLE_SUNKEN.put(sl, Boolean.FALSE);
        RELIEF_SPEC.put(sl, new ReliefSpec(SPEC_RAISED, rDp, tier, compact, false, true));
        return sl;
    }

    /** Dual-offset Gaussian SDF Circular Neumorphic Elements (Light & Dark): 0 = Convex, 1 = Subtle Flat, 2 = Concave. */
    android.graphics.drawable.Drawable reliefCircle(final int style) {
        android.graphics.drawable.Drawable d = new android.graphics.drawable.Drawable() {
            @Override public void draw(android.graphics.Canvas c) {
                if (RELIEF2 && findReliefHost(this) != null) return;
                int w = getBounds().width(), h = getBounds().height();
                if (w < 6 || h < 6) return;
                if (RELIEF2) { SoftRelief.drawStandaloneCircle(c, w, h, style, LIGHT, getResources().getDisplayMetrics().density); return; }
                float minDim = Math.min(w, h);
                float basePad = dpf(style == 1 ? 4.2f : 6.8f);
                // Soft Relief 2 circles follow the HTML reference: convex/concave ±6 blur 12, flat ±2 blur 5.
                float baseOff = dpf(RELIEF2 ? (style == 1 ? 2.0f : 6.0f) : (style == 1 ? 1.6f : 3.0f));
                float baseSig = dpf(RELIEF2 ? (style == 1 ? 2.5f : 6.0f) : (style == 1 ? 1.8f : 2.8f));
                float scale = minDim > 0 && basePad * 2.8f > minDim ? Math.max(0.36f, (minDim * 0.21f) / basePad) : 1f;
                float pad = Math.max(1.5f, basePad * scale);
                float off = Math.max(0.8f, baseOff * scale);
                float sig = Math.max(1.0f, baseSig * scale);
                float rad = Math.max(2f, minDim * 0.5f - pad);
                int faceHi = style == 2 ? (LIGHT ? 0xFFDCE0EA : 0xFF1B1D22) : BG;
                int faceLo = style == 2 ? (LIGHT ? 0xFFF7F8FC : 0xFF2B2F36) : BG;
                int skirtHi = LIGHT ? (style == 1 ? 0xB8FFFFFF : 0xEBFFFFFF)
                        : (style == 1 ? 0x08FFFFFF : (RELIEF2 ? (style == 2 ? 0x0DFFFFFF : 0x0EFFFFFF) : 0x10FFFFFF));
                int skirtSh = LIGHT ? (style == 1 ? 0x38A3ABBF : 0x73A3ABBF) : (style == 1 ? 0x5908090C : 0xAD08090C);
                if (android.os.Build.VERSION.SDK_INT >= 33 && c.isHardwareAccelerated()) {
                    AgslRelief.drawCircle(c, w, h, rad, pad, off, sig, faceHi, faceLo, skirtHi, skirtSh);
                    return;
                }
                String key = "SR_CSS_C_" + BG + "_" + style + "_" + w + "x" + h + (RELIEF2 ? "_R2" : "");
                android.graphics.Bitmap bm = N2C.get(key);
                if (bm == null) {
                    float cx = w * 0.5f, cy = h * 0.5f;
                    int[] px = new int[w * h];
                    float hiA0 = ((skirtHi >>> 24) & 0xFF) / 255f;
                    float shA0 = ((skirtSh >>> 24) & 0xFF) / 255f;
                    int hiR = (skirtHi >>> 16) & 0xFF, hiG = (skirtHi >>> 8) & 0xFF, hiB = skirtHi & 0xFF;
                    int shR = (skirtSh >>> 16) & 0xFF, shG = (skirtSh >>> 8) & 0xFF, shB = skirtSh & 0xFF;
                    for (int y = 0; y < h; y++) {
                        float py = y - cy;
                        for (int x = 0; x < w; x++) {
                            float px0 = x - cx;
                            float d = (float) Math.hypot(px0, py) - rad;
                            if (d >= pad) { px[y * w + x] = 0; continue; }
                            float fade = Math.max(0f, Math.min(1f, 1f - Math.max(0f, d) / Math.max(1f, pad)));
                            fade = fade * fade * (3f - 2f * fade);
                            float aHi = hiA0 * reliefGauss((float) Math.hypot(px0 + off, py + off) - rad, sig) * fade;
                            float aSh = shA0 * reliefGauss((float) Math.hypot(px0 - off, py - off) - rad, sig) * fade;
                            float outA = aHi + aSh * (1f - aHi);
                            float invA = outA > 1e-4f ? 1f / outA : 0f;
                            float sR = (hiR * aHi + shR * aSh * (1f - aHi)) * invA;
                            float sG = (hiG * aHi + shG * aSh * (1f - aHi)) * invA;
                            float sB = (hiB * aHi + shB * aSh * (1f - aHi)) * invA;
                            float cov = Math.max(0f, Math.min(1f, 0.5f - d));
                            if (cov <= 0.001f) {
                                px[y * w + x] = (Math.round(outA * 255f) << 24) | (Math.round(sR) << 16) | (Math.round(sG) << 8) | Math.round(sB);
                            } else {
                                int faceC = reliefMix(faceHi, faceLo, Math.max(0f, Math.min(1f, (px0 + py) / Math.max(1f, rad * 2f) + 0.5f)));
                                float finA = outA + (1f - outA) * cov;
                                int r = Math.round(sR * (1f - cov) + ((faceC >>> 16) & 0xFF) * cov);
                                int g = Math.round(sG * (1f - cov) + ((faceC >>> 8) & 0xFF) * cov);
                                int b = Math.round(sB * (1f - cov) + (faceC & 0xFF) * cov);
                                px[y * w + x] = (Math.round(finA * 255f) << 24) | (r << 16) | (g << 8) | b;
                            }
                        }
                    }
                    bm = android.graphics.Bitmap.createBitmap(px, w, h, android.graphics.Bitmap.Config.ARGB_8888);
                    N2C.put(key, bm);
                }
                n2dst.set(0, 0, w, h);
                c.drawBitmap(bm, null, n2dst, reliefBmpPaint);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        RELIEF_DRAWABLE_SUNKEN.put(d, style == 2 ? Boolean.TRUE : Boolean.FALSE);
        RELIEF_SPEC.put(d, new ReliefSpec(SPEC_CIRCLE, 999, style, true, false, false));
        return d;
    }

    android.graphics.drawable.Drawable reliefCirclePress(final int style) {
        android.graphics.drawable.StateListDrawable sl = new android.graphics.drawable.StateListDrawable() {
            @Override protected boolean onStateChange(int[] stateSet) {
                boolean ch = super.onStateChange(stateSet);
                if (RELIEF2) { ReliefHost h = findReliefHost(this); if (h != null) h.invalidateReliefHost(); }
                return ch;
            }
        };
        sl.addState(new int[]{android.R.attr.state_pressed}, RELIEF2 ? reliefInsetTier(24, 1) : neoInset(24, true));
        sl.addState(new int[]{}, reliefCircle(style));
        RELIEF_DRAWABLE_SUNKEN.put(sl, Boolean.FALSE);
        RELIEF_SPEC.put(sl, new ReliefSpec(SPEC_CIRCLE, 999, style, true, false, true));
        return sl;
    }

    final android.graphics.Paint floorFacePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    final android.graphics.RectF floorRectF = new android.graphics.RectF();

    final class FloorRelief {
        final View view;
        final ReliefSpec spec;
        final float x, y, sx, sy, alpha;
        final int vw, vh, depth;
        final boolean pressed, focused;
        FloorRelief(View view, ReliefSpec spec, float x, float y, float sx, float sy, int vw, int vh, int depth,
                    boolean pressed, boolean focused, float alpha) {
            this.view = view; this.spec = spec; this.x = x; this.y = y; this.sx = sx; this.sy = sy;
            this.vw = vw; this.vh = vh; this.depth = depth; this.pressed = pressed; this.focused = focused;
            this.alpha = alpha;
        }
    }

    /**
     * Collects every relief background in the host tree with its current transform and alpha.
     * Parent transforms and alpha are included, so faces and shadows move, scale and fade together
     * with the text and icons inside them during any animation. The element keeps its natural size
     * here; the host draws it through the same scale matrix, so shadow bitmaps stay cached.
     */
    void collectFloorRelief(android.view.ViewGroup parent, float offX, float offY, float scaleX, float scaleY,
                            float alpha, int depth, ArrayList<FloorRelief> out) {
        int n = parent.getChildCount();
        for (int i = 0; i < n; i++) {
            View v = parent.getChildAt(i);
            if (v.getVisibility() != View.VISIBLE) continue;
            float a = alpha * v.getAlpha();
            if (a <= 0.02f) continue;
            int vw = v.getWidth(), vh = v.getHeight();
            float ownX = v.getScaleX(), ownY = v.getScaleY();
            if (vw < 4 || vh < 4 || ownX <= 0.01f || ownY <= 0.01f) continue;
            float ax = offX + scaleX * (v.getLeft() + v.getTranslationX() + v.getPivotX() * (1f - ownX));
            float ay = offY + scaleY * (v.getTop() + v.getTranslationY() + v.getPivotY() * (1f - ownY));
            float nx = scaleX * ownX, ny = scaleY * ownY;
            ReliefSpec spec = reliefSpecOf(v.getBackground());
            if (spec != null) {
                boolean pressed = spec.pressInvert && v.isPressed();
                boolean focused = spec.kind == SPEC_INSET && (spec.focused || v.isFocused());
                out.add(new FloorRelief(v, spec, ax, ay, nx, ny, vw, vh, depth, pressed, focused, a));
            }
            if (v instanceof android.view.ViewGroup) {
                if (v instanceof ReliefHost || v instanceof android.widget.ScrollView
                        || v instanceof android.widget.HorizontalScrollView || v instanceof android.widget.ListView) {
                    continue;
                }
                android.view.ViewGroup vg = (android.view.ViewGroup) v;
                if (vg.getClipChildren()) vg.setClipChildren(false);
                collectFloorRelief(vg, ax - vg.getScrollX() * nx, ay - vg.getScrollY() * ny, nx, ny, a,
                        spec != null ? depth + 1 : depth, out);
            }
        }
    }

    /** Draws the Soft Relief 2 faces and shadows of the host, behind its children (text and icons). */
    void drawFloorReliefHost(android.view.ViewGroup host, android.graphics.Canvas c) {
        if (!RELIEF2) return;
        ArrayList<FloorRelief> items = new ArrayList<>();
        collectFloorRelief(host, 0f, 0f, 1f, 1f, 1f, 0, items);
        if (items.isEmpty()) return;
        float dens = getResources().getDisplayMetrics().density;
        int maxD = 0;
        for (int i = 0; i < items.size(); i++) if (items.get(i).depth > maxD) maxD = items.get(i).depth;
        for (int d = 0; d <= maxD; d++) {
            // 1) outer shadows of every raised element at this depth (drawn behind all faces)
            for (int i = 0; i < items.size(); i++) {
                FloorRelief e = items.get(i);
                if (e.depth != d || e.pressed) continue;
                if (e.spec.kind != SPEC_RAISED && e.spec.kind != SPEC_CIRCLE) continue;
                float rad = Math.min(dpf(e.spec.rDp), Math.min(e.vw, e.vh) * 0.5f);
                int style = e.spec.kind == SPEC_CIRCLE
                        ? SoftRelief.circleOuterStyle(e.spec.tier) : SoftRelief.outerStyleForTier(e.spec.tier);
                c.save();
                c.translate(e.x, e.y);
                c.scale(e.sx, e.sy);
                SoftRelief.drawOuterShadow(c, 0f, 0f, e.vw, e.vh, rad, style, LIGHT, dens, e.alpha);
                c.restore();
            }
            // 2) faces of every element at this depth
            for (int i = 0; i < items.size(); i++) {
                FloorRelief e = items.get(i);
                if (e.depth != d) continue;
                float rad = Math.min(dpf(e.spec.rDp), Math.min(e.vw, e.vh) * 0.5f);
                int faceStyle;
                if (e.spec.kind == SPEC_INSET) {
                    if (e.spec.tier > 0) faceStyle = SoftRelief.pressedFaceForTier(e.spec.tier);
                    else if (e.spec.compact) faceStyle = e.focused ? SoftRelief.FACE_FIELD_FOCUS : SoftRelief.FACE_FIELD;
                    else faceStyle = SoftRelief.FACE_SUNKEN;
                } else if (e.spec.kind == SPEC_CIRCLE) {
                    faceStyle = e.pressed ? SoftRelief.pressedFaceForTier(1) : SoftRelief.circleFaceStyle(e.spec.tier);
                } else {
                    faceStyle = e.pressed ? SoftRelief.pressedFaceForTier(e.spec.tier) : SoftRelief.FACE_SURFACE;
                }
                c.save();
                c.translate(e.x, e.y);
                c.scale(e.sx, e.sy);
                SoftRelief.drawFace(c, 0f, 0f, e.vw, e.vh, rad, faceStyle, LIGHT, dens, e.alpha);
                c.restore();
            }
        }
    }

    class ReliefHostLinearLayout extends LinearLayout implements ReliefHost {
        ReliefHostLinearLayout(android.content.Context ctx) {
            super(ctx);
            setClipChildren(false);
            setClipToPadding(false);
        }
        @Override public void invalidateReliefHost() { invalidate(); }
        @Override protected void dispatchDraw(android.graphics.Canvas c) {
            if (RELIEF2) drawFloorReliefHost(this, c);
            super.dispatchDraw(c);
        }
    }

    class ReliefHostFrameLayout extends FrameLayout implements ReliefHost {
        ReliefHostFrameLayout(android.content.Context ctx) {
            super(ctx);
            setClipChildren(false);
            setClipToPadding(false);
        }
        @Override public void invalidateReliefHost() { invalidate(); }
        @Override protected void dispatchDraw(android.graphics.Canvas c) {
            if (RELIEF2) drawFloorReliefHost(this, c);
            super.dispatchDraw(c);
        }
    }

    void reliefTextShadow(TextView t, float sp, int color) {
        if (t != null) t.setShadowLayer(0f, 0f, 0f, 0);
    }

    class ReliefEditText extends EditText {
        ReliefEditText(android.content.Context ctx) { super(ctx); }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            if (!RELIEF2 || getText() == null || getText().length() == 0) { super.onDraw(cv); return; }
            drawReliefText(this, getPaint(), () -> super.onDraw(cv), 1f);
        }
    }

    class ReliefButton extends Button {
        ReliefButton(android.content.Context ctx) { super(ctx); }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            if (!RELIEF2 || getText() == null || getText().length() == 0) { super.onDraw(cv); return; }
            drawReliefText(this, getPaint(), () -> super.onDraw(cv), 1f);
        }
    }

    // ================= Neumorphic Theme 2 =================
    static int blend(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return 0xFF000000 | (Math.round(ar + (br - ar) * t) << 16) | (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
    }
    final android.graphics.Paint n2a = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    final android.graphics.Paint n2b = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    final android.graphics.Paint n2c = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    final android.graphics.RectF n2r = new android.graphics.RectF();
    final android.graphics.RectF n2r2 = new android.graphics.RectF();
    final android.graphics.Path n2clip = new android.graphics.Path();

    static final android.util.LruCache<String, android.graphics.Bitmap> N2C = new android.util.LruCache<String, android.graphics.Bitmap>(24 * 1024 * 1024) {
        @Override protected int sizeOf(String k, android.graphics.Bitmap b) { return b.getByteCount(); }
    };
    final android.graphics.Rect n2dst = new android.graphics.Rect();

    /** Soft Relief 2 text depth: engraved on raised surfaces, raised on sunken ones. */
    class DepthText extends TextView {
        DepthText(android.content.Context ctx) { super(ctx); }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            int col = getCurrentTextColor();
            if (RELIEF2 && getText() != null && getText().length() > 0 && android.graphics.Color.alpha(col) >= 180) {
                float k = getTextSize() >= 20f * getResources().getDisplayMetrics().scaledDensity ? 1.2f : 1f;
                drawReliefText(this, getPaint(), () -> super.onDraw(cv), k);
                return;
            }
            super.onDraw(cv);
        }
    }

    int neoRes(int normalRes, int neoRes) { return neo() ? neoRes : normalRes; }

    android.graphics.drawable.Drawable neoShadowDrawable(final int resId, final int rawTintCol) {
        final int tintCol = RELIEF ? reliefTint(rawTintCol) : rawTintCol;
        final android.graphics.drawable.Drawable base = getResources().getDrawable(resId).mutate();
        if (!neo()) {
            base.setTint(tintCol);
            return base;
        }
        final android.graphics.drawable.Drawable sh = getResources().getDrawable(resId).mutate();
        final android.graphics.drawable.Drawable hi = getResources().getDrawable(resId).mutate();
        sh.setTint(RELIEF ? (LIGHT ? 0x3C4B5060 : 0x9E06070A) : (LIGHT ? 0x2E64748B : 0x66000000));
        hi.setTint(RELIEF ? (LIGHT ? 0xEEFFFFFF : 0x16FFFFFF) : (LIGHT ? 0x88FFFFFF : 0x22FFFFFF));
        base.setTint(tintCol);
        return new android.graphics.drawable.Drawable() {
            @Override public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                if (b.isEmpty()) return;
                int pad = Math.max(1, Math.round(dpf(1.0f)));
                int l = b.left + pad, t = b.top + pad, r = Math.max(l + 1, b.right - pad), bt = Math.max(t + 1, b.bottom - pad);
                int dx = Math.max(1, Math.round(dpf(RELIEF ? 0.65f : 0.75f))), dy = Math.max(1, Math.round(dpf(RELIEF ? 0.75f : 1.0f)));
                Boolean reliefState = null;
                if (RELIEF2) {
                    Callback cb = getCallback();
                    if (cb instanceof View) reliefState = reliefSurfaceStateAt((View) cb);
                }
                if (RELIEF && !RELIEF2) {
                    // Flat surface in Soft Relief: keep clean flat icon
                } else if (RELIEF2 && reliefState == null) {
                    // Flat surface in Soft Relief 2: keep clean flat icon
                } else if (RELIEF2 && !reliefState) {
                    // Engraved into raised surface: dark top-left inner edge, light bottom-right highlight
                    sh.setBounds(l - dx, t - dx, r - dx, bt - dx);
                    sh.draw(c);
                    hi.setBounds(l + dx, t + dy, r + dx, bt + dy);
                    hi.draw(c);
                } else {
                    // Popped up from sunken surface: light top-left highlight, dark bottom-right shadow
                    hi.setBounds(l - dx, t - dx, r - dx, bt - dx);
                    hi.draw(c);
                    sh.setBounds(l + dx, t + dy, r + dx, bt + dy);
                    sh.draw(c);
                }
                base.setBounds(l, t, r, bt);
                base.draw(c);
            }
            @Override public void setAlpha(int a) { base.setAlpha(a); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { base.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return base.getIntrinsicWidth(); }
            @Override public int getIntrinsicHeight() { return base.getIntrinsicHeight(); }
        };
    }

    int neoEmojiToRes(String emoji) {
        if (emoji == null) return R.drawable.ic_neo_info;
        switch (emoji) {
            case "\uD83D\uDCB1": return R.drawable.ic_neo_display_currency;
            case "\uD83D\uDD04": return R.drawable.ic_neo_replace;
            case "\uD83D\uDD01": return R.drawable.ic_neo_recurring;
            case "\uD83D\uDCF2": return R.drawable.ic_neo_upi;
            case "\uD83C\uDFF7\uFE0F": return R.drawable.ic_neo_categories;
            case "\uD83D\uDCB3": return R.drawable.ic_neo_accounts;
            case "\uD83D\uDCC5": return R.drawable.ic_neo_calendar;
            case "\uD83D\uDD58": return R.drawable.ic_neo_activity_log;
            case "\uD83D\uDDD1\uFE0F": return R.drawable.ic_neo_trash;
            case "\u2601\uFE0F": return R.drawable.ic_neo_cloud_backup;
            case "\uD83D\uDCE4": return R.drawable.ic_neo_export;
            case "\uD83D\uDD12": return R.drawable.ic_neo_lock;
            case "\uD83C\uDFA8": return R.drawable.ic_neo_theme;
            case "\uD83D\uDD10": return R.drawable.ic_neo_lock;
            case "\uD83D\uDD11": return R.drawable.ic_neo_key;
            case "\uD83D\uDEE1\uFE0F": return R.drawable.ic_neo_shield;
            case "\u23F1\uFE0F": return R.drawable.ic_neo_clock;
            case "\uD83D\uDC46": return R.drawable.ic_neo_fingerprint;
            case "\uD83D\uDD13": return R.drawable.ic_neo_unlock;
            case "\uD83D\uDC41\uFE0F": return R.drawable.ic_neo_privacy_screen;
            case "\uD83D\uDCCB": return R.drawable.ic_neo_duplicate;
            case "\uD83D\uDCCE": return R.drawable.ic_neo_attach;
            case "\uD83D\uDCC2": return R.drawable.ic_neo_restore_folder;
            case "\uD83D\uDDA5\uFE0F": return R.drawable.ic_neo_nas;
            case "\u2B06\uFE0F": return R.drawable.ic_neo_backup_now;
            case "\uD83D\uDCC1": return R.drawable.ic_neo_folder_backup;
            case "\u2699\uFE0F": return R.drawable.ic_neo_settings;
            case "\uD83D\uDCBE": return R.drawable.ic_neo_json;
            case "\uD83D\uDDC3\uFE0F": return R.drawable.ic_neo_zip;
            case "\uD83D\uDCE5": return R.drawable.ic_neo_restore_file;
            case "\uD83C\uDFE6": return R.drawable.ic_neo_import_csv;
            case "\u23F0": return R.drawable.ic_neo_nas_schedule;
            case "\u26A1": return R.drawable.ic_neo_sync_drive;
            case "\uD83D\uDD0D": return R.drawable.ic_neo_server_test;
            case "\u2B07\uFE0F": return R.drawable.ic_neo_restore_nas;
            case "\uD83E\uDDF9": return R.drawable.ic_neo_clear_nas;
            case "\uD83D\uDCE7": return R.drawable.ic_neo_gmail_connect;
            case "\uD83E\uDD1D": return R.drawable.ic_neo_debt;
            case "\uD83C\uDFAF": return R.drawable.ic_neo_target;
            case "\uD83D\uDCCA": return R.drawable.ic_neo_report;
            case "\u26A0\uFE0F": return R.drawable.ic_neo_warning;
            case "\uD83D\uDEA8": return R.drawable.ic_neo_siren;
            case "\u2139\uFE0F": return R.drawable.ic_neo_info;
            default: return R.drawable.ic_neo_info;
        }
    }

    android.graphics.drawable.Drawable glassGrad(int rDp, boolean compact) {
        if ("liquid".equals(THEME)) return liquidGlassDrawable(rDp, compact);
        if ("aurora".equals(THEME)) return auroraGlass(rDp, compact, false);
        if (neo()) return neoRaised(rDp, compact);
        int[] cols = LIGHT
                ? (compact ? new int[]{0xFFFFFFFF, 0xFFF3EEFF} : new int[]{0xFFFFFFFF, 0xFFF6F1FF, 0xFFEDE9FE})
                : new int[]{0xFF0E0E14, 0xFF09090D};
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        g.setCornerRadius(dp(rDp));
        g.setStroke(dp(1), LIGHT ? 0x227C3AED : 0xFF262634);
        return g;
    }

    LinearLayout card() {
        LinearLayout l = new LinearLayout(this) {
            @Override public void addView(View c, int i, android.view.ViewGroup.LayoutParams p) {
                if (getChildCount() == 0 && c instanceof TextView && ((TextView) c).getCurrentTextColor() == DIM && ((TextView) c).getTextSize() > 0) {
                    TextView t = (TextView) c; t.setTypeface(fontSemi()); t.setLetterSpacing(RELIEF2 ? 0.01f : 0.02f); t.setPadding(0, 0, 0, dp(RELIEF2 ? 10 : 6));
                }
                super.addView(c, i, p);
            }
        };
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(RELIEF ? 20 : (neo() ? 22 : 18)), dp(RELIEF ? 18 : (neo() ? 20 : 16)), dp(RELIEF ? 20 : (neo() ? 22 : 18)), dp(RELIEF ? 18 : (neo() ? 20 : 14)));
        if (neo()) { l.setClipChildren(false); l.setClipToPadding(false); }
        l.setBackground(RELIEF ? (RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised25D(15, false)) : glassGrad(24, false));
        if ("liquid".equals(THEME)) glowViews.add(l);
        if (LIGHT && !neo()) shadow(l, 6, 0xFF2B3A8F);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 0 : 10)), 0, dp(RELIEF2 ? 4 : (RELIEF ? 0 : 2))); l.setLayoutParams(p); return l;
    }
    /** Hero card with a gradient and soft decorative circles (used for the total balance). */
    LinearLayout hero() {
        LinearLayout l = new LinearLayout(this) {
            @Override protected void onDraw(android.graphics.Canvas c) {
                if (!RELIEF) {
                    android.graphics.Path clip = new android.graphics.Path(); clip.addRoundRect(new android.graphics.RectF(0, 0, getWidth(), getHeight()), dp(28), dp(28), android.graphics.Path.Direction.CW);
                    c.save(); c.clipPath(clip);
                    android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG); pt.setColor(0x1AFFFFFF);
                    c.drawCircle(getWidth() - dp(24), dp(6), dp(86), pt); c.drawCircle(getWidth() - dp(96), getHeight() + dp(14), dp(70), pt); pt.setColor(0x10FFFFFF); c.drawCircle(dp(10), getHeight() * 0.9f, dp(54), pt);
                    c.restore();
                }
                super.onDraw(c);
            }
        };
        l.setWillNotDraw(false); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(RELIEF ? 22 : (neo() ? 26 : 22)), dp(RELIEF ? 18 : (neo() ? 24 : 20)), dp(RELIEF ? 22 : (neo() ? 26 : 22)), dp(RELIEF ? 18 : (neo() ? 24 : 20)));
        if (RELIEF) {
            l.setClipChildren(false); l.setClipToPadding(false);
            l.setBackground(RELIEF2 ? neoRaisedTier25D(28, 2) : neoRaised25D(28, false));
        } else if (neo()) {
            l.setBackground(new android.graphics.drawable.Drawable() {
                final android.graphics.Paint sp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                final android.graphics.Paint fp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                final android.graphics.Paint ep = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                final android.graphics.RectF r = new android.graphics.RectF();
                final android.graphics.RectF r2 = new android.graphics.RectF();
                @Override public void draw(android.graphics.Canvas c) {
                    int w = getBounds().width(), h = getBounds().height();
                    if (w <= 0 || h <= 0) return;
                    float pad = dpf(5.5f), rad = dpf(28), off = dpf(3f);
                    r.set(pad, pad, w - pad, h - pad);
                    int dark = LIGHT ? (HERO2 & 0xFFFFFF) : 0x06080E;
                    int hi = LIGHT ? 0xFFFFFF : 0x3D475C;
                    int aD = LIGHT ? 0x38 : 0x90, aH = LIGHT ? 0xB0 : 0x46;
                    sp.setStyle(android.graphics.Paint.Style.FILL);
                    for (int i = 7; i >= 0; i--) {
                        float gr = i * dpf(0.68f), fall = (1f - i / 8f); fall = fall * fall;
                        r2.set(r.left - gr + off, r.top - gr + off, r.right + gr + off, r.bottom + gr + off);
                        sp.setColor((Math.round(aD * fall) << 24) | dark);
                        c.drawRoundRect(r2, rad + gr, rad + gr, sp);
                        r2.set(r.left - gr - off * 0.8f, r.top - gr - off * 0.8f, r.right + gr - off * 0.8f, r.bottom + gr - off * 0.8f);
                        sp.setColor((Math.round(aH * fall) << 24) | hi);
                        c.drawRoundRect(r2, rad + gr, rad + gr, sp);
                    }
                    fp.setStyle(android.graphics.Paint.Style.FILL);
                    fp.setShader(new android.graphics.LinearGradient(r.left, r.top, r.right, r.bottom, HERO1, HERO2, android.graphics.Shader.TileMode.CLAMP));
                    c.drawRoundRect(r, rad, rad, fp);
                    ep.setStyle(android.graphics.Paint.Style.STROKE); ep.setStrokeWidth(dpf(1.4f));
                    ep.setShader(new android.graphics.LinearGradient(r.left, r.top, r.right, r.bottom, 0xAAFFFFFF, 0x33000000, android.graphics.Shader.TileMode.CLAMP));
                    c.drawRoundRect(r, rad, rad, ep);
                }
                @Override public void setAlpha(int alpha) {}
                @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
                @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            });
        } else {
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, "liquid".equals(THEME) ? new int[]{0xD97C3AED, 0xD92563EB, 0xD90F172A} : "aurora".equals(THEME) ? new int[]{0xFF9675FF, 0xFF536DFA, 0xFF36C9E8} : new int[]{HERO2, HERO1, 0xFF4C1D95}); g.setCornerRadius(dp(28)); g.setStroke(dp(1), "liquid".equals(THEME) ? 0x6638BDF8 : 0x44FFFFFF); l.setBackground(g);
            shadow(l, 16, tint(HERO1, 0xFF));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, dp(RELIEF2 ? 6 : (RELIEF ? 2 : 10)), 0, dp(RELIEF2 ? 6 : (RELIEF ? 0 : 2))); l.setLayoutParams(p); return l;
    }
    class AutoFitTextView extends TextView {
        final float maxPx;
        AutoFitTextView(String t, float sp, int c) {
            super(MainActivity.this);
            maxPx = sp * getResources().getDisplayMetrics().scaledDensity;
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, maxPx);
            setTextColor(c);
            setSingleLine(true);
            setMaxLines(1);
            setIncludeFontPadding(false);
            setText(t);
            if (neo()) {
                if (RELIEF2) {
                    setTypeface(AppFont.get(MainActivity.this, sp >= 18 ? AppFont.BOLD : AppFont.SEMIBOLD));
                    setLetterSpacing(sp >= 22 ? -0.025f : -0.005f);
                } else {
                    setTypeface((sp >= 18 ? fontBold() : fontSemi()));
                    setLetterSpacing(sp >= 22 ? -0.02f : -0.005f);
                }
                neoText(this, sp, c);
            }
        }
        void refit(int w) {
            if (w <= 0) return;
            int avail = w - getPaddingLeft() - getPaddingRight() - dp(4);
            if (avail <= 0) return;
            CharSequence cs = getText();
            if (cs == null || cs.length() == 0) return;
            String str = cs.toString();
            float minPx = 7.5f * getResources().getDisplayMetrics().scaledDensity;
            float sz = maxPx;
            float curSz = getTextSize();
            android.text.TextPaint p = new android.text.TextPaint(getPaint());
            p.setTextSize(sz);
            while (sz > minPx && p.measureText(str) > avail) {
                sz -= 0.75f;
                p.setTextSize(sz);
            }
            if (Math.abs(curSz - sz) > 0.4f) {
                super.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, sz);
            }
        }
        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w != oldw) refit(w);
        }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            if (RELIEF2 && getText() != null && getText().length() > 0) {
                float k = getTextSize() >= 20f * getResources().getDisplayMetrics().scaledDensity ? 1.2f : 1f;
                drawReliefText(this, getPaint(), () -> super.onDraw(cv), k);
                return;
            }
            super.onDraw(cv);
        }
        @Override protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
            super.onTextChanged(text, start, lengthBefore, lengthAfter);
            if (getWidth() > 0) refit(getWidth());
        }
    }
    AutoFitTextView fitTv(String t, float sp, int c) { return new AutoFitTextView(t, sp, c); }

    LinearLayout row(String l, String r, int rc) {
        LinearLayout x = new LinearLayout(this); x.setGravity(Gravity.CENTER_VERTICAL); x.setPadding(0, dp(RELIEF2 ? 9 : 7), 0, dp(RELIEF2 ? 9 : 7)); x.setBackground(rowRipple());
        TextView a = tv(l, 15, TXT);
        AutoFitTextView b = fitTv(r, 15, rc); b.setGravity(Gravity.END); b.setTypeface(medium()); b.setPadding(dp(10), 0, 0, 0); b.setMaxWidth(dp(170));
        x.addView(a, new LinearLayout.LayoutParams(0, -2, 1)); x.addView(b, new LinearLayout.LayoutParams(-2, -2)); press(x); return x;
    }
    float kbDownX = 0f, kbDownY = 0f;
    boolean kbMoved = false, kbSwipeHid = false;
    long lastEtTapMs = 0L;
    int lastEtTapId = 0;
    void hideKeyboard(View v) {
        android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) {
            View tok = v != null ? v : getCurrentFocus();
            if (tok != null) im.hideSoftInputFromWindow(tok.getWindowToken(), 0);
        }
    }
    void showKeyboard(View v) {
        if (v == null) return;
        v.requestFocus();
        android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.showSoftInput(v, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }
    View findViewTypeAt(View v, float rawX, float rawY, Class<?> cls) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View found = findViewTypeAt(vg.getChildAt(i), rawX, rawY, cls);
                if (found != null) return found;
            }
        }
        if (cls.isInstance(v)) {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            if (rawX >= loc[0] && rawX <= loc[0] + v.getWidth() && rawY >= loc[1] && rawY <= loc[1] + v.getHeight()) {
                return v;
            }
        }
        return null;
    }
    void handleKeyboardTouch(final View root, final View focused, MotionEvent ev) {
        if (root == null || ev == null) return;
        int act = ev.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            kbDownX = ev.getRawX();
            kbDownY = ev.getRawY();
            kbMoved = false;
            kbSwipeHid = false;
        } else if (act == MotionEvent.ACTION_MOVE) {
            float dx = ev.getRawX() - kbDownX;
            float dy = ev.getRawY() - kbDownY;
            if (Math.hypot(dx, dy) > dp(14)) kbMoved = true;
            if (!kbSwipeHid && Math.abs(dx) > dp(34) && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                kbSwipeHid = true;
                hideKeyboard(focused != null ? focused : root);
                if (focused instanceof EditText) focused.clearFocus();
            }
        } else if (act == MotionEvent.ACTION_UP) {
            if (!kbMoved && !kbSwipeHid) {
                final EditText hitEt = (EditText) findViewTypeAt(root, ev.getRawX(), ev.getRawY(), EditText.class);
                if (hitEt != null) {
                    long now = System.currentTimeMillis();
                    if (hitEt.hashCode() == lastEtTapId && (now - lastEtTapMs) < 420L) {
                        lastEtTapMs = 0L;
                        lastEtTapId = 0;
                        hitEt.post(() -> {
                            hitEt.clearFocus();
                            hideKeyboard(hitEt);
                        });
                        hitEt.postDelayed(() -> hideKeyboard(hitEt), 60L);
                    } else {
                        lastEtTapMs = now;
                        lastEtTapId = hitEt.hashCode();
                        hitEt.post(() -> showKeyboard(hitEt));
                    }
                } else if (findViewTypeAt(root, ev.getRawX(), ev.getRawY(), Spinner.class) == null) {
                    lastEtTapMs = 0L;
                    lastEtTapId = 0;
                    hideKeyboard(focused != null ? focused : root);
                    if (focused instanceof EditText) focused.clearFocus();
                }
            }
        }
    }
    void attachSwipeUpHideKeyboard(final View v) {
        final float[] downX = {0f}, downY = {0f};
        final boolean[] active = {false};
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { downX[0] = e.getRawX(); downY[0] = e.getRawY(); active[0] = true; }
            else if (a == MotionEvent.ACTION_MOVE && active[0]) {
                float dx = e.getRawX() - downX[0], dy = e.getRawY() - downY[0];
                if (Math.abs(dx) > dp(34) && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                    active[0] = false;
                    hideKeyboard(v);
                }
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) { active[0] = false; }
            return false;
        });
    }
    ScrollView wrap(LinearLayout f) {
        ScrollView s = new ScrollView(this); s.setClipToPadding(false); s.setScrollbarFadingEnabled(false);
        f.setPadding(dp(NEO3 ? 22 : (RELIEF ? 18 : 20)), dp(NEO3 ? 14 : (RELIEF ? 8 : 14)), dp(NEO3 ? 22 : (RELIEF ? 18 : 20)), dp(NEO3 ? 24 : (RELIEF ? 16 : 24)));
        if (RELIEF2) {
            f.setClipChildren(false); f.setClipToPadding(false);
            ReliefHostFrameLayout host = new ReliefHostFrameLayout(this);
            host.addView(f, new FrameLayout.LayoutParams(-1, -2));
            s.addView(host);
        } else {
            s.addView(f);
        }
        attachSwipeUpHideKeyboard(s);
        return s;
    }
    void pick(String title, String[] items, Pick p) { pick(title, items, -1, p); }
    void pick(final String title, final String[] items, final int selectedIdx, final Pick p) {
        final boolean isFormatPicker = "Format".equals(title);
        final boolean isCurrencyPicker = title != null && title.toLowerCase().contains("currency");
        final boolean isThemePicker = "Choose theme".equals(title);
        final boolean useSheet = NEO3 && items != null && items.length > 5;
        final boolean[] acted = {false};
        android.widget.BaseAdapter ad = new android.widget.BaseAdapter() {
            @Override public int getCount() { return items == null ? 0 : items.length; }
            @Override public Object getItem(int pos) { return items[pos]; }
            @Override public long getItemId(int pos) { return pos; }
            @Override public View getView(int pos, View cv, android.view.ViewGroup parent) {
                LinearLayout wrap = RELIEF2 ? new ReliefHostLinearLayout(MainActivity.this) : new LinearLayout(MainActivity.this);
                wrap.setOrientation(LinearLayout.VERTICAL);
                wrap.setPadding(dp(RELIEF2 ? 8 : 4), dp(RELIEF2 ? 4 : (RELIEF ? 1 : 4)), dp(RELIEF2 ? 8 : 4), dp(RELIEF2 ? 4 : (RELIEF ? 1 : 4)));
                if (neo()) { wrap.setClipChildren(false); wrap.setClipToPadding(false); }

                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(48));
                boolean isSel = (pos == selectedIdx);
                int selCol = LIGHT ? GOLD : CYAN;

                if (neo()) {
                    row.setPadding(dp(16), dp(RELIEF ? 14 : 12), dp(14), dp(RELIEF ? 14 : 12));
                    if (RELIEF) row.setMinimumHeight(dp(50));
                    row.setBackground(isSel ? neoInset(14, true) : (RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true)));
                } else {
                    row.setPadding(dp(18), dp(12), dp(18), dp(12));
                    if (isSel) {
                        GradientDrawable selBg = new GradientDrawable();
                        selBg.setColor(tint(selCol, LIGHT ? 0x1A : 0x24));
                        selBg.setCornerRadius(dp(12));
                        row.setBackground(selBg);
                    }
                }

                if (neo() && isFormatPicker) {
                    int fmtIcon = pos == 0 ? R.drawable.ic_neo_modal_csv : (pos == 1 ? R.drawable.ic_neo_xls : R.drawable.ic_neo_pdf);
                    int fmtCol = pos == 0 ? GREEN : (pos == 1 ? CYAN : RED);
                    LinearLayout icBox = new LinearLayout(MainActivity.this);
                    icBox.setGravity(Gravity.CENTER);
                    icBox.setBackground(neoInset(10, true));
                    ImageView iv = new ImageView(MainActivity.this);
                    iv.setImageDrawable(neoShadowDrawable(fmtIcon, fmtCol));
                    icBox.addView(iv, new LinearLayout.LayoutParams(dp(18), dp(18)));
                    LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(32), dp(32));
                    icLp.setMargins(0, 0, dp(12), 0);
                    row.addView(icBox, icLp);
                }

                if (NEO3 && isCurrencyPicker && items[pos] != null) {
                    String sym = items[pos].startsWith("INR") ? "₹" : (items[pos].startsWith("USD") ? "$" : (items[pos].startsWith("EUR") ? "€" : (items[pos].startsWith("GBP") ? "£" : items[pos].substring(0, Math.min(2, items[pos].length())))));
                    TextView badge = new TextView(MainActivity.this);
                    badge.setText(sym);
                    badge.setTextSize(15);
                    badge.setTypeface(AppFont.display(MainActivity.this, AppFont.BOLD));
                    badge.setTextColor(isSel ? (LIGHT ? 0xFF2E46BD : 0xFFB5C2FF) : TXT);
                    badge.setGravity(Gravity.CENTER);
                    GradientDrawable bBg = rr(isSel ? (LIGHT ? 0x1F4C6BF5 : 0x268C9FFF) : (LIGHT ? 0x141D232E : 0x14FFFFFF), 11);
                    badge.setBackground(bBg);
                    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                    bLp.setMargins(0, 0, dp(12), 0);
                    row.addView(badge, bLp);
                } else if (NEO3 && isThemePicker && items[pos] != null) {
                    int sw = items[pos].contains("Soft Ledger") ? 0xFF4C6BF5
                            : (items[pos].contains("AMOLED") ? 0xFF0A0A10
                            : (items[pos].contains("White") ? 0xFFFFFFFF
                            : (items[pos].contains("Soft Relief 2") ? 0xFF7D8AA6 : 0xFF94A3B8)));
                    View dot = new View(MainActivity.this);
                    GradientDrawable dBg = new GradientDrawable();
                    dBg.setShape(GradientDrawable.OVAL);
                    dBg.setColor(sw);
                    dBg.setStroke(Math.max(1, dp(1)), LIGHT ? 0x331D232E : 0x44FFFFFF);
                    dot.setBackground(dBg);
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(20), dp(20));
                    dLp.setMargins(0, 0, dp(14), 0);
                    row.addView(dot, dLp);
                }
                TextView lbl = tv(items[pos], 15, isSel ? (NEO3 ? (LIGHT ? 0xFF2E46BD : 0xFFB5C2FF) : selCol) : TXT);
                if (NEO3) lbl.setTypeface(AppFont.body(MainActivity.this, isSel ? AppFont.SEMIBOLD : AppFont.MEDIUM));
                lbl.setTextSize(15.5f);
                if (isSel) lbl.setTypeface(fontBold());
                if (neo()) neoText(lbl, 15, isSel ? selCol : TXT);
                row.addView(lbl, new LinearLayout.LayoutParams(0, -2, 1f));

                if (NEO3) {
                    int accentCol = LIGHT ? 0xFF4C6BF5 : 0xFF8C9FFF;
                    FrameLayout radio = new FrameLayout(MainActivity.this);
                    GradientDrawable ring = new GradientDrawable();
                    ring.setShape(GradientDrawable.OVAL);
                    ring.setColor(isSel ? tint(accentCol, LIGHT ? 0x1A : 0x26) : 0x00000000);
                    ring.setStroke(dp(2), isSel ? accentCol : (LIGHT ? 0x55596276 : 0x55A4ABBB));
                    radio.setBackground(ring);
                    if (isSel) {
                        View inner = new View(MainActivity.this);
                        GradientDrawable iBg = new GradientDrawable();
                        iBg.setShape(GradientDrawable.OVAL);
                        iBg.setColor(accentCol);
                        inner.setBackground(iBg);
                        FrameLayout.LayoutParams iLp = new FrameLayout.LayoutParams(dp(10), dp(10));
                        iLp.gravity = Gravity.CENTER;
                        radio.addView(inner, iLp);
                    }
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                    rLp.setMargins(dp(12), 0, 0, 0);
                    row.addView(radio, rLp);
                } else if (isSel) {
                    if (neo()) {
                        LinearLayout tickBox = new LinearLayout(MainActivity.this);
                        tickBox.setGravity(Gravity.CENTER);
                        GradientDrawable tbBg = new GradientDrawable();
                        tbBg.setColor(tint(selCol, LIGHT ? 0x22 : 0x2C));
                        tbBg.setCornerRadius(dp(10));
                        tickBox.setBackground(tbBg);
                        ImageView tickIv = new ImageView(MainActivity.this);
                        tickIv.setImageDrawable(neoShadowDrawable(R.drawable.ic_neo_modal_tick, selCol));
                        tickBox.addView(tickIv, new LinearLayout.LayoutParams(dp(16), dp(16)));
                        LinearLayout.LayoutParams tkLp = new LinearLayout.LayoutParams(dp(26), dp(26));
                        tkLp.setMargins(dp(10), 0, 0, 0);
                        row.addView(tickBox, tkLp);
                    } else {
                        TextView tick = tv("✓", 16, selCol);
                        tick.setTypeface(fontBold());
                        tick.setPadding(dp(10), 0, 0, 0);
                        row.addView(tick, new LinearLayout.LayoutParams(-2, -2));
                    }
                }
                wrap.addView(row, new LinearLayout.LayoutParams(-1, -2));
                return wrap;
            }
        };
        final AlertDialog dlg = new TB().setTitle(title).setAdapter(ad, (d, i) -> {
            if (acted[0]) return;
            acted[0] = true;
            p.on(i);
        }).create();
        if (useSheet) {
            dlg.setOnShowListener(x -> {
                styleTBDialog(dlg);
                if (dlg.getWindow() != null) {
                    android.view.Window w = dlg.getWindow();
                    w.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    w.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                    w.setBackgroundDrawableResource(LIGHT ? R.drawable.mf_sl_sheet_bg_light : R.drawable.mf_sl_sheet_bg_dark);
                    w.setWindowAnimations(R.style.MFSheetAnim_SoftLedger);
                    w.setDimAmount(LIGHT ? 0.42f : 0.62f);
                }
            });
            if (dlg.getWindow() != null) {
                dlg.getWindow().setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                dlg.getWindow().setWindowAnimations(R.style.MFSheetAnim_SoftLedger);
            }
        }
        dlg.show();
    }
    Button small(String t, View.OnClickListener l) {
        int c = t.contains("Income") ? GREEN : t.contains("Expense") ? RED : GOLD;
        Button b = RELIEF ? new ReliefButton(this) : new Button(this); b.setText(t); b.setAllCaps(false); b.setTextSize(12); b.setTypeface(medium()); b.setTextColor(c); b.setSingleLine(true);
        b.setBackground(RELIEF ? neoRipple(16, c, reliefPressDrawable(16, 1, true)) : new InsetDrawable(ripple(tint(c, 0x33), rr(tint(c, LIGHT ? 0x1A : 0x26), 16), 16), dp(3)));
        b.setMinHeight(0); b.setMinimumHeight(dp(44)); b.setMinWidth(0); b.setMinimumWidth(0); b.setPadding(dp(RELIEF ? 12 : 4), dp(RELIEF ? 8 : 2), dp(RELIEF ? 12 : 4), dp(RELIEF ? 8 : 2)); b.setStateListAnimator(null); press(b);
        b.setOnClickListener(l); return b;
    }
    LinearLayout actionTile(final String title, final String amtText, final int color, final int iconKind, final float targetFill, final View.OnClickListener onClick) {
        final float[] animFill = {Math.min(targetFill, 0.12f)};
        final LinearLayout tile = new LinearLayout(this) {
            final android.graphics.Path clipP = new android.graphics.Path();
            final android.graphics.Path waveP = new android.graphics.Path();
            final android.graphics.RectF rF = new android.graphics.RectF();
            final android.graphics.Paint wP1 = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint wP2 = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth(), h = getHeight();
                if (!RELIEF && w > 0 && h > 0) {
                    float rad = neo() ? dp(18) : dp(22), pad = neo() ? dp(5) : dp(1);
                    rF.set(pad, pad, w - pad, h - pad);
                    clipP.reset();
                    clipP.addRoundRect(rF, rad, rad, android.graphics.Path.Direction.CW);
                    c.save();
                    c.clipPath(clipP);
                    float levelY = h * (1f - animFill[0]);
                    float amp = dp(6);
                    // Back wave
                    waveP.reset();
                    waveP.moveTo(0, levelY + dp(2));
                    waveP.cubicTo(w * 0.28f, levelY - amp, w * 0.65f, levelY + amp * 1.1f, w, levelY - dp(1));
                    waveP.lineTo(w, h); waveP.lineTo(0, h); waveP.close();
                    wP2.setColor(tint(color, RELIEF ? 0x0C : (LIGHT ? 0x16 : 0x1E)));
                    c.drawPath(waveP, wP2);
                    // Front wave
                    waveP.reset();
                    waveP.moveTo(0, levelY + dp(4));
                    waveP.cubicTo(w * 0.32f, levelY + amp * 1.15f, w * 0.70f, levelY - amp * 0.9f, w, levelY + dp(2));
                    waveP.lineTo(w, h); waveP.lineTo(0, h); waveP.close();
                    wP1.setColor(tint(color, RELIEF ? 0x14 : (LIGHT ? 0x26 : 0x34)));
                    c.drawPath(waveP, wP1);
                    c.restore();
                }
                super.onDraw(c);
            }
        };
        tile.setWillNotDraw(false);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(dp(RELIEF ? 16 : (neo() ? 16 : 12)), dp(RELIEF ? 15 : (neo() ? 16 : 14)), dp(RELIEF ? 16 : (neo() ? 16 : 12)), dp(RELIEF ? 15 : (neo() ? 18 : 16)));
        tile.setBackground(RELIEF ? neoRipple(22, color, reliefPressDrawable(22, 2, true)) : glassGrad(22, false));
        if ("liquid".equals(THEME)) glowViews.add(tile);
        if (LIGHT && !neo()) shadow(tile, 6, 0xFF2B3A8F);

        View badge = new View(this) {
            final android.graphics.Paint bp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            final android.graphics.Paint ip = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(android.graphics.Canvas c) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy);
                bp.setStyle(android.graphics.Paint.Style.FILL);
                bp.setColor(tint(color, LIGHT ? 0x24 : 0x33));
                c.drawCircle(cx, cy, r, bp);
                ip.setStyle(android.graphics.Paint.Style.STROKE);
                ip.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                ip.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                ip.setStrokeWidth(2.4f * getResources().getDisplayMetrics().density);
                ip.setColor(color);
                float d = r * 0.40f;
                if (iconKind == 0) { // Filled down triangle (Income)
                    bp.setColor(color);
                    android.graphics.Path tri = new android.graphics.Path();
                    tri.moveTo(cx, cy + d * 0.85f);
                    tri.lineTo(cx - d * 0.90f, cy - d * 0.65f);
                    tri.lineTo(cx + d * 0.90f, cy - d * 0.65f);
                    tri.close();
                    c.drawPath(tri, bp);
                } else if (iconKind == 1) { // Filled up triangle (Expenses)
                    bp.setColor(color);
                    android.graphics.Path tri = new android.graphics.Path();
                    tri.moveTo(cx, cy - d * 0.85f);
                    tri.lineTo(cx - d * 0.90f, cy + d * 0.65f);
                    tri.lineTo(cx + d * 0.90f, cy + d * 0.65f);
                    tri.close();
                    c.drawPath(tri, bp);
                } else if (iconKind == 2) { // Two-way arrows (Debt / Transfer)
                    float ox = d * 0.42f;
                    c.drawLine(cx - ox, cy - d * 0.85f, cx - ox, cy + d * 0.85f, ip);
                    c.drawLine(cx - ox - d * 0.42f, cy + d * 0.35f, cx - ox, cy + d * 0.85f, ip);
                    c.drawLine(cx + ox, cy + d * 0.85f, cx + ox, cy - d * 0.85f, ip);
                    c.drawLine(cx + ox + d * 0.42f, cy - d * 0.35f, cx + ox, cy - d * 0.85f, ip);
                } else { // Diagonal send/instant arrow (UPI)
                    c.drawLine(cx - d * 0.7f, cy + d * 0.7f, cx + d * 0.7f, cy - d * 0.7f, ip);
                    c.drawLine(cx - d * 0.05f, cy - d * 0.7f, cx + d * 0.7f, cy - d * 0.7f, ip);
                    c.drawLine(cx + d * 0.7f, cy - d * 0.7f, cx + d * 0.7f, cy + d * 0.05f, ip);
                }
            }
        };
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(42), dp(42));
        blp.setMargins(0, 0, 0, dp(8));
        if (neo()) {
            ImageView neoBadge = new ImageView(this);
            int nRes = iconKind == 0 ? R.drawable.ic_neo_plan_income : (iconKind == 1 ? R.drawable.ic_neo_plan_expense : (iconKind == 2 ? R.drawable.ic_neo_debt : R.drawable.ic_neo_upi));
            neoBadge.setImageDrawable(neoShadowDrawable(nRes, color));
            neoBadge.setPadding(dp(RELIEF ? 9 : 10), dp(RELIEF ? 9 : 10), dp(RELIEF ? 9 : 10), dp(RELIEF ? 9 : 10));
            neoBadge.setBackground(RELIEF ? reliefCircle(2) : neoRaised(21, true));
            tile.addView(neoBadge, blp);
        } else {
            tile.addView(badge, blp);
        }

        TextView tTitle = tv(title, 13, TXT);
        tTitle.setTypeface(medium());
        tTitle.setIncludeFontPadding(false);
        tTitle.setGravity(Gravity.CENTER);
        tTitle.setSingleLine(true);
        tile.addView(tTitle, new LinearLayout.LayoutParams(-1, -2));

        AutoFitTextView tAmt = fitTv(amtText, 16, color);
        tAmt.setTypeface(fontBold());
        tAmt.setGravity(Gravity.CENTER);
        tAmt.setSingleLine(true);
        tAmt.setPadding(0, dp(2), 0, 0);
        tile.addView(tAmt, new LinearLayout.LayoutParams(-1, -2));

        tile.setOnClickListener(onClick);
        press(tile);

        android.animation.ValueAnimator wa = android.animation.ValueAnimator.ofFloat(0.08f, targetFill);
        wa.setDuration(600);
        wa.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        wa.addUpdateListener(a -> { animFill[0] = (float) a.getAnimatedValue(); tile.invalidate(); });
        wa.start();

        return tile;
    }

    LinearLayout quick() { return quick(false); }
    LinearLayout quick(boolean home) {
        String disp = db.get("disp", "INR");
        long[] r = range();
        long[] t = db.totals(r[0], r[1], disp);
        long[] dtot = db.debtTotals(disp);
        long[] utot = db.upiTotals(disp);
        long debtSum = dtot[0] + dtot[1];
        long upiSum = utot[0] + utot[1];
        long flowMax = Math.max(1L, Math.max(t[0], t[1]));
        long allMax = Math.max(flowMax, Math.max(debtSum, upiSum));

        float inFill = t[0] <= 0 ? 0.13f : Math.min(0.72f, 0.18f + 0.52f * ((float) t[0] / (float) flowMax));
        float outFill = t[1] <= 0 ? 0.13f : Math.min(0.72f, 0.18f + 0.52f * ((float) t[1] / (float) flowMax));
        float debtFill = debtSum <= 0 ? 0.13f : Math.min(0.72f, 0.18f + 0.52f * ((float) debtSum / (float) allMax));
        float upiFill = upiSum <= 0 ? 0.13f : Math.min(0.72f, 0.18f + 0.52f * ((float) upiSum / (float) allMax));

        LinearLayout wrap = new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL);
        if (neo()) { wrap.setClipChildren(false); wrap.setClipToPadding(false); }

        LinearLayout row1 = new LinearLayout(this); if (neo()) row1.setClipChildren(false);
        LinearLayout tIn = actionTile("Income", Db.fmt(t[0], disp), GREEN, 0, inFill, x -> txDialog("INCOME", -1, false));
        LinearLayout tOut = actionTile("Expenses", Db.fmt(t[1], disp), RED, 1, outFill, x -> txDialog("EXPENSE", -1, false));
        LinearLayout.LayoutParams lpL = new LinearLayout.LayoutParams(0, -2, 1); lpL.setMargins(0, 0, dp(RELIEF2 ? 8 : (RELIEF ? 0 : 5)), 0);
        LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, -2, 1); lpR.setMargins(dp(RELIEF2 ? 8 : (RELIEF ? 0 : 5)), 0, 0, 0);
        row1.addView(tIn, lpL); row1.addView(tOut, lpR);
        wrap.addView(row1);

        LinearLayout row2 = new LinearLayout(this); if (neo()) row2.setClipChildren(false);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(-1, -2); r2lp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 0 : 10)), 0, 0);
        row2.setLayoutParams(r2lp);
        final View tThird;
        if (true) {
            final FrameLayout debtBox = new FrameLayout(this);
            final LinearLayout debtFace = actionTile("Debt", Db.fmt(debtSum, disp), GOLD, 2, debtFill, null);
            final LinearLayout debtMenu = new LinearLayout(this);
            debtMenu.setOrientation(LinearLayout.VERTICAL);
            debtMenu.setGravity(Gravity.CENTER);
            debtMenu.setPadding(dp(10), dp(NEO3 ? 8 : 10), dp(10), dp(NEO3 ? 8 : 10));
            debtMenu.setBackground(RELIEF2 ? neoRaisedTier25D(22, 2) : glassGrad(22, false));
            if ("liquid".equals(THEME)) glowViews.add(debtMenu);
            if (LIGHT && !neo()) shadow(debtMenu, 6, 0xFF2B3A8F);

            Button bLent = small("Lent · " + Db.fmt(dtot[0], disp), x -> { debtKindFilter = "LENT"; tab = 5; sub = "debt"; debtFromHome = true; render(); });
            Button bBor = small("Borrowed · " + Db.fmt(dtot[1], disp), x -> { debtKindFilter = "BORROWED"; tab = 5; sub = "debt"; debtFromHome = true; render(); });
            bLent.setTextColor(GREEN); bBor.setTextColor(RED);
            if (NEO3) {
                for (Button dbBtn : new Button[]{bLent, bBor}) {
                    dbBtn.setMinHeight(0);
                    dbBtn.setMinimumHeight(dp(34));
                    dbBtn.setPadding(dp(8), dp(6), dp(8), dp(6));
                    dbBtn.setMaxLines(1);
                    dbBtn.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        dbBtn.setAutoSizeTextTypeUniformWithConfiguration(9, 12, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
                    } else {
                        dbBtn.setTextSize(11.5f);
                    }
                }
            }
            LinearLayout.LayoutParams lpLent = new LinearLayout.LayoutParams(-1, 0, 1);
            if (NEO3) lpLent.setMargins(0, 0, 0, dp(6));
            LinearLayout.LayoutParams lpBor = new LinearLayout.LayoutParams(-1, 0, 1);
            debtMenu.addView(bLent, lpLent);
            debtMenu.addView(bBor, lpBor);
            debtMenu.setVisibility(View.GONE);

            final Runnable showDebtMenu = () -> {
                if (debtMenu.getVisibility() == View.VISIBLE) return;
                activeDebtBox = debtBox;
                debtMenu.setAlpha(0f);
                debtMenu.setScaleX(0.94f);
                debtMenu.setScaleY(0.94f);
                debtMenu.setVisibility(View.VISIBLE);
                int dOut = NEO3 ? (reducedMotion() ? 0 : SL_DUR_FAST) : 160;
                int dIn = NEO3 ? (reducedMotion() ? 0 : SL_DUR_MED) : 200;
                debtFace.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).setDuration(dOut).setInterpolator(NEO3 ? SL_EASE : null).withEndAction(() -> {
                    debtFace.setVisibility(View.INVISIBLE);
                    debtFace.setAlpha(1f);
                    debtFace.setScaleX(1f);
                    debtFace.setScaleY(1f);
                    if (body != null) body.invalidate();
                }).start();
                debtMenu.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(dIn).setInterpolator(NEO3 ? SL_EASE : null)
                        .setUpdateListener(a -> { if (body != null) body.invalidate(); }).start();
            };
            final Runnable hideDebtMenu = () -> {
                if (debtMenu.getVisibility() != View.VISIBLE) return;
                activeDebtBox = null;
                debtFace.setAlpha(0f);
                debtFace.setScaleX(0.94f);
                debtFace.setScaleY(0.94f);
                debtFace.setVisibility(View.VISIBLE);
                int dOut = NEO3 ? (reducedMotion() ? 0 : SL_DUR_FAST) : 160;
                int dIn = NEO3 ? (reducedMotion() ? 0 : SL_DUR_MED) : 200;
                debtMenu.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).setDuration(dOut).setInterpolator(NEO3 ? SL_EASE : null).withEndAction(() -> {
                    debtMenu.setVisibility(View.GONE);
                    debtMenu.setAlpha(1f);
                    debtMenu.setScaleX(1f);
                    debtMenu.setScaleY(1f);
                    if (body != null) body.invalidate();
                }).start();
                debtFace.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(dIn).setInterpolator(NEO3 ? SL_EASE : null)
                        .setUpdateListener(a -> { if (body != null) body.invalidate(); }).start();
            };
            activeDebtCollapse = hideDebtMenu;
            debtFace.setOnClickListener(x -> showDebtMenu.run());
            debtMenu.setOnClickListener(x -> hideDebtMenu.run());

            debtBox.addView(debtFace, new FrameLayout.LayoutParams(-1, -1));
            debtBox.addView(debtMenu, new FrameLayout.LayoutParams(-1, -1));
            tThird = debtBox;
        }
        LinearLayout tUpi = actionTile("UPI", Db.fmt(upiSum, disp), CYAN, 3, upiFill, x -> upiDialog(-1));
        LinearLayout.LayoutParams lpL2 = new LinearLayout.LayoutParams(0, -1, 1); lpL2.setMargins(0, 0, dp(RELIEF2 ? 8 : (RELIEF ? 0 : 5)), 0);
        LinearLayout.LayoutParams lpR2 = new LinearLayout.LayoutParams(0, -2, 1); lpR2.setMargins(dp(RELIEF2 ? 8 : (RELIEF ? 0 : 5)), 0, 0, 0);
        row2.addView(tThird, lpL2); row2.addView(tUpi, lpR2);
        wrap.addView(row2);
        return wrap;
    }

    long[] range() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long s, e;
        switch (period) {
            case 0: s = c.getTimeInMillis(); c.add(Calendar.DAY_OF_MONTH, 1); e = c.getTimeInMillis(); break;
            case 1: c.setFirstDayOfWeek(Calendar.MONDAY); c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); s = c.getTimeInMillis(); c.add(Calendar.DAY_OF_MONTH, 7); e = c.getTimeInMillis(); break;
            case 3: c.set(Calendar.DAY_OF_MONTH, 1); e = c.getTimeInMillis(); c.add(Calendar.MONTH, -1); s = c.getTimeInMillis(); break;
            case 4: c.set(Calendar.DAY_OF_YEAR, 1); s = c.getTimeInMillis(); c.add(Calendar.YEAR, 1); e = c.getTimeInMillis(); break;
            case 5: s = customFrom; e = customTo; break;
            default: c.set(Calendar.DAY_OF_MONTH, 1); s = c.getTimeInMillis(); c.add(Calendar.MONTH, 1); e = c.getTimeInMillis();
        }
        return new long[]{s, e};
    }

    class WaterRippleContainer extends LinearLayout {
        android.animation.ValueAnimator anim;
        float rOx, rOy, rProg = -1f, rMaxR;
        int rAccent;
        final android.graphics.Paint rPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        WaterRippleContainer(android.content.Context c) {
            super(c);
            setWillNotDraw(false);
            setClipChildren(false);
            setClipToPadding(false);
        }
        @Override protected void dispatchDraw(android.graphics.Canvas c) {
            super.dispatchDraw(c);
            if (rProg >= 0f && rProg < 1f && getWidth() > 0 && getHeight() > 0) {
                float rad1 = Math.max(2f, rMaxR * rProg);
                float inEnv = Math.min(1f, rProg / 0.10f);
                float outEnv = (float) Math.pow(Math.max(0f, 1f - rProg), 1.45);
                float fade = inEnv * outEnv;
                if (fade > 0.005f) {
                    int save = c.save();
                    c.clipRect(0, 0, getWidth(), getHeight());
                    // Soft, visible accent diffusion
                    rPaint.setStyle(android.graphics.Paint.Style.FILL);
                    rPaint.setShader(new android.graphics.RadialGradient(rOx, rOy, rad1,
                            new int[]{0x00000000,
                                    tint(rAccent, Math.round((LIGHT ? 0x14 : 0x1E) * fade)),
                                    tint(rAccent, Math.round((LIGHT ? 0x20 : 0x2C) * fade)),
                                    0x00000000},
                            new float[]{0f, 0.50f, 0.82f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                    c.drawCircle(rOx, rOy, rad1, rPaint);
                    rPaint.setShader(null);

                    // Soft primary water wavefront
                    rPaint.setStyle(android.graphics.Paint.Style.STROKE);
                    rPaint.setStrokeWidth(dpf(2.6f));
                    rPaint.setColor(tint(rAccent, Math.round((LIGHT ? 0x32 : 0x42) * fade)));
                    c.drawCircle(rOx, rOy, rad1 * 0.93f, rPaint);

                    rPaint.setStrokeWidth(dpf(1.4f));
                    rPaint.setColor(tint(0xFFFFFF, Math.round((LIGHT ? 0x48 : 0x2A) * fade)));
                    c.drawCircle(rOx, rOy, rad1 * 0.96f, rPaint);

                    // Soft trailing harmonic ripple
                    float rad2 = rad1 - dpf(22f);
                    if (rad2 > dpf(6f)) {
                        rPaint.setStrokeWidth(dpf(1.3f));
                        rPaint.setColor(tint(rAccent, Math.round((LIGHT ? 0x22 : 0x2E) * fade)));
                        c.drawCircle(rOx, rOy, rad2, rPaint);
                        rPaint.setStrokeWidth(dpf(0.9f));
                        rPaint.setColor(tint(0xFFFFFF, Math.round((LIGHT ? 0x2E : 0x1A) * fade)));
                        c.drawCircle(rOx, rOy, rad2 + dpf(1.0f), rPaint);
                    }
                    c.restoreToCount(save);
                }
            }
        }
        void pointInSelf(View v, float vx, float vy, float[] out) {
            float px = vx, py = vy;
            View cur = v;
            while (cur != null && cur != this) {
                px += cur.getX();
                py += cur.getY();
                Object p = cur.getParent();
                cur = (p instanceof View) ? (View) p : null;
            }
            out[0] = px;
            out[1] = py;
        }
        void centerInSelf(View v, float[] out) {
            pointInSelf(v, v.getWidth() * 0.5f, v.getHeight() * 0.5f, out);
        }
        void trigger(View originTile, final int originAccent, final java.util.List<View> tiles,
                final java.util.List<Charts.BudgetRing> rings, final java.util.List<GradientDrawable> bgs,
                final java.util.List<int[]> origCols, final java.util.List<Integer> origBorders,
                final Runnable onFinish) {
            float[] touch = lastTouchPt.remove(originTile);
            if (touch == null) {
                touch = new float[]{originTile.getWidth() * 0.5f, originTile.getHeight() * 0.5f};
            }
            if (anim != null) anim.cancel();
            setClipChildren(false);
            setClipToPadding(false);
            if (getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) getParent()).setClipChildren(false);
                ((android.view.ViewGroup) getParent()).setClipToPadding(false);
            }
            float[] pt = new float[2];
            pointInSelf(originTile, touch[0], touch[1], pt);
            final float ox = pt[0], oy = pt[1];
            float tileHalfDiag = (float) Math.hypot(originTile.getWidth() * 0.5f, originTile.getHeight() * 0.5f);
            final float maxR = Math.max(dpf(96f), tileHalfDiag + dpf(44f));
            final int n = tiles.size();
            final float[] dists = new float[n];
            final float[] dirX = new float[n];
            final float[] dirY = new float[n];
            final boolean[] replayed = new boolean[n];
            final float camDist = dp(900) * getResources().getDisplayMetrics().density;
            for (int j = 0; j < n; j++) {
                View tv = tiles.get(j);
                if (tv.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) tv.getParent()).setClipChildren(false);
                    ((android.view.ViewGroup) tv.getParent()).setClipToPadding(false);
                }
                tv.setCameraDistance(camDist);
                if (tv.getVisibility() != View.VISIBLE) { dists[j] = 1e9f; continue; }
                float[] tp = new float[2];
                centerInSelf(tv, tp);
                float dx = tp[0] - ox, dy = tp[1] - oy;
                float d = (float) Math.hypot(dx, dy);
                dists[j] = d;
                dirX[j] = d > 1f ? (dx / d) : 0f;
                dirY[j] = d > 1f ? (dy / d) : 0f;
            }
            for (int j = 0; j < n; j++) {
                View tv = tiles.get(j);
                if (tv.getVisibility() == View.VISIBLE) tv.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            }
            final float sigma = dp(38);
            final float twoSigSq = 2f * sigma * sigma;
            rOx = ox; rOy = oy; rMaxR = maxR; rAccent = originAccent; rProg = 0f;
            final boolean[] midFired = {false};
            anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(720L);
            anim.setInterpolator(new android.view.animation.DecelerateInterpolator(1.25f));
            anim.addUpdateListener(a -> {
                float prog = (Float) a.getAnimatedValue();
                rProg = prog;
                invalidate();
                if (!midFired[0] && prog >= 0.25f && onFinish != null) {
                    midFired[0] = true;
                    onFinish.run();
                }
                float front = -sigma * 0.4f + prog * (maxR + sigma * 0.9f);
                float fade = (float) Math.pow(Math.max(0f, 1f - prog), 1.35);
                for (int j = 0; j < n; j++) {
                    View tv = tiles.get(j);
                    if (tv.getVisibility() != View.VISIBLE || dists[j] > maxR + sigma) continue;
                    float d1 = front - dists[j];
                    float d2 = (front - dp(52)) - dists[j];
                    float w1 = (float) Math.exp(-(d1 * d1) / twoSigSq);
                    float w2 = 0.25f * (float) Math.exp(-(d2 * d2) / twoSigSq);
                    float w = Math.min(1f, (w1 + w2) * fade);

                    float slope = -(d1 / sigma) * w1 * fade;
                    tv.setScaleX(1f + 0.032f * w);
                    tv.setScaleY(1f + 0.032f * w);
                    tv.setTranslationY(-dp(4) * w);
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        tv.setTranslationZ(dp(8) * w);
                    }
                    tv.setRotationX(-dirY[j] * 2.8f * slope);
                    tv.setRotationY(dirX[j] * 2.8f * slope);


                }
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    for (int j = 0; j < n; j++) {
                        View tv = tiles.get(j);
                        tv.setLayerType(View.LAYER_TYPE_NONE, null);
                        tv.setScaleX(1f); tv.setScaleY(1f);
                        tv.setTranslationY(0f);
                        if (android.os.Build.VERSION.SDK_INT >= 21) tv.setTranslationZ(0f);
                        tv.setRotationX(0f); tv.setRotationY(0f);
                    }
                    rProg = -1f;
                    invalidate();
                    if (!midFired[0] && onFinish != null) { midFired[0] = true; onFinish.run(); }
                }
            });
            anim.start();
        }
    }
    void playTileRippleWave(final View container, final View originTile, final java.util.List<View> tiles,
            final java.util.List<Charts.BudgetRing> rings, final java.util.List<GradientDrawable> bgs,
            final java.util.List<int[]> origCols, final java.util.List<Integer> origBorders,
            int originIdx, final int originAccent) {
        playTileRippleWave(container, originTile, tiles, rings, bgs, origCols, origBorders, originIdx, originAccent, null);
    }
    void playTileRippleWave(final View container, final View originTile, final java.util.List<View> tiles,
            final java.util.List<Charts.BudgetRing> rings, final java.util.List<GradientDrawable> bgs,
            final java.util.List<int[]> origCols, final java.util.List<Integer> origBorders,
            int originIdx, final int originAccent, final Runnable onFinish) {
        if (container instanceof WaterRippleContainer) {
            ((WaterRippleContainer) container).trigger(originTile, originAccent, tiles, rings, bgs, origCols, origBorders, onFinish);
        } else if (onFinish != null) {
            onFinish.run();
        }
    }
    LinearLayout goalsCard() {
        final BidirectionalTileSync wrapper = new BidirectionalTileSync(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        if (!populateGoalsCard(wrapper)) return null;
        return wrapper;
    }
    boolean populateGoalsCard(final LinearLayout cd) {
        cd.removeAllViews();
        Cursor c = db.goals(false);
        if (c.getCount() == 0) { c.close(); return false; }
        boolean light = LIGHT;
        LinearLayout.LayoutParams cdLp = new LinearLayout.LayoutParams(-1, -2);
        cdLp.setMargins(0, dp(RELIEF2 ? 18 : 10), 0, dp(RELIEF2 ? 8 : 4));
        cd.setLayoutParams(cdLp);

        int colIdxCol = c.getColumnIndex("color");
        ArrayList<Object[]> items = new ArrayList<>();
        while (c.moveToNext()) {
            int gCol = colIdxCol >= 0 ? c.getInt(colIdxCol) : 0;
            items.add(new Object[]{Db.l(c, "id"), Db.s(c, "name"), Db.l(c, "saved"), Db.l(c, "target"), Db.s(c, "currency"), c.isNull(c.getColumnIndexOrThrow("target_ts")) ? 0L : Db.l(c, "target_ts"), gCol});
        }
        c.close();

        java.util.HashSet<Integer> usedCols = new java.util.HashSet<>();
        for (Object[] it : items) {
            long gid = (Long) it[0];
            int gCol = (Integer) it[6];
            boolean dup = (gCol == 0);
            if (!dup) {
                for (int uc : usedCols) {
                    if (isColorTooSimilar(gCol, uc)) { dup = true; break; }
                }
            }
            if (dup) {
                gCol = nextUniqueBudgetColor(usedCols);
                it[6] = gCol;
                db.saveGoalColor(gid, gCol);
            }
            usedCols.add(gCol);
        }

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(4), 0, dp(4), dp(RELIEF2 ? 10 : 8));
        hdr.addView(tv("Saving goals", 13, DIM), new LinearLayout.LayoutParams(0, -2, 1f));
        cd.addView(hdr);
        final LinearLayout gTilesWrap = new LinearLayout(this);
        gTilesWrap.setOrientation(LinearLayout.VERTICAL);
        gTilesWrap.setClipChildren(false);
        gTilesWrap.setClipToPadding(false);
        gTilesWrap.setPadding(0, dp(RELIEF2 ? 16 : 12), 0, dp(2));

        final ArrayList<View> gTiles = new ArrayList<>();
        final ArrayList<View> gExtraTiles = new ArrayList<>();
        final ArrayList<Charts.BudgetRing> gRings = new ArrayList<>();
        final ArrayList<GradientDrawable> gBgs = new ArrayList<>();
        final ArrayList<int[]> gOrigCols = new ArrayList<>();
        final ArrayList<Integer> gOrigBorders = new ArrayList<>();
        final LinearLayout extraBox = new LinearLayout(this);
        extraBox.setOrientation(LinearLayout.VERTICAL);
        extraBox.setClipChildren(true); extraBox.setClipToPadding(true);
        int rowCount = (items.size() + 2) / 3;
        for (int r = 0; r < rowCount; r++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setClipChildren(false);
            rowLayout.setClipToPadding(false);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.TOP);
            if (r > 0) {
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
                rLp.setMargins(0, dp(RELIEF2 ? 14 : 6), 0, 0);
                rowLayout.setLayoutParams(rLp);
            }
            for (int colIdx = 0; colIdx < 3; colIdx++) {
                int idx = r * 3 + colIdx;
                if (idx >= items.size()) {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, 1, 1f);
                    sLp.setMargins(dp(RELIEF2 ? 6 : 4), 0, dp(RELIEF2 ? 6 : 4), 0);
                    rowLayout.addView(spacer, sLp);
                    continue;
                }
                Object[] it = items.get(idx);
                final long gid = (Long) it[0], sv = (Long) it[2], tg = (Long) it[3];
                final String gname = (String) it[1];
                final int savedCol = (Integer) it[6];
                int pct = tg > 0 ? (int) Math.min(100, sv * 100 / tg) : 0;
                final int baseCol = RELIEF ? reliefTint(sv >= tg ? GREEN : (savedCol != 0 ? savedCol : CYAN)) : (sv >= tg ? GREEN : (savedCol != 0 ? savedCol : CYAN));
                int innerCol = light ? blendOpaque(0xFFFFFFFF, baseCol, 0.14f, 0xFF)
                        : (solidDark() ? blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), baseCol, 0.22f, 0xFF)
                        : blendOpaque(0xFF14112B, baseCol, 0.24f, 0xFF));
                int borderCol = tint(baseCol, light ? 0x66 : 0x55);

                LinearLayout tile = new LinearLayout(this) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                        int w = getMeasuredWidth();
                        int h = Math.max(w, getMeasuredHeight());
                        super.onMeasure(
                                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
                        );
                    }
                    // Soft Relief 2 draws its own shadow. The stock tile sync still applies all its
                    // motion, but a system elevation shadow would paint a grey box over the face.
                    @Override public void setElevation(float e) { super.setElevation(RELIEF2 ? 0f : e); }
                    @Override public void setTranslationZ(float z) { super.setTranslationZ(RELIEF2 ? 0f : z); }
                };
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
                tile.setPadding(dp(neo() ? (RELIEF2 ? 12 : 10) : 6), dp(neo() ? 14 : 12), dp(neo() ? (RELIEF2 ? 12 : 10) : 6), dp(neo() ? (RELIEF2 ? 12 : 12) : 8));
                int[] tileCols = light ? new int[]{0xFFFFFFFF, blendOpaque(0xFFFFFFFF, baseCol, 0.12f, 0xFF)}
                        : (solidDark()
                        ? new int[]{blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), baseCol, 0.16f, 0xFA), (auroraLike() ? 0xFA171A30 : 0xFA07070C)}
                        : new int[]{blendOpaque(0xFF14112B, baseCol, 0.20f, 0xF5), blendOpaque(0xFF100D24, baseCol, 0.06f, 0xF5)});
                GradientDrawable tileBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, tileCols);
                tileBg.setCornerRadius(dp(16));
                tileBg.setStroke(Math.max(1, dp(1)), borderCol);
                tile.setBackground(ripple(tint(baseCol, 0x33), tileBg, 16));
                if (neo()) tile.setBackground(RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised(18, true));
                if (RELIEF2) roundOutline(tile, dpf(22f));
                press(tile);
                if ("liquid".equals(THEME)) glowViews.add(tile);
                final int tileIdx = idx;
                gTiles.add(tile);
                if (r > 0) gExtraTiles.add(tile);
                gBgs.add(tileBg);
                gOrigCols.add(tileCols);
                gOrigBorders.add(borderCol);

                Charts.BudgetRing ring = new Charts.BudgetRing(this, pct, baseCol, innerCol, borderCol, TRACK, neoRes(R.drawable.ic_plan_wallet, R.drawable.ic_neo_plan_wallet));
                gRings.add(ring);
                if (RELIEF2) {
                    // Circular soft-relief badge. The host draws its raised circle face and shadow,
                    // the ring draws only the progress arc and the icon on top.
                    LinearLayout ringBadge = new LinearLayout(this);
                    ringBadge.setGravity(Gravity.CENTER);
                    ringBadge.setBackground(reliefCircle(0));
                    ringBadge.addView(ring, new LinearLayout.LayoutParams(dp(62), dp(62)));
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(62), dp(62));
                    rLp.gravity = Gravity.CENTER_HORIZONTAL;
                    tile.addView(ringBadge, rLp);
                } else {
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(54), dp(54));
                    rLp.gravity = Gravity.CENTER_HORIZONTAL;
                    tile.addView(ring, rLp);
                }

                TextView nmTv = tv(gname, 12, TXT);
                nmTv.setTypeface(medium());
                nmTv.setIncludeFontPadding(false);
                nmTv.setGravity(Gravity.CENTER);
                nmTv.setSingleLine(true);
                nmTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                nmTv.setPadding(dp(2), dp(RELIEF2 ? 10 : 7), dp(2), 0);
                tile.addView(nmTv, new LinearLayout.LayoutParams(-1, -2));

                tile.setOnClickListener(v -> {
                    if (tab == 0) {
                        if (cd instanceof BidirectionalTileSync) {
                            float[] pt = lastTouchPt.get(tile);
                            float tx = pt != null ? pt[0] : -1f;
                            float ty = pt != null ? pt[1] : -1f;
                            ((BidirectionalTileSync) cd).toggleFromTile(tile, tx, ty, baseCol);
                        }
                    } else {
                        goalId = gid; sub = "goald"; render();
                    }
                });
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, -2, 1f);
                tLp.setMargins(dp(RELIEF2 ? 6 : 4), dp(RELIEF2 ? 4 : 0), dp(RELIEF2 ? 6 : 4), 0);
                rowLayout.addView(tile, tLp);
            }
            if (r == 0) {
                gTilesWrap.addView(rowLayout);
            } else {
                extraBox.addView(rowLayout);
            }
        }
        if (items.size() > 3) {
            gTilesWrap.addView(extraBox, new LinearLayout.LayoutParams(-1, -2));
        }
        cd.addView(gTilesWrap, new LinearLayout.LayoutParams(-1, -2));
        if (cd instanceof BidirectionalTileSync) {
            final BidirectionalTileSync sync = (BidirectionalTileSync) cd;
            sync.configure(light, items.size() <= 3 || homeSavingsExpanded, gTiles, gExtraTiles, gRings,
                    items.size() > 3 ? extraBox : null,
                    () -> homeSavingsExpanded = sync.isExpanded());
        }
        return true;
    }

    // ---------- Home ----------
    void home() {
        String disp = db.get("disp", "INR"); long[] r = range(); long[] t = db.totals(r[0], r[1], disp);
        h("My Finance");
        Db.Opts ac = db.accounts(); long total = 0; boolean conv = false;
        for (int i = 0; i < ac.ids.size(); i++) {
            String c = db.accCur(ac.ids.get(i)); total += db.conv(db.balance(ac.ids.get(i)), c, disp); if (!c.equals(disp)) conv = true;
        }
        LinearLayout c1 = hero();
        String pName = db.get("profile_name", "").trim();
        if (!pName.isEmpty()) {
            TextView greet = tv("Hello, " + pName, 16, RELIEF ? TXT : 0xFFFFFFFF);
            greet.setTypeface(medium()); greet.setPadding(0, 0, 0, dp(4));
            c1.addView(greet);
        }
        TextView ht = tv("TOTAL BALANCE", 11, RELIEF ? DIM : 0xCCFFFFFF); ht.setLetterSpacing(0.08f); ht.setTypeface(medium());
        c1.addView(ht);
        final AutoFitTextView big = fitTv(Db.fmt(total, disp), 34, RELIEF ? TXT : 0xFFFFFFFF); big.setTypeface(fontBold()); big.setLetterSpacing(-0.02f); big.setPadding(0, dp(4), 0, dp(8)); c1.addView(big);
        final long from = lastTotal, to = total; lastTotal = total; final String dsp = disp;
        android.animation.ValueAnimator cnt = android.animation.ValueAnimator.ofFloat(0f, 1f); cnt.setDuration(750); cnt.setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
        cnt.addUpdateListener(an -> big.setText(Db.fmt(from + (long) ((to - from) * (float) an.getAnimatedValue()), dsp))); cnt.start();

        if (conv) c1.addView(tv("Converted to " + disp + " using manual rates", 11, RELIEF ? DIM : 0xB3FFFFFF));
        body.addView(c1);
        LinearLayout qWrap = quick(true);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(-1, -2); qlp.setMargins(0, dp(RELIEF2 ? 16 : (RELIEF ? 0 : 10)), 0, 0);
        qWrap.setLayoutParams(qlp);
        body.addView(qWrap);
        LinearLayout bc = budgetsCard(); if (bc != null) body.addView(bc);
        LinearLayout uc = upcomingCard(); if (uc != null) body.addView(uc);
        long[] dtot = db.debtTotals(disp);
        if (dtot[0] > 0 || dtot[1] > 0) {
            LinearLayout dc = card(); dc.addView(tv("Money lent & borrowed (outstanding, " + disp + ")", 13, DIM));
            dc.addView(row("Others owe you", Db.fmt(dtot[0], disp), GREEN)); dc.addView(row("You owe", Db.fmt(dtot[1], disp), RED)); body.addView(dc);
        }
        if (!"0".equals(db.get("goal_tiles_home", "1"))) {
            LinearLayout gc = goalsCard(); if (gc != null) body.addView(gc);
        }

        LinearLayout c4 = card(); c4.addView(tv("Recent transactions", 13, DIM));
        ArrayList<long[]> recItems = new ArrayList<>();
        ArrayList<View> recViews = new ArrayList<>();
        Cursor c = db.txList(null, null, false, 15);
        while (c.moveToNext()) {
            if ("TRANSFER".equals(Db.s(c, "kind"))) continue;
            recItems.add(new long[]{Db.l(c, "ts"), recViews.size(), db.conv(Db.l(c, "amount"), Db.s(c, "currency"), disp)});
            recViews.add(txRow(c, false));
        }
        c.close();
        Cursor dc2 = db.debts(null, false);
        int dn = 0;
        while (dc2.moveToNext() && dn < 10) {
            long dts = Db.l(dc2, "ts"), damt = Db.l(dc2, "amount"); String dcur = Db.s(dc2, "currency");
            recItems.add(new long[]{dts, recViews.size(), db.conv(damt, dcur, disp)});
            recViews.add(debtTxRow(Db.l(dc2, "id"), Db.s(dc2, "kind"), Db.s(dc2, "person"), dcur, damt, Db.l(dc2, "repaid"), dts, nz(Db.s(dc2, "note"), "")));
            dn++;
        }
        dc2.close();
        if (homeSort == 1) Collections.sort(recItems, (a, b) -> Long.compare(a[0], b[0]));
        else if (homeSort == 2) Collections.sort(recItems, (a, b) -> Long.compare(b[2], a[2]));
        else if (homeSort == 3) Collections.sort(recItems, (a, b) -> Long.compare(a[2], b[2]));
        else Collections.sort(recItems, (a, b) -> Long.compare(b[0], a[0]));
        int shownRec = Math.min(5, recItems.size());
        for (int i = 0; i < shownRec; i++) c4.addView(recViews.get((int) recItems.get(i)[1]));
        if (shownRec == 0) c4.addView(tv("Nothing yet. Add your first income or expense above.", 13, DIM));
        body.addView(c4);
    }

    // ---------- Transactions ----------
    View txRow(Cursor c, boolean bin) {
        final long id = Db.l(c, "id"); String kind = Db.s(c, "kind"), cur = Db.s(c, "currency");
        int col = kind.equals("INCOME") ? GREEN : kind.equals("EXPENSE") ? RED : GOLD;
        String sign = kind.equals("INCOME") ? "+" : kind.equals("EXPENSE") ? "-" : "";
        String title = kind.equals("TRANSFER") ? Db.s(c, "acc") + " → " + Db.s(c, "acc2") : nz(Db.s(c, "cat"), "Uncategorised");
        String note = nz(Db.s(c, "note"), "");
        String sub = dtf.format(new Date(Db.l(c, "ts"))) + (note.isEmpty() ? "" : " · " + note);
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(0, dp(9), 0, dp(9)); r.setBackground(rowRipple());
        if (neo()) {
            ImageView av = new ImageView(this);
            int aRes = kind.equals("INCOME") ? R.drawable.ic_neo_plan_income : kind.equals("EXPENSE") ? R.drawable.ic_neo_plan_expense : R.drawable.ic_neo_swap;
            av.setImageDrawable(neoShadowDrawable(aRes, col));
            av.setPadding(dp(9), dp(9), dp(9), dp(9));
            av.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true));
            r.addView(av, new LinearLayout.LayoutParams(dp(42), dp(42)));
        } else {
            TextView av = tv(kind.equals("INCOME") ? "\u25BC" : kind.equals("EXPENSE") ? "\u25B2" : "\u2194", 17, col); av.setGravity(Gravity.CENTER); av.setTypeface(Typeface.DEFAULT_BOLD);
            av.setBackground(rr(tint(col, LIGHT ? 0x1F : 0x26), 14));
            r.addView(av, new LinearLayout.LayoutParams(dp(42), dp(42)));
        }
        LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        int fbIdx = c.getColumnIndex("from_budget");
        boolean fromBud = (fbIdx >= 0 && !c.isNull(fbIdx) && c.getInt(fbIdx) == 1);
        String tagTxt = fromBud ? "Budget" : (kind.equals("TRANSFER") ? "Transfer" : "Direct");
        int tagCol = fromBud ? GOLD : (kind.equals("TRANSFER") ? GOLD : CYAN);
        TextView t1 = tv(title, 15, TXT); t1.setTypeface(medium()); t1.setSingleLine(true); t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout subRow = new LinearLayout(this); subRow.setOrientation(LinearLayout.HORIZONTAL); subRow.setGravity(Gravity.CENTER_VERTICAL);
        subRow.setPadding(0, dp(3), 0, 0);
        TextView tag = tv(tagTxt, 9, tagCol);
        tag.setTypeface(medium()); tag.setSingleLine(true); tag.setIncludeFontPadding(false);
        tag.setPadding(dp(6), dp(2), dp(6), dp(2));
        tag.setBackground(rr(tint(tagCol, LIGHT ? 0x1A : 0x28), 8));
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-2, -2); tagLp.setMargins(0, 0, dp(6), 0);
        subRow.addView(tag, tagLp);
        TextView t2 = tv(sub, 12, DIM); t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subRow.addView(t2, new LinearLayout.LayoutParams(0, -2, 1));
        mid.addView(t1); mid.addView(subRow);
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, -2, 1); ml.setMargins(dp(12), 0, dp(8), 0); r.addView(mid, ml);
        TextView amt = tv(sign + Db.fmt(Db.l(c, "amount"), cur), 13, col);
        amt.setTypeface(fontBold());
        amt.setSingleLine(true); amt.setIncludeFontPadding(false);
        amt.setPadding(dp(10), dp(5), dp(10), dp(5));
        amt.setBackground(rr(tint(col, LIGHT ? 0x16 : 0x22), 12));
        r.addView(amt);
        r.setOnClickListener(x -> txActions(id, bin));
        return r;
    }

    View debtTxRow(final long id, String kind, String person, String cur, long amt, long repaid, long ts, String note) {
        boolean lent = "LENT".equals(kind);
        int col = lent ? GREEN : RED;
        String title = person + " · " + (lent ? "Money Lent" : "Money Borrowed");
        String status = debtStatus(amt, repaid);
        String subTxt = dtf.format(new Date(ts)) + " · " + status + (note.isEmpty() ? "" : " · " + note);
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(0, dp(9), 0, dp(9)); r.setBackground(rowRipple());
        if (neo()) {
            ImageView av = new ImageView(this);
            av.setImageDrawable(neoShadowDrawable(R.drawable.ic_neo_debt, GOLD));
            av.setPadding(dp(9), dp(9), dp(9), dp(9));
            av.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true));
            r.addView(av, new LinearLayout.LayoutParams(dp(42), dp(42)));
        } else {
            TextView av = tv("⇄", 17, GOLD); av.setGravity(Gravity.CENTER); av.setTypeface(Typeface.DEFAULT_BOLD);
            av.setBackground(rr(tint(GOLD, LIGHT ? 0x1F : 0x26), 14));
            r.addView(av, new LinearLayout.LayoutParams(dp(42), dp(42)));
        }
        LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = tv(title, 15, TXT); t1.setTypeface(medium()); t1.setSingleLine(true); t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout subRow = new LinearLayout(this); subRow.setOrientation(LinearLayout.HORIZONTAL); subRow.setGravity(Gravity.CENTER_VERTICAL);
        subRow.setPadding(0, dp(3), 0, 0);
        TextView tag = tv("Debt", 9, GOLD);
        tag.setTypeface(medium()); tag.setSingleLine(true); tag.setIncludeFontPadding(false);
        tag.setPadding(dp(6), dp(2), dp(6), dp(2));
        tag.setBackground(rr(tint(GOLD, LIGHT ? 0x1A : 0x28), 8));
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-2, -2); tagLp.setMargins(0, 0, dp(6), 0);
        subRow.addView(tag, tagLp);
        TextView t2 = tv(subTxt, 12, DIM); t2.setSingleLine(true); t2.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subRow.addView(t2, new LinearLayout.LayoutParams(0, -2, 1));
        mid.addView(t1); mid.addView(subRow);
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, -2, 1); ml.setMargins(dp(12), 0, dp(8), 0); r.addView(mid, ml);
        TextView aTv = tv(Db.fmt(amt, cur), 13, col);
        aTv.setTypeface(fontBold());
        aTv.setSingleLine(true); aTv.setIncludeFontPadding(false);
        aTv.setPadding(dp(10), dp(5), dp(10), dp(5));
        aTv.setBackground(rr(tint(col, LIGHT ? 0x16 : 0x22), 12));
        r.addView(aTv);
        r.setOnClickListener(x -> { debtId = id; tab = 5; sub = "debtd"; render(); });
        return r;
    }

    void fillTx(LinearLayout list, String q) {
        list.removeAllViews(); flt.q = q;
        String disp = db.get("disp", "INR");
        ArrayList<Object[]> items = new ArrayList<>();
        ArrayList<View> views = new ArrayList<>();
        if (!"DEBT".equals(flt.kind)) {
            Cursor c = db.txList(flt, false, 300);
            while (c.moveToNext()) {
                if ("TRANSFER".equals(Db.s(c, "kind"))) continue;
                String nm = nz(Db.s(c, "cat"), nz(Db.s(c, "note"), "Uncategorised"));
                long amtConv = db.conv(Db.l(c, "amount"), Db.s(c, "currency"), disp);
                items.add(new Object[]{Db.l(c, "ts"), views.size(), amtConv, nm});
                views.add(txRow(c, false));
            }
            c.close();
        }
        if ((flt.kind == null || "DEBT".equals(flt.kind)) && flt.cat <= 0 && flt.method == null) {
            String ql = q == null ? "" : q.trim().toLowerCase(Locale.US);
            Cursor dc = db.debts(null, false);
            while (dc.moveToNext()) {
                long dts = Db.l(dc, "ts"), damt = Db.l(dc, "amount"), dacc = Db.l(dc, "account_id");
                String dcur = Db.s(dc, "currency"), dper = Db.s(dc, "person"), dnote = nz(Db.s(dc, "note"), ""), dk = Db.s(dc, "kind");
                if (flt.from > 0 && dts < flt.from) continue;
                if (flt.to > 0 && dts >= flt.to) continue;
                if (flt.min > 0 && damt < flt.min) continue;
                if (flt.max > 0 && damt > flt.max) continue;
                if (flt.cur != null && !flt.cur.equals(dcur)) continue;
                if (flt.acc > 0 && dacc != flt.acc) continue;
                if (!ql.isEmpty()) {
                    String hay = (dper + " " + dnote + " " + (dk.equals("LENT") ? "lent" : "borrowed") + " debt " + (damt / 100.0)).toLowerCase(Locale.US);
                    if (!hay.contains(ql)) continue;
                }
                items.add(new Object[]{dts, views.size(), db.conv(damt, dcur, disp), dper});
                views.add(debtTxRow(Db.l(dc, "id"), dk, dper, dcur, damt, Db.l(dc, "repaid"), dts, dnote));
            }
            dc.close();
        }
        if (txSort == 1) Collections.sort(items, (a, b) -> Long.compare((Long) a[0], (Long) b[0]));
        else if (txSort == 2) Collections.sort(items, (a, b) -> Long.compare((Long) b[2], (Long) a[2]));
        else if (txSort == 3) Collections.sort(items, (a, b) -> Long.compare((Long) a[2], (Long) b[2]));
        else if (txSort == 4) Collections.sort(items, (a, b) -> ((String) a[3]).compareToIgnoreCase((String) b[3]));
        else if (txSort == 5) Collections.sort(items, (a, b) -> ((String) b[3]).compareToIgnoreCase((String) a[3]));
        else Collections.sort(items, (a, b) -> Long.compare((Long) b[0], (Long) a[0]));
        int lim = Math.min(300, items.size());
        for (int i = 0; i < lim; i++) list.addView(views.get((Integer) items.get(i)[1]));
        if (lim == 0) list.addView(tv("No transactions found.", 13, DIM));
    }

    void txPage() {
        h("Transactions");
        final EditText s = edit("Search note, category, account, reference, amount", InputType.TYPE_CLASS_TEXT); s.setText(flt.q == null ? "" : flt.q); body.addView(s);
        final TextView st = tv(filterSummary(), 12, flt.active() ? GOLD : DIM);
        final LinearLayout list = card();
        LinearLayout fr = new LinearLayout(this);
        String[] fl = {"All", "Income", "Expense", "Debt", "Budget"}, fk = {null, "INCOME", "EXPENSE", "DEBT", "BUDGET"};
        for (int i = 0; i < 5; i++) {
            final String k = fk[i];
            Button fb = btn(fl[i], x -> { flt.kind = k; st.setText(filterSummary()); fillTx(list, s.getText().toString()); });
            fb.setSingleLine(true); fb.setEllipsize(android.text.TextUtils.TruncateAt.END); fb.setTextSize(11); fb.setPadding(dp(2), dp(8), dp(2), dp(8));
            fr.addView(fb, new LinearLayout.LayoutParams(0, -2, 1));
        }
        LinearLayout fr2 = new LinearLayout(this);
        fr2.addView(btn("Advanced filters", x -> filterDialog(flt)), new LinearLayout.LayoutParams(0, -2, 1));
        fr2.addView(btn("Clear all", x -> { flt.clear(); render(); }), new LinearLayout.LayoutParams(0, -2, 1));
        body.addView(fr); body.addView(fr2); body.addView(st); body.addView(list);
        s.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence a, int b, int c, int d) {}
            public void onTextChanged(CharSequence a, int b, int c, int d) {}
            public void afterTextChanged(Editable e) { fillTx(list, e.toString()); }
        });
        fillTx(list, s.getText().toString());
    }
    String filterSummary() {
        if (!flt.active()) return "Filter: none";
        StringBuilder b = new StringBuilder("Filter:");
        if (flt.kind != null) b.append(' ').append(cap(flt.kind));
        if (flt.from > 0) b.append(" from ").append(df.format(new Date(flt.from)));
        if (flt.to > 0) b.append(" to ").append(df.format(new Date(flt.to - 1)));
        if (flt.min > 0) b.append(" min ").append(flt.min / 100.0);
        if (flt.max > 0) b.append(" max ").append(flt.max / 100.0);
        if (flt.cat > 0) b.append(" category"); if (flt.acc > 0) b.append(" account"); if (flt.cur != null) b.append(' ').append(flt.cur); if (flt.method != null) b.append(' ').append(flt.method);
        return b.toString();
    }
    long dayStart(long t) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(t); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    Db.Opts withAny(Db.Opts o, String any) { Db.Opts r = new Db.Opts(); r.ids.add(0L); r.names.add(any); r.ids.addAll(o.ids); r.names.addAll(o.names); return r; }
    LinearLayout optDate(final long[] v, String empty) {
        return dateField(v, empty, true);
    }
    void filterDialog(final Db.Filt target) {
        final Db.Opts cats = new Db.Opts(); cats.ids.add(0L); cats.names.add("Any category");
        Cursor cc = db.catList(); while (cc.moveToNext()) { cats.ids.add(cc.getLong(0)); cats.names.add(cc.getString(1) + " (" + cap(cc.getString(2)) + ")"); } cc.close();
        final Db.Opts acs = withAny(db.accounts(), "Any account");
        final String[] curs = new String[Db.CUR.length + 1], mets = new String[Db.METHODS.length + 1]; curs[0] = "Any currency"; mets[0] = "Any method";
        for (int i = 0; i < Db.CUR.length; i++) curs[i + 1] = Db.CUR[i]; for (int i = 0; i < Db.METHODS.length; i++) mets[i + 1] = Db.METHODS[i];
        final long[] fr = {target.from}, to = {target.to > 0 ? target.to - 1 : 0};
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final View bf = optDate(fr, "Any date"), bt = optDate(to, "Any date");
        final EditText mn = edit("Minimum amount", DEC), mx = edit("Maximum amount", DEC);
        if (target.min > 0) mn.setText(String.format(Locale.US, "%.2f", target.min / 100.0)); if (target.max > 0) mx.setText(String.format(Locale.US, "%.2f", target.max / 100.0));
        final Spinner sk = spin(new String[]{"Any type", "Income", "Expense", "Debt", "Budget"}); sk.setSelection(target.kind == null ? 0 : target.kind.equals("INCOME") ? 1 : target.kind.equals("EXPENSE") ? 2 : target.kind.equals("DEBT") ? 3 : 4);
        final Spinner sc = spin(cats.names.toArray(new String[0])), sa = spin(acs.names.toArray(new String[0])), su = spin(curs), sm = spin(mets);
        sc.setSelection(Math.max(0, cats.ids.indexOf(target.cat))); sa.setSelection(Math.max(0, acs.ids.indexOf(target.acc)));
        su.setSelection(target.cur == null ? 0 : Arrays.asList(curs).indexOf(target.cur)); sm.setSelection(target.method == null ? 0 : Arrays.asList(mets).indexOf(target.method));
        f.addView(label("From date (long-press to clear)")); f.addView(bf); f.addView(label("To date (long-press to clear)")); f.addView(bt);
        f.addView(label("Amount range (in the transaction's own currency)")); f.addView(mn); f.addView(mx);
        final Spinner ss = spin(new String[]{"Newest first", "Oldest first", "Amount: High → Low", "Amount: Low → High", "Name: A → Z", "Name: Z → A"});
        ss.setSelection(Math.max(0, Math.min(5, txSort)));
        f.addView(label("Sort order")); f.addView(ss);
        f.addView(label("Type")); f.addView(sk); f.addView(label("Category")); f.addView(sc); f.addView(label("Account")); f.addView(sa); f.addView(label("Currency")); f.addView(su); f.addView(label("Payment method")); f.addView(sm);
        new TB().setTitle("Advanced filters").setView(wrap(f)).setNegativeButton("Cancel", null)
                .setNeutralButton("Clear", (d, w) -> confirm("Reset all filters?", "This will clear all active filter criteria and restore default sorting.", () -> { target.clear(); txSort = 0; render(); }))
                .setPositiveButton("Apply", (d, w) -> {
                    txSort = ss.getSelectedItemPosition();
                    target.from = fr[0] > 0 ? dayStart(fr[0]) : 0; target.to = to[0] > 0 ? dayStart(to[0]) + 86400000L : 0;
                    long a = mn.getText().toString().trim().isEmpty() ? 0 : Db.parse(mn.getText().toString()), z = mx.getText().toString().trim().isEmpty() ? 0 : Db.parse(mx.getText().toString());
                    target.min = Math.max(0, a); target.max = Math.max(0, z);
                    target.kind = new String[]{null, "INCOME", "EXPENSE", "DEBT", "BUDGET"}[sk.getSelectedItemPosition()]; target.cat = cats.ids.get(sc.getSelectedItemPosition()); target.acc = acs.ids.get(sa.getSelectedItemPosition());
                    target.cur = su.getSelectedItemPosition() == 0 ? null : Db.CUR[su.getSelectedItemPosition() - 1];
                    target.method = sm.getSelectedItemPosition() == 0 ? null : Db.METHODS[sm.getSelectedItemPosition() - 1];
                    render();
                }).show();
    }

    void txActions(final long id, final boolean bin) {
        Cursor c = db.txOne(id); if (!c.moveToFirst()) { c.close(); return; }
        final String kind = Db.s(c, "kind"), cur = Db.s(c, "currency"); long amt = Db.l(c, "amount");
        final long tsVal = Db.l(c, "ts"), toAmt = Db.l(c, "to_amount"), toAccId = Db.l(c, "to_account_id");
        final String acc1 = Db.s(c, "acc"), acc2 = Db.s(c, "acc2"), catName = nz(Db.s(c, "cat"), "None"), metName = nz(Db.s(c, "method"), "-");
        final String noteVal = nz(Db.s(c, "note"), ""), refVal = nz(Db.s(c, "ref"), "");
        final long delAt = bin ? Db.l(c, "deleted_at") : 0;
        final String rc = Db.s(c, "receipt"), rn = Db.s(c, "receipt_name");
        final String desc = kind + " " + Db.fmt(amt, cur);
        c.close();

        int col = kind.equals("INCOME") ? GREEN : kind.equals("EXPENSE") ? RED : GOLD;
        String sign = kind.equals("INCOME") ? "+" : kind.equals("EXPENSE") ? "-" : "";

        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = new LinearLayout(this); top.setOrientation(LinearLayout.VERTICAL); top.setGravity(Gravity.CENTER);
        top.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable tg = rr(tint(col, LIGHT ? 0x16 : 0x24), 18); tg.setStroke(dp(1), tint(col, 0x44));
        top.setBackground(tg);
        TextView kLbl = tv(kind, 11, col); kLbl.setTypeface(medium()); kLbl.setLetterSpacing(0.10f);
        TextView aLbl = tv(sign + Db.fmt(amt, cur), 28, col); aLbl.setTypeface(fontBold()); aLbl.setPadding(0, dp(2), 0, dp(2));
        TextView dLbl = tv(dtf.format(new Date(tsVal)), 12, DIM);
        top.addView(kLbl); top.addView(aLbl); top.addView(dLbl);
        f.addView(top);

        LinearLayout det = card();
        if (kind.equals("TRANSFER")) {
            det.addView(row("From", acc1, TXT));
            det.addView(row("To", acc2 + " (" + Db.fmt(toAmt, db.accCur(toAccId)) + ")", TXT));
        } else {
            det.addView(row("Category", catName, TXT));
            det.addView(row("Method", metName, TXT));
        }
        if (!refVal.isEmpty()) det.addView(row("Reference", refVal, TXT));
        if (!noteVal.isEmpty()) det.addView(row("Note", noteVal, TXT));
        if (rc != null) det.addView(row("Receipt", nz(rn, "Attached"), CYAN));
        if (bin) det.addView(row("Deleted", df.format(new Date(delAt)), RED));
        f.addView(det);

        final AlertDialog dlg = new TB().setView(wrap(f)).create();
        LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 14), 0, 0);
        if (!bin) {
            Button bEdit = btn("+ Edit", x -> { dlg.dismiss(); txDialog(kind, id, false); }); bEdit.setText("Edit");
            Button bMore = btn("More…", x -> { dlg.dismiss(); txMore(id, kind, rc, rn); });
            Button bDel = btn("Delete", x -> confirm("Delete this transaction?", "It moves to the Recycle Bin and can be restored.", () -> { dlg.dismiss(); db.trash(id, true, desc); toast("Moved to Recycle Bin"); render(); })); bDel.setTextColor(RED);
            acts.addView(bDel, w1()); acts.addView(bMore, w1()); acts.addView(bEdit, w1());
        } else {
            Button bRes = btn("+ Restore", x -> { dlg.dismiss(); db.trash(id, false, desc); toast("Restored"); render(); }); bRes.setText("Restore");
            Button bPurge = btn("Delete forever", x -> { dlg.dismiss(); new TB().setTitle("Delete permanently?").setMessage("This cannot be undone.").setPositiveButton("Delete", (d2, w2) -> { db.purge(id, desc); render(); }).setNegativeButton("Cancel", null).show(); }); bPurge.setTextColor(RED);
            acts.addView(bPurge, w1()); acts.addView(bRes, w1());
        }
        f.addView(acts);
        dlg.show();
    }

    void txDialog(final String kind, long srcId, boolean dup) { txDialog(kind, srcId, dup, 0, null, 0); }
    void txDialog(final String kind, long srcId, boolean dup, final int tintCol) { txDialog(kind, srcId, dup, tintCol, null, 0); }
    void txDialog(final String kind, long srcId, boolean dup, final int tintCol, final String customTitle, final long presetCatId) {
        final long saveId = dup ? -1 : srcId; final boolean tr = kind.equals("TRANSFER");
        final Db.Opts ac = db.accounts();
        if (ac.ids.isEmpty()) { toast("Add an account first"); return; }
        if (tr && ac.ids.size() < 2) { toast("You need two accounts for a transfer"); return; }
        final Db.Opts cs = tr ? null : db.cats(kind);
        long aId = ac.ids.get(0), a2Id = ac.ids.get(1 < ac.ids.size() ? 1 : 0), cId = 0, amt = 0, rAmt = 0;
        final long[] ts = {System.currentTimeMillis()}; String note = "", method = Db.METHODS[0], ref = "";
        if (srcId < 0 && presetCatId > 0) {
            cId = presetCatId;
            if (!tr && cs != null && cs.ids.indexOf(cId) < 0) {
                android.database.Cursor qc = db.getReadableDatabase().rawQuery("SELECT name FROM categories WHERE id=?", new String[]{"" + cId});
                if (qc.moveToFirst()) {
                    cs.ids.add(cId);
                    cs.names.add(qc.getString(0));
                }
                qc.close();
            }
        }
        if (srcId >= 0) {
            Cursor c = db.txOne(srcId);
            if (c.moveToFirst()) {
                aId = Db.l(c, "account_id"); amt = Db.l(c, "amount"); ts[0] = Db.l(c, "ts"); note = nz(Db.s(c, "note"), ""); ref = dup ? "" : nz(Db.s(c, "ref"), "");
                if (tr) { a2Id = Db.l(c, "to_account_id"); rAmt = Db.l(c, "to_amount"); }
                else { cId = Db.l(c, "category_id"); method = nz(Db.s(c, "method"), method); }
            }
            c.close();
        }
        final long fixedAccId = aId;
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText ea = heroAmount("0.00", amt);
        f.addView(label("Amount")); f.addView(ea);
        final Spinner sa = tr ? spin(ac.names.toArray(new String[0])) : null;
        final Spinner sb = tr ? spin(ac.names.toArray(new String[0])) : null;
        if (tr) {
            sa.setSelection(Math.max(0, ac.ids.indexOf(aId)));
            f.addView(label("From account")); f.addView(sa);
        }
        if (!tr) { cs.ids.add(-1L); cs.names.add("Other"); }
        final Spinner sc = tr ? null : spin(cs.names.toArray(new String[0]));
        final EditText eOtherCat = tr ? null : edit("Specify other category (optional)", InputType.TYPE_CLASS_TEXT);
        int baseMetIdx = 0;
        if (method.startsWith("UPI")) baseMetIdx = 1;
        else if (method.startsWith("Card")) baseMetIdx = 2;
        else if (method.startsWith("Cheque")) baseMetIdx = 3;
        else if (method.startsWith("Bank")) baseMetIdx = 4;
        else if (method.startsWith("Cash")) baseMetIdx = 0;
        else baseMetIdx = 5;
        final int[] metSel = {baseMetIdx};
        final String[] cardOpts = {"Credit", "Debit", "Other"};
        final String[] bankOpts = {"SBI", "Indian Bank", "Federal Bank", "IOB", "Other"};
        final int[] cashCurSel = {0};
        final int[] upiAppSel = {0};
        final int[] cardSel = {0};
        final int[] bankSel = {0};
        final EditText eOtherUpi = tr ? null : edit("Specify other UPI app (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText eOtherCard = tr ? null : edit("Specify other card type (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText eOtherBank = tr ? null : edit("Specify other bank (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText eOtherMet = tr ? null : edit("Specify other payment method (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText eChequeOther = tr ? null : edit("Other cheque details (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText efUpi = tr ? null : edit("Reference number (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText efChq = tr ? null : edit("Cheque number (optional)", InputType.TYPE_CLASS_TEXT);
        final EditText ef = edit("Reference number (optional)", InputType.TYPE_CLASS_TEXT);
        if (tr) ef.setText(ref); else { efUpi.setText(ref); efChq.setText(ref); }
        // Pre-populate sub-selections when editing
        if (!tr && srcId >= 0) {
            if (baseMetIdx == 0 && method.contains("GBP")) cashCurSel[0] = 1;
            else if (baseMetIdx == 0 && method.contains("USD")) cashCurSel[0] = 2;
            else if (baseMetIdx == 1 && method.contains("· ")) {
                String subV = method.substring(method.indexOf("· ") + 2);
                int idx = Arrays.asList(Db.UPI_APPS).indexOf(subV);
                if (idx >= 0) upiAppSel[0] = idx; else { upiAppSel[0] = Db.UPI_APPS.length - 1; eOtherUpi.setText(subV); }
            } else if (baseMetIdx == 2 && method.contains("· ")) {
                String subV = method.substring(method.indexOf("· ") + 2);
                int idx = Arrays.asList(cardOpts).indexOf(subV);
                if (idx >= 0) cardSel[0] = idx; else { cardSel[0] = cardOpts.length - 1; eOtherCard.setText(subV); }
            } else if (baseMetIdx == 3 && method.contains("· ")) {
                eChequeOther.setText(method.substring(method.indexOf("· ") + 2));
            } else if (baseMetIdx == 4 && method.contains("· ")) {
                String subV = method.substring(method.indexOf("· ") + 2);
                int idx = Arrays.asList(bankOpts).indexOf(subV);
                if (idx >= 0) bankSel[0] = idx; else { bankSel[0] = bankOpts.length - 1; eOtherBank.setText(subV); }
            } else if (baseMetIdx == 5 && !method.equals("Other")) {
                eOtherMet.setText(method);
            }
        }
        final LinearLayout detBox = tr ? null : new LinearLayout(this);
        final LinearLayout[] detPanels = tr ? null : new LinearLayout[6];
        if (!tr) {
            detBox.setOrientation(LinearLayout.VERTICAL);
            for (int i = 0; i < 6; i++) { detPanels[i] = new LinearLayout(this); detPanels[i].setOrientation(LinearLayout.VERTICAL); detBox.addView(detPanels[i]); }
            detPanels[0].addView(label("Currency")); detPanels[0].addView(pillSelector(new String[]{"INR", "GBP", "USD"}, cashCurSel, 3, null));
            detPanels[1].addView(label("UPI app"));
            eOtherUpi.setVisibility(upiAppSel[0] == Db.UPI_APPS.length - 1 ? View.VISIBLE : View.GONE);
            detPanels[1].addView(pillSelector(Db.UPI_APPS, upiAppSel, 3, () -> eOtherUpi.setVisibility(upiAppSel[0] == Db.UPI_APPS.length - 1 ? View.VISIBLE : View.GONE)));
            detPanels[1].addView(eOtherUpi); detPanels[1].addView(efUpi);
            detPanels[2].addView(label("Card type"));
            eOtherCard.setVisibility(cardSel[0] == cardOpts.length - 1 ? View.VISIBLE : View.GONE);
            detPanels[2].addView(pillSelector(cardOpts, cardSel, 3, () -> eOtherCard.setVisibility(cardSel[0] == cardOpts.length - 1 ? View.VISIBLE : View.GONE)));
            detPanels[2].addView(eOtherCard);
            detPanels[3].addView(efChq); detPanels[3].addView(eChequeOther);
            detPanels[4].addView(label("Bank"));
            eOtherBank.setVisibility(bankSel[0] == bankOpts.length - 1 ? View.VISIBLE : View.GONE);
            detPanels[4].addView(pillSelector(bankOpts, bankSel, 3, () -> eOtherBank.setVisibility(bankSel[0] == bankOpts.length - 1 ? View.VISIBLE : View.GONE)));
            detPanels[4].addView(eOtherBank);
            detPanels[5].addView(eOtherMet);
        }
        final EditText er = tr ? edit("Amount received (only if currencies differ)", DEC) : null;
        final Runnable rebuildDetails = tr ? null : () -> {
            int m = metSel[0];
            for (int i = 0; i < 6; i++) detPanels[i].setVisibility(i == m ? View.VISIBLE : View.GONE);
        };
        if (tr) {
            sb.setSelection(Math.max(0, ac.ids.indexOf(a2Id)));
            f.addView(label("To account")); f.addView(sb);
            if (rAmt > 0) er.setText(String.format(Locale.US, "%.2f", rAmt / 100.0));
            f.addView(er);
        } else {
            sc.setSelection(Math.max(0, cs.ids.indexOf(cId)));
            eOtherCat.setVisibility(View.GONE);
            sc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> p, View v, int pos, long i) {
                    eOtherCat.setVisibility(cs.ids.get(pos) == -1L ? View.VISIBLE : View.GONE);
                }
                public void onNothingSelected(AdapterView<?> p) {}
            });
            f.addView(label("Category")); f.addView(sc); f.addView(eOtherCat);
            f.addView(label("Payment method"));
            f.addView(pillSelector(Db.METHODS, metSel, 3, rebuildDetails));
            f.addView(label("Details"));
            rebuildDetails.run();
            f.addView(detBox);
        }
        final EditText en = edit("Notes (optional)", InputType.TYPE_CLASS_TEXT); en.setText(note); f.addView(en);
        if (tr) f.addView(ef);
        f.addView(label("Date")); f.addView(dateField(ts, "Select date", false));
        String nm = tr ? "transfer" : kind.equals("INCOME") ? "income" : "expense";
        String dlgTitle = (customTitle != null && !customTitle.isEmpty()) ? customTitle : ((saveId < 0 ? "Add " : "Edit ") + nm);
        final AlertDialog dlg = new TB().setTitle(dlgTitle).setView(wrap(f))
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        if (tintCol != 0) {
            dlg.setOnShowListener(x -> {
                styleTBDialog(dlg);
                if (dlg.getWindow() != null) {
                    int base = LIGHT ? 0xFFF7F6FC : (solidDark() ? (auroraLike() ? 0xFF171A30 : 0xFF07070C) : 0xFF0E0B1E);
                    int aByte = LIGHT ? 0xFA : 0xF6;
                    GradientDrawable tbg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                            new int[]{blendOpaque(base, tintCol, LIGHT ? 0.12f : 0.16f, aByte),
                                    blendOpaque(base, tintCol, 0.04f, aByte)});
                    tbg.setCornerRadius(dp(24));
                    tbg.setStroke(Math.max(1, dp(1)), tint(tintCol, 0x66));
                    dlg.getWindow().setBackgroundDrawable(tbg);
                }
                int[] ids = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
                int[] cols = {CYAN, DIM, RED};
                for (int i = 0; i < ids.length; i++) {
                    Button bt = dlg.getButton(ids[i]);
                    if (bt != null) { bt.setAllCaps(false); bt.setTextSize(15); bt.setTypeface(medium()); bt.setTextColor(cols[i]); }
                }
            });
        }
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            long amount = Db.parse(ea.getText().toString());
            if (amount <= 0) { toast("Enter a valid amount"); return; }
            long from = tr ? ac.ids.get(sa.getSelectedItemPosition()) : fixedAccId;
            String cur = (!tr && metSel[0] == 0) ? Db.CUR[cashCurSel[0]] : db.accCur(from);
            ContentValues cv = new ContentValues();
            cv.put("kind", kind); cv.put("amount", amount); cv.put("currency", cur); cv.put("ts", ts[0]);
            if (customTitle != null && customTitle.startsWith("Spend \u00B7 ")) cv.put("from_budget", 1);
            String refOut = tr ? ef.getText().toString().trim() : (metSel[0] == 1 ? efUpi.getText().toString().trim() : (metSel[0] == 3 ? efChq.getText().toString().trim() : ""));
            cv.put("note", en.getText().toString().trim()); cv.put("account_id", from); cv.put("ref", refOut);
            if (tr) {
                long to = ac.ids.get(sb.getSelectedItemPosition());
                if (to == from) { toast("Choose two different accounts"); return; }
                String tc = db.accCur(to); long ra = Db.parse(er.getText().toString());
                cv.put("to_account_id", to); cv.put("to_amount", tc.equals(cur) ? amount : (ra > 0 ? ra : db.conv(amount, cur, tc)));
                cv.putNull("category_id"); cv.putNull("method");
            } else {
                long cid = cs.ids.get(sc.getSelectedItemPosition());
                if (cid == -1L) {
                    String cc = eOtherCat.getText().toString().trim();
                    cid = cc.isEmpty() ? 0L : db.findOrCreateCat(cc, kind);
                }
                if (cid > 0) cv.put("category_id", cid); else cv.putNull("category_id");
                int m = metSel[0];
                String metVal = Db.METHODS[m];
                if (m == 0) metVal = "Cash (" + Db.CUR[cashCurSel[0]] + ")";
                else if (m == 1) {
                    String ua = Db.UPI_APPS[upiAppSel[0]];
                    if (upiAppSel[0] == Db.UPI_APPS.length - 1) { String cu = eOtherUpi.getText().toString().trim(); if (!cu.isEmpty()) ua = cu; }
                    metVal = "UPI · " + ua;
                } else if (m == 2) {
                    String ct = cardOpts[cardSel[0]];
                    if (cardSel[0] == cardOpts.length - 1) { String cc = eOtherCard.getText().toString().trim(); if (!cc.isEmpty()) ct = cc; }
                    metVal = "Card · " + ct;
                } else if (m == 3) {
                    String co = eChequeOther.getText().toString().trim();
                    metVal = co.isEmpty() ? "Cheque" : "Cheque · " + co;
                } else if (m == 4) {
                    String bk = bankOpts[bankSel[0]];
                    if (bankSel[0] == bankOpts.length - 1) { String cb = eOtherBank.getText().toString().trim(); if (!cb.isEmpty()) bk = cb; }
                    metVal = "Bank · " + bk;
                } else {
                    String cm = eOtherMet.getText().toString().trim();
                    if (!cm.isEmpty()) metVal = cm;
                }
                cv.put("method", metVal); cv.putNull("to_account_id"); cv.putNull("to_amount");
            }
            java.util.ArrayList<Long> activeBudIds = new java.util.ArrayList<>();
            if ("EXPENSE".equals(kind)) {
                Cursor bcPre = db.budgets();
                while (bcPre.moveToNext()) activeBudIds.add(bcPre.getLong(0));
                bcPre.close();
            }
            db.save(saveId, cv, kind + " " + Db.fmt(amount, cur));
            dlg.dismiss();
            if ("EXPENSE".equals(kind) && db.checkAndCompleteBudgets()) {
                java.util.HashSet<Long> stillActive = new java.util.HashSet<>();
                Cursor bcPost = db.budgets();
                while (bcPost.moveToNext()) stillActive.add(bcPost.getLong(0));
                bcPost.close();
                View completedCard = null;
                for (Long bid : activeBudIds) {
                    if (!stillActive.contains(bid)) {
                        View vCard = body.findViewWithTag(bid);
                        if (vCard != null) { completedCard = vCard; break; }
                    }
                }
                toast("Budget completed! Moved to History");
                if (completedCard != null) {
                    completedCard.animate().alpha(0f).translationY(-dp(10)).scaleX(0.96f).scaleY(0.96f).setDuration(320)
                            .withEndAction(() -> render()).start();
                } else {
                    render();
                }
            } else {
                render();
            }
        });
    }

    // ---------- Profile ----------
    void accPage() {
        h("Profile");
        String pName = db.get("profile_name", "").trim();
        String pRole = db.get("profile_role", "").trim();
        String pLoc = db.get("profile_location", "").trim();
        String pDob = db.get("profile_dob", "").trim();
        String pEmail = db.get("profile_email", "").trim();
        String pPhone = db.get("profile_phone", "").trim();
        String pUpi = db.get("profile_upi", "").trim();
        String pBio = db.get("profile_bio", "").trim();

        LinearLayout pc = card();
        LinearLayout pTop = new LinearLayout(this); pTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView av = tv(pName.isEmpty() ? "?" : pName.substring(0, 1).toUpperCase(Locale.US), 20, RELIEF ? TXT : 0xFFFFFFFF);
        av.setTypeface(fontBold()); av.setGravity(Gravity.CENTER);
        av.setBackground(RELIEF ? reliefCircle(2) : rr(tint(CYAN, LIGHT ? 0xE6 : 0xCC), 24));
        pTop.addView(av, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout pMid = new LinearLayout(this); pMid.setOrientation(LinearLayout.VERTICAL);
        TextView pTitle = tv(pName.isEmpty() ? "Set up your profile" : pName, 18, TXT);
        pTitle.setTypeface(fontBold());
        pMid.addView(pTitle);
        String subText = !pRole.isEmpty() ? pRole : (!pBio.isEmpty() ? pBio : (pName.isEmpty() ? "Fill in your details below" : "Personal profile"));
        TextView pSub = tv(subText, 12, DIM);
        pSub.setPadding(0, dp(2), 0, 0);
        pMid.addView(pSub);
        LinearLayout.LayoutParams pml = new LinearLayout.LayoutParams(0, -2, 1); pml.setMargins(dp(RELIEF ? 10 : 14), 0, 0, 0);
        pTop.addView(pMid, pml);
        pc.addView(pTop);
        body.addView(pc);

        LinearLayout formCard = card();
        TextView fh = tv("PROFILE DETAILS", 11, DIM); fh.setLetterSpacing(0.08f); fh.setTypeface(medium()); fh.setPadding(0, 0, 0, dp(4));
        formCard.addView(fh);

        final EditText en = edit("Your name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS); en.setText(pName);
        final EditText er = edit("Occupation / Role (optional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS); er.setText(pRole);
        final EditText el = edit("City / Location (optional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS); el.setText(pLoc);
        final EditText ed = edit("Date of birth (optional)", InputType.TYPE_CLASS_TEXT); ed.setText(pDob);
        final EditText ee = edit("Email (optional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS); ee.setText(pEmail);
        final EditText ep = edit("Phone (optional)", InputType.TYPE_CLASS_PHONE); ep.setText(pPhone);
        final EditText eu = edit("UPI ID (optional)", InputType.TYPE_CLASS_TEXT); eu.setText(pUpi);
        final EditText eb = edit("Bio or note (optional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES); eb.setText(pBio);

        formCard.addView(label("Name")); formCard.addView(en);
        formCard.addView(label("Occupation / Role")); formCard.addView(er);
        formCard.addView(label("Location")); formCard.addView(el);
        formCard.addView(label("Date of birth")); formCard.addView(ed);
        formCard.addView(label("Email")); formCard.addView(ee);
        formCard.addView(label("Phone")); formCard.addView(ep);
        formCard.addView(label("UPI ID")); formCard.addView(eu);
        formCard.addView(label("Bio / Note")); formCard.addView(eb);

        Button saveBtn = btn("Save profile", x -> {
            db.set("profile_name", en.getText().toString().trim());
            db.set("profile_role", er.getText().toString().trim());
            db.set("profile_location", el.getText().toString().trim());
            db.set("profile_dob", ed.getText().toString().trim());
            db.set("profile_email", ee.getText().toString().trim());
            db.set("profile_phone", ep.getText().toString().trim());
            db.set("profile_upi", eu.getText().toString().trim());
            db.set("profile_bio", eb.getText().toString().trim());
            toast("Profile saved");
            render();
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-1, -2);
        sLp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 8 : 14)), 0, 0);
        formCard.addView(saveBtn, sLp);
        body.addView(formCard);

        int bCnt = 0; Cursor bc = db.budgets(); while (bc.moveToNext()) bCnt++; bc.close();
        int gCnt = 0; Cursor gc = db.goals(false); while (gc.moveToNext()) gCnt++; gc.close();
        int tCnt = db.totalActiveTxCount();
        LinearLayout ov = card();
        TextView ovh = tv("OVERVIEW", 11, DIM); ovh.setLetterSpacing(0.08f); ovh.setTypeface(medium()); ovh.setPadding(0, 0, 0, dp(4));
        ov.addView(ovh);
        ov.addView(row("Active budgets", "" + bCnt, GOLD));
        ov.addView(row("Active savings goals", "" + gCnt, GREEN));
        ov.addView(row("Recorded transactions", "" + tCnt, CYAN));
        body.addView(ov);
    }

    void accountsManagePage() {
        backRow("Accounts", null);
        LinearLayout actCard = card();
        TextView ah = tv("ACCOUNT ACTIONS", 11, DIM); ah.setLetterSpacing(0.08f); ah.setTypeface(medium()); ah.setPadding(0, 0, 0, dp(6));
        actCard.addView(ah);
        actCard.addView(btn("+ Create new account", x -> accDialog(-1)));
        Button trBtn = btn("\u21C4 Account transfer", x -> txDialog("TRANSFER", -1, false));
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(-1, -2);
        trLp.setMargins(0, dp(8), 0, 0);
        actCard.addView(trBtn, trLp);
        body.addView(actCard);

        Db.Opts ac = db.accounts();
        LinearLayout cd = card();
        TextView lh = tv("YOUR ACCOUNTS", 11, DIM); lh.setLetterSpacing(0.08f); lh.setTypeface(medium()); lh.setPadding(0, 0, 0, dp(4));
        cd.addView(lh);
        for (int i = 0; i < ac.ids.size(); i++) {
            final long id = ac.ids.get(i);
            long bal = db.balance(id);
            LinearLayout r = row(ac.names.get(i), Db.fmt(bal, db.accCur(id)), bal >= 0 ? GREEN : RED);
            r.setPadding(0, dp(10), 0, dp(10));
            r.setOnClickListener(x -> accDialog(id));
            cd.addView(r);
        }
        body.addView(cd);
    }

    void accDialog(final long id) {
        String nm = "", ty = Db.ACC_TYPES[0], cu = "INR", no = ""; long op = 0; boolean used = false;
        if (id >= 0) {
            Cursor c = db.acc(id);
            if (c.moveToFirst()) { nm = Db.s(c, "name"); ty = nz(Db.s(c, "type"), ty); cu = Db.s(c, "currency"); op = Db.l(c, "opening"); no = nz(Db.s(c, "note"), ""); }
            c.close(); used = db.txCount(id) > 0;
        }
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText eo = heroAmount("0.00", 0); eo.setInputType(DEC | InputType.TYPE_NUMBER_FLAG_SIGNED);
        if (id >= 0) eo.setText(String.format(Locale.US, "%.2f", op / 100.0));
        final EditText en = edit("Account name", InputType.TYPE_CLASS_TEXT); en.setText(nm);
        final int[] typeSel = {Math.max(0, Arrays.asList(Db.ACC_TYPES).indexOf(ty))};
        final int[] curSel = {Math.max(0, Arrays.asList(Db.CUR).indexOf(cu))};
        final EditText ee = edit("Note (optional)", InputType.TYPE_CLASS_TEXT); ee.setText(no);
        f.addView(label("Opening balance")); f.addView(eo);
        f.addView(label("Account name")); f.addView(en);
        f.addView(label("Type")); f.addView(pillSelector(Db.ACC_TYPES, typeSel, 2, null));
        if (!used) {
            f.addView(label("Currency")); f.addView(pillSelector(Db.CUR, curSel, 3, null));
        } else {
            f.addView(label("Currency (locked: " + cu + ")"));
        }
        f.addView(ee);
        AlertDialog.Builder b = new TB().setTitle(id < 0 ? "Add account" : "Edit account").setView(wrap(f))
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null);
        if (id >= 0) b.setNeutralButton("Delete", (d, w) -> confirm("Delete this account?", "Are you sure you want to delete this account?", () -> {
            if (db.deleteAccount(id)) { toast("Account deleted"); render(); } else toast("This account has transactions, so it can't be deleted");
        }));
        final AlertDialog dlg = b.create(); dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String n = en.getText().toString().trim(); if (n.isEmpty()) { toast("Enter a name"); return; }
            long o = 0; String os = eo.getText().toString().trim();
            if (!os.isEmpty()) { o = Db.parse(os); if (o == Long.MIN_VALUE) { toast("Invalid opening balance"); return; } }
            ContentValues cv = new ContentValues(); cv.put("name", n); cv.put("type", Db.ACC_TYPES[typeSel[0]]);
            cv.put("currency", Db.CUR[curSel[0]]); cv.put("opening", o); cv.put("note", ee.getText().toString().trim());
            db.saveAccount(id, cv); dlg.dismiss(); render();
        });
    }

    // ---------- More ----------
    View menuItem(String emoji, String title, String subtitle, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(0, dp(9), 0, dp(9)); r.setBackground(rowRipple());
        if (neo()) {
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(neoShadowDrawable(neoEmojiToRes(emoji), GOLD));
            ic.setPadding(dp(9), dp(9), dp(9), dp(9));
            ic.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true));
            r.addView(ic, new LinearLayout.LayoutParams(dp(42), dp(42)));
        } else {
            TextView ic = tv(emoji, 18, TXT); ic.setGravity(Gravity.CENTER); ic.setBackground(rr(tint(GOLD, LIGHT ? 0x1A : 0x26), 14)); r.addView(ic, new LinearLayout.LayoutParams(dp(42), dp(42)));
        }
        LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); TextView a = tv(title, 15, TXT); a.setTypeface(medium()); mid.addView(a);
        if (subtitle != null) { TextView b = tv(subtitle, 12, DIM); b.setPadding(0, dp(1), 0, 0); mid.addView(b); }
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, -2, 1); ml.setMargins(dp(RELIEF ? 10 : 14), 0, dp(8), 0); r.addView(mid, ml);
        ImageView ch = new ImageView(this);
        if (RELIEF) ch.setImageDrawable(neoShadowDrawable(R.drawable.ic_neo_chevron_right, DIM));
        else { ch.setImageResource(R.drawable.ic_chevron_right); ch.setColorFilter(DIM); }
        r.addView(ch, new LinearLayout.LayoutParams(dp(22), dp(22)));
        r.setOnClickListener(l); press(r); return r;
    }
    View settingsTile(String emoji, String title, String subtitle, int accent, View.OnClickListener l) {
        boolean light = LIGHT;
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(RELIEF ? 16 : (neo() ? 16 : 12)), dp(RELIEF ? 15 : (neo() ? 15 : 12)), dp(RELIEF ? 16 : (neo() ? 16 : 12)), dp(RELIEF ? 15 : (neo() ? 16 : 12)));
        int[] cols = light ? new int[]{0xFFFFFFFF, blendOpaque(0xFFFFFFFF, accent, 0.10f, 0xFF)}
                : (solidDark()
                ? new int[]{blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0B0B12), accent, 0.14f, 0xFA), (auroraLike() ? 0xFA171A30 : 0xFA07070C)}
                : new int[]{blendOpaque(0xFF14112B, accent, 0.18f, 0xF5), blendOpaque(0xFF100D24, accent, 0.06f, 0xF5)});
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        bg.setCornerRadius(dp(16));
        bg.setStroke(Math.max(1, dp(1)), tint(accent, light ? 0x55 : 0x44));
        tile.setBackground(ripple(tint(accent, 0x33), bg, 16));
        if (neo()) tile.setBackground(neoRipple(RELIEF2 ? 22 : 18, accent, RELIEF ? reliefPressDrawable(RELIEF2 ? 22 : 18, 2, true) : neoRaised(18, true)));
        if ("liquid".equals(THEME)) glowViews.add(tile);

        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        icLp.setMargins(0, 0, 0, dp(8));
        if (neo()) {
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(neoShadowDrawable(neoEmojiToRes(emoji), accent));
            if (RELIEF) {
                ic.setPadding(dp(8), dp(8), dp(8), dp(8));
                ic.setBackground(reliefCircle(2));
            } else {
                ic.setPadding(dp(9), dp(9), dp(9), dp(9));
                ic.setBackground(neoInset(12, true));
            }
            tile.addView(ic, icLp);
        } else {
            TextView ic = tv(emoji, 18, TXT);
            ic.setGravity(Gravity.CENTER);
            ic.setBackground(rr(tint(accent, light ? 0x1F : 0x2A), 12));
            tile.addView(ic, icLp);
        }

        TextView tTv = tv(title, 13, TXT);
        tTv.setTypeface(medium());
        if (RELIEF) { tTv.setMaxLines(2); tTv.setEllipsize(android.text.TextUtils.TruncateAt.END); } else { tTv.setSingleLine(true); }
        tTv.setIncludeFontPadding(false);
        tTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        // Soft Ledger: reserve two title lines so every tile in a row has the same height and subtitles line up.
        if (NEO3) { tTv.setSingleLine(false); tTv.setMaxLines(2); tTv.setMinLines(2); }
        tile.addView(tTv);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sTv = tv(subtitle, 11, DIM);
            sTv.setMaxLines(2);
            sTv.setIncludeFontPadding(false);
            sTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            sTv.setPadding(0, dp(4), 0, 0);
            tile.addView(sTv);
        }
        tile.setOnClickListener(l);
        press(tile);
        return tile;
    }
    void addTileGrid(LinearLayout parent, List<View> tiles) {
        for (int i = 0; i < tiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            if (neo()) row.setClipChildren(false);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
            rLp.setMargins(0, dp(RELIEF2 ? 7 : (RELIEF ? 0 : 4)), 0, dp(RELIEF2 ? 7 : (RELIEF ? 0 : 4)));
            row.setLayoutParams(rLp);

            View t1 = tiles.get(i);
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -1, 1f);
            lp1.setMargins(0, 0, dp(RELIEF2 ? 8 : (RELIEF ? 0 : 4)), 0);
            row.addView(t1, lp1);

            if (i + 1 < tiles.size()) {
                View t2 = tiles.get(i + 1);
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -1, 1f);
                lp2.setMargins(dp(RELIEF2 ? 8 : (RELIEF ? 0 : 4)), 0, 0, 0);
                row.addView(t2, lp2);
            } else {
                View sp = new View(this);
                LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 1, 1f);
                spLp.setMargins(dp(RELIEF ? 0 : 4), 0, 0, 0);
                row.addView(sp, spLp);
            }
            parent.addView(row);
        }
    }
    void more() {
        String disp = db.get("disp", "INR");
        h("Settings");

        TextView h1 = tv("MONEY", 11, DIM); h1.setPadding(dp(4), dp(4), dp(4), dp(4)); body.addView(h1);
        ArrayList<View> g1 = new ArrayList<>();
        g1.add(settingsTile("\uD83D\uDCB1", "Display currency", disp, CYAN, x -> pick("Display currency", Db.CUR, java.util.Arrays.asList(Db.CUR).indexOf(disp), i -> { db.set("disp", Db.CUR[i]); render(); })));
        String rateSummary = String.format(Locale.US, "GBP ₹%.0f · USD ₹%.0f", db.rate("GBP"), db.rate("USD"));
        g1.add(settingsTile("\uD83D\uDD04", "Exchange rates", rateSummary, GOLD, x -> { tab = 5; sub = "rates"; render(); }));
        g1.add(settingsTile("\uD83D\uDD01", "Recurring", "Auto-scheduled", HERO1, x -> { tab = 5; sub = "rec"; render(); }));
        g1.add(settingsTile("\uD83D\uDCF2", "UPI Tracker", "Payments & refs", GREEN, x -> { tab = 5; sub = "upi"; render(); }));
        g1.add(settingsTile("\uD83C\uDFF7\uFE0F", "Categories", "View & edit", 0xFFF59E0B, x -> { tab = 5; sub = "cat"; render(); }));
        g1.add(settingsTile("\uD83D\uDCB3", "Accounts", "Create, transfer & manage", CYAN, x -> { tab = 5; sub = "acc"; render(); }));
        addTileGrid(body, g1);

        TextView h2 = tv("INSIGHTS & LOGS", 11, DIM); h2.setPadding(dp(4), dp(RELIEF ? 8 : 12), dp(4), dp(RELIEF ? 1 : 4)); body.addView(h2);
        ArrayList<View> g2 = new ArrayList<>();
        g2.add(settingsTile("\uD83D\uDCC5", "Calendar", "Monthly view", CYAN, x -> { tab = 5; sub = "cal"; calOff = 0; calDay = 0; render(); }));
        g2.add(settingsTile("\uD83D\uDD58", "Activity log", "Recent actions", HERO1, x -> { sub = "log"; render(); }));
        g2.add(settingsTile("\uD83D\uDDD1\uFE0F", "Recycle Bin", "Deleted items", RED, x -> { sub = "bin"; render(); }));
        addTileGrid(body, g2);

        TextView h3 = tv("DATA & PRIVACY", 11, DIM); h3.setPadding(dp(4), dp(RELIEF ? 8 : 12), dp(4), dp(RELIEF ? 1 : 4)); body.addView(h3);
        ArrayList<View> g3 = new ArrayList<>();
        g3.add(settingsTile("\u2601\uFE0F", "Backup & Restore", "Local, Drive & NAS", CYAN, x -> { sub = "bak"; render(); }));
        g3.add(settingsTile("\uD83D\uDCE4", "Export data", "CSV, Excel, PDF", GREEN, x -> { sub = "exp"; render(); }));
        g3.add(settingsTile("\uD83D\uDD12", "Security & privacy", Security.hasPin(this) ? "App lock ON" : "App lock OFF", GOLD, x -> { sub = "sec"; render(); }));
        String tLabel;
        if (NEO3) {
            boolean slAuto = "neumorphic3".equals(neoPref());
            tLabel = slAuto ? "Soft Ledger" : ("Soft Ledger" + (LIGHT ? " \u00B7 Light" : " \u00B7 Dark"));
        } else if (RELIEF) {
            boolean sr2 = neoPref().startsWith("softrelief2");
            String srName = sr2 ? "Soft Relief 2" : "Soft Relief";
            boolean srAuto = "softrelief".equals(neoPref()) || "softrelief2".equals(neoPref());
            tLabel = srAuto ? srName : (srName + (LIGHT ? " \u00B7 Light" : " \u00B7 Dark"));
        } else {
            tLabel = "light".equals(THEME) ? "White" : ("amoled".equals(THEME) ? "AMOLED Black" : "Soft Relief");
        }
        g3.add(settingsTile("\uD83C\uDFA8", "Theme", tLabel, 0xFFEC4899, x -> themePick()));
        addTileGrid(body, g3);

        TextView note = tv("My Finance keeps your data on this device by default, with optional backup to Google Drive or your own private server / NAS. Never enter UPI PINs, OTPs or bank passwords anywhere.", 12, DIM);
        note.setPadding(dp(4), dp(RELIEF ? 8 : 14), dp(4), 0);
        body.addView(note);
    }

    void ratesDialog() {
        tab = 5; sub = "rates"; render();
    }
    void ratesPage() {
        backRow("Exchange rates");

        LinearLayout rateCard = card();
        rateCard.addView(tv("MANUAL RATES (BASE: INR)", 11, DIM));
        final EditText g = edit("INR per 1 GBP", DEC), u = edit("INR per 1 USD", DEC);
        g.setText(String.format(Locale.US, "%.2f", db.rate("GBP")));
        u.setText(String.format(Locale.US, "%.2f", db.rate("USD")));
        rateCard.addView(label("1 GBP = ? INR")); rateCard.addView(g);
        rateCard.addView(label("1 USD = ? INR")); rateCard.addView(u);

        final TextView crossTv = tv("", 12, DIM);
        crossTv.setPadding(0, dp(10), 0, dp(6));
        rateCard.addView(crossTv);

        final TextView errTv = tv("", 12, RED);
        errTv.setVisibility(View.GONE);
        rateCard.addView(errTv);

        LinearLayout btnRow = new LinearLayout(this);
        Button bSave = btn("Save rates", x -> {
            try {
                double a = Double.parseDouble(g.getText().toString().trim());
                double b = Double.parseDouble(u.getText().toString().trim());
                if (a <= 0 || b <= 0 || Double.isNaN(a) || Double.isNaN(b) || Double.isInfinite(a) || Double.isInfinite(b)) {
                    throw new NumberFormatException();
                }
                errTv.setVisibility(View.GONE);
                db.setRate("GBP", a); db.setRate("USD", b);
                toast("Exchange rates saved");
                render();
            } catch (NumberFormatException e) {
                errTv.setText("Enter valid positive numbers for both GBP and USD.");
                errTv.setVisibility(View.VISIBLE);
            }
        });
        bSave.setSingleLine(true);
        Button bReset = btn("Reset defaults", x -> confirm("Warning: Reset exchange rates?", "This will erase your custom exchange rates and restore defaults (1 GBP = 105.00 INR, 1 USD = 83.00 INR). Continue?", () -> {
            db.setRate("GBP", 105.0); db.setRate("USD", 83.0);
            toast("Default rates restored");
            render();
        }));
        bReset.setSingleLine(true);
        btnRow.addView(bSave, w1()); btnRow.addView(bReset, w1());
        rateCard.addView(btnRow);
        body.addView(rateCard);

        LinearLayout convCard = card();
        convCard.addView(tv("QUICK CURRENCY CONVERTER", 11, DIM));
        final EditText amtIn = edit("Amount to convert", DEC);
        amtIn.setText("100");
        convCard.addView(label("Amount")); convCard.addView(amtIn);
        final int[] fromSel = {2}; // USD
        final int[] toSel = {0};   // INR
        final TextView convOut = tv("", 16, GREEN);
        convOut.setTypeface(medium());
        convOut.setPadding(0, dp(10), 0, dp(2));

        final Runnable updateLive = () -> {
            double rG = db.rate("GBP"), rU = db.rate("USD");
            try {
                double tg = Double.parseDouble(g.getText().toString().trim());
                double tu = Double.parseDouble(u.getText().toString().trim());
                if (tg > 0 && tu > 0) { rG = tg; rU = tu; }
            } catch (Exception ignored) {}
            crossTv.setText(String.format(Locale.US,
                    "1 GBP = ₹%.2f = $%.2f USD\n1 USD = ₹%.2f = £%.2f GBP\n₹100 = £%.2f = $%.2f",
                    rG, rG / rU, rU, rU / rG, 100.0 / rG, 100.0 / rU));
            try {
                double val = Double.parseDouble(amtIn.getText().toString().trim());
                String fc = Db.CUR[fromSel[0]], tc = Db.CUR[toSel[0]];
                double rf = fc.equals("INR") ? 1.0 : (fc.equals("GBP") ? rG : rU);
                double rt = tc.equals("INR") ? 1.0 : (tc.equals("GBP") ? rG : rU);
                double res = val * rf / rt;
                convOut.setText(String.format(Locale.US, "%s %.2f = %s %.2f", fc, val, tc, res));
            } catch (Exception e) {
                convOut.setText("Enter an amount above");
            }
        };

        convCard.addView(label("From"));
        convCard.addView(pillSelector(Db.CUR, fromSel, 3, updateLive));
        convCard.addView(label("To"));
        convCard.addView(pillSelector(Db.CUR, toSel, 3, updateLive));
        convCard.addView(convOut);
        TextWatcher liveTw = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { updateLive.run(); }
        };
        g.addTextChangedListener(liveTw);
        u.addTextChangedListener(liveTw);
        amtIn.addTextChangedListener(liveTw);
        updateLive.run();
        body.addView(convCard);

        body.addView(tv("Rates are stored offline on your device. Existing transactions keep their original currency and amount; only converted totals use these rates.", 11, DIM));
    }

    void backRow(String title) { backRow(title, null); }
    void backRow(String title, final String dest) {
        h(title);
    }

    void catPage() {
        backRow("Categories");
        body.addView(btn("+ Add category", x -> catDialog(-1, "", "EXPENSE")));
        LinearLayout incCard = card();
        incCard.addView(tv("Income categories", 14, GREEN));
        LinearLayout expCard = card();
        expCard.addView(tv("Expense categories", 14, RED));
        int incCount = 0, expCount = 0;
        Cursor c = db.catList();
        while (c.moveToNext()) {
            final long id = c.getLong(0); final String n = c.getString(1), t = c.getString(2);
            boolean isInc = "INCOME".equals(t);
            LinearLayout r = row(n, isInc ? "Income" : "Expense", isInc ? GREEN : RED);
            r.setPadding(0, dp(10), 0, dp(10)); r.setOnClickListener(x -> catDialog(id, n, t));
            if (isInc) { incCard.addView(r); incCount++; }
            else { expCard.addView(r); expCount++; }
        }
        c.close();
        if (incCount == 0) incCard.addView(tv("None yet.", 13, DIM));
        if (expCount == 0) expCard.addView(tv("None yet.", 13, DIM));
        body.addView(incCard);
        body.addView(expCard);
    }

    void catDialog(final long id, String name, String type) {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final int[] tSel = {"INCOME".equals(type) ? 1 : 0};
        if (id < 0) { f.addView(pillSelector(new String[]{"Expense", "Income"}, tSel, 2, new int[]{RED, GREEN}, null)); }
        final EditText en = edit("Category name", InputType.TYPE_CLASS_TEXT); en.setText(name);
        f.addView(label("Category name")); f.addView(en);
        AlertDialog.Builder b = new TB().setTitle(id < 0 ? "Add category" : "Edit category").setView(wrap(f))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String n = en.getText().toString().trim(); if (n.isEmpty()) { toast("Enter a name"); return; }
                    db.saveCat(id, n, tSel[0] == 0 ? "EXPENSE" : "INCOME"); render();
                });
        if (id >= 0) b.setNeutralButton("Delete", (d, w) -> confirm("Delete this category?", "Existing saved transactions keep their data and category name. It will only be removed from new entries.", () -> {
            db.deleteCat(id); toast("Category deleted"); render();
        }));
        b.show();
    }

    void binPage() {
        backRow("Recycle Bin");
        Cursor c = db.txList(null, null, true, 0); LinearLayout cd = card();
        while (c.moveToNext()) cd.addView(txRow(c, true));
        if (c.getCount() == 0) cd.addView(tv("The Recycle Bin is empty.", 13, DIM));
        c.close(); body.addView(cd);
        Cursor dc = db.debts(null, true);
        if (dc.getCount() > 0) {
            LinearLayout dd = card(); dd.addView(tv("Deleted money lent / borrowed", 13, DIM));
            while (dc.moveToNext()) {
                final long id = Db.l(dc, "id"); final String nm = Db.s(dc, "person"); String cur = Db.s(dc, "currency");
                LinearLayout r = row(nm + " · " + (Db.s(dc, "kind").equals("LENT") ? "lent" : "borrowed"), Db.fmt(Db.l(dc, "amount"), cur), DIM); r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(x -> binItem("Restore this record?", nm, () -> { db.trashDebt(id, false, nm); render(); }, () -> { db.purgeDebt(id, nm); render(); })); dd.addView(r);
            }
            body.addView(dd);
        }
        dc.close();
        Cursor gc = db.goals(true);
        if (gc.getCount() > 0) {
            LinearLayout gd = card(); gd.addView(tv("Deleted saving goals", 13, DIM));
            while (gc.moveToNext()) {
                final long id = Db.l(gc, "id"); final String nm = Db.s(gc, "name");
                LinearLayout r = row(nm, Db.fmt(Db.l(gc, "saved"), Db.s(gc, "currency")), DIM); r.setPadding(0, dp(10), 0, dp(10));
                r.setOnClickListener(x -> binItem("Restore this goal?", nm, () -> { db.trashGoal(id, false, nm); render(); }, () -> { db.purgeGoal(id, nm); render(); })); gd.addView(r);
            }
            body.addView(gd);
        }
        gc.close();
    }
    void binItem(String title, String name, final Runnable restore, final Runnable purge) {
        new TB().setTitle(title).setMessage(name)
                .setPositiveButton("Restore", (d, w) -> { restore.run(); toast("Restored"); })
                .setNegativeButton("Delete forever", (d, w) -> new TB().setTitle("Delete permanently?").setMessage("This cannot be undone.")
                        .setPositiveButton("Delete", (d2, w2) -> purge.run()).setNegativeButton("Cancel", null).show())
                .setNeutralButton("Close", null).show();
    }

    void logPage() {
        backRow("Activity history");
        Cursor c = db.logs(); LinearLayout cd = card();
        SimpleDateFormat tf = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
        while (c.moveToNext()) {
            LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(0, dp(6), 0, dp(6));
            r.addView(tv(Db.s(c, "action") + " · " + nz(Db.s(c, "detail"), ""), 14, TXT)); r.addView(tv(tf.format(new Date(Db.l(c, "ts"))), 11, DIM)); cd.addView(r);
        }
        if (c.getCount() == 0) cd.addView(tv("No activity yet.", 13, DIM));
        c.close();
        Cursor hc = db.histList(); LinearLayout hd = card(); hd.addView(tv("Undo / redo history (tap to see previous and new values)", 13, DIM));
        while (hc.moveToNext()) {
            final String lb = Db.s(hc, "label"), bf = nz(Db.s(hc, "snap_before"), "(did not exist)"), af = nz(Db.s(hc, "snap_after"), "(removed)");
            LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(0, dp(6), 0, dp(6));
            boolean un = Db.l(hc, "undone") == 1;
            r.addView(tv(lb + (un ? "  (undone)" : ""), 14, un ? DIM : TXT)); r.addView(tv(tf.format(new Date(Db.l(hc, "ts"))), 11, DIM));
            r.setOnClickListener(x -> new TB().setTitle(lb).setMessage("Before:\n" + bf + "\n\nAfter:\n" + af).setPositiveButton("OK", null).show()); hd.addView(r);
        }
        if (hc.getCount() == 0) hd.addView(tv("No undoable changes yet.", 13, DIM));
        hc.close(); body.addView(cd); body.addView(hd);
    }

    // ================= v2 UI =================
    static final String[] FREQ = {"WEEKLY", "MONTHLY", "YEARLY"};
    String upiStatus = null;

    View bar(long v, long max, int color) {
        LinearLayout b = new LinearLayout(this);
        b.setBackground(neo() ? neoInset(6, true) : rr(TRACK, 5));
        if (neo()) b.setPadding(dp(2), dp(2), dp(2), dp(2));
        float f = max > 0 ? Math.max(0f, Math.min(1f, (float) v / max)) : 0f;
        View a = new View(this); a.setBackground(rr(color, 5)); a.setPivotX(0f); a.setScaleX(0f);
        b.addView(a, new LinearLayout.LayoutParams(0, dp(10), f)); b.addView(new View(this), new LinearLayout.LayoutParams(0, dp(10), 1f - f));
        a.animate().scaleX(1f).setStartDelay(200).setDuration(700).setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(10)); p.setMargins(0, dp(3), 0, dp(7)); b.setLayoutParams(p); return b;
    }
    void pickDate(final long[] ts, final Button b) {
        Calendar cal = Calendar.getInstance(); cal.setTimeInMillis(ts[0]);
        final DatePickerDialog dpDlg = new DatePickerDialog(this, (pk, yy, mm, dd) -> { cal.set(yy, mm, dd); ts[0] = cal.getTimeInMillis(); b.setText(df.format(new Date(ts[0]))); },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        if (neo()) {
            open.add(dpDlg);
            dpDlg.setOnShowListener(x -> styleTBDialog(dpDlg));
        }
        dpDlg.show();
    }
    List<Map.Entry<String, Long>> sorted(Map<String, Long> m) {
        List<Map.Entry<String, Long>> l = new ArrayList<>(m.entrySet()); Collections.sort(l, (a, b) -> Long.compare(b.getValue(), a.getValue())); return l;
    }
    String cap(String s) { return s.charAt(0) + s.substring(1).toLowerCase(); }

    // ---------- Home cards ----------
    LinearLayout budgetsCard() {
        final BidirectionalTileSync wrapper = new BidirectionalTileSync(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        if (!populateBudgetsCard(wrapper)) return null;
        return wrapper;
    }
    boolean populateBudgetsCard(final LinearLayout cd) {
        cd.removeAllViews();
        Cursor c = db.budgets(); if (c.getCount() == 0) { c.close(); return false; }
        long[] m = Db.monthRange(0);
        boolean light = LIGHT;
        LinearLayout.LayoutParams cdLp = new LinearLayout.LayoutParams(-1, -2);
        cdLp.setMargins(0, dp(RELIEF2 ? 18 : 10), 0, dp(RELIEF2 ? 8 : 4));
        cd.setLayoutParams(cdLp);

        ArrayList<Object[]> items = new ArrayList<>();
        while (c.moveToNext()) {
            long id = c.getLong(0);
            long cat = c.isNull(1) ? 0 : c.getLong(1);
            long amt = c.getLong(2);
            String cur = c.getString(3);
            String name = c.isNull(4) ? "Overall" : c.getString(4);
            int bCol = c.getColumnCount() > 5 ? c.getInt(5) : 0;
            long sp = db.spent(cat, m[0], m[1], cur);
            items.add(new Object[]{id, cat, amt, cur, name, sp, bCol});
        }
        c.close();

        java.util.HashSet<Integer> usedCols = new java.util.HashSet<>();
        for (Object[] it : items) {
            long bid = (Long) it[0];
            int bCol = (Integer) it[6];
            boolean dup = (bCol == 0);
            if (!dup) {
                for (int uc : usedCols) {
                    if (isColorTooSimilar(bCol, uc)) { dup = true; break; }
                }
            }
            if (dup) {
                bCol = nextUniqueBudgetColor(usedCols);
                it[6] = bCol;
                db.saveBudgetColor(bid, bCol);
            }
            usedCols.add(bCol);
        }

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(4), dp(RELIEF2 ? 2 : 0), dp(4), dp(RELIEF2 ? 8 : 6));

        TextView hTitleTv = tv("Budgets this month", 13, DIM);
        hdr.addView(hTitleTv, new LinearLayout.LayoutParams(0, -2, 1f));

        final ArrayList<View> bTiles = new ArrayList<>();
        final ArrayList<View> bExtraTiles = new ArrayList<>();
        final ArrayList<Charts.BudgetRing> bRings = new ArrayList<>();
        final ArrayList<GradientDrawable> bBgs = new ArrayList<>();
        final ArrayList<int[]> bOrigCols = new ArrayList<>();
        final ArrayList<Integer> bOrigBorders = new ArrayList<>();
        final LinearLayout extraBox = new LinearLayout(this);
        extraBox.setOrientation(LinearLayout.VERTICAL);


        cd.addView(hdr);
        final LinearLayout tilesWrap = new LinearLayout(this);
        tilesWrap.setOrientation(LinearLayout.VERTICAL);
        tilesWrap.setClipChildren(false); tilesWrap.setClipToPadding(false);         tilesWrap.setPadding(0, dp(RELIEF2 ? 16 : 12), 0, dp(2));

        LinearLayout firstRow = new LinearLayout(this);
        firstRow.setOrientation(LinearLayout.HORIZONTAL);
        firstRow.setGravity(Gravity.TOP);
        firstRow.setClipChildren(false); firstRow.setClipToPadding(false);
        extraBox.setClipChildren(true); extraBox.setClipToPadding(true);

        int rowCount = (items.size() + 2) / 3;
        for (int r = 0; r < rowCount; r++) {
            LinearLayout rowLayout = (r == 0) ? firstRow : new LinearLayout(this);
            rowLayout.setClipChildren(false); rowLayout.setClipToPadding(false);
            if (r > 0) {
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setGravity(Gravity.TOP);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
                rLp.setMargins(0, dp(RELIEF2 ? 14 : 6), 0, 0);
                rowLayout.setLayoutParams(rLp);
            }
            for (int colIdx = 0; colIdx < 3; colIdx++) {
                int idx = r * 3 + colIdx;
                if (idx >= items.size()) {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, 1, 1f);
                    sLp.setMargins(dp(RELIEF2 ? 6 : 4), 0, dp(RELIEF2 ? 6 : 4), 0);
                    rowLayout.addView(spacer, sLp);
                    continue;
                }
                Object[] it = items.get(idx);
                final long amt = (Long) it[2], sp = (Long) it[5];
                final String name = (String) it[4];
                final int savedCol = (Integer) it[6];
                boolean over = sp > amt;
                int pct = amt > 0 ? (int) (sp * 100 / amt) : 0;
                int baseCol = RELIEF ? reliefTint(savedCol != 0 ? savedCol : GOLD) : (savedCol != 0 ? savedCol : GOLD);
                int ringCol = over ? RED : baseCol;
                int innerCol = light ? blendOpaque(0xFFFFFFFF, baseCol, 0.14f, 0xFF)
                        : (solidDark() ? blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), baseCol, 0.22f, 0xFF)
                        : blendOpaque(0xFF14112B, baseCol, 0.24f, 0xFF));
                int borderCol = tint(baseCol, light ? 0x66 : 0x55);

                LinearLayout tile = new LinearLayout(this) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                        int w = getMeasuredWidth();
                        int h = Math.max(w, getMeasuredHeight());
                        super.onMeasure(
                                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
                        );
                    }
                    // Soft Relief 2 draws its own shadow. The stock tile sync still applies all its
                    // motion, but a system elevation shadow would paint a grey box over the face.
                    @Override public void setElevation(float e) { super.setElevation(RELIEF2 ? 0f : e); }
                    @Override public void setTranslationZ(float z) { super.setTranslationZ(RELIEF2 ? 0f : z); }
                };
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
                tile.setPadding(dp(neo() ? (RELIEF2 ? 12 : 10) : 6), dp(neo() ? 14 : 12), dp(neo() ? (RELIEF2 ? 12 : 10) : 6), dp(neo() ? (RELIEF2 ? 12 : 12) : 8));
                int[] tileCols = light ? new int[]{0xFFFFFFFF, blendOpaque(0xFFFFFFFF, baseCol, 0.12f, 0xFF)}
                        : (solidDark()
                        ? new int[]{blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), baseCol, 0.16f, 0xFA), (auroraLike() ? 0xFA171A30 : 0xFA07070C)}
                        : new int[]{blendOpaque(0xFF14112B, baseCol, 0.20f, 0xF5), blendOpaque(0xFF100D24, baseCol, 0.06f, 0xF5)});
                GradientDrawable tileBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, tileCols);
                tileBg.setCornerRadius(dp(16));
                tileBg.setStroke(Math.max(1, dp(1)), borderCol);
                tile.setBackground(ripple(tint(baseCol, 0x33), tileBg, 16));
                if (neo()) tile.setBackground(RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised(18, true));
                if (RELIEF2) roundOutline(tile, dpf(22f));
                press(tile);
                if ("liquid".equals(THEME)) glowViews.add(tile);
                final int bTileIdx = idx;
                bTiles.add(tile);
                if (r > 0) bExtraTiles.add(tile);
                bBgs.add(tileBg);
                bOrigCols.add(tileCols);
                bOrigBorders.add(borderCol);

                Charts.BudgetRing ring = new Charts.BudgetRing(this, pct, ringCol, innerCol, borderCol, TRACK, neoRes(R.drawable.ic_plan_wallet, R.drawable.ic_neo_plan_wallet));
                bRings.add(ring);
                if (RELIEF2) {
                    // Circular soft-relief badge. The host draws its raised circle face and shadow,
                    // the ring draws only the progress arc and the icon on top.
                    LinearLayout ringBadge = new LinearLayout(this);
                    ringBadge.setGravity(Gravity.CENTER);
                    ringBadge.setBackground(reliefCircle(0));
                    ringBadge.addView(ring, new LinearLayout.LayoutParams(dp(62), dp(62)));
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(62), dp(62));
                    rLp.gravity = Gravity.CENTER_HORIZONTAL;
                    tile.addView(ringBadge, rLp);
                } else {
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(54), dp(54));
                    rLp.gravity = Gravity.CENTER_HORIZONTAL;
                    tile.addView(ring, rLp);
                }

                TextView nmTv = tv(name, 12, TXT);
                nmTv.setTypeface(medium());
                nmTv.setIncludeFontPadding(false);
                nmTv.setGravity(Gravity.CENTER);
                nmTv.setSingleLine(true);
                nmTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                nmTv.setPadding(dp(2), dp(RELIEF2 ? 10 : 7), dp(2), 0);
                tile.addView(nmTv, new LinearLayout.LayoutParams(-1, -2));

                tile.setOnClickListener(v -> {
                    if (cd instanceof BidirectionalTileSync) {
                        float[] pt = lastTouchPt.get(tile);
                        float tx = pt != null ? pt[0] : -1f;
                        float ty = pt != null ? pt[1] : -1f;
                        ((BidirectionalTileSync) cd).toggleFromTile(tile, tx, ty, baseCol);
                    }
                });

                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, -2, 1f);
                tLp.setMargins(dp(RELIEF2 ? 6 : 4), dp(2), dp(RELIEF2 ? 6 : 4), dp(2));
                rowLayout.addView(tile, tLp);
            }
            if (r > 0) extraBox.addView(rowLayout);
        }

        tilesWrap.addView(firstRow, new LinearLayout.LayoutParams(-1, -2));
        if (items.size() > 3) {
            tilesWrap.addView(extraBox, new LinearLayout.LayoutParams(-1, -2));
        }
        cd.addView(tilesWrap, new LinearLayout.LayoutParams(-1, -2));
        if (cd instanceof BidirectionalTileSync) {
            final BidirectionalTileSync sync = (BidirectionalTileSync) cd;
            sync.configure(light, items.size() <= 3 || homeBudgetsExpanded, bTiles, bExtraTiles, bRings,
                    items.size() > 3 ? extraBox : null,
                    () -> homeBudgetsExpanded = sync.isExpanded());
        }
        return true;
    }
    LinearLayout upcomingCard() {
        Cursor c = db.recList(); if (c.getCount() == 0) { c.close(); return null; }
        LinearLayout cd = card(); cd.addView(tv("Upcoming recurring", 13, DIM)); int n = 0; long today = Db.monthRange(0)[0] * 0 + startOfToday();
        while (c.moveToNext() && n < 3) {
            boolean od = Db.l(c, "next_ts") < today; boolean inc = Db.s(c, "kind").equals("INCOME");
            String title = nz(Db.s(c, "note"), nz(Db.s(c, "cat"), inc ? "Income" : "Expense"));
            cd.addView(row(title, (inc ? "+" : "-") + Db.fmt(Db.l(c, "amount"), db.accCur(Db.l(c, "account_id"))), inc ? GREEN : RED));
            cd.addView(tv(df.format(new Date(Db.l(c, "next_ts"))) + (od ? " · OVERDUE" : ""), 12, od ? RED : DIM)); n++;
        }
        c.close(); return cd;
    }
    long startOfToday() { Calendar c = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }

    // ---------- Budgets ----------
    LinearLayout kpiTile(String labelTxt, String valTxt, int valCol, String subTxt) {
        LinearLayout tile = new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(RELIEF ? 16 : (neo() ? 16 : 14)), dp(RELIEF ? 15 : (neo() ? 14 : 12)), dp(RELIEF ? 16 : (neo() ? 16 : 14)), dp(RELIEF ? 15 : (neo() ? 15 : 12)));
        tile.setBackground(RELIEF2 ? neoRaisedTier25D(22, 2) : glassGrad(18, true));
        if ("liquid".equals(THEME)) glowViews.add(tile);
        if (RELIEF2) { tile.addView(fitTv(labelTxt, 12, DIM), new LinearLayout.LayoutParams(-1, -2)); }
        else tile.addView(tv(labelTxt, 12, DIM));
        AutoFitTextView v = fitTv(valTxt, 18, valCol); v.setTypeface(fontBold()); v.setPadding(0, dp(4), 0, dp(2));
        tile.addView(v);
        if (subTxt != null && !subTxt.isEmpty()) {
            AutoFitTextView subTv = fitTv(subTxt, 11, DIM);
            subTv.setPadding(0, dp(2), 0, 0);
            tile.addView(subTv, new LinearLayout.LayoutParams(-1, -2));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1); lp.setMargins(dp(RELIEF2 ? 6 : (RELIEF ? 0 : 4)), dp(RELIEF2 ? 6 : (RELIEF ? 0 : 4)), dp(RELIEF2 ? 6 : (RELIEF ? 0 : 4)), dp(RELIEF2 ? 6 : (RELIEF ? 0 : 4)));
        tile.setLayoutParams(lp);
        return tile;
    }

    View planDivider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
        lp.setMargins(0, dp(RELIEF2 ? 10 : (RELIEF ? 6 : 12)), 0, dp(RELIEF2 ? 10 : (RELIEF ? 6 : 12)));
        v.setLayoutParams(lp);
        v.setBackgroundColor(tint(STROKE, 0x55));
        return v;
    }

    // Smooth animated wheel roller view for Date, Month, and Year
    class WheelRoller extends View {
        String[] items = new String[0];
        int selected = 0;
        float scrollY = 0f;
        final int itemH = dp(42);
        final OverScroller scroller = new OverScroller(MainActivity.this);
        VelocityTracker vt;
        float lastY, downY;
        boolean dragging;
        final android.graphics.Paint pTxt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.Paint pBand = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.Paint pStroke = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.RectF rf = new android.graphics.RectF();
        final android.graphics.RectF rfInner = new android.graphics.RectF();
        android.graphics.LinearGradient bandShader;
        android.graphics.Typeface tfCenter, tfNormal;
        final float baseTxtPx = dp(15);
        final float bandRad = dpf(14);
        Runnable onChange;

        WheelRoller() {
            super(MainActivity.this);
            tfCenter = fontBold();
            tfNormal = fontSemi();
            pTxt.setTextAlign(android.graphics.Paint.Align.CENTER);
            pTxt.setTypeface(tfNormal);
            if (neo()) pTxt.setFontFeatureSettings("tnum");
            pBand.setColor(tint(CYAN, LIGHT ? 0x18 : 0x26));
            pStroke.setStyle(android.graphics.Paint.Style.STROKE);
            pStroke.setStrokeWidth(Math.max(1f, dp(1)));
            pStroke.setColor(tint(CYAN, 0x55));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float cy = h / 2f;
            rf.set(dp(4), cy - itemH / 2f, w - dp(4), cy + itemH / 2f);
            rfInner.set(rf.left + dpf(1), rf.top + dpf(1), rf.right - dpf(1), rf.bottom - dpf(1));
            if (neo() && w > 0 && h > 0) {
                bandShader = new android.graphics.LinearGradient(rf.left, rf.top, rf.right, rf.bottom,
                        LIGHT ? 0xFFD9E1EC : 0xFF151920, LIGHT ? 0xFFEDF2F8 : 0xFF232833, android.graphics.Shader.TileMode.CLAMP);
            }
        }

        void setItems(String[] newItems, int sel) {
            items = newItems == null ? new String[0] : newItems;
            selected = items.length == 0 ? 0 : Math.max(0, Math.min(sel, items.length - 1));
            scroller.forceFinished(true);
            scrollY = selected * (float) itemH;
            invalidate();
        }

        void animateTo(int idx) {
            if (items.length == 0) return;
            idx = Math.max(0, Math.min(idx, items.length - 1));
            int target = idx * itemH;
            scroller.forceFinished(true);
            scroller.startScroll(0, (int) scrollY, 0, target - (int) scrollY, 240);
            postInvalidateOnAnimation();
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            int w = MeasureSpec.getSize(wSpec);
            setMeasuredDimension(w, itemH * 5);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (items.length == 0) return false;
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            int maxS = Math.max(0, (items.length - 1) * itemH);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    scroller.forceFinished(true);
                    if (vt == null) vt = VelocityTracker.obtain();
                    else vt.clear();
                    vt.addMovement(e);
                    lastY = downY = e.getY();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (vt != null) vt.addMovement(e);
                    float dy = lastY - e.getY();
                    if (Math.abs(e.getY() - downY) > dp(4)) dragging = true;
                    scrollY = Math.max(0f, Math.min(maxS, scrollY + dy));
                    lastY = e.getY();
                    int cur = Math.max(0, Math.min(items.length - 1, Math.round(scrollY / itemH)));
                    if (cur != selected) {
                        selected = cur;
                        if (onChange != null) onChange.run();
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!dragging) {
                        float cy = getHeight() / 2f;
                        int step = (int) Math.floor((e.getY() - (cy - itemH / 2f)) / itemH);
                        animateTo(selected + step);
                    } else if (vt != null) {
                        vt.addMovement(e);
                        vt.computeCurrentVelocity(1000);
                        int vy = (int) -vt.getYVelocity();
                        scroller.fling(0, (int) scrollY, 0, vy, 0, 0, 0, maxS);
                        postInvalidateOnAnimation();
                    }
                    if (vt != null) { vt.recycle(); vt = null; }
                    dragging = false;
                    return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        public void computeScroll() {
            if (items.length == 0) return;
            if (scroller.computeScrollOffset()) {
                scrollY = scroller.getCurrY();
                int cur = Math.max(0, Math.min(items.length - 1, Math.round(scrollY / itemH)));
                if (cur != selected) {
                    selected = cur;
                    if (onChange != null) onChange.run();
                }
                postInvalidateOnAnimation();
            } else if (!dragging) {
                int nearest = Math.max(0, Math.min(items.length - 1, Math.round(scrollY / itemH)));
                float target = nearest * (float) itemH;
                if (Math.abs(scrollY - target) > 1f) {
                    scroller.startScroll(0, (int) scrollY, 0, (int) (target - scrollY), 160);
                    postInvalidateOnAnimation();
                } else {
                    scrollY = target;
                    if (nearest != selected) {
                        selected = nearest;
                        if (onChange != null) onChange.run();
                    }
                }
            }
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            float w = getWidth(), h = getHeight(), cy = h / 2f;
            if (rf.isEmpty() && w > 0 && h > 0) {
                rf.set(dp(4), cy - itemH / 2f, w - dp(4), cy + itemH / 2f);
                rfInner.set(rf.left + dpf(1), rf.top + dpf(1), rf.right - dpf(1), rf.bottom - dpf(1));
            }
            if (neo()) {
                pBand.setShader(bandShader);
                c.drawRoundRect(rf, bandRad, bandRad, pBand);
                pBand.setShader(null);
                pStroke.setStrokeWidth(dpf(1f));
                pStroke.setColor(LIGHT ? 0xAAFFFFFF : 0x333E485B);
                c.drawRoundRect(rfInner, bandRad, bandRad, pStroke);
                pStroke.setColor(tint(CYAN, 0x55));
                c.drawRoundRect(rf, bandRad, bandRad, pStroke);
            } else {
                pBand.setColor(LIGHT ? tint(CYAN, 0x16) : (solidDark() ? (auroraLike() ? 0xFF2A2F4D : 0xFF14141F) : tint(HERO1, 0x26)));
                pStroke.setColor(tint(CYAN, 0x66));
                c.drawRoundRect(rf, bandRad, bandRad, pBand);
                c.drawRoundRect(rf, bandRad, bandRad, pStroke);
            }
            if (items.length == 0) return;
            int centerIdx = Math.max(0, Math.min(items.length - 1, Math.round(scrollY / itemH)));
            int start = Math.max(0, centerIdx - 3), end = Math.min(items.length - 1, centerIdx + 3);
            for (int i = start; i <= end; i++) {
                float itemCy = cy + (i * itemH - scrollY);
                float dist = (itemCy - cy) / (float) itemH;
                float absD = Math.abs(dist);
                if (absD > 2.5f) continue;
                float scale = Math.max(0.72f, 1.08f - 0.16f * absD);
                int alpha = (int) (255 * Math.max(0.16f, 1.0f - 0.40f * absD));
                boolean isCenter = absD < 0.45f;
                pTxt.setColor(isCenter ? TXT : DIM);
                pTxt.setAlpha(alpha);
                pTxt.setTextSize(baseTxtPx * scale);
                pTxt.setTypeface(isCenter ? tfCenter : tfNormal);
                if (neo() && !RELIEF2) {
                    int shA = Math.round((LIGHT ? 0xDE : 0xD8) * (alpha / 255f));
                    pTxt.setShadowLayer(dpf(0.85f), dpf(0.35f), dpf(0.9f), tint(LIGHT ? 0xFFFFFF : 0x05070B, shA));
                }
                android.graphics.Paint.FontMetrics fm = pTxt.getFontMetrics();
                float baseline = itemCy - (fm.ascent + fm.descent) / 2f;
                c.drawText(items[i], w / 2f, baseline, pTxt);
            }
        }
    }

    void openPlanDateRoller(final int selDay, final int selMonth, final int selYear, final int focusCol) {
        final int minYear = 2000, maxYear = 3000;
        final String[] monthsShort = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        final String[] years = new String[maxYear - minYear + 1];
        for (int i = 0; i < years.length; i++) years[i] = String.valueOf(minYear + i);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(10), dp(14), dp(6));

        // Top row: Live preview + Today button
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        final TextView preview = tv("", 15, TXT);
        preview.setTypeface(fontBold());
        top.addView(preview, new LinearLayout.LayoutParams(0, -2, 1));
        TextView todayBtn = tv("Today", 12, CYAN);
        todayBtn.setTypeface(medium());
        todayBtn.setPadding(dp(RELIEF ? 14 : 12), dp(RELIEF ? 10 : 6), dp(RELIEF ? 14 : 12), dp(RELIEF ? 10 : 6));
        todayBtn.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : glassGrad(14, true));
        top.addView(todayBtn);
        root.addView(top);

        // Column headers
        LinearLayout hdr = new LinearLayout(this);
        hdr.setPadding(0, dp(10), 0, dp(4));
        String[] hNames = {"DATE", "MONTH", "YEAR"};
        float[] weights = {0.8f, 1.15f, 1.0f};
        for (int i = 0; i < 3; i++) {
            TextView ht = tv(hNames[i], 11, i == focusCol ? CYAN : DIM);
            ht.setTypeface(medium());
            ht.setGravity(Gravity.CENTER);
            hdr.addView(ht, new LinearLayout.LayoutParams(0, -2, weights[i]));
        }
        root.addView(hdr);

        final WheelRoller wDay = new WheelRoller();
        final WheelRoller wMon = new WheelRoller();
        final WheelRoller wYr = new WheelRoller();

        final Runnable updatePreview = () -> {
            int d = wDay.selected + 1;
            int m = wMon.selected;
            int y = minYear + wYr.selected;
            preview.setText(String.format(Locale.getDefault(), "%02d %s %d", d, monthsShort[m], y));
        };

        final Runnable syncDays = () -> {
            Calendar cc = Calendar.getInstance();
            cc.set(Calendar.YEAR, minYear + wYr.selected);
            cc.set(Calendar.MONTH, wMon.selected);
            cc.set(Calendar.DAY_OF_MONTH, 1);
            int maxD = cc.getActualMaximum(Calendar.DAY_OF_MONTH);
            if (wDay.items.length != maxD) {
                String[] ds = new String[maxD];
                for (int i = 0; i < maxD; i++) ds[i] = String.format(Locale.getDefault(), "%02d", i + 1);
                wDay.setItems(ds, Math.min(wDay.selected, maxD - 1));
            }
            updatePreview.run();
        };

        wMon.setItems(monthsShort, selMonth);
        wYr.setItems(years, Math.max(0, Math.min(years.length - 1, selYear - minYear)));
        Calendar initC = Calendar.getInstance();
        initC.set(Calendar.YEAR, selYear);
        initC.set(Calendar.MONTH, selMonth);
        initC.set(Calendar.DAY_OF_MONTH, 1);
        int initMaxD = initC.getActualMaximum(Calendar.DAY_OF_MONTH);
        String[] initDays = new String[initMaxD];
        for (int i = 0; i < initMaxD; i++) initDays[i] = String.format(Locale.getDefault(), "%02d", i + 1);
        wDay.setItems(initDays, Math.max(0, Math.min(initMaxD - 1, selDay - 1)));

        wDay.onChange = updatePreview;
        wMon.onChange = syncDays;
        wYr.onChange = syncDays;
        updatePreview.run();

        todayBtn.setOnClickListener(v -> {
            Calendar nc = Calendar.getInstance();
            wYr.animateTo(Math.max(0, Math.min(years.length - 1, nc.get(Calendar.YEAR) - minYear)));
            wMon.animateTo(nc.get(Calendar.MONTH));
            int md = nc.getActualMaximum(Calendar.DAY_OF_MONTH);
            String[] ds = new String[md];
            for (int i = 0; i < md; i++) ds[i] = String.format(Locale.getDefault(), "%02d", i + 1);
            wDay.setItems(ds, nc.get(Calendar.DAY_OF_MONTH) - 1);
            updatePreview.run();
        });

        LinearLayout wheels = new LinearLayout(this);
        wheels.setOrientation(LinearLayout.HORIZONTAL);
        wheels.setGravity(Gravity.CENTER_VERTICAL);
        wheels.addView(wDay, new LinearLayout.LayoutParams(0, -2, weights[0]));
        wheels.addView(wMon, new LinearLayout.LayoutParams(0, -2, weights[1]));
        wheels.addView(wYr, new LinearLayout.LayoutParams(0, -2, weights[2]));
        root.addView(wheels);

        new TB().setTitle("Pick date").setView(root)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", (dlg, w) -> {
                    Calendar nc = Calendar.getInstance();
                    int curY = nc.get(Calendar.YEAR), curM = nc.get(Calendar.MONTH);
                    int pickedY = minYear + wYr.selected;
                    int pickedM = wMon.selected;
                    planDay = wDay.selected + 1;
                    budOff = (pickedY - curY) * 12 + (pickedM - curM);
                    render();
                }).show();
    }

    void openPlanModePicker() {
        final String[] names = {"Daily Plan", "Weekly Plan", "Monthly Plan", "Quarterly Plan", "Yearly Plan"};
        final String[] subs = {"Single day balance & cash flow", "7-day week around selected date",
                "Full calendar month overview", "3-month quarter (Q1–Q4)", "Full year Jan 1 – Dec 31"};
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(6));
        final TextView subTv = tv(subs[planMode], 13, CYAN);
        subTv.setGravity(Gravity.CENTER);
        subTv.setPadding(0, dp(2), 0, dp(10));
        box.addView(subTv);
        final WheelRoller wMode = new WheelRoller();
        wMode.setItems(names, planMode);
        wMode.onChange = () -> subTv.setText(subs[wMode.selected]);
        box.addView(wMode, new LinearLayout.LayoutParams(-1, -2));
        new TB().setTitle("Plan period").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", (d, w) -> { planMode = wMode.selected; render(); }).show();
    }

    void planTxListDialog(final String kind, final long from, final long to, String title, final long catId) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8), dp(4), dp(8), dp(4));
        final AlertDialog[] dlgRef = {null};

        Button addBtn = btn("+ Add " + ("INCOME".equals(kind) ? "income" : "expense"), v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            txDialog(kind, -1, false);
        });
        box.addView(addBtn);

        Db.Filt pf = new Db.Filt();
        pf.kind = kind;
        pf.from = from;
        pf.to = to;
        if (catId > 0) pf.cat = catId;
        Cursor c = db.txList(pf, false, 100);
        int count = 0;
        while (c.moveToNext()) {
            count++;
            final long id = Db.l(c, "id");
            String cat = nz(Db.s(c, "cat"), "Uncategorised");
            String note = nz(Db.s(c, "note"), "");
            String cur = Db.s(c, "currency");
            long amt = Db.l(c, "amount");
            long ts = Db.l(c, "ts");
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.VERTICAL);
            r.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            bg.setColor(CARD2);
            bg.setStroke(Math.max(1, dp(1)), STROKE);
            r.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, dp(4), 0, dp(4));
            r.setLayoutParams(lp);
            r.addView(row(cat, ("INCOME".equals(kind) ? "+" : "-") + Db.fmt(amt, cur), "INCOME".equals(kind) ? GREEN : RED));
            String subLine = dtf.format(new Date(ts)) + (note.isEmpty() ? "" : " · " + note) + " · Tap to edit";
            r.addView(tv(subLine, 11, DIM));
            r.setOnClickListener(v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                txDialog(kind, id, false);
            });
            box.addView(r);
        }
        c.close();
        if (count == 0) {
            TextView empty = tv("No " + ("INCOME".equals(kind) ? "income" : "expenses") + " recorded in this period yet.", 13, DIM);
            empty.setPadding(dp(6), dp(10), dp(6), dp(6));
            box.addView(empty);
        }
        dlgRef[0] = new TB().setTitle(title).setView(wrap(box)).setNegativeButton("Close", null).create();
        dlgRef[0].show();
    }

    void openPlanDetails(final boolean isIncome, final long fromTs, final long toTs, final long actualAmt, final long forecastAmt,
                         final String disp, final int activeDay, final int selMonth, final int selYear, final String monthName, final String yearName) {
        final Dialog dlg = new Dialog(this, android.R.style.Theme_Black_NoTitleBar);
        open.add(dlg);
        final int accent = isIncome ? GREEN : RED;
        final String kind = isIncome ? "INCOME" : "EXPENSE";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int[] bgCols = RELIEF ? new int[]{BG, BG} : (LIGHT ? new int[]{0xFFF7F6FC, tint(accent, 0x18)}
                : (solidDark() ? new int[]{tint(accent, 0x16), (auroraLike() ? 0xFF101225 : 0xFF000000)} : new int[]{tint(accent, 0x22), BG}));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, bgCols));
        root.setPadding(dp(16), dp(14), dp(16), dp(16));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView closeBtn = tv("✕", 16, TXT);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackground(RELIEF ? reliefCircle(0) : (neo() ? neoRaised(20, true) : glassGrad(20, true)));
        press(closeBtn);
        closeBtn.setOnClickListener(v -> dlg.dismiss());
        top.addView(closeBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout midWrap = new LinearLayout(this);
        midWrap.setGravity(Gravity.CENTER);
        TextView pillTitle = tv(isIncome ? "Income Details" : "Expense Details", 13, TXT);
        pillTitle.setTypeface(medium());
        pillTitle.setPadding(dp(16), dp(RELIEF ? 11 : 8), dp(16), dp(RELIEF ? 11 : 8));
        pillTitle.setBackground(RELIEF ? neoRaisedTier25D(20, 1) : glassGrad(20, true));
        midWrap.addView(pillTitle);
        top.addView(midWrap, new LinearLayout.LayoutParams(0, -2, 1));

        TextView menuBtn = tv("⋮", 18, TXT);
        menuBtn.setTypeface(Typeface.DEFAULT_BOLD);
        menuBtn.setGravity(Gravity.CENTER);
        menuBtn.setBackground(RELIEF ? reliefCircle(0) : glassGrad(20, true));
        menuBtn.setOnClickListener(v -> pick(isIncome ? "Income options" : "Expense options",
                new String[]{isIncome ? "+ Add income" : "+ Add expense", "Recurring items"}, idx -> {
                    dlg.dismiss();
                    if (idx == 0) txDialog(kind, -1, false);
                    else { sub = "rec"; render(); }
                }));
        top.addView(menuBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));
        root.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout bodyCol = new LinearLayout(this);
        bodyCol.setOrientation(LinearLayout.VERTICAL);
        bodyCol.setGravity(Gravity.CENTER_HORIZONTAL);
        bodyCol.setPadding(0, dp(RELIEF ? 8 : 16), 0, dp(RELIEF ? 16 : 24));

        FrameLayout ring = new FrameLayout(this);
        GradientDrawable rBg = new GradientDrawable();
        rBg.setShape(GradientDrawable.OVAL);
        rBg.setColor(LIGHT ? 0xFFFFFFFF : 0x33000000);
        rBg.setStroke(dp(4), accent);
        ring.setBackground(rBg);
        ImageView iv = new ImageView(this);
        iv.setImageResource(neo() ? (isIncome ? R.drawable.ic_neo_plan_income : R.drawable.ic_neo_plan_expense) : (isIncome ? R.drawable.ic_plan_income : R.drawable.ic_plan_expense));
        ring.addView(iv, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER));
        bodyCol.addView(ring, new LinearLayout.LayoutParams(dp(84), dp(84)));

        TextView bigTitle = tv(isIncome ? "Income" : "Fixed expenses", 24, TXT);
        bigTitle.setTypeface(fontBold());
        bigTitle.setPadding(0, dp(RELIEF ? 6 : 12), 0, dp(RELIEF ? 6 : 10));
        bodyCol.addView(bigTitle);

        LinearLayout pills = new LinearLayout(this);
        pills.setGravity(Gravity.CENTER);
        TextView pM = tv(monthName, 13, TXT); pM.setTypeface(medium()); pM.setPadding(dp(16), dp(RELIEF ? 11 : 8), dp(16), dp(RELIEF ? 11 : 8)); pM.setBackground(RELIEF ? neoRaisedTier(18, 1) : glassGrad(18, true));
        pM.setOnClickListener(v -> { dlg.dismiss(); openPlanDateRoller(activeDay, selMonth, selYear, 1); });
        TextView pY = tv(yearName, 13, TXT); pY.setTypeface(medium()); pY.setPadding(dp(16), dp(RELIEF ? 11 : 8), dp(16), dp(RELIEF ? 11 : 8)); pY.setBackground(RELIEF ? neoRaisedTier(18, 1) : glassGrad(18, true));
        LinearLayout.LayoutParams pyLp = new LinearLayout.LayoutParams(-2, -2); pyLp.setMargins(dp(8), 0, 0, 0); pY.setLayoutParams(pyLp);
        pY.setOnClickListener(v -> { dlg.dismiss(); openPlanDateRoller(activeDay, selMonth, selYear, 2); });
        pills.addView(pM); pills.addView(pY);
        bodyCol.addView(pills);

        bodyCol.addView(planDivider());

        LinearLayout afCard = new LinearLayout(this);
        afCard.setOrientation(LinearLayout.VERTICAL);
        afCard.setPadding(dp(14), dp(10), dp(14), dp(10));
        afCard.setBackground(RELIEF2 ? neoRaisedTier25D(20, 2) : glassGrad(18, true));
        afCard.addView(row("Actuals:", Db.fmt(actualAmt, disp), accent));
        afCard.addView(row("Forecast:", Db.fmt(forecastAmt, disp), accent));
        LinearLayout.LayoutParams afLp = new LinearLayout.LayoutParams(-1, -2);
        afLp.setMargins(0, dp(2), 0, dp(RELIEF ? 8 : 14));
        bodyCol.addView(afCard, afLp);

        ArrayList<Object[]> cats = db.catBreakdown(kind, fromTs, toTs, disp);
        if (cats.isEmpty()) {
            TextView emp = tv("No " + (isIncome ? "income" : "expenses") + " recorded in this period yet.", 13, DIM);
            emp.setPadding(0, dp(10), 0, dp(14));
            bodyCol.addView(emp);
        } else {
            for (Object[] cRow : cats) {
                final long cid = (Long) cRow[0];
                final String cname = (String) cRow[1];
                final long csum = (Long) cRow[2];
                LinearLayout item = new LinearLayout(this);
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setPadding(dp(14), dp(12), dp(14), dp(12));
                item.setBackground(RELIEF2 ? neoRaisedTier25D(20, 2) : glassGrad(18, true));
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
                ilp.setMargins(0, dp(4), 0, dp(4));
                item.setLayoutParams(ilp);

                TextView ic = tv(isIncome ? "▼" : "▲", 14, accent);
                ic.setGravity(Gravity.CENTER);
                GradientDrawable icBg = new GradientDrawable();
                icBg.setShape(GradientDrawable.OVAL);
                icBg.setColor(tint(accent, 0x28));
                ic.setBackground(icBg);
                item.addView(ic, new LinearLayout.LayoutParams(dp(34), dp(34)));

                TextView nm = tv(cname, 15, TXT);
                nm.setTypeface(medium());
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, -2, 1);
                nlp.setMargins(dp(12), 0, dp(8), 0);
                item.addView(nm, nlp);

                AutoFitTextView amtBox = fitTv(Db.fmt(csum, disp), 14, TXT);
                amtBox.setTypeface(medium());
                amtBox.setGravity(Gravity.END);
                amtBox.setPadding(dp(12), dp(7), dp(12), dp(7));
                amtBox.setMaxWidth(dp(145));
                GradientDrawable abg = new GradientDrawable();
                abg.setCornerRadius(dp(12));
                abg.setColor(CARD2);
                abg.setStroke(Math.max(1, dp(1)), STROKE);
                amtBox.setBackground(abg);
                item.addView(amtBox);

                item.setOnClickListener(v -> {
                    dlg.dismiss();
                    planTxListDialog(kind, fromTs, toTs, cname + " (" + monthName + ")", cid);
                });
                bodyCol.addView(item);
            }
        }

        Button addBtn = btn(isIncome ? "+ Add income" : "+ Add expense", v -> {
            dlg.dismiss();
            txDialog(kind, -1, false);
        });
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(-1, -2);
        abLp.setMargins(0, dp(RELIEF ? 8 : 12), 0, 0);
        bodyCol.addView(addBtn, abLp);

        sv.addView(bodyCol);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        dlg.setContentView(root);
        dlg.show();
    }

    LinearLayout monthlyPlanCard(final boolean isIncome, final long plannedAmt, final long actualAmt, final String disp,
                                 final long rangeFrom, final long rangeTo, final int activeDay, final int selMonth, final int selYear,
                                 final String monthName, final String yearName) {
        boolean light = LIGHT;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        int accent = isIncome ? GREEN : RED;
        int[] cols;
        if (light) {
            cols = new int[]{0xFFFFFFFF, tint(accent, 0x1A)};
        } else if (solidDark()) {
            cols = new int[]{tint(accent, 0x16), "aurora".equals(THEME) ? 0xFF171A30 : 0xFF07070C};
        } else {
            cols = new int[]{tint(accent, 0x26), 0xA8100D24};
        }
        int borderCol = tint(accent, light ? 0x66 : 0x55);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1)), borderCol);
        card.setBackground(bg);
        if (neo()) card.setBackground(RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised(22, false));
        if (RELIEF2) roundOutline(card, dpf(22f));
        if ("liquid".equals(THEME)) glowViews.add(card);
        if (!RELIEF) shadow(card, 6, tint(accent, 0x33));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(6), 0, dp(8));
        card.setLayoutParams(lp);

        int mainTxt = TXT;
        int subTxt = DIM;
        final String kind = isIncome ? "INCOME" : "EXPENSE";

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        AutoFitTextView bigAmt = fitTv(Db.fmt(plannedAmt, disp), 26, mainTxt);
        bigAmt.setTypeface(fontBold());
        bigAmt.setLetterSpacing(-0.02f);
        left.addView(bigAmt);
        TextView subAmt = tv(Db.fmt(actualAmt, disp) + (isIncome ? " earned" : " spent"), 13, subTxt);
        subAmt.setPadding(0, dp(2), 0, dp(RELIEF ? 6 : 12));
        left.addView(subAmt);
        TextView lbl = tv(isIncome ? "Income" : "Fixed expenses", 16, mainTxt);
        lbl.setTypeface(medium());
        left.addView(lbl);

        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(-2, -2);
        arLp.setMargins(0, dp(10), 0, 0);
        actRow.setLayoutParams(arLp);

        TextView addPill = tv("+ Add", 12, light ? mainTxt : 0xFFFFFFFF);
        addPill.setTypeface(medium());
        addPill.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable apBg = new GradientDrawable();
        apBg.setCornerRadius(dp(14));
        apBg.setColor(light ? 0xE6FFFFFF : 0x66000000);
        apBg.setStroke(Math.max(1, dp(1)), light ? borderCol : 0x44FFFFFF);
        addPill.setBackground(apBg);
        addPill.setOnClickListener(v -> txDialog(kind, -1, false));

        TextView editPill = tv("Edit", 12, light ? mainTxt : 0xFFFFFFFF);
        editPill.setTypeface(medium());
        editPill.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable epBg = new GradientDrawable();
        epBg.setCornerRadius(dp(14));
        epBg.setColor(light ? 0xE6FFFFFF : 0x66000000);
        epBg.setStroke(Math.max(1, dp(1)), light ? borderCol : 0x44FFFFFF);
        editPill.setBackground(epBg);
        LinearLayout.LayoutParams epLp = new LinearLayout.LayoutParams(-2, -2);
        epLp.setMargins(dp(8), 0, 0, 0);
        editPill.setLayoutParams(epLp);
        editPill.setOnClickListener(v -> planTxListDialog(kind, rangeFrom, rangeTo, isIncome ? "Income in period" : "Expenses in period", -1));

        actRow.addView(addPill);
        actRow.addView(editPill);
        left.addView(actRow);
        card.addView(left, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout ring = new FrameLayout(this);
        GradientDrawable rBg = new GradientDrawable();
        rBg.setShape(GradientDrawable.OVAL);
        rBg.setColor(light ? 0xFFFFFFFF : 0x33000000);
        rBg.setStroke(dp(3), isIncome ? 0xFF10B981 : 0xFFF43F5E);
        ring.setBackground(rBg);
        ImageView iv = new ImageView(this);
        iv.setImageResource(neo() ? (isIncome ? R.drawable.ic_neo_plan_income : R.drawable.ic_neo_plan_expense) : (isIncome ? R.drawable.ic_plan_income : R.drawable.ic_plan_expense));
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER);
        ring.addView(iv, ivLp);
        right.addView(ring, new LinearLayout.LayoutParams(dp(64), dp(64)));

        TextView recBtn = tv("Recurring", 12, light ? mainTxt : 0xFFFFFFFF);
        recBtn.setTypeface(medium());
        recBtn.setGravity(Gravity.CENTER);
        recBtn.setPadding(dp(16), dp(7), dp(16), dp(7));
        GradientDrawable recBg = new GradientDrawable();
        recBg.setCornerRadius(dp(16));
        recBg.setColor(light ? 0xE6FFFFFF : 0xAA0B0E17);
        recBg.setStroke(Math.max(1, dp(1)), light ? borderCol : 0x33FFFFFF);
        recBtn.setBackground(recBg);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2);
        rlp.setMargins(0, dp(10), 0, 0);
        recBtn.setLayoutParams(rlp);
        recBtn.setOnClickListener(v -> { sub = "rec"; render(); });
        right.addView(recBtn);

        card.addView(right);
        card.setOnClickListener(v -> openPlanDetails(isIncome, rangeFrom, rangeTo, actualAmt, plannedAmt, disp,
                activeDay, selMonth, selYear, monthName, yearName));
        return card;
    }

    int blendOpaque(int base, int accent, float ratio, int alphaByte) {
        int r = (int) (((base >> 16) & 0xFF) * (1f - ratio) + ((accent >> 16) & 0xFF) * ratio);
        int g = (int) (((base >> 8) & 0xFF) * (1f - ratio) + ((accent >> 8) & 0xFF) * ratio);
        int b = (int) ((base & 0xFF) * (1f - ratio) + (accent & 0xFF) * ratio);
        return (alphaByte << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    void topUpBudgetDialog(final long cat, final long curAmt, final String cur, final String name, final int savedCol) {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        TextView info = tv("Current budget: " + Db.fmt(curAmt, cur), 13, DIM);
        info.setPadding(0, dp(2), 0, dp(8));
        f.addView(info);
        final EditText ea = heroAmount("0.00", 0);
        f.addView(label("Top up amount"));
        f.addView(ea);

        final AlertDialog dlg = new TB().setTitle("Top up · " + name)
                .setView(wrap(f))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Top up", null)
                .create();
        dlg.setOnShowListener(x -> {
            styleTBDialog(dlg);
            if (dlg.getWindow() != null) {
                int base = LIGHT ? 0xFFF7F6FC : (solidDark() ? (auroraLike() ? 0xFF171A30 : 0xFF07070C) : 0xFF0E0B1E);
                int aByte = LIGHT ? 0xFA : 0xF6;
                GradientDrawable tbg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{blendOpaque(base, GREEN, LIGHT ? 0.12f : 0.16f, aByte),
                                blendOpaque(base, GREEN, 0.04f, aByte)});
                tbg.setCornerRadius(dp(24));
                tbg.setStroke(Math.max(1, dp(1)), tint(GREEN, 0x66));
                dlg.getWindow().setBackgroundDrawable(tbg);
            }
            int[] ids = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE};
            int[] cols = {GREEN, DIM};
            for (int i = 0; i < ids.length; i++) {
                Button bt = dlg.getButton(ids[i]);
                if (bt != null) { bt.setAllCaps(false); bt.setTextSize(15); bt.setTypeface(medium()); bt.setTextColor(cols[i]); }
            }
            Button ok = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            if (ok != null) {
                ok.setOnClickListener(v -> {
                    long add = Db.parse(ea.getText().toString());
                    if (add <= 0) {
                        ea.setError("Enter a valid amount");
                        ea.requestFocus();
                        return;
                    }
                    db.saveBudget(cat, curAmt + add, cur, savedCol);
                    db.addBudgetTx(cat, add, cur, "Top up");
                    dlg.dismiss();
                    render();
                });
            }
        });
        dlg.show();
    }

    LinearLayout walletCard(final long id, final long cat, final long amt, final String cur, final String name, final long sp, final int savedCol,
                            final LinearLayout walletBox) {
        boolean light = LIGHT;
        boolean over = sp > amt;
        int accent = over ? RED : (savedCol != 0 ? savedCol : GOLD);
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(RELIEF ? 20 : 18), dp(RELIEF ? 18 : 16), dp(RELIEF ? 20 : 18), dp(RELIEF ? 18 : 16));
        int[] cols = light ? new int[]{0xFFFFFFFF, blendOpaque(0xFFFFFFFF, accent, 0.12f, 0xFF)}
                : (solidDark()
                    ? new int[]{blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), accent, 0.16f, 0xFA), (auroraLike() ? 0xFA171A30 : 0xFA07070C)}
                    : new int[]{blendOpaque(0xFF14112B, accent, 0.20f, 0xF5), blendOpaque(0xFF100D24, accent, 0.06f, 0xF5)});
        int borderCol = tint(accent, light ? 0x66 : 0x55);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1)), borderCol);
        card.setBackground(neo() ? (RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised(22, false)) : bg);
        if (RELIEF2) roundOutline(card, dpf(22f));
        if ("liquid".equals(THEME)) glowViews.add(card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 0 : 6)), 0, dp(RELIEF2 ? 4 : (RELIEF ? 0 : 8)));
        card.setLayoutParams(lp);
        card.setTag(id);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        long rem = amt - sp;
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(0, 0, dp(12), 0);
        AutoFitTextView bigRem = fitTv(Db.fmt(rem, cur), 25, over ? RED : TXT);
        bigRem.setTypeface(fontBold());
        left.addView(bigRem);
        TextView subTv = tv((over ? "exceeded · " : "remaining · ") + Db.fmt(amt, cur) + " budgeted", 12, over ? RED : DIM);
        subTv.setPadding(0, dp(2), 0, dp(8));
        left.addView(subTv);

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView wName = tv(name, 16, TXT);
        wName.setTypeface(medium());
        nameRow.addView(wName);
        if (db.modCount("BUDGET", cat) > 0) {
            TextView mp = modPillView("BUDGET", cat, name);
            LinearLayout.LayoutParams mplp = new LinearLayout.LayoutParams(-2, -2);
            mplp.setMargins(dp(8), 0, 0, 0);
            nameRow.addView(mp, mplp);
        }
        left.addView(nameRow);
        topRow.addView(left, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER);

        int baseCol = savedCol != 0 ? savedCol : GOLD;
        int pct = amt > 0 ? (int) (sp * 100 / amt) : 0;
        int innerCol = light ? blendOpaque(0xFFFFFFFF, baseCol, 0.14f, 0xFF)
                : (solidDark() ? blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), baseCol, 0.22f, 0xFF)
                : blendOpaque(0xFF14112B, baseCol, 0.24f, 0xFF));
        Charts.BudgetRing ring = new Charts.BudgetRing(this, pct, accent, innerCol, borderCol, TRACK, neoRes(R.drawable.ic_plan_wallet, R.drawable.ic_neo_plan_wallet));
        if (RELIEF2) {
            LinearLayout ringBadge = new LinearLayout(this);
            ringBadge.setGravity(Gravity.CENTER);
            ringBadge.setBackground(reliefCircle(0));
            ringBadge.addView(ring, new LinearLayout.LayoutParams(dp(72), dp(72)));
            right.addView(ringBadge, new LinearLayout.LayoutParams(dp(72), dp(72)));
        } else {
            right.addView(ring, new LinearLayout.LayoutParams(dp(72), dp(72)));
        }
        topRow.addView(right);
        card.addView(topRow);

        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        actRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(-1, -2);
        arLp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 8 : 12)), 0, 0);
        actRow.setLayoutParams(arLp);

        int greenTxt = light ? GREEN : blendOpaque(0xFFFFFFFF, GREEN, 0.35f, 0xFF);
        int redTxt = light ? RED : blendOpaque(0xFFFFFFFF, RED, 0.35f, 0xFF);

        TextView topUp = tv("+ Top up", 12, greenTxt);
        topUp.setSingleLine(true);
        topUp.setTypeface(medium()); topUp.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable tpBg = new GradientDrawable(); tpBg.setCornerRadius(dp(14));
        tpBg.setColor(tint(GREEN, light ? 0x1A : 0x26)); tpBg.setStroke(Math.max(1, dp(1)), tint(GREEN, light ? 0x55 : 0x66));
        topUp.setBackground(neo() ? neoRipple(14, GREEN, (RELIEF ? reliefPressDrawable(14, 1, true) : neoRaised(14, true))) : tpBg);
        if (neo()) topUp.setPadding(dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8), dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8));
        press(topUp);
        topUp.setOnClickListener(v -> topUpBudgetDialog(cat, amt, cur, name, savedCol));

        TextView spendBtn = tv("− Spend", 12, redTxt);
        spendBtn.setSingleLine(true);
        spendBtn.setTypeface(medium()); spendBtn.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable spBg = new GradientDrawable(); spBg.setCornerRadius(dp(14));
        spBg.setColor(tint(RED, light ? 0x1A : 0x26)); spBg.setStroke(Math.max(1, dp(1)), tint(RED, light ? 0x55 : 0x66));
        spendBtn.setBackground(neo() ? neoRipple(14, RED, (RELIEF ? reliefPressDrawable(14, 1, true) : neoRaised(14, true))) : spBg);
        if (neo()) spendBtn.setPadding(dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8), dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8));
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(-2, -2); spLp.setMargins(dp(7), 0, 0, 0);
        spendBtn.setLayoutParams(spLp);
        press(spendBtn);
        spendBtn.setOnClickListener(v -> txDialog("EXPENSE", -1, false, RED, "Spend · " + name, cat));

        LinearLayout editBtn = new LinearLayout(this);
        editBtn.setOrientation(LinearLayout.HORIZONTAL);
        editBtn.setGravity(Gravity.CENTER_VERTICAL);
        editBtn.setPadding(dp(RELIEF ? 15 : (neo() ? 12 : 10)), dp(RELIEF ? 11 : (neo() ? 8 : 6)), dp(RELIEF ? 16 : (neo() ? 13 : 11)), dp(RELIEF ? 11 : (neo() ? 8 : 6)));
        GradientDrawable edBg = new GradientDrawable(); edBg.setCornerRadius(dp(14));
        edBg.setColor(light ? 0xE6FFFFFF : 0x66000000); edBg.setStroke(Math.max(1, dp(1)), borderCol);
        editBtn.setBackground(neo() ? neoRipple(14, GOLD, (RELIEF ? reliefPressDrawable(14, 1, true) : neoRaised(14, true))) : edBg);
        press(editBtn);
        ImageView edIc = new ImageView(this);
        if (neo()) edIc.setImageDrawable(neoShadowDrawable(R.drawable.ic_neo_edit, light ? TXT : 0xFFFFFFFF));
        else { edIc.setImageResource(R.drawable.ic_edit); edIc.setColorFilter(light ? TXT : 0xFFFFFFFF); }
        LinearLayout.LayoutParams eicLp = new LinearLayout.LayoutParams(dp(13), dp(13));
        eicLp.setMargins(0, 0, dp(4), 0);
        editBtn.addView(edIc, eicLp);
        TextView edTx = tv("Edit", 12, light ? TXT : 0xFFFFFFFF);
        edTx.setSingleLine(true);
        edTx.setTypeface(medium());
        editBtn.addView(edTx);
        LinearLayout.LayoutParams edLp = new LinearLayout.LayoutParams(-2, -2); edLp.setMargins(dp(7), 0, 0, 0);
        editBtn.setLayoutParams(edLp);
        editBtn.setOnClickListener(v -> budDialog(id, cat, amt, cur, savedCol, name));

        actRow.addView(topUp); actRow.addView(spendBtn); actRow.addView(editBtn);
        card.addView(actRow);

        // Continuous long-press drag-and-drop with smooth edge auto-scrolling across the full ScrollView
        final boolean[] dragging = {false};
        final float[] lastRawY = {0f};
        final int[] startIdx = {-1};
        final int[] targetIdx = {-1};
        final float[] slotH = {0f};
        final boolean[] autoScrolling = {false};
        final Runnable persistOrder = () -> {
            int cnt = walletBox.getChildCount();
            long[] ids = new long[cnt];
            for (int k = 0; k < cnt; k++) {
                Object tg = walletBox.getChildAt(k).getTag();
                ids[k] = tg instanceof Long ? (Long) tg : 0L;
            }
            db.saveBudgetOrder(ids);
        };
        final Runnable updateTargetSlot = () -> {
            int cnt = walletBox.getChildCount();
            int sIdx = startIdx[0];
            if (sIdx < 0 || slotH[0] <= 0) return;
            float myCenter = card.getTop() + card.getHeight() / 2f + card.getTranslationY();
            int newTarget = 0;
            for (int k = 0; k < cnt; k++) {
                if (k == sIdx) continue;
                View ch = walletBox.getChildAt(k);
                float chMid = ch.getTop() + ch.getHeight() / 2f;
                if (myCenter > chMid) newTarget++;
            }
            if (newTarget != targetIdx[0]) {
                targetIdx[0] = newTarget;
                for (int k = 0; k < cnt; k++) {
                    if (k == sIdx) continue;
                    View ch = walletBox.getChildAt(k);
                    float shift = 0f;
                    if (sIdx < newTarget && k > sIdx && k <= newTarget) shift = -slotH[0];
                    else if (sIdx > newTarget && k >= newTarget && k < sIdx) shift = slotH[0];
                    ch.animate().translationY(shift).setDuration(180).start();
                }
            }
        };
        final Runnable[] autoScrollTick = {null};
        autoScrollTick[0] = () -> {
            if (!dragging[0] || scroll == null) { autoScrolling[0] = false; return; }
            int[] sl = new int[2];
            scroll.getLocationOnScreen(sl);
            int sTop = sl[1];
            int sBot = sTop + scroll.getHeight();
            float edge = dp(96);
            float y = lastRawY[0];
            int step = 0;
            if (y < sTop + edge) {
                float frac = Math.min(1f, Math.max(0f, (sTop + edge - y) / edge));
                step = -Math.max(dp(4), Math.round(dp(18) * frac));
            } else if (y > sBot - edge) {
                float frac = Math.min(1f, Math.max(0f, (y - (sBot - edge)) / edge));
                step = Math.max(dp(4), Math.round(dp(18) * frac));
            }
            if (step != 0 && ((step < 0 && scroll.canScrollVertically(-1)) || (step > 0 && scroll.canScrollVertically(1)))) {
                int prevY = scroll.getScrollY();
                scroll.scrollBy(0, step);
                int actualDelta = scroll.getScrollY() - prevY;
                if (actualDelta != 0) {
                    float minTy = -card.getTop() + walletBox.getPaddingTop();
                    float maxTy = Math.max(minTy, walletBox.getHeight() - walletBox.getPaddingBottom() - card.getBottom());
                    float nextTy = Math.max(minTy, Math.min(maxTy, card.getTranslationY() + actualDelta));
                    card.setTranslationY(nextTy);
                    updateTargetSlot.run();
                }
                card.postOnAnimation(autoScrollTick[0]);
            } else {
                autoScrolling[0] = false;
            }
        };
        card.setLongClickable(true);
        card.setOnLongClickListener(v -> {
            dragging[0] = true;
            startIdx[0] = walletBox.indexOfChild(card);
            targetIdx[0] = startIdx[0];
            LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) card.getLayoutParams();
            slotH[0] = card.getHeight() + clp.topMargin + clp.bottomMargin;
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            if (scroll != null) scroll.requestDisallowInterceptTouchEvent(true);
            walletBox.setClipChildren(false);
            walletBox.setClipToPadding(false);
            if (walletBox.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) walletBox.getParent()).setClipChildren(false);
            card.animate().scaleX(1.03f).scaleY(1.03f).alpha(1f).setDuration(140).start();
            card.setElevation(dp(12));
            card.setTranslationZ(dp(12));
            return true;
        });
        card.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastRawY[0] = ev.getRawY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!dragging[0]) { lastRawY[0] = ev.getRawY(); return false; }
                    float dy = ev.getRawY() - lastRawY[0];
                    lastRawY[0] = ev.getRawY();
                    float minTy = -card.getTop() + walletBox.getPaddingTop();
                    float maxTy = Math.max(minTy, walletBox.getHeight() - walletBox.getPaddingBottom() - card.getBottom());
                    float nextTy = Math.max(minTy, Math.min(maxTy, card.getTranslationY() + dy));
                    card.setTranslationY(nextTy);
                    updateTargetSlot.run();
                    if (!autoScrolling[0] && scroll != null) {
                        int[] sl = new int[2];
                        scroll.getLocationOnScreen(sl);
                        float edge = dp(96);
                        if (lastRawY[0] < sl[1] + edge || lastRawY[0] > sl[1] + scroll.getHeight() - edge) {
                            autoScrolling[0] = true;
                            card.postOnAnimation(autoScrollTick[0]);
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (dragging[0]) {
                        dragging[0] = false;
                        autoScrolling[0] = false;
                        card.removeCallbacks(autoScrollTick[0]);
                        if (scroll != null) scroll.requestDisallowInterceptTouchEvent(false);
                        int sIdxDrop = startIdx[0];
                        int tIdxDrop = targetIdx[0];
                        int totalC = walletBox.getChildCount();
                        for (int k = 0; k < totalC; k++) {
                            View ch = walletBox.getChildAt(k);
                            ch.animate().cancel();
                            ch.setTranslationY(0f);
                        }
                        if (sIdxDrop >= 0 && tIdxDrop >= 0 && tIdxDrop < totalC && sIdxDrop != tIdxDrop) {
                            walletBox.removeViewAt(sIdxDrop);
                            walletBox.addView(card, tIdxDrop);
                            persistOrder.run();
                        }
                        card.animate().translationY(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(160)
                                .withEndAction(() -> { card.setElevation(0f); card.setTranslationZ(0f); }).start();
                        return true;
                    }
                    break;
            }
            return false;
        });

        return card;
    }

    void budPage() {
        if (budSubTab == 0 && "budhist".equals(sub)) { budgetHistoryPage(); return; }
        if (budSubTab == 1 && "goalhist".equals(sub)) { goalHistoryPage(); return; }
        if (budSubTab == 1 && "goald".equals(sub)) { goalDetail(); return; }
        h(budSubTab == 1 ? "Savings" : "Budgets");
        final int[] bTabSel = {budSubTab};
        LinearLayout topSwitchRow = new LinearLayout(this);
        topSwitchRow.setOrientation(LinearLayout.HORIZONTAL);
        topSwitchRow.setGravity(Gravity.CENTER_VERTICAL);
        if (NEO3) {
            TextView addCircle = new TextView(this);
            addCircle.setText("+");
            addCircle.setTextSize(22);
            addCircle.setTextColor(LIGHT ? 0xFF2E46BD : 0xFFB5C2FF);
            addCircle.setTypeface(AppFont.display(this, AppFont.BOLD));
            addCircle.setGravity(Gravity.CENTER);
            addCircle.setIncludeFontPadding(false);
            addCircle.setContentDescription(budSubTab == 1 ? "Add goal" : "Add budget");
            addCircle.setBackground(neoRipple(18, GOLD, neoRaisedTier(18, 1)));
            press(addCircle);
            addCircle.setOnClickListener(x -> {
                if (budSubTab == 1) goalDialog(-1);
                else budDialog(-1, 0, 0, db.get("disp", "INR"));
            });
            LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(dp(36), dp(36));
            aLp.setMargins(0, 0, dp(8), 0);
            topSwitchRow.addView(addCircle, aLp);
        }
        View pSel = pillSelector(new String[]{"Budgets", "Savings"}, bTabSel, 2, () -> { budSubTab = bTabSel[0]; render(); });
        topSwitchRow.addView(pSel, new LinearLayout.LayoutParams(0, -2, 1f));
        ImageButton histIcBtn = iconBtn(NEO3 ? R.drawable.ic_history : neoRes(R.drawable.ic_history, R.drawable.ic_neo_history), x -> { sub = (budSubTab == 1 ? "goalhist" : "budhist"); render(); });
        if (NEO3) histIcBtn.setColorFilter(TXT);
        histIcBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        histIcBtn.setPadding(dp(NEO3 ? 7 : 8), dp(NEO3 ? 7 : 8), dp(NEO3 ? 7 : 8), dp(NEO3 ? 7 : 8));
        histIcBtn.setBackground(NEO3 ? neoRipple(18, GOLD, neoRaisedTier(18, 1)) : (RELIEF ? neoRipple(20, GOLD, reliefCirclePress(0)) : glassGrad(16, true)));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(NEO3 ? 36 : (RELIEF ? 40 : 34)), dp(NEO3 ? 36 : (RELIEF ? 40 : 34)));
        hLp.setMargins(dp(8), 0, 0, 0);
        topSwitchRow.addView(histIcBtn, hLp);
        body.addView(topSwitchRow);
        if (budSubTab == 1) { renderSavingsGoalsBody(); return; }
        db.checkAndCompleteBudgets();
        final String disp = db.get("disp", "INR");
        long[] m = Db.monthRange(budOff);
        Calendar selCal = Calendar.getInstance();
        if (planDay <= 0) planDay = selCal.get(Calendar.DAY_OF_MONTH);
        selCal.setTimeInMillis(m[0]);
        int maxDInMonth = selCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        final int activeDay = Math.max(1, Math.min(planDay, maxDInMonth));
        selCal.set(Calendar.DAY_OF_MONTH, activeDay);
        final int selMonth = selCal.get(Calendar.MONTH), selYear = selCal.get(Calendar.YEAR);

        String dayLabel = String.format(Locale.getDefault(), "%02d", activeDay);
        final String monthName = new SimpleDateFormat("MMMM", Locale.getDefault()).format(selCal.getTime());
        final String yearName = String.format(Locale.getDefault(), "%d", selYear);

        String[] planTitles = {"Daily Plan", "Weekly Plan", "Monthly Plan", "Quarterly Plan", "Yearly Plan"};
        Calendar rStart = (Calendar) selCal.clone();
        rStart.set(Calendar.HOUR_OF_DAY, 0); rStart.set(Calendar.MINUTE, 0); rStart.set(Calendar.SECOND, 0); rStart.set(Calendar.MILLISECOND, 0);
        Calendar rEnd = (Calendar) rStart.clone();
        if (planMode == 0) {
            rEnd.add(Calendar.DAY_OF_MONTH, 1);
        } else if (planMode == 1) {
            int dow = rStart.get(Calendar.DAY_OF_WEEK);
            int diff = (dow - Calendar.MONDAY + 7) % 7;
            rStart.add(Calendar.DAY_OF_MONTH, -diff);
            rEnd = (Calendar) rStart.clone();
            rEnd.add(Calendar.DAY_OF_MONTH, 7);
        } else if (planMode == 3) {
            int qStartM = (selMonth / 3) * 3;
            rStart.set(Calendar.MONTH, qStartM);
            rStart.set(Calendar.DAY_OF_MONTH, 1);
            rEnd = (Calendar) rStart.clone();
            rEnd.add(Calendar.MONTH, 3);
        } else if (planMode == 4) {
            rStart.set(Calendar.MONTH, Calendar.JANUARY);
            rStart.set(Calendar.DAY_OF_MONTH, 1);
            rEnd = (Calendar) rStart.clone();
            rEnd.add(Calendar.YEAR, 1);
        } else {
            rStart.set(Calendar.DAY_OF_MONTH, 1);
            rEnd = (Calendar) rStart.clone();
            rEnd.add(Calendar.MONTH, 1);
        }
        final long planFrom = rStart.getTimeInMillis();
        final long planTo = rEnd.getTimeInMillis();
        SimpleDateFormat mdFmt = new SimpleDateFormat("MMM d", Locale.getDefault());
        String startBalLbl = "Balance: " + mdFmt.format(new Date(planFrom));
        String endBalLbl = planMode == 0 ? "End of " + mdFmt.format(new Date(planFrom)) : "Balance: " + mdFmt.format(new Date(planTo - 1));

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setGravity(Gravity.CENTER);
        titleWrap.setPadding(0, dp(RELIEF ? 6 : 12), 0, dp(RELIEF ? 6 : 12));
        TextView planTitle = tv(NEO3 ? planTitles[planMode] : (planTitles[planMode] + " ▾"), NEO3 ? 16 : 20, TXT);
        planTitle.setTypeface(NEO3 ? AppFont.display(this, AppFont.BOLD) : fontBold());
        if (NEO3) {
            planTitle.setLetterSpacing(-0.01f);
            android.graphics.drawable.Drawable pChev = getResources().getDrawable(R.drawable.ic_expand).mutate();
            pChev.setTint(DIM);
            pChev.setBounds(0, 0, dp(18), dp(18));
            planTitle.setCompoundDrawables(null, null, pChev, null);
            planTitle.setCompoundDrawablePadding(dp(6));
        }
        planTitle.setPadding(dp(NEO3 ? 20 : (RELIEF ? 22 : 18)), dp(NEO3 ? 10 : (RELIEF ? 12 : 8)), dp(NEO3 ? 16 : (RELIEF ? 22 : 18)), dp(NEO3 ? 10 : (RELIEF ? 12 : 8)));
        planTitle.setBackground(RELIEF ? neoRaisedTier25D(20, 1) : glassGrad(20, true));
        if ("liquid".equals(THEME)) glowViews.add(planTitle);
        planTitle.setOnClickListener(v -> openPlanModePicker());
        titleWrap.addView(planTitle);
        body.addView(titleWrap);

        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(-1, -2);
        prLp.setMargins(0, 0, 0, dp(4));
        pillRow.setLayoutParams(prLp);

        TextView dPill = tv(dayLabel, 14, TXT);
        dPill.setTypeface(medium());
        dPill.setPadding(dp(RELIEF ? 20 : 16), dp(RELIEF ? 12 : 10), dp(RELIEF ? 20 : 16), dp(RELIEF ? 12 : 10));
        dPill.setBackground(RELIEF ? neoRaisedTier25D(22, 1) : glassGrad(22, true));
        if ("liquid".equals(THEME)) glowViews.add(dPill);
        dPill.setOnClickListener(v -> openPlanDateRoller(activeDay, selMonth, selYear, 0));

        TextView mPill = tv(monthName, 14, TXT);
        mPill.setTypeface(medium());
        mPill.setPadding(dp(RELIEF ? 22 : 18), dp(RELIEF ? 12 : 10), dp(RELIEF ? 22 : 18), dp(RELIEF ? 12 : 10));
        mPill.setBackground(RELIEF ? neoRaisedTier25D(22, 1) : glassGrad(22, true));
        if ("liquid".equals(THEME)) glowViews.add(mPill);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(-2, -2);
        mLp.setMargins(dp(8), 0, dp(8), 0);
        mPill.setLayoutParams(mLp);
        mPill.setOnClickListener(v -> openPlanDateRoller(activeDay, selMonth, selYear, 1));

        TextView yPill = tv(yearName, 14, TXT);
        yPill.setTypeface(medium());
        yPill.setPadding(dp(RELIEF ? 20 : 16), dp(RELIEF ? 12 : 10), dp(RELIEF ? 20 : 16), dp(RELIEF ? 12 : 10));
        yPill.setBackground(RELIEF ? neoRaisedTier25D(22, 1) : glassGrad(22, true));
        if ("liquid".equals(THEME)) glowViews.add(yPill);
        yPill.setOnClickListener(v -> openPlanDateRoller(activeDay, selMonth, selYear, 2));

        pillRow.addView(dPill); pillRow.addView(mPill); pillRow.addView(yPill);
        body.addView(pillRow);
        body.addView(planDivider());

        long nowTs = System.currentTimeMillis();
        long startBal = db.totalBalanceAt(planFrom, disp);
        long actualEndBal = db.totalBalanceAt(planTo, disp);
        long[] upcomingRec = nowTs < planTo ? db.recurringInRange(Math.max(nowTs, planFrom), planTo, disp) : new long[]{0, 0};
        long endBal = actualEndBal + upcomingRec[0] - upcomingRec[1];

        LinearLayout balRow = new LinearLayout(this);
        balRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout cStart = kpiTile(startBalLbl, Db.fmt(startBal, disp), TXT, null);
        cStart.removeAllViews();
        AutoFitTextView csVal = fitTv(Db.fmt(startBal, disp), 19, TXT);
        csVal.setTypeface(fontBold());
        csVal.setPadding(0, dp(2), 0, dp(RELIEF ? 8 : 14));
        cStart.addView(csVal);
        cStart.addView(tv(startBalLbl, 12, DIM));

        boolean up = endBal >= startBal;
        int endCol = up ? GREEN : RED;
        String endPrefix = up ? "\u25B2 " : "\u25BC ";
        LinearLayout cEnd = kpiTile(endBalLbl, endPrefix + Db.fmt(endBal, disp), endCol, null);
        cEnd.removeAllViews();
        AutoFitTextView ceVal = fitTv(endPrefix + Db.fmt(endBal, disp), 19, endCol);
        ceVal.setTypeface(fontBold());
        ceVal.setPadding(0, dp(2), 0, dp(RELIEF ? 8 : 14));
        cEnd.addView(ceVal);
        cEnd.addView(tv(endBalLbl, 12, DIM));

        balRow.addView(cStart); balRow.addView(cEnd);
        body.addView(balRow);
        body.addView(planDivider());



        Cursor c = db.budgets();
        long totalBudget = 0, totalSpent = 0;
        ArrayList<Object[]> items = new ArrayList<>();
        while (c.moveToNext()) {
            long id = c.getLong(0), cat = c.isNull(1) ? 0 : c.getLong(1), amt = c.getLong(2);
            String cur = c.getString(3), name = c.isNull(4) ? "Overall" : c.getString(4);
            int bCol = c.getColumnCount() > 5 ? c.getInt(5) : 0;
            long sp = db.spent(cat, planFrom, planTo, cur);
            items.add(new Object[]{id, cat, amt, cur, name, sp, bCol});
            if (cat == 0) { totalBudget = db.conv(amt, cur, disp); totalSpent = db.conv(sp, cur, disp); }
        }
        c.close();
        if (totalBudget == 0 && !items.isEmpty()) {
            for (Object[] it : items) {
                totalBudget += db.conv((Long) it[2], (String) it[3], disp);
                totalSpent += db.conv((Long) it[5], (String) it[3], disp);
            }
        }

        java.util.HashSet<Integer> usedCols = new java.util.HashSet<>();
        for (Object[] it : items) {
            long bid = (Long) it[0];
            int bCol = (Integer) it[6];
            boolean dup = (bCol == 0);
            if (!dup) {
                for (int uc : usedCols) {
                    if (isColorTooSimilar(bCol, uc)) { dup = true; break; }
                }
            }
            if (dup) {
                bCol = nextUniqueBudgetColor(usedCols);
                it[6] = bCol;
                db.saveBudgetColor(bid, bCol);
            }
            usedCols.add(bCol);
        }
        if (budSort == 1) Collections.sort(items, (a, b) -> Long.compare(db.conv((Long) b[5], (String) b[3], disp), db.conv((Long) a[5], (String) a[3], disp)));
        else if (budSort == 2) Collections.sort(items, (a, b) -> Long.compare(db.conv((Long) a[5], (String) a[3], disp), db.conv((Long) b[5], (String) b[3], disp)));
        else if (budSort == 3) Collections.sort(items, (a, b) -> Long.compare(db.conv((Long) b[2] - (Long) b[5], (String) b[3], disp), db.conv((Long) a[2] - (Long) a[5], (String) a[3], disp)));
        else if (budSort == 4) Collections.sort(items, (a, b) -> Long.compare(db.conv((Long) a[2] - (Long) a[5], (String) a[3], disp), db.conv((Long) b[2] - (Long) b[5], (String) b[3], disp)));
        else if (budSort == 5) Collections.sort(items, (a, b) -> ((String) a[4]).compareToIgnoreCase((String) b[4]));
        else if (budSort == 6) Collections.sort(items, (a, b) -> ((String) b[4]).compareToIgnoreCase((String) a[4]));

        LinearLayout walletBox = new LinearLayout(this);
        walletBox.setOrientation(LinearLayout.VERTICAL);
        for (Object[] it : items) {
            long bid = (Long) it[0], bAmt = (Long) it[2], bSp = (Long) it[5];
            boolean bOver = bSp > bAmt;
            int bPct = bAmt > 0 ? (int) (bSp * 100 / bAmt) : 0;
            if (budFilter == 1 && !bOver && bPct < 80) continue;
            if (budFilter == 2 && (bOver || bPct >= 80)) continue;
            walletBox.addView(walletCard(bid, (Long) it[1], bAmt, (String) it[3],
                    (String) it[4], bSp, (Integer) it[6], walletBox));
        }
        body.addView(walletBox);

        body.addView(planDivider());
        if (!NEO3) body.addView(btn("+ Add budget", x -> budDialog(-1, 0, 0, disp)));

        Calendar cal = Calendar.getInstance();
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int dom = cal.get(Calendar.DAY_OF_MONTH);
        int daysLeft = Math.max(1, daysInMonth - dom + 1);
        long todayStart = startOfToday();
        long spentToday = db.totals(todayStart, todayStart + 86400000L, disp)[1];
        long leftToSpend = Math.max(0, totalBudget - totalSpent);
        long todayBudget = totalBudget > 0 ? (leftToSpend + spentToday) / daysLeft : 0;
        long leftToday = todayBudget - spentToday;
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int daysLeftWeek = (Calendar.SUNDAY - dow + 7) % 7 + 1;
        long leftWeek = todayBudget * daysLeftWeek - spentToday;
        long tomorrowPreview = daysLeft > 1 ? Math.max(0, leftToSpend) / (daysLeft - 1) : 0;

        LinearLayout smart = card();
        TextView smartHdr = tv("Smart Budget Overview", 15, TXT);
        smartHdr.setTypeface(medium());
        smart.addView(smartHdr);
        TextView smartSub = tv("Adjusts daily based on your monthly spending pace.", 12, DIM);
        smartSub.setPadding(0, dp(2), 0, dp(8));
        smart.addView(smartSub);

        LinearLayout r1 = new LinearLayout(this);
        r1.addView(kpiTile("Today's Budget", Db.fmt(todayBudget, disp), GREEN,
                daysLeft + (daysLeft == 1 ? " day left in cycle" : " days left in cycle")));
        r1.addView(kpiTile("Spent Today", Db.fmt(spentToday, disp), spentToday <= todayBudget ? GREEN : RED,
                spentToday <= todayBudget ? "On track today" : "Above daily pace"));
        LinearLayout r2 = new LinearLayout(this);
        r2.addView(kpiTile("Left for Today", Db.fmt(leftToday, disp), leftToday >= 0 ? GREEN : RED,
                leftToday >= 0 ? "Remaining today" : "Over today's limit"));
        r2.addView(kpiTile("Left This Week", Db.fmt(leftWeek, disp), leftWeek >= 0 ? GREEN : RED,
                daysLeftWeek + (daysLeftWeek == 1 ? " day left this week" : " days left this week")));
        smart.addView(r1); smart.addView(r2);
        LinearLayout tmRow = new LinearLayout(this);
        tmRow.addView(kpiTile("Tomorrow's Budget Preview", Db.fmt(tomorrowPreview, disp), GREEN,
                tomorrowPreview >= todayBudget ? "Up from today's underspending" : "Adjusted for today's spending"));
        smart.addView(tmRow);
        body.addView(smart);

        if (totalBudget > 0) {
            LinearLayout cyc = card();
            TextView cycHdr = tv("Budget Cycle Summary", 15, TXT);
            cycHdr.setTypeface(medium());
            cyc.addView(cycHdr);
            TextView cycSub = tv("Monthly spending pace", 12, DIM);
            cycSub.setPadding(0, dp(2), 0, dp(4));
            cyc.addView(cycSub);
            float ratio = Math.min(1f, (float) totalSpent / totalBudget);
            cyc.addView(new Charts.ArcGauge(this, ratio, totalSpent > totalBudget ? RED : GREEN, TRACK, TXT, DIM,
                    "LEFT TO SPEND", Db.fmt(totalBudget - totalSpent, disp),
                    "Spent " + Db.fmt(totalSpent, disp) + " of " + Db.fmt(totalBudget, disp)));
            body.addView(cyc);
        }

        LinearLayout cd = card();
        String bfTag = budFilter == 1 ? " · Near/Over limit" : (budFilter == 2 ? " · On track" : "");
        TextView brkHdr = tv("Budget Breakdown" + bfTag, 15, TXT);
        brkHdr.setTypeface(medium());
        brkHdr.setPadding(0, 0, 0, dp(6));
        cd.addView(brkHdr);
        int shownBud = 0;
        if (items.isEmpty()) {
            cd.addView(tv("No budgets yet. Tap + Add budget above.", 13, DIM));
        } else {
            for (Object[] it : items) {
                final long id = (Long) it[0], cat = (Long) it[1], amt = (Long) it[2], sp = (Long) it[5];
                final String cur = (String) it[3], name = (String) it[4];
                final int savedCol = (Integer) it[6];
                boolean over = sp > amt;
                int pct = amt > 0 ? (int) (sp * 100 / amt) : 0;
                if (budFilter == 1 && !over && pct < 80) continue;
                if (budFilter == 2 && (over || pct >= 80)) continue;
                shownBud++;
                if (shownBud > 1) {
                    View div = new View(this);
                    div.setBackgroundColor(tint(STROKE, 0x55));
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
                    dLp.setMargins(0, dp(2), 0, dp(2));
                    cd.addView(div, dLp);
                }
                int baseCol = savedCol != 0 ? savedCol : GREEN;
                int ringCol = over ? RED : (pct >= 80 && savedCol == 0 ? 0xFFFBBF24 : baseCol);
                LinearLayout topRow = new LinearLayout(this);
                topRow.setGravity(Gravity.CENTER_VERTICAL);
                topRow.setPadding(0, dp(10), 0, dp(10));
                topRow.addView(new Charts.RingProgress(this, pct, ringCol, TRACK, TXT, pct + "%"));

                LinearLayout mid = new LinearLayout(this);
                mid.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1);
                mlp.setMargins(dp(12), 0, dp(10), 0);
                TextView nt = tv(name, 15, TXT);
                nt.setTypeface(medium());
                nt.setIncludeFontPadding(false);
                nt.setSingleLine(true);
                nt.setEllipsize(android.text.TextUtils.TruncateAt.END);
                TextView st = tv(over ? "Exceeded by " + Db.fmt(sp - amt, cur) : Db.fmt(amt - sp, cur) + " left", 12, over ? RED : DIM);
                st.setIncludeFontPadding(false);
                st.setPadding(0, dp(3), 0, 0);
                mid.addView(nt); mid.addView(st);
                topRow.addView(mid, mlp);

                LinearLayout rightCol = new LinearLayout(this);
                rightCol.setOrientation(LinearLayout.VERTICAL);
                rightCol.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                AutoFitTextView spTv = fitTv(Db.fmt(sp, cur), 14, over ? RED : TXT);
                spTv.setTypeface(medium());
                spTv.setIncludeFontPadding(false);
                spTv.setGravity(Gravity.END);
                spTv.setMaxWidth(dp(125));
                AutoFitTextView ofTv = fitTv("of " + Db.fmt(amt, cur), 11.5f, DIM);
                ofTv.setIncludeFontPadding(false);
                ofTv.setGravity(Gravity.END);
                ofTv.setPadding(0, dp(3), 0, 0);
                ofTv.setMaxWidth(dp(125));
                rightCol.addView(spTv);
                rightCol.addView(ofTv);
                topRow.addView(rightCol);

                topRow.setOnClickListener(x -> budDialog(id, cat, amt, cur, savedCol, name));
                cd.addView(topRow);
            }
            if (shownBud == 0) cd.addView(tv("No budgets match the selected filter.", 13, DIM));
        }
        body.addView(cd);
    }
    int[] budgetPalette() {
        if (LIGHT) {
            return new int[]{
                    0xFF0891B2, 0xFF0D9488, 0xFF059669, 0xFF16A34A, 0xFF65A30D, 0xFFD97706,
                    0xFFEA580C, 0xFFDC2626, 0xFFE11D48, 0xFFDB2777, 0xFFC026D3, 0xFF9333EA,
                    0xFF7C3AED, 0xFF4F46E5, 0xFF2563EB, 0xFF0284C7, 0xFF0F766E, 0xFFB45309,
                    0xFFBE123C, 0xFF86198F, 0xFF4338CA, 0xFF1D4ED8, 0xFF475569, 0xFF0369A1
            };
        }
        return new int[]{
                0xFF38BDF8, 0xFF2DD4BF, 0xFF34D399, 0xFF4ADE80, 0xFFA3E635, 0xFFFACC15,
                0xFFFBBF24, 0xFFFB923C, 0xFFF87171, 0xFFFB7185, 0xFFF472B6, 0xFFE879F9,
                0xFFC084FC, 0xFFA855F7, 0xFF818CF8, 0xFF60A5FA, 0xFF22D3EE, 0xFF10B981,
                0xFFF59E0B, 0xFFEF4444, 0xFFEC4899, 0xFF8B5CF6, 0xFF6366F1, 0xFF14B8A6
        };
    }
    boolean isColorTooSimilar(int c1, int c2) {
        if (c1 == c2) return true;
        float[] h1 = new float[3], h2 = new float[3];
        android.graphics.Color.colorToHSV(c1, h1);
        android.graphics.Color.colorToHSV(c2, h2);
        float dh = Math.abs(h1[0] - h2[0]);
        if (dh > 180f) dh = 360f - dh;
        int dr = Math.abs(((c1 >> 16) & 0xFF) - ((c2 >> 16) & 0xFF));
        int dg = Math.abs(((c1 >> 8) & 0xFF) - ((c2 >> 8) & 0xFF));
        int dbv = Math.abs((c1 & 0xFF) - (c2 & 0xFF));
        return dh < 28f || (dr + dg + dbv) < 105;
    }
    int nextUniqueBudgetColor(java.util.Set<Integer> used) {
        int[] pal = budgetPalette();
        ArrayList<Integer> distinct = new ArrayList<>();
        for (int c : pal) {
            boolean ok = true;
            for (int u : used) {
                if (isColorTooSimilar(c, u)) { ok = false; break; }
            }
            if (ok) distinct.add(c);
        }
        if (!distinct.isEmpty()) return distinct.get(new java.util.Random().nextInt(distinct.size()));
        int bestCol = pal[0];
        float bestMinDist = -1f;
        for (int step = 0; step < 36; step++) {
            int cand = android.graphics.Color.HSVToColor(new float[]{(step * 10) % 360, 0.80f, LIGHT ? 0.72f : 0.94f});
            float minD = 999f;
            float[] hc = new float[3];
            android.graphics.Color.colorToHSV(cand, hc);
            for (int u : used) {
                float[] hu = new float[3];
                android.graphics.Color.colorToHSV(u, hu);
                float dh = Math.abs(hc[0] - hu[0]);
                if (dh > 180f) dh = 360f - dh;
                if (dh < minD) minD = dh;
            }
            if (minD > bestMinDist) { bestMinDist = minD; bestCol = cand; }
        }
        return bestCol;
    }

    void budDialog(final long id, long cat, long amt, String cur) { budDialog(id, cat, amt, cur, 0, null); }
    void budDialog(final long id, long cat, long amt, String cur, int existingColor) { budDialog(id, cat, amt, cur, existingColor, null); }
    void budDialog(final long id, final long cat, long amt, String cur, int existingColor, final String existingName) {
        final Db.Opts cs = db.cats("EXPENSE");
        cs.names.set(0, "Overall (all expenses)");
        if (id < 0) { cs.ids.add(-1L); cs.names.add("Custom category…"); }
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final Spinner sc = spin(cs.names.toArray(new String[0]));
        sc.setSelection(Math.max(0, cs.ids.indexOf(cat)));
        if (id >= 0) sc.setEnabled(false);
        final EditText eNewName = (id < 0) ? edit("Budget name (e.g. Lifestyle, Groceries)", InputType.TYPE_CLASS_TEXT) : null;
        final EditText eEditName = (id >= 0 && cat > 0) ? edit("Budget name", InputType.TYPE_CLASS_TEXT) : null;
        if (eEditName != null) {
            String curNm = existingName != null ? existingName : cs.names.get(Math.max(0, cs.ids.indexOf(cat)));
            eEditName.setText(curNm);
        }
        if (eNewName != null) {
            sc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> p, View v, int pos, long i) {
                    if (cs.ids.get(pos) == -1L) eNewName.requestFocus();
                }
                public void onNothingSelected(AdapterView<?> p) {}
            });
        }

        final int[] curSel = {Math.max(0, Arrays.asList(Db.CUR).indexOf(cur))};
        final int[] pal = budgetPalette();
        final int[] chosenCol = {existingColor};
        final EditText ea = heroAmount("0.00", amt);
        if (eEditName != null) { f.addView(label("Budget name")); f.addView(eEditName); }
        if (eNewName != null) { f.addView(label("New budget name (or pick below)")); f.addView(eNewName); }
        f.addView(label("Budget amount")); f.addView(ea);
        if (eEditName == null) { f.addView(label("Or link to existing category")); f.addView(sc); }
        f.addView(label("Currency")); f.addView(pillSelector(Db.CUR, curSel, 3, null));
        f.addView(label("Colour (Auto or pick a colour)"));

        LinearLayout colWrap = new LinearLayout(this);
        colWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout topColRow = new LinearLayout(this);
        topColRow.setGravity(Gravity.CENTER_VERTICAL);
        topColRow.setPadding(0, dp(4), 0, dp(8));

        final TextView autoBtn = tv("Auto (Random)", 12, TXT);
        autoBtn.setTypeface(medium());
        autoBtn.setPadding(dp(12), dp(7), dp(12), dp(7));
        topColRow.addView(autoBtn);

        final TextView previewDot = new TextView(this);
        previewDot.setGravity(Gravity.CENTER);
        previewDot.setTextSize(12);
        previewDot.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams pdLp = new LinearLayout.LayoutParams(dp(26), dp(26));
        pdLp.setMargins(dp(12), 0, dp(8), 0);
        topColRow.addView(previewDot, pdLp);
        final TextView hexLbl = tv(existingColor == 0 ? "Random theme colour" : String.format("#%06X", (0xFFFFFF & existingColor)), 12, DIM);
        topColRow.addView(hexLbl);
        colWrap.addView(topColRow);

        final LinearLayout moreColBox = new LinearLayout(this);
        moreColBox.setOrientation(LinearLayout.VERTICAL);
        moreColBox.setVisibility(View.GONE);

        final ArrayList<AnimatedTickBox> swatches = new ArrayList<>();
        final Runnable refreshSwatches = () -> {
            boolean isAuto = chosenCol[0] == 0;
            GradientDrawable ab = new GradientDrawable();
            ab.setCornerRadius(dp(14));
            ab.setColor(isAuto ? tint(CYAN, 0x28) : CARD2);
            ab.setStroke(Math.max(1, dp(isAuto ? 2 : 1)), isAuto ? CYAN : STROKE);
            autoBtn.setBackground(ab);
            autoBtn.setTextColor(isAuto ? CYAN : DIM);

            GradientDrawable pdb = new GradientDrawable();
            pdb.setShape(GradientDrawable.OVAL);
            pdb.setColor(isAuto ? CYAN : chosenCol[0]);
            pdb.setStroke(dp(2), TXT);
            previewDot.setBackground(pdb);
            hexLbl.setText(isAuto ? "Random theme colour" : String.format("#%06X", (0xFFFFFF & chosenCol[0])));

            for (int i = 0; i < swatches.size(); i++) {
                AnimatedTickBox sw = swatches.get(i);
                boolean sel = chosenCol[0] == pal[i];
                sw.setChecked(sel);
            }
        };
        autoBtn.setOnClickListener(v -> { chosenCol[0] = 0; refreshSwatches.run(); });

        // First compact row: 5 initial colors + Pencil button to open more colors
        LinearLayout firstRow = new LinearLayout(this);
        firstRow.setGravity(Gravity.CENTER_VERTICAL);
        firstRow.setPadding(0, dp(3), 0, dp(4));
        for (int i = 0; i < 5; i++) {
            final int cVal = pal[i];
            AnimatedTickBox sw = new AnimatedTickBox(this, cVal, LIGHT ? 0xFFFFFFFF : 0xFF000000, TXT, true);
            sw.setCheckedImmediate(chosenCol[0] == cVal);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(34), dp(34));
            slp.setMargins(0, 0, dp(8), 0);
            sw.setLayoutParams(slp);
            sw.setOnClickListener(v -> { chosenCol[0] = cVal; refreshSwatches.run(); });
            swatches.add(sw);
            firstRow.addView(sw);
        }
        ImageButton pencilCol = new ImageButton(this);
        pencilCol.setImageResource(neoRes(R.drawable.ic_edit, R.drawable.ic_neo_edit));
        pencilCol.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        pencilCol.setColorFilter(TXT);
        pencilCol.setPadding(dp(8), dp(8), dp(8), dp(8));
        pencilCol.setBackground(RELIEF2 ? neoRaisedTier25D(16, 1) : glassGrad(17, true));
        pencilCol.setOnClickListener(v -> moreColBox.setVisibility(moreColBox.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        firstRow.addView(pencilCol, new LinearLayout.LayoutParams(dp(34), dp(34)));
        colWrap.addView(firstRow);

        for (int r = 0; r < 3; r++) {
            LinearLayout swRow = new LinearLayout(this);
            swRow.setGravity(Gravity.CENTER_HORIZONTAL);
            swRow.setPadding(0, dp(3), 0, dp(3));
            for (int col = 0; col < 6; col++) {
                int idx = 5 + r * 6 + col;
                if (idx >= pal.length) break;
                final int cVal = pal[idx];
                AnimatedTickBox sw = new AnimatedTickBox(this, cVal, LIGHT ? 0xFFFFFFFF : 0xFF000000, TXT, true);
                sw.setCheckedImmediate(chosenCol[0] == cVal);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(34), dp(34));
                slp.setMargins(dp(4), 0, dp(4), 0);
                sw.setLayoutParams(slp);
                sw.setOnClickListener(v -> { chosenCol[0] = cVal; refreshSwatches.run(); });
                swatches.add(sw);
                swRow.addView(sw);
            }
            moreColBox.addView(swRow);
        }

        final SeekBar sbHue = new SeekBar(this);
        sbHue.setMax(360);
        final SeekBar sbVal = new SeekBar(this);
        sbVal.setMax(55);
        sbVal.setProgress(35);
        float[] initHsv = new float[3];
        if (existingColor != 0) {
            android.graphics.Color.colorToHSV(existingColor, initHsv);
            sbHue.setProgress((int) initHsv[0]);
            sbVal.setProgress(Math.max(0, Math.min(55, (int) (initHsv[2] * 100) - 40)));
        } else {
            sbHue.setProgress(200);
        }
        SeekBar.OnSeekBarChangeListener hslListener = new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (!fromUser) return;
                float h = sbHue.getProgress();
                float v = (40 + sbVal.getProgress()) / 100f;
                chosenCol[0] = android.graphics.Color.HSVToColor(new float[]{h, 0.78f, v});
                refreshSwatches.run();
            }
            public void onStartTrackingTouch(SeekBar sb) {}
            public void onStopTrackingTouch(SeekBar sb) {}
        };
        sbHue.setOnSeekBarChangeListener(hslListener);
        sbVal.setOnSeekBarChangeListener(hslListener);
        moreColBox.addView(label("Custom colour spectrum (Hue & Brightness)"));
        moreColBox.addView(sbHue);
        moreColBox.addView(sbVal);
        colWrap.addView(moreColBox);

        refreshSwatches.run();
        f.addView(colWrap);

        AlertDialog.Builder b = new TB().setTitle(id >= 0 ? "Edit budget" : "New budget")
                .setView(wrap(f))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null);
        if (id >= 0) b.setNeutralButton("Remove", null);
        final AlertDialog dlg = b.create();
        dlg.setOnShowListener(x -> {
            if (dlg.getWindow() != null) {
                if ("liquid".equals(THEME)) {
                    dlg.getWindow().setBackgroundDrawable(liquidGlassDrawable(24, false, true));
                } else {
                    if ("aurora".equals(THEME)) { dlg.getWindow().setBackgroundDrawable(auroraGlass(24, false, true)); } else {
                    GradientDrawable dbg = new GradientDrawable();
                    dbg.setCornerRadius(dp(24));
                    dbg.setColor(neo() ? CARD : solidDark() ? (auroraLike() ? 0xFF20243D : 0xFF0B0B10) : 0xFFFFFFFF);
                    dbg.setStroke(Math.max(1, dp(1)), STROKE);
                    dlg.getWindow().setBackgroundDrawable(dbg); }
                }
            }
            int[] ids = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
            int[] cols = {CYAN, DIM, RED};
            for (int i = 0; i < ids.length; i++) {
                Button bt = dlg.getButton(ids[i]);
                if (bt != null) { bt.setAllCaps(false); bt.setTextSize(15); bt.setTypeface(medium()); bt.setTextColor(cols[i]); }
            }
            Button saveBt = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            if (saveBt != null) {
                saveBt.setOnClickListener(v -> {
                    long a = Db.parse(ea.getText().toString());
                    if (a <= 0) {
                        ea.setError("Enter a valid amount");
                        ea.requestFocus();
                        toast("Enter a valid budget amount");
                        return;
                    }
                    long catId = (id >= 0) ? cat : cs.ids.get(sc.getSelectedItemPosition());
                    String typedNew = eNewName != null ? eNewName.getText().toString().trim() : "";
                    if (!typedNew.isEmpty()) {
                        catId = db.findOrCreateCat(typedNew, "EXPENSE");
                    } else if (catId == -1L) {
                        if (eNewName != null) {
                            eNewName.setError("Enter budget name");
                            eNewName.requestFocus();
                        }
                        return;
                    }
                    if (eEditName != null) {
                        String nn = eEditName.getText().toString().trim();
                        if (nn.isEmpty()) { eEditName.setError("Enter budget name"); eEditName.requestFocus(); return; }
                        if (!nn.equals(existingName)) {
                            db.saveCat(cat, nn, "EXPENSE");
                            if (id >= 0) db.logMod("BUDGET", catId, 0, 0, Db.CUR[curSel[0]], "Name edited: " + nz(existingName, "") + " → " + nn);
                        }
                    }
                    int saveCol = chosenCol[0];
                    if (saveCol == 0) {
                        java.util.HashSet<Integer> otherCols = new java.util.HashSet<>();
                        Cursor bc = db.budgets();
                        while (bc.moveToNext()) {
                            long bid = bc.getLong(0);
                            int bcol = bc.getColumnCount() > 5 ? bc.getInt(5) : 0;
                            if (bid != id && bcol != 0) otherCols.add(bcol);
                        }
                        bc.close();
                        saveCol = nextUniqueBudgetColor(otherCols);
                    }
                    if (id >= 0 && a != amt) db.logMod("BUDGET", catId, amt, a, Db.CUR[curSel[0]], "Budget amount edited");
                    if (id >= 0 && !Db.CUR[curSel[0]].equals(cur)) db.logMod("BUDGET", catId, 0, 0, Db.CUR[curSel[0]], "Currency edited: " + cur + " → " + Db.CUR[curSel[0]]);
                    db.saveBudget(catId, a, Db.CUR[curSel[0]], saveCol);
                    dlg.dismiss();
                    render();
                });
            }
            Button remBt = dlg.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (remBt != null && id >= 0) {
                remBt.setOnClickListener(v -> {
                    String bName = existingName != null && !existingName.trim().isEmpty()
                            ? existingName.trim()
                            : cs.names.get(Math.max(0, cs.ids.indexOf(cat)));
                    confirm("Remove \"" + bName + "\" budget?",
                            "This removes the budget card. Your transactions will stay intact.",
                            () -> {
                                db.delBudget(id);
                                dlg.dismiss();
                                render();
                            });
                });
            }
        });
        dlg.show();
    }

    // ---------- Recurring ----------
    void recPage() {
        backRow("Recurring");
        body.addView(btn("+ Add recurring", x -> recDialog(-1)));
        body.addView(tv("Nothing is recorded automatically. Tap Record when an item is paid or received.", 12, DIM));
        Cursor c = db.recList(); LinearLayout cd = card(); long today = startOfToday();
        while (c.moveToNext()) {
            final long id = Db.l(c, "id"); boolean inc = Db.s(c, "kind").equals("INCOME"), od = Db.l(c, "next_ts") < today;
            String title = nz(Db.s(c, "note"), nz(Db.s(c, "cat"), inc ? "Income" : "Expense"));
            LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(0, dp(8), 0, dp(8));
            r.addView(row(title, (inc ? "+" : "-") + Db.fmt(Db.l(c, "amount"), db.accCur(Db.l(c, "account_id"))), inc ? GREEN : RED));
            r.addView(tv(cap(Db.s(c, "freq")) + " · next " + df.format(new Date(Db.l(c, "next_ts"))) + (od ? " · OVERDUE" : "") + " · " + Db.s(c, "acc"), 12, od ? RED : DIM));
            r.setOnClickListener(x -> recDialog(id));
            r.addView(btn("Record this occurrence", x -> { db.recordRec(id); toast("Recorded"); render(); }));
            cd.addView(r);
        }
        if (c.getCount() == 0) cd.addView(tv("No recurring items yet.", 13, DIM));
        c.close(); body.addView(cd);
    }
    void recDialog(final long id) {
        final Db.Opts ac = db.accounts(); if (ac.ids.isEmpty()) { toast("Add an account first"); return; }
        final String[] kinds = {"EXPENSE", "INCOME"};
        int ki = 0, fi = 1; long aId = ac.ids.get(0), cId = 0, amt = 0; final long[] next = {System.currentTimeMillis()}, end = {0}; String note = "";
        if (id >= 0) {
            Cursor c = db.recOne(id);
            if (c.moveToFirst()) {
                ki = Db.s(c, "kind").equals("INCOME") ? 1 : 0; fi = Math.max(0, Arrays.asList(FREQ).indexOf(Db.s(c, "freq"))); aId = Db.l(c, "account_id"); amt = Db.l(c, "amount");
                next[0] = Db.l(c, "next_ts"); note = nz(Db.s(c, "note"), ""); if (!c.isNull(c.getColumnIndexOrThrow("category_id"))) cId = Db.l(c, "category_id");
                if (!c.isNull(c.getColumnIndexOrThrow("end_ts"))) end[0] = Db.l(c, "end_ts");
            }
            c.close();
        }
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final int[] kSel = {ki};
        final int[] fSel = {fi};
        final long fixedAccId = aId;
        final Spinner sc = new Spinner(this, Spinner.MODE_DROPDOWN); final Db.Opts[] co = {null};
        sc.setFocusable(false);
        sc.setFocusableInTouchMode(false);
        {
            android.graphics.drawable.Drawable chev = (neo() && !NEO3) ? neoShadowDrawable(R.drawable.ic_neo_expand, DIM) : getResources().getDrawable(R.drawable.ic_expand).mutate();
            if (!neo() || NEO3) chev.setTint(DIM);
            int spinR = RELIEF2 ? 999 : 14;
            android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{neo() ? neoInset(spinR, true) : fieldShape(spinR, false), chev});
            ld.setLayerGravity(1, Gravity.END | Gravity.CENTER_VERTICAL); ld.setLayerWidth(1, dp(24)); ld.setLayerHeight(1, dp(24)); ld.setLayerInsetRight(1, dp(10));
            sc.setBackground(new InsetDrawable(ld, 0, dp(4), 0, dp(4)));
            sc.setPadding(dp(neo() ? 16 : 14), dp(14), dp(neo() ? 42 : 40), dp(14));
            GradientDrawable pop = rr("liquid".equals(THEME) ? 0xFF141028 : (NEO3 ? (LIGHT ? 0xFFE9EDF2 : 0xFF23262B) : (RELIEF ? BG : (LIGHT ? 0xFFFFFFFF : 0xFF101018))), NEO3 ? 18 : 16);
            pop.setStroke(Math.max(1, dp(1)), "liquid".equals(THEME) ? 0xCCA855F7 : (NEO3 ? (LIGHT ? 0x1A1D232E : 0x1AFFFFFF) : STROKE));
            sc.setPopupBackgroundDrawable(pop);
        }
        final EditText eOtherCat = edit("Specify other category (optional)", InputType.TYPE_CLASS_TEXT);
        eOtherCat.setVisibility(View.GONE);
        final Runnable setc = () -> {
            co[0] = db.cats(kinds[kSel[0]]);
            co[0].ids.add(-1L); co[0].names.add("Other");
            ArrayAdapter<String> a = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, co[0].names) {
                @Override public View getView(int pos, View cv, android.view.ViewGroup parent) {
                    TextView t = (TextView) super.getView(pos, cv, parent);
                    t.setTextColor(TXT); t.setTextSize(15); t.setSingleLine(true);
                    t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setIncludeFontPadding(false);
                    if (RELIEF && !RELIEF2) t.setShadowLayer(dpf(0.75f), dpf(0.55f), dpf(0.70f), LIGHT ? 0x484B5060 : 0xA806070A);
                    return t;
                }
                @Override public View getDropDownView(int pos, View cv, android.view.ViewGroup parent) {
                    TextView t = (TextView) super.getDropDownView(pos, cv, parent);
                    t.setTextColor(TXT); t.setTextSize(15); t.setSingleLine(true);
                    t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setIncludeFontPadding(false);
                    t.setPadding(dp(18), dp(14), dp(18), dp(14));
                    return t;
                }
            };
            a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); sc.setAdapter(a);
        };
        setc.run(); sc.setSelection(Math.max(0, co[0].ids.indexOf(cId)));
        sc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long i) {
                eOtherCat.setVisibility(co[0].ids.get(pos) == -1L ? View.VISIBLE : View.GONE);
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        final EditText ea = heroAmount("0.00", amt);
        final EditText en = edit("Description (e.g. Rent)", InputType.TYPE_CLASS_TEXT); en.setText(note);
        if (id < 0) f.addView(pillSelector(new String[]{"Expense", "Income"}, kSel, 2, new int[]{RED, GREEN}, setc));
        f.addView(label("Amount")); f.addView(ea);
        f.addView(label("Category")); f.addView(sc); f.addView(eOtherCat); f.addView(en);
        f.addView(label("Frequency")); f.addView(pillSelector(new String[]{"Weekly", "Monthly", "Yearly"}, fSel, 3, null));
        f.addView(label("Next due date")); f.addView(dateField(next, "Select date", false));
        f.addView(label("End date (long-press to clear)")); f.addView(dateField(end, "No end date", true));
        AlertDialog.Builder b = new TB().setTitle(id < 0 ? "Add recurring" : "Edit recurring").setView(wrap(f))
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null);
        if (id >= 0) b.setNeutralButton("Delete", (d, w) -> confirm("Delete this recurring payment?", "Are you sure you want to delete this recurring payment?", () -> { db.delRec(id); render(); }));
        final AlertDialog dlg = b.create(); dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            long a = Db.parse(ea.getText().toString()); if (a <= 0) { toast("Enter a valid amount"); return; }
            if (end[0] > 0 && end[0] < next[0]) { toast("End date is before the next due date"); return; }
            ContentValues cv = new ContentValues(); long cid = co[0].ids.get(sc.getSelectedItemPosition());
            if (cid == -1L) { String cc = eOtherCat.getText().toString().trim(); cid = cc.isEmpty() ? 0L : db.findOrCreateCat(cc, kinds[kSel[0]]); }
            cv.put("kind", kinds[kSel[0]]); cv.put("amount", a); cv.put("account_id", fixedAccId);
            if (cid > 0) cv.put("category_id", cid); else cv.putNull("category_id");
            cv.put("freq", FREQ[fSel[0]]); cv.put("next_ts", next[0]); if (end[0] > 0) cv.put("end_ts", end[0]); else cv.putNull("end_ts");
            cv.put("note", en.getText().toString().trim()); cv.put("active", 1);
            db.saveRec(id, cv); dlg.dismiss(); render();
        });
    }

    // ---------- Insights / Reports ----------
    TextView insChip(String txt, int rawCol, boolean active, View.OnClickListener click) {
        int col = RELIEF ? reliefTint(rawCol) : rawCol;
        TextView tvChip = tv(txt, 11, RELIEF ? (active ? TXT : DIM) : (active ? (LIGHT ? 0xFFFFFFFF : 0xFF07111A) : col));
        tvChip.setTypeface(medium());
        tvChip.setPadding(dp(RELIEF ? 14 : 9), dp(RELIEF ? 9 : 4), dp(RELIEF ? 14 : 9), dp(RELIEF ? 9 : 4));
        if (RELIEF) {
            tvChip.setBackground(active ? neoInset(12, true) : neoRaisedTier(12, 1));
        } else {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            if (active) {
                bg.setColor(col);
            } else {
                bg.setColor(tint(col, LIGHT ? 0x18 : 0x22));
                bg.setStroke(Math.max(1, dp(1)), tint(col, 0x55));
            }
            tvChip.setBackground(bg);
        }
        press(tvChip);
        tvChip.setOnClickListener(v -> { if (click != null) click.onClick(v); });
        return tvChip;
    }

    LinearLayout insCardHeader(String title, boolean isAdv, View.OnClickListener onAdv, View.OnClickListener onPdf, View.OnClickListener onXls) {
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(0, 0, 0, dp(8));

        TextView t = tv(title, 15, TXT);
        t.setTypeface(medium());
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        hdr.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView pdfBtn = insChip("PDF", RED, false, onPdf);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(-2, -2);
        pLp.setMargins(dp(4), 0, 0, 0);
        hdr.addView(pdfBtn, pLp);

        TextView xlsBtn = insChip("XLS", GREEN, false, onXls);
        LinearLayout.LayoutParams xLp = new LinearLayout.LayoutParams(-2, -2);
        xLp.setMargins(dp(4), 0, 0, 0);
        hdr.addView(xlsBtn, xLp);

        if (onAdv != null) {
            TextView advBtn = insChip(isAdv ? "Advanced ▴" : "Basic ▾", isAdv ? GOLD : CYAN, isAdv, onAdv);
            LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(-2, -2);
            aLp.setMargins(dp(4), 0, 0, 0);
            hdr.addView(advBtn, aLp);
        }
        return hdr;
    }

    void startInsightsExport(String title, String sheet, List<String[]> table, List<String> footer, boolean isExcel) {
        insExpTitle = title;
        insExpSheet = sheet;
        insExpTable = table;
        insExpFoot = footer;
        insExpSub = "Generated " + new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date())
                + " · " + Math.max(0, table.size() - 1) + " row(s)";
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
        String safe = sheet.replaceAll("[^A-Za-z0-9_]", "_");
        if (isExcel) pickFile(125, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "MyFinance_" + safe + "_" + stamp + ".xlsx");
        else pickFile(126, "application/pdf", "MyFinance_" + safe + "_" + stamp + ".pdf");
    }

    void insAnimateCard(View v, int idx) {
        // Half-intensity subtle transition for surrounding text & secondary cards
        v.setAlpha(0.45f);
        v.setTranslationY(dp(8));
        android.view.ViewPropertyAnimator va = v.animate().alpha(1f).translationY(0f).setDuration(NEO3 ? SL_DUR_MED : 280).setStartDelay(Math.min(idx, 6) * 30L)
                .setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(1.8f));
        if (RELIEF2) {
            va.setUpdateListener(a -> { ReliefHost h = findReliefHostForView(v); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
            va.withEndAction(() -> { ReliefHost h = findReliefHostForView(v); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
        }
        va.start();
    }

    void insAnimateChartHub(View v) {
        v.setRotationX(0f);
        v.setRotationY(0f);
        v.setAlpha(RELIEF2 ? 0.4f : 0f);
        v.setScaleX(0.97f);
        v.setScaleY(0.97f);
        v.setTranslationY(dp(10));
        android.view.ViewPropertyAnimator va = v.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(NEO3 ? SL_DUR_MED : 280).setStartDelay(20L)
                .setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(1.8f));
        if (RELIEF2) {
            va.setUpdateListener(a -> { ReliefHost h = findReliefHostForView(v); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
            va.withEndAction(() -> { ReliefHost h = findReliefHostForView(v); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
        }
        va.start();
    }

    void insAnimateChartView(View chart) {
        chart.setRotationX(0f);
        chart.setRotationY(0f);
        chart.setAlpha(RELIEF2 ? 0.4f : 0f);
        chart.setScaleX(0.96f);
        chart.setScaleY(0.96f);
        chart.setTranslationY(dp(10));
        android.view.ViewPropertyAnimator va = chart.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(NEO3 ? SL_DUR_PAGE : 320).setStartDelay(25L)
                .setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(1.8f));
        if (RELIEF2) {
            va.setUpdateListener(a -> { ReliefHost h = findReliefHostForView(chart); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
            va.withEndAction(() -> { ReliefHost h = findReliefHostForView(chart); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
        }
        va.start();
    }

    void insSwapCard(LinearLayout host, Runnable builder) {
        android.transition.AutoTransition tr = new android.transition.AutoTransition();
        tr.setDuration(280);
        tr.setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
        android.transition.TransitionManager.beginDelayedTransition(body, tr);
        host.removeAllViews();
        builder.run();
    }

    static class StatAgg { long sum = 0; int count = 0; }

    LinkedHashMap<String, StatAgg> queryStats(String sql, String[] args, String disp) {
        LinkedHashMap<String, StatAgg> map = new LinkedHashMap<>();
        Cursor c = db.getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            String k = c.isNull(0) ? "Other" : c.getString(0);
            long v = db.conv(c.getLong(1), c.getString(2), disp);
            StatAgg st = map.get(k);
            if (st == null) { st = new StatAgg(); map.put(k, st); }
            st.sum += v;
            st.count += 1;
        }
        c.close();
        return map;
    }

    // Card 1: Income vs Expense (Basic + Advanced + PDF/Excel)
    void populateBarCard(LinearLayout card, String disp) {
        int nMonths = insAdv1 ? insBarMonths : 6;
        long[][] mt = new long[nMonths][];
        String[] ml = new String[nMonths];
        long[] ia = new long[nMonths], ea = new long[nMonths];
        SimpleDateFormat sf = new SimpleDateFormat(nMonths > 6 ? "MMM yy" : "MMM", Locale.getDefault());
        long sumInc = 0, sumExp = 0, peakExp = -1, bestSurplus = Long.MIN_VALUE;
        String peakMonth = "-", bestMonth = "-";
        for (int i = 0; i < nMonths; i++) {
            long[] mr = Db.monthRange(i - (nMonths - 1));
            mt[i] = db.totals(mr[0], mr[1], disp);
            ml[i] = sf.format(new Date(mr[0]));
            ia[i] = mt[i][0];
            ea[i] = mt[i][1];
            sumInc += ia[i];
            sumExp += ea[i];
            if (ea[i] > peakExp) { peakExp = ea[i]; peakMonth = ml[i]; }
            long net = ia[i] - ea[i];
            if (net > bestSurplus) { bestSurplus = net; bestMonth = ml[i]; }
        }
        final int last = nMonths - 1;
        final long fSumInc = sumInc, fSumExp = sumExp;

        final List<String[]> expTbl = new ArrayList<>();
        expTbl.add(new String[]{"Month", "Income (" + disp + ")", "Expenses (" + disp + ")", "Net (" + disp + ")", "Savings Rate"});
        for (int i = 0; i < nMonths; i++) {
            long net = ia[i] - ea[i];
            String sr = ia[i] > 0 ? ((net * 100 / ia[i]) + "%") : "0%";
            expTbl.add(new String[]{ml[i], String.format(Locale.US, "%.2f", ia[i] / 100.0),
                    String.format(Locale.US, "%.2f", ea[i] / 100.0), String.format(Locale.US, "%.2f", net / 100.0), sr});
        }
        final ArrayList<String> foot = new ArrayList<>();
        foot.add("Total Income: " + Db.fmt(fSumInc, disp) + "   Total Expenses: " + Db.fmt(fSumExp, disp) + "   Net: " + Db.fmt(fSumInc - fSumExp, disp));

        card.addView(insCardHeader("Income vs Expense (" + nMonths + "M)", insAdv1,
                v -> { insAdv1 = !insAdv1; insSwapCard(card, () -> populateBarCard(card, disp)); },
                v -> startInsightsExport("Income vs Expense (" + nMonths + "M)", "Income_vs_Expense", expTbl, foot, false),
                v -> startInsightsExport("Income vs Expense (" + nMonths + "M)", "Income_vs_Expense", expTbl, foot, true)));

        if (insAdv1) {
            LinearLayout rangeRow = new LinearLayout(this);
            rangeRow.setPadding(0, 0, 0, dp(6));
            int[] opts = {3, 6, 12};
            for (int mOpt : opts) {
                TextView ch = insChip(mOpt + " Months", CYAN, insBarMonths == mOpt, v -> {
                    insBarMonths = mOpt;
                    insSwapCard(card, () -> populateBarCard(card, disp));
                });
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2);
                cLp.setMargins(0, 0, dp(6), 0);
                rangeRow.addView(ch, cLp);
            }
            card.addView(rangeRow);
        }

        LinearLayout leg = new LinearLayout(this);
        leg.setPadding(0, dp(4), 0, dp(6));
        leg.addView(kpiTile("Income (This Month)", Db.fmt(ia[last], disp), GREEN, null));
        leg.addView(kpiTile("Expenses (This Month)", Db.fmt(ea[last], disp), RED, null));
        card.addView(leg);
        card.addView(new Charts.Bars(this, ml, ia, ea, GREEN, RED, TXT, v -> Db.fmt(v, disp)));

        if (insAdv1) {
            long avgInc = sumInc / nMonths, avgExp = sumExp / nMonths;
            long rate = sumInc > 0 ? ((sumInc - sumExp) * 100 / sumInc) : 0;
            LinearLayout aRow1 = new LinearLayout(this);
            aRow1.setPadding(0, dp(8), 0, 0);
            aRow1.addView(kpiTile("Avg Monthly Income", Db.fmt(avgInc, disp), GREEN, nMonths + "-month average"));
            aRow1.addView(kpiTile("Avg Monthly Expense", Db.fmt(avgExp, disp), RED, "Peak: " + peakMonth));
            card.addView(aRow1);

            LinearLayout aRow2 = new LinearLayout(this);
            aRow2.addView(kpiTile("Savings Rate", rate + "%", rate >= 0 ? GREEN : RED, "Across " + nMonths + " months"));
            aRow2.addView(kpiTile("Best Surplus Month", bestMonth, bestSurplus >= 0 ? GREEN : RED, Db.fmt(bestSurplus, disp)));
            card.addView(aRow2);

            LinearLayout tblBox = new LinearLayout(this);
            tblBox.setOrientation(LinearLayout.VERTICAL);
            tblBox.setPadding(0, dp(8), 0, 0);
            tblBox.addView(tv("Monthly Net Breakdown", 12, DIM));
            for (int i = nMonths - 1; i >= 0; i--) {
                long net = ia[i] - ea[i];
                tblBox.addView(row(ml[i] + "  (In " + Db.fmt(ia[i], disp) + " · Out " + Db.fmt(ea[i], disp) + ")",
                        (net >= 0 ? "+" : "") + Db.fmt(net, disp), net >= 0 ? GREEN : RED));
            }
            card.addView(tblBox);
        }
    }

    // Card 2: Expense Breakdown (Basic + Advanced + PDF/Excel)
    void populateExpCard(LinearLayout card, String disp) {
        long[] expRange = insRange == 0 ? new long[]{0L, Long.MAX_VALUE / 2}
                : (insRange == 2 ? new long[]{Db.monthRange(-2)[0], Db.monthRange(0)[1]} : Db.monthRange(0));
        String[] eaArgs = {"" + expRange[0], "" + expRange[1]};
        String[] pNames = {"All", "This Month", "Last 3 Months"};
        String sql = "SELECT COALESCE(c.name,'Uncategorised'),t.amount,t.currency FROM transactions t LEFT JOIN categories c ON c.id=t.category_id WHERE t.deleted=0 AND t.kind='EXPENSE' AND t.ts>=? AND t.ts<?";

        LinkedHashMap<String, StatAgg> stats = queryStats(sql, eaArgs, disp);
        long tot = 0; int totalTx = 0;
        for (StatAgg st : stats.values()) { tot += st.sum; totalTx += st.count; }
        List<Map.Entry<String, StatAgg>> es = new ArrayList<>(stats.entrySet());
        if (insListSort == 1) {
            Collections.sort(es, (x, y) -> Long.compare(x.getValue().sum, y.getValue().sum));
        } else if (insListSort == 2 || (insListSort == 0 && insAdv2 && insExpSort == 1)) {
            Collections.sort(es, (x, y) -> x.getKey().compareToIgnoreCase(y.getKey()));
        } else if (insListSort == 3) {
            Collections.sort(es, (x, y) -> y.getKey().compareToIgnoreCase(x.getKey()));
        } else if (insListSort == 4 || (insListSort == 0 && insAdv2 && insExpSort == 2)) {
            Collections.sort(es, (x, y) -> Integer.compare(y.getValue().count, x.getValue().count));
        } else if (insListSort == 5) {
            Collections.sort(es, (x, y) -> Integer.compare(x.getValue().count, y.getValue().count));
        } else {
            Collections.sort(es, (x, y) -> Long.compare(y.getValue().sum, x.getValue().sum));
        }

        final List<String[]> expTbl = new ArrayList<>();
        expTbl.add(new String[]{"Category", "Amount (" + disp + ")", "Share (%)", "Transactions", "Avg / Tx"});
        for (Map.Entry<String, StatAgg> e : es) {
            long s = e.getValue().sum; int cnt = e.getValue().count;
            expTbl.add(new String[]{e.getKey(), String.format(Locale.US, "%.2f", s / 100.0),
                    (tot > 0 ? (s * 100 / tot) : 0) + "%", "" + cnt, String.format(Locale.US, "%.2f", (cnt > 0 ? s / (100.0 * cnt) : 0.0))});
        }
        final ArrayList<String> foot = new ArrayList<>();
        foot.add("Period: " + pNames[insRange] + "   Total: " + Db.fmt(tot, disp) + "   Transactions: " + totalTx);

        card.addView(insCardHeader("Expense Breakdown (" + disp + ")", insAdv2,
                v -> { insAdv2 = !insAdv2; insSwapCard(card, () -> populateExpCard(card, disp)); },
                v -> startInsightsExport("Expense Breakdown · " + pNames[insRange], "Expense_Breakdown", expTbl, foot, false),
                v -> startInsightsExport("Expense Breakdown · " + pNames[insRange], "Expense_Breakdown", expTbl, foot, true)));

        LinearLayout pills = new LinearLayout(this);
        pills.setPadding(0, dp(2), 0, dp(8));
        for (int i = 0; i < 3; i++) {
            final int idx = i; boolean on = insRange == i;
            Button pb = btn(pNames[i], x -> { insRange = idx; insSwapCard(card, () -> populateExpCard(card, disp)); });
            pb.setMinHeight(dp(36)); pb.setMinimumHeight(dp(36)); pb.setTextSize(12);
            if (on) {
                GradientDrawable pg = rr(GREEN, 18);
                pb.setBackground(new InsetDrawable(pg, dp(3))); pb.setTextColor(0xFF0B1F1C);
            }
            pills.addView(pb, w1());
        }
        card.addView(pills);

        if (insAdv2) {
            LinearLayout sortRow = new LinearLayout(this);
            sortRow.setPadding(0, 0, 0, dp(6));
            String[] sOpts = {"Highest", "A–Z", "Most Tx"};
            for (int i = 0; i < 3; i++) {
                final int si = i;
                TextView ch = insChip("Sort: " + sOpts[i], GOLD, insExpSort == si, v -> {
                    insExpSort = si;
                    insSwapCard(card, () -> populateExpCard(card, disp));
                });
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2);
                cLp.setMargins(0, 0, dp(6), 0);
                sortRow.addView(ch, cLp);
            }
            card.addView(sortRow);
        }

        if (!es.isEmpty() && tot > 0) {
            int n = Math.min(es.size(), 8);
            int sz = es.size() > 8 ? 9 : n;
            long[] vals = new long[sz]; int[] cols = new int[sz]; String[] lbs = new String[sz]; long rest = 0;
            for (int i = 0; i < es.size(); i++) {
                if (i < 8) { vals[i] = es.get(i).getValue().sum; cols[i] = Charts.PALETTE[i % Charts.PALETTE.length]; lbs[i] = es.get(i).getKey(); }
                else rest += es.get(i).getValue().sum;
            }
            if (es.size() > 8) { vals[8] = rest; cols[8] = 0xFF8E9AAF; lbs[8] = "Other"; }
            card.addView(new Charts.Donut(this, vals, cols, lbs, "TOTAL", Db.fmt(tot, disp), TXT, DIM, CARD, v -> Db.fmt(v, disp)));
        }

        if (insAdv2 && !es.isEmpty()) {
            Map.Entry<String, StatAgg> top = es.get(0);
            int days = insRange == 1 ? Math.max(1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) : (insRange == 2 ? 90 : 30);
            LinearLayout advKpi = new LinearLayout(this);
            advKpi.setPadding(0, dp(4), 0, dp(6));
            advKpi.addView(kpiTile("Top Driver", top.getKey(), GOLD, (tot > 0 ? top.getValue().sum * 100 / tot : 0) + "% of spend"));
            advKpi.addView(kpiTile("Daily Burn Rate", Db.fmt(tot / days, disp) + "/d", RED, totalTx + " transactions"));
            card.addView(advKpi);
        }

        for (int i = 0; i < es.size(); i++) {
            Map.Entry<String, StatAgg> e = es.get(i);
            int col = i < 8 ? Charts.PALETTE[i % Charts.PALETTE.length] : 0xFF8E9AAF;
            long s = e.getValue().sum; int cnt = e.getValue().count;
            LinearLayout r = row("● " + e.getKey() + " (" + (tot > 0 ? s * 100 / tot : 0) + "%)", Db.fmt(s, disp), TXT);
            ((TextView) r.getChildAt(0)).setTextColor(col);
            card.addView(r);
            if (insAdv2) {
                card.addView(tv("   " + cnt + (cnt == 1 ? " tx" : " txs") + " · avg " + Db.fmt(cnt > 0 ? s / cnt : 0, disp), 11, DIM));
                card.addView(bar(s, tot, col));
            }
        }
        if (es.isEmpty()) card.addView(tv("No data for this period.", 13, DIM));
    }

    // Card 3: Net Savings Trend (Basic + Advanced + PDF/Excel)
    void populateLineCard(LinearLayout card, String disp) {
        int nMonths = insAdv3 ? insLineMonths : 6;
        String[] ml = new String[nMonths];
        long[] na = new long[nMonths], plotVals = new long[nMonths];
        SimpleDateFormat sf = new SimpleDateFormat(nMonths > 6 ? "MMM yy" : "MMM", Locale.getDefault());
        long cum = 0, bestNet = Long.MIN_VALUE;
        String bestM = "-";
        int posCount = 0;
        for (int i = 0; i < nMonths; i++) {
            long[] mr = Db.monthRange(i - (nMonths - 1));
            long[] t = db.totals(mr[0], mr[1], disp);
            ml[i] = sf.format(new Date(mr[0]));
            na[i] = t[0] - t[1];
            cum += na[i];
            plotVals[i] = (insAdv3 && insLineCumulative) ? cum : na[i];
            if (na[i] >= 0) posCount++;
            if (na[i] > bestNet) { bestNet = na[i]; bestM = ml[i]; }
        }
        long avgNet = cum / nMonths;

        final List<String[]> expTbl = new ArrayList<>();
        expTbl.add(new String[]{"Month", "Monthly Net (" + disp + ")", "Cumulative Net (" + disp + ")"});
        long rCum = 0;
        for (int i = 0; i < nMonths; i++) {
            rCum += na[i];
            expTbl.add(new String[]{ml[i], String.format(Locale.US, "%.2f", na[i] / 100.0), String.format(Locale.US, "%.2f", rCum / 100.0)});
        }
        final ArrayList<String> foot = new ArrayList<>();
        foot.add("Cumulative Net (" + nMonths + "M): " + Db.fmt(cum, disp) + "   Avg/Month: " + Db.fmt(avgNet, disp));

        card.addView(insCardHeader("Net Savings Trend (" + disp + ")", insAdv3,
                v -> { insAdv3 = !insAdv3; insSwapCard(card, () -> populateLineCard(card, disp)); },
                v -> startInsightsExport("Net Savings Trend (" + nMonths + "M)", "Net_Savings_Trend", expTbl, foot, false),
                v -> startInsightsExport("Net Savings Trend (" + nMonths + "M)", "Net_Savings_Trend", expTbl, foot, true)));

        if (insAdv3) {
            LinearLayout optRow = new LinearLayout(this);
            optRow.setPadding(0, 0, 0, dp(6));
            int[] opts = {3, 6, 12};
            for (int mOpt : opts) {
                TextView ch = insChip(mOpt + "M", GOLD, insLineMonths == mOpt, v -> {
                    insLineMonths = mOpt;
                    insSwapCard(card, () -> populateLineCard(card, disp));
                });
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2);
                cLp.setMargins(0, 0, dp(5), 0);
                optRow.addView(ch, cLp);
            }
            TextView modeCh = insChip(insLineCumulative ? "Cumulative" : "Monthly", CYAN, insLineCumulative, v -> {
                insLineCumulative = !insLineCumulative;
                insSwapCard(card, () -> populateLineCard(card, disp));
            });
            optRow.addView(modeCh);
            card.addView(optRow);
        }

        card.addView(new Charts.Line(this, ml, plotVals, GOLD, TXT, v -> Db.fmt(v, disp)));

        if (insAdv3) {
            LinearLayout k1 = new LinearLayout(this);
            k1.setPadding(0, dp(8), 0, 0);
            k1.addView(kpiTile("Cumulative Net", Db.fmt(cum, disp), cum >= 0 ? GREEN : RED, posCount + "/" + nMonths + " surplus months"));
            k1.addView(kpiTile("Avg Monthly Net", Db.fmt(avgNet, disp), avgNet >= 0 ? GREEN : RED, "Best: " + bestM + " (" + Db.fmt(bestNet, disp) + ")"));
            card.addView(k1);

            LinearLayout dBox = new LinearLayout(this);
            dBox.setOrientation(LinearLayout.VERTICAL);
            dBox.setPadding(0, dp(6), 0, 0);
            for (int i = nMonths - 1; i >= 0; i--) {
                String delta = i > 0 ? (" · Δ " + ((na[i] - na[i - 1]) >= 0 ? "+" : "") + Db.fmt(na[i] - na[i - 1], disp)) : "";
                dBox.addView(row(ml[i] + delta, (na[i] >= 0 ? "+" : "") + Db.fmt(na[i], disp), na[i] >= 0 ? GREEN : RED));
            }
            card.addView(dBox);
        }
    }

    // Card 4: Payment Methods (Basic + Advanced + PDF/Excel)
    void populatePayCard(LinearLayout card, String disp, long[] r) {
        String kindCond = insAdv4 ? (insPayMode == 1 ? "t.kind='INCOME'" : (insPayMode == 2 ? "t.kind<>'TRANSFER'" : "t.kind='EXPENSE'")) : "t.kind='EXPENSE'";
        String modeLbl = insAdv4 ? (insPayMode == 1 ? "income" : (insPayMode == 2 ? "all" : "expenses")) : "expenses";
        String sql = "SELECT CASE WHEN t.method LIKE 'Cash (%)' THEN 'Cash' ELSE COALESCE(t.method,'Other') END,t.amount,t.currency FROM transactions t WHERE t.deleted=0 AND " + kindCond + " AND t.ts>=? AND t.ts<?";
        String[] a = {"" + r[0], "" + r[1]};

        LinkedHashMap<String, StatAgg> stats = queryStats(sql, a, disp);
        long tot = 0;
        for (StatAgg st : stats.values()) { tot += st.sum; }
        List<Map.Entry<String, StatAgg>> es = new ArrayList<>(stats.entrySet());
        Collections.sort(es, (x, y) -> Long.compare(y.getValue().sum, x.getValue().sum));

        final List<String[]> expTbl = new ArrayList<>();
        expTbl.add(new String[]{"Payment Method", "Amount (" + disp + ")", "Share (%)", "Transactions", "Avg / Tx"});
        for (Map.Entry<String, StatAgg> e : es) {
            long s = e.getValue().sum; int cnt = e.getValue().count;
            expTbl.add(new String[]{e.getKey(), String.format(Locale.US, "%.2f", s / 100.0),
                    (tot > 0 ? (s * 100 / tot) : 0) + "%", "" + cnt, String.format(Locale.US, "%.2f", (cnt > 0 ? s / (100.0 * cnt) : 0.0))});
        }
        final ArrayList<String> foot = new ArrayList<>();
        foot.add("Period: " + insPeriodLabel() + "   Mode: " + modeLbl + "   Total: " + Db.fmt(tot, disp));

        card.addView(insCardHeader("Payment methods (" + modeLbl + ")", insAdv4,
                v -> { insAdv4 = !insAdv4; insSwapCard(card, () -> populatePayCard(card, disp, r)); },
                v -> startInsightsExport("Payment Methods (" + modeLbl + ")", "Payment_Methods", expTbl, foot, false),
                v -> startInsightsExport("Payment Methods (" + modeLbl + ")", "Payment_Methods", expTbl, foot, true)));

        if (insAdv4) {
            LinearLayout mRow = new LinearLayout(this);
            mRow.setPadding(0, 0, 0, dp(6));
            String[] mOpts = {"Expenses", "Income", "Both"};
            for (int i = 0; i < 3; i++) {
                final int mi = i;
                TextView ch = insChip(mOpts[i], CYAN, insPayMode == mi, v -> {
                    insPayMode = mi;
                    insSwapCard(card, () -> populatePayCard(card, disp, r));
                });
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2);
                cLp.setMargins(0, 0, dp(6), 0);
                mRow.addView(ch, cLp);
            }
            card.addView(mRow);
        }

        if (!es.isEmpty() && tot > 0) {
            int n = Math.min(es.size(), 8);
            int sz = es.size() > 8 ? 9 : n;
            long[] vals = new long[sz]; int[] cols = new int[sz]; String[] lbs = new String[sz]; long rest = 0;
            for (int i = 0; i < es.size(); i++) {
                if (i < 8) { vals[i] = es.get(i).getValue().sum; cols[i] = Charts.PALETTE[i % Charts.PALETTE.length]; lbs[i] = es.get(i).getKey(); }
                else rest += es.get(i).getValue().sum;
            }
            if (es.size() > 8) { vals[8] = rest; cols[8] = 0xFF8E9AAF; lbs[8] = "Other"; }
            card.addView(new Charts.Donut(this, vals, cols, lbs, "TOTAL", Db.fmt(tot, disp), TXT, DIM, CARD, v -> Db.fmt(v, disp)));
        }

        if (insAdv4 && !es.isEmpty()) {
            Map.Entry<String, StatAgg> top = es.get(0);
            Map.Entry<String, StatAgg> mostUsed = top;
            for (Map.Entry<String, StatAgg> e : es) if (e.getValue().count > mostUsed.getValue().count) mostUsed = e;
            LinearLayout advKpi = new LinearLayout(this);
            advKpi.setPadding(0, dp(4), 0, dp(6));
            advKpi.addView(kpiTile("Top Volume", top.getKey(), GREEN, Db.fmt(top.getValue().sum, disp)));
            advKpi.addView(kpiTile("Most Used", mostUsed.getKey(), CYAN, mostUsed.getValue().count + " transactions"));
            card.addView(advKpi);
        }

        for (int i = 0; i < es.size(); i++) {
            Map.Entry<String, StatAgg> e = es.get(i);
            int col = i < 8 ? Charts.PALETTE[i % Charts.PALETTE.length] : 0xFF8E9AAF;
            long s = e.getValue().sum; int cnt = e.getValue().count;
            LinearLayout rowV = row("● " + e.getKey() + " (" + (tot > 0 ? s * 100 / tot : 0) + "%)", Db.fmt(s, disp), TXT);
            ((TextView) rowV.getChildAt(0)).setTextColor(col);
            card.addView(rowV);
            if (insAdv4) {
                card.addView(tv("   " + cnt + (cnt == 1 ? " tx" : " txs") + " · avg " + Db.fmt(cnt > 0 ? s / cnt : 0, disp), 11, DIM));
                card.addView(bar(s, tot, col));
            }
        }
        if (es.isEmpty()) card.addView(tv("No data for this period.", 13, DIM));
    }

    LinearLayout insEmptyState(String msg) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(16), dp(68), dp(16), dp(68));
        TextView t1 = tv(msg, 14, TXT);
        t1.setTypeface(medium());
        t1.setGravity(Gravity.CENTER);
        TextView t2 = tv("Add a transaction or change the period filter above.", 12, DIM);
        t2.setGravity(Gravity.CENTER);
        t2.setPadding(0, dp(6), 0, 0);
        box.addView(t1);
        box.addView(t2);
        return box;
    }

    static class InsBuckets {
        long[] starts, ends;
        String[] labels;
    }

    InsBuckets insPeriodBuckets(long[] r) {
        InsBuckets b = new InsBuckets();
        if (insPeriod == 0) {
            b.starts = new long[6]; b.ends = new long[6];
            b.labels = new String[]{"12 am", "4 am", "8 am", "12 pm", "4 pm", "8 pm"};
            long step = (r[1] - r[0]) / 6L;
            for (int i = 0; i < 6; i++) {
                b.starts[i] = r[0] + i * step;
                b.ends[i] = (i == 5) ? r[1] : (r[0] + (i + 1) * step);
            }
        } else if (insPeriod == 1) {
            b.starts = new long[7]; b.ends = new long[7];
            b.labels = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            long step = (r[1] - r[0]) / 7L;
            for (int i = 0; i < 7; i++) {
                b.starts[i] = r[0] + i * step;
                b.ends[i] = (i == 6) ? r[1] : (r[0] + (i + 1) * step);
            }
        } else if (insPeriod == 2 || insPeriod == 3) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(r[0]);
            int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            int nW = maxDays > 28 ? 5 : 4;
            b.starts = new long[nW]; b.ends = new long[nW]; b.labels = new String[nW];
            for (int i = 0; i < nW; i++) {
                int dStart = i * 7 + 1;
                Calendar cs = Calendar.getInstance();
                cs.setTimeInMillis(r[0]);
                cs.set(Calendar.DAY_OF_MONTH, Math.min(maxDays, dStart));
                b.starts[i] = cs.getTimeInMillis();
                if (i == nW - 1) {
                    b.ends[i] = r[1];
                } else {
                    Calendar ce = Calendar.getInstance();
                    ce.setTimeInMillis(r[0]);
                    ce.set(Calendar.DAY_OF_MONTH, Math.min(maxDays + 1, (i + 1) * 7 + 1));
                    b.ends[i] = Math.min(r[1], ce.getTimeInMillis());
                }
                b.labels[i] = "W" + (i + 1);
            }
        } else if (insPeriod == 4) {
            b.starts = new long[12]; b.ends = new long[12]; b.labels = new String[12];
            SimpleDateFormat sf = new SimpleDateFormat("MMM", Locale.getDefault());
            for (int i = 0; i < 12; i++) {
                Calendar cs = Calendar.getInstance();
                cs.setTimeInMillis(r[0]);
                cs.set(Calendar.MONTH, i);
                cs.set(Calendar.DAY_OF_MONTH, 1);
                b.starts[i] = cs.getTimeInMillis();
                cs.add(Calendar.MONTH, 1);
                b.ends[i] = cs.getTimeInMillis();
                b.labels[i] = sf.format(new Date(b.starts[i]));
            }
        } else {
            long span = Math.max(86400000L, r[1] - r[0]);
            int n = span <= 7L * 86400000L ? (int) Math.max(2, Math.min(7, span / 86400000L)) : 6;
            b.starts = new long[n]; b.ends = new long[n]; b.labels = new String[n];
            SimpleDateFormat sf = new SimpleDateFormat(span <= 35L * 86400000L ? "d MMM" : "MMM", Locale.getDefault());
            long step = span / n;
            for (int i = 0; i < n; i++) {
                b.starts[i] = r[0] + i * step;
                b.ends[i] = (i == n - 1) ? r[1] : (r[0] + (i + 1) * step);
                b.labels[i] = sf.format(new Date(b.starts[i]));
            }
        }
        return b;
    }

    void populateInsightDetails(LinearLayout c6, String disp, long[] r) {
        c6.removeAllViews();
        String[] a = {"" + r[0], "" + r[1]};
        if (insTab == 0) {
            TextView h = tv("Cash Flow Breakdown", 14, TXT); h.setTypeface(medium());
            c6.addView(h);
            TextView def = tv("Compares total money received (Income) against money spent (Expenses) and your remaining Net surplus for this period.", 12, DIM);
            def.setPadding(0, dp(3), 0, dp(8));
            c6.addView(def);

            long[] tot = db.totals(r[0], r[1], disp);
            long net = tot[0] - tot[1];
            LinearLayout rInc = row("Income · Inflows & refunds", Db.fmt(tot[0], disp), GREEN);
            LinearLayout rExp = row("Expenses · Purchases & bills", Db.fmt(tot[1], disp), RED);
            LinearLayout rNet = row("Net · Retained surplus/deficit", (net >= 0 ? "+" : "") + Db.fmt(net, disp), net >= 0 ? GREEN : RED);
            c6.addView(rInc); c6.addView(rExp); c6.addView(rNet);

            TextView origH = tv("By original currency (not converted)", 11, DIM);
            origH.setPadding(0, dp(8), 0, dp(2));
            c6.addView(origH);
            Cursor cc = db.getReadableDatabase().rawQuery("SELECT currency,kind,SUM(amount) FROM transactions WHERE deleted=0 AND kind<>'TRANSFER' AND ts>=? AND ts<? GROUP BY currency,kind ORDER BY currency,kind", a);
            while (cc.moveToNext()) {
                boolean inc = cc.getString(1).equals("INCOME");
                c6.addView(row(cc.getString(0) + (inc ? " income" : " expenses"), Db.fmt(cc.getLong(2), cc.getString(0)), inc ? GREEN : RED));
            }
            if (cc.getCount() == 0) c6.addView(tv("No entries in this period.", 12, DIM));
            cc.close();
        } else if (insTab == 1) {
            TextView h = tv("Expense Categories Explained", 14, TXT); h.setTypeface(medium());
            c6.addView(h);
            TextView def = tv("Groups all expense entries by category so you can spot top spending drivers. New categories appear here automatically.", 12, DIM);
            def.setPadding(0, dp(3), 0, dp(8));
            c6.addView(def);

            String sql = "SELECT COALESCE(c.name,'Uncategorised'),t.amount,t.currency FROM transactions t LEFT JOIN categories c ON c.id=t.category_id WHERE t.deleted=0 AND t.kind='EXPENSE' AND t.ts>=? AND t.ts<?";
            LinkedHashMap<String, StatAgg> stats = queryStats(sql, a, disp);
            long tot = 0;
            for (StatAgg st : stats.values()) tot += st.sum;
            List<Map.Entry<String, StatAgg>> es = new ArrayList<>(stats.entrySet());
            Collections.sort(es, (x, y) -> Long.compare(y.getValue().sum, x.getValue().sum));
            for (Map.Entry<String, StatAgg> e : es) {
                long s = e.getValue().sum; int cnt = e.getValue().count;
                long pct = tot > 0 ? (s * 100 / tot) : 0;
                c6.addView(row(e.getKey() + " (" + cnt + (cnt == 1 ? " tx" : " txs") + " · " + pct + "%)", Db.fmt(s, disp), RED));
            }
            if (es.isEmpty()) c6.addView(tv("No expense entries in this period.", 12, DIM));
        } else if (insTab == 2) {
            TextView h = tv("Net Trend Explained", 14, TXT); h.setTypeface(medium());
            c6.addView(h);
            TextView def = tv("Tracks your period-by-period Net (Income − Expenses) alongside your running Cumulative balance over time.", 12, DIM);
            def.setPadding(0, dp(3), 0, dp(8));
            c6.addView(def);

            long[] tot = db.totals(r[0], r[1], disp);
            long net = tot[0] - tot[1];
            long rate = tot[0] > 0 ? (net * 100 / tot[0]) : 0;
            Cursor cc = db.getReadableDatabase().rawQuery("SELECT SUM(CASE WHEN kind='INCOME' THEN 1 ELSE 0 END), SUM(CASE WHEN kind='EXPENSE' THEN 1 ELSE 0 END) FROM transactions WHERE deleted=0 AND kind<>'TRANSFER' AND ts>=? AND ts<?", a);
            int incCnt = 0, expCnt = 0;
            if (cc.moveToFirst()) { incCnt = cc.getInt(0); expCnt = cc.getInt(1); }
            cc.close();
            c6.addView(row("Period Net (Income − Expenses)", (net >= 0 ? "+" : "") + Db.fmt(net, disp), net >= 0 ? GREEN : RED));
            c6.addView(row("Savings Rate", rate + "%", rate >= 0 ? GREEN : RED));
            c6.addView(row("Transactions", incCnt + " income · " + expCnt + " expense", CYAN));
        } else {
            TextView h = tv("Mode Of Payment Explained", 14, TXT); h.setTypeface(medium());
            c6.addView(h);
            TextView def = tv("Splits spending across payment rails (Cash, UPI, Card, Bank transfer, etc.). New payment modes appear automatically.", 12, DIM);
            def.setPadding(0, dp(3), 0, dp(8));
            c6.addView(def);

            String sql = "SELECT CASE WHEN t.method LIKE 'Cash (%)' THEN 'Cash' ELSE COALESCE(t.method,'Other') END,t.amount,t.currency FROM transactions t WHERE t.deleted=0 AND t.kind='EXPENSE' AND t.ts>=? AND t.ts<?";
            LinkedHashMap<String, StatAgg> stats = queryStats(sql, a, disp);
            long tot = 0;
            for (StatAgg st : stats.values()) tot += st.sum;
            List<Map.Entry<String, StatAgg>> es = new ArrayList<>(stats.entrySet());
            Collections.sort(es, (x, y) -> Long.compare(y.getValue().sum, x.getValue().sum));
            for (Map.Entry<String, StatAgg> e : es) {
                long s = e.getValue().sum; int cnt = e.getValue().count;
                long pct = tot > 0 ? (s * 100 / tot) : 0;
                c6.addView(row(e.getKey() + " (" + cnt + (cnt == 1 ? " tx" : " txs") + " · " + pct + "%)", Db.fmt(s, disp), 0xFFE879F9));
            }
            if (es.isEmpty()) c6.addView(tv("No payment records in this period.", 12, DIM));
        }
    }

    void insSwitchGraph(LinearLayout host, int newTab, String disp, long[] r) {
        if (insTab == newTab) return;
        final int dir = newTab > insTab ? 1 : -1;
        insTab = newTab;
        host.animate().alpha(0f).scaleX(0.95f).scaleY(0.95f).translationX(-dir * dp(24))
                .setDuration(150).setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(() -> {
                    host.removeAllViews();
                    populateUnifiedGraph(host, disp, r);
                    if (activeInsDetailCard != null) {
                        insSwapCard(activeInsDetailCard, () -> populateInsightDetails(activeInsDetailCard, disp, r));
                    }
                    host.setTranslationX(dir * dp(24));
                    host.setScaleX(0.95f);
                    host.setScaleY(0.95f);
                    android.view.ViewPropertyAnimator inv = host.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f)
                            .setDuration(NEO3 ? SL_DUR_MED : 240).setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(2f));
                    if (RELIEF2) {
                        inv.setUpdateListener(a -> { ReliefHost h = findReliefHostForView(host); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
                        inv.withEndAction(() -> { ReliefHost h = findReliefHostForView(host); if (h != null) h.invalidateReliefHost(); else if (body != null) body.invalidate(); });
                    }
                    inv.start();
                }).start();
    }

    void populateUnifiedGraph(LinearLayout card, String disp, long[] r) {
        activeBar3D = null;
        String[] modeNames = {"Cash Flow", "Expenses", "Net Trend", "Mode Of Payment"};
        String[] titles = {
                "Cash Flow (" + disp + ")",
                "Expenses (" + disp + ")",
                "Net Trend (" + disp + ")",
                "Mode Of Payment (" + disp + ")"
        };

        // Build active insight export table & footer
        final List<String[]> expTbl = new ArrayList<>();
        final ArrayList<String> foot = new ArrayList<>();
        String sheetName = (insTab == 3 ? "Mode_Of_Payment" : modeNames[insTab].replace(" ", "_"));

        final InsBuckets pbuckets = (insTab == 0 || insTab == 2) ? insPeriodBuckets(r) : null;
        if (insTab == 0) {
            int nM = pbuckets.labels.length;
            expTbl.add(new String[]{"Period", "Income (" + disp + ")", "Expenses (" + disp + ")", "Net (" + disp + ")", "Savings Rate"});
            long sInc = 0, sExp = 0;
            for (int i = 0; i < nM; i++) {
                long[] t = db.totals(pbuckets.starts[i], pbuckets.ends[i], disp);
                long net = t[0] - t[1]; sInc += t[0]; sExp += t[1];
                expTbl.add(new String[]{pbuckets.labels[i], String.format(Locale.US, "%.2f", t[0] / 100.0),
                        String.format(Locale.US, "%.2f", t[1] / 100.0), String.format(Locale.US, "%.2f", net / 100.0),
                        (t[0] > 0 ? (net * 100 / t[0]) : 0) + "%"});
            }
            foot.add("Period: " + insPeriodLabel() + "   Total Income: " + Db.fmt(sInc, disp) + "   Total Expenses: " + Db.fmt(sExp, disp));
        } else if (insTab == 2) {
            int nM = pbuckets.labels.length;
            expTbl.add(new String[]{"Period", "Net (" + disp + ")", "Cumulative Net (" + disp + ")"});
            long cum = 0;
            for (int i = 0; i < nM; i++) {
                long[] t = db.totals(pbuckets.starts[i], pbuckets.ends[i], disp);
                long net = t[0] - t[1]; cum += net;
                expTbl.add(new String[]{pbuckets.labels[i], String.format(Locale.US, "%.2f", net / 100.0), String.format(Locale.US, "%.2f", cum / 100.0)});
            }
            foot.add("Period: " + insPeriodLabel() + "   Cumulative Net: " + Db.fmt(cum, disp));
        }

        // Top Header with PDF, XLS, and Basic/Advanced toggle
        final String fSheet = sheetName;
        card.addView(insCardHeader(titles[insTab], false, null,
                v -> startInsightsExport(titles[insTab], fSheet, expTbl, foot, false),
                v -> startInsightsExport(titles[insTab], fSheet, expTbl, foot, true)));

        // Interactive 4-Insight Mode Dock
        android.widget.HorizontalScrollView dockScroll = new android.widget.HorizontalScrollView(this) {
            @Override public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return super.onInterceptTouchEvent(ev);
            }
            @Override public boolean onTouchEvent(MotionEvent ev) {
                if (getParent() != null) {
                    int a = ev.getActionMasked();
                    if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                }
                return super.onTouchEvent(ev);
            }
        };
        activeDockScroll = dockScroll;
        dockScroll.setHorizontalScrollBarEnabled(false);
        dockScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        dockScroll.setFillViewport(true);
        dockScroll.setPadding(dp(NEO3 ? 5 : (RELIEF2 ? 4 : (neo() ? 6 : 4))), dp(neo() ? 5 : 4), dp(NEO3 ? 5 : (RELIEF2 ? 4 : (neo() ? 6 : 4))), dp(neo() ? 5 : 4));
        if (neo()) {
            dockScroll.setClipChildren(!NEO3);
            dockScroll.setClipToPadding(!NEO3);
            dockScroll.setBackground(neoInset(18, true));
        } else {
            GradientDrawable dockBg = new GradientDrawable();
            dockBg.setCornerRadius(dp(18));
            dockBg.setColor(LIGHT ? 0xFFEDE9FE : 0x44000000);
            dockBg.setStroke(Math.max(1, dp(1)), STROKE);
            dockScroll.setBackground(dockBg);
        }
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(-1, -2);
        dLp.setMargins(0, dp(NEO3 ? 6 : 2), 0, dp(NEO3 ? 14 : 10));
        dockScroll.setLayoutParams(dLp);
        if (NEO3) { dockScroll.setMinimumHeight(dp(44)); }

        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER_VERTICAL);
        if (neo()) { dock.setClipChildren(!NEO3); dock.setClipToPadding(!NEO3); }

        int[] dockCols = {GREEN, GOLD, CYAN, 0xFFE879F9};
        float[] slDockWeights = {1.05f, 0.96f, 1.02f, 1.48f};
        View[] tabViews = new View[4];
        for (int i = 0; i < 4; i++) {
            final int mi = i;
            boolean sel = (insTab == i);
            int txtCol = NEO3 ? (sel ? (LIGHT ? 0xFF2E46BD : 0xFFB5C2FF) : DIM)
                    : (RELIEF ? (sel ? TXT : DIM) : (sel ? ((neo() || LIGHT) ? 0xFFFFFFFF : 0xFF07111A) : (neo() ? tint(TXT, 0xC8) : DIM)));
            // Soft Relief 2 / Soft Ledger: proportional weights keep all 4 tabs inside the trough at uniform readable size.
            TextView tabTv = RELIEF2 ? new AutoFitTextView(modeNames[i], 11f, txtCol) : tv(modeNames[i], 11, txtCol);
            tabTv.setTextSize(NEO3 ? 11f : (RELIEF2 ? 11f : 11.5f));
            tabTv.setTypeface(NEO3 ? (sel ? AppFont.display(this, AppFont.BOLD) : AppFont.body(this, AppFont.MEDIUM)) : (sel ? fontBold() : medium()));
            tabTv.setGravity(Gravity.CENTER);
            tabTv.setSingleLine(true);
            tabTv.setMaxLines(1);
            tabTv.setIncludeFontPadding(false);
            // Soft Ledger: shrink long labels (e.g. "Mode Of Payment") to fit their tab instead of spilling out of the trough.
            if (NEO3 && android.os.Build.VERSION.SDK_INT >= 26) tabTv.setAutoSizeTextTypeUniformWithConfiguration(8, 11, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
            tabTv.setPadding(dp(NEO3 ? 4 : (RELIEF2 ? 3 : (RELIEF ? 13 : 11))), dp(RELIEF ? 10 : 8), dp(NEO3 ? 4 : (RELIEF2 ? 3 : (RELIEF ? 13 : 11))), dp(RELIEF ? 10 : 8));
            if (neo() && !RELIEF) {
                tabTv.setShadowLayer(dpf(sel ? 1.5f : 1.0f), 0f, dpf(sel ? 1.0f : 0.7f),
                        sel ? 0x55000000 : (LIGHT ? 0xCCFFFFFF : 0x77000000));
            }
            if (sel) {
                if (NEO3) {
                    GradientDrawable sb = new GradientDrawable();
                    sb.setCornerRadius(dp(13));
                    sb.setColor(CARD2);
                    sb.setStroke(Math.max(1, dp(1)), LIGHT ? 0x22FFFFFF : 0x26FFFFFF);
                    tabTv.setBackground(sb);
                } else if (RELIEF) {
                    tabTv.setBackground(neoRaisedTier(14, 1));
                } else {
                    GradientDrawable sb = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                            neo() ? new int[]{blendOpaque(dockCols[i], 0xFFFFFFFF, 0.16f, 0xFF), dockCols[i]} : new int[]{dockCols[i], dockCols[i]});
                    sb.setCornerRadius(dp(14));
                    if (neo()) sb.setStroke(Math.max(1, dp(1)), 0x55FFFFFF);
                    tabTv.setBackground(sb);
                    if (neo()) shadow(tabTv, 3, tint(dockCols[i], 0x88));
                }
            }
            press(tabTv);
            tabTv.setOnClickListener(v -> insSwitchGraph(card, mi, disp, r));
            LinearLayout.LayoutParams tTabLp = RELIEF2
                    ? new LinearLayout.LayoutParams(0, -2, NEO3 ? slDockWeights[i] : 1f)
                    : new LinearLayout.LayoutParams(-2, -2);
            tTabLp.setMargins(dp(NEO3 ? 2 : (RELIEF2 ? 1 : (i == 0 ? 0 : 2))), 0, dp(NEO3 ? 2 : (RELIEF2 ? 1 : (i == 3 ? 0 : 2))), 0);
            tabViews[i] = tabTv;
            dock.addView(tabTv, tTabLp);
        }
        dockScroll.addView(dock, new android.widget.FrameLayout.LayoutParams(RELIEF2 ? -1 : -2, -2));
        final View selTabView = tabViews[insTab];
        if (!RELIEF2) dockScroll.post(() -> {
            if (selTabView != null) {
                int targetX = selTabView.getLeft() - (dockScroll.getWidth() - selTabView.getWidth()) / 2;
                dockScroll.scrollTo(Math.max(0, targetX), 0);
            }
        });
        card.addView(dockScroll);



        // Render active insight inside the single unified graph stage
        if (insTab == 0) {
            int nM = pbuckets.labels.length;
            long[][] mt = new long[nM][]; String[] ml = pbuckets.labels;
            long[] ia = new long[nM], ea = new long[nM], netArr = new long[nM];
            long sumInc = 0, sumExp = 0, peakExp = -1, bestSurplus = Long.MIN_VALUE;
            String peakMonth = "-", bestMonth = "-";
            for (int i = 0; i < nM; i++) {
                mt[i] = db.totals(pbuckets.starts[i], pbuckets.ends[i], disp);
                ia[i] = mt[i][0]; ea[i] = mt[i][1]; netArr[i] = ia[i] - ea[i];
                sumInc += ia[i]; sumExp += ea[i];
                if (ea[i] > peakExp) { peakExp = ea[i]; peakMonth = ml[i]; }
                if (ia[i] - ea[i] > bestSurplus) { bestSurplus = ia[i] - ea[i]; bestMonth = ml[i]; }
            }
            if (insAdvUnified) {
                LinearLayout rangeRow = new LinearLayout(this); rangeRow.setPadding(0, 0, 0, dp(6));
                for (int mOpt : new int[]{3, 6, 12}) {
                    TextView ch = insChip(mOpt + " Months", GREEN, insBarMonths == mOpt, v -> {
                        insBarMonths = mOpt; insSwapCard(card, () -> populateUnifiedGraph(card, disp, r));
                    });
                    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2); cLp.setMargins(0, 0, dp(6), 0);
                    rangeRow.addView(ch, cLp);
                }
                card.addView(rangeRow);
            }
            long[] curPeriodTot = db.totals(r[0], r[1], disp);
            String pLbl = insPeriodLabel();
            LinearLayout leg = new LinearLayout(this); leg.setPadding(0, dp(2), 0, dp(8));
            leg.addView(kpiTile("Income (" + pLbl + ")", Db.fmt(curPeriodTot[0], disp), GREEN, null));
            leg.addView(kpiTile("Expenses (" + pLbl + ")", Db.fmt(curPeriodTot[1], disp), RED, null));
            card.addView(leg);
            if (sumInc == 0 && sumExp == 0) {
                card.addView(insEmptyState("No cash flow data for this period."));
            } else {
                Charts.Bar3D b3 = new Charts.Bar3D(this, ml, new String[]{"Income", "Expenses", "Net"}, new long[][]{ia, ea, netArr}, new int[]{GREEN, RED, CYAN}, TXT, v -> Db.fmt(v, disp));
                activeBar3D = b3;
                card.addView(b3);
                insAnimateChartView(b3);
            }

            if (insAdvUnified) {
                long avgInc = sumInc / nM, avgExp = sumExp / nM, rate = sumInc > 0 ? ((sumInc - sumExp) * 100 / sumInc) : 0;
                LinearLayout a1 = new LinearLayout(this); a1.setPadding(0, dp(8), 0, 0);
                a1.addView(kpiTile("Avg Monthly Income", Db.fmt(avgInc, disp), GREEN, nM + "-month avg"));
                a1.addView(kpiTile("Avg Monthly Expense", Db.fmt(avgExp, disp), RED, "Peak: " + peakMonth));
                card.addView(a1);
                LinearLayout a2 = new LinearLayout(this);
                a2.addView(kpiTile("Savings Rate", rate + "%", rate >= 0 ? GREEN : RED, "Across " + nM + " months"));
                a2.addView(kpiTile("Best Surplus", bestMonth, bestSurplus >= 0 ? GREEN : RED, Db.fmt(bestSurplus, disp)));
                card.addView(a2);
                for (int i = nM - 1; i >= 0; i--) {
                    long net = ia[i] - ea[i];
                    card.addView(row(ml[i] + "  (In " + Db.fmt(ia[i], disp) + " · Out " + Db.fmt(ea[i], disp) + ")",
                            (net >= 0 ? "+" : "") + Db.fmt(net, disp), net >= 0 ? GREEN : RED));
                }
            }
        } else if (insTab == 1 || insTab == 3) {
            boolean isExp = (insTab == 1);
            String sql;
            String[] qArgs;
            String periodLbl;
            if (isExp) {
                qArgs = new String[]{"" + r[0], "" + r[1]};
                String expKind = "EXPENSE";
                sql = "SELECT COALESCE(c.name,'Uncategorised'),t.amount,t.currency FROM transactions t LEFT JOIN categories c ON c.id=t.category_id WHERE t.deleted=0 AND t.kind='" + expKind + "' AND t.ts>=? AND t.ts<?";
                periodLbl = insPeriodLabel();
                if (insAdvUnified) {
                    LinearLayout sortRow = new LinearLayout(this); sortRow.setPadding(0, 0, 0, dp(6));
                    String[] sOpts = {"Highest", "A–Z", "Most Tx"};
                    for (int i = 0; i < 3; i++) {
                        final int si = i;
                        TextView ch = insChip("Sort: " + sOpts[i], GOLD, insExpSort == si, v -> {
                            insExpSort = si; insSwapCard(card, () -> populateUnifiedGraph(card, disp, r));
                        });
                        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2); cLp.setMargins(0, 0, dp(6), 0);
                        sortRow.addView(ch, cLp);
                    }
                    card.addView(sortRow);
                }
            } else {
                String kindCond = insAdvUnified ? (insPayMode == 1 ? "t.kind='INCOME'" : (insPayMode == 2 ? "t.kind<>'TRANSFER'" : "t.kind='EXPENSE'")) : "t.kind='EXPENSE'";
                sql = "SELECT CASE WHEN t.method LIKE 'Cash (%)' THEN 'Cash' ELSE COALESCE(t.method,'Other') END,t.amount,t.currency FROM transactions t WHERE t.deleted=0 AND " + kindCond + " AND t.ts>=? AND t.ts<?";
                qArgs = new String[]{"" + r[0], "" + r[1]};
                periodLbl = insPeriodLabel();
                if (insAdvUnified) {
                    LinearLayout mRow = new LinearLayout(this); mRow.setPadding(0, 0, 0, dp(6));
                    String[] mOpts = {"Expenses", "Income", "Both"};
                    for (int i = 0; i < 3; i++) {
                        final int mi = i;
                        TextView ch = insChip(mOpts[i], 0xFFE879F9, insPayMode == mi, v -> {
                            insPayMode = mi; insSwapCard(card, () -> populateUnifiedGraph(card, disp, r));
                        });
                        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2); cLp.setMargins(0, 0, dp(6), 0);
                        mRow.addView(ch, cLp);
                    }
                    card.addView(mRow);
                }
            }

            LinkedHashMap<String, StatAgg> stats = queryStats(sql, qArgs, disp);
            long tot = 0; int totalTx = 0;
            for (StatAgg st : stats.values()) { tot += st.sum; totalTx += st.count; }
            List<Map.Entry<String, StatAgg>> es = new ArrayList<>(stats.entrySet());
            if (isExp && insAdvUnified && insExpSort == 1) Collections.sort(es, (x, y) -> x.getKey().compareToIgnoreCase(y.getKey()));
            else if (isExp && insAdvUnified && insExpSort == 2) Collections.sort(es, (x, y) -> Integer.compare(y.getValue().count, x.getValue().count));
            else Collections.sort(es, (x, y) -> Long.compare(y.getValue().sum, x.getValue().sum));

            expTbl.add(new String[]{isExp ? "Category" : "Method", "Amount (" + disp + ")", "Share (%)", "Transactions", "Avg / Tx"});
            for (Map.Entry<String, StatAgg> e : es) {
                long s = e.getValue().sum; int cnt = e.getValue().count;
                expTbl.add(new String[]{e.getKey(), String.format(Locale.US, "%.2f", s / 100.0),
                        (tot > 0 ? (s * 100 / tot) : 0) + "%", "" + cnt, String.format(Locale.US, "%.2f", (cnt > 0 ? s / (100.0 * cnt) : 0.0))});
            }
            foot.add("Period: " + periodLbl + "   Total: " + Db.fmt(tot, disp) + "   Transactions: " + totalTx);

            Charts.Donut donut = null;
            final ChartDataEngine.Dataset chartData = ChartDataEngine.fromStats(es, Charts.PALETTE, disp, v -> Db.fmt(v, disp));
            if (!chartData.isEmpty()) {
                final FrameLayout chartSlot = new FrameLayout(this);
                card.addView(chartSlot, new LinearLayout.LayoutParams(-1, dp(430)));
                activeChartArea = chartSlot;

                final Charts.Bar3D b3 = new Charts.Bar3D(this, chartData.labels,
                        new String[]{isExp ? "Spend" : "Volume"},
                        new long[][]{chartData.values}, chartData.colors, TXT, v -> Db.fmt(v, disp));
                chartSlot.addView(b3, new FrameLayout.LayoutParams(-1, dp(430)));
                activeBar3D = b3;
                insAnimateChartView(b3);
            }

            if (insAdvUnified && !es.isEmpty()) {
                Map.Entry<String, StatAgg> top = es.get(0);
                LinearLayout advKpi = new LinearLayout(this); advKpi.setPadding(0, dp(4), 0, dp(6));
                if (isExp) {
                    int days = insRange == 1 ? Math.max(1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) : (insRange == 2 ? 90 : 30);
                    advKpi.addView(kpiTile("Top Driver", top.getKey(), GOLD, (tot > 0 ? top.getValue().sum * 100 / tot : 0) + "% of spend"));
                    advKpi.addView(kpiTile("Daily Burn Rate", Db.fmt(tot / days, disp) + "/d", RED, totalTx + " transactions"));
                } else {
                    Map.Entry<String, StatAgg> mostUsed = top;
                    for (Map.Entry<String, StatAgg> e : es) if (e.getValue().count > mostUsed.getValue().count) mostUsed = e;
                    advKpi.addView(kpiTile("Top Volume", top.getKey(), GREEN, Db.fmt(top.getValue().sum, disp)));
                    advKpi.addView(kpiTile("Most Used", mostUsed.getKey(), CYAN, mostUsed.getValue().count + " transactions"));
                }
                card.addView(advKpi);
            }

            final Charts.Donut fDonut = donut;
            for (int i = 0; i < es.size(); i++) {
                final int sliceIdx = i < 8 ? i : 8;
                Map.Entry<String, StatAgg> e = es.get(i);
                int col = i < 8 ? Charts.PALETTE[i % Charts.PALETTE.length] : 0xFF8E9AAF;
                long s = e.getValue().sum; int cnt = e.getValue().count;
                LinearLayout rowV = row("● " + e.getKey() + " (" + (tot > 0 ? s * 100 / tot : 0) + "%)", Db.fmt(s, disp), TXT);
                ((TextView) rowV.getChildAt(0)).setTextColor(col);
                rowV.setOnClickListener(v -> {
                    if (fDonut != null) fDonut.selectIndex(sliceIdx);
                });
                card.addView(rowV);
                if (insAdvUnified) {
                    card.addView(tv("   " + cnt + (cnt == 1 ? " tx" : " txs") + " · avg " + Db.fmt(cnt > 0 ? s / cnt : 0, disp), 11, DIM));
                    card.addView(bar(s, tot, col));
                }
            }
            if (isExp && !neo() && !es.isEmpty() && tot > 0) {
                int pieN = Math.min(es.size(), 8); int pieSz = es.size() > 8 ? 9 : pieN;
                long[] pieV = new long[pieSz]; int[] pieC = new int[pieSz]; String[] pieL = new String[pieSz]; long pieRest = 0, piePos = 0;
                for (int i = 0; i < es.size(); i++) {
                    if (i < 8) { pieV[i] = es.get(i).getValue().sum; pieC[i] = Charts.PALETTE[i % Charts.PALETTE.length]; pieL[i] = es.get(i).getKey(); }
                    else pieRest += es.get(i).getValue().sum;
                }
                if (es.size() > 8) { pieV[8] = pieRest; pieC[8] = 0xFF8E9AAF; pieL[8] = "Other"; }
                for (long px : pieV) if (px > 0) piePos += px;
                if (piePos > 0) {
                    TextView pieTitle = tv("Expense Breakdown \u2014 Pie Chart", 15, TXT); pieTitle.setTypeface(medium()); pieTitle.setPadding(0, dp(RELIEF ? 8 : 16), 0, dp(4));
                    card.addView(pieTitle);
                    final Charts.Pie pieChart = new Charts.Pie(this, pieV, pieC, pieL, TXT, DIM, CARD, pv -> Db.fmt(pv, disp));
                    card.addView(pieChart);
                    for (int i = 0; i < pieSz; i++) {
                        if (pieV[i] <= 0) continue;
                        final int pieIdx = i;
                        LinearLayout pieRow = row("\u25CF " + pieL[i] + " (" + String.format(Locale.US, "%.1f", 100.0 * pieV[i] / piePos) + "%)", Db.fmt(pieV[i], disp), TXT);
                        ((TextView) pieRow.getChildAt(0)).setTextColor(pieC[i]);
                        pieRow.setOnClickListener(pv -> pieChart.selectIndex(pieIdx));
                        card.addView(pieRow);
                    }
                }
            }
            if (es.isEmpty()) card.addView(insEmptyState("No data for this period."));
        } else {
            int nM = pbuckets.labels.length;
            String[] ml = pbuckets.labels; long[] na = new long[nM], cumArr = new long[nM], plotVals = new long[nM];
            long cum = 0, bestNet = Long.MIN_VALUE; String bestM = "-"; int posCount = 0; boolean hasNetData = false;
            for (int i = 0; i < nM; i++) {
                long[] t = db.totals(pbuckets.starts[i], pbuckets.ends[i], disp);
                if (t[0] != 0 || t[1] != 0) hasNetData = true;
                na[i] = t[0] - t[1]; cum += na[i]; cumArr[i] = cum;
                plotVals[i] = (insAdvUnified && insLineCumulative) ? cum : na[i];
                if (na[i] >= 0) posCount++;
                if (na[i] > bestNet) { bestNet = na[i]; bestM = ml[i]; }
            }
            if (insAdvUnified) {
                LinearLayout optRow = new LinearLayout(this); optRow.setPadding(0, 0, 0, dp(6));
                for (int mOpt : new int[]{3, 6, 12}) {
                    TextView ch = insChip(mOpt + "M", GOLD, insLineMonths == mOpt, v -> {
                        insLineMonths = mOpt; insSwapCard(card, () -> populateUnifiedGraph(card, disp, r));
                    });
                    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-2, -2); cLp.setMargins(0, 0, dp(5), 0);
                    optRow.addView(ch, cLp);
                }
                optRow.addView(insChip(insLineCumulative ? "Cumulative" : "Monthly", CYAN, insLineCumulative, v -> {
                    insLineCumulative = !insLineCumulative; insSwapCard(card, () -> populateUnifiedGraph(card, disp, r));
                }));
                card.addView(optRow);
            }
            if (!hasNetData) {
                card.addView(insEmptyState("No net trend data for this period."));
            } else {
                Charts.Bar3D b3 = new Charts.Bar3D(this, ml, new String[]{"Net", "Cumulative"}, new long[][]{na, cumArr}, new int[]{CYAN, GOLD}, TXT, v -> Db.fmt(v, disp));
                activeBar3D = b3;
                card.addView(b3);
                insAnimateChartView(b3);
            }
            if (insAdvUnified) {
                long avgNet = cum / nM;
                LinearLayout k1 = new LinearLayout(this); k1.setPadding(0, dp(8), 0, 0);
                k1.addView(kpiTile("Cumulative Net", Db.fmt(cum, disp), cum >= 0 ? GREEN : RED, posCount + "/" + nM + " surplus months"));
                k1.addView(kpiTile("Avg Monthly Net", Db.fmt(avgNet, disp), avgNet >= 0 ? GREEN : RED, "Best: " + bestM + " (" + Db.fmt(bestNet, disp) + ")"));
                card.addView(k1);
                for (int i = nM - 1; i >= 0; i--) {
                    String delta = i > 0 ? (" · Δ " + ((na[i] - na[i - 1]) >= 0 ? "+" : "") + Db.fmt(na[i] - na[i - 1], disp)) : "";
                    card.addView(row(ml[i] + delta, (na[i] >= 0 ? "+" : "") + Db.fmt(na[i], disp), na[i] >= 0 ? GREEN : RED));
                }
            }
        }
    }

    void repPage() {
        backRow("Insights"); final String disp = db.get("disp", "INR");
        long[] r = insRangeBounds();
        String[] a = {"" + r[0], "" + r[1]};

        // Period selector
        Button pBtn = btn(insPeriodLabel() + "  ▾", x -> insPeriodPick());
        insAnimateCard(pBtn, 0);
        body.addView(pBtn);

        // Single Unified Interactive Graph Hub (all 4 Insights accessible here)
        LinearLayout hub = card();
        activeChartArea = hub;
        populateUnifiedGraph(hub, disp, r);
        insAnimateChartHub(hub);
        body.addView(hub);

        LinearLayout c6 = card();
        activeInsDetailCard = c6;
        populateInsightDetails(c6, disp, r);
        insAnimateCard(c6, 2);
        body.addView(c6);
    }

    // ---------- UPI tracker ----------
    View upiRow(Cursor c) {
        final long id = Db.l(c, "id"); String dir = Db.s(c, "direction"), st = Db.s(c, "status"), cur = Db.s(c, "currency"), utr = nz(Db.s(c, "utr"), "");
        boolean ok = st.equals("SUCCESS"); int col = !ok ? DIM : dir.equals("SENT") ? RED : GREEN;
        String who = nz(Db.s(c, "contact"), nz(Db.s(c, "vpa"), "UPI payment"));
        String sub = dtf.format(new Date(Db.l(c, "ts"))) + " · " + nz(Db.s(c, "app"), "UPI") + " · " + cap(st) + (utr.isEmpty() ? "" : " · UTR " + utr)
                + (Db.l(c, "refunded") > 0 ? " · refunded " + Db.fmt(Db.l(c, "refunded"), cur) : "") + (Db.l(c, "reconciled") == 1 ? " · ✓ matched" : "");
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(0, dp(8), 0, dp(8));
        r.addView(row(who, (dir.equals("SENT") ? "-" : "+") + Db.fmt(Db.l(c, "amount"), cur), col)); r.addView(tv(sub, 12, DIM));
        r.setOnClickListener(x -> upiMenu(id)); return r;
    }
    void fillUpi(LinearLayout list, String q) {
        list.removeAllViews(); Cursor c = db.upiList(q, upiStatus);
        while (c.moveToNext()) list.addView(upiRow(c));
        if (c.getCount() == 0) list.addView(tv("No UPI records found.", 13, DIM));
        c.close();
    }
    void upiPage() {
        backRow("UPI Tracker"); String disp = db.get("disp", "INR"); long[] u = db.upiTotals(disp);
        body.addView(btn("+ Record UPI payment", x -> upiDialog(-1)));
        body.addView(btn("Reconcile with a statement (CSV)", x -> pickFile(105, "*/*", null)));
        LinearLayout c1 = card(); c1.addView(row("Sent (successful)", Db.fmt(u[0], disp), RED)); c1.addView(row("Received (successful)", Db.fmt(u[1], disp), GREEN));
        c1.addView(row("Pending (separate, not counted)", Db.fmt(u[2], disp), DIM));
        c1.addView(tv("Manual records only. Never enter UPI PINs, OTPs or passwords. Failed and pending payments never count as spending.", 11, DIM)); body.addView(c1);
        final EditText s = edit("Search name, UPI ID, UTR, amount, note", InputType.TYPE_CLASS_TEXT); body.addView(s);
        final Button fb = btn("Status: " + (upiStatus == null ? "All" : cap(upiStatus)) + (NEO3 ? "" : "  ▾"), null);
        if (NEO3) {
            android.graphics.drawable.Drawable uChev = getResources().getDrawable(R.drawable.ic_expand).mutate();
            uChev.setTint(DIM);
            uChev.setBounds(0, 0, dp(18), dp(18));
            fb.setCompoundDrawables(null, null, uChev, null);
            fb.setCompoundDrawablePadding(dp(6));
        }
        body.addView(fb);
        final LinearLayout list = card(); body.addView(list);
        fb.setOnClickListener(x -> pick("Status", new String[]{"All", "Success", "Pending", "Failed", "Refunded"}, upiStatus == null ? 0 : (java.util.Arrays.asList(Db.UPI_STATUS).indexOf(upiStatus) + 1), i -> {
            upiStatus = i == 0 ? null : Db.UPI_STATUS[i - 1]; fb.setText("Status: " + (i == 0 ? "All" : cap(upiStatus)) + (NEO3 ? "" : "  ▾")); fillUpi(list, s.getText().toString()); }));
        s.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence a, int b, int c, int d) {}
            public void onTextChanged(CharSequence a, int b, int c, int d) {}
            public void afterTextChanged(Editable e) { fillUpi(list, e.toString()); }
        });
        fillUpi(list, "");
    }
    void upiDialog(final long id) {
        final Db.Opts ac = db.accounts(); if (ac.ids.isEmpty()) { toast("Add an account first"); return; }
        String dir = "SENT", app = Db.UPI_APPS[0], vpa = "", utr = "", who = "", note = "", st = "SUCCESS", rc = null, rn = null; long aId = ac.ids.get(0), amt = 0; final long[] ts = {System.currentTimeMillis()};
        if (id >= 0) {
            Cursor c = db.upiOne(id);
            if (c.moveToFirst()) {
                dir = Db.s(c, "direction"); app = nz(Db.s(c, "app"), app); vpa = nz(Db.s(c, "vpa"), ""); utr = nz(Db.s(c, "utr"), ""); who = nz(Db.s(c, "contact"), "");
                note = nz(Db.s(c, "note"), ""); st = Db.s(c, "status"); aId = Db.l(c, "account_id"); amt = Db.l(c, "amount"); ts[0] = Db.l(c, "ts"); rc = Db.s(c, "receipt"); rn = Db.s(c, "receipt_name");
            }
            c.close();
        }
        final long accId = aId;
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final int[] dirSel = {dir.equals("SENT") ? 0 : 1};
        int aIdx = Arrays.asList(Db.UPI_APPS).indexOf(app);
        final int[] appSel = {aIdx >= 0 ? aIdx : Db.UPI_APPS.length - 1};
        final EditText eOtherApp = edit("Specify other UPI app (optional)", InputType.TYPE_CLASS_TEXT);
        if (aIdx < 0 && !app.isEmpty() && !app.equals("Other")) eOtherApp.setText(app);
        eOtherApp.setVisibility(appSel[0] == Db.UPI_APPS.length - 1 ? View.VISIBLE : View.GONE);
        final int[] stSel = {Math.max(0, Arrays.asList(Db.UPI_STATUS).indexOf(st))};
        final EditText ea = edit("0.00", DEC);
        ea.setTextSize(26); ea.setTypeface(fontBold()); ea.setGravity(Gravity.CENTER);
        ea.setPadding(dp(16), dp(14), dp(16), dp(14));
        if (amt > 0) ea.setText(String.format(Locale.US, "%.2f", amt / 100.0));
        final EditText ew = edit("Contact / recipient name", InputType.TYPE_CLASS_TEXT); ew.setText(who);
        final EditText ev = edit("UPI ID (optional)", InputType.TYPE_CLASS_TEXT); ev.setText(vpa);
        final EditText eu = edit("UTR / reference number (optional)", InputType.TYPE_CLASS_TEXT); eu.setText(utr);
        final EditText en = edit("Note (optional)", InputType.TYPE_CLASS_TEXT); en.setText(note);
        final View bd = dateField(ts, "Select date", false);
        f.addView(pillSelector(new String[]{"Money sent", "Money received"}, dirSel, 2, new int[]{RED, GREEN}, null));
        f.addView(label("Amount (" + db.accCur(accId) + ")")); f.addView(ea);
        f.addView(label("UPI app")); f.addView(pillSelector(Db.UPI_APPS, appSel, 3, null, () -> eOtherApp.setVisibility(appSel[0] == Db.UPI_APPS.length - 1 ? View.VISIBLE : View.GONE)));
        f.addView(eOtherApp);
        f.addView(label("Details"));
        f.addView(ew); f.addView(ev); f.addView(eu); f.addView(en);
        f.addView(label("Status")); f.addView(pillSelector(new String[]{"Successful", "Pending", "Failed", "Refunded"}, stSel, 2, new int[]{GREEN, 0xFFF59E0B, RED, CYAN}, null));
        f.addView(label("Date")); f.addView(bd);
        upiPendingRcpt = rc; upiPendingRcptName = rn;
        f.addView(label("Screenshot / shared file"));
        upiAttachLbl = tv(rc == null ? "No screenshot or file attached." : "Attached: " + nz(rn, "Screenshot / file"), 12, rc == null ? DIM : CYAN);
        f.addView(upiAttachLbl);
        LinearLayout rRow = new LinearLayout(this);
        Button bAtt = btn(rc == null ? "+ Attach screenshot / file" : "Replace file", x -> { rcptUpi = id; pickFile(115, "*/*", null); });
        bAtt.setSingleLine(true);
        rRow.addView(bAtt, w1());
        if (rc != null) {
            final String fRc = rc, fRn = rn;
            Button bVw = btn("View / Save", x -> viewReceipt(fRc, fRn)); bVw.setSingleLine(true);
            Button bRm = btn("Remove", x -> confirm("Remove attachment?", "The attached screenshot or file will be unlinked.", () -> {
                upiPendingRcpt = null; upiPendingRcptName = null;
                if (id >= 0) db.setUpiReceipt(id, null, null);
                if (upiAttachLbl != null) { upiAttachLbl.setText("No screenshot or file attached."); upiAttachLbl.setTextColor(DIM); }
                toast("Attachment removed");
            })); bRm.setSingleLine(true); bRm.setTextColor(RED);
            rRow.addView(bVw, w1()); rRow.addView(bRm, w1());
        }
        f.addView(rRow);
        f.addView(tv("\nOnly Successful payments create a linked transaction. Never enter a PIN or OTP.", 11, DIM));
        AlertDialog.Builder b = new TB().setTitle(id < 0 ? "Record UPI payment" : "Edit UPI record").setView(wrap(f))
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null);
        if (id >= 0) b.setNeutralButton("Delete", (d, w) -> confirm("Delete this UPI record?", "Any linked transaction moves to the Recycle Bin.", () -> { db.delUpi(id); toast("Deleted. Any linked transaction is in the Recycle Bin."); render(); }));
        final AlertDialog dlg = b.create(); dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            long a = Db.parse(ea.getText().toString()); if (a <= 0) { toast("Enter a valid amount"); return; }
            ContentValues cv = new ContentValues();
            String appVal = Db.UPI_APPS[appSel[0]];
            if (appSel[0] == Db.UPI_APPS.length - 1) {
                String ca = eOtherApp.getText().toString().trim();
                if (!ca.isEmpty()) appVal = ca;
            }
            cv.put("direction", dirSel[0] == 0 ? "SENT" : "RECEIVED"); cv.put("amount", a); cv.put("currency", db.accCur(accId)); cv.put("ts", ts[0]);
            cv.put("app", appVal); cv.put("account_id", accId); cv.put("vpa", ev.getText().toString().trim()); cv.put("utr", eu.getText().toString().trim());
            cv.put("contact", ew.getText().toString().trim()); cv.put("note", en.getText().toString().trim()); cv.put("status", Db.UPI_STATUS[stSel[0]]);
            if (upiPendingRcpt != null) { cv.put("receipt", upiPendingRcpt); cv.put("receipt_name", upiPendingRcptName); } else if (id >= 0) { cv.putNull("receipt"); cv.putNull("receipt_name"); }
            String err = db.saveUpi(id, cv); if (err != null) { toast(err); return; }
            dlg.dismiss(); render();
        });
    }

    // ---------- Backup & restore ----------
    void pickFile(int code, String type, String name) {
        external = true;
        Intent i = new Intent(name == null ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType(type); if (name != null) i.putExtra(Intent.EXTRA_TITLE, name);
        startActivityForResult(i, code);
    }
    String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n);
        in.close(); return new String(o.toByteArray(), StandardCharsets.UTF_8);
    }
    void writeUri(Uri u, String text) throws IOException {
        OutputStream os = getContentResolver().openOutputStream(u, "wt"); if (os == null) throw new IOException("Cannot open destination");
        os.write(text.getBytes(StandardCharsets.UTF_8)); os.flush(); os.close();
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        final Uri u = data.getData();
        try {
            if (req >= 110 && handleV4(req, u)) return;
            if (req == 101) {
                writeUri(u, db.export().toString());
                String err = db.validate(new JSONObject(readAll(getContentResolver().openInputStream(u))));   // read back and verify
                if (err != null) throw new IOException("verification failed: " + err);
                db.log("Backup created", "verified after writing"); toast("Backup saved and verified");
            } else if (req == 103) {
                writeUri(u, db.csv()); toast("CSV exported");
            } else if (req == 104 || req == 105) {
                List<String[]> rows = Csv.parse(readAll(getContentResolver().openInputStream(u)));
                if (rows.size() < 2) { toast("No data rows found in this file"); return; }
                csvData = rows; csvMap = Csv.autoMap(rows.get(0)); csvName = nz(u.getLastPathSegment(), "file");
                if (req == 104) importPreview(); else reconPreview();
            } else if (req == 102) {
                final JSONObject o = readBackup(u);
                String err = db.validate(o);
                if (err != null) { new TB().setTitle("Can't restore").setMessage(err + "\n\nNothing was changed.").setPositiveButton("OK", null).show(); return; }
                new TB().setTitle("Replace all data?")
                        .setMessage("This backup holds " + o.getJSONArray("accounts").length() + " accounts and " + o.getJSONArray("transactions").length()
                                + " transactions. Restoring REPLACES everything currently in the app. A safety copy of your current data is saved first."
                                + (restoreTmp != null ? " Receipt files in the zip will be restored too." : " This file holds no receipt files; receipts already on this phone stay."))
                        .setNegativeButton("Cancel", null).setPositiveButton("Restore", (d, w) -> doRestore(o)).show();
            }
        } catch (Exception e) { toast("Failed: " + e.getMessage()); }
    }
    void doRestore(JSONObject o) {
        try {
            File sf = new File(getFilesDir(), "safety_before_restore_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".json");
            FileOutputStream fo = new FileOutputStream(sf); fo.write(db.export().toString().getBytes(StandardCharsets.UTF_8)); fo.close();
            db.restore(o); finishReceiptRestore(); toast("Restore complete. Safety copy kept in app storage."); render();
        } catch (Exception e) { toast("Restore failed, your data was not changed: " + e.getMessage()); }
    }

    // ================= v3 UI =================
    LinearLayout.LayoutParams w1() { return new LinearLayout.LayoutParams(0, -2, 1); }

    boolean isPageFilterActive() {
        if (tab == 0) return period != 2 || homeSort != 0;
        if (tab == 1 && budSubTab == 0 && "budhist".equals(sub)) return budHistFilter != 0 || !budHistQuery.isEmpty() || budHistSort != 0;
        if (tab == 1 && budSubTab == 1 && "goalhist".equals(sub)) return goalHistFilter != 0 || !goalHistQuery.isEmpty() || goalHistSort != 0;
        if (tab == 5 && "goalhist".equals(sub)) return goalHistFilter != 0 || !goalHistQuery.isEmpty() || goalHistSort != 0;
        if (tab == 5 && "budhist".equals(sub)) return budHistFilter != 0 || !budHistQuery.isEmpty() || budHistSort != 0;
        if ((tab == 1 && budSubTab == 1) || (tab == 5 && "goal".equals(sub))) return goalSort != 0;
        if (tab == 5 && "debt".equals(sub)) return debtKindFilter != null || debtSort != 0;
        if (tab == 1) return budOff != 0 || budFilter != 0 || budSort != 0;
        if (tab == 2) return insRange != 1 || insPeriod != 2 || insListSort != 0;
        if (tab == 4) return flt.active() || txSort != 0;
        if (tab == 5 && "exp".equals(sub)) return xf.active();
        return false;
    }

    void undoBar() {
        boolean showBack = (tab != 0 || sub != null || (tab == 1 && budSubTab == 1));
        hBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
        boolean isHistoryPage = "goalhist".equals(sub) || "budhist".equals(sub) || "log".equals(sub);
        boolean showUndo = !isHistoryPage
                && (tab == 5 && sub != null && (sub.equals("cat") || sub.equals("rec") || sub.equals("debt") || sub.equals("debtd")));
        int uv = showUndo ? View.VISIBLE : View.GONE;
        hUndo.setVisibility(uv); hRedo.setVisibility(uv);
        if ("goald".equals(sub)) {
            hUndo.setEnabled(db.undoGoalLabel(goalId) != null);
            hRedo.setEnabled(db.redoGoalLabel(goalId) != null);
        } else {
            String[] scope = undoScope();
            hUndo.setEnabled(db.undoLabel(scope) != null);
            hRedo.setEnabled(db.redoLabel(scope) != null);
        }
        hUndo.setAlpha(hUndo.isEnabled() ? 1f : 0.3f); hRedo.setAlpha(hRedo.isEnabled() ? 1f : 0.3f);
        if (hFilter != null) {
            boolean showFilter = (tab == 0 || tab == 1 || tab == 2 || tab == 4 || (tab == 5 && ("goalhist".equals(sub) || "budhist".equals(sub) || "goal".equals(sub) || "debt".equals(sub) || "exp".equals(sub))));
            hFilter.setVisibility(showFilter ? View.VISIBLE : View.GONE);
            hFilter.setColorFilter(isPageFilterActive() ? (LIGHT ? GOLD : CYAN) : TXT);
        }
    }
    ImageButton iconBtn(int res, View.OnClickListener l) {
        ImageButton b = new ImageButton(this);
        if (RELIEF) { b.setImageDrawable(neoShadowDrawable(res, TXT)); } else { b.setImageResource(res); b.setColorFilter(TXT); }
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        b.setPadding(dp(5), dp(5), dp(5), dp(5));
        GradientDrawable m = new GradientDrawable(); m.setShape(GradientDrawable.OVAL); m.setColor(0xFF000000);
        b.setBackground(new InsetDrawable(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(tint(GOLD, 0x40)), RELIEF ? reliefCirclePress(1) : null, m), dp(2)));
        b.setOnClickListener(l); press(b); return b;
    }
    /** Highlights the selected bottom tab with an accent pill and a small bounce. */
    void updateNav() {
        int[] neoNavIcons = {R.drawable.ic_neo_home, R.drawable.ic_neo_budget, R.drawable.ic_neo_chart, R.drawable.ic_neo_profile};
        for (int i = 0; i < 4; i++) {
            boolean on = i == tab; int c = on ? CYAN : (RELIEF ? DIM : (LIGHT ? DIM : 0xFFFFFFFF));
            if (neo()) { navIc[i].clearColorFilter(); navIc[i].setImageDrawable(neoShadowDrawable(neoNavIcons[i], c)); }
            else navIc[i].setColorFilter(c);
            navTx[i].setTextColor(c);
            if (neo()) neoText(navTx[i], 11, c);
            navItem[i].setBackground(on ? (neo() ? neoInset(21, true) : rr(LIGHT ? tint(GOLD, 0x1A) : ("liquid".equals(THEME) ? 0x4438BDF8 : 0x4D9333EA), 21)) : null);
            if (on && navSel != tab && navSel != -1) {
                if (neo()) {
                    navItem[i].animate().cancel();
                    navItem[i].setScaleX(0.9f); navItem[i].setScaleY(0.9f);
                    navItem[i].animate().scaleX(1f).scaleY(1f).setDuration(260)
                            .setInterpolator(new android.view.animation.OvershootInterpolator(1.8f)).start();
                }
                navIc[i].animate().scaleX(1.2f).scaleY(1.2f).setDuration(110).withEndAction(() -> { for (ImageView v : navIc) v.animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start(); }).start();
            }
        }
        navSel = tab;
    }
    Runnable reliefReveal;
    /** Fades and lifts each block of the page into place, one after another. */
    void animateIn() {
        if (body == null) return;
        final int n = Math.min(body.getChildCount(), 14);
        if (n <= 0) return;
        if (reliefReveal != null) body.removeCallbacks(reliefReveal);
        boolean noAnim = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        // Never hide content before the first layout: the first screen must show at once.
        if (body.getWidth() == 0 || body.getHeight() == 0) noAnim = true;
        long maxEnd = 0;
        for (int i = 0; i < n; i++) {
            View v = body.getChildAt(i);
            v.animate().cancel();
            v.setRotationX(0f); v.setRotationY(0f);
            v.setScaleX(1f); v.setScaleY(1f);
            if (noAnim) { v.setAlpha(1f); v.setTranslationY(0f); continue; }
            // Keep scale at 1 so faces, shadows, text and icons stay locked together.
            // Start partially visible in RELIEF2/NEO3 and invalidate the host every frame so
            // ReliefHost shadows/faces never get stranded invisible on the GPU RenderNode.
            long delay = Math.min(i, 8) * (NEO3 ? 18L : (RELIEF2 ? 24L : 35L));
            long dur = NEO3 ? SL_DUR_MED : (RELIEF2 ? 260L : 270L);
            maxEnd = Math.max(maxEnd, delay + dur);
            v.setAlpha(RELIEF2 ? 0.35f : 0f); v.setTranslationY(dp(RELIEF2 ? 8 : 10));
            android.view.ViewPropertyAnimator va = v.animate().alpha(1f).translationY(0f)
                    .setStartDelay(delay).setDuration(dur)
                    .setInterpolator(NEO3 ? SL_EASE : new android.view.animation.DecelerateInterpolator(1.8f));
            if (RELIEF2) {
                va.setUpdateListener(a -> { if (body != null) body.invalidate(); });
                va.withEndAction(() -> { if (body != null) body.invalidate(); });
            }
            va.start();
        }
        if (RELIEF2) body.invalidate();
        if (maxEnd > 0) {
            // Safety net: ensure final alpha, position AND host shadow redraw always complete.
            reliefReveal = () -> {
                if (body == null) return;
                for (int i = 0; i < Math.min(body.getChildCount(), 14); i++) {
                    View v = body.getChildAt(i);
                    if (v.getAlpha() < 1f) { v.animate().cancel(); v.setAlpha(1f); }
                    if (v.getTranslationY() != 0f) { v.animate().cancel(); v.setTranslationY(0f); }
                }
                if (RELIEF2) body.invalidate();
            };
            body.postDelayed(reliefReveal, maxEnd + 180L);
        }
    }
    String[] undoScope() {
        if (tab == 1) return budSubTab == 1 ? new String[]{"goals", "goal_tx"} : new String[]{"budgets"};
        if (tab == 3) return new String[]{"accounts"};
        if (tab == 4) return new String[]{"transactions"};
        if (tab == 5 && "cat".equals(sub)) return new String[]{"categories"};
        if (tab == 5 && "rec".equals(sub)) return new String[]{"recurring"};
        if (tab == 5 && ("debt".equals(sub) || "debtd".equals(sub))) return new String[]{"debts", "repayments"};
        if (tab == 5 && ("goal".equals(sub) || "goald".equals(sub) || "goalhist".equals(sub))) return new String[]{"goals", "goal_tx"};
        return null;
    }
    void doUndo(boolean undo) {
        String e = "goald".equals(sub) ? db.undoRedoGoal(undo, goalId) : db.undoRedo(undo, undoScope());
        if (e != null) new TB().setTitle(undo ? "Can't undo" : "Can't redo").setMessage(e + "\n\nNothing was changed.").setPositiveButton("OK", null).show();
        else toast(undo ? "Undone" : "Redone");
        render();
    }
    void confirmStyled(String badgeEmoji, String tagText, String title, String msg, String confirmLabel, int accent, final Runnable yes) {
        boolean light = LIGHT;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);

        if (neo()) {
            ImageView badge = new ImageView(this);
            badge.setImageDrawable(neoShadowDrawable(neoEmojiToRes(badgeEmoji), accent));
            badge.setPadding(dp(10), dp(10), dp(10), dp(10));
            badge.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true));
            hdr.addView(badge, new LinearLayout.LayoutParams(dp(44), dp(44)));
        } else {
            TextView badge = tv(badgeEmoji, 20, TXT);
            badge.setGravity(Gravity.CENTER);
            GradientDrawable bBg = rr(tint(accent, light ? 0x1F : 0x2C), 14);
            bBg.setStroke(Math.max(1, dp(1)), tint(accent, 0x66));
            badge.setBackground(bBg);
            hdr.addView(badge, new LinearLayout.LayoutParams(dp(44), dp(44)));
        }

        LinearLayout hTxt = new LinearLayout(this);
        hTxt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(0, -2, 1f);
        htLp.setMargins(dp(12), 0, 0, 0);

        TextView tag = tv(tagText, 10, accent);
        tag.setTypeface(medium());
        tag.setPadding(dp(8), dp(2), dp(8), dp(2));
        tag.setBackground(rr(tint(accent, light ? 0x18 : 0x24), 8));
        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(-2, -2);
        hTxt.addView(tag, tgLp);

        TextView tTv = tv(title, 17, TXT);
        tTv.setTypeface(medium());
        tTv.setPadding(0, dp(4), 0, 0);
        hTxt.addView(tTv);
        hdr.addView(hTxt, htLp);
        box.addView(hdr);

        LinearLayout msgCard = new LinearLayout(this);
        msgCard.setOrientation(LinearLayout.VERTICAL);
        msgCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable mBg = rr(tint(accent, light ? 0x0D : 0x16), 16);
        mBg.setStroke(Math.max(1, dp(1)), tint(accent, 0x3D));
        msgCard.setBackground(neo() ? neoInset(16, false) : mBg);
        TextView mTv = tv(msg, 13, TXT);
        mTv.setLineSpacing(dp(3), 1.0f);
        msgCard.addView(mTv);
        LinearLayout.LayoutParams mcLp = new LinearLayout.LayoutParams(-1, -2);
        mcLp.setMargins(0, dp(RELIEF ? 8 : 14), 0, 0);
        box.addView(msgCard, mcLp);

        final AlertDialog[] holder = {null};
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(-1, -2);
        brLp.setMargins(0, dp(RELIEF ? 10 : 16), 0, 0);

        Button bCancel = btn("Cancel", x -> { if (holder[0] != null) holder[0].dismiss(); });
        bCancel.setTextColor(TXT);
        bCancel.setMinHeight(0); bCancel.setMinimumHeight(dp(RELIEF ? 48 : 44));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, -2, 1f);
        cLp.setMargins(0, 0, dp(6), 0);
        btnRow.addView(bCancel, cLp);

        Button bOk = btn(confirmLabel, x -> {
            if (holder[0] != null) holder[0].dismiss();
            if (yes != null) yes.run();
        });
        bOk.setTextColor(0xFFFFFFFF);
        bOk.setTypeface(medium());
        bOk.setMinHeight(0); bOk.setMinimumHeight(dp(RELIEF ? 48 : 44));
        bOk.setBackground(ripple(0x33FFFFFF, rr(accent, 16), 16));
        LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(0, -2, 1f);
        oLp.setMargins(dp(6), 0, 0, 0);
        btnRow.addView(bOk, oLp);
        box.addView(btnRow, brLp);

        AlertDialog dlg = new TB().setView(wrap(box)).create();
        holder[0] = dlg;
        dlg.show();
    }
    void confirm(String title, String msg, final Runnable yes) {
        String low = ((title == null ? "" : title) + " " + (msg == null ? "" : msg)).toLowerCase(java.util.Locale.US);
        boolean isDanger = low.contains("delete") || low.contains("wipe") || low.contains("erase")
                || low.contains("remove") || low.contains("permanently") || low.contains("cannot be undone");
        boolean isCaution = !isDanger && (low.contains("warning") || low.contains("reset")
                || low.contains("reverse") || low.contains("duplicate") || low.contains("replace"));
        int accent = isDanger ? RED : (isCaution ? GOLD : CYAN);
        String badge = (isDanger || isCaution) ? "\u26A0\uFE0F" : "\u2139\uFE0F";
        String tag = isDanger ? "WARNING" : (isCaution ? "CAUTION" : "CONFIRM");
        String okLbl = low.contains("delete") ? "Delete" : (low.contains("remove") ? "Remove" : (low.contains("reset") ? "Reset" : "Confirm"));
        confirmStyled(badge, tag, title, msg, okLbl, accent, yes);
    }

    // ---------- Debts ----------
    String debtStatus(long amt, long repaid) { return repaid <= 0 ? "Open" : repaid >= amt ? "Settled" : "Partially repaid"; }
    void debtPage() {
        backRow(debtKindFilter == null ? "Debt" : debtKindFilter.equals("LENT") ? "Lent" : "Borrowed");
        String disp = db.get("disp", "INR");
        LinearLayout fp = new LinearLayout(this);
        String[] dLabels = {"All", "Lent", "Borrowed"};
        String[] dKeys = {null, "LENT", "BORROWED"};
        for (int i = 0; i < 3; i++) {
            final String fk = dKeys[i];
            boolean on = (fk == null && debtKindFilter == null) || (fk != null && fk.equals(debtKindFilter));
            Button fb = btn(dLabels[i], x -> { debtKindFilter = fk; render(); });
            fb.setMinHeight(0); fb.setMinimumHeight(dp(RELIEF ? 46 : 40)); fb.setTextSize(12); fb.setSingleLine(true); fb.setEllipsize(android.text.TextUtils.TruncateAt.END);
            fb.setPadding(dp(RELIEF ? 12 : 8), dp(RELIEF ? 11 : 6), dp(RELIEF ? 12 : 8), dp(RELIEF ? 11 : 6));
            if (on) {
                if (RELIEF) { fb.setBackground(neoInset(16, true)); fb.setTextColor(TXT); }
                else { fb.setBackground(new InsetDrawable(rr(GOLD, 16), dp(3))); fb.setTextColor(0xFFFFFFFF); }
            }
            fp.addView(fb, new LinearLayout.LayoutParams(0, dp(RELIEF ? 46 : 40), 1));
        }
        body.addView(fp);

        LinearLayout nb = new LinearLayout(this);
        if (!"BORROWED".equals(debtKindFilter)) { Button bl = btn("+ Money lent", x -> debtDialog(-1, "LENT")); bl.setSingleLine(true); nb.addView(bl, w1()); }
        if (!"LENT".equals(debtKindFilter)) { Button bb = btn("+ Money borrowed", x -> debtDialog(-1, "BORROWED")); bb.setSingleLine(true); nb.addView(bb, w1()); }
        body.addView(nb);

        long[] t = db.debtTotals(disp); LinearLayout c1 = card();
        c1.addView(row("Others owe you", Db.fmt(t[0], disp), GREEN)); c1.addView(row("You owe", Db.fmt(t[1], disp), RED));
        c1.addView(tv("Outstanding balances, converted to " + disp + ".", 11, DIM)); body.addView(c1);

        long today = startOfToday();
        for (int k = 0; k < 2; k++) {
            String kind = k == 0 ? "LENT" : "BORROWED";
            if (debtKindFilter != null && !debtKindFilter.equals(kind)) continue;
            LinearLayout cd = card(); cd.addView(tv(k == 0 ? "Money lent" : "Money borrowed", 14, TXT));
            ArrayList<Object[]> dItems = new ArrayList<>();
            Cursor c = db.debts(kind, false);
            while (c.moveToNext()) {
                final long id = Db.l(c, "id"), amt = Db.l(c, "amount"), rp = Db.l(c, "repaid"), ts = Db.l(c, "ts");
                String cur = Db.s(c, "currency"), per = Db.s(c, "person");
                boolean settled = rp >= amt;
                boolean od = !c.isNull(c.getColumnIndexOrThrow("due_ts")) && Db.l(c, "due_ts") < today && !settled;
                dItems.add(new Object[]{id, amt, rp, ts, cur, per, settled, od, db.conv(amt - rp, cur, disp)});
            }
            c.close();
            if (debtSort == 1) Collections.sort(dItems, (a, b) -> Long.compare((Long) a[3], (Long) b[3]));
            else if (debtSort == 2) Collections.sort(dItems, (a, b) -> Long.compare((Long) b[8], (Long) a[8]));
            else if (debtSort == 3) Collections.sort(dItems, (a, b) -> Long.compare((Long) a[8], (Long) b[8]));
            else if (debtSort == 4) Collections.sort(dItems, (a, b) -> ((String) a[5]).compareToIgnoreCase((String) b[5]));
            else if (debtSort == 5) Collections.sort(dItems, (a, b) -> ((String) b[5]).compareToIgnoreCase((String) a[5]));
            else Collections.sort(dItems, (a, b) -> Long.compare((Long) b[3], (Long) a[3]));
            for (Object[] di : dItems) {
                final long id = (Long) di[0], amt = (Long) di[1], rp = (Long) di[2], ts = (Long) di[3];
                String cur = (String) di[4], per = (String) di[5];
                boolean settled = (Boolean) di[6], od = (Boolean) di[7];
                LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(0, dp(8), 0, dp(8));
                r.addView(row(per, Db.fmt(amt - rp, cur) + " left", settled ? DIM : k == 0 ? GREEN : RED));
                r.addView(tv(debtStatus(amt, rp) + " · of " + Db.fmt(amt, cur) + " · " + df.format(new Date(ts)) + (od ? " · OVERDUE" : ""), 12, od ? RED : DIM));
                r.addView(bar(rp, amt, settled ? GREEN : GOLD));
                r.setOnClickListener(x -> { debtId = id; tab = 5; sub = "debtd"; render(); }); cd.addView(r);
            }
            if (dItems.isEmpty()) cd.addView(tv("None recorded.", 13, DIM));
            body.addView(cd);
        }
    }

    void debtDetail() {
        Cursor c = db.debtOne(debtId); if (!c.moveToFirst()) { c.close(); sub = "debt"; render(); return; }
        final String kind = Db.s(c, "kind"), person = Db.s(c, "person"), cur = Db.s(c, "currency"); final long amt = Db.l(c, "amount"), rp = Db.l(c, "repaid");
        final boolean lent = kind.equals("LENT"); String acc = nz(Db.s(c, "acc"), "None"), note = nz(Db.s(c, "note"), "");
        String due = c.isNull(c.getColumnIndexOrThrow("due_ts")) ? "None" : df.format(new Date(Db.l(c, "due_ts"))); long when = Db.l(c, "ts"); c.close();
        backRow(person, "debt");

        long outstanding = Math.max(0, amt - rp);
        double pctPaid = amt > 0 ? (rp * 100.0 / amt) : 0.0;

        LinearLayout cd = card();
        TextView hdr = tv(lent ? "OUTSTANDING LENT" : "OUTSTANDING DEBT", 11, DIM); hdr.setLetterSpacing(0.08f); hdr.setTypeface(medium());
        cd.addView(hdr);
        TextView bigAmt = tv(Db.fmt(outstanding, cur), 32, lent ? GREEN : GREEN);
        bigAmt.setTypeface(fontBold()); bigAmt.setPadding(0, dp(2), 0, dp(6));
        cd.addView(bigAmt);
        cd.addView(bar(rp, amt, GREEN));
        cd.addView(row(String.format(Locale.US, "%.1f%% paid off", pctPaid), "Original: " + Db.fmt(amt, cur), DIM));

        LinearLayout g1 = new LinearLayout(this);
        g1.addView(kpiTile("Issued On", df.format(new Date(when)), TXT, null));
        g1.addView(kpiTile("Due On", due, TXT, null));
        LinearLayout g2 = new LinearLayout(this);
        g2.addView(kpiTile("Total Repaid", Db.fmt(rp, cur), GREEN, null));
        g2.addView(kpiTile("Status", debtStatus(amt, rp), outstanding == 0 ? GREEN : GOLD, "Account: " + acc));
        cd.addView(g1); cd.addView(g2);
        if (!note.isEmpty()) cd.addView(tv("Note: " + note, 12, DIM));
        body.addView(cd);

        LinearLayout ab = new LinearLayout(this);
        if (amt - rp > 0) {
            Button bRec = btn(lent ? "+ Record received" : "+ Repay debt", x -> repayDialog(debtId, person, cur, lent));
            bRec.setSingleLine(true); bRec.setEllipsize(android.text.TextUtils.TruncateAt.END); bRec.setTextSize(11);
            bRec.setMinHeight(0); bRec.setMinimumHeight(dp(44)); bRec.setPadding(dp(8), dp(6), dp(8), dp(6));
            ab.addView(bRec, new LinearLayout.LayoutParams(0, dp(44), 1.55f));
        }
        Button bEd = btn("Edit", x -> debtDialog(debtId, kind));
        bEd.setSingleLine(true); bEd.setMinHeight(0); bEd.setMinimumHeight(dp(44)); bEd.setPadding(dp(6), dp(6), dp(6), dp(6));
        Button bDl = btn("Delete", x -> confirm("Delete this record?", "It moves to the Recycle Bin and can be restored. Its repayments stay with it.", () -> { db.trashDebt(debtId, true, person); sub = "debt"; render(); }));
        bDl.setSingleLine(true); bDl.setMinHeight(0); bDl.setMinimumHeight(dp(44)); bDl.setPadding(dp(6), dp(6), dp(6), dp(6));
        ab.addView(bEd, new LinearLayout.LayoutParams(0, dp(44), 1f));
        ab.addView(bDl, new LinearLayout.LayoutParams(0, dp(44), 1f));
        body.addView(ab);

        LinearLayout rl = card(); rl.addView(tv("Repayment history (tap to reverse)", 14, TXT)); Cursor r = db.repayments(debtId);
        while (r.moveToNext()) {
            final long rid = Db.l(r, "id"), repAmt = Db.l(r, "amount"); final String txt = dtf.format(new Date(Db.l(r, "ts")));
            final String repNote = nz(Db.s(r, "note"), "");
            LinearLayout w = new LinearLayout(this); w.setOrientation(LinearLayout.VERTICAL); w.setPadding(0, dp(6), 0, dp(6));
            w.addView(row("Repayment · " + txt, "+" + Db.fmt(repAmt, cur), GREEN)); if (!repNote.isEmpty()) w.addView(tv(repNote, 12, DIM));
            w.setOnClickListener(x -> confirm("Reverse repayment?", Db.fmt(repAmt, cur) + " on " + txt + "\nThe outstanding balance goes back up.", () -> { db.reverseRepay(rid, person + " " + txt); render(); }));
            rl.addView(w);
        }
        if (r.getCount() == 0) rl.addView(tv("No repayments yet.", 13, DIM));
        r.close(); body.addView(rl);
    }
    void debtDialog(final long id, String kindIn) {
        final Db.Opts ac = withAny(db.accounts(), "None (don't change any account)");
        String kind = kindIn, person = "", cur = db.get("disp", "INR"), note = ""; long amt = 0, accId = 0, repaid = 0; final long[] ts = {System.currentTimeMillis()}, due = {0};
        if (id >= 0) {
            Cursor c = db.debtOne(id);
            if (c.moveToFirst()) {
                kind = Db.s(c, "kind"); person = Db.s(c, "person"); cur = Db.s(c, "currency"); amt = Db.l(c, "amount"); ts[0] = Db.l(c, "ts"); repaid = Db.l(c, "repaid"); note = nz(Db.s(c, "note"), "");
                if (!c.isNull(c.getColumnIndexOrThrow("due_ts"))) due[0] = Db.l(c, "due_ts"); if (!c.isNull(c.getColumnIndexOrThrow("account_id"))) accId = Db.l(c, "account_id");
            }
            c.close();
        }
        final String fk = kind; final long fr = repaid; final boolean lent = kind.equals("LENT");
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText ea = heroAmount("0.00", amt);
        final EditText ep = edit(lent ? "Person or organisation you lent to" : "Lender", InputType.TYPE_CLASS_TEXT); ep.setText(person);
        final int[] curSel = {Math.max(0, Arrays.asList(Db.CUR).indexOf(cur))};
        final long fixedAccId = accId;
        final EditText en = edit("Note (optional)", InputType.TYPE_CLASS_TEXT); en.setText(note);
        final View bd = dateField(ts, "Select date", false);
        final View bu = optDate(due, "No due date");
        f.addView(label("Amount")); f.addView(ea);
        f.addView(label("Details")); f.addView(ep);
        if (repaid == 0) {
            f.addView(label("Currency")); f.addView(pillSelector(Db.CUR, curSel, 3, null));
        } else {
            f.addView(label("Currency (locked: " + cur + ")"));
        }
        f.addView(label("Date")); f.addView(bd); f.addView(label("Due date (long-press to clear)")); f.addView(bu); f.addView(en);
        final AlertDialog dlg = new TB().setTitle((id < 0 ? "Add " : "Edit ") + (lent ? "money lent" : "money borrowed")).setView(wrap(f))
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String pn = ep.getText().toString().trim(); if (pn.isEmpty()) { toast("Enter a name"); return; }
            long a = Db.parse(ea.getText().toString()); if (a <= 0) { toast("Enter a valid amount"); return; }
            if (a < fr) { toast("Amount can't be less than what is already repaid"); return; }
            String cu = Db.CUR[curSel[0]]; long acc = fixedAccId;
            if (acc > 0 && !db.accCur(acc).equals(cu)) { toast("The account's currency (" + db.accCur(acc) + ") must match the debt currency"); return; }
            if (due[0] > 0 && dayStart(due[0]) < dayStart(ts[0])) { toast("Due date is before the date of the loan"); return; }
            ContentValues cv = new ContentValues(); cv.put("kind", fk); cv.put("person", pn); cv.put("amount", a); cv.put("currency", cu); cv.put("ts", ts[0]);
            if (due[0] > 0) cv.put("due_ts", due[0]); else cv.putNull("due_ts");
            cv.put("note", en.getText().toString().trim()); if (acc > 0) cv.put("account_id", acc); else cv.putNull("account_id");
            db.saveDebt(id, cv); dlg.dismiss(); render();
        });
    }
    void repayDialog(final long debt, final String person, final String cur, boolean lent) {
        final Db.Opts all = db.accounts(), ac = new Db.Opts(); ac.ids.add(0L); ac.names.add("None (don't change any account)");
        for (int i = 0; i < all.ids.size(); i++) if (db.accCur(all.ids.get(i)).equals(cur)) { ac.ids.add(all.ids.get(i)); ac.names.add(all.names.get(i)); }
        final long out = db.outstanding(debt); final long[] ts = {System.currentTimeMillis()};
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText ea = heroAmount("0.00", 0); f.addView(label("Outstanding: " + Db.fmt(out, cur))); final EditText en = edit("Note (optional)", InputType.TYPE_CLASS_TEXT);
        long tmpAcc = 0;
        Cursor c = db.debtOne(debt); if (c.moveToFirst() && !c.isNull(c.getColumnIndexOrThrow("account_id"))) tmpAcc = Db.l(c, "account_id"); c.close();
        final long fixedAccId = tmpAcc;
        f.addView(ea); f.addView(label("Date")); f.addView(dateField(ts, "Select date", false)); f.addView(en);
        final AlertDialog dlg = new TB().setTitle("Record repayment").setView(wrap(f)).setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            long a = Db.parse(ea.getText().toString()); if (a <= 0) { toast("Enter a valid amount"); return; }
            ContentValues cv = new ContentValues(); cv.put("debt_id", debt); cv.put("amount", a); cv.put("ts", ts[0]); cv.put("note", en.getText().toString().trim());
            long acc = fixedAccId; if (acc > 0) cv.put("account_id", acc); else cv.putNull("account_id");
            String err = db.addRepay(cv, person); if (err != null) { toast(err); return; }
            dlg.dismiss(); render();
        });
    }

    // ---------- Savings goals ----------
    void goalPage() {
        backRow("Saving goals");
        renderSavingsGoalsBody();
    }
    LinearLayout goalWalletCard(final long gid, final String gname, final long sv, final long tg, final String cur, final long tts, int gCol) {
        boolean light = LIGHT;
        boolean reached = sv >= tg;
        int accent = reached ? GREEN : (gCol != 0 ? gCol : CYAN);

        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(RELIEF ? 20 : 18), dp(RELIEF ? 18 : 16), dp(RELIEF ? 20 : 18), dp(RELIEF ? 18 : 16));
        int[] cols = light ? new int[]{0xFFFFFFFF, blendOpaque(0xFFFFFFFF, accent, 0.12f, 0xFF)}
                : (solidDark()
                    ? new int[]{blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), accent, 0.16f, 0xFA), (auroraLike() ? 0xFA171A30 : 0xFA07070C)}
                    : new int[]{blendOpaque(0xFF14112B, accent, 0.20f, 0xF5), blendOpaque(0xFF100D24, accent, 0.06f, 0xF5)});
        int borderCol = tint(accent, light ? 0x66 : 0x55);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1)), borderCol);
        card.setBackground(neo() ? (RELIEF2 ? neoRaisedTier25D(22, 2) : neoRaised(22, false)) : bg);
        if (RELIEF2) roundOutline(card, dpf(22f));
        if ("liquid".equals(THEME)) glowViews.add(card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 0 : 6)), 0, dp(RELIEF2 ? 4 : (RELIEF ? 0 : 8)));
        card.setLayoutParams(lp);
        card.setTag("goal_" + gid);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(0, 0, dp(12), 0);
        AutoFitTextView bigSav = fitTv(Db.fmt(sv, cur), 25, reached ? GREEN : TXT);
        bigSav.setTypeface(fontBold());
        left.addView(bigSav);

        long rem = Math.max(0, tg - sv);
        long today = startOfToday();
        StringBuilder subTxt = new StringBuilder();
        if (reached) {
            subTxt.append("Goal reached! · ").append(Db.fmt(tg, cur)).append(" target");
        } else {
            subTxt.append(sv > 0 ? (Db.fmt(rem, cur) + " remaining · ") : "remaining · ")
                  .append(Db.fmt(tg, cur)).append(" target");
            if (tts > 0) {
                long daysLeft = Math.max(0, (tts - today) / 86400000L);
                if (daysLeft == 0) subTxt.append(" · Due");
                else subTxt.append(" · ~").append(Db.fmt(Math.max(1, (rem * 30L) / daysLeft), cur)).append("/mo");
            }
        }
        if (tts > 0) subTxt.append(" · by ").append(df.format(new Date(tts)));
        TextView subTv = tv(subTxt.toString(), 12, (tts > 0 && tts < today && !reached) ? RED : (reached ? GREEN : DIM));
        subTv.setPadding(0, dp(2), 0, dp(8));
        left.addView(subTv);

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView wName = tv(gname, 16, TXT);
        wName.setTypeface(medium());
        nameRow.addView(wName);
        if (db.modCount("GOAL", gid) > 0) {
            TextView mp = modPillView("GOAL", gid, gname);
            LinearLayout.LayoutParams mplp = new LinearLayout.LayoutParams(-2, -2);
            mplp.setMargins(dp(8), 0, 0, 0);
            nameRow.addView(mp, mplp);
        }
        left.addView(nameRow);
        topRow.addView(left, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER);
        int pct = tg > 0 ? (int) Math.min(100, sv * 100 / tg) : 0;
        int innerCol = light ? blendOpaque(0xFFFFFFFF, accent, 0.14f, 0xFF)
                : (solidDark() ? blendOpaque((auroraLike() ? 0xFF1B1F36 : 0xFF0A0A10), accent, 0.22f, 0xFF)
                : blendOpaque(0xFF14112B, accent, 0.24f, 0xFF));
        Charts.BudgetRing ring = new Charts.BudgetRing(this, pct, accent, innerCol, borderCol, TRACK, neoRes(R.drawable.ic_plan_wallet, R.drawable.ic_neo_plan_wallet));
        if (RELIEF2) {
            LinearLayout ringBadge = new LinearLayout(this);
            ringBadge.setGravity(Gravity.CENTER);
            ringBadge.setBackground(reliefCircle(0));
            ringBadge.addView(ring, new LinearLayout.LayoutParams(dp(72), dp(72)));
            right.addView(ringBadge, new LinearLayout.LayoutParams(dp(72), dp(72)));
        } else {
            right.addView(ring, new LinearLayout.LayoutParams(dp(72), dp(72)));
        }
        topRow.addView(right);
        card.addView(topRow);

        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        actRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(-1, -2);
        arLp.setMargins(0, dp(RELIEF2 ? 14 : (RELIEF ? 8 : 12)), 0, 0);
        actRow.setLayoutParams(arLp);

        int greenTxt = light ? GREEN : blendOpaque(0xFFFFFFFF, GREEN, 0.35f, 0xFF);
        int redTxt = light ? RED : blendOpaque(0xFFFFFFFF, RED, 0.35f, 0xFF);

        TextView contribBtn = tv("+ Save", 12, greenTxt);
        contribBtn.setSingleLine(true);
        contribBtn.setTypeface(medium()); contribBtn.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable tpBg = new GradientDrawable(); tpBg.setCornerRadius(dp(14));
        tpBg.setColor(tint(GREEN, light ? 0x1A : 0x26)); tpBg.setStroke(Math.max(1, dp(1)), tint(GREEN, light ? 0x55 : 0x66));
        contribBtn.setBackground(neo() ? (RELIEF ? neoRipple(14, GREEN, reliefPressDrawable(14, 1, true)) : neoRaised(14, true)) : tpBg);
        if (neo()) contribBtn.setPadding(dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8), dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8));
        contribBtn.setOnClickListener(v -> goalTxDialog(gid, gname, cur, false));

        TextView drawBtn = tv("− Withdraw", 12, redTxt);
        drawBtn.setSingleLine(true);
        drawBtn.setTypeface(medium()); drawBtn.setPadding(dp(11), dp(6), dp(11), dp(6));
        GradientDrawable spBg = new GradientDrawable(); spBg.setCornerRadius(dp(14));
        spBg.setColor(tint(RED, light ? 0x1A : 0x26)); spBg.setStroke(Math.max(1, dp(1)), tint(RED, light ? 0x55 : 0x66));
        drawBtn.setBackground(neo() ? (RELIEF ? neoRipple(14, RED, reliefPressDrawable(14, 1, true)) : neoRaised(14, true)) : spBg);
        if (neo()) drawBtn.setPadding(dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8), dp(RELIEF ? 16 : 13), dp(RELIEF ? 11 : 8));
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(-2, -2); spLp.setMargins(dp(7), 0, 0, 0);
        drawBtn.setLayoutParams(spLp);
        drawBtn.setOnClickListener(v -> goalTxDialog(gid, gname, cur, true));

        LinearLayout editBtn = new LinearLayout(this);
        editBtn.setOrientation(LinearLayout.HORIZONTAL);
        editBtn.setGravity(Gravity.CENTER_VERTICAL);
        editBtn.setPadding(dp(RELIEF ? 15 : (neo() ? 12 : 10)), dp(RELIEF ? 11 : (neo() ? 8 : 6)), dp(RELIEF ? 16 : (neo() ? 13 : 11)), dp(RELIEF ? 11 : (neo() ? 8 : 6)));
        GradientDrawable edBg = new GradientDrawable(); edBg.setCornerRadius(dp(14));
        edBg.setColor(light ? 0xE6FFFFFF : 0x66000000); edBg.setStroke(Math.max(1, dp(1)), borderCol);
        editBtn.setBackground(neo() ? neoRipple(14, GOLD, (RELIEF ? reliefPressDrawable(14, 1, true) : neoRaised(14, true))) : edBg);
        press(editBtn);
        ImageView edIc = new ImageView(this);
        if (neo()) edIc.setImageDrawable(neoShadowDrawable(R.drawable.ic_neo_edit, light ? TXT : 0xFFFFFFFF));
        else { edIc.setImageResource(R.drawable.ic_edit); edIc.setColorFilter(light ? TXT : 0xFFFFFFFF); }
        LinearLayout.LayoutParams eicLp = new LinearLayout.LayoutParams(dp(13), dp(13));
        eicLp.setMargins(0, 0, dp(4), 0);
        editBtn.addView(edIc, eicLp);
        TextView edTx = tv("Edit", 12, light ? TXT : 0xFFFFFFFF);
        edTx.setSingleLine(true);
        edTx.setTypeface(medium());
        editBtn.addView(edTx);
        LinearLayout.LayoutParams edLp = new LinearLayout.LayoutParams(-2, -2); edLp.setMargins(dp(7), 0, 0, 0);
        editBtn.setLayoutParams(edLp);
        editBtn.setOnClickListener(v -> goalDialog(gid));

        actRow.addView(contribBtn); actRow.addView(drawBtn); actRow.addView(editBtn);
        card.addView(actRow);

        return card;
    }
    void renderSavingsGoalsBody() {
        String disp = db.get("disp", "INR");
        if (tab == 5) {
            LinearLayout topAct = new LinearLayout(this);
            topAct.setGravity(Gravity.CENTER_VERTICAL);
            Button bNewGoal = btn("+ New goal", x -> goalDialog(-1));
            bNewGoal.setSingleLine(true);
            topAct.addView(bNewGoal, new LinearLayout.LayoutParams(0, -2, 1f));
            ImageButton gHistBtn = iconBtn(neoRes(R.drawable.ic_history, R.drawable.ic_neo_history), x -> { sub = "goalhist"; render(); });
            gHistBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
            gHistBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            gHistBtn.setBackground(RELIEF ? neoRipple(20, GOLD, reliefCirclePress(0)) : glassGrad(16, true));
            LinearLayout.LayoutParams ghLp = new LinearLayout.LayoutParams(dp(RELIEF ? 40 : 34), dp(RELIEF ? 40 : 34));
            ghLp.setMargins(dp(8), 0, 0, 0);
            topAct.addView(gHistBtn, ghLp);
            body.addView(topAct);
        } else {
            if (!NEO3) body.addView(btn("+ New goal", x -> goalDialog(-1)));
        }

        Cursor c = db.goals(false);
        int colIdxCol = c.getColumnIndex("color");
        long totSaved = 0, totTarget = 0; int reached = 0, totalGoals = c.getCount();
        ArrayList<Object[]> glist = new ArrayList<>();
        while (c.moveToNext()) {
            long id = Db.l(c, "id"), sv = Db.l(c, "saved"), tg = Db.l(c, "target");
            String gname = Db.s(c, "name"), cur = Db.s(c, "currency");
            long tts = c.isNull(c.getColumnIndexOrThrow("target_ts")) ? 0L : Db.l(c, "target_ts");
            int gCol = colIdxCol >= 0 ? c.getInt(colIdxCol) : 0;
            totSaved += db.conv(sv, cur, disp);
            totTarget += db.conv(tg, cur, disp);
            if (sv >= tg) reached++;
            glist.add(new Object[]{id, gname, sv, tg, cur, tts, gCol});
        }
        c.close();
        java.util.HashSet<Integer> usedGCols = new java.util.HashSet<>();
        for (Object[] g : glist) {
            long gid = (Long) g[0];
            int gCol = (Integer) g[6];
            boolean dup = (gCol == 0);
            if (!dup) {
                for (int uc : usedGCols) {
                    if (isColorTooSimilar(gCol, uc)) { dup = true; break; }
                }
            }
            if (dup) {
                gCol = nextUniqueBudgetColor(usedGCols);
                g[6] = gCol;
                db.saveGoalColor(gid, gCol);
            }
            usedGCols.add(gCol);
        }

        if (totalGoals > 0) {
            LinearLayout sum = card();
            sum.addView(tv("SAVINGS OVERVIEW (" + disp + ")", 11, DIM));
            sum.addView(row("Total saved", Db.fmt(totSaved, disp), GREEN));
            sum.addView(row("Total target", Db.fmt(totTarget, disp), TXT));
            long rem = Math.max(0, totTarget - totSaved);
            int opct = totTarget > 0 ? (int) Math.min(100, totSaved * 100 / totTarget) : 0;
            sum.addView(bar(totSaved, totTarget, GREEN));
            sum.addView(tv(opct + "% funded · " + reached + " of " + totalGoals + " reached" + (rem > 0 ? " · " + Db.fmt(rem, disp) + " remaining" : ""), 12, DIM));
            body.addView(sum);

            boolean showHomeTiles = !"0".equals(db.get("goal_tiles_home", "1"));
            boolean tileMode = !"0".equals(db.get("goal_view_tiles", "1"));
            LinearLayout optRow = new LinearLayout(this);
            Button bMode = btn("View: " + (tileMode ? "Tile cards" : "List"), x -> { db.set("goal_view_tiles", tileMode ? "0" : "1"); render(); });
            bMode.setSingleLine(true); bMode.setTextSize(12);
            Button bHome = btn("Home tiles: " + (showHomeTiles ? "On" : "Off"), x -> { db.set("goal_tiles_home", showHomeTiles ? "0" : "1"); render(); });
            bHome.setSingleLine(true); bHome.setTextSize(12);
            optRow.addView(bMode, w1()); optRow.addView(bHome, w1());
            body.addView(optRow);

            if (tileMode) {
                LinearLayout gc = goalsCard();
                if (gc != null) body.addView(gc);
            }
        }

        if (goalSort == 1) Collections.sort(glist, (a, b) -> ((String) b[1]).compareToIgnoreCase((String) a[1]));
        else if (goalSort == 2) Collections.sort(glist, (a, b) -> Long.compare(db.conv((Long) b[2], (String) b[4], disp), db.conv((Long) a[2], (String) a[4], disp)));
        else if (goalSort == 3) Collections.sort(glist, (a, b) -> Long.compare(db.conv((Long) a[2], (String) a[4], disp), db.conv((Long) b[2], (String) b[4], disp)));
        else if (goalSort == 4) Collections.sort(glist, (a, b) -> Long.compare(db.conv((Long) b[3], (String) b[4], disp), db.conv((Long) a[3], (String) a[4], disp)));
        else if (goalSort == 5) Collections.sort(glist, (a, b) -> Long.compare(db.conv((Long) a[3], (String) a[4], disp), db.conv((Long) b[3], (String) b[4], disp)));
        else Collections.sort(glist, (a, b) -> ((String) a[1]).compareToIgnoreCase((String) b[1]));

        if (totalGoals == 0) {
            LinearLayout cd = card();
            cd.addView(tv("Saving goals", 14, TXT));
            cd.addView(tv("No goals yet. Tap + New goal above to start saving.", 13, DIM));
            body.addView(cd);
        } else {
            for (int gi = 0; gi < glist.size(); gi++) {
                Object[] g = glist.get(gi);
                body.addView(goalWalletCard((Long) g[0], (String) g[1], (Long) g[2], (Long) g[3], (String) g[4], (Long) g[5], (Integer) g[6]));
            }
        }
        body.addView(tv("Saving goals only track your progress toward a target. They do not move money out of your accounts, so your account balances and reports stay unchanged.", 11, DIM));
    }
    void ensureUniqueGoalColorOnRestore(long gid) {
        Cursor c = db.goals(false);
        int colIdx = c.getColumnIndex("color");
        java.util.HashSet<Integer> used = new java.util.HashSet<>();
        int curCol = 0;
        while (c.moveToNext()) {
            long id = Db.l(c, "id");
            int col = colIdx >= 0 ? c.getInt(colIdx) : 0;
            if (id == gid) { curCol = col; continue; }
            if (col != 0) used.add(col);
        }
        c.close();
        boolean conflict = (curCol == 0);
        if (!conflict) {
            for (int u : used) {
                if (isColorTooSimilar(curCol, u)) { conflict = true; break; }
            }
        }
        if (conflict) {
            int newCol = nextUniqueBudgetColor(used);
            db.saveGoalColor(gid, newCol);
        }
    }
    void ensureUniqueBudgetColorOnRestore(long bid, long catId) {
        Cursor c = db.budgets();
        java.util.HashSet<Integer> used = new java.util.HashSet<>();
        long targetId = bid;
        int curCol = 0;
        while (c.moveToNext()) {
            long id = c.getLong(0);
            long cat = c.isNull(1) ? 0 : c.getLong(1);
            int col = c.getColumnCount() > 5 ? c.getInt(5) : 0;
            if ((bid >= 0 && id == bid) || (bid < 0 && cat == catId)) {
                targetId = id;
                curCol = col;
                continue;
            }
            if (col != 0) used.add(col);
        }
        c.close();
        if (targetId < 0) return;
        boolean conflict = (curCol == 0);
        if (!conflict) {
            for (int u : used) {
                if (isColorTooSimilar(curCol, u)) { conflict = true; break; }
            }
        }
        if (conflict) {
            int newCol = nextUniqueBudgetColor(used);
            db.saveBudgetColor(targetId, newCol);
        }
    }
    void showModLogDialog(final String kind, final long refId, final String titleName) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        Cursor mc = db.modLogs(kind, refId);
        int cnt = 0;
        while (mc.moveToNext()) {
            long oldA = mc.getLong(1), newA = mc.getLong(2), ts = mc.getLong(4);
            String cur = mc.getString(3), det = nz(mc.getString(5), "Amount edited");
            if (cnt++ > 0) {
                View div = new View(this);
                div.setBackgroundColor(TRACK);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
                dlp.setMargins(0, dp(8), 0, dp(8));
                box.addView(div, dlp);
            }
            TextView tvDet = tv(det, 13, TXT);
            tvDet.setTypeface(medium());
            box.addView(tvDet);
            if (oldA != newA) {
                TextView tvChg = tv(Db.fmt(oldA, cur) + "  →  " + Db.fmt(newA, cur), 15, CYAN);
                tvChg.setTypeface(fontBold());
                tvChg.setPadding(0, dp(2), 0, dp(2));
                box.addView(tvChg);
            }
            TextView tvTs = tv(dtf.format(new Date(ts)), 12, DIM);
            box.addView(tvTs);
        }
        mc.close();
        if (cnt == 0) box.addView(tv("No modifications recorded.", 13, DIM));
        new TB().setTitle("Modified · " + titleName).setView(wrap(box)).setPositiveButton("Close", null).show();
    }

    TextView modPillView(final String kind, final long refId, final String titleName) {
        TextView p = tv("Modified", 11, GOLD);
        p.setTypeface(medium());
        p.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable bg = rr(tint(GOLD, LIGHT ? 0x1A : 0x26), 10);
        bg.setStroke(dp(1), tint(GOLD, 0x55));
        p.setBackground(bg);
        p.setOnClickListener(v -> showModLogDialog(kind, refId, titleName));
        return p;
    }

    TextView ioTagPill(boolean isAdded) {
        int col = isAdded ? GREEN : RED;
        TextView p = tv(isAdded ? "Added" : "Taken out", 11, col);
        p.setTypeface(medium());
        p.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable bg = rr(tint(col, LIGHT ? 0x18 : 0x24), 10);
        bg.setStroke(dp(1), tint(col, 0x55));
        p.setBackground(bg);
        return p;
    }

    void showGoalCompletedDialog(String gName, String cur, long fixedAmt, long savedAmt) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(row("Fixed target amount", Db.fmt(fixedAmt, cur), TXT));
        box.addView(row("Total saved", Db.fmt(savedAmt, cur), GREEN));
        long extra = savedAmt - fixedAmt;
        if (extra > 0) {
            box.addView(row("Added more", "+" + Db.fmt(extra, cur), GREEN));
        } else {
            box.addView(row("Status", "Target reached", GREEN));
        }
        new TB().setTitle((extra > 0 ? "Over completed · " : "Completed · ") + gName)
                .setView(wrap(box)).setPositiveButton("Close", null).show();
    }

    void showBudgetCompletedDialog(String cName, String cur, long budgetAmt, long spentAmt) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(row("Budget amount", Db.fmt(budgetAmt, cur), TXT));
        box.addView(row("Total spent", Db.fmt(spentAmt, cur), spentAmt > budgetAmt ? RED : GREEN));
        long over = spentAmt - budgetAmt;
        if (over > 0) {
            box.addView(row("Spent more (over budget)", "+" + Db.fmt(over, cur), RED));
        } else {
            box.addView(row("Remaining", Db.fmt(Math.max(0, budgetAmt - spentAmt), cur), GREEN));
        }
        new TB().setTitle((over > 0 ? "Over budget · " : "Completed · ") + cName)
                .setView(wrap(box)).setPositiveButton("Close", null).show();
    }

    void goalHistoryPage() {
        backRow("History", tab == 1 ? null : "goal");
        if (goalHistFilter > 2) goalHistFilter = 0;

        String disp = db.get("disp", "INR");
        long totIn = 0, totOut = 0;
        int cntIn = 0, cntOut = 0;
        Cursor ht = db.allGoalTx();
        while (ht.moveToNext()) {
            long a = Db.l(ht, "amount");
            String gCur = Db.s(ht, "cur");
            long convAmt = db.conv(Math.abs(a), gCur, disp);
            if (a > 0) { totIn += convAmt; cntIn++; } else { totOut += convAmt; cntOut++; }
        }
        ht.close();

        LinearLayout sumCard = card();
        sumCard.addView(tv("SAVINGS ACTIVITY SUMMARY (" + disp + ")", 11, DIM));
        sumCard.addView(row("Total contributed (" + cntIn + ")", "+" + Db.fmt(totIn, disp), GREEN));
        sumCard.addView(row("Total withdrawn (" + cntOut + ")", "−" + Db.fmt(totOut, disp), RED));
        long net = totIn - totOut;
        sumCard.addView(row("Net saved", (net >= 0 ? "+" : "−") + Db.fmt(Math.abs(net), disp), net >= 0 ? GREEN : RED));
        body.addView(sumCard);

        String q = goalHistQuery.toLowerCase(Locale.getDefault());
        ArrayList<Object[]> compGoals = new ArrayList<>();
        Cursor cg = db.completedGoals();
        while (cg.moveToNext()) {
            long gid = Db.l(cg, "id"), sv = Db.l(cg, "saved"), tg = Db.l(cg, "target");
            int compAtIdx = cg.getColumnIndex("completed_at");
            long catTs = (compAtIdx >= 0 && !cg.isNull(compAtIdx)) ? cg.getLong(compAtIdx) : 0L;
            String gName = Db.s(cg, "name"), gCur = Db.s(cg, "currency");
            if (!q.isEmpty() && !gName.toLowerCase(Locale.getDefault()).contains(q)) continue;
            compGoals.add(new Object[]{gid, gName, sv, tg, gCur, catTs});
        }
        cg.close();

        if (!compGoals.isEmpty()) {
            TextView ch = tv("COMPLETED SAVINGS GOALS", 11, DIM);
            ch.setLetterSpacing(0.08f); ch.setTypeface(medium());
            ch.setPadding(dp(4), dp(4), dp(4), dp(2));
            body.addView(ch);
            for (Object[] cr : compGoals) {
                final long gid = (Long) cr[0], sv = (Long) cr[2], tg = (Long) cr[3];
                final String gName = (String) cr[1], gCur = (String) cr[4];
                LinearLayout gc = card();
                LinearLayout top = new LinearLayout(this);
                top.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout left = new LinearLayout(this);
                left.setOrientation(LinearLayout.VERTICAL);
                TextView nt = tv(gName, 16, TXT);
                nt.setTypeface(fontBold());
                left.addView(nt);
                LinearLayout pills = new LinearLayout(this);
                pills.setOrientation(LinearLayout.HORIZONTAL);
                pills.setPadding(0, dp(4), 0, 0);
                boolean isOverGoal = sv > tg && tg > 0;
                TextView compPill = tv(isOverGoal ? "Over completed" : "Completed", 11, GREEN);
                compPill.setTypeface(medium());
                compPill.setPadding(dp(8), dp(2), dp(8), dp(2));
                GradientDrawable cpBg = rr(tint(GREEN, LIGHT ? 0x18 : 0x26), 10);
                cpBg.setStroke(dp(1), tint(GREEN, 0x55));
                compPill.setBackground(cpBg);
                compPill.setOnClickListener(v -> showGoalCompletedDialog(gName, gCur, tg, sv));
                LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(-2, -2);
                cpLp.setMargins(0, 0, dp(6), 0);
                pills.addView(compPill, cpLp);
                if (db.modCount("GOAL", gid) > 0) {
                    pills.addView(modPillView("GOAL", gid, gName));
                }
                left.addView(pills);
                top.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
                TextView at = tv(Db.fmt(sv, gCur), 16, GREEN);
                at.setTypeface(fontBold());
                top.addView(at);
                gc.addView(top);
                gc.setOnClickListener(v -> goalHistoryDetailDialog(gid, gName, gCur, sv, tg));
                body.addView(gc);
            }
        }
    }

    void goalHistoryDetailDialog(final long gid, final String gName, final String gCur, final long sv, final long tg) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView headAmt = tv("Total saved: " + Db.fmt(sv, gCur) + " / " + Db.fmt(tg, gCur), 13, DIM);
        headAmt.setPadding(0, 0, 0, dp(8));
        box.addView(headAmt);

        Cursor c = db.goalTx(gid);
        int shown = 0;
        final AlertDialog[] holder = new AlertDialog[1];
        while (c.moveToNext()) {
            final long tid = Db.l(c, "id"), a = Db.l(c, "amount"), ts = Db.l(c, "ts");
            final String note = nz(Db.s(c, "note"), "");
            final boolean isAdded = a > 0;
            if (shown++ > 0) {
                View div = new View(this); div.setBackgroundColor(TRACK);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
                dlp.setMargins(0, dp(6), 0, dp(6));
                box.addView(div, dlp);
            }
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.VERTICAL);
            r.setPadding(0, dp(4), 0, dp(4));

            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(ioTagPill(isAdded));
            View sp = new View(this);
            top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1));
            TextView amtTv = tv((isAdded ? "+" : "−") + Db.fmt(Math.abs(a), gCur), 15, isAdded ? GREEN : RED);
            amtTv.setTypeface(medium());
            top.addView(amtTv);
            r.addView(top);

            TextView meta = tv(dtf.format(new Date(ts)) + (note.isEmpty() ? "" : " · " + note), 12, DIM);
            meta.setPadding(0, dp(4), 0, dp(6));
            r.addView(meta);

            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            Button bRes = btn("Restore", v -> { if (holder[0] != null) holder[0].dismiss(); confirmRestoreGoalEntry(tid, gid, a, gCur, gName); });
            bRes.setSingleLine(true);
            Button bDel = btn("Delete", v -> { if (holder[0] != null) holder[0].dismiss(); confirmDeleteGoalEntry(tid, gName); });
            bDel.setSingleLine(true);
            bDel.setTextColor(RED);
            btns.addView(bRes, w1());
            btns.addView(bDel, w1());
            r.addView(btns);
            box.addView(r);
        }
        c.close();
        if (shown == 0) box.addView(tv("No transactions recorded for this goal.", 13, DIM));

        AlertDialog.Builder b = new TB().setTitle(gName).setView(wrap(box))
                .setPositiveButton("Restore to Savings", (d, w) -> confirmRestoreGoal(gid, gName))
                .setNeutralButton("Delete Goal", (d, w) -> confirmDeleteCompletedGoal(gid, gName))
                .setNegativeButton("Close", null);
        holder[0] = b.create();
        holder[0].show();
        Button delB = holder[0].getButton(AlertDialog.BUTTON_NEUTRAL);
        if (delB != null) delB.setTextColor(RED);
    }

    void confirmDeleteCompletedGoal(final long gid, final String name) {
        confirmStyled("⚠️", "WARNING", "Delete " + name + "?",
                "This will permanently delete this completed goal and its activity entries from history.",
                "Delete", RED, () -> { db.deleteCompletedGoalPermanent(gid, name); toast("Deleted " + name); render(); });
    }
    void confirmDeleteGoalEntry(final long tid, final String name) {
        confirmStyled("⚠️", "WARNING", "Delete " + name + " entry?",
                "This will permanently delete this entry from your savings history.",
                "Delete", RED, () -> { db.deleteGoalTxPermanent(tid); toast("Deleted entry"); render(); });
    }
    void confirmRestoreGoal(final long gid, final String name) {
        confirmStyled("⚠️", "RESTORE GOAL", "Restore " + name + "?",
                "This will move " + name + " back to your active Saving goals page.",
                "Restore", GOLD, () -> confirmStyled("⚠️", "FINAL CONFIRMATION", "Confirm once again",
                        "Are you sure you want to restore \"" + name + "\"?",
                        "Yes, restore", GREEN, () -> { db.restoreGoal(gid); ensureUniqueGoalColorOnRestore(gid); toast("Restored " + name); render(); }));
    }

    void budgetHistoryPage() {
        backRow("History", null);
        if (budHistFilter > 2) budHistFilter = 0;

        String q = budHistQuery.toLowerCase(Locale.getDefault());
        final int[] fSel = {budHistFilter};
        body.addView(pillSelector(new String[]{"All", "Category", "Overall"}, fSel, 3, () -> { budHistFilter = fSel[0]; render(); }));

        String disp = db.get("disp", "INR");
        // Each item: {id, amt, ts, catId, cur, cName, note, isAdded(Boolean)}
        java.util.LinkedHashMap<Long, ArrayList<Object[]>> groups = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<Long, String> groupNames = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<Long, String> groupCurs = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<Long, Long> groupNet = new java.util.LinkedHashMap<>();

        Cursor be = db.budgetExpenses();
        while (be.moveToNext()) {
            long tid = be.getLong(0), a = be.getLong(1), ts = be.getLong(3), catId = be.getLong(6);
            String eCur = be.getString(2), cName = be.getString(5), eNote = nz(be.getString(4), "");
            if (budHistFilter == 1 && catId <= 0) continue;
            if (budHistFilter == 2 && catId > 0) continue;
            if (!q.isEmpty() && !cName.toLowerCase(Locale.getDefault()).contains(q) && !eNote.toLowerCase(Locale.getDefault()).contains(q)) continue;
            if (!groups.containsKey(catId)) {
                groups.put(catId, new ArrayList<>());
                groupNames.put(catId, cName);
                groupCurs.put(catId, eCur);
                groupNet.put(catId, 0L);
            }
            groups.get(catId).add(new Object[]{tid, a, ts, catId, eCur, cName, eNote, Boolean.FALSE});
            groupNet.put(catId, groupNet.get(catId) + db.conv(a, eCur, groupCurs.get(catId)));
        }
        be.close();

        Cursor bt = db.budgetTopups();
        while (bt.moveToNext()) {
            long bid = bt.getLong(0), a = bt.getLong(1), ts = bt.getLong(3), catId = bt.getLong(6);
            String bCur = bt.getString(2), cName = bt.getString(5), bNote = nz(bt.getString(4), "");
            if (budHistFilter == 1 && catId <= 0) continue;
            if (budHistFilter == 2 && catId > 0) continue;
            if (!q.isEmpty() && !cName.toLowerCase(Locale.getDefault()).contains(q) && !bNote.toLowerCase(Locale.getDefault()).contains(q)) continue;
            if (!groups.containsKey(catId)) {
                groups.put(catId, new ArrayList<>());
                groupNames.put(catId, cName);
                groupCurs.put(catId, bCur);
                groupNet.put(catId, 0L);
            }
            groups.get(catId).add(new Object[]{bid, a, ts, catId, bCur, cName, bNote, Boolean.TRUE});
        }
        bt.close();

        if (groups.isEmpty()) {
            LinearLayout empty = card();
            empty.addView(tv("No budget logs yet.", 13, DIM));
            body.addView(empty);
            return;
        }

        for (final Long catId : groups.keySet()) {
            final ArrayList<Object[]> items = groups.get(catId);
            Collections.sort(items, (x, y) -> Long.compare((Long) y[2], (Long) x[2]));
            final String cName = groupNames.get(catId);
            final String gCur = groupCurs.get(catId);
            long totOut = groupNet.get(catId);
            long totIn = 0;
            for (Object[] it : items) {
                if ((Boolean) it[7]) totIn += db.conv((Long) it[1], (String) it[4], gCur);
            }
            long displayAmt = totOut > 0 ? totOut : totIn;

            LinearLayout bc = card();
            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            TextView nt = tv(cName, 16, TXT);
            nt.setTypeface(fontBold());
            left.addView(nt);
            long budAmtConv = 0;
            int budCompFlag = 0;
            Cursor bci = db.budgetByCat(catId);
            if (bci.moveToFirst()) {
                budAmtConv = db.conv(bci.getLong(1), bci.getString(2), gCur);
                budCompFlag = bci.getInt(3);
            }
            bci.close();
            boolean isBudCompleted = (budCompFlag == 1) || (budAmtConv > 0 && totOut >= budAmtConv);
            boolean isBudOver = budAmtConv > 0 && totOut > budAmtConv;
            boolean hasMod = db.modCount("BUDGET", catId) > 0;
            if (isBudCompleted || hasMod) {
                LinearLayout pills = new LinearLayout(this);
                pills.setOrientation(LinearLayout.HORIZONTAL);
                pills.setPadding(0, dp(4), 0, 0);
                if (isBudCompleted) {
                    final long fBudAmt = budAmtConv;
                    final long fTotOut = totOut;
                    int pCol = isBudOver ? RED : GREEN;
                    TextView compPill = tv("Completed", 11, pCol);
                    compPill.setTypeface(medium());
                    compPill.setPadding(dp(8), dp(2), dp(8), dp(2));
                    GradientDrawable cpBg = rr(tint(pCol, LIGHT ? 0x18 : 0x26), 10);
                    cpBg.setStroke(dp(1), tint(pCol, 0x55));
                    compPill.setBackground(cpBg);
                    compPill.setOnClickListener(v -> showBudgetCompletedDialog(cName, gCur, fBudAmt, fTotOut));
                    LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(-2, -2);
                    cpLp.setMargins(0, 0, dp(6), 0);
                    pills.addView(compPill, cpLp);
                }
                if (hasMod) pills.addView(modPillView("BUDGET", catId, cName));
                left.addView(pills);
            }
            top.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
            TextView at = tv(Db.fmt(displayAmt, gCur), 16, totOut > 0 ? RED : GREEN);
            at.setTypeface(fontBold());
            top.addView(at);
            bc.addView(top);
            bc.setOnClickListener(v -> budgetGroupDetailDialog(cName, catId, items));
            body.addView(bc);
        }
    }

    void budgetGroupDetailDialog(final String cName, final long catId, final ArrayList<Object[]> items) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < items.size(); i++) {
            final Object[] bRow = items.get(i);
            final long eid = (Long) bRow[0], a = (Long) bRow[1], ts = (Long) bRow[2];
            final String eCur = (String) bRow[4], eNote = (String) bRow[6];
            final boolean isAdded = (Boolean) bRow[7];
            if (i > 0) {
                View div = new View(this); div.setBackgroundColor(TRACK);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
                dlp.setMargins(0, dp(6), 0, dp(6));
                box.addView(div, dlp);
            }
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.VERTICAL);
            r.setPadding(0, dp(4), 0, dp(4));

            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(ioTagPill(isAdded));
            View sp = new View(this);
            top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1));
            TextView amtTv = tv((isAdded ? "+" : "−") + Db.fmt(a, eCur), 15, isAdded ? GREEN : RED);
            amtTv.setTypeface(medium());
            top.addView(amtTv);
            r.addView(top);

            TextView meta = tv(dtf.format(new Date(ts)) + (eNote.isEmpty() ? "" : " · " + eNote), 12, DIM);
            meta.setPadding(0, dp(4), 0, dp(6));
            r.addView(meta);

            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            Button bRes = btn("Restore", v -> {
                if (holder[0] != null) holder[0].dismiss();
                if (isAdded) confirmRestoreBudgetTopup(eid, catId, a, eCur, cName);
                else confirmRestoreBudgetEntry(eid, catId, a, eCur, cName);
            });
            bRes.setSingleLine(true);
            Button bDel = btn("Delete", v -> {
                if (holder[0] != null) holder[0].dismiss();
                if (isAdded) confirmDeleteBudgetTopup(eid, cName);
                else confirmDeleteBudgetEntry(eid, cName);
            });
            bDel.setSingleLine(true);
            bDel.setTextColor(RED);
            btns.addView(bRes, w1());
            btns.addView(bDel, w1());
            r.addView(btns);
            box.addView(r);
        }
        holder[0] = new TB().setTitle(cName).setView(wrap(box)).setNegativeButton("Close", null).create();
        holder[0].show();
    }

    void confirmDeleteBudgetTopup(final long id, final String cName) {
        confirmStyled("⚠️", "WARNING", "Delete " + cName + " top-up?",
                "This will permanently delete this added entry from your budget history.",
                "Delete", RED, () -> { db.deleteBudgetTopupPermanent(id); toast("Deleted entry"); render(); });
    }
    void confirmRestoreBudgetTopup(final long id, final long catId, final long amt, final String cur, final String cName) {
        confirmStyled("⚠️", "RESTORE TOP-UP", "Restore " + Db.fmt(amt, cur) + " in " + cName + "?",
                "This will reverse this added top-up from your budget and remove it from history.",
                "Restore", GOLD, () -> confirmStyled("⚠️", "FINAL CONFIRMATION", "Confirm once again",
                        "Are you sure you want to reverse this " + Db.fmt(amt, cur) + " top-up?",
                        "Yes, restore", GREEN, () -> { db.restoreBudgetTopup(id, catId, amt); toast("Restored " + cName); render(); }));
    }
    void confirmDeleteBudgetEntry(final long tid, final String cName) {
        confirmStyled("\u26A0\uFE0F", "WARNING", "Delete " + cName + " entry?",
                "This will permanently delete this entry from your budget history.",
                "Delete", RED, () -> { db.deleteBudgetExpensePermanent(tid); toast("Deleted entry"); render(); });
    }
    void confirmRestoreGoalEntry(final long tid, final long gid, final long amt, final String cur, final String name) {
        String kind = amt > 0 ? "contribution" : "withdrawal";
        confirmStyled("\u26A0\uFE0F", "RESTORE ENTRY", "Restore " + name + " entry?",
                "This will reverse this " + kind + " of " + Db.fmt(Math.abs(amt), cur) + " and reopen the goal if it was completed.",
                "Restore", GOLD, () -> confirmStyled("\u26A0\uFE0F", "FINAL CONFIRMATION", "Confirm once again",
                        "Are you sure you want to restore this entry?",
                        "Yes, restore", GREEN, () -> { db.delGoalTx(tid); db.restoreGoal(gid); ensureUniqueGoalColorOnRestore(gid); toast("Restored " + name); render(); }));
    }
    void confirmRestoreBudgetEntry(final long tid, final long catId, final long amt, final String cur, final String cName) {
        confirmStyled("\u26A0\uFE0F", "RESTORE ENTRY", "Restore " + Db.fmt(amt, cur) + " in " + cName + "?",
                "This will reverse this expense, restore the amount to your budget, and reopen the budget if it was completed.",
                "Restore", GOLD, () -> confirmStyled("\u26A0\uFE0F", "FINAL CONFIRMATION", "Confirm once again",
                        "Are you sure you want to restore this " + Db.fmt(amt, cur) + " entry?",
                        "Yes, restore", GREEN, () -> { db.trash(tid, true, cName + " " + Db.fmt(amt, cur)); db.restoreBudgetByCategory(catId); ensureUniqueBudgetColorOnRestore(-1, catId); toast("Restored " + cName); render(); }));
    }
    void confirmRestoreBudget(final long bid, final String name) {
        confirmStyled("\u26A0\uFE0F", "RESTORE BUDGET", "Restore " + name + "?",
                "This will move " + name + " back to your active Budgets page.",
                "Restore", GOLD, () -> confirmStyled("\u26A0\uFE0F", "FINAL CONFIRMATION", "Confirm once again",
                        "Are you sure you want to restore \"" + name + "\"?",
                        "Yes, restore", GREEN, () -> { db.restoreBudget(bid); ensureUniqueBudgetColorOnRestore(bid, -1); toast("Restored " + name); render(); }));
    }
    void goalDetail() {
        Cursor c = db.goalOne(goalId); if (!c.moveToFirst()) { c.close(); sub = (tab == 1 ? null : "goal"); render(); return; }
        final String name = Db.s(c, "name"), cur = Db.s(c, "currency"); final long sv = Db.l(c, "saved"), tg = Db.l(c, "target"); String note = nz(Db.s(c, "note"), "");
        String by = c.isNull(c.getColumnIndexOrThrow("target_ts")) ? "none" : df.format(new Date(Db.l(c, "target_ts"))); c.close();
        backRow(name, tab == 1 ? null : "goal");
        LinearLayout cd = card(); cd.addView(row("Saved", Db.fmt(sv, cur), GREEN)); cd.addView(row("Target", Db.fmt(tg, cur), TXT)); cd.addView(bar(sv, tg, GOLD));
        cd.addView(tv((tg > 0 ? sv * 100 / tg : 0) + "% · " + (sv >= tg ? "Goal reached" : Db.fmt(tg - sv, cur) + " remaining") + "\nTarget date: " + by + (note.isEmpty() ? "" : "\nNote: " + note), 12, DIM)); body.addView(cd);
        LinearLayout ab = new LinearLayout(this);
        ab.addView(btn("Contribute", x -> goalTxDialog(goalId, name, cur, false)), w1()); ab.addView(btn("Withdraw", x -> goalTxDialog(goalId, name, cur, true)), w1()); body.addView(ab);
        if (sv < tg) {
            LinearLayout qb = new LinearLayout(this);
            long[] presets = {50000L, 100000L, 500000L};
            for (final long pa : presets) {
                Button pq = btn("+" + Db.sym(cur) + (pa / 100), x -> {
                    db.addGoalTx(goalId, pa, System.currentTimeMillis(), "Quick save", name);
                    if (sv + pa >= tg) {
                        toast("Goal completed! Moved to History");
                        cd.animate().alpha(0f).translationY(-dp(8)).setDuration(260).withEndAction(() -> { sub = (tab == 1 ? null : "goal"); render(); }).start();
                    } else {
                        toast("Added " + Db.fmt(pa, cur)); render();
                    }
                });
                pq.setSingleLine(true); pq.setTextSize(12);
                qb.addView(pq, w1());
            }
            body.addView(qb);
        }
        LinearLayout ab2 = new LinearLayout(this);
        ab2.addView(btn("Edit goal", x -> goalDialog(goalId)), w1());
        ab2.addView(btn("Delete goal", x -> confirm("Delete this goal?", "It moves to the Recycle Bin and can be restored.", () -> { db.trashGoal(goalId, true, name); sub = (tab == 1 ? null : "goal"); render(); })), w1()); body.addView(ab2);
        LinearLayout hl = card();
        hl.addView(tv("Contributions & withdrawals", 13, DIM));
        if (sv > tg) {
            LinearLayout notice = new LinearLayout(this);
            notice.setOrientation(LinearLayout.VERTICAL);
            notice.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable nBg = rr(tint(GOLD, LIGHT ? 0x1A : 0x26), 14);
            nBg.setStroke(Math.max(1, dp(1)), tint(GOLD, 0x66));
            notice.setBackground(nBg);
            LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(-1, -2);
            nLp.setMargins(0, dp(8), 0, dp(6));
            TextView nTv = tv("Extra saved: " + Db.fmt(sv - tg, cur) + " above your " + Db.fmt(tg, cur) + " target", 12, LIGHT ? TXT : GOLD);
            nTv.setTypeface(medium());
            notice.addView(nTv);
            hl.addView(notice, nLp);
        }
        Cursor t = db.goalTx(goalId);
        while (t.moveToNext()) {
            final long tid = Db.l(t, "id"); final long a = Db.l(t, "amount"); final String when = dtf.format(new Date(Db.l(t, "ts")));
            LinearLayout w = new LinearLayout(this); w.setOrientation(LinearLayout.VERTICAL); w.setPadding(0, dp(6), 0, dp(6));
            w.addView(row((a > 0 ? "Contribution" : "Withdrawal") + " · " + when, (a > 0 ? "+" : "-") + Db.fmt(Math.abs(a), cur), a > 0 ? GREEN : RED));
            if (!nz(Db.s(t, "note"), "").isEmpty()) w.addView(tv(Db.s(t, "note"), 12, DIM));
            hl.addView(w);
        }
        if (t.getCount() == 0) hl.addView(tv("No entries yet.", 13, DIM));
        t.close(); body.addView(hl);
    }
    void goalDialog(final long id) {
        String nm = "", cu = db.get("disp", "INR"), no = ""; long tg = 0; final long[] by = {0};
        if (id >= 0) { Cursor c = db.goalOne(id); if (c.moveToFirst()) { nm = Db.s(c, "name"); cu = Db.s(c, "currency"); tg = Db.l(c, "target"); no = nz(Db.s(c, "note"), ""); if (!c.isNull(c.getColumnIndexOrThrow("target_ts"))) by[0] = Db.l(c, "target_ts"); } c.close(); }
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText et = heroAmount("0.00", tg);
        final EditText en = edit("Goal name (e.g. Emergency fund)", InputType.TYPE_CLASS_TEXT); en.setText(nm);
        final int[] curSel = {Math.max(0, Arrays.asList(Db.CUR).indexOf(cu))};
        final EditText eo = edit("Notes (optional)", InputType.TYPE_CLASS_TEXT); eo.setText(no); final View bb = optDate(by, "No target date");
        f.addView(label("Target amount")); f.addView(et);
        f.addView(label("Goal name")); f.addView(en);
        if (id < 0) {
            f.addView(label("Currency")); f.addView(pillSelector(Db.CUR, curSel, 3, null));
        } else {
            f.addView(label("Currency (fixed: " + cu + ")"));
        }
        f.addView(label("Target date (long-press to clear)")); f.addView(bb); f.addView(eo);
        final AlertDialog dlg = new TB().setTitle(id < 0 ? "New goal" : "Edit goal").setView(wrap(f)).setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        final long origTg = tg;
        final String origCu = cu;
        final String origNm = nm;
        final String origNo = no;
        final long origBy = by[0];
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String n = en.getText().toString().trim(); if (n.isEmpty()) { toast("Enter a goal name"); return; }
            long a = Db.parse(et.getText().toString()); if (a <= 0) { toast("Enter a valid target amount"); return; }
            String newNo = eo.getText().toString().trim();
            ContentValues cv = new ContentValues(); cv.put("name", n); cv.put("target", a); cv.put("currency", Db.CUR[curSel[0]]);
            if (by[0] > 0) cv.put("target_ts", by[0]); else cv.putNull("target_ts"); cv.put("note", newNo);
            if (id >= 0) {
                if (a != origTg) db.logMod("GOAL", id, origTg, a, origCu, "Target amount edited");
                if (!n.equals(origNm)) db.logMod("GOAL", id, 0, 0, origCu, "Name edited: " + origNm + " → " + n);
                if (by[0] != origBy) db.logMod("GOAL", id, 0, 0, origCu, "Target date edited");
                if (!newNo.equals(origNo)) db.logMod("GOAL", id, 0, 0, origCu, "Notes edited");
            }
            db.saveGoal(id, cv); dlg.dismiss(); render();
        });
    }
    void goalTxDialog(final long goal, final String name, String cur, final boolean withdraw) {
        final long[] ts = {System.currentTimeMillis()}; LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText ea = heroAmount("0.00", 0); f.addView(label("Amount (" + cur + ")")); final EditText en = edit("Note (optional)", InputType.TYPE_CLASS_TEXT);
        f.addView(ea); f.addView(label("Date")); f.addView(dateField(ts, "Select date", false)); f.addView(en);
        final AlertDialog dlg = new TB().setTitle(withdraw ? "Withdraw from goal" : "Contribute to goal").setView(wrap(f)).setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            long a = Db.parse(ea.getText().toString()); if (a <= 0) { toast("Enter a valid amount"); return; }
            boolean wasDone = false;
            Cursor gBefore = db.goalOne(goal);
            if (gBefore.moveToFirst()) wasDone = gBefore.getInt(gBefore.getColumnIndexOrThrow("completed")) == 1;
            gBefore.close();
            String err = db.addGoalTx(goal, withdraw ? -a : a, ts[0], en.getText().toString().trim(), name); if (err != null) { toast(err); return; }
            dlg.dismiss();
            boolean nowDone = false;
            if (!withdraw) {
                Cursor gAfter = db.goalOne(goal);
                if (gAfter.moveToFirst()) nowDone = gAfter.getInt(gAfter.getColumnIndexOrThrow("completed")) == 1;
                gAfter.close();
            }
            if (!withdraw && !wasDone && nowDone) {
                toast("Goal completed! Moved to History");
                View targetCard = body.findViewWithTag("goal_" + goal);
                if (targetCard != null) {
                    targetCard.animate().alpha(0f).translationY(-dp(10)).scaleX(0.96f).scaleY(0.96f).setDuration(320)
                            .withEndAction(() -> render()).start();
                } else {
                    body.animate().alpha(0.25f).setDuration(280).withEndAction(() -> {
                        body.setAlpha(1f);
                        if ("goald".equals(sub)) sub = (tab == 1 ? null : "goal");
                        render();
                    }).start();
                }
            } else {
                render();
            }
        });
    }

    // ---------- Calendar ----------
    void calPage() {
        backRow("Calendar"); final String disp = db.get("disp", "INR"); long[] mr = Db.monthRange(calOff);
        LinearLayout nv = new LinearLayout(this); nv.setGravity(Gravity.CENTER_VERTICAL);
        nv.addView(btn("‹", x -> { calOff--; calDay = 0; render(); }), new LinearLayout.LayoutParams(0, -2, 1));
        TextView mt = tv(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(new Date(mr[0])), 16, TXT); mt.setGravity(Gravity.CENTER); nv.addView(mt, new LinearLayout.LayoutParams(0, -2, 3));
        nv.addView(btn("›", x -> { calOff++; calDay = 0; render(); }), new LinearLayout.LayoutParams(0, -2, 1)); body.addView(nv);
        long[][] dt = db.dayTotals(mr[0], mr[1], disp);
        Calendar c = Calendar.getInstance(); c.setTimeInMillis(mr[0]); int dim = c.getActualMaximum(Calendar.DAY_OF_MONTH), lead = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        LinearLayout grid = card(); LinearLayout hr = new LinearLayout(this);
        for (String dn : new String[]{"M", "T", "W", "T", "F", "S", "S"}) { TextView t = tv(dn, 12, DIM); t.setGravity(Gravity.CENTER); hr.addView(t, w1()); }
        grid.addView(hr); int day = 1;
        for (int wk = 0; wk < 6 && day <= dim; wk++) {
            LinearLayout wr = new LinearLayout(this);
            for (int d = 0; d < 7; d++) {
                if ((wk == 0 && d < lead) || day > dim) { wr.addView(new View(this), w1()); continue; }
                final int dd = day; long[] x = dt[day]; int col = x[2] == 0 ? DIM : x[0] > 0 && x[1] > 0 ? GOLD : x[1] > 0 ? RED : x[0] > 0 ? GREEN : GOLD;
                TextView t = tv(day + (x[2] > 0 ? "\n●" : "\n "), 14, x[2] > 0 ? col : TXT); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(6), 0, dp(6));
                if (day == calDay) { GradientDrawable g = new GradientDrawable(); g.setColor(GOLD); g.setCornerRadius(dp(14)); t.setBackground(g); t.setTextColor(0xFFFFFFFF); } else t.setBackground(rowRipple());
                t.setOnClickListener(v -> { calDay = dd; render(); }); wr.addView(t, w1()); day++;
            }
            grid.addView(wr);
        }
        grid.addView(tv("● marks days with activity: green income, red expenses, gold both or transfers only.", 11, DIM)); body.addView(grid);
        if (calDay > 0) {
            Calendar dc = Calendar.getInstance(); dc.setTimeInMillis(mr[0]); dc.set(Calendar.DAY_OF_MONTH, calDay);
            Db.Filt f = new Db.Filt(); f.from = dc.getTimeInMillis(); dc.add(Calendar.DAY_OF_MONTH, 1); f.to = dc.getTimeInMillis();
            LinearLayout cd = card(); cd.addView(tv(new SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(new Date(f.from)), 14, TXT));
            cd.addView(row("Income", Db.fmt(dt[calDay][0], disp), GREEN)); cd.addView(row("Expenses", Db.fmt(dt[calDay][1], disp), RED));
            Cursor tc = db.txList(f, false, 0); while (tc.moveToNext()) cd.addView(txRow(tc, false));
            if (tc.getCount() == 0) cd.addView(tv("No transactions on this day.", 13, DIM)); tc.close(); body.addView(cd);
        }
    }

    // ---------- UPI refund / reconcile ----------
    void upiMenu(final long id) {
        Cursor c = db.upiOne(id); if (!c.moveToFirst()) { c.close(); return; }
        final boolean canRefund = "SENT".equals(Db.s(c, "direction")) && "SUCCESS".equals(Db.s(c, "status")) && Db.l(c, "refunded") < Db.l(c, "amount");
        final boolean rec = Db.l(c, "reconciled") == 1; final String cur = Db.s(c, "currency"); final long left = Db.l(c, "amount") - Db.l(c, "refunded"); c.close();
        ArrayList<String> items = new ArrayList<>(); items.add("View / edit"); if (canRefund) items.add("Record refund"); items.add(rec ? "Mark as not reconciled" : "Mark as reconciled");
        final String[] arr = items.toArray(new String[0]);
        pick("UPI record", arr, i -> {
            if (arr[i].equals("View / edit")) upiDialog(id);
            else if (arr[i].equals("Record refund")) {
                final EditText ea = edit("Refund amount", DEC); ea.setText(String.format(Locale.US, "%.2f", left / 100.0));
                LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.addView(label("Refund received (up to " + Db.fmt(left, cur) + ")")); f.addView(ea);
                f.addView(tv("\nA full refund marks the payment Refunded and removes it from spending. A partial refund reduces the spending by that amount.", 11, DIM));
                new TB().setTitle("Record refund").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> {
                    String err = db.refundUpi(id, Db.parse(ea.getText().toString())); if (err != null) toast(err); else { toast("Refund recorded"); render(); }
                }).show();
            } else { db.getWritableDatabase().execSQL("UPDATE upi SET reconciled=? WHERE id=?", new Object[]{rec ? 0 : 1, id}); render(); }
        });
    }

    // ---------- CSV import & reconciliation ----------
    void mapDialog(final Runnable after) {
        String[] hd = csvData.get(0); final String[] opts = new String[hd.length + 1]; opts[0] = "(not used)"; for (int i = 0; i < hd.length; i++) opts[i + 1] = hd[i].isEmpty() ? "Column " + (i + 1) : hd[i];
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); final Spinner[] sp = new Spinner[Csv.NFIELDS];
        for (int i = 0; i < Csv.NFIELDS; i++) { sp[i] = spin(opts); sp[i].setSelection(csvMap[i] + 1); f.addView(label(Csv.FIELD_NAMES[i])); f.addView(sp[i]); }
        f.addView(tv("\nUse either Amount plus a Type column (or a signed amount), or separate Debit and Credit columns.", 11, DIM));
        new TB().setTitle("Match columns").setView(wrap(f)).setNegativeButton("Cancel", null)
                .setPositiveButton("Use these", (d, w) -> { for (int i = 0; i < Csv.NFIELDS; i++) csvMap[i] = sp[i].getSelectedItemPosition() - 1; after.run(); }).show();
    }
    String mapText() {
        StringBuilder b = new StringBuilder("Columns used:\n"); String[] hd = csvData.get(0);
        for (int i = 0; i < Csv.NFIELDS; i++) b.append("  ").append(Csv.FIELD_NAMES[i]).append(" → ").append(csvMap[i] >= 0 && csvMap[i] < hd.length ? hd[csvMap[i]] : "—").append('\n');
        return b.toString();
    }
    String problems(List<Csv.Row> rows) {
        StringBuilder b = new StringBuilder(); int n = 0;
        for (Csv.Row r : rows) if (r.error != null) { if (n < 12) b.append("  Line ").append(r.line).append(": ").append(r.error).append('\n'); n++; }
        if (n > 12) b.append("  …and ").append(n - 12).append(" more\n");
        return b.toString();
    }
    void importPreview() {
        final List<Csv.Row> rows = Csv.build(csvData, csvMap); final String cur = db.accCur(csvAcc); int ok = 0, dup = 0, bad = 0; HashSet<String> seen = new HashSet<>();
        for (Csv.Row r : rows) {
            if (r.error != null) { bad++; continue; }
            r.dup = db.possibleDuplicate(csvAcc, r.credit ? "INCOME" : "EXPENSE", r.amount, r.ts, r.ref) || (!r.ref.isEmpty() && !seen.add(r.ref));
            if (r.dup) dup++; else ok++;
        }
        final int fok = ok, fdup = dup;
        StringBuilder m = new StringBuilder("Into account: " + db.accName(csvAcc) + " (" + cur + ")\nRows read: " + rows.size() + "\nReady to import: " + ok + "\nPossible duplicates (skipped unless you choose otherwise): " + dup + "\nInvalid (never imported): " + bad + "\n\n" + mapText());
        if (bad > 0) m.append("\nInvalid rows:\n").append(problems(rows));
        m.append("\nAmounts are taken as ").append(cur).append(". Nothing is imported until you confirm.\n\nFirst rows:\n"); int n = 0;
        for (Csv.Row r : rows) if (r.error == null && n++ < 5) m.append("  ").append(df.format(new Date(r.ts))).append("  ").append(r.credit ? "+" : "-").append(Db.fmt(r.amount, cur)).append("  ").append(r.note).append(r.dup ? "  [duplicate?]" : "").append('\n');
        new TB().setTitle("Import preview").setMessage(m.toString()).setNegativeButton("Cancel", null)
                .setPositiveButton(ok > 0 ? "Import " + ok + " rows" : "Nothing to import", (d, w) -> doImport(rows, false))
                .setNeutralButton("More…", (d, w) -> pick("More", new String[]{"Change columns", "Import including " + fdup + " possible duplicates"}, i -> {
                    if (i == 0) mapDialog(this::importPreview); else confirm("Import duplicates?", "These rows look like transactions you already have.", () -> doImport(rows, true)); })).show();
    }
    void doImport(List<Csv.Row> rows, boolean withDups) {
        String cur = db.accCur(csvAcc); ArrayList<ContentValues> out = new ArrayList<>();
        for (Csv.Row r : rows) {
            if (r.error != null || (r.dup && !withDups)) continue;
            String kind = r.credit ? "INCOME" : "EXPENSE"; ContentValues cv = new ContentValues();
            cv.put("kind", kind); cv.put("amount", r.amount); cv.put("currency", cur); cv.put("ts", r.ts); cv.put("note", r.note); cv.put("account_id", csvAcc); cv.put("method", "Other");
            long cat = db.catByName(r.category, kind); if (cat > 0) cv.put("category_id", cat); if (!r.ref.isEmpty()) cv.put("ref", r.ref);
            out.add(cv);
        }
        if (out.isEmpty()) { toast("No rows to import"); return; }
        try { int n = db.insertImported(out, csvName); toast(n + " transactions imported"); render(); } catch (Exception e) { toast("Import failed, nothing was imported: " + e.getMessage()); }
    }
    void reconPreview() {
        final List<Csv.Row> rows = Csv.build(csvData, csvMap); final LinkedHashSet<Long> matched = new LinkedHashSet<>(); int bad = 0, nomatch = 0; long lo = Long.MAX_VALUE, hi = 0;
        StringBuilder miss = new StringBuilder(), odd = new StringBuilder();
        for (Csv.Row r : rows) {
            if (r.error != null) { bad++; continue; }
            lo = Math.min(lo, r.ts); hi = Math.max(hi, r.ts);
            long id = db.matchUpi(r.ref, r.credit, r.amount, r.ts);
            if (id >= 0) {
                matched.add(id); Cursor c = db.upiOne(id);
                if (c.moveToFirst() && !"SUCCESS".equals(Db.s(c, "status")) && !"REFUNDED".equals(Db.s(c, "status"))) odd.append("  ").append(df.format(new Date(r.ts))).append(" ").append(Db.fmt(r.amount, "INR")).append(" is ").append(cap(Db.s(c, "status"))).append(" in the app but appears on the statement\n");
                c.close();
            } else { if (nomatch < 12) miss.append("  ").append(df.format(new Date(r.ts))).append("  ").append(r.credit ? "+" : "-").append(r.amount / 100.0).append("  ").append(r.note).append('\n'); nomatch++; }
        }
        StringBuilder m = new StringBuilder("Statement rows: " + rows.size() + "\nMatched to your UPI records: " + matched.size() + "\nOn statement, not in app: " + nomatch + "\nInvalid rows: " + bad + "\n\n" + mapText());
        if (bad > 0) m.append("\nInvalid rows:\n").append(problems(rows));
        if (nomatch > 0) m.append("\nOn the statement but not recorded in the app:\n").append(miss);
        if (odd.length() > 0) m.append("\nCheck these:\n").append(odd);
        if (hi > 0) {
            Cursor u = db.upiUnreconciled(dayStart(lo), dayStart(hi) + 86400000L); StringBuilder x = new StringBuilder(); int n = 0;
            while (u.moveToNext()) if (!matched.contains(Db.l(u, "id"))) { if (n < 12) x.append("  ").append(df.format(new Date(Db.l(u, "ts")))).append("  ").append(Db.s(u, "direction").equals("SENT") ? "-" : "+").append(Db.l(u, "amount") / 100.0).append("  ").append(nz(Db.s(u, "contact"), "")).append(" [").append(cap(Db.s(u, "status"))).append("]\n"); n++; }
            u.close(); if (n > 0) m.append("\nIn the app for this period but not on the statement (").append(n).append("):\n").append(x);
        }
        new TB().setTitle("Reconciliation preview").setMessage(m.toString()).setNegativeButton("Cancel", null)
                .setPositiveButton(matched.isEmpty() ? "No matches" : "Mark " + matched.size() + " matched", (d, w) -> { if (!matched.isEmpty()) { db.markReconciled(matched); toast("Marked as reconciled"); render(); } })
                .setNeutralButton("Change columns", (d, w) -> mapDialog(this::reconPreview)).show();
    }

    // ================= v4: security, theme, receipts, exports, auto backup =================
    final ArrayList<Dialog> open = new ArrayList<>();
    FrameLayout frame; View lockView; long stoppedAt = 0; boolean external = false;
    long rcptTx = -1, rcptUpi = -1; String rcptSrc = null, rcptSrcName = null, upiPendingRcpt = null, upiPendingRcptName = null; TextView upiAttachLbl = null; File restoreTmp = null;
    String expKind = "tx"; final Db.Filt xf = new Db.Filt();
    long customFrom = 0, customTo = 0; static boolean skipLockOnce = false;
    static final String[] FMT = {"CSV (spreadsheet)", "Excel (.xlsx)", "PDF report"};

    /** AlertDialog builder that remembers its dialogs so they can be closed when the app locks. */
    void styleTBDialog(final AlertDialog d) {
        if (d == null) return;
        final android.view.Window w = d.getWindow();
        if (w != null) {
            w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            attachSwipeUpHideKeyboard(w.getDecorView());
            final android.view.Window.Callback origCb = w.getCallback();
            if (origCb != null && !java.lang.reflect.Proxy.isProxyClass(origCb.getClass())) {
                w.setCallback((android.view.Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                        android.view.Window.Callback.class.getClassLoader(),
                        new Class<?>[]{android.view.Window.Callback.class},
                        (proxy, method, args) -> {
                            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof MotionEvent) {
                                handleKeyboardTouch(w.getDecorView(), w.getCurrentFocus(), (MotionEvent) args[0]);
                            }
                            try {
                                return method.invoke(origCb, args);
                            } catch (java.lang.reflect.InvocationTargetException ite) {
                                throw ite.getCause() != null ? ite.getCause() : ite;
                            }
                        }));
            }
            if ("liquid".equals(THEME)) {
                w.setBackgroundDrawable(liquidGlassDrawable(24, false, true));
            } else if ("aurora".equals(THEME)) {
                w.setBackgroundDrawable(auroraGlass(24, false, true));
            } else if (neo()) {
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.setDimAmount(LIGHT ? 0.42f : 0.72f);
                w.setGravity(Gravity.CENTER);
                android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
                int maxW = Math.min(dp(420), Math.round(dm.widthPixels * 0.90f));
                w.setLayout(maxW, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                if (NEO3) {
                    w.setDimAmount(LIGHT ? 0.42f : 0.62f);
                    w.setWindowAnimations(R.style.MFDialogAnim_SoftLedger);
                    GradientDrawable rdbg = new GradientDrawable();
                    rdbg.setCornerRadius(dp(24));
                    rdbg.setColor(LIGHT ? 0xFFE9EDF2 : 0xFF23262B);
                    rdbg.setStroke(Math.max(1, dp(1)), LIGHT ? 0x141D232E : 0x14FFFFFF);
                    w.setBackgroundDrawable(rdbg);
                } else if (RELIEF) {
                    GradientDrawable rdbg = new GradientDrawable();
                    rdbg.setCornerRadius(dp(22));
                    rdbg.setColor(BG);
                    rdbg.setStroke(Math.max(1, dp(1)), LIGHT ? 0x99FFFFFF : 0x18FFFFFF);
                    w.setBackgroundDrawable(rdbg);
                } else {
                    w.setBackgroundDrawable(neoRaised(26, false));
                }
                if (w.getDecorView() instanceof android.view.ViewGroup) {
                    android.view.ViewGroup dv = (android.view.ViewGroup) w.getDecorView();
                    dv.setClipChildren(false);
                    dv.setClipToPadding(false);
                }
            } else {
                GradientDrawable dbg = new GradientDrawable();
                dbg.setCornerRadius(dp(24));
                dbg.setColor(solidDark() ? (auroraLike() ? 0xFF20243D : 0xFF0B0B10) : 0xFFFFFFFF);
                dbg.setStroke(Math.max(1, dp(1)), STROKE);
                w.setBackgroundDrawable(dbg);
            }
        }

        if (neo()) {
            android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
            int titleId = getResources().getIdentifier("alertTitle", "id", "android");
            int titleTplId = getResources().getIdentifier("title_template", "id", "android");
            int topPanelId = getResources().getIdentifier("topPanel", "id", "android");
            int divId = getResources().getIdentifier("titleDivider", "id", "android");
            int divNoCustId = getResources().getIdentifier("titleDividerNoCustom", "id", "android");
            int scrollId = getResources().getIdentifier("scrollView", "id", "android");
            int contentId = getResources().getIdentifier("contentPanel", "id", "android");

            if (divId != 0) { View dv = d.findViewById(divId); if (dv != null) dv.setVisibility(View.GONE); }
            if (divNoCustId != 0) { View dv = d.findViewById(divNoCustId); if (dv != null) dv.setVisibility(View.GONE); }
            if (topPanelId != 0) {
                View tp = d.findViewById(topPanelId);
                if (tp instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) tp).setClipChildren(false);
                    ((android.view.ViewGroup) tp).setClipToPadding(false);
                }
            }

            TextView titleTv = titleId != 0 ? d.findViewById(titleId) : null;
            View titleTpl = titleTplId != 0 ? d.findViewById(titleTplId) : null;
            if (titleTpl != null) {
                titleTpl.setPadding(dp(RELIEF ? 18 : 22), dp(RELIEF ? 16 : 20), dp(RELIEF ? 18 : 22), dp(RELIEF ? 4 : 8));
                if (titleTpl instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) titleTpl).setClipChildren(false);
                    ((android.view.ViewGroup) titleTpl).setClipToPadding(false);
                }
            }
            if (titleTv != null) {
                titleTv.setTextSize(18f);
                titleTv.setTypeface(fontBold());
                titleTv.setTextColor(TXT);
                titleTv.setIncludeFontPadding(false);
                titleTv.setSingleLine(false);
                titleTv.setMaxLines(2);
                titleTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                neoText(titleTv, 18, TXT);

                CharSequence cs = titleTv.getText();
                String tLow = cs != null ? cs.toString().toLowerCase(Locale.US) : "";
                boolean isWarn = tLow.contains("delete") || tLow.contains("replace") || tLow.contains("remove")
                        || tLow.contains("reset") || tLow.contains("clear") || tLow.contains("restore");
                boolean isErr = tLow.contains("can't") || tLow.contains("invalid") || tLow.contains("missing");
                boolean isInfo = isErr || tLow.contains("recovery code") || tLow.contains("preview")
                        || tLow.contains("over budget") || tLow.contains("completed") || tLow.contains("modified");
                if ((isWarn || isInfo) && titleTpl instanceof LinearLayout && titleTpl.findViewWithTag("mf_modal_badge") == null) {
                    int bCol = isWarn ? (tLow.contains("restore") && !tLow.contains("can't") ? 0xFFF59E0B : RED)
                            : (isErr ? RED : CYAN);
                    int bIcon = isWarn ? R.drawable.ic_neo_modal_warning : R.drawable.ic_neo_modal_info;
                    LinearLayout badge = new LinearLayout(this);
                    badge.setTag("mf_modal_badge");
                    badge.setGravity(Gravity.CENTER);
                    badge.setBackground(neoInset(11, true));
                    ImageView biv = new ImageView(this);
                    biv.setImageDrawable(neoShadowDrawable(bIcon, bCol));
                    badge.addView(biv, new LinearLayout.LayoutParams(dp(18), dp(18)));
                    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                    bLp.setMargins(0, 0, dp(12), 0);
                    ((LinearLayout) titleTpl).addView(badge, 0, bLp);
                    ((LinearLayout) titleTpl).setGravity(Gravity.CENTER_VERTICAL);
                }
            }

            TextView msgTv = d.findViewById(android.R.id.message);
            if (msgTv != null) {
                msgTv.setTextSize(14.5f);
                msgTv.setTextColor(LIGHT ? 0xFF334155 : 0xFFCBD5E1);
                msgTv.setLineSpacing(dp(3), 1.0f);
                msgTv.setPadding(dp(22), dp(6), dp(22), dp(RELIEF ? 8 : 14));
            }

            if (scrollId != 0) {
                View sv = d.findViewById(scrollId);
                if (sv != null && sv.getLayoutParams() != null) {
                    int maxContentH = Math.round(dm.heightPixels * 0.62f);
                    sv.post(() -> {
                        if (sv.getHeight() > maxContentH) {
                            sv.getLayoutParams().height = maxContentH;
                            sv.requestLayout();
                        }
                    });
                }
            }
            if (contentId != 0) {
                View cp = d.findViewById(contentId);
                if (cp instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) cp).setClipChildren(false);
                    ((android.view.ViewGroup) cp).setClipToPadding(false);
                }
            }

            android.widget.ListView lv = d.getListView();
            if (lv != null) {
                lv.setDivider(null);
                lv.setDividerHeight(0);
                lv.setSelector(android.R.color.transparent);
                lv.setPadding(dp(12), dp(4), dp(12), dp(RELIEF ? 8 : 14));
                lv.setClipToPadding(false);
                lv.setClipChildren(false);
                lv.setVerticalScrollBarEnabled(false);
                int maxListH = Math.round(dm.heightPixels * (RELIEF ? 0.68f : 0.62f));
                lv.post(() -> {
                    if (lv.getHeight() > maxListH) {
                        lv.getLayoutParams().height = maxListH;
                        lv.requestLayout();
                    }
                });
            }
        }

        int[] ids = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
        int[] cols = {CYAN, DIM, RED};
        View btnParent = null;
        for (int i = 0; i < ids.length; i++) {
            Button bt = d.getButton(ids[i]);
            if (bt != null) {
                int bCol = cols[i];
                if (neo() && ids[i] == AlertDialog.BUTTON_POSITIVE) {
                    CharSequence bTxt = bt.getText();
                    String bl = bTxt != null ? bTxt.toString().toLowerCase(Locale.US) : "";
                    if (bl.contains("delete") || bl.contains("replace") || bl.contains("remove") || bl.contains("reset") || bl.contains("clear")) {
                        bCol = RED;
                    }
                }
                bt.setAllCaps(false); bt.setTextSize(15); bt.setTypeface(medium()); bt.setTextColor(bCol);
                if (neo()) {
                    bt.setBackground(RELIEF ? neoRaisedTier25D(14, 1) : neoRaised(14, true));
                    bt.setMinHeight(dp(RELIEF ? 46 : 42));
                    bt.setMinimumHeight(dp(RELIEF ? 46 : 42));
                    bt.setMinWidth(dp(80));
                    bt.setMinimumWidth(dp(80));
                    bt.setPadding(dp(18), dp(RELIEF ? 11 : 9), dp(18), dp(RELIEF ? 11 : 9));
                    if (bt.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                        LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) bt.getLayoutParams();
                        blp.setMargins(dp(5), dp(3), dp(5), dp(3));
                        bt.setLayoutParams(blp);
                    }
                    press(bt);
                }
                if (btnParent == null && bt.getParent() instanceof View) btnParent = (View) bt.getParent();
            }
        }
        if (btnParent != null) {
            btnParent.setPadding(dp(RELIEF ? 14 : (neo() ? 16 : 12)), dp(RELIEF ? 4 : (neo() ? 8 : 6)), dp(RELIEF ? 14 : (neo() ? 16 : 12)), dp(RELIEF ? 12 : (neo() ? 16 : 10)));
            btnParent.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            if (neo() && btnParent instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) btnParent).setClipChildren(false);
                ((android.view.ViewGroup) btnParent).setClipToPadding(false);
                if (btnParent.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) btnParent.getParent()).setClipChildren(false);
                    ((android.view.ViewGroup) btnParent.getParent()).setClipToPadding(false);
                }
            }
        }
    }
    class TB extends AlertDialog.Builder {
        TB() { super(MainActivity.this); }
        @Override public AlertDialog create() {
            final AlertDialog d = super.create(); open.add(d);
            d.setOnShowListener(x -> styleTBDialog(d));
            return d;
        }
        @Override public AlertDialog show() { AlertDialog d = create(); d.show(); return d; }
    }
    void closeDialogs() { for (Dialog d : new ArrayList<>(open)) { try { d.dismiss(); } catch (Exception ignored) { } } open.clear(); }

    // ---------- lifecycle / lock ----------
    void startGlowAnim() {
        if (!"liquid".equals(THEME) && !"aurora".equals(THEME)) return;
        if ("aurora".equals(THEME) && android.provider.Settings.Global.getFloat(getContentResolver(), android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f) return;
        if (glowAnim == null) {
            glowAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            glowAnim.setDuration("aurora".equals(THEME) ? 40000L : 11000L);
            glowAnim.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            glowAnim.setInterpolator(new android.view.animation.LinearInterpolator());
            glowAnim.addUpdateListener(a -> {
                glowPhase = (float) a.getAnimatedValue();
                if (rootView != null) rootView.invalidate();
                for (int i = 0; i < glowViews.size(); i++) {
                    View gv = glowViews.get(i);
                    if (gv.isAttachedToWindow()) gv.invalidate();
                }
            });
        }
        if (!glowAnim.isStarted()) glowAnim.start();
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration nc) {
        super.onConfigurationChanged(nc);
        if ("softrelief".equals(NEO_PREF) || "softrelief2".equals(NEO_PREF) || "neumorphic3".equals(NEO_PREF)) {
            boolean n = (nc.uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            if (n != "neodark".equals(THEME)) { skipLockOnce = true; recreate(); }
        }
    }
    @Override protected void onStop() { super.onStop(); if (glowAnim != null) glowAnim.pause(); if (!external) stoppedAt = System.currentTimeMillis(); }
    @Override protected void onStart() {
        super.onStart();
        if (glowAnim != null && glowAnim.isPaused()) glowAnim.resume();
        if (!external && lockView == null && stoppedAt > 0 && Security.hasPin(this) && System.currentTimeMillis() - stoppedAt >= Security.timeoutMs(this)) showLock();
        external = false;
    }
    @Override protected void onDestroy() { if (glowAnim != null) glowAnim.cancel(); super.onDestroy(); }
    void applySecure() {
        if (Security.secureScreen(this)) getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
    }
    void showLock() {
        closeDialogs(); if (lockView != null) return;
        final LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setBackgroundColor(BG); l.setGravity(Gravity.CENTER);
        l.setPadding(dp(32), dp(32), dp(32), dp(32)); l.setClickable(true); l.setAlpha(0f); l.animate().alpha(1f).setDuration(250).start();
        ImageView lk = new ImageView(this); lk.setImageResource(neoRes(R.drawable.ic_lock, R.drawable.ic_neo_lock)); lk.setColorFilter(0xFFFFFFFF); lk.setPadding(dp(22), dp(22), dp(22), dp(22));
        GradientDrawable lg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{HERO1, HERO2}); lg.setShape(GradientDrawable.OVAL); lk.setBackground(lg); shadow(lk, 14, tint(HERO1, 0xFF));
        LinearLayout.LayoutParams lkp = new LinearLayout.LayoutParams(dp(84), dp(84)); lkp.bottomMargin = dp(20); l.addView(lk, lkp);
        TextView t = tv("My Finance", 28, TXT); t.setTypeface(fontBold()); t.setGravity(Gravity.CENTER); l.addView(t);
        TextView s = tv("Enter your PIN to unlock", 14, DIM); s.setGravity(Gravity.CENTER); s.setPadding(0, dp(6), 0, dp(16)); l.addView(s);
        final EditText pin = edit("PIN", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD); pin.setGravity(Gravity.CENTER); pin.setTextSize(26); pin.setLetterSpacing(0.3f); l.addView(pin);
        final TextView msg = tv("", 13, RED); msg.setGravity(Gravity.CENTER); l.addView(msg);
        l.addView(btn("Unlock", x -> tryUnlock(pin, msg)));
        pin.setOnEditorActionListener((v, a, e) -> { tryUnlock(pin, msg); return true; });
        final boolean bio = Security.bioOn(this) && Security.bioAvailable(this);
        if (bio) l.addView(btn("Use fingerprint / face", x -> Security.biometric(this, this::unlockOk)));
        l.addView(btn("Forgot PIN?", x -> forgotDialog()));
        frame.addView(l, new FrameLayout.LayoutParams(-1, -1)); lockView = l;
        if (bio) l.post(() -> Security.biometric(this, this::unlockOk));
    }
    void tryUnlock(EditText pin, TextView msg) {
        long w = Security.waitMs(this);
        if (w == 0 && Security.tryPin(this, pin.getText().toString())) { unlockOk(); return; }
        pin.setText(""); w = Security.waitMs(this);
        msg.setText(w > 0 ? "Too many wrong attempts. Try again in " + (w / 1000 + 1) + " seconds." : "Wrong PIN.");
    }
    void unlockOk() {
        if (lockView != null) {
            android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (im != null) im.hideSoftInputFromWindow(lockView.getWindowToken(), 0);
            frame.removeView(lockView); lockView = null;
        }
        stoppedAt = 0; autoBackupIfDue(false); render(); checkStartupBackupPrompt();
    }
    void forgotDialog() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText code = edit("Recovery code (XXXXX-XXXXX)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS); f.addView(code);
        f.addView(tv("\nThe recovery code was shown once when you turned the lock on. If you have lost both the PIN and the recovery code, the app cannot be unlocked: "
                + "the only way back in is Android Settings > Apps > My Finance > Storage > Clear data, which ERASES all app data. You could then restore a backup file.", 12, DIM));
        new TB().setTitle("Forgot PIN").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("Verify", (d, w) -> {
            if (Security.waitMs(this) > 0) { toast("Too many attempts. Wait " + (Security.waitMs(this) / 1000 + 1) + " s"); return; }
            if (Security.tryRecovery(this, code.getText().toString())) { toast("Recovery code accepted. Choose a new PIN."); pinDialog(true, true); }
            else toast("That recovery code is not correct");
        }).show();
    }

    // ---------- security page ----------
    void verifyThen(final Runnable r) {
        final EditText pin = edit("Current PIN", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.addView(pin);
        new TB().setTitle("Enter your PIN").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("OK", (d, w) -> {
            long wt = Security.waitMs(this);
            if (wt > 0) { toast("Too many attempts. Wait " + (wt / 1000 + 1) + " s"); return; }
            if (Security.tryPin(this, pin.getText().toString())) r.run(); else toast("Wrong PIN");
        }).show();
    }
    /** keepRecovery=true when changing the PIN (an existing recovery code stays valid); false when first turning the lock on. */
    void pinDialog(final boolean changing, final boolean fromRecovery) {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText a = edit("New PIN (4 to 8 digits)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD), b = edit("Repeat new PIN", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        f.addView(a); f.addView(b);
        final AlertDialog dlg = new TB().setTitle(changing ? "Change PIN" : "Set a PIN").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        dlg.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String p = a.getText().toString();
            if (p.length() < 4 || p.length() > 8) { toast("Use 4 to 8 digits"); return; }
            if (!p.equals(b.getText().toString())) { toast("The two PINs don't match"); return; }
            Security.setPin(this, p); dlg.dismiss(); db.log(changing ? "PIN changed" : "App lock turned on", "PIN stored only as a salted hash");
            if (changing && !fromRecovery) { toast("PIN changed"); render(); }
            else if (fromRecovery) { toast("New PIN saved"); showRecovery(); }
            else showRecovery();
        });
    }
    void showRecovery() {
        String code = Security.newRecoveryCode(this);
        new TB().setTitle("Your recovery code").setMessage(code + "\n\nWrite this down and keep it somewhere safe, away from the phone. It is shown only now and is stored only as a hash. "
                + "It is the only way to reset the PIN if you forget it. Making a new code cancels the old one.").setPositiveButton("I have saved it", (d, w) -> render()).setCancelable(false).show();
    }
    void secPage() {
        backRow("Security & privacy"); boolean has = Security.hasPin(this);
        LinearLayout c = card(); c.addView(tv("App lock: " + (has ? "ON" : "OFF"), 16, has ? GREEN : DIM));
        c.addView(tv("The lock keeps other people out of the app on your phone. PINs and recovery codes are kept only as salted hashes in app-private storage and never leave this device.", 12, DIM));
        body.addView(c);

        ArrayList<View> secTiles = new ArrayList<>();
        if (!has) {
            secTiles.add(settingsTile("\uD83D\uDD10", "Set a PIN", "4 to 8 digits", GREEN, x -> pinDialog(false, false)));
        } else {
            secTiles.add(settingsTile("\uD83D\uDD11", "Change PIN", "Update passcode", CYAN, x -> verifyThen(() -> pinDialog(true, false))));
            secTiles.add(settingsTile("\uD83D\uDEE1\uFE0F", "Recovery code", "Generate new code", GOLD, x -> verifyThen(this::showRecovery)));
            secTiles.add(settingsTile("\u23F1\uFE0F", "Auto-lock", Security.TIMEOUT_LABELS[Security.timeoutIndex(this)], HERO1, x -> pick("Lock the app", Security.TIMEOUT_LABELS, Security.timeoutIndex(this), i -> { Security.setTimeout(this, i); render(); })));
            if (Security.bioAvailable(this)) {
                secTiles.add(settingsTile("\uD83D\uDC46", "Biometric unlock", Security.bioOn(this) ? "Enabled" : "Off", GREEN, x -> { Security.setBio(this, !Security.bioOn(this)); render(); }));
            }
            secTiles.add(settingsTile("\uD83D\uDD13", "Turn off lock", "Remove PIN", RED, x -> verifyThen(() -> { Security.removePin(this); db.log("App lock turned off", ""); toast("App lock turned off"); render(); })));
        }
        secTiles.add(settingsTile("\uD83D\uDC41\uFE0F", "Screen privacy", Security.secureScreen(this) ? "Blocked in recents" : "Off", 0xFFEC4899, x -> { Security.setSecureScreen(this, !Security.secureScreen(this)); applySecure(); render(); }));
        addTileGrid(body, secTiles);

        LinearLayout dangerCard = card();
        if (RELIEF && dangerCard.getLayoutParams() instanceof LinearLayout.LayoutParams) ((LinearLayout.LayoutParams) dangerCard.getLayoutParams()).topMargin = dp(10);
        GradientDrawable dBg = rr(tint(RED, LIGHT ? 0x12 : 0x1E), 20);
        dBg.setStroke(Math.max(1, dp(1)), tint(RED, 0x66));
        dangerCard.setBackground(dBg);
        TextView dHdr = tv("DANGER ZONE", 11, RED); dHdr.setTypeface(medium());
        dangerCard.addView(dHdr);
        dangerCard.addView(tv("Choose whether to wipe only active app data (keeping your backups & server links) or wipe everything permanently.", 12, DIM));

        Button bWipeKeep = btn("Delete app data (keep backups)", x -> confirmWipeData(false));
        bWipeKeep.setTextColor(RED);
        LinearLayout.LayoutParams wkLp = new LinearLayout.LayoutParams(-1, -2);
        wkLp.setMargins(0, dp(10), 0, 0);
        dangerCard.addView(bWipeKeep, wkLp);

        Button bWipe = btn("Delete everything (incl. backups)", x -> confirmWipeData(true));
        bWipe.setTextColor(0xFFFFFFFF);
        bWipe.setBackground(new InsetDrawable(rr(RED, 16), dp(3)));
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(-1, -2);
        wLp.setMargins(0, dp(8), 0, 0);
        dangerCard.addView(bWipe, wLp);
        body.addView(dangerCard);
    }
    void confirmWipeData(final boolean wipeBackups) {
        String title = wipeBackups ? "Wipe EVERYTHING?" : "Delete all app data?";
        String msg = wipeBackups
                ? "This will PERMANENTLY erase all accounts, transactions, budgets, goals, cache, PINs, receipts, AND all local backups, Google Drive links, and Private Server / NAS settings. This cannot be undone."
                : "This will PERMANENTLY erase all accounts, transactions, budgets, goals, cache, PINs, and receipts, while keeping your local backup files, backup folder, Google Drive link, and Private Server / NAS settings intact. Continue?";
        confirmStyled("\uD83D\uDEA8", "CRITICAL WARNING", title, msg, wipeBackups ? "Wipe Everything" : "Delete App Data", RED, () -> wipeAllDataNow(wipeBackups));
    }
    void deleteDirContents(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) deleteDirContents(f);
            f.delete();
        }
    }
    void wipeAllDataNow(boolean wipeBackups) {
        try { db.close(); } catch (Exception ignored) {}
        try { deleteDatabase("myfinance.db"); } catch (Exception ignored) {}
        if (wipeBackups) {
            deleteDirContents(getFilesDir());
        } else {
            // Keep backup/safety JSON files in getFilesDir(), delete receipts & temp files
            deleteDirContents(new File(getFilesDir(), "receipts"));
        }
        deleteDirContents(getCacheDir());
        try { deleteDirContents(getExternalCacheDir()); } catch (Exception ignored) {}
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            try { deleteDirContents(getCodeCacheDir()); } catch (Exception ignored) {}
        }
        getSharedPreferences("security", MODE_PRIVATE).edit().clear().commit();
        getSharedPreferences("ui", MODE_PRIVATE).edit().clear().commit();
        if (wipeBackups) {
            getSharedPreferences("auto", MODE_PRIVATE).edit().clear().commit();
        }
        db = new Db(this);
        flt.clear();
        tab = 0; sub = null; period = 2; budOff = 0; budFilter = 0; budSubTab = 0;
        goalHistFilter = 0; budHistFilter = 0; goalHistQuery = ""; budHistQuery = "";
        homeSort = 0; budSort = 0; goalSort = 0; txSort = 0; goalHistSort = 0; budHistSort = 0; debtSort = 0; insListSort = 0;
        debtKindFilter = null;
        skipLockOnce = true;
        toast(wipeBackups ? "All data, cache, and backups wiped" : "App data wiped (backups kept)");
        recreate();
    }

    // ---------- per-page filters / period / theme ----------
    void openPageFilter() {
        if (activeFilterDlg != null && activeFilterDlg.isShowing()) { activeFilterDlg.dismiss(); activeFilterDlg = null; return; }
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final AlertDialog[] holder = {null};
        final Runnable closeDlg = () -> { if (holder[0] != null) holder[0].dismiss(); activeFilterDlg = null; };
        String title = "Filter & Sort";

        if ("goalhist".equals(sub) || "budhist".equals(sub)) {
            final boolean isBudH = "budhist".equals(sub);
            title = isBudH ? "Filter budget history" : "Filter saving history";
            final int[] fSel = {isBudH ? budHistFilter : goalHistFilter};
            final int[] sSel = {isBudH ? budHistSort : goalHistSort};
            f.addView(label("Show"));
            String[] opts = isBudH ? new String[]{"All", "Category", "Overall"} : new String[]{"All", "Saved", "Withdrawn"};
            f.addView(pillSelector(opts, fSel, 3, null));
            f.addView(label("Sort order"));
            String[] sOpts = isBudH
                    ? new String[]{"Newest first", "Oldest first", "Amount: High → Low", "Amount: Low → High", "Category: A → Z", "Category: Z → A"}
                    : new String[]{"Newest first", "Oldest first", "Amount: High → Low", "Amount: Low → High", "Name: A → Z", "Name: Z → A"};
            f.addView(pillSelector(sOpts, sSel, 2, null));
            final EditText qEt = edit("Search by name…", InputType.TYPE_CLASS_TEXT);
            qEt.setText(isBudH ? budHistQuery : goalHistQuery);
            f.addView(label("Name contains")); f.addView(qEt);
            AlertDialog dlg = new TB().setTitle(title).setView(wrap(f))
                    .setPositiveButton("Apply", (d, w) -> {
                        if (isBudH) { budHistFilter = fSel[0]; budHistSort = sSel[0]; budHistQuery = qEt.getText().toString().trim(); }
                        else { goalHistFilter = fSel[0]; goalHistSort = sSel[0]; goalHistQuery = qEt.getText().toString().trim(); }
                        render();
                    })
                    .setNeutralButton("Reset", (d, w) -> {
                        if (isBudH) { budHistFilter = 0; budHistSort = 0; budHistQuery = ""; }
                        else { goalHistFilter = 0; goalHistSort = 0; goalHistQuery = ""; }
                        render();
                    })
                    .setNegativeButton("Cancel", null).create();
            holder[0] = dlg; activeFilterDlg = dlg; dlg.show();
            return;
        }
        if (tab == 5 && "exp".equals(sub)) { filterDialog(xf); return; }
        if ((tab == 1 && budSubTab == 1) || (tab == 5 && "goal".equals(sub))) {
            title = "Sort saving goals";
            final int[] gsSel = {goalSort};
            f.addView(label("Sort order"));
            f.addView(pillSelector(new String[]{"Name: A → Z", "Name: Z → A", "Saved: High → Low", "Saved: Low → High", "Target: High → Low", "Target: Low → High"}, gsSel, 2, () -> {
                goalSort = gsSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bRst = btn("Reset", x -> { goalSort = 0; closeDlg.run(); render(); }); bRst.setTextColor(RED);
            acts.addView(bRst, w1());
            f.addView(acts);
        } else if (tab == 5 && "debt".equals(sub)) {
            title = "Filter & Sort Debt";
            int curD = debtKindFilter == null ? 0 : ("LENT".equals(debtKindFilter) ? 1 : 2);
            final int[] dSel = {curD};
            final int[] dsSel = {debtSort};
            f.addView(label("Type"));
            f.addView(pillSelector(new String[]{"All", "Lent", "Borrowed"}, dSel, 3, new int[]{CYAN, GREEN, RED}, () -> {
                debtKindFilter = new String[]{null, "LENT", "BORROWED"}[dSel[0]]; closeDlg.run(); render();
            }));
            f.addView(label("Sort order"));
            f.addView(pillSelector(new String[]{"Newest first", "Oldest first", "Left: High → Low", "Left: Low → High", "Person: A → Z", "Person: Z → A"}, dsSel, 2, () -> {
                debtSort = dsSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bRst = btn("Reset", x -> { debtKindFilter = null; debtSort = 0; closeDlg.run(); render(); }); bRst.setTextColor(RED);
            acts.addView(bRst, w1());
            f.addView(acts);
        } else if (tab == 0) {
            final int[] pSel = {period < 5 ? period : -1};
            final int[] hsSel = {homeSort};
            f.addView(label("Period"));
            f.addView(pillSelector(new String[]{"Today", "This week", "This month", "Prev month", "This year"}, pSel, 3, () -> {
                period = pSel[0]; closeDlg.run(); render();
            }));
            f.addView(label("Recent activity sort"));
            f.addView(pillSelector(new String[]{"Newest first", "Oldest first", "Amount: High → Low", "Amount: Low → High"}, hsSel, 2, () -> {
                homeSort = hsSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bAdv = btn("+ Advanced filters…", x -> { closeDlg.run(); customDialog(); }); bAdv.setText("Advanced filters…");
            Button bRst = btn("Reset", x -> { period = 2; homeSort = 0; closeDlg.run(); render(); }); bRst.setTextColor(RED);
            acts.addView(bRst, w1()); acts.addView(bAdv, w1());
            f.addView(acts);
        } else if (tab == 1) {
            final int[] bSel = {budFilter};
            final int[] bsSel = {budSort};
            f.addView(label("Budget status"));
            f.addView(pillSelector(new String[]{"All", "Near / Over 80%", "On track"}, bSel, 3, new int[]{CYAN, RED, GREEN}, () -> {
                budFilter = bSel[0]; closeDlg.run(); render();
            }));
            f.addView(label("Sort order"));
            f.addView(pillSelector(new String[]{"Default", "Spent: High → Low", "Spent: Low → High", "Left: High → Low", "Left: Low → High", "Name: A → Z", "Name: Z → A"}, bsSel, 2, () -> {
                budSort = bsSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bAdv = btn("+ Advanced filters…", x -> {
                closeDlg.run();
                pick("Budgets month", new String[]{"Current month", "Previous month", "Next month"}, budOff == 0 ? 0 : (budOff < 0 ? 1 : 2), m -> {
                    if (m == 0) budOff = 0; else if (m == 1) budOff--; else budOff++;
                    render();
                });
            }); bAdv.setText("Advanced filters…");
            Button bRst = btn("Reset", x -> { budFilter = 0; budSort = 0; budOff = 0; planMode = 2; planDay = 0; closeDlg.run(); render(); }); bRst.setTextColor(RED);
            acts.addView(bRst, w1()); acts.addView(bAdv, w1());
            f.addView(acts);
        } else if (tab == 2) {
            final int[] iSel = {insRange};
            final int[] isSel = {insListSort};
            f.addView(label("Expense breakdown range"));
            f.addView(pillSelector(new String[]{"All time", "This month", "Last 3 months"}, iSel, 3, () -> {
                insRange = iSel[0]; closeDlg.run(); render();
            }));
            f.addView(label("Sort breakdown"));
            f.addView(pillSelector(new String[]{"Amount: High → Low", "Amount: Low → High", "Name: A → Z", "Name: Z → A", "Count: High → Low", "Count: Low → High"}, isSel, 2, () -> {
                insListSort = isSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bAdv = btn("+ Advanced filters…", x -> { closeDlg.run(); insPeriodPick(); }); bAdv.setText("Advanced filters…");
            Button bRst = btn("Reset", x -> { insRange = 1; insPeriod = 2; insListSort = 0; closeDlg.run(); render(); }); bRst.setTextColor(RED);
            acts.addView(bRst, w1()); acts.addView(bAdv, w1());
            f.addView(acts);
        } else if (tab == 4) {
            int curT = flt.kind == null ? 0 : (flt.kind.equals("INCOME") ? 1 : (flt.kind.equals("EXPENSE") ? 2 : (flt.kind.equals("DEBT") ? 3 : 4)));
            final int[] tSel = {curT};
            final int[] tsSel = {txSort};
            f.addView(label("Transaction type"));
            f.addView(pillSelector(new String[]{"All", "Income", "Expense", "Debt", "Budget"}, tSel, 3, new int[]{CYAN, GREEN, RED, GOLD, HERO1}, () -> {
                flt.kind = new String[]{null, "INCOME", "EXPENSE", "DEBT", "BUDGET"}[tSel[0]];
                closeDlg.run(); render();
            }));
            f.addView(label("Sort order"));
            f.addView(pillSelector(new String[]{"Newest first", "Oldest first", "Amount: High → Low", "Amount: Low → High", "Name: A → Z", "Name: Z → A"}, tsSel, 2, () -> {
                txSort = tsSel[0]; closeDlg.run(); render();
            }));
            LinearLayout acts = new LinearLayout(this); acts.setPadding(0, dp(RELIEF ? 8 : 12), 0, 0);
            Button bAdv = btn("+ Advanced filters…", x -> { closeDlg.run(); filterDialog(flt); }); bAdv.setText("Advanced filters…");
            Button bClr = btn("Clear all", x -> { flt.clear(); txSort = 0; closeDlg.run(); render(); }); bClr.setTextColor(RED);
            acts.addView(bClr, w1()); acts.addView(bAdv, w1());
            f.addView(acts);
        } else {
            return;
        }

        activeFilterDlg = new TB().setTitle(title).setView(wrap(f)).setOnDismissListener(d -> activeFilterDlg = null).create();
        holder[0] = activeFilterDlg;
        activeFilterDlg.show();
    }
    long[] insRangeBounds() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long s, e;
        switch (insPeriod) {
            case 0: s = c.getTimeInMillis(); c.add(Calendar.DAY_OF_MONTH, 1); e = c.getTimeInMillis(); break;
            case 1: c.setFirstDayOfWeek(Calendar.MONDAY); c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); s = c.getTimeInMillis(); c.add(Calendar.DAY_OF_MONTH, 7); e = c.getTimeInMillis(); break;
            case 3: c.set(Calendar.DAY_OF_MONTH, 1); e = c.getTimeInMillis(); c.add(Calendar.MONTH, -1); s = c.getTimeInMillis(); break;
            case 4: c.set(Calendar.DAY_OF_YEAR, 1); s = c.getTimeInMillis(); c.add(Calendar.YEAR, 1); e = c.getTimeInMillis(); break;
            case 5: s = insCustomFrom; e = insCustomTo; break;
            default: c.set(Calendar.DAY_OF_MONTH, 1); s = c.getTimeInMillis(); c.add(Calendar.MONTH, 1); e = c.getTimeInMillis();
        }
        return new long[]{s, e};
    }
    String insPeriodLabel() {
        if (insPeriod != 5) return PERIODS[insPeriod];
        return df.format(new Date(insCustomFrom)) + " – " + df.format(new Date(insCustomTo - 1));
    }
    void insPeriodPick() {
        pick("Insights period", PERIODS, insPeriod, i -> { if (i == 5) insCustomDialog(); else { insPeriod = i; render(); } });
    }
    void insCustomDialog() {
        if (insCustomFrom == 0) { long[] m = Db.monthRange(0); insCustomFrom = m[0]; insCustomTo = m[1]; }
        final long[] fr = {insCustomFrom}, to = {insCustomTo - 1};
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final View bf = dateField(fr, "Select start", false), bt = dateField(to, "Select end", false);
        f.addView(label("From")); f.addView(bf); f.addView(label("To (inclusive)")); f.addView(bt);
        new TB().setTitle("Insights date range").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("Apply", (d, w) -> {
            long a = dayStart(fr[0]), z = dayStart(to[0]) + 86400000L;
            if (z <= a) { toast("The end date must not be before the start date"); return; }
            insCustomFrom = a; insCustomTo = z; insPeriod = 5; render();
        }).show();
    }
    String periodLabel() {
        if (period != 5) return PERIODS[period];
        return df.format(new Date(customFrom)) + " – " + df.format(new Date(customTo - 1));
    }
    void periodPick() {
        pick("Period", PERIODS, period, i -> { if (i == 5) customDialog(); else { period = i; render(); } });
    }
    void customDialog() {
        if (customFrom == 0) { long[] m = Db.monthRange(0); customFrom = m[0]; customTo = m[1]; }
        final long[] fr = {customFrom}, to = {customTo - 1};
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final View bf = dateField(fr, "Select start", false), bt = dateField(to, "Select end", false);
        f.addView(label("From")); f.addView(bf); f.addView(label("To (inclusive)")); f.addView(bt);
        new TB().setTitle("Custom date range").setView(wrap(f)).setNegativeButton("Cancel", null).setPositiveButton("Apply", (d, w) -> {
            long a = dayStart(fr[0]), z = dayStart(to[0]) + 86400000L;
            if (z <= a) { toast("The end date must not be before the start date"); return; }
            customFrom = a; customTo = z; period = 5; render();
        }).show();
    }
    void themePick() {
        final String[] keys = {"neumorphic3", "neumorphic3light", "neumorphic3dark", "amoled", "light", "softrelief", "softrelieflight", "softreliefdark", "softrelief2", "softrelief2light", "softrelief2dark"};
        final String[] names = {"Soft Ledger · Auto", "Soft Ledger · Light", "Soft Ledger · Dark", "AMOLED black", "White", "Soft Relief", "Soft Relief · Light", "Soft Relief · Dark", "Soft Relief 2", "Soft Relief 2 · Light", "Soft Relief 2 · Dark"};
        String curTheme = getSharedPreferences("ui", MODE_PRIVATE).getString("theme", "neumorphic3");
        int selTheme = java.util.Arrays.asList(keys).indexOf(curTheme);
        pick("Choose theme", names, selTheme, i -> {
            getSharedPreferences("ui", MODE_PRIVATE).edit().putString("theme", keys[i]).apply();
            skipLockOnce = true;
            recreate();
        });
    }

    // ---------- receipts ----------
    File rcptDir() { File d = new File(getFilesDir(), "receipts"); d.mkdirs(); return d; }
    void txMore(final long id, final String kind, final String rc, final String rn) {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        LinearLayout cd = card();
        final AlertDialog dlg = new TB().setTitle("Transaction actions").setView(wrap(f)).setNegativeButton("Close", null).create();
        cd.addView(menuItem("\uD83D\uDCCB", "Duplicate", "Create a copy of this record", x -> { dlg.dismiss(); txDialog(kind, id, true); }));
        if (!kind.equals("TRANSFER")) {
            if (rc == null) {
                cd.addView(menuItem("\uD83D\uDCCE", "Attach receipt / document", "Link an image or PDF", x -> { dlg.dismiss(); rcptTx = id; pickFile(110, "*/*", null); }));
            } else {
                cd.addView(menuItem("\uD83D\uDC41\uFE0F", "View receipt", nz(rn, "Attached file"), x -> { dlg.dismiss(); viewReceipt(rc, rn); }));
                cd.addView(menuItem("\uD83D\uDD04", "Replace receipt", "Choose a different file", x -> { dlg.dismiss(); rcptTx = id; pickFile(110, "*/*", null); }));
                cd.addView(menuItem("\uD83D\uDDD1\uFE0F", "Remove receipt", "Detach from this record", x -> {
                    dlg.dismiss();
                    new TB().setTitle("Remove receipt?").setMessage("The receipt is detached from this transaction. The file stays in app storage until the transaction is permanently deleted.")
                            .setNegativeButton("Cancel", null).setPositiveButton("Remove", (d, w) -> { db.setReceipt(id, null, null); render(); }).show();
                }));
            }
        }
        f.addView(cd);
        dlg.show();
    }
    String displayName(Uri u) {
        Cursor c = null;
        try { c = getContentResolver().query(u, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null); if (c != null && c.moveToFirst() && !c.isNull(0)) return c.getString(0); }
        catch (Exception ignored) { } finally { if (c != null) c.close(); }
        return nz(u.getLastPathSegment(), "receipt");
    }
    void attachReceipt(Uri u) throws IOException {
        String name = displayName(u), ext = ""; int dot = name.lastIndexOf('.');
        if (dot >= 0 && name.length() - dot <= 6) ext = name.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
        String stored = System.currentTimeMillis() + "_" + (int) (Math.random() * 100000) + ext; File out = new File(rcptDir(), stored);
        InputStream in = getContentResolver().openInputStream(u); if (in == null) throw new IOException("Cannot open the file");
        FileOutputStream fo = new FileOutputStream(out); byte[] b = new byte[16384]; int n; long total = 0;
        try {
            while ((n = in.read(b)) > 0) { total += n; if (total > 25L * 1024 * 1024) { out.delete(); toast("That file is larger than 25 MB"); return; } fo.write(b, 0, n); }
        } catch (IOException e) { out.delete(); throw e; } finally { fo.close(); in.close(); }
        db.setReceipt(rcptTx, stored, name); toast("Receipt attached"); render();
    }
    void viewReceipt(final String rc, final String rn) {
        final File f = new File(rcptDir(), rc);
        if (!f.isFile()) { new TB().setTitle("Receipt missing").setMessage("The record says a receipt was attached, but the file is not in this app's storage any more (for example after restoring a backup that did not include receipts).").setPositiveButton("OK", null).show(); return; }
        String low = nz(rn, rc).toLowerCase(Locale.US);
        AlertDialog.Builder b = new TB().setTitle(nz(rn, "Receipt")).setNeutralButton("Close", null)
                .setNegativeButton("Save a copy", (d, w) -> { rcptSrc = rc; rcptSrcName = nz(rn, rc); String mt = java.net.URLConnection.guessContentTypeFromName(rcptSrcName); pickFile(111, mt == null ? "application/octet-stream" : mt, rcptSrcName); });
        if (low.endsWith(".jpg") || low.endsWith(".jpeg") || low.endsWith(".png") || low.endsWith(".webp") || low.endsWith(".gif") || low.endsWith(".bmp")) {
            android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options(); o.inJustDecodeBounds = true; android.graphics.BitmapFactory.decodeFile(f.getPath(), o);
            int sample = 1; while (o.outWidth / sample > 1600 || o.outHeight / sample > 1600) sample *= 2;
            o = new android.graphics.BitmapFactory.Options(); o.inSampleSize = sample;
            android.graphics.Bitmap bm = android.graphics.BitmapFactory.decodeFile(f.getPath(), o);
            if (bm != null) { ImageView iv = new ImageView(this); iv.setImageBitmap(bm); iv.setAdjustViewBounds(true); iv.setPadding(dp(8), dp(8), dp(8), dp(8)); b.setView(iv); }
            else b.setMessage("This image could not be displayed. Use \"Save a copy\" to open it elsewhere.");
        } else b.setMessage("Stored on this device only.\nUse \"Save a copy\" to save it where you choose and open it in another app.");
        b.show();
    }

    // ---------- backup with receipts (zip) ----------
    static void copy(InputStream in, OutputStream out) throws IOException { byte[] b = new byte[16384]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n); }
    void writeBackupZip(Uri u) throws Exception {
        OutputStream os = getContentResolver().openOutputStream(u, "wt"); if (os == null) throw new IOException("Cannot open destination");
        int n = 0, miss = 0;
        java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(os);
        try {
            z.putNextEntry(new java.util.zip.ZipEntry("backup.json")); z.write(db.export().toString().getBytes(StandardCharsets.UTF_8)); z.closeEntry();
            for (String f : db.receiptFiles()) {
                File src = new File(rcptDir(), f); if (!src.isFile()) { miss++; continue; }
                z.putNextEntry(new java.util.zip.ZipEntry("receipts/" + f)); FileInputStream fi = new FileInputStream(src); try { copy(fi, z); } finally { fi.close(); } z.closeEntry(); n++;
            }
            z.finish();
        } finally { z.close(); }
        // verify by reading the file back
        int found = 0; String js = null;
        java.util.zip.ZipInputStream zi = new java.util.zip.ZipInputStream(getContentResolver().openInputStream(u));
        try {
            java.util.zip.ZipEntry e;
            while ((e = zi.getNextEntry()) != null) {
                if (e.getName().equals("backup.json")) { ByteArrayOutputStream bo = new ByteArrayOutputStream(); copy(zi, bo); js = new String(bo.toByteArray(), StandardCharsets.UTF_8); }
                else if (e.getName().startsWith("receipts/")) { byte[] b = new byte[16384]; while (zi.read(b) > 0) { } found++; }
            }
        } finally { zi.close(); }
        String err = js == null ? "backup.json missing" : db.validate(new JSONObject(js));
        if (err != null || found != n) throw new IOException("verification failed" + (err != null ? ": " + err : " (receipt count mismatch)"));
        db.log("Backup created (with receipts)", n + " receipt files, verified");
        toast("Backup with " + n + " receipt file(s) saved and verified" + (miss > 0 ? ". " + miss + " receipt file(s) were missing on this device and could not be included." : ""));
    }
    /** Reads a .json backup or a .zip backup. Receipt files of a zip are staged in the cache and moved in only after a successful restore. */
    JSONObject readBackup(Uri u) throws Exception {
        InputStream raw = getContentResolver().openInputStream(u); if (raw == null) throw new IOException("Cannot open the file");
        BufferedInputStream in = new BufferedInputStream(raw); in.mark(4); int a = in.read(), b = in.read(); in.reset();
        restoreTmp = null;
        if (a == 'P' && b == 'K') {
            File tmp = new File(getCacheDir(), "restore_receipts"); File[] old = tmp.listFiles(); if (old != null) for (File x : old) x.delete(); tmp.mkdirs();
            java.util.zip.ZipInputStream zi = new java.util.zip.ZipInputStream(in); String js = null; java.util.zip.ZipEntry e;
            try {
                while ((e = zi.getNextEntry()) != null) {
                    String nm = e.getName();
                    if (nm.equals("backup.json")) { ByteArrayOutputStream bo = new ByteArrayOutputStream(); copy(zi, bo); js = new String(bo.toByteArray(), StandardCharsets.UTF_8); }
                    else if (nm.startsWith("receipts/") && !e.isDirectory()) {
                        String safe = nm.substring(9).replaceAll("[^A-Za-z0-9._-]", "_"); if (safe.isEmpty() || safe.startsWith(".")) continue;
                        FileOutputStream fo = new FileOutputStream(new File(tmp, safe)); try { copy(zi, fo); } finally { fo.close(); }
                    }
                }
            } finally { zi.close(); }
            if (js == null) throw new IOException("This zip has no backup.json");
            restoreTmp = tmp; return new JSONObject(js);
        }
        return new JSONObject(readAll(in));
    }
    void finishReceiptRestore() {
        if (restoreTmp == null) return;
        File[] fs = restoreTmp.listFiles();
        if (fs != null) for (File f : fs) { File dest = new File(rcptDir(), f.getName()); if (!f.renameTo(dest)) { try { FileInputStream i = new FileInputStream(f); FileOutputStream o = new FileOutputStream(dest); try { copy(i, o); } finally { i.close(); o.close(); } f.delete(); } catch (IOException ignored) { } } }
        restoreTmp = null;
    }

    // ---------- auto local backup (to a folder the user chose; nothing leaves the phone) ----------
    SharedPreferences autoPrefs() { return getSharedPreferences("auto", MODE_PRIVATE); }
    void autoBackupIfDue(boolean force) {
        SharedPreferences p = autoPrefs(); String us = p.getString("uri", null); int fq = p.getInt("freq", 0);
        if (us == null || (fq == 0 && !force)) return;
        if (!force && System.currentTimeMillis() < p.getLong("last", 0) + (fq == 2 ? 7 : 1) * 86400000L) return;
        try {
            Uri tree = Uri.parse(us); String docId = android.provider.DocumentsContract.getTreeDocumentId(tree);
            Uri parent = android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, docId);
            String name = "MyFinance_auto_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".json";
            Uri f = android.provider.DocumentsContract.createDocument(getContentResolver(), parent, "application/json", name);
            if (f == null) throw new IOException("could not create a file in the chosen folder");
            writeUri(f, db.export().toString());
            String err = db.validate(new JSONObject(readAll(getContentResolver().openInputStream(f)))); if (err != null) throw new IOException("verification failed: " + err);
            pruneAuto(tree, docId, 7);
            p.edit().putLong("last", System.currentTimeMillis()).putString("status", "OK - saved and verified " + name).apply();
            db.log("Auto backup", name + " (verified)");
        } catch (Exception e) {
            p.edit().putString("status", "FAILED - " + e.getMessage() + ". Choose the folder again.").apply();
            if (force) toast("Auto backup failed: " + e.getMessage());
        }
        gdriveBackupIfDue(false);
        nasBackupIfDue(false);
    }

    void gdriveBackupIfDue(boolean force) {
        SharedPreferences p = autoPrefs();
        String gUri = p.getString("gdrive_uri", null);
        int gFreq = p.getInt("gdrive_freq", 0);
        if (gUri == null || (gFreq == 0 && !force)) return;
        if (!force && System.currentTimeMillis() < p.getLong("gdrive_last", 0) + (gFreq == 2 ? 7 : 1) * 86400000L) return;
        try {
            Uri f = Uri.parse(gUri);
            writeUri(f, db.export().toString());
            String err = db.validate(new JSONObject(readAll(getContentResolver().openInputStream(f))));
            if (err != null) throw new IOException("verification failed: " + err);
            p.edit().putLong("gdrive_last", System.currentTimeMillis()).putString("gdrive_status", "OK - backed up & verified").apply();
            db.log("Google Drive backup", "verified");
            if (force) toast("Google Drive backup saved & verified");
        } catch (Exception e) {
            p.edit().putString("gdrive_status", "FAILED - " + e.getMessage() + ". Re-link Google Drive file.").apply();
            if (force) toast("Google Drive backup failed: " + e.getMessage());
        }
    }

    void gmailConnectDialog() {
        SharedPreferences p = autoPrefs();
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText eg = edit("yourname@gmail.com", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        eg.setText(p.getString("gmail", ""));
        f.addView(label("Gmail / Google account"));
        f.addView(eg);
        f.addView(tv("\nUsed to identify your Google account for Google Drive backups. Next, link a backup file in Google Drive so manual or automatic backups sync directly to your Drive.", 12, DIM));
        new TB().setTitle("Connect Gmail / Google").setView(wrap(f))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String em = eg.getText().toString().trim();
                    if (em.isEmpty() || !em.contains("@")) { toast("Enter a valid Gmail address"); return; }
                    autoPrefs().edit().putString("gmail", em).apply();
                    toast("Connected " + em);
                    render();
                }).show();
    }
    void pruneAuto(Uri tree, String docId, int keep) {
        try {
            Uri kids = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId);
            Cursor c = getContentResolver().query(kids, new String[]{android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID, android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null);
            TreeMap<String, String> m = new TreeMap<>();
            if (c != null) { while (c.moveToNext()) { String n = c.getString(1); if (n != null && n.startsWith("MyFinance_auto_") && n.endsWith(".json")) m.put(n, c.getString(0)); } c.close(); }
            while (m.size() > keep) { String first = m.firstKey(); android.provider.DocumentsContract.deleteDocument(getContentResolver(), android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, m.remove(first))); }
        } catch (Exception ignored) { /* pruning is best effort; the new backup itself already succeeded */ }
    }
    static class AnimatedTickBox extends View {
        boolean checked = false;
        boolean circleMode = false;
        float animProg = 0f;
        int boxColor = 0xFF38BDF8;
        int checkColor = 0xFFFFFFFF;
        int strokeColor = 0x88FFFFFF;
        final android.graphics.Paint fillP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.Paint strokeP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.Paint tickP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final android.graphics.Path tickPath = new android.graphics.Path();
        final android.graphics.Path drawPath = new android.graphics.Path();
        final android.graphics.PathMeasure pm = new android.graphics.PathMeasure();
        android.animation.ValueAnimator anim;

        AnimatedTickBox(android.content.Context c, int boxCol, int chkCol, int strCol, boolean circle) {
            super(c);
            boxColor = boxCol;
            checkColor = chkCol;
            strokeColor = strCol;
            circleMode = circle;
            fillP.setStyle(android.graphics.Paint.Style.FILL);
            strokeP.setStyle(android.graphics.Paint.Style.STROKE);
            tickP.setStyle(android.graphics.Paint.Style.STROKE);
            tickP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            tickP.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        }
        void setCheckedImmediate(boolean c) {
            if (anim != null) anim.cancel();
            checked = c;
            animProg = c ? 1f : 0f;
            setScaleX(1f); setScaleY(1f);
            invalidate();
        }
        void setChecked(boolean c) {
            if (checked == c) return;
            checked = c;
            if (anim != null) anim.cancel();
            anim = android.animation.ValueAnimator.ofFloat(animProg, c ? 1f : 0f);
            anim.setDuration(c ? 260L : 200L);
            anim.setInterpolator(c ? new android.view.animation.OvershootInterpolator(1.6f) : new android.view.animation.DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                animProg = (Float) a.getAnimatedValue();
                float p = Math.max(0f, Math.min(1f, animProg));
                float pulse = 1f + 0.12f * (float) Math.sin(p * Math.PI);
                setScaleX(pulse); setScaleY(pulse);
                invalidate();
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    setScaleX(1f); setScaleY(1f);
                }
            });
            anim.start();
        }
        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float p = Math.max(0f, Math.min(1f, animProg));
            float pad = Math.max(2f, Math.min(w, h) * 0.10f);
            android.graphics.RectF rf = new android.graphics.RectF(pad, pad, w - pad, h - pad);
            float r = circleMode ? (w - 2 * pad) / 2f : Math.min(w, h) * 0.24f;

            if (circleMode) {
                fillP.setColor(boxColor);
                canvas.drawRoundRect(rf, r, r, fillP);
                strokeP.setStrokeWidth(Math.max(2f, w * (p > 0.2f ? 0.085f : 0.035f)));
                strokeP.setColor(p > 0.2f ? strokeColor : (strokeColor & 0x55FFFFFF));
                canvas.drawRoundRect(rf, r, r, strokeP);
            } else {
                int alphaFill = (int) (255 * p);
                fillP.setColor((boxColor & 0x00FFFFFF) | (alphaFill << 24));
                if (alphaFill > 0) canvas.drawRoundRect(rf, r, r, fillP);
                strokeP.setStrokeWidth(Math.max(2f, w * 0.08f));
                strokeP.setColor(p > 0.35f ? boxColor : strokeColor);
                canvas.drawRoundRect(rf, r, r, strokeP);
            }

            if (p > 0.05f) {
                tickPath.reset();
                tickPath.moveTo(w * 0.27f, h * 0.52f);
                tickPath.lineTo(w * 0.44f, h * 0.69f);
                tickPath.lineTo(w * 0.74f, h * 0.34f);
                pm.setPath(tickPath, false);
                drawPath.reset();
                float tp = Math.max(0f, Math.min(1f, (p - 0.08f) / 0.92f));
                pm.getSegment(0f, pm.getLength() * tp, drawPath, true);
                tickP.setColor(checkColor);
                tickP.setStrokeWidth(Math.max(2.5f, w * 0.105f));
                canvas.drawPath(drawPath, tickP);
            }
        }
    }
    LinearLayout animatedTickRow(String labelText, boolean initial, int accent, final boolean[] stateOut, final Runnable onToggle) {
        stateOut[0] = initial;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(RELIEF2 ? neoRaisedTier25D(16, 1) : glassGrad(14, false));
        TextView lbl = tv(labelText, 13, TXT);
        lbl.setTypeface(medium());
        if (RELIEF2) {
            row.addView(lbl, new LinearLayout.LayoutParams(0, -2, 1f));
            final ReliefSwitchView sw = new ReliefSwitchView(this, accent);
            sw.setChecked(initial, false);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(68), dp(36));
            swLp.setMargins(dp(8), 0, dp(-4), 0);
            row.addView(sw, swLp);
            Runnable flip = () -> {
                stateOut[0] = !stateOut[0];
                sw.setChecked(stateOut[0], true);
                if (onToggle != null) onToggle.run();
            };
            sw.setOnClickListener(v -> flip.run());
            row.setOnClickListener(v -> flip.run());
            press(row);
            return row;
        }
        final AnimatedTickBox tb = new AnimatedTickBox(this, accent, LIGHT ? 0xFFFFFFFF : 0xFF0B0E18, LIGHT ? DIM : 0x88FFFFFF, false);
        tb.setCheckedImmediate(initial);
        row.addView(tb, new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, -2, 1f);
        lLp.setMargins(dp(10), 0, 0, 0);
        row.addView(lbl, lLp);
        row.setOnClickListener(v -> {
            stateOut[0] = !stateOut[0];
            tb.setChecked(stateOut[0]);
            if (onToggle != null) onToggle.run();
        });
        press(row);
        return row;
    }

    /** Soft Relief 2 toggle switch, drawn from the reference sheet: 58x28 pill track, 22dp thumb, spring slide. */
    class ReliefSwitchView extends View {
        boolean checked = false;
        float thumbT = 0f;
        android.animation.ValueAnimator anim;
        final android.graphics.Paint txtPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final int accent;

        ReliefSwitchView(android.content.Context ctx, int accent) {
            super(ctx);
            this.accent = accent;
            txtPaint.setTypeface(AppFont.get(ctx, AppFont.MEDIUM));
            txtPaint.setTextSize(9f * getResources().getDisplayMetrics().scaledDensity);
            txtPaint.setTextAlign(android.graphics.Paint.Align.CENTER);
            setClickable(true);
            setFocusable(true);
        }

        void setChecked(boolean value, boolean animate) {
            checked = value;
            float target = value ? 1f : 0f;
            if (anim != null) { anim.cancel(); anim = null; }
            if (!animate) { thumbT = target; invalidate(); return; }
            anim = android.animation.ValueAnimator.ofFloat(thumbT, target);
            anim.setDuration(240);
            anim.setInterpolator(new android.view.animation.PathInterpolator(0.34f, 1.4f, 0.64f, 1f));
            anim.addUpdateListener(a -> { thumbT = (Float) a.getAnimatedValue(); invalidate(); });
            anim.start();
        }

        @Override protected void onDraw(android.graphics.Canvas c) {
            float dens = getResources().getDisplayMetrics().density;
            float inset = 5f * dens, topIn = 4f * dens;
            int tw = Math.round(58f * dens), th = Math.round(28f * dens);
            int left = Math.round(inset), top = Math.round(topIn);
            SoftRelief.drawSwitchTrack(c, left, top, tw, th, LIGHT, dens);
            float thumbSize = 22f * dens;
            float x0 = left + 3f * dens, x1 = left + tw - 3f * dens - thumbSize;
            float tx = x0 + (x1 - x0) * Math.max(-0.08f, Math.min(1.08f, thumbT));
            float ty = top + 3f * dens;
            // On / Off label inside the free side of the track, cross-faded with the thumb move.
            float aOn = Math.max(0f, Math.min(1f, thumbT));
            float aOff = 1f - aOn;
            int m = (DIM & 0xFFFFFF);
            txtPaint.setColor((Math.round(aOn * 255f) << 24) | m);
            c.drawText("On", left + 16f * dens, top + th * 0.5f + txtPaint.getTextSize() * 0.36f, txtPaint);
            txtPaint.setColor((Math.round(aOff * 255f) << 24) | m);
            c.drawText("Off", left + tw - 16f * dens, top + th * 0.5f + txtPaint.getTextSize() * 0.36f, txtPaint);
            SoftRelief.drawSwitchThumb(c, tx, ty, thumbSize, LIGHT, dens);
        }
    }
    Uri latestLocalAutoBackupUri(String treeStr) {
        if (treeStr == null || treeStr.isEmpty()) return null;
        try {
            Uri tree = Uri.parse(treeStr);
            String docId = android.provider.DocumentsContract.getTreeDocumentId(tree);
            Uri kids = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId);
            Cursor c = getContentResolver().query(kids, new String[]{
                    android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null);
            TreeMap<String, String> m = new TreeMap<>();
            if (c != null) {
                while (c.moveToNext()) {
                    String n = c.getString(1);
                    if (n != null && n.startsWith("MyFinance_auto_") && n.endsWith(".json")) m.put(n, c.getString(0));
                }
                c.close();
            }
            if (!m.isEmpty()) {
                return android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, m.lastEntry().getValue());
            }
        } catch (Exception ignored) {}
        return null;
    }
    boolean canOpenUriRead(String uriStr) {
        if (uriStr == null || uriStr.isEmpty()) return false;
        try (InputStream is = getContentResolver().openInputStream(Uri.parse(uriStr))) {
            return is != null;
        } catch (Exception e) {
            return false;
        }
    }
    void restoreFromSavedUri(final Uri u) {
        try {
            final JSONObject o = readBackup(u);
            String err = db.validate(o);
            if (err != null) {
                new TB().setTitle("Can't restore").setMessage(err + "\n\nNothing was changed.").setPositiveButton("OK", null).show();
                return;
            }
            confirmStyled("\u26A0\uFE0F", "RESTORE BACKUP", "Replace all data?",
                    "This backup holds " + o.getJSONArray("accounts").length() + " accounts and " + o.getJSONArray("transactions").length()
                            + " transactions. Restoring replaces everything currently in the app (a safety copy is saved first).",
                    "Restore", GOLD, () -> doRestore(o));
        } catch (Exception e) {
            toast("Could not read saved backup: " + e.getMessage());
        }
    }
    void checkStartupBackupPrompt() {
        if (startupBackupChecked) return;
        startupBackupChecked = true;
        final SharedPreferences p = autoPrefs();
        if (p.getBoolean("startup_bak_dont_show", false)) return;

        final String gmail = p.getString("gmail", null);
        final String gUri = p.getString("gdrive_uri", null);
        final String folderUri = p.getString("uri", null);
        final String nasUrl = p.getString("nas_url", "");

        final boolean hasDrive = canOpenUriRead(gUri);
        final Uri localFile = latestLocalAutoBackupUri(folderUri);
        final boolean hasFolder = (localFile != null);
        final boolean hasNas = (nasUrl != null && !nasUrl.trim().isEmpty());
        final boolean anySaved = hasDrive || hasFolder || hasNas;
        final boolean light = LIGHT;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        // Header with icon badge, title, and status pill
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = tv(anySaved ? "\u2601\uFE0F" : "\uD83D\uDEE1\uFE0F", 20, TXT);
        badge.setGravity(Gravity.CENTER);
        int hAcc = anySaved ? GREEN : CYAN;
        GradientDrawable bBg = rr(tint(hAcc, light ? 0x1F : 0x2C), 14);
        bBg.setStroke(Math.max(1, dp(1)), tint(hAcc, 0x66));
        badge.setBackground(bBg);
        hdr.addView(badge, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout hTxt = new LinearLayout(this);
        hTxt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(0, -2, 1f);
        htLp.setMargins(dp(12), 0, dp(8), 0);
        TextView hTitle = tv("Backup & Restore", 17, TXT);
        hTitle.setTypeface(medium());
        TextView hSub = tv(anySaved ? "Saved backup sources ready" : "Protect your offline ledger", 11, DIM);
        hTxt.addView(hTitle);
        hTxt.addView(hSub);
        hdr.addView(hTxt, htLp);

        TextView pill = tv(anySaved ? "CONNECTED" : "LOCAL-FIRST", 10, hAcc);
        pill.setTypeface(medium());
        pill.setPadding(dp(8), dp(3), dp(8), dp(3));
        pill.setBackground(rr(tint(hAcc, light ? 0x18 : 0x24), 10));
        hdr.addView(pill);
        box.addView(hdr);

        // Status summary card
        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        infoCard.setBackground(RELIEF2 ? neoRaisedTier25D(16, 2) : glassGrad(14, false));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(-1, -2);
        icLp.setMargins(0, dp(RELIEF ? 8 : 12), 0, dp(RELIEF ? 6 : 8));
        if (anySaved) {
            TextView sHdr = tv("DETECTED SOURCES", 10, CYAN);
            sHdr.setTypeface(medium());
            infoCard.addView(sHdr);
            if (gmail != null && !gmail.isEmpty()) infoCard.addView(tv("\u25CF Gmail: " + gmail, 12, TXT));
            if (hasDrive) infoCard.addView(tv("\u25CF Google Drive: Linked backup ready", 12, GREEN));
            if (hasFolder) infoCard.addView(tv("\u25CF Local folder: Latest backup ready", 12, GOLD));
            if (hasNas) infoCard.addView(tv("\u25CF Private NAS: " + nasUrl, 12, HERO1));
        } else {
            infoCard.addView(tv("Restore an existing backup or choose where your encrypted-free copies live (local folder, Google Drive, or Private Server / NAS).", 12, DIM));
        }
        box.addView(infoCard, icLp);

        final AlertDialog[] holder = {null};
        final boolean[] dontShow = {false};
        final java.util.function.Consumer<Runnable> runTile = act -> {
            if (dontShow[0]) p.edit().putBoolean("startup_bak_dont_show", true).apply();
            if (holder[0] != null) holder[0].dismiss();
            act.run();
        };

        ArrayList<View> tiles = new ArrayList<>();
        if (hasDrive) {
            tiles.add(settingsTile("\u2601\uFE0F", "Restore Drive", "Linked backup", CYAN, x -> runTile.accept(() -> restoreFromSavedUri(Uri.parse(gUri)))));
        }
        if (hasFolder) {
            tiles.add(settingsTile("\uD83D\uDCC2", "Restore Folder", "Latest auto-save", GOLD, x -> runTile.accept(() -> restoreFromSavedUri(localFile))));
        }
        if (hasNas) {
            tiles.add(settingsTile("\uD83D\uDDA5\uFE0F", "Restore NAS", "Private server", HERO1, x -> runTile.accept(this::nasRestoreBackup)));
        }
        if (anySaved) {
            tiles.add(settingsTile("\u2B06\uFE0F", "Back up now", "Sync all linked", GREEN, x -> runTile.accept(() -> {
                if (folderUri != null) autoBackupIfDue(true);
                if (hasDrive) gdriveBackupIfDue(true);
                if (hasNas) nasBackupIfDue(true);
                render();
            })));
        } else {
            tiles.add(settingsTile("\uD83D\uDCC1", "Restore file", ".json or .zip", GOLD, x -> runTile.accept(() -> pickFile(102, "*/*", null))));
            tiles.add(settingsTile("\u2601\uFE0F", "Google Drive", "Connect account", CYAN, x -> runTile.accept(() -> { tab = 5; sub = "bak"; render(); gmailConnectDialog(); })));
            tiles.add(settingsTile("\uD83D\uDDA5\uFE0F", "Private NAS", "Self-hosted URL", HERO1, x -> runTile.accept(() -> { tab = 5; sub = "bak"; render(); nasConfigDialog(); })));
        }
        tiles.add(settingsTile("\u2699\uFE0F", "Backup settings", "Folder & rules", 0xFFEC4899, x -> runTile.accept(() -> { tab = 5; sub = "bak"; render(); })));
        addTileGrid(box, tiles);

        LinearLayout chkRow = animatedTickRow("Do not show again", false, CYAN, dontShow, null);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(-1, -2);
        cLp.setMargins(0, dp(8), 0, 0);
        box.addView(chkRow, cLp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(-1, -2);
        brLp.setMargins(0, dp(RELIEF ? 8 : 14), 0, 0);

        Button bCancel = btn("Cancel", x -> {
            if (dontShow[0]) p.edit().putBoolean("startup_bak_dont_show", true).apply();
            if (holder[0] != null) holder[0].dismiss();
        });
        bCancel.setTextColor(DIM);
        bCancel.setMinHeight(0); bCancel.setMinimumHeight(dp(44));
        LinearLayout.LayoutParams bcLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        bcLp.setMargins(0, 0, dp(6), 0);
        btnRow.addView(bCancel, bcLp);

        Button bConfirm = btn("Confirm", x -> {
            if (dontShow[0]) p.edit().putBoolean("startup_bak_dont_show", true).apply();
            if (holder[0] != null) holder[0].dismiss();
        });
        bConfirm.setTextColor(0xFFFFFFFF);
        bConfirm.setTypeface(medium());
        bConfirm.setMinHeight(0); bConfirm.setMinimumHeight(dp(44));
        bConfirm.setBackground(ripple(0x33FFFFFF, rr(CYAN, 16), 16));
        LinearLayout.LayoutParams boLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        boLp.setMargins(dp(6), 0, 0, 0);
        btnRow.addView(bConfirm, boLp);
        box.addView(btnRow, brLp);

        AlertDialog dlg = new TB().setView(wrap(box)).create();
        holder[0] = dlg;
        dlg.show();
    }
    void nasConfigDialog() {
        SharedPreferences p = autoPrefs();
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        final EditText eu = edit("https://nas.local:5006/myfinance/backup.json", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        eu.setText(p.getString("nas_url", ""));
        final EditText euser = edit("Username (optional)", InputType.TYPE_CLASS_TEXT);
        euser.setText(p.getString("nas_user", ""));
        final EditText epass = edit("Password / Token (optional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        epass.setText(p.getString("nas_pass", ""));
        f.addView(label("Private server / NAS URL (HTTP, HTTPS, or WebDAV)")); f.addView(eu);
        f.addView(label("Username (optional)")); f.addView(euser);
        f.addView(label("Password or Bearer token (optional)")); f.addView(epass);
        f.addView(tv("\nYour backups are sent only to this server URL. Leave credentials blank if your local NAS does not require authentication.", 12, DIM));
        new TB().setTitle("Private Server / NAS").setView(wrap(f))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String u = eu.getText().toString().trim();
                    if (!u.isEmpty() && !u.startsWith("http://") && !u.startsWith("https://")) {
                        toast("URL must start with http:// or https://"); return;
                    }
                    autoPrefs().edit()
                            .putString("nas_url", u)
                            .putString("nas_user", euser.getText().toString().trim())
                            .putString("nas_pass", epass.getText().toString())
                            .apply();
                    toast(u.isEmpty() ? "Server cleared" : "Private server saved");
                    render();
                }).show();
    }
    void nasApplyAuth(java.net.HttpURLConnection conn, String user, String pass) {
        if ((user != null && !user.isEmpty()) || (pass != null && !pass.isEmpty())) {
            String raw = (user == null ? "" : user) + ":" + (pass == null ? "" : pass);
            String enc = android.util.Base64.encodeToString(raw.getBytes(StandardCharsets.UTF_8), android.util.Base64.NO_WRAP);
            conn.setRequestProperty("Authorization", "Basic " + enc);
        }
    }
    void nasBackupIfDue(final boolean force) {
        final SharedPreferences p = autoPrefs();
        final String url = p.getString("nas_url", "");
        final int fq = p.getInt("nas_freq", 0);
        if (url == null || url.isEmpty() || (fq == 0 && !force)) return;
        if (!force && System.currentTimeMillis() < p.getLong("nas_last", 0) + (fq == 2 ? 7 : 1) * 86400000L) return;
        final String user = p.getString("nas_user", ""), pass = p.getString("nas_pass", "");
        final String payload;
        try { payload = db.export().toString(); } catch (Exception e) { if (force) toast("Export error: " + e.getMessage()); return; }
        new Thread(() -> {
            java.net.HttpURLConnection conn = null;
            try {
                conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(12000);
                conn.setRequestMethod("PUT");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                nasApplyAuth(conn, user, pass);
                byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
                conn.setFixedLengthStreamingMode(bytes.length);
                OutputStream os = conn.getOutputStream(); os.write(bytes); os.flush(); os.close();
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
                p.edit().putLong("nas_last", System.currentTimeMillis()).putString("nas_status", "OK - uploaded (HTTP " + code + ")").apply();
                runOnUiThread(() -> { db.log("Private Server / NAS backup", "HTTP " + code); if (force) { toast("Backed up to Private Server / NAS"); render(); } });
            } catch (Exception e) {
                p.edit().putString("nas_status", "FAILED - " + e.getMessage()).apply();
                if (force) runOnUiThread(() -> { toast("NAS backup failed: " + e.getMessage()); render(); });
            } finally { if (conn != null) conn.disconnect(); }
        }).start();
    }
    void nasTestConnection() {
        final SharedPreferences p = autoPrefs();
        final String url = p.getString("nas_url", "");
        if (url == null || url.isEmpty()) { nasConfigDialog(); return; }
        final String user = p.getString("nas_user", ""), pass = p.getString("nas_pass", "");
        toast("Testing connection…");
        new Thread(() -> {
            java.net.HttpURLConnection conn = null;
            try {
                conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setConnectTimeout(6000); conn.setReadTimeout(6000);
                conn.setRequestMethod("HEAD");
                nasApplyAuth(conn, user, pass);
                int code = conn.getResponseCode();
                runOnUiThread(() -> toast("Server reachable (HTTP " + code + ")"));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Connection failed: " + e.getMessage()));
            } finally { if (conn != null) conn.disconnect(); }
        }).start();
    }
    void nasRestoreBackup() {
        final SharedPreferences p = autoPrefs();
        final String url = p.getString("nas_url", "");
        if (url == null || url.isEmpty()) { nasConfigDialog(); return; }
        final String user = p.getString("nas_user", ""), pass = p.getString("nas_pass", "");
        toast("Fetching backup from server…");
        new Thread(() -> {
            java.net.HttpURLConnection conn = null;
            try {
                conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(12000);
                conn.setRequestMethod("GET");
                nasApplyAuth(conn, user, pass);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
                String bodyStr = readAll(conn.getInputStream());
                final JSONObject o = new JSONObject(bodyStr);
                final String err = db.validate(o);
                runOnUiThread(() -> {
                    if (err != null) { new TB().setTitle("Invalid backup").setMessage(err).setPositiveButton("OK", null).show(); return; }
                    try {
                        new TB().setTitle("Restore from Server / NAS?")
                                .setMessage("Found " + o.getJSONArray("accounts").length() + " accounts and " + o.getJSONArray("transactions").length() + " transactions. Restoring replaces current data (a local safety copy is saved first).")
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Restore", (d, w) -> doRestore(o)).show();
                    } catch (Exception ex) { toast("Failed: " + ex.getMessage()); }
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast("Restore failed: " + e.getMessage()));
            } finally { if (conn != null) conn.disconnect(); }
        }).start();
    }
    void bakPage() {
        backRow("Backup & Restore");
        LinearLayout c = card();
        c.addView(tv("Local-first backups stay on your phone unless you configure Google Drive or your own private server / NAS. Keep a copy outside the phone.", 12, DIM));
        body.addView(c);

        String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
        TextView hLoc = tv("MANUAL BACKUP & DATA", 11, DIM); hLoc.setPadding(dp(4), dp(6), dp(4), dp(4)); body.addView(hLoc);
        ArrayList<View> mTiles = new ArrayList<>();
        mTiles.add(settingsTile("\uD83D\uDCBE", "JSON backup", "Records only", CYAN, x -> pickFile(101, "application/json", "MyFinance_backup_" + stamp + ".json")));
        mTiles.add(settingsTile("\uD83D\uDDC3\uFE0F", "ZIP + receipts", "Full archive", GOLD, x -> pickFile(112, "application/zip", "MyFinance_backup_" + stamp + ".zip")));
        mTiles.add(settingsTile("\uD83D\uDCE5", "Restore file", "From .json / .zip", GREEN, x -> pickFile(102, "*/*", null)));
        mTiles.add(settingsTile("\uD83C\uDFE6", "Import CSV", "Bank / UPI statement", HERO1, x -> pick("Import into which account?", db.accounts().names.toArray(new String[0]), i -> { csvAcc = db.accounts().ids.get(i); pickFile(104, "*/*", null); })));
        mTiles.add(settingsTile("\uD83D\uDCE4", "Export data", "CSV, Excel, PDF", 0xFFEC4899, x -> { sub = "exp"; render(); }));
        addTileGrid(body, mTiles);

        SharedPreferences p = autoPrefs(); String us = p.getString("uri", null); int fq = p.getInt("freq", 0); long last = p.getLong("last", 0);
        LinearLayout a = card(); a.addView(tv("Automatic local backup", 15, GOLD));
        a.addView(tv("Folder: " + (us == null ? "not chosen" : Uri.decode(us)) + "\nLast: " + (last == 0 ? "never" : new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(last))), 12, DIM));
        a.addView(tv("Status: " + p.getString("status", "none yet"), 12, p.getString("status", "").startsWith("FAILED") ? RED : DIM));
        body.addView(a);
        ArrayList<View> aTiles = new ArrayList<>();
        aTiles.add(settingsTile("\uD83D\uDCC1", "Backup folder", us == null ? "Not chosen" : "Change folder", GOLD, x -> { external = true; Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION); startActivityForResult(i, 113); }));
        aTiles.add(settingsTile("\u23F0", "Local schedule", fq == 0 ? "Off" : fq == 1 ? "Daily" : "Weekly", CYAN, x -> pick("Automatic backup", new String[]{"Off", "Daily", "Weekly"}, fq, i -> { autoPrefs().edit().putInt("freq", i).apply(); render(); })));
        aTiles.add(settingsTile("\u26A1", "Back up now", "Save to folder", GREEN, x -> { if (autoPrefs().getString("uri", null) == null) toast("Choose a folder first"); else { autoBackupIfDue(true); render(); } }));
        addTileGrid(body, aTiles);

        String nasUrl = p.getString("nas_url", ""); int nasFq = p.getInt("nas_freq", 0); long nasLast = p.getLong("nas_last", 0);
        LinearLayout nas = card(); nas.addView(tv("Private Server / NAS backup", 15, HERO1));
        nas.addView(tv("Endpoint: " + (nasUrl.isEmpty() ? "not configured" : nasUrl) + "\nLast: " + (nasLast == 0 ? "never" : new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(nasLast))), 12, DIM));
        nas.addView(tv("Status: " + p.getString("nas_status", "none yet"), 12, p.getString("nas_status", "").startsWith("FAILED") ? RED : DIM));
        body.addView(nas);
        ArrayList<View> nasTiles = new ArrayList<>();
        nasTiles.add(settingsTile("\uD83D\uDDA5\uFE0F", "Configure NAS", nasUrl.isEmpty() ? "Set server URL" : "Edit server", HERO1, x -> nasConfigDialog()));
        nasTiles.add(settingsTile("\uD83D\uDD0D", "Test server", "Check connection", CYAN, x -> nasTestConnection()));
        nasTiles.add(settingsTile("\u2B06\uFE0F", "Push backup", "Upload to NAS", GREEN, x -> nasBackupIfDue(true)));
        nasTiles.add(settingsTile("\u2B07\uFE0F", "Restore NAS", "Download & apply", GOLD, x -> nasRestoreBackup()));
        nasTiles.add(settingsTile("\uD83D\uDD01", "NAS schedule", nasFq == 0 ? "Off" : nasFq == 1 ? "Daily" : "Weekly", 0xFFF59E0B, x -> pick("NAS auto-backup", new String[]{"Off", "Daily", "Weekly"}, nasFq, i -> { autoPrefs().edit().putInt("nas_freq", i).apply(); render(); })));
        nasTiles.add(settingsTile("\uD83E\uDDF9", "Clear NAS", "Remove server", RED, x -> confirmStyled("\u26A0\uFE0F", "WARNING", "Clear Private Server / NAS?",
                "This will remove your saved Private Server / NAS URL, credentials, and disable NAS auto-backup. Backups already stored on your server will not be deleted.",
                "Clear NAS", RED, () -> {
                    autoPrefs().edit().remove("nas_url").remove("nas_user").remove("nas_pass").remove("nas_status").putInt("nas_freq", 0).apply();
                    toast("Server config cleared");
                    render();
                })));
        addTileGrid(body, nasTiles);

        String gmail = p.getString("gmail", null), gUri = p.getString("gdrive_uri", null); int gFq = p.getInt("gdrive_freq", 0); long gLast = p.getLong("gdrive_last", 0);
        LinearLayout gd = card(); gd.addView(tv("Google Drive backup", 15, CYAN));
        gd.addView(tv("Gmail: " + (gmail == null ? "not connected" : gmail) + "\nFile: " + (gUri == null ? "not linked" : nz(Uri.parse(gUri).getLastPathSegment(), "Drive file")) + "\nLast: " + (gLast == 0 ? "never" : new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(gLast))), 12, DIM));
        gd.addView(tv("Status: " + p.getString("gdrive_status", "none yet"), 12, p.getString("gdrive_status", "").startsWith("FAILED") ? RED : DIM));
        body.addView(gd);
        ArrayList<View> gdTiles = new ArrayList<>();
        gdTiles.add(settingsTile("\uD83D\uDCE7", gmail == null ? "Connect Gmail" : "Change Gmail", gmail == null ? "Optional label" : gmail, CYAN, x -> gmailConnectDialog()));
        gdTiles.add(settingsTile("\u2601\uFE0F", "Drive file", gUri == null ? "Link backup file" : "Change file", HERO1, x -> pickFile(114, "application/json", "MyFinance_GoogleDrive_Backup.json")));
        gdTiles.add(settingsTile("\u23F0", "Drive schedule", gFq == 0 ? "Off" : gFq == 1 ? "Daily" : "Weekly", GOLD, x -> pick("Google Drive auto-backup", new String[]{"Off", "Daily", "Weekly"}, gFq, i -> { autoPrefs().edit().putInt("gdrive_freq", i).apply(); render(); })));
        gdTiles.add(settingsTile("\u26A1", "Sync Drive now", "Upload backup", GREEN, x -> { if (autoPrefs().getString("gdrive_uri", null) == null) pickFile(114, "application/json", "MyFinance_GoogleDrive_Backup.json"); else { gdriveBackupIfDue(true); render(); } }));
        addTileGrid(body, gdTiles);

        final boolean[] showAtStart = {!p.getBoolean("startup_bak_dont_show", false)};
        LinearLayout spRow = animatedTickRow("Ask Backup & Restore on app launch", showAtStart[0], CYAN, showAtStart, () -> {
            autoPrefs().edit().putBoolean("startup_bak_dont_show", !showAtStart[0]).apply();
            toast(showAtStart[0] ? "Startup prompt enabled" : "Startup prompt hidden");
        });
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(-1, -2);
        spLp.setMargins(0, dp(10), 0, 0);
        body.addView(spRow, spLp);
    }

    // ---------- export ----------
    String exportSummary() {
        if (!xf.active()) return "Everything (no filter)";
        StringBuilder b = new StringBuilder("Filtered:");
        if (xf.kind != null) b.append(' ').append(cap(xf.kind));
        if (xf.from > 0) b.append(" from ").append(df.format(new Date(xf.from)));
        if (xf.to > 0) b.append(" to ").append(df.format(new Date(xf.to - 1)));
        if (xf.cat > 0) b.append(" · category"); if (xf.acc > 0) b.append(" · account"); if (xf.cur != null) b.append(" · ").append(xf.cur); if (xf.method != null) b.append(" · ").append(xf.method);
        return b.toString();
    }
    void expPage() {
        backRow("Export");
        LinearLayout c = card(); c.addView(tv("Amounts keep their original currency. Store exported files carefully.", 12, DIM)); body.addView(c);

        LinearLayout t = card(); t.addView(tv("Transactions", 14, GOLD)); t.addView(tv(exportSummary(), 12, xf.active() ? GOLD : DIM)); body.addView(t);
        ArrayList<View> txTiles = new ArrayList<>();
        txTiles.add(settingsTile("\uD83D\uDCE4", "Export transactions", "CSV, Excel, PDF", GREEN, x -> pick("Format", FMT, i -> startExport("tx", i))));
        addTileGrid(body, txTiles);

        TextView oh = tv("OTHER RECORDS", 11, DIM); oh.setPadding(dp(4), dp(RELIEF ? 8 : 12), dp(4), dp(RELIEF ? 2 : 4)); body.addView(oh);
        ArrayList<View> oTiles = new ArrayList<>();
        oTiles.add(settingsTile("\uD83D\uDCF2", "UPI records", "Incl. status", CYAN, x -> pick("Format", FMT, i -> startExport("upi", i))));
        oTiles.add(settingsTile("\uD83E\uDD1D", "Debts & repayments", "Lent & borrowed", HERO1, x -> pick("Format", FMT, i -> startExport("debt", i))));
        oTiles.add(settingsTile("\uD83C\uDFAF", "Saving goals", "History & progress", GREEN, x -> pick("Format", FMT, i -> startExport("goal", i))));
        oTiles.add(settingsTile("\uD83D\uDCCA", "Budget report", "This month", 0xFFF59E0B, x -> pick("Format", FMT, i -> startExport("budget", i))));
        addTileGrid(body, oTiles);
    }
    void startExport(String kind, int fmt) {
        expKind = kind; String[] ext = {"csv", "xlsx", "pdf"}, mime = {"text/csv", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/pdf"};
        pickFile(120 + fmt, mime[fmt], "MyFinance_" + kind + "_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date()) + "." + ext[fmt]);
    }
    List<String[]> tableFor(String kind) {
        if (kind.equals("upi")) return db.upiTable(); if (kind.equals("debt")) return db.debtTable();
        if (kind.equals("goal")) return db.goalTable(); if (kind.equals("budget")) return db.budgetTable();
        return db.txTable(xf);
    }
    void doExport(Uri u, int fmt) throws Exception {
        List<String[]> t = tableFor(expKind);
        OutputStream os = getContentResolver().openOutputStream(u, "wt"); if (os == null) throw new IOException("Cannot open destination");
        try {
            if (fmt == 0) os.write(Db.toCsv(t).getBytes(StandardCharsets.UTF_8));
            else if (fmt == 1) Exporter.xlsx(t, expKind, os);
            else pdfExport(t, os);
            os.flush();
        } finally { os.close(); }
        db.log("Exported", expKind + " as " + FMT[fmt] + " (" + (t.size() - 1) + " rows)"); toast("Exported " + (t.size() - 1) + " record(s)");
    }
    void pdfExport(List<String[]> t, OutputStream os) throws IOException {
        String[] titles = {"tx", "Transactions", "upi", "UPI records", "debt", "Money lent and borrowed", "goal", "Saving goals", "budget", "Budget report"}; String title = "Report";
        for (int i = 0; i < titles.length; i += 2) if (titles[i].equals(expKind)) title = titles[i + 1];
        int[] cols; float[] wt; ArrayList<String> foot = new ArrayList<>();
        if (expKind.equals("tx")) {
            cols = new int[]{1, 2, 3, 4, 8, 5, 11}; wt = new float[]{1.6f, 0.9f, 1f, 0.6f, 1.5f, 1.4f, 3f};
            TreeMap<String, double[]> m = new TreeMap<>();
            for (int i = 1; i < t.size(); i++) { String[] r = t.get(i); if (r[2].equals("TRANSFER")) continue; double[] a = m.get(r[4]); if (a == null) { a = new double[2]; m.put(r[4], a); } a[r[2].equals("INCOME") ? 0 : 1] += Double.parseDouble(r[3]); }
            foot.add("Totals by original currency (transfers between your own accounts are excluded):");
            for (Map.Entry<String, double[]> e : m.entrySet()) foot.add(e.getKey() + "   income " + String.format(Locale.US, "%,.2f", e.getValue()[0]) + "   expenses " + String.format(Locale.US, "%,.2f", e.getValue()[1]) + "   net " + String.format(Locale.US, "%,.2f", e.getValue()[0] - e.getValue()[1]));
        } else { int n = Math.min(7, t.get(0).length); cols = new int[n]; wt = new float[n]; for (int i = 0; i < n; i++) { cols[i] = i; wt[i] = 1f; } }
        Exporter.pdf("My Finance – " + title, "Generated " + new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date()) + " · " + (t.size() - 1) + " record(s) · original currencies, not converted", t, cols, wt, foot, os);
    }

    /** Handles the v4 request codes. Returns true when the code belonged to v4. */
    boolean handleV4(int req, Uri u) throws Exception {
        if (req == 110) { attachReceipt(u); return true; }
        if (req == 115) {
            String name = displayName(u), ext = ""; int dot = name.lastIndexOf('.');
            if (dot >= 0 && name.length() - dot <= 6) ext = name.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
            String stored = "upi_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 100000) + ext;
            File out = new File(rcptDir(), stored);
            InputStream in = getContentResolver().openInputStream(u); if (in == null) throw new IOException("Cannot open the file");
            FileOutputStream fo = new FileOutputStream(out); byte[] buf = new byte[16384]; int n; long total = 0;
            try {
                while ((n = in.read(buf)) > 0) { total += n; if (total > 25L * 1024 * 1024) { out.delete(); toast("That file is larger than 25 MB"); return true; } fo.write(buf, 0, n); }
            } catch (IOException e) { out.delete(); throw e; } finally { fo.close(); in.close(); }
            upiPendingRcpt = stored; upiPendingRcptName = name;
            if (rcptUpi >= 0) db.setUpiReceipt(rcptUpi, stored, name);
            if (upiAttachLbl != null) { upiAttachLbl.setText("Attached: " + name); upiAttachLbl.setTextColor(CYAN); }
            toast("Screenshot / file attached");
            return true;
        }
        if (req == 111) {
            OutputStream os = getContentResolver().openOutputStream(u, "wt"); if (os == null) throw new IOException("Cannot open destination");
            FileInputStream fi = new FileInputStream(new File(rcptDir(), rcptSrc)); try { copy(fi, os); os.flush(); } finally { fi.close(); os.close(); }
            toast("Receipt saved"); return true;
        }
        if (req == 112) { writeBackupZip(u); return true; }
        if (req == 113) {
            getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            SharedPreferences.Editor e = autoPrefs().edit().putString("uri", u.toString()); if (autoPrefs().getInt("freq", 0) == 0) e.putInt("freq", 1); e.apply();
            toast("Folder saved. Daily automatic backup is on; change it below."); render(); return true;
        }
        if (req == 114) {
            try { getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION); } catch (Exception ignored) {}
            SharedPreferences.Editor e = autoPrefs().edit().putString("gdrive_uri", u.toString());
            if (autoPrefs().getInt("gdrive_freq", 0) == 0) e.putInt("gdrive_freq", 1);
            e.apply();
            gdriveBackupIfDue(true);
            render(); return true;
        }
        if (req >= 120 && req <= 122) { doExport(u, req - 120); return true; }
        if (req == 125 || req == 126) {
            if (insExpTable == null || insExpTable.isEmpty()) { toast("Nothing to export"); return true; }
            OutputStream os = getContentResolver().openOutputStream(u, "wt");
            if (os == null) throw new IOException("Cannot open destination");
            try {
                if (req == 125) {
                    Exporter.xlsx(insExpTable, insExpSheet == null ? "Insights" : insExpSheet, os);
                } else {
                    int n = insExpTable.get(0).length;
                    int[] cols = new int[n]; float[] wt = new float[n];
                    for (int i = 0; i < n; i++) { cols[i] = i; wt[i] = (i == 0 ? 1.8f : 1.1f); }
                    Exporter.pdf("My Finance – " + insExpTitle, insExpSub, insExpTable, cols, wt,
                            insExpFoot == null ? new ArrayList<>() : insExpFoot, os);
                }
                os.flush();
            } finally { os.close(); }
            db.log("Exported", insExpTitle + (req == 125 ? " (Excel)" : " (PDF)"));
            toast("Exported " + insExpTitle + (req == 125 ? " as Excel" : " as PDF"));
            return true;
        }
        return false;
    }
}
