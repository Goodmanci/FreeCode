package com.myfinance.offline;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import android.app.Instrumentation;
import android.app.UiAutomation;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.AmbiguousViewMatcherException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Instrumented (emulator/device) test that drives MyFinance like a user, saves a PNG of
 * every state, and writes down what happened: timings, scroll/animation samples and a
 * layout audit of every screenshot.
 *
 * Outputs (app-private files/screenshots/, pulled by scripts/capture-screenshots.sh):
 *   NN-*.png        one screenshot per state (about 38)
 *   report.txt      one PASS/FAIL line per step
 *   observations.txt  for every step:
 *                     - tap latency: time from the injected tap to the visible change
 *                       (page text, dialog open, dialog closed), plus the header title
 *                       fade samples (alpha / translation) after a page switch
 *                     - dialog open: time to visible and window-size samples while the
 *                       dialog window animates
 *                     - every swipe: status before release, scrollY trace during the drag,
 *                       settle time after release, distance moved, before/after offsets
 *                     - after every screenshot a layout audit of the live UI: screen size
 *                       and density, view counts, ScrollView offset/range, visible texts
 *                       (dp position, sp size, colour), tap targets with dp size, rows of
 *                       sibling targets with gaps and height differences, and warnings for
 *                       clipped nodes, overlapping touch targets, off-centre full-width
 *                       controls, truncated (ellipsised) text and text below 10sp
 *                     - the app's install-time security flags (backup, cleartext, exported
 *                       components, permissions)
 *                   Latencies are polled every ~8-15 ms, so each includes a small polling
 *                   overhead (about 20-50 ms); swipes are real injected touch events.
 *
 * Each step is wrapped individually: a failing step is logged, a "failed-*" screenshot is
 * taken, any open dialog is dismissed, and the remaining steps still run. The test fails at
 * the end if any step failed.
 *
 * It is NOT part of the sharedTest source set. scripts/capture-screenshots.sh
 * runs it on the CI emulator and pulls the PNGs and text files out with `adb exec-out run-as`.
 *
 * Run manually on a booted emulator:
 *   ./gradlew installDebug installDebugAndroidTest
 *   adb shell am instrument -w -e class com.myfinance.offline.ScreenshotTest \
 *       com.myfinance.offline.test/androidx.test.runner.AndroidJUnitRunner
 */
@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

    private static final String TAG = "Screenshots";
    private static final long SETTLE_MS = 1100;   // let the app's own fade/slide/count-up animations finish
    private static final long TAP_MS = 450;       // pause after a state-changing tap before the next action / screenshot

    private interface StepBody {
        void run() throws Exception;
    }

    private interface Cond {
        boolean ok();
    }

    private final List<String> report = new ArrayList<String>();
    private final StringBuilder obs = new StringBuilder();
    private final List<String> curNotes = new ArrayList<String>();
    private int stepNo = 0;
    private int failed = 0;
    private String firstFailure = "";
    private ActivityScenario<MainActivity> sc;
    private MainActivity act;
    private int screenW, screenH;
    private float density;

    @Before
    public void prepare() {
        // Same switch the shared Espresso test uses: suppress the first-run "Backup & Restore" prompt.
        Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ctx.getSharedPreferences("auto", Context.MODE_PRIVATE)
                .edit().putBoolean("startup_bak_dont_show", true).commit();
        deleteRecursively(screenshotDir());
        //noinspection ResultOfMethodCallIgnored
        screenshotDir().mkdirs();
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        screenW = dm.widthPixels;
        screenH = dm.heightPixels;
        density = dm.density <= 0 ? 1f : dm.density;
        report.clear();
        curNotes.clear();
        obs.setLength(0);
        obs.append("ScreenshotTest observations\n");
        obs.append("format: [S01 name] PASS/FAIL, then notes; 'shot ...' lines are followed by the layout audit of that screenshot\n");
        obs.append("notes: latencies are measured by polling every ~8-15 ms (add ~20-50 ms polling overhead); swipes are real injected touches\n\n");
        stepNo = 0;
        failed = 0;
        firstFailure = "";
        writeReport();
        writeObs();
    }

    @Test
    public void captureMainScreens() throws Exception {
        long tLaunch = nowMs();
        sc = ActivityScenario.launch(MainActivity.class);
        long launchMs = nowMs() - tLaunch;
        sc.onActivity(a -> act = a);

        // ---------------- S01: launch + security audit + first screen ----------------
        step("launch, security audit, home first screen", () -> {
            long w = timeUntil(() -> UiObserver.pageHasText(act, "TOTAL BALANCE", false), 8000);
            note("ActivityScenario.launch() returned in %d ms (activity created, resumed, first frame requested)", launchMs);
            note("first screen ('TOTAL BALANCE' on the page): %s", ready(w));
            if (w < 0) throw new AssertionError("home screen never showed TOTAL BALANCE");
            raw(UiObserver.securityAudit(InstrumentationRegistry.getInstrumentation().getTargetContext()));
            shotPage("01-home");
        });

        // ---------------- S02-S03: vertical swipes on Home ----------------
        step("home: swipe up (scroll down)", () -> {
            SwipeData d = measuredSwipe("swipe up on Home", 0.50f, 0.78f, 0.50f, 0.42f, 320);
            if (d == null) throw new AssertionError("no visible ScrollView on Home");
            shotPage("02-home-scrolled");
        });

        step("home: swipe down to the top", () -> {
            SwipeData d = measuredSwipe("swipe down on Home #1", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            if (d != null && d.yEnd > 0) measuredSwipe("swipe down on Home #2", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            int[] si = UiObserver.scrollInfo(act);
            if (si != null) note("at top after swiping down: scrollY=%d (0 = top of page)", si[0]);
            requireShown(allOf(withText("TOTAL BALANCE"), isDisplayed()), "TOTAL BALANCE after swiping back down");
            shotPage("03-home-top");
        });

        // ---------------- S04-S06: Add expense dialog ----------------
        step("home: tap Expenses tile -> Add expense dialog", () -> {
            long ms = openDialogAndMeasure("Expenses tile -> 'Add expense' dialog", clickableTile("Expenses"),
                    () -> onView(clickableTile("Expenses")).perform(scrollTo(), click()), "Add expense", 5000);
            note("dialog open: title visible in %s, window size stabilised in %s", ready(ms), stableNote(ms));
            shotDialog("04-add-expense-dialog");
        });

        step("expense dialog: amount, payment-method pills, notes", () -> {
            long t0 = nowMs();
            onView(allOf(withHint("0.00"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("250.50"));
            note("typed amount 250.50 (Espresso replaceText) in %d ms", nowMs() - t0);
            dialogPill("payment method UPI", "UPI", () -> clickDialogItem("UPI"), () -> UiObserver.activeWindowHasExact("UPI app"));
            SystemClock.sleep(TAP_MS);
            shotDialog("05-expense-method-upi");
            dialogPill("payment method Card", "Card", () -> clickDialogItem("Card"), () -> UiObserver.activeWindowHasExact("Card type"));
            SystemClock.sleep(TAP_MS);
            shotDialog("06-expense-method-card");
            dialogPill("payment method Bank transfer", "Bank transfer", () -> clickDialogItem("Bank transfer"), () -> UiObserver.activeWindowHasExact("Bank"));
            SystemClock.sleep(TAP_MS);
            shotDialog("07-expense-method-bank");
            // The Cheque panel only shows EditTexts (whose text is a hint, not visible text), so
            // there is no visible text to wait for; the screenshot + dialog audit confirm the panel.
            dialogPill("payment method Cheque", "Cheque", () -> clickDialogItem("Cheque"), () -> true);
            SystemClock.sleep(TAP_MS);
            shotDialog("08-expense-method-cheque");
            dialogPill("payment method Cash", "Cash", () -> clickDialogItem("Cash"), () -> UiObserver.activeWindowHasExact("Currency"));
            SystemClock.sleep(TAP_MS);
            t0 = nowMs();
            onView(allOf(withHint("Notes (optional)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("ScreenshotTest lunch"));
            note("typed note 'ScreenshotTest lunch' in %d ms", nowMs() - t0);
            SystemClock.sleep(TAP_MS);
            shotDialog("09-expense-filled");
        });

        step("expense dialog: Save, verify in Recent transactions", () -> {
            long closed = dialogButtonTap("Save expense", "Save", () -> clickDialogButton("Save"), () -> !dialogShowing(), 4000, true);
            note("dialog closed %s after the tap", ready(closed));
            SystemClock.sleep(350);
            long t0 = nowMs();
            onView(withText(containsString("ScreenshotTest lunch"))).perform(scrollTo());
            note("Espresso scrollTo the new transaction: %d ms", nowMs() - t0);
            requireShown(allOf(withText(containsString("ScreenshotTest lunch")), isDisplayed()), "new expense row 'ScreenshotTest lunch'");
            note("expense row with note 'ScreenshotTest lunch' is visible on Home (saved)");
            shotPage("10-home-after-expense");
        });

        // ---------------- S07-S09: Add income dialog ----------------
        step("home: nav Home, tap Income tile -> Add income dialog", () -> {
            long home = tapViewAndWait("nav tab Home", navTab("Home"), () -> onView(navTab("Home")).perform(click()),
                    () -> UiObserver.pageHasText(act, "TOTAL BALANCE", false), 3000, true, true);
            note("nav Home: home header + balance visible %s", ready(home));
            long ms = openDialogAndMeasure("Income tile -> 'Add income' dialog", clickableTile("Income"),
                    () -> onView(clickableTile("Income")).perform(scrollTo(), click()), "Add income", 5000);
            note("dialog open: title visible in %s, window size stabilised in %s", ready(ms), stableNote(ms));
            shotDialog("11-add-income-dialog");
        });

        step("income dialog: amount, Bank transfer > SBI, notes", () -> {
            long t0 = nowMs();
            onView(allOf(withHint("0.00"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("5000"));
            note("typed amount 5000 in %d ms", nowMs() - t0);
            // "Bank" is already on screen before the Bank transfer pill is tapped, so these
            // checks record the tap itself; the dialog audit in observations.txt shows the panel.
            dialogPill("payment method Bank transfer", "Bank transfer", () -> clickDialogItem("Bank transfer"), () -> true);
            dialogPill("bank SBI", "SBI", () -> clickDialogItem("SBI"), () -> true);
            t0 = nowMs();
            onView(allOf(withHint("Notes (optional)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("ScreenshotTest salary"));
            note("typed note 'ScreenshotTest salary' in %d ms", nowMs() - t0);
            SystemClock.sleep(TAP_MS);
            shotDialog("12-add-income-filled");
        });

        step("income dialog: Save, verify in Recent transactions", () -> {
            long closed = dialogButtonTap("Save income", "Save", () -> clickDialogButton("Save"), () -> !dialogShowing(), 4000, true);
            note("dialog closed %s after the tap", ready(closed));
            SystemClock.sleep(350);
            onView(withText(containsString("ScreenshotTest salary"))).perform(scrollTo());
            requireShown(allOf(withText(containsString("ScreenshotTest salary")), isDisplayed()), "new income row 'ScreenshotTest salary'");
            note("income row with note 'ScreenshotTest salary' is visible on Home (saved)");
            shotPage("13-home-after-income");
        });

        // ---------------- S10-S11: Add expense with a brand-new ("Other") category ----------------
        step("home: tap Expenses tile, pick category Other in the spinner", () -> {
            tapViewAndWait("nav tab Home", navTab("Home"), () -> onView(navTab("Home")).perform(click()),
                    () -> UiObserver.pageHasText(act, "TOTAL BALANCE", false), 3000, true, false);
            long ms = openDialogAndMeasure("Expenses tile -> 'Add expense' dialog", clickableTile("Expenses"),
                    () -> onView(clickableTile("Expenses")).perform(scrollTo(), click()), "Add expense", 5000);
            note("dialog open: title visible in %s", ready(ms));
            long t0 = nowMs();
            // The category Spinner opens a PopupWindow list, so onData(...).inRoot(isDialog()) has no
            // dialog root to work in (it used to hang ~13 s and leave the popup open). Tap the spinner
            // and the "Other" row with real injected touches found through the accessibility tree.
            boolean picked = selectSpinnerItem("Travel", "Other");
            if (!picked) {
                note("spinner: accessibility taps not available (Travel row never appeared); using Espresso onData in the popup root");
                onView(isAssignableFrom(Spinner.class)).inRoot(isDialog()).perform(click());
                SystemClock.sleep(250);
                onData(allOf(is(instanceOf(String.class)), is("Other"))).inRoot(isPlatformPopup()).perform(click());
            }
            long shown = timeUntil(() -> isDialogShown(withHint("Specify other category (optional)")), 3000);
            note("spinner 'Other' selected (%s in %d ms); 'Specify other category' field visible after %s",
                    picked ? "injected taps on spinner + popup row" : "Espresso popup fallback", nowMs() - t0, ready(shown));
            if (shown < 0) throw new AssertionError("the 'Specify other category (optional)' field did not appear after picking Other");
            SystemClock.sleep(TAP_MS);
            shotDialog("14-add-expense-category-other");
        });

        step("expense dialog: custom category name + amount, Save", () -> {
            onView(allOf(withHint("Specify other category (optional)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("Screenshot Cat"));
            onView(allOf(withHint("0.00"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("75"));
            SystemClock.sleep(TAP_MS);
            shotDialog("15-add-expense-custom-filled");
            long closed = dialogButtonTap("Save custom-category expense", "Save", () -> clickDialogButton("Save"), () -> !dialogShowing(), 4000, true);
            note("dialog closed %s after the tap", ready(closed));
            SystemClock.sleep(350);
            onView(withText("Screenshot Cat")).perform(scrollTo());
            requireShown(allOf(withText("Screenshot Cat"), isDisplayed()), "row for the new category 'Screenshot Cat'");
            note("new category row 'Screenshot Cat' is visible on Home (category created and saved)");
            shotPage("16-home-after-custom-category");
        });

        // ---------------- S12: horizontal swipe navigation ----------------
        step("home: swipe left across the header -> Budgets", () -> {
            tapViewAndWait("nav tab Home", navTab("Home"), () -> onView(navTab("Home")).perform(click()),
                    () -> UiObserver.pageHasText(act, "TOTAL BALANCE", false), 3000, true, false);
            long ms = measuredHeaderSwipe("swipe LEFT across header (Home -> Budgets)", true, "BUDGETS");
            if (ms < 0) {
                onView(navTab("Budgets")).perform(click());
                SystemClock.sleep(TAP_MS);
                throw new AssertionError("horizontal swipe-left on Home did not open Budgets (used the nav bar fallback)");
            }
            shotPage("17-budgets-after-swipe-left");
        });

        // ---------------- S13-S14: Budgets ----------------
        step("budgets: swipe down to top, swipe up, swipe back down", () -> {
            measuredSwipe("swipe down on Budgets", 0.50f, 0.42f, 0.50f, 0.78f, 280);
            SystemClock.sleep(250);
            shotPage("18-budgets-top");
            measuredSwipe("swipe up on Budgets", 0.50f, 0.78f, 0.50f, 0.42f, 320);
            SystemClock.sleep(350);
            shotPage("19-budgets-scrolled");
            measuredSwipe("swipe down on Budgets #1", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            measuredSwipe("swipe down on Budgets #2", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            SystemClock.sleep(300);
        });

        step("budgets: add a budget and Save", () -> {
            long ms = openDialogAndMeasure("add button -> 'New budget' dialog", addButtonMatcher("Add budget", "+ Add budget"), null, "New budget", 5000);
            note("dialog open: title visible in %s", ready(ms));
            shotDialog("20-new-budget-dialog");
            onView(allOf(withHint("Budget name (e.g. Lifestyle, Groceries)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("Screenshot Budget"));
            onView(allOf(withHint("0.00"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("1500"));
            SystemClock.sleep(TAP_MS);
            shotDialog("21-new-budget-filled");
            long closed = dialogButtonTap("Save budget", "Save", () -> clickDialogButton("Save"), () -> !dialogShowing(), 4000, true);
            note("dialog closed %s after the tap", ready(closed));
            SystemClock.sleep(400);
            onView(withText("Screenshot Budget")).perform(scrollTo());
            requireShown(allOf(withText("Screenshot Budget"), isDisplayed()), "budget card 'Screenshot Budget'");
            note("budget card 'Screenshot Budget' is visible after saving");
            shotPage("22-budgets-after-save");
        });

        step("budgets: swipe left across the header -> Insights", () -> {
            measuredSwipe("swipe down on Budgets before the header swipe", 0.50f, 0.42f, 0.50f, 0.78f, 280);
            measuredSwipe("swipe down on Budgets before the header swipe", 0.50f, 0.42f, 0.50f, 0.78f, 280);
            SystemClock.sleep(300);
            long ms = measuredHeaderSwipe("swipe LEFT across header (Budgets -> Insights)", true, "INSIGHTS");
            if (ms < 0) {
                onView(navTab("Insights")).perform(click());
                SystemClock.sleep(TAP_MS);
                throw new AssertionError("horizontal swipe-left on Budgets did not open Insights (used the nav bar fallback)");
            }
            shotPage("23-insights-after-swipe-left");
        });

        // ---------------- S15-S19: Insights ----------------
        step("insights: graph tab Expenses", () -> {
            long ms = tapViewAndWait("Insights dock tab 'Expenses'", dockTab("Expenses"), () -> onView(dockTab("Expenses")).perform(click()),
                    () -> UiObserver.pageHasText(act, "Expenses (", true), 3000, false, false);
            SystemClock.sleep(450);
            shotPage("24-insights-expenses");
        });

        step("insights: graph tab Net Trend", () -> {
            tapViewAndWait("Insights dock tab 'Net Trend'", dockTab("Net Trend"), () -> onView(dockTab("Net Trend")).perform(click()),
                    () -> UiObserver.pageHasText(act, "Net Trend (", true), 3000, false, false);
            SystemClock.sleep(450);
            shotPage("25-insights-net-trend");
        });

        step("insights: graph tab Mode Of Payment", () -> {
            tapViewAndWait("Insights dock tab 'Mode Of Payment'", dockTab("Mode Of Payment"), () -> onView(dockTab("Mode Of Payment")).perform(click()),
                    () -> UiObserver.pageHasText(act, "Mode Of Payment (", true), 3000, false, false);
            SystemClock.sleep(450);
            shotPage("26-insights-mode-of-payment");
        });

        step("insights: swipe up and back down", () -> {
            measuredSwipe("swipe up on Insights", 0.50f, 0.80f, 0.50f, 0.46f, 320);
            SystemClock.sleep(350);
            shotPage("27-insights-scrolled");
            measuredSwipe("swipe down on Insights #1", 0.50f, 0.46f, 0.50f, 0.80f, 300);
            measuredSwipe("swipe down on Insights #2", 0.50f, 0.46f, 0.50f, 0.80f, 300);
            SystemClock.sleep(300);
        });

        step("insights: swipe right across the header -> Budgets", () -> {
            long ms = measuredHeaderSwipe("swipe RIGHT across header (Insights -> Budgets)", false, "BUDGETS");
            if (ms < 0) {
                onView(navTab("Budgets")).perform(click());
                SystemClock.sleep(TAP_MS);
                throw new AssertionError("horizontal swipe-right on Insights did not open Budgets (used the nav bar fallback)");
            }
            shotPage("28-budgets-after-swipe-right");
        });

        // ---------------- S20: Savings pill ----------------
        step("budgets: switch to the Savings pill", () -> {
            tapViewAndWait("Budgets/Savings pill 'Savings'", subTabPill("Savings"), () -> onView(subTabPill("Savings")).perform(scrollTo(), click()),
                    () -> UiObserver.pageHasText(act, "SAVINGS", false), 3000, true, true);
            SystemClock.sleep(TAP_MS);
            shotPage("29-savings-tab");
        });

        // ---------------- S21: Savings goal ----------------
        step("savings: add a goal and Save", () -> {
            long ms = openDialogAndMeasure("add button -> 'New goal' dialog", addButtonMatcher("Add goal", "+ New goal"), null, "New goal", 5000);
            note("dialog open: title visible in %s", ready(ms));
            shotDialog("30-new-goal-dialog");
            onView(allOf(withHint("Goal name (e.g. Emergency fund)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("Screenshot Goal"));
            onView(allOf(withHint("0.00"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("10000"));
            onView(allOf(withHint("Notes (optional)"), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), replaceText("ScreenshotTest goal note"));
            SystemClock.sleep(TAP_MS);
            shotDialog("31-new-goal-filled");
            long closed = dialogButtonTap("Save goal", "Save", () -> clickDialogButton("Save"), () -> !dialogShowing(), 4000, true);
            note("dialog closed %s after the tap", ready(closed));
            SystemClock.sleep(400);
            // The name appears twice on Savings (the small tile label and the wallet-card title), so
            // match the wallet card specifically instead of onView(withText(...)).
            onView(goalCardName("Screenshot Goal")).perform(scrollTo());
            requireShown(allOf(goalCardName("Screenshot Goal"), isDisplayed()), "goal card 'Screenshot Goal'");
            note("goal card 'Screenshot Goal' is visible after saving");
            shotPage("32-savings-after-save");
        });

        // ---------------- S22-S25: Profile ----------------
        step("profile: open tab", () -> {
            long ms = tapViewAndWait("nav tab Profile", navTab("Profile"), () -> onView(navTab("Profile")).perform(click()),
                    () -> UiObserver.pageHasText(act, "PROFILE DETAILS", false), 4000, true, true);
            shotPage("33-profile");
        });

        step("profile: swipe up and back down", () -> {
            measuredSwipe("swipe up on Profile", 0.50f, 0.78f, 0.50f, 0.42f, 320);
            SystemClock.sleep(350);
            shotPage("34-profile-scrolled");
            measuredSwipe("swipe down on Profile #1", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            measuredSwipe("swipe down on Profile #2", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            SystemClock.sleep(300);
        });

        step("profile: edit name + role and Save profile", () -> {
            onView(allOf(withHint("Your name"), isDisplayed())).perform(scrollTo(), replaceText("Screenshot Tester"));
            onView(allOf(withHint("Occupation / Role (optional)"), isDisplayed())).perform(scrollTo(), replaceText("QA Tester"));
            SystemClock.sleep(TAP_MS);
            shotPage("35-profile-filled");
            // The Save button sits below the fold; bring it on screen before tapping it.
            onView(allOf(withText("Save profile"), isAssignableFrom(Button.class))).perform(scrollTo());
            SystemClock.sleep(200);
            long ms = tapViewAndWait("'Save profile' button", allOf(withText("Save profile"), isDisplayed()),
                    () -> onView(allOf(withText("Save profile"), isDisplayed())).perform(click()),
                    () -> UiObserver.pageHasText(act, "Screenshot Tester", false), 3000, true, false);
            if (ms < 0) throw new AssertionError("profile name in the header card did not change after Save profile");
            SystemClock.sleep(350);
            // The rebuilt form's EditText holds the same text, so match the header TextView only.
            Matcher<View> headerName = allOf(withText("Screenshot Tester"), not(isAssignableFrom(EditText.class)));
            onView(headerName).perform(scrollTo());
            requireShown(allOf(headerName, isDisplayed()), "saved profile name in the header card");
            note("header card shows 'Screenshot Tester' after saving the profile");
            shotPage("36-profile-saved");
        });

        // ---------------- S26: Home final state ----------------
        step("home: final view with the new data", () -> {
            tapViewAndWait("nav tab Home", navTab("Home"), () -> onView(navTab("Home")).perform(click()),
                    () -> UiObserver.pageHasText(act, "TOTAL BALANCE", false), 3000, true, true);
            measuredSwipe("swipe down on Home to reach the top", 0.50f, 0.42f, 0.50f, 0.78f, 300);
            SystemClock.sleep(300);
            shotPage("37-home-final-top");
            onView(withText(containsString("ScreenshotTest lunch"))).perform(scrollTo());
            requireShown(allOf(withText(containsString("ScreenshotTest lunch")), isDisplayed()), "saved expense still listed on Home");
            shotPage("38-home-final-recent");
        });

        writeReport();
        writeObs();
        if (failed > 0) {
            throw new AssertionError("ScreenshotTest: " + failed + " of " + stepNo
                    + " steps failed; first: " + firstFailure + " (full list in screenshots/report.txt)");
        }
    }

    // ======================= step bookkeeping + notes =======================

    private void step(String name, StepBody body) {
        stepNo++;
        String label = String.format(Locale.US, "S%02d %s", stepNo, name);
        curNotes.clear();
        boolean ok = true;
        try {
            body.run();
            report.add("PASS " + label);
            Log.i(TAG, "PASS " + label);
        } catch (Throwable t) {
            ok = false;
            failed++;
            String msg = t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
            msg = msg.replace('\n', ' ').replace('\r', ' ');
            if (msg.length() > 400) msg = msg.substring(0, 400) + "…";
            if (firstFailure.isEmpty()) firstFailure = label + " — " + msg;
            report.add("FAIL " + label + " — " + msg);
            Log.e(TAG, "FAIL " + label + " — " + msg, t);
            note("FAILURE: %s", msg);
            try {
                shot(ok ? "failed" : ("failed-" + label.replaceAll("[^A-Za-z0-9]+", "-")));
            } catch (Throwable ignored) {
                // the screenshot is best-effort
            }
            dismissDialogQuietly();
            SystemClock.sleep(300);
        }
        synchronized (obs) {
            obs.append('[').append(label).append("] ").append(ok ? "PASS" : "FAIL").append('\n');
            for (String line : curNotes) obs.append(line).append('\n');
            obs.append('\n');
        }
        writeReport();
        writeObs();
    }

    /** Adds a measurement line to the current step's notes (appears in observations.txt). */
    private void note(String fmt, Object... args) {
        String s = args.length == 0 ? fmt : String.format(Locale.US, fmt, args);
        curNotes.add("    - " + s.replace("\n", "\n      "));
    }

    /** Adds pre-formatted raw text (e.g. an audit) to the current step's notes. */
    private void raw(String text) {
        if (text == null) return;
        String t = text.replace("\r", "");
        if (t.endsWith("\n")) t = t.substring(0, t.length() - 1);
        curNotes.add(t);
    }

    private static String ready(long ms) {
        return ms < 0 ? "NOT SEEN" : ms + " ms";
    }

    private static String stableNote(long ms) {
        return ms < 0 ? "n/a" : ms + " ms";
    }

    private void writeReport() {
        File dir = screenshotDir();
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        StringBuilder sb = new StringBuilder();
        sb.append("ScreenshotTest report\n");
        sb.append("steps=").append(stepNo).append(" failed=").append(failed)
                .append(" updated_ms=").append(System.currentTimeMillis()).append("\n\n");
        synchronized (report) {
            for (String line : report) sb.append(line).append('\n');
        }
        try (FileWriter w = new FileWriter(new File(dir, "report.txt"))) {
            w.write(sb.toString());
        } catch (Exception e) {
            Log.w(TAG, "Could not write report.txt", e);
        }
    }

    private void writeObs() {
        File dir = screenshotDir();
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        String text;
        synchronized (obs) {
            text = obs.toString();
        }
        try (FileWriter w = new FileWriter(new File(dir, "observations.txt"))) {
            w.write(text);
        } catch (Exception e) {
            Log.w(TAG, "Could not write observations.txt", e);
        }
    }

    // ======================= screenshots + audits =======================

    private static File screenshotDir() {
        return new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getFilesDir(), "screenshots");
    }

    /** PNG bytes of the previous screenshot, used to detect a stale compositor frame. */
    private byte[] lastShotPng;

    /** Captures the whole screen (including system bars) as a PNG in the app's files/screenshots directory. */
    private int[] shot(String name) throws Exception {
        long t0 = nowMs();
        SystemClock.sleep(SETTLE_MS);
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        inst.waitForIdleSync();
        byte[] png = null;
        int bw = 0, bh = 0, stale = 0;
        for (int attempt = 0; attempt < 5; attempt++) {
            Bitmap bmp = inst.getUiAutomation().takeScreenshot();
            if (bmp == null) throw new AssertionError("takeScreenshot() returned null for " + name);
            bw = bmp.getWidth();
            bh = bmp.getHeight();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try {
                if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, bos)) {
                    throw new IllegalStateException("PNG encoding failed for " + name);
                }
            } finally {
                bmp.recycle();
            }
            png = bos.toByteArray();
            // Every shot is taken after a state change, so a frame identical to the previous
            // screenshot is almost always the compositor still showing the old state (seen on a
            // slow software-rendered emulator). Wait a little for the new frame and take it again.
            if (lastShotPng == null || !Arrays.equals(lastShotPng, png)) break;
            stale++;
            SystemClock.sleep(450);
            inst.waitForIdleSync();
        }
        lastShotPng = png;

        File dir = screenshotDir();
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Cannot create " + dir);
        File out = new File(dir, name + ".png");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(png);
        }
        if (out.length() == 0) throw new IllegalStateException("Empty screenshot: " + name);
        Log.i(TAG, "Saved " + out.getAbsolutePath() + " (" + out.length() + " bytes)");
        note("shot %s.png: %dx%d px, %d bytes; screenshot+PNG encode took %d ms after the %d ms settle pause%s",
                name, bw, bh, out.length(), nowMs() - t0 - SETTLE_MS - stale * 450L, SETTLE_MS,
                stale > 0 ? (" (frame was identical to the previous screenshot " + stale + " time(s); retried)") : "");
        return new int[]{bw, bh};
    }

    /** Screenshot + audit of the Activity's own view tree. */
    private void shotPage(String name) throws Exception {
        shot(name);
        raw(UiObserver.pageAudit(act));
    }

    /** Screenshot + audit of the dialog (active accessibility window). */
    private void shotDialog(String name) throws Exception {
        shot(name);
        raw(UiObserver.dialogAudit());
    }

    // ======================= waiting / checking =======================

    private static long nowMs() {
        return SystemClock.uptimeMillis();
    }

    /** Polls cond every 10 ms; returns ms until it first holds, or -1 on timeout. */
    private static long timeUntil(Cond cond, long timeoutMs) {
        long t0 = nowMs();
        do {
            if (cond.ok()) return nowMs() - t0;
            SystemClock.sleep(10);
        } while (nowMs() - t0 < timeoutMs);
        return -1;
    }

    private static boolean isShown(Matcher<View> m) {
        try {
            onView(m).check(matches(isDisplayed()));
            return true;
        } catch (AmbiguousViewMatcherException e) {
            return true; // more than one match: at least one of them is on screen
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isDialogShown(Matcher<View> m) {
        try {
            onView(m).inRoot(isDialog()).check(matches(isDisplayed()));
            return true;
        } catch (AmbiguousViewMatcherException e) {
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void requireShown(Matcher<View> m, String what) {
        if (!isShown(m)) throw new AssertionError("Not displayed: " + what);
    }

    /** True while one of the app's "Save"-style dialogs is on screen. */
    private static boolean dialogShowing() {
        return isDialogShown(allOf(withText("Save"), isDisplayed()));
    }

    /** Best-effort cleanup after a failed step: close any dialog (or popup) that was left open. */
    private static void dismissDialogQuietly() {
        // Espresso's dialog root is not always visible (a Spinner popup may still hold focus), so
        // also look at the active accessibility window and press Back until the dialog is gone.
        for (int i = 0; i < 4; i++) {
            boolean open = dialogShowing()
                    || UiObserver.activeWindowHasExact("Save")
                    || UiObserver.activeWindowHasExact("Cancel")
                    || UiObserver.activeWindowHasExact("Add expense")
                    || UiObserver.activeWindowHasExact("Add income");
            if (!open) break;
            try {
                pressBack();
                SystemClock.sleep(TAP_MS);
            } catch (Throwable ignored) {
                break;
            }
        }
        if (dialogShowing()) {
            try {
                onView(allOf(withText("Cancel"), isDisplayed())).inRoot(isDialog()).perform(click());
                SystemClock.sleep(TAP_MS);
            } catch (Throwable ignored) {
                // nothing else we can do here
            }
        }
    }

    private static void clickDialogItem(String text) {
        onView(allOf(withText(text), isDisplayed())).inRoot(isDialog()).perform(scrollTo(), click());
    }

    private static void clickDialogButton(String text) {
        onView(allOf(withText(text), isDisplayed())).inRoot(isDialog()).perform(click());
    }

    // ======================= real injected touches + measurements =======================

    /** Injects a real finger tap (DOWN, 45 ms, UP) at screen pixels. */
    private static void injectTap(float x, float y) {
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        UiAutomation ua = inst.getUiAutomation();
        long down = SystemClock.uptimeMillis();
        MotionEvent e = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
        ua.injectInputEvent(e, true);
        e.recycle();
        SystemClock.sleep(45);
        long t = SystemClock.uptimeMillis();
        MotionEvent u = MotionEvent.obtain(down, t, MotionEvent.ACTION_UP, x, y, 0);
        ua.injectInputEvent(u, true);
        u.recycle();
    }

    private void injectSwipePath(float x1, float y1, float x2, float y2, int durationMs, int steps, SwipeTrace trace) {
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        UiAutomation ua = inst.getUiAutomation();
        long down = SystemClock.uptimeMillis();
        MotionEvent e = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x1, y1, 0);
        ua.injectInputEvent(e, true);
        e.recycle();
        int stepDelay = Math.max(1, durationMs / steps);
        for (int i = 1; i <= steps; i++) {
            SystemClock.sleep(stepDelay);
            float f = i / (float) steps;
            long t = SystemClock.uptimeMillis();
            MotionEvent m = MotionEvent.obtain(down, t, MotionEvent.ACTION_MOVE, x1 + (x2 - x1) * f, y1 + (y2 - y1) * f, 0);
            ua.injectInputEvent(m, true);
            m.recycle();
            if (trace != null) trace.onStep(i);
        }
        SystemClock.sleep(stepDelay);
        long t = SystemClock.uptimeMillis();
        MotionEvent u = MotionEvent.obtain(down, t, MotionEvent.ACTION_UP, x2, y2, 0);
        ua.injectInputEvent(u, true);
        u.recycle();
    }

    private interface SwipeTrace {
        void onStep(int i);
    }

    private static final class SwipeData {
        int y0, yMax, yMin, yEnd, maxRangeBefore, maxRangeAfter;
        long settleMs;
        StringBuilder during = new StringBuilder();
    }

    /**
     * Performs a vertical swipe while sampling the page's ScrollView: scrollY before,
     * after every injected move, then after release until it stops changing (settle time).
     */
    private SwipeData measuredSwipe(String what, float x1f, float y1f, float x2f, float y2f, int durationMs) {
        float x1 = screenW * x1f, y1 = screenH * y1f, x2 = screenW * x2f, y2 = screenH * y2f;
        final SwipeData d = new SwipeData();
        int[] si = UiObserver.scrollInfo(act);
        if (si == null) {
            note("%s: NO visible ScrollView — swipe sent anyway, nothing measured", what);
            injectSwipePath(x1, y1, x2, y2, durationMs, 12, null);
            return null;
        }
        d.y0 = si[0];
        d.maxRangeBefore = si[1];
        d.yMax = si[0];
        d.yMin = si[0];
        final int steps = 12;
        injectSwipePath(x1, y1, x2, y2, durationMs, steps, i -> {
            int[] s = UiObserver.scrollInfo(act);
            if (s == null) return;
            int y = s[0];
            if (y > d.yMax) d.yMax = y;
            if (y < d.yMin) d.yMin = y;
            if (d.during.length() > 0) d.during.append(' ');
            d.during.append(y);
        });
        long releasedAt = nowMs();
        int yAtRelease = d.during.length() == 0 ? d.y0 : lastInt(d.during.toString());
        int prev = yAtRelease, stable = 0;
        long lastChange = releasedAt;
        StringBuilder after = new StringBuilder();
        long deadline = releasedAt + 2500;
        while (nowMs() < deadline) {
            SystemClock.sleep(16);
            int[] s = UiObserver.scrollInfo(act);
            if (s == null) break;
            int y = s[0];
            if (y != prev) {
                prev = y;
                lastChange = nowMs();
                stable = 0;
                if (after.length() < 160) after.append(after.length() == 0 ? "" : " ").append(y).append('@').append(lastChange - releasedAt).append("ms");
            } else if (++stable >= 5) {
                break; // ~80 ms without movement
            }
        }
        d.settleMs = lastChange - releasedAt;
        d.yEnd = prev;
        if (d.yEnd > d.yMax) d.yMax = d.yEnd;
        if (d.yEnd < d.yMin) d.yMin = d.yEnd;
        int[] sa = UiObserver.scrollInfo(act);
        if (sa != null) d.maxRangeAfter = sa[1];

        int moved = d.yEnd - d.y0;
        note("%s: from (%.0f,%.0f) to (%.0f,%.0f) px in %d ms", what, x1, y1, x2, y2, durationMs);
        note("  scrollY: before=%d, during drag=[%s] (px), at release=%d, after release=[%s], final=%d; animated by %d px (%.0f dp) %s",
                d.y0, d.during, yAtRelease, after.length() == 0 ? "none" : after, d.yEnd, d.yEnd - yAtRelease, (d.yEnd - yAtRelease) / density,
                d.yEnd - yAtRelease == 0 ? "(stopped at release — no fling/scroll animation)" : "");
        note("  moved %+d px (%+.0f dp); scrollable range 0..%d px (%.0f dp); settled %d ms after release %s",
                moved, moved / density, d.maxRangeBefore, d.maxRangeBefore / density, d.settleMs,
                d.maxRangeBefore == 0 ? "[page fits on screen — nothing to scroll]" : (d.yEnd == 0 ? "[at top]" : (d.yEnd >= d.maxRangeBefore - 1 ? "[at bottom]" : "")));
        return d;
    }

    private static int lastInt(String s) {
        int i = s.lastIndexOf(' ');
        try {
            return Integer.parseInt(i < 0 ? s : s.substring(i + 1));
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Injected tap on the view matched by m, then waits for a visible change.
     * Falls back to an Espresso click when the injected tap produces no change or no
     * coordinates were found. With traceHeader the header title's alpha/translation are
     * sampled while waiting (the app fades the title in over 190 ms on every page switch).
     */
    private long tapViewAndWait(String what, Matcher<View> m, Runnable espressoFallback, Cond after,
                                long timeoutMs, boolean required, boolean traceHeader) throws Exception {
        int[] c = UiObserver.centerOf(act, m);
        float[] h0 = traceHeader ? UiObserver.headerAnim(act) : null;
        if (c != null) {
            long t0 = nowMs();
            injectTap(c[0], c[1]);
            long[] r = waitWithHeaderTrace(after, timeoutMs, traceHeader ? h0 : null);
            if (r[0] >= 0) {
                note("%s: injected tap at (%d,%d) px -> visible change in %d ms%s", what, c[0], c[1], r[0],
                        traceHeader && r.length > 1 && r[1] >= 0 ? ("; header title fade completed in " + r[1] + " ms (" + headerTrace(traceHeader ? h0 : null, r) + ")") : "");
                return r[0];
            }
            curNotes.add("    - " + what + ": injected tap did not produce the expected change within " + timeoutMs + " ms");
        } else {
            curNotes.add("    - " + what + ": view not found for an injected tap");
        }
        if (espressoFallback != null) {
            espressoFallback.run();
            long r = timeUntil(after, 2000);
            if (r >= 0) {
                curNotes.add("    - " + what + ": Espresso click fallback reached the expected change (latency not measured; Espresso waits for idle)");
                return -1;
            }
        }
        if (required) throw new AssertionError(what + ": tap produced no visible change");
        note("%s: tap produced no observable change (optional check)", what);
        return -1;
    }

    /** Like tapViewAndWait, but taps the centre of the visible dialog control labelled text (accessibility). */
    private long dialogButtonTap(String what, String label, Runnable espressoFallback, Cond after,
                                 long timeoutMs, boolean required) throws Exception {
        int[] c = UiObserver.nodeCenter(label, 0, screenH);
        if (c != null) {
            long t0 = nowMs();
            injectTap(c[0], c[1]);
            long ms = timeUntil(after, timeoutMs);
            if (ms >= 0) {
                note("%s: injected tap on dialog control \"%s\" at (%d,%d) px -> ready in %d ms", what, label, c[0], c[1], ms);
                return ms;
            }
            curNotes.add("    - " + what + ": injected tap on dialog control \"" + label + "\" had no effect within " + timeoutMs + " ms");
        } else {
            curNotes.add("    - " + what + ": dialog control \"" + label + "\" not found via accessibility");
        }
        if (espressoFallback != null) {
            espressoFallback.run();
            long r = timeUntil(after, 2000);
            if (r >= 0) {
                curNotes.add("    - " + what + ": Espresso click fallback used (latency not measured)");
                return -1;
            }
        }
        if (required) throw new AssertionError(what + ": no effect");
        return -1;
    }

    /**
     * Picks item from the active Spinner dropdown with injected taps: taps the Spinner node, waits
     * for the popup list (recognised by popupMarker, a row that only exists in the list), then taps
     * the row whose text is exactly item. Returns false if any step could not be found.
     */
    private boolean selectSpinnerItem(String popupMarker, String item) {
        int[] sc = UiObserver.nodeCenterByClass("android.widget.Spinner", 0, screenH);
        if (sc == null) {
            curNotes.add("    - spinner: no Spinner node found in the active window");
            return false;
        }
        injectTap(sc[0], sc[1]);
        long popup = timeUntil(() -> UiObserver.activeWindowHasExact(popupMarker), 2000);
        if (popup < 0) {
            curNotes.add("    - spinner: tapped at (" + sc[0] + "," + sc[1] + ") px but the popup row \"" + popupMarker + "\" did not appear");
            return false;
        }
        int[] ic = UiObserver.nodeCenter(item, 0, screenH);
        if (ic == null) {
            curNotes.add("    - spinner: popup is open but row \"" + item + "\" was not found");
            try {
                pressBack();
                SystemClock.sleep(150);
            } catch (Throwable ignored) {
                // closing the popup is best-effort
            }
            return false;
        }
        injectTap(ic[0], ic[1]);
        long closed = timeUntil(() -> !UiObserver.activeWindowHasExact(popupMarker), 2000);
        curNotes.add("    - spinner: tapped at (" + sc[0] + "," + sc[1] + ") px -> popup list visible after " + popup
                + " ms; tapped row \"" + item + "\" at (" + ic[0] + "," + ic[1] + ") px; popup closed after "
                + (closed < 0 ? "NOT SEEN (timeout)" : closed + " ms"));
        SystemClock.sleep(120);
        return true;
    }

    /** Taps a dialog pill by its text via accessibility and waits until the expected panel appears. */
    private void dialogPill(String what, String label, Runnable espressoFallback, Cond after) throws Exception {
        int[] c = UiObserver.nodeCenter(label, 0, screenH);
        if (c != null) {
            injectTap(c[0], c[1]);
            long ms = timeUntil(after, 1200);
            if (ms >= 0) {
                note("%s: injected tap on \"%s\" at (%d,%d) px -> panel visible in %d ms", what, label, c[0], c[1], ms);
                return;
            }
            curNotes.add("    - " + what + ": injected tap on \"" + label + "\" did not show the expected panel (trying Espresso click)");
            espressoFallback.run();
            long r = timeUntil(after, 1000);
            curNotes.add("    - " + what + ": Espresso click fallback " + (r >= 0 ? "worked" : "did not show the expected panel either — the pill may not change any visible text"));
            return;
        }
        curNotes.add("    - " + what + ": \"" + label + "\" not found via accessibility (trying Espresso click)");
        espressoFallback.run();
        long r = timeUntil(after, 1000);
        curNotes.add("    - " + what + ": Espresso click fallback " + (r >= 0 ? "worked" : "did not show the expected panel either"));
    }

    /**
     * Taps a view (or lets the Espresso fallback do it) and measures dialog opening:
     * time until the titled dialog window is the active window, plus window-size samples
     * while its open animation runs.
     */
    private long openDialogAndMeasure(String what, Matcher<View> m, Runnable espressoFallback, final String title, long timeoutMs) throws Exception {
        int[] c = UiObserver.centerOf(act, m);
        long t0 = nowMs();
        if (c != null) injectTap(c[0], c[1]);
        else curNotes.add("    - " + what + ": view not found for an injected tap");
        long shown = -1, stable = -1;
        int lastW = -1, lastH = -1, stableCount = 0, samples = 0;
        StringBuilder trace = new StringBuilder();
        long deadline = t0 + (c != null ? timeoutMs : 0);
        while (nowMs() < deadline) {
            boolean has = UiObserver.activeWindowHasExact(title);
            if (has) {
                if (shown < 0) shown = nowMs() - t0;
                int[] b = UiObserver.activeWindowBounds();
                if (b != null) {
                    samples++;
                    if (b[0] == lastW && b[1] == lastH) stableCount++;
                    else {
                        stableCount = 0;
                        lastW = b[0];
                        lastH = b[1];
                    }
                    if (samples <= 14) trace.append(trace.length() == 0 ? "" : ", ").append(b[0]).append('x').append(b[1]).append('@').append(nowMs() - t0).append("ms");
                    if (shown >= 0 && stableCount >= 3) {
                        stable = nowMs() - t0;
                        break;
                    }
                }
            } else {
                SystemClock.sleep(6);
            }
        }
        if (shown < 0) {
            if (espressoFallback != null) {
                espressoFallback.run();
                long r = timeUntil(() -> UiObserver.activeWindowHasExact(title), 3000);
                curNotes.add("    - " + what + ": injected tap did not open the dialog; Espresso fallback " + (r >= 0 ? "opened it (latency not measured)" : "did not open it either"));
                if (r >= 0) return -1;
            }
            throw new AssertionError(what + ": dialog \"" + title + "\" did not open");
        }
        note("%s: injected tap at (%d,%d) px -> dialog window \"%s\" visible in %d ms", what, c[0], c[1], title, shown);
        note("  dialog window while opening (w x h @ ms after tap): [%s]; size stable %s (%d samples)", trace, stable >= 0 ? ("after " + stable + " ms") : "not observed", samples);
        return shown;
    }

    /** Samples the header title's alpha / translation while a page change animates in. */
    private long[] waitWithHeaderTrace(Cond after, long timeoutMs, float[] h0) {
        long t0 = nowMs();
        long seen = -1, fade = -1;
        StringBuilder fadeTrace = new StringBuilder();
        int stable = 0;
        while (nowMs() - t0 < timeoutMs) {
            if (seen < 0 && after.ok()) seen = nowMs() - t0;
            if (h0 != null) {
                float[] h = UiObserver.headerAnim(act);
                if (h != null) {
                    if (fadeTrace.length() < 120) fadeTrace.append(fadeTrace.length() == 0 ? "" : ",").append(String.format(Locale.US, "%.2f", h[0]));
                    if (h[0] >= 0.995f && Math.abs(h[1]) < 0.5f) {
                        if (++stable >= 2 && fade < 0) fade = nowMs() - t0;
                    } else {
                        stable = 0;
                    }
                    if (seen >= 0 && fade >= 0) break;
                }
            } else if (seen >= 0) {
                break;
            }
            SystemClock.sleep(8);
        }
        lastFadeTrace = fadeTrace.toString();
        return new long[]{seen, fade};
    }

    private String lastFadeTrace = "";

    private String headerTrace(float[] h0, long[] r) {
        String s = "alpha samples " + lastFadeTrace;
        if (h0 != null) s += String.format(Locale.US, ", started at %.2f", h0[0]);
        return s;
    }

    /**
     * Horizontal fling across the header (the gesture MainActivity handles in
     * dispatchTouchEvent to switch tabs). Samples the header title alpha during the drag
     * and after release, measures the time until the new page's header text is visible,
     * and reports how long the app's title fade takes. Returns -1 if the page did not change.
     */
    private long measuredHeaderSwipe(String what, boolean left, String expectHeader) {
        int[] hc = UiObserver.headerCenter(act);
        if (hc == null) {
            note("%s: header title not found", what);
            return -1;
        }
        float w = screenW, y = hc[1];
        float x1 = left ? w * 0.88f : w * 0.12f, x2 = left ? w * 0.12f : w * 0.88f;
        final StringBuilder during = new StringBuilder();
        injectSwipePath(x1, y, x2, y, 180, 9, i -> {
            float[] h = UiObserver.headerAnim(act);
            if (h != null && during.length() < 90) during.append(during.length() == 0 ? "" : ",").append(String.format(Locale.US, "%.2f", h[0]));
        });
        long t0 = nowMs();
        long seen = -1, fade = -1;
        int stable = 0;
        StringBuilder afterAlpha = new StringBuilder();
        StringBuilder fadeTrace = new StringBuilder();
        long deadline = t0 + 1500;
        while (nowMs() < deadline) {
            if (seen < 0 && UiObserver.pageHasText(act, expectHeader, false)) seen = nowMs() - t0;
            float[] h = UiObserver.headerAnim(act);
            if (h != null) {
                if (afterAlpha.length() < 80) afterAlpha.append(afterAlpha.length() == 0 ? "" : ",").append(String.format(Locale.US, "%.2f", h[0]));
                if (fadeTrace.length() < 120) fadeTrace.append(fadeTrace.length() == 0 ? "" : ",").append(String.format(Locale.US, "%.2f", h[0]));
                if (h[0] >= 0.995f && Math.abs(h[1]) < 0.5f) {
                    if (++stable >= 2 && fade < 0) fade = nowMs() - t0;
                } else {
                    stable = 0;
                }
                if (seen >= 0 && fade >= 0) break;
            }
            SystemClock.sleep(8);
        }
        note("%s: from (%.0f,%.0f) to (%.0f,%.0f) px in 180 ms", what, x1, y, x2, y);
        note("  header title alpha while dragging: [%s]; after release: [%s]", during, afterAlpha);
        note("  page header \"%s\" visible in %s; header fade to alpha 1.0 (190 ms design) finished in %s [%s]",
                expectHeader, ready(seen), fade >= 0 ? (fade + " ms") : "NOT SEEN", fadeTrace);
        return seen;
    }

    // ======================= view matchers =======================

    /** Matches the bottom navigation label (a TextView near the bottom of the screen), as in SoftRelief2UiTest. */
    private static Matcher<View> navTab(final String label) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("bottom nav tab \"" + label + "\"");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!(v instanceof TextView)) return false;
                if (!label.contentEquals(((TextView) v).getText())) return false;
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                int screenH = v.getRootView().getHeight();
                if (screenH <= 0) return false;
                return loc[1] > screenH * 0.75;
            }
        };
    }

    /** Matches the clickable Home action tile whose direct child is a TextView with this label (Income, Expenses, ...). */
    private static Matcher<View> clickableTile(final String label) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("clickable action tile \"" + label + "\"");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!(v instanceof ViewGroup) || !v.isClickable()) return false;
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c instanceof TextView && label.contentEquals(((TextView) c).getText())) return true;
                }
                return false;
            }
        };
    }

    /** Matches the Budgets/Savings segmented pill at the top of the page (not the bottom-nav "Budgets" label). */
    private static Matcher<View> subTabPill(final String label) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("Budgets/Savings pill \"" + label + "\"");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!(v instanceof TextView) || !label.contentEquals(((TextView) v).getText())) return false;
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                int screenH = v.getResources().getDisplayMetrics().heightPixels;
                return screenH <= 0 || loc[1] < screenH * 0.30;
            }
        };
    }

    /**
     * Matches the goal wallet card's title (a TextView inside the card tagged "goal_<id>" by
     * goalWalletCard) so it is not confused with the small tile label that shows the same name.
     */
    private static Matcher<View> goalCardName(final String name) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("goal card title \"" + name + "\"");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!(v instanceof TextView) || !name.contentEquals(((TextView) v).getText())) return false;
                ViewParent p = v.getParent();
                while (p != null) {
                    if (p instanceof View) {
                        Object tag = ((View) p).getTag();
                        if (tag instanceof String && ((String) tag).startsWith("goal_")) return true;
                    }
                    p = (p instanceof View) ? ((View) p).getParent() : null;
                }
                return false;
            }
        };
    }

    /** Matches one of the four Insights graph tabs: a TextView inside a HorizontalScrollView (the dock). */
    private static Matcher<View> dockTab(final String label) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("Insights graph tab \"" + label + "\"");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!(v instanceof TextView) || !label.contentEquals(((TextView) v).getText())) return false;
                ViewParent p = v.getParent();
                while (p != null) {
                    if (p instanceof HorizontalScrollView) return true;
                    if (p instanceof View) p = ((View) p).getParent();
                    else return false;
                }
                return false;
            }
        };
    }

    /**
     * The "+" add button on Budgets/Savings: the Soft Ledger theme shows an icon button with
     * a content description ("Add budget" / "Add goal"); other themes show a text button.
     */
    private static Matcher<View> addButtonMatcher(String description, final String fallbackText) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description d) {
                d.appendText("add button (contentDescription \"" + description + "\" or text \"" + fallbackText + "\")");
            }

            @Override
            protected boolean matchesSafely(View v) {
                if (!v.isShown() || !v.isClickable()) return false;
                CharSequence cd = v.getContentDescription();
                if (cd != null && description.contentEquals(cd)) return true;
                if (v instanceof TextView && fallbackText.contentEquals(((TextView) v).getText())) return true;
                return false;
            }
        };
    }

    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        File[] kids = f.listFiles();
        if (kids != null) for (File kid : kids) deleteRecursively(kid);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
