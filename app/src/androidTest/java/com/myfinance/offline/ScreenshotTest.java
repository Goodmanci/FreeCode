package com.myfinance.offline;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Instrumented (emulator/device) test that walks the main tabs and saves a PNG
 * of each screen into the app's private storage: files/screenshots/*.png.
 *
 * It is NOT part of the sharedTest source set. scripts/capture-screenshots.sh
 * runs it on the CI emulator and pulls the PNGs out with `adb exec-out run-as`.
 *
 * Run manually on a booted emulator:
 *   ./gradlew installDebug installDebugAndroidTest
 *   adb shell am instrument -w -e class com.myfinance.offline.ScreenshotTest \
 *       com.myfinance.offline.test/androidx.test.runner.AndroidJUnitRunner
 */
@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

    private static final String TAG = "Screenshots";
    private static final long SETTLE_MS = 1200; // let the app's own fade/slide/count-up animations finish

    @Before
    public void prepare() {
        // Same switch the shared Espresso test uses: suppress the first-run "Backup & Restore" prompt.
        Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ctx.getSharedPreferences("auto", Context.MODE_PRIVATE)
                .edit().putBoolean("startup_bak_dont_show", true).commit();
        deleteRecursively(screenshotDir());
    }

    @Test
    public void captureMainScreens() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withText("TOTAL BALANCE")).check(matches(isDisplayed()));
            shot("01-home");

            onView(navTab("Budgets")).perform(click());
            onView(withText("Savings")).check(matches(isDisplayed()));
            shot("02-budgets");

            onView(navTab("Insights")).perform(click());
            onView(withText("Cash Flow")).check(matches(isDisplayed()));
            shot("03-insights");

            onView(navTab("Profile")).perform(click());
            onView(withText("PROFILE DETAILS")).check(matches(isDisplayed()));
            shot("04-profile");

            onView(navTab("Home")).perform(click());
            onView(withText("TOTAL BALANCE")).check(matches(isDisplayed()));
        }
    }

    private static File screenshotDir() {
        return new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getFilesDir(), "screenshots");
    }

    /** Captures the whole screen (including system bars) as a PNG in the app's files/screenshots directory. */
    private static void shot(String name) throws Exception {
        SystemClock.sleep(SETTLE_MS);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        Bitmap bmp = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        if (bmp == null) throw new AssertionError("takeScreenshot() returned null for " + name);

        File dir = screenshotDir();
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Cannot create " + dir);
        File out = new File(dir, name + ".png");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                throw new IllegalStateException("PNG encoding failed for " + name);
            }
        } finally {
            bmp.recycle();
        }
        if (out.length() == 0) throw new IllegalStateException("Empty screenshot: " + name);
        Log.i(TAG, "Saved " + out.getAbsolutePath() + " (" + out.length() + " bytes)");
    }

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

    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        File[] kids = f.listFiles();
        if (kids != null) for (File kid : kids) deleteRecursively(kid);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
