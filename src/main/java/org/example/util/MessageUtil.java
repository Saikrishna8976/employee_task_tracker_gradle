package org.example.util;

import java.util.ResourceBundle;

/**
 * Utility class for retrieving messages from the resource bundle.
 */
public final class MessageUtil {

    private static final ResourceBundle MESSAGES =
            ResourceBundle.getBundle("messages");

    private MessageUtil() {
        // Prevent instantiation of utility class
    }

    /**
     * Retrieves the message associated with the given key.
     *
     * @param key the message key
     * @return the corresponding message
     * @throws java.util.MissingResourceException if the key is not found
     */
    public static String get(String key) {
        return MESSAGES.getString(key);
    }
}