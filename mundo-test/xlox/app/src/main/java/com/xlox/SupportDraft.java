package com.xlox;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

/** One user-reviewed message. The app never presses Send. */
final class SupportDraft {
    static final int MAX_LENGTH = 4000;
    private static final String FENCE = "```";

    private SupportDraft() {}

    private static String block(String text) {
        // Break embedded fences without changing ordinary backticks or line breaks.
        String safe = text.replace(FENCE, "`\u200B`\u200B`\u200B");
        return FENCE + "\n" + safe + "\n" + FENCE;
    }

    static String format(String description, String snapshot) {
        String issue = description.trim();
        if (issue.isEmpty()) issue = "Support request";
        return "Issue\n" + block(issue) + "\n\nDetails\n" + block(snapshot);
    }

    static Uri link(String username, String text) {
        return new Uri.Builder().scheme("tg").authority("resolve")
                .appendQueryParameter("domain", username)
                .appendQueryParameter("text", text).build();
    }

    private static final String[] CLIENTS = {
            "org.telegram.messenger", "org.telegram.messenger.web",
            "org.telegram.plus", "org.thunderdog.challegram"
    };

    interface Launcher {
        void start(Intent intent);
    }

    static Uri webLink(String username, String text) {
        return new Uri.Builder().scheme("https").authority("t.me")
                .appendPath(username).appendQueryParameter("text", text).build();
    }

    private static boolean attempt(Launcher launcher, Uri target, String pkg) {
        Intent intent = new Intent(Intent.ACTION_VIEW, target);
        if (pkg != null) intent.setPackage(pkg);
        try {
            launcher.start(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException denied) {
            // Exceptions can contain the entire draft URI. Never log them.
            return false;
        }
    }

    static boolean openClient(String username, String text, String pkg, Launcher launcher) {
        if (pkg == null || pkg.isEmpty()) return false;
        return attempt(launcher, link(username, text), pkg)
                || attempt(launcher, webLink(username, text), pkg);
    }

    static boolean openKnown(String username, String text, Launcher launcher) {
        for (String pkg : CLIENTS) {
            if (openClient(username, text, pkg, launcher)) return true;
        }
        return false;
    }

    // Only after the user accepts the disclosure about the URL and history.
    static boolean openWeb(String username, String text, Launcher launcher) {
        Uri url = webLink(username, text);
        return attempt(launcher, url, "com.android.chrome") || attempt(launcher, url, null);
    }
}
