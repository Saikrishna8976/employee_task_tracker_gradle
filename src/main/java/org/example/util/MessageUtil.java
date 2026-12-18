package org.example.util;

import java.util.ResourceBundle;

public final class MessageUtil {

    private static final ResourceBundle MESSAGES =
            ResourceBundle.getBundle("messages");

    private MessageUtil() {
        // Prevent instantiation of utility class
    }

    public static String get(String key) {
        return MESSAGES.getString(key);
    }
}