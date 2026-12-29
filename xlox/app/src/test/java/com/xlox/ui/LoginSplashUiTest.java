package com.xlox.ui;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;

import com.xlox.R;
import com.xlox.ui.Ui;
import com.xlox.SplashActivity;

import java.lang.reflect.Method;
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

/** Real loader layouts and presentation only. No live panel, JNI login or game launch. */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = {21, 28}, qualifiers = "w360dp-h800dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class LoginSplashUiTest {

    public static class HostActivity extends AppCompatActivity {
        LicenceKeyVisibility visibility;

        @Override
        protected void onCreate(Bundle state) {
            setTheme(R.style.AppTheme);
            super.onCreate(state);
            setContentView(R.layout.activity_login);
            visibility = new LicenceKeyVisibility(findViewById(R.id.userkey), findViewById(R.id.toggleKey));
        }
    }

    private ActivityController<HostActivity> controller;
    private HostActivity activity;
    private ViewGroup root;

    @Before
    public void create() {
        controller = Robolectric.buildActivity(HostActivity.class).setup().visible();
        activity = controller.get();
        root = activity.findViewById(R.id.loginRoot);
        Settings.Global.putFloat(activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        layout(root, 360, 800);
    }

    @After
    public void destroy() {
        controller.pause().stop().destroy();
    }

    private void layout(View view, int width, int height) {
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, width, height);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private Rect bounds(ViewGroup parent, View view) {
        Rect rect = new Rect();
        view.getDrawingRect(rect);
        parent.offsetDescendantRectToMyCoords(view, rect);
        return rect;
    }

    @Test
    public void loginSharesHomeTypographyAndPasteIsAnIconWithAFullTouchTarget() {
        TextView title = activity.findViewById(R.id.loginTitle);
        assertEquals(32f, title.getTextSize(), .1f);
        assertTrue(activity.findViewById(R.id.pasteKey) instanceof ImageButton);
        ImageButton paste = activity.findViewById(R.id.pasteKey);
        ImageButton eye = activity.findViewById(R.id.toggleKey);
        assertNotNull(paste.getDrawable());
        assertEquals(activity.getString(R.string.paste_key_description), paste.getContentDescription());
        for (View target : new View[] {paste, eye}) {
            assertTrue(target.getWidth() >= Ui.dp(activity, 48));
            assertTrue(target.getHeight() >= Ui.dp(activity, 48));
        }
        EditText key = activity.findViewById(R.id.userkey);
        assertTrue(key.getWidth() > Ui.dp(activity, 150));
        // Figma order: key, eye inside the field, then the paste square.
        assertTrue(bounds(root, key).right <= bounds(root, eye).left);
        assertTrue(bounds(root, eye).right <= bounds(root, paste).left);
    }

    @Test
    public void visibilityChangesPresentationWithoutResettingTextSelectionTypefaceOrIme() {
        EditText key = activity.findViewById(R.id.userkey);
        ImageButton eye = activity.findViewById(R.id.toggleKey);
        String value = "EXAMPLE-7D-ABC_123";
        key.setText(value);
        key.setSelection(3, 9);
        int inputType = key.getInputType();
        Typeface face = key.getTypeface();
        assertTrue(key.getTransformationMethod() instanceof PasswordTransformationMethod);
        assertEquals(activity.getString(R.string.show_key_description), eye.getContentDescription());
        eye.performClick();
        assertTrue(key.getTransformationMethod() instanceof HideReturnsTransformationMethod);
        assertEquals(value, key.getText().toString());
        assertEquals(3, key.getSelectionStart());
        assertEquals(9, key.getSelectionEnd());
        assertEquals(inputType, key.getInputType());
        assertSame(face, key.getTypeface());
        assertTrue(eye.isSelected());
        assertEquals(activity.getString(R.string.hide_key_description), eye.getContentDescription());
        assertEquals(activity.getString(R.string.key_state_visible), ViewCompat.getStateDescription(eye));
        eye.performClick();
        assertTrue(key.getTransformationMethod() instanceof PasswordTransformationMethod);
        assertFalse(eye.isSelected());
        assertEquals(activity.getString(R.string.show_key_description), eye.getContentDescription());
        assertEquals(activity.getString(R.string.key_state_hidden), ViewCompat.getStateDescription(eye));
        assertEquals(3, key.getSelectionStart());
        assertEquals(9, key.getSelectionEnd());
        assertEquals(inputType, key.getInputType());
        assertSame(face, key.getTypeface());
    }

    @Test
    public void maskingAgainKeepsTheKeyAndCursorRatherThanClearingTheForm() {
        EditText key = activity.findViewById(R.id.userkey);
        key.setText("EXAMPLE-30D-SAVED");
        key.setSelection(key.length());
        activity.findViewById(R.id.toggleKey).performClick();
        activity.visibility.hide();
        activity.visibility.hide();
        assertTrue(key.getTransformationMethod() instanceof PasswordTransformationMethod);
        assertEquals("EXAMPLE-30D-SAVED", key.getText().toString());
        assertEquals(key.length(), key.getSelectionEnd());
        assertFalse(activity.findViewById(R.id.toggleKey).isSelected());
    }

    @Test
    public void longKeysAtTwoTimesSystemFontSizeKeepAllControlsInsideTheField() {
        Configuration large = new Configuration(activity.getResources().getConfiguration());
        large.fontScale = 2f;
        Context themed = new ContextThemeWrapper(activity.createConfigurationContext(large), R.style.AppTheme);
        ViewGroup largeRoot = (ViewGroup) LayoutInflater.from(themed).inflate(R.layout.activity_login, null);
        EditText key = largeRoot.findViewById(R.id.userkey);
        Ui.capFontScale(key, 1.5f);
        key.setText("LONG-KEY-0123456789-ABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789-ABCDEFGH");
        new LicenceKeyVisibility(key, largeRoot.findViewById(R.id.toggleKey));
        layout(largeRoot, 320, 640);
        Rect field = bounds(largeRoot, largeRoot.findViewById(R.id.keyField));
        for (int id : new int[] {R.id.userkey, R.id.toggleKey}) {
            Rect child = bounds(largeRoot, largeRoot.findViewById(id));
            assertTrue(field.contains(child));
            assertTrue(child.height() >= Ui.dp(themed, 48));
        }
        // Paste is its own square button beside the field (Figma sign-in).
        Rect paste = bounds(largeRoot, largeRoot.findViewById(R.id.pasteKey));
        assertTrue(paste.width() >= Ui.dp(themed, 48));
        assertTrue(paste.height() >= Ui.dp(themed, 48));
        assertEquals(1, key.getMaxLines());
        assertTrue(key.getWidth() > Ui.dp(themed, 120));
        assertTrue(key.getTextSize() <= Ui.dp(themed, 15 * 1.5f) + 1);
        assertTrue(bounds(largeRoot, largeRoot.findViewById(R.id.login)).right <= 320);
        assertTrue(bounds(largeRoot, largeRoot.findViewById(R.id.getKey)).right <= 320);
    }

    @Test
    public void showingAFieldErrorDoesNotMoveTheInputOrCoverItsIconControls() {
        EditText key = activity.findViewById(R.id.userkey);
        Rect before = bounds(root, key);
        TextView error = activity.findViewById(R.id.keyError);
        error.setText(R.string.error_key_unknown);
        error.setVisibility(View.VISIBLE);
        activity.findViewById(R.id.keyField).setActivated(true);
        layout(root, 360, 800);
        assertEquals(before, bounds(root, key));
        assertTrue(bounds(root, error).top >= bounds(root, activity.findViewById(R.id.keyField)).bottom);
        assertTrue(bounds(root, activity.findViewById(R.id.login)).top >= bounds(root, error).bottom);
    }

    @Test
    public void approvedStatusSurfacesPassNoDotAndRefreshesStayCheap() {
        // The approved design states safety in words only: no coloured dot on
        // any status surface. These call sites pass 0 and must get no dot.
        TextView status = new TextView(activity);
        StatusText.set(status, "Safe", 0, R.color.text_primary);
        CharSequence text = status.getText();
        assertNull(status.getCompoundDrawablesRelative()[0]);
        for (int i = 0; i < 20; i++) {
            StatusText.set(status, "Safe", 0, R.color.text_primary);
            assertSame(text, status.getText());
            assertNull(status.getCompoundDrawablesRelative()[0]);
        }
        StatusText.set(status, "Unsafe", 0, R.color.text_primary);
        assertNotSame(text, status.getText());
        assertNull(status.getCompoundDrawablesRelative()[0]);
        StatusText.set(status, "—", 0, R.color.text_tertiary);
        assertNull(status.getCompoundDrawablesRelative()[0]);
    }

    @Test
    public void statusTextStillHonoursAnExplicitDotWhenOneIsAskedFor() {
        // StatusText keeps the capability for surfaces that still want it; the
        // approved home simply does not ask for one.
        TextView status = new TextView(activity);
        StatusText.set(status, "Expires soon", R.color.warning, R.color.text_secondary);
        Drawable dot = status.getCompoundDrawablesRelative()[0];
        assertNotNull(dot);
        for (int i = 0; i < 20; i++) {
            StatusText.set(status, "Expires soon", R.color.warning, R.color.text_secondary);
            assertSame(dot, status.getCompoundDrawablesRelative()[0]);
        }
        StatusText.set(status, "—", 0, R.color.text_tertiary);
        assertNull(status.getCompoundDrawablesRelative()[0]);
    }

    private ActivityController<SplashActivity> splash(boolean freeze, float time) {
        Intent intent = new Intent(activity, SplashActivity.class)
                .putExtra(SplashActivity.EXTRA_HOLD, true)
                .putExtra(SplashActivity.EXTRA_QA_APP_UPDATE, "checking");
        if (freeze) intent.putExtra(SplashActivity.EXTRA_FRAME, time);
        ActivityController<SplashActivity> result = Robolectric.buildActivity(SplashActivity.class, intent)
                .setup().visible();
        layout(result.get().findViewById(R.id.splashRoot), 360, 800);
        return result;
    }

    @Test
    public void splashShowsCenteredBrandGroupAndVersion() {
        ViewGroup splash = (ViewGroup) LayoutInflater.from(activity).inflate(R.layout.activity_splash, null);
        layout(splash, 360, 800);
        Rect lockup = bounds(splash, splash.findViewById(R.id.splashLockup));
        assertTrue(lockup.left > 0 && lockup.right < 360);
        // The approved artwork is split into the white mark and the gold swoosh
        // so the splash can trace the swoosh over the mark, which is why the
        // mark is a FrameLayout and not an ImageView any more. Both halves must
        // be present, stacked in the same 112dp box, and the swoosh must start
        // hidden so it traces in rather than appearing all at once.
        View mark = splash.findViewById(R.id.splashMark);
        assertNotNull(mark);
        assertFalse(mark instanceof ImageView);
        ImageView markArt = splash.findViewById(R.id.splashMarkA);
        ImageView swoosh = splash.findViewById(R.id.splashSwoosh);
        assertNotNull(markArt);
        assertNotNull(swoosh);
        assertNotNull(markArt.getDrawable());
        assertNotNull(swoosh.getDrawable());
        assertEquals(bounds(splash, markArt).width(), bounds(splash, mark).width());
        assertEquals(bounds(splash, swoosh).height(), bounds(splash, mark).height());
        assertEquals(activity.getString(R.string.app_name),
                splash.<TextView>findViewById(R.id.splashAnoy).getText().toString());
        assertEquals(activity.getString(R.string.splash_hax),
                splash.<TextView>findViewById(R.id.splashHax).getText().toString());
        assertEquals(ContextCompat.getColor(splash.getContext(), R.color.accent),
                splash.<TextView>findViewById(R.id.splashHax).getCurrentTextColor());
        TextView leftWord = splash.findViewById(R.id.splashAnoy);
        TextView rightWord = splash.findViewById(R.id.splashHax);
        assertSame(leftWord.getParent(), rightWord.getParent());
        assertEquals(leftWord.getTextSize(), rightWord.getTextSize(), 0.1f);
        assertEquals(leftWord.getTop() + leftWord.getBaseline(),
                rightWord.getTop() + rightWord.getBaseline());
        assertNotNull(splash.findViewById(R.id.splashVersion));
    }

    @Test
    public void splashLockupFitsANarrowPhone() {
        ViewGroup splash = (ViewGroup) LayoutInflater.from(activity).inflate(R.layout.activity_splash, null);
        layout(splash, 320, 640);
        Rect lockup = bounds(splash, splash.findViewById(R.id.splashLockup));
        assertTrue(lockup.left >= 0 && lockup.right <= 320);
    }

    @Test
    public void reducedMotionSplashDoesNotMoveTheGroup() {
        Settings.Global.putFloat(activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        ActivityController<SplashActivity> splashController = splash(false, 0f);
        try {
            SplashActivity splash = splashController.get();
            float x = splash.findViewById(R.id.splashName).getTranslationX();
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(2000));
            assertEquals(x, splash.findViewById(R.id.splashName).getTranslationX(), 0f);
            assertFalse(splash.isFinishing());
        } finally {
            splashController.pause().stop().destroy();
        }
    }

    @Test
    public void loginFieldIsFlexibleWithEyeInsideAndPasteOutside() {
        ViewGroup l = (ViewGroup) LayoutInflater.from(activity).inflate(R.layout.activity_login, null);
        layout(l, 390, 844);
        Rect field = bounds(l, l.findViewById(R.id.keyField));
        Rect eye = bounds(l, l.findViewById(R.id.toggleKey));
        Rect paste = bounds(l, l.findViewById(R.id.pasteKey));
        assertTrue(field.contains(eye));
        assertFalse(field.contains(paste));
        // The paste button keeps the approved horizontal gutter, which the
        // layout takes from gutter_wide (22dp) rather than a literal here.
        int gutter = l.getResources().getDimensionPixelSize(R.dimen.gutter_wide);
        assertTrue(paste.right <= 390 - gutter);
        assertTrue(paste.width() >= Ui.dp(l.getContext(), 48));
    }
}
