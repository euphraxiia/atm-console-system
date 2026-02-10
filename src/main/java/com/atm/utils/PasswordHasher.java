package com.atm.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

// Simple Base64 hashing for demo
public final class PasswordHasher {

    private PasswordHasher() {
    }

    public static String hash(String plainText) {
        if (plainText == null) {
            return "";
        }
        return Base64.getEncoder().encodeToString(plainText.getBytes(StandardCharsets.UTF_8));
    }
}

