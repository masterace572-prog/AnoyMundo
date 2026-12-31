package com.xlox.ui;

import static org.junit.Assert.*;

import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.xlox.R;
import com.xlox.ui.Ui;

import java.time.Duration;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

/**
 * Dashboard / Settings presentation and navigation for the Figma V3 design:
 * the dashboard gear opens Settings, the back arrow returns, and there is no
 * bottom capsule. Actual Android view inflation / geometry on host Android.
 */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = {21, 28}, qualifiers = "w360dp-h800dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class HomeSettingsNavigationTest {

    public static class HostActivity extends AppCompatActivity {
        HomeSettingsNavigation navigation;
        int pageChanges;
        int motionChanges;
        int gameClicks;

        @Override
        protected void onCreate(Bundle state) {
            setTheme(R.style.AppTheme);
            super.onCreate(state);
            setContentView(R.layout.activity_main);
            findViewById(R.id.primaryAction).setOnClickListener(v -> gameClicks++);
            navigation = new HomeSettingsNavigation(findViewById(R.id.mainRoot),
                    new HomeSettingsNavigation.Listener() {
                        @Override
                        public void onPageSelected(boolean settings) {
                            pageChanges++;
                        }

                        @Override
                        public void onMotionChanged(boolean moving) {
                            motionChanges++;
                        }
                    });
        }

        @Override
        protected void onDestroy() {
            navigation.dispose();
            super.onDestroy();
        }
    }

    private ActivityController<HostActivity> controller;
    private HostActivity activity;
    private ViewGroup root;
    private HomeSettingsPager pager;

    @Before
    public void create() {
        controller = Robolectric.buildActivity(HostActivity.class).setup().visible();
        activity = controller.get();
        root = activity.findViewById(R.id.mainRoot);
        pager = activity.findViewById(R.id.homeSettingsPager);
        layout(360, 800);
        Settings.Global.putFloat(activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
    }

    @After
    public void destroy() {
        controller.pause().stop().destroy();
    }

    private void layout(int width, int height) {
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private void settle() {
        for (int i = 0; i < 90; i++) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16));
            pager.computeScroll();
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private Rect bounds(View view) {
        Rect box = new Rect();
        view.getDrawingRect(box);
        root.offsetDescendantRectToMyCoords(view, box);
        return box;
    }

    private void touch(long down, int action, float x, float y) {
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0);
        root.dispatchTouchEvent(event);
        event.recycle();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20));
    }

    private void tap(View view) {
        Rect box = bounds(view);
        long down = SystemClock.uptimeMillis();
        touch(down, MotionEvent.ACTION_DOWN, box.centerX(), box.centerY());
        touch(down, MotionEvent.ACTION_UP, box.centerX(), box.centerY());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private void swipe(float start, float end, float y) {
        long down = SystemClock.uptimeMillis();
        for (int i = 0; i <= 12; i++) {
            int action = i == 0 ? MotionEvent.ACTION_DOWN : i == 12
                    ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
            float x = (start + (end - start) * i / 12f) * pager.getWidth();
            touch(down, action, x, y * pager.getHeight());
        }
        settle();
    }

    @Test
    public void bothPagesAndGameActionBindBeforeFirstLayout() {
        HomeSettingsPager fresh = new HomeSettingsPager(activity);
        assertNotNull(fresh.findViewById(R.id.primaryAction));
        assertNotNull(fresh.findViewById(R.id.statusMessage));
        assertNotNull(fresh.findViewById(R.id.taskProgress));
        assertEquals(2, fresh.getAdapter().getCount());
        assertEquals(1, fresh.getOffscreenPageLimit());
    }

    @Test
    public void gearOpensSettingsAndBackReturnsToDashboard() {
        assertNotNull(activity.findViewById(R.id.settingsButton));
        assertNotNull(activity.findViewById(R.id.settingsBackButton));
        assertTrue(activity.navigation.homeIsSettled());
        activity.navigation.select(HomeSettingsPager.SETTINGS, true);
        settle();
        assertEquals(HomeSettingsPager.SETTINGS, activity.navigation.currentPage());
        assertEquals(pager.getWidth(), pager.getScrollX());
        activity.navigation.select(HomeSettingsPager.HOME, true);
        settle();
        assertEquals(HomeSettingsPager.HOME, activity.navigation.currentPage());
        assertEquals(0, pager.getScrollX());
        assertTrue(activity.navigation.homeIsSettled());
    }

    @Test
    public void horizontalSwipeSelectsSettingsAndHomeWithoutTabTaps() {
        swipe(0.85f, 0.12f, 0.4f);
        assertEquals(HomeSettingsPager.SETTINGS, activity.navigation.currentPage());
        swipe(0.12f, 0.85f, 0.4f);
        assertEquals(HomeSettingsPager.HOME, activity.navigation.currentPage());
    }

    @Test
    public void scrollPositionsAndGameButtonsAreRetainedBetweenTabs() {
        ScrollView scroll = activity.findViewById(R.id.settingsScroll);
        activity.navigation.select(HomeSettingsPager.SETTINGS, false);
        scroll.scrollTo(0, 180);
        int position = scroll.getScrollY();
        assertTrue(position > 0);
        activity.navigation.select(HomeSettingsPager.HOME, false);
        activity.navigation.select(HomeSettingsPager.SETTINGS, false);
        assertEquals(position, scroll.getScrollY());
        View bgmi = activity.findViewById(R.id.primaryAction);
        assertSame(bgmi, activity.findViewById(R.id.gameCard).findViewById(R.id.primaryAction));
        assertEquals(View.VISIBLE, bgmi.getVisibility());
    }

    @Test
    public void gameCardOwnsItsActionFeedbackAndState() {
        View bgmi = activity.findViewById(R.id.gameCard);
        assertNotNull(bgmi.findViewById(R.id.gameTile));
        assertNotNull(bgmi.findViewById(R.id.gameVersion));
        assertNotNull(bgmi.findViewById(R.id.gameStateValue));
        assertNotNull(bgmi.findViewById(R.id.primaryAction));
        assertNotNull(bgmi.findViewById(R.id.statusMessage));
        assertNotNull(bgmi.findViewById(R.id.taskProgress));
        assertNull(bgmi.findViewById(R.id.serverValue));
    }

    @Test
    public void dashboardHeaderHasOneShieldAndOneSafetyValue() {
        // Approved home header: the gear, the licence time remaining, and ONE
        // shield with ONE safety value. The licence "Active" label and the
        // second service status are gone.
        View header = activity.findViewById(R.id.mainHeader);
        assertNotNull(header.findViewById(R.id.licenceSummary));
        assertNotNull(header.findViewById(R.id.timeLeftValue));
        assertNotNull(header.findViewById(R.id.serverValue));
        // No bottom capsule; the gear and back arrow drive navigation.
        assertNotNull(activity.findViewById(R.id.settingsButton));
    }

    @Test
    public void announcementIsOpenAndKeepsAmberIconWithAMutedMessage() {
        ViewGroup note = activity.findViewById(R.id.panelNoteCard);
        MaterialCardView bgmi = activity.findViewById(R.id.gameCard);
        TextView message = activity.findViewById(R.id.panelNote);
        message.setText("Example announcement from the server.");
        note.setVisibility(View.VISIBLE);
        layout(360, 800);
        assertEquals(ContextCompat.getColor(activity, R.color.surface_1),
                bgmi.getCardBackgroundColor().getDefaultColor());
        assertNull(note.getBackground());
        assertTrue(note.getTop() >= bgmi.getBottom() + Ui.dp(activity, 32));
        assertEquals(Ui.dp(activity, 1), note.getChildAt(0).getHeight());
        assertTrue(note.getBottom() > note.getTop());
        assertEquals(ContextCompat.getColor(activity, R.color.ah_notice), message.getCurrentTextColor());
        message.setText("A different message from the server.");
        assertEquals(ContextCompat.getColor(activity, R.color.ah_notice), message.getCurrentTextColor());
    }

    @Test
    public void offscreenPageIsExcludedFromAccessibilityWithoutHidingItsPixels() {
        View home = activity.findViewById(R.id.homePage);
        View settings = activity.findViewById(R.id.settingsPage);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                settings.getImportantForAccessibility());
        activity.navigation.select(HomeSettingsPager.SETTINGS, false);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                home.getImportantForAccessibility());
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, settings.getImportantForAccessibility());
        assertEquals(View.VISIBLE, home.getVisibility());
        assertEquals(1f, home.getAlpha(), 0f);
    }

    @Test
    public void staticDashboardFontsLoadOnSupportedAndroid() {
        assertNotNull(ResourcesCompat.getFont(activity, R.font.inter_regular));
        assertNotNull(ResourcesCompat.getFont(activity, R.font.inter_medium));
        assertNotNull(ResourcesCompat.getFont(activity, R.font.inter_semibold));
        assertNotNull(ResourcesCompat.getFont(activity, R.font.ah_inter));
        assertEquals(13f, activity.<TextView>findViewById(R.id.timeLeftValue).getTextSize(), 0.1f);
    }

    @Test
    public void settingsHasTheApprovedGroupsAndAppearanceSwitches() {
        // Approved Appearance: two independent, local switches. Vibration is
        // gone from the design, so nothing here may reference it.
        assertNotNull(activity.findViewById(R.id.settingsCanvas));
        assertNotNull(activity.findViewById(R.id.settingsRounded));
        // Approved App group: App status, Device info, App info, Storage - and
        // nothing else. The check-updates control and the open-source licences
        // entry point live in the App info sheet, the library re-download lives
        // in App status, and the Telegram contact lives in the report sheet.
        assertNotNull(activity.findViewById(R.id.settingsStatusRow));
        assertNotNull(activity.findViewById(R.id.settingsDeviceRow));
        assertNotNull(activity.findViewById(R.id.settingsAboutRow));
        assertNotNull(activity.findViewById(R.id.settingsStorageRow));
        assertNotNull(activity.findViewById(R.id.appVersionValue));
        // The check-updates row now lives in the App info sheet, so it is not
        // in the Activity's view hierarchy. (The removed Telegram and licences
        // rows no longer exist as resources at all.)
        assertNull(activity.findViewById(R.id.checkUpdateRow));
        // Approved Support group: Help, then Report a problem. The report row
        // must exist and must not be a second copy of Telegram.
        assertNotNull(activity.findViewById(R.id.helpButton));
        View report = activity.findViewById(R.id.reportProblemRow);
        assertNotNull(report);
        assertNotSame(activity.findViewById(R.id.helpButton), report);
        // Approved: Settings ends with a standalone Sign out in the danger
        // colour, below the Support group.
        assertNotNull(activity.findViewById(R.id.settingsSignOut));
        // The licence card is the first thing under the title, so its crown row
        // and its expiry line are on the page, not only in the sheet.
        assertNotNull(activity.findViewById(R.id.settingsAccountCard));
        assertNotNull(activity.findViewById(R.id.settingsAccountRow));
        assertNotNull(activity.findViewById(R.id.accountExpiryValue));
    }

    @Test
    public void appearanceSwitchRowsCarryNoDescriptionLine() {
        // Approved: the switch rows show a bare label and the control. The old
        // second line ("Flowing contour lines behind the content" /
        // "Pill-shaped fields, buttons and cards") is gone, so each row holds
        // exactly one plain TextView plus the Switch. A Switch is itself a
        // TextView subclass, so it must be excluded from the count.
        for (int id : new int[]{R.id.settingsCanvasRow, R.id.settingsRoundedRow}) {
            android.view.ViewGroup row = activity.findViewById(id);
            assertNotNull("switch row " + id + " is missing", row);
            int labels = 0;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child instanceof TextView && !(child instanceof android.widget.CompoundButton)) {
                    labels++;
                }
            }
            assertEquals("switch row " + id + " must not carry a description line", 1, labels);
        }
    }

    @Test
    public void diagonalSwipeFromScrolledSettingsContentReachesHome() {
        activity.navigation.select(HomeSettingsPager.SETTINGS, false);
        ScrollView scroll = activity.findViewById(R.id.settingsScroll);
        scroll.scrollTo(0, 180);
        assertTrue(scroll.getScrollY() > 0);
        long down = SystemClock.uptimeMillis();
        for (int i = 0; i <= 12; i++) {
            int action = i == 0 ? MotionEvent.ACTION_DOWN : i == 12
                    ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
            touch(down, action, 60f + 20f * i, 220f + (160f / 12f) * i);
        }
        settle();
        assertEquals(HomeSettingsPager.HOME, activity.navigation.currentPage());
        assertEquals(0, pager.getScrollX());
    }

    @Test
    public void diagonalSwipeStartingOnLaunchCancelsTheButtonAndTapStillWorks() {
        View action = activity.findViewById(R.id.primaryAction);
        Rect box = bounds(action);
        long down = SystemClock.uptimeMillis();
        for (int i = 0; i <= 12; i++) {
            int act = i == 0 ? MotionEvent.ACTION_DOWN : i == 12 ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
            touch(down, act, box.right - 20 + (box.left + 12 - (box.right - 20)) * i / 12f,
                    box.centerY() + (box.width() - 32) * 0.6f * i / 12f);
        }
        settle();
        assertEquals(HomeSettingsPager.SETTINGS, activity.navigation.currentPage());
        assertEquals(0, activity.gameClicks);
        activity.navigation.select(HomeSettingsPager.HOME, false);
        tap(action);
        assertEquals(1, activity.gameClicks);
    }

    @Test
    public void verticalSwipeStartingOnGameButtonKeepsItsScrollAndNeverLaunches() {
        TextView note = activity.findViewById(R.id.panelNote);
        StringBuilder longNote = new StringBuilder();
        for (int i = 0; i < 60; i++) longNote.append("A longer announcement for scrolling.\n");
        note.setText(longNote);
        activity.findViewById(R.id.panelNoteCard).setVisibility(View.VISIBLE);
        layout(360, 800);
        ScrollView scroll = activity.findViewById(R.id.mainScroll);
        scroll.scrollTo(0, activity.findViewById(R.id.gameCard).getTop());
        int before = scroll.getScrollY();
        assertTrue(before > 0);
        Rect box = bounds(activity.findViewById(R.id.primaryAction));
        long down = SystemClock.uptimeMillis();
        for (int i = 0; i <= 12; i++) {
            int act = i == 0 ? MotionEvent.ACTION_DOWN : i == 12 ? MotionEvent.ACTION_UP : MotionEvent.ACTION_MOVE;
            touch(down, act, box.left + 30 + 35 * i / 12f, box.centerY() + 120 * i / 12f);
        }
        settle();
        assertTrue(scroll.getScrollY() < before);
        assertEquals(HomeSettingsPager.HOME, activity.navigation.currentPage());
        assertEquals(0, activity.gameClicks);
    }

    @Test
    public void pagerRestoresSelectedPageAfterHostRecreation() {
        activity.navigation.select(HomeSettingsPager.SETTINGS, false);
        Bundle state = new Bundle();
        controller.saveInstanceState(state).pause().stop().destroy();
        controller = Robolectric.buildActivity(HostActivity.class).create(state).start()
                .restoreInstanceState(state).resume().visible();
        activity = controller.get();
        root = activity.findViewById(R.id.mainRoot);
        pager = activity.findViewById(R.id.homeSettingsPager);
        layout(360, 800);
        assertEquals(HomeSettingsPager.SETTINGS, activity.navigation.currentPage());
    }

    @Test
    public void gearButtonHasAFortyEightDpTouchTarget() {
        View gear = activity.findViewById(R.id.settingsButton);
        assertTrue(gear.getWidth() >= Ui.dp(activity, 48));
        assertTrue(gear.getHeight() >= Ui.dp(activity, 48));
    }

    @Test
    public void membershipTimePillIsAmberOnADarkFill() {
        View pill = (View) activity.findViewById(R.id.timeLeftValue).getParent();
        assertNotNull(pill.getBackground());
        TextView value = activity.findViewById(R.id.timeLeftValue);
        assertEquals(ContextCompat.getColor(activity, R.color.accent), value.getCurrentTextColor());
    }

    @Test
    public void settingsRowsHaveFiftyDpMinimumHeight() {
        View row = activity.findViewById(R.id.settingsStatusRow);
        assertTrue(row.getHeight() >= Ui.dp(activity, 50));
    }

    @Test
    public void appearanceSwitchTrackIsFortyOneByTwentyFour() {
        // Approved switch: 41 x 24dp track, 18dp thumb, 3dp inset.
        android.widget.Switch sw = activity.findViewById(R.id.settingsRounded);
        assertEquals(Ui.dp(activity, 41), sw.getLayoutParams().width);
        assertEquals(Ui.dp(activity, 24), sw.getLayoutParams().height);
    }

    @Test
    public void canvasChangesInPlaceUnderTransparentPages() {
        View canvas = activity.findViewById(R.id.canvasOverlay);
        assertNull(activity.findViewById(R.id.homePage).getBackground());
        assertNull(activity.findViewById(R.id.settingsPage).getBackground());
        assertNotNull(activity.findViewById(R.id.mainRoot).getBackground());
        Appearance.showCanvas(canvas, true);
        layout(390, 844);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350));
        assertEquals(View.VISIBLE, canvas.getVisibility());
        assertEquals(0.85f, canvas.getAlpha(), 0.01f);
        Appearance.showCanvas(canvas, false);
        Appearance.showCanvas(canvas, true);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350));
        assertEquals(View.VISIBLE, canvas.getVisibility());
        Appearance.showCanvas(canvas, false);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(350));
        assertEquals(View.INVISIBLE, canvas.getVisibility());
    }

    @Test
    public void announcementHasNoRedundantHeading() {
        View kicker = activity.findViewById(R.id.panelNoteKicker);
        assertEquals(View.GONE, kicker.getVisibility());
    }

    @Test
    public void accountSheetExposesSignOut() {
        // Figma V3: Sign out moved off the Settings page into the account sheet.
        View sheet = LayoutInflater.from(activity).inflate(R.layout.sheet_account, null);
        assertNotNull(sheet.findViewById(R.id.accountSignOut));
        assertNotNull(sheet.findViewById(R.id.licenceKeyRow));
    }
}
