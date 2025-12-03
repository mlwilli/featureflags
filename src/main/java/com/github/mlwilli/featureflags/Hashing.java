package com.github.mlwilli.featureflags;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Hashing utilities used for percentage rollouts.
 */
final class Hashing {

    private Hashing() {
    }

    /**
     * Deterministic bucket between 0 (inclusive) and 100 (exclusive).
     */
    static double bucketPercentage(String flagKey, String stableId) {
        String input = flagKey + ":" + stableId;
        byte[] digest = sha256(input);
        // Take first 4 bytes as unsigned int
        long value = ((long) (digest[0] & 0xFF) << 24)
                | ((long) (digest[1] & 0xFF) << 16)
                | ((long) (digest[2] & 0xFF) << 8)
                | ((long) (digest[3] & 0xFF));
        long unsigned = value & 0xFFFFFFFFL;
        double ratio = (double) unsigned / (double) 0xFFFFFFFFL;
        return ratio * 100.0;
    }

    private static byte[] sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is always present in a standard JDK
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
