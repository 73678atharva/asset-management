package com.assetmanagement.user.util;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;

public final class UserIdentifiers {

    private static final SecureRandom RANDOM = new SecureRandom();

    private UserIdentifiers() {
    }

    /** Emails are case-insensitive in practice. Storing one form prevents duplicate accounts. */
    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** Example result: EMP-3FA91C02. Uniqueness is checked by the caller and enforced by the database. */
    public static String newEmployeeCode(String prefix) {
        byte[] bytes = new byte[4];
        RANDOM.nextBytes(bytes);
        return prefix + "-" + HexFormat.of().withUpperCase().formatHex(bytes);
    }
}