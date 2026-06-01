package com.enterprise.todoapp.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt password hashing and verification helper (using jBCrypt).
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        return rawPassword != null && encodedPassword != null && BCrypt.checkpw(rawPassword, encodedPassword);
    }
}
