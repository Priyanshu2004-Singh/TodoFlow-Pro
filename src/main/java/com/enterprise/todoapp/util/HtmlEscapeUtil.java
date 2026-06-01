package com.enterprise.todoapp.util;

/**
 * Small HTML escaping helper for safe server-side messages and exports.
 */
public final class HtmlEscapeUtil {

    private HtmlEscapeUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
