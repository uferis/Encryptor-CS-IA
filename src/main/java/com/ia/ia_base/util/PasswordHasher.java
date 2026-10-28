package com.ia.ia_base.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification.
 * Uses BCrypt algorithm for secure password storage.
 */
public class PasswordHasher {
    
    /**
     * Hashes a password using BCrypt.
     * 
     * @param password Plain text password
     * @return Hashed password
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        // BCrypt automatically generates a salt and includes it in the hash
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
    
    /**
     * Verifies if a password matches a hash.
     * 
     * @param password Plain text password to verify
     * @param hash Stored password hash
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (Exception e) {
            return false;
        }
    }
}

