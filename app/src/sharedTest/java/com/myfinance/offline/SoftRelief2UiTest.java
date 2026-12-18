package com.myfinance.offline;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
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

/**
 * Small Espresso smoke test for the app screens.
 *
 * Run on a phone or emulator (instrumented):
 *   adb shell am instrument -w com.myfinance.offline.test/androidx.test.runner.AndroidJUnitRunner
 * Run on the JVM with Robolectric (no device):
 *   gradle testDebugUnitTest
 */
@RunWith(AndroidJUnit4.class)
public class SoftRelief2UiTest {

    @Before
    public void closeStartupDialog() {
        // The app may show the "Backup & Restore" prompt on launch. Turn it off for the test.
        Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ctx.getSharedPreferences("auto", Context.MODE_PRIVATE)
                .edit().putBoolean("startup_bak_dont_show", true).commit();
    }

    /** Matches the bottom navigation label (a TextView near the bottom of the screen). */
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

    @Test
    public void homeShowsTitleAndBottomNav() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withText("MY FINANCE")).check(matches(isDisplayed()));
            onView(withText("TOTAL BALANCE")).check(matches(isDisplayed()));
            onView(navTab("Home")).check(matches(isDisplayed()));
            onView(navTab("Budgets")).check(matches(isDisplayed()));
            onView(navTab("Insights")).check(matches(isDisplayed()));
            onView(navTab("Profile")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void bottomNavOpensBudgetsInsightsProfile() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(navTab("Budgets")).perform(click());
            onView(withText("Savings")).check(matches(isDisplayed()));

            onView(navTab("Insights")).perform(click());
            onView(withText("Cash Flow")).check(matches(isDisplayed()));
            onView(withText("Expenses")).check(matches(isDisplayed()));
            onView(withText("Net Trend")).check(matches(isDisplayed()));
            onView(withText("Mode Of Payment")).check(matches(isDisplayed()));

            onView(navTab("Profile")).perform(click());
            onView(withText("PROFILE DETAILS")).check(matches(isDisplayed()));

            onView(navTab("Home")).perform(click());
            onView(withText("TOTAL BALANCE")).check(matches(isDisplayed()));
        }
    }
}
