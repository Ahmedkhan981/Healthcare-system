package com.healthcare.security;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {
    /**
     * Hashes a raw password using BCrypt.
     */
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    /**
     * Verifies a raw password against its stored BCrypt hash.
     */
    public static boolean verify(String password, String hashed) {
        if (password == null || hashed == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hashed);
        } catch (Exception e) {
            return false;
        }
    }
}
