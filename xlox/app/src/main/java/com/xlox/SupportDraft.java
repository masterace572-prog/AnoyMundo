package com.xlox;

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
}
