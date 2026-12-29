package com.xlox.ui;

import android.view.View;

import androidx.viewpager.widget.ViewPager;

import com.xlox.R;

/**
 * Two-page Dashboard / Settings navigation. Figma V3 uses the dashboard gear to
 * open Settings and the back arrow to return; the old bottom capsule is gone.
 * The pager still allows a horizontal swipe between the two pages.
 */
public final class HomeSettingsNavigation extends ViewPager.SimpleOnPageChangeListener {

    public interface Listener {
        void onPageSelected(boolean settings);
        void onMotionChanged(boolean moving);
    }

    private final HomeSettingsPager pager;
    private final View homePage;
    private final View settingsPage;
    private final Listener listener;
    private int scrollState = ViewPager.SCROLL_STATE_IDLE;

    public HomeSettingsNavigation(View root, Listener listener) {
        this.listener = listener;
        pager = root.findViewById(R.id.homeSettingsPager);
        homePage = root.findViewById(R.id.homePage);
        settingsPage = root.findViewById(R.id.settingsPage);
        pager.addOnPageChangeListener(this);
        updateSelection();
    }

    public void select(int page, boolean animate) {
        if (page != HomeSettingsPager.HOME && page != HomeSettingsPager.SETTINGS) {
            throw new IllegalArgumentException("Unknown navigation page");
        }
        pager.setCurrentItem(page, animate && !Ui.reducedMotion(pager.getContext()));
        updateSelection();
    }

    public int currentPage() {
        return pager.getCurrentItem();
    }

    public boolean homeIsSettled() {
        return currentPage() == HomeSettingsPager.HOME && scrollState == ViewPager.SCROLL_STATE_IDLE;
    }

    @Override
    public void onPageSelected(int position) {
        updateSelection();
        listener.onPageSelected(position == HomeSettingsPager.SETTINGS);
    }

    @Override
    public void onPageScrollStateChanged(int state) {
        scrollState = state;
        listener.onMotionChanged(state != ViewPager.SCROLL_STATE_IDLE);
    }

    private void updateSelection() {
        boolean onSettings = currentPage() == HomeSettingsPager.SETTINGS;
        // Retained offscreen views must not expose hidden launch / account actions
        // to TalkBack or keyboard traversal. Visibility and alpha remain untouched.
        homePage.setImportantForAccessibility(onSettings
                ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        settingsPage.setImportantForAccessibility(onSettings
                ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    public void dispose() {
        pager.removeOnPageChangeListener(this);
    }
}
