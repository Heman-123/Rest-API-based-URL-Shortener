package com.jpml.urlshortener.link;

import java.security.SecureRandom;

public final class Base62 {
    private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final SecureRandom RNG = new SecureRandom();

    private Base62() {}

    public static String randomCode(int length) {
        if (length < 4 || length > 32) {
            throw new IllegalArgumentException("length must be between 4 and 32");
        }
        char[] out = new char[length];
        for (int i = 0; i < length; i++) {
            out[i] = ALPHABET[RNG.nextInt(ALPHABET.length)];
        }
        return new String(out);
    }
}


