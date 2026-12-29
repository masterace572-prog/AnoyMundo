package com.xlox;

import android.app.Application;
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
}
