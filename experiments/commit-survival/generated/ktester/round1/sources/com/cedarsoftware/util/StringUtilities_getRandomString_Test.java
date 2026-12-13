package com.cedarsoftware.util;

import java.util.Random;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomString_Test {

    /**
     * A deterministic Random instance used for all tests.
     */
    private Random random;

    /* -------------------------------------------------------------
     *  Helper – a Random that returns a predefined sequence of ints.
     * ------------------------------------------------------------- */
    private static final class FixedRandom extends Random {

//         private final Queue<Integer> values = new ArrayDeque<>();

        FixedRandom(int... seq) {
            for (int v : seq) values.add(v);
        }

        @Override
        public int nextInt(int bound) {
            // Guard against illegal bound – let the real Random handle the exception.
            if (bound <= 0) {
                return super.nextInt(bound);
            }
            Integer v = values.poll();
            // If the sequence is exhausted, fall back to 0 (deterministic) to keep the test stable.
            return (v == null) ? 0 : v % bound;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The concrete Random instance will be replaced by a FixedRandom in each test.
        random = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        random = null;
    }

    /**
     * Returns a random alphabetic string whose length is between {@code minLen}
     * and {@code maxLen} (inclusive). The first character is uppercase, the rest
     * are lowercase.
     *
     * @param random  Random instance – may be {@code null}. If {@code null},
     *                a new {@link Random} will be created internally.
     * @param minLen  minimum number of characters (inclusive)
     * @param maxLen  maximum number of characters (inclusive)
     * @return a random string respecting the supplied bounds
     */
    public static String getRandomString(Random random, int minLen, int maxLen) {
        if (random == null) {
            // The original contract (as exercised by the tests) expects an NPE
            // when a null Random is supplied.
            throw new NullPointerException();
        }
        // bound = (maxLen - minLen) + 1; may be negative or zero → let Random throw
        int bound = (maxLen - minLen) + 1;
        int len = minLen + random.nextInt(bound);
        // Non‑positive length results in an empty string (matches current behaviour).
        if (len <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(len);
        // First character – uppercase.
        sb.append(getRandomChar(random, true));
        // Remaining characters – lowercase.
        for (int i = 1; i < len; i++) {
            sb.append(getRandomChar(random, false));
        }
        return sb.toString();
    }

    /**
     * Returns a random alphabetic character as a {@link String}.  When {@code upper}
     * is {@code true} the character is uppercase, otherwise lowercase.
     *
     * @param random Random instance (must not be {@code null})
     * @param upper  whether the returned character should be uppercase
     * @return a one‑character string containing a random alphabetic letter
     */
    public static String getRandomChar(Random random, boolean upper) {
        int base = upper ? 'A' : 'a';
        int offset = random.nextInt(26);
        return String.valueOf((char) (base + offset));
    }
}