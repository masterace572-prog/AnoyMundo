package com.xlox;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import java.util.ArrayList;
import android.net.Uri;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 28)
public class SupportDraftTest {
    private static final String MARK = "```";

    @Test public void privateDraftRoundTripsWithoutChoosingOrSending() {
        String issue = "Stuck at 50% & retry + #1?\nਮਦਦ &domain=elsewhere";
        String facts = "Android: 17\nDevice: Test & sample";
        String body = SupportDraft.format(issue, facts);
        assertEquals("Issue\n" + MARK + "\n" + issue + "\n" + MARK
                + "\n\nDetails\n" + MARK + "\n" + facts + "\n" + MARK, body);
        Uri link = SupportDraft.link("example_support", body);
        assertEquals("tg", link.getScheme());
        assertEquals("resolve", link.getAuthority());
        assertEquals(2, link.getQueryParameterNames().size());
        assertEquals("example_support", link.getQueryParameter("domain"));
        assertEquals(1, link.getQueryParameters("domain").size());
        assertEquals(body, link.getQueryParameter("text"));
        assertNull(link.getFragment());
    }

    @Test public void emptyIssueStillIncludesTheSnapshot() {
        String message = SupportDraft.format("  \n", "Library: 1.8");
        assertTrue(message.contains("Support request"));
        assertTrue(message.endsWith("Library: 1.8\n" + MARK));
        assertEquals(5, message.split(MARK, -1).length);
    }

    @Test public void pastedFencesCannotCloseEitherBlockEarly() {
        String message = SupportDraft.format(MARK + "example" + MARK, "A " + MARK + " B");
        assertEquals(5, message.split(MARK, -1).length);
        assertTrue(message.contains("example"));
    }

    @Test public void plusOnlyKeepsRecipientAndBothBlocks() {
        String body = SupportDraft.format("50% + & #1?\nਮਦਦ", "Library: 1.8");
        ArrayList<Intent> accepted = new ArrayList<>();
        assertTrue(SupportDraft.openKnown("example_support", body, intent -> {
            assertNotNull(intent.getPackage());
            if (!"org.telegram.plus".equals(intent.getPackage())) throw new ActivityNotFoundException();
            accepted.add(intent);
        }));
        assertEquals(1, accepted.size());
        Intent opened = accepted.get(0);
        assertEquals(Intent.ACTION_VIEW, opened.getAction());
        assertEquals("example_support", opened.getData().getQueryParameter("domain"));
        assertEquals(body, opened.getData().getQueryParameter("text"));
    }

    @Test public void alternativeClientCanRequireHttps() {
        String body = SupportDraft.format("line 1\nline 2", "a & b");
        assertTrue(SupportDraft.openClient("example_support", body, "example.client", intent -> {
            assertEquals("example.client", intent.getPackage());
            if ("tg".equals(intent.getData().getScheme())) throw new SecurityException();
            assertEquals("https", intent.getData().getScheme());
            assertEquals("t.me", intent.getData().getHost());
            assertEquals("/example_support", intent.getData().getPath());
            assertEquals(body, intent.getData().getQueryParameter("text"));
        }));
    }

    @Test public void noNativeHandlerNeverOpensBrowserAutomatically() {
        assertFalse(SupportDraft.openKnown("example_support", "test", intent -> {
            assertNotNull(intent.getPackage());
            assertFalse("com.android.chrome".equals(intent.getPackage()));
            throw new ActivityNotFoundException();
        }));
        assertFalse(SupportDraft.openWeb("example_support", "test", intent -> {
            throw new SecurityException();
        }));
    }

    @Test public void confirmedWebFallbackTriesChromeThenSystemWithSameDraft() {
        String body = SupportDraft.format("", "A&B\nਪੰਜਾਬੀ % + # ? &text=extra");
        ArrayList<Intent> attempts = new ArrayList<>();
        assertTrue(SupportDraft.openWeb("example_support", body, intent -> {
            attempts.add(intent);
            if (intent.getPackage() != null) throw new ActivityNotFoundException();
        }));
        assertEquals(2, attempts.size());
        assertEquals("com.android.chrome", attempts.get(0).getPackage());
        assertNull(attempts.get(1).getPackage());
        for (Intent intent : attempts) {
            Uri data = intent.getData();
            assertEquals("https", data.getScheme());
            assertEquals("t.me", data.getHost());
            assertEquals("/example_support", data.getPath());
            assertEquals(1, data.getQueryParameters("text").size());
            assertEquals(body, data.getQueryParameter("text"));
            assertNull(data.getFragment());
        }
    }
}
