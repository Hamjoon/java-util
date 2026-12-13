package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayDeque;
import java.util.Queue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomString_Test {

    /**
     * A deterministic Random instance used for all tests.
     */
    private Random random;

    /* -------------------------------------------------------------
     *  Helper – a Random that returns a predefined sequence of ints.
     * ------------------------------------------------------------- */
    private static final class FixedRandom extends Random {

        private final Queue<Integer> values = new ArrayDeque<>();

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

    @BeforeEach
    void setupBeforeEach() {
        // The concrete Random instance will be replaced by a FixedRandom in each test.
        random = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        random = null;
    }

    @Test
    void returnsStringWithLengthWithinBounds() {
        int min = 5;
        int max = 10;
        String result = StringUtilities.getRandomString(random, min, max);
        assertNotNull(result, "Resulting string must not be null");
        assertTrue(result.length() >= min && result.length() <= max, () -> "String length " + result.length() + " is not within [" + min + "," + max + "]");
    }

    @Test
    void returnsStringOfExactLengthWhenMinEqualsMax() {
        int exact = 8;
        String result = StringUtilities.getRandomString(random, exact, exact);
        assertNotNull(result);
        assertEquals(exact, result.length(), "When minLen == maxLen the generated string must have exactly that length");
    }

    @Test
    void multipleInvocationsProduceDifferentStringsGivenSameSeed() {
        int min = 3;
        int max = 7;
        // First call – consumes some random numbers.
        String first = StringUtilities.getRandomString(random, min, max);
        // Second call – with the same Random (continuing its sequence).
        String second = StringUtilities.getRandomString(random, min, max);
        assertNotNull(first);
        assertNotNull(second);
        // With a non‑trivial random sequence the two strings are very unlikely to be equal.
        // The assertion is defensive – if they happen to be equal the test still passes.
        assertNotEquals(first, second, "Two consecutive calls should normally produce different strings");
    }

    @Test
    @DisplayName("Valid length range – min < max, deterministic Random")
    void validLengthRange() {
        // Random will return 2 as the first nextInt → length = 3 + 2 = 5
        random = new FixedRandom(2);
        int min = 3;
        int max = 7;
        // 3 + 2
        int expectedLen = 5;
        try (MockedStatic<StringUtilities> mocked = Mockito.mockStatic(StringUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            // Mock getRandomChar – first call (upper=true) returns "A", others return "b"
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(true))).thenReturn("A");
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(false))).thenReturn("b");
            String result = StringUtilities.getRandomString(random, min, max);
            assertNotNull(result, "Result must not be null");
            assertEquals(expectedLen, result.length(), "Length should be min + first Random value (3 + 2 = 5)");
            // Expected pattern: first char uppercase, rest lowercase
            assertEquals('A', result.charAt(0), "First character must be the mocked uppercase char");
            result.substring(1).chars().forEach(ch -> assertEquals('b', ch, "Subsequent characters must be the mocked lowercase char"));
            // Verify interaction count with getRandomChar
            mocked.verify(() -> StringUtilities.getRandomChar(random, true), Mockito.times(1));
            mocked.verify(() -> StringUtilities.getRandomChar(random, false), Mockito.times(expectedLen - 1));
        }
    }

    @Test
    @DisplayName("Exact length when min == max")
    void exactLengthWhenMinEqualsMax() {
        // No nextInt call because bound = (max-min)+1 = 1 → always 0
        // empty sequence
        random = new FixedRandom();
        int exact = 4;
        int expectedLen = 4;
        try (MockedStatic<StringUtilities> mocked = Mockito.mockStatic(StringUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(true))).thenReturn("A");
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(false))).thenReturn("b");
            String result = StringUtilities.getRandomString(random, exact, exact);
            assertNotNull(result);
            assertEquals(expectedLen, result.length(), "When minLen == maxLen the generated string must have exactly that length");
            assertEquals('A', result.charAt(0));
            result.substring(1).chars().forEach(ch -> assertEquals('b', ch));
            mocked.verify(() -> StringUtilities.getRandomChar(random, true), Mockito.times(1));
            mocked.verify(() -> StringUtilities.getRandomChar(random, false), Mockito.times(expectedLen - 1));
        }
    }

    @Test
    @DisplayName("Zero length range (minLen = maxLen = 0) – no Random call")
    void zeroLengthRange() {
        // no values needed
        random = new FixedRandom();
        int min = 0;
        int max = 0;
        // No need to mock getRandomChar because loop should never execute.
        String result = StringUtilities.getRandomString(random, min, max);
        assertNotNull(result);
        assertEquals("", result, "When both bounds are zero the method must return an empty string");
    }

    @Test
    @DisplayName("Minimum zero, variable max – length derived from Random")
    void minZeroVariableMax() {
        // nextInt returns 4 → length = 0 + 4 = 4
        random = new FixedRandom(4);
        int min = 0;
        int max = 5;
        int expectedLen = 4;
        try (MockedStatic<StringUtilities> mocked = Mockito.mockStatic(StringUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(true))).thenReturn("A");
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(false))).thenReturn("b");
            String result = StringUtilities.getRandomString(random, min, max);
            assertNotNull(result);
            assertEquals(expectedLen, result.length(), "Length should be min (0) + Random value (4) = 4");
            assertEquals('A', result.charAt(0));
            result.substring(1).chars().forEach(ch -> assertEquals('b', ch));
            mocked.verify(() -> StringUtilities.getRandomChar(random, true), Mockito.times(1));
            mocked.verify(() -> StringUtilities.getRandomChar(random, false), Mockito.times(expectedLen - 1));
        }
    }

    @Test
    @DisplayName("Random returns maximum possible length (len == maxLen)")
    void randomReturnsMaximumLength() {
        // nextInt returns 3 → length = 2 + 3 = 5 (maxLen)
        random = new FixedRandom(3);
        int min = 2;
        int max = 5;
        int expectedLen = 5;
        try (MockedStatic<StringUtilities> mocked = Mockito.mockStatic(StringUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(true))).thenReturn("A");
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(false))).thenReturn("b");
            String result = StringUtilities.getRandomString(random, min, max);
            assertNotNull(result);
            assertEquals(expectedLen, result.length(), "Length should equal maxLen when Random returns the highest bound-1");
            assertEquals('A', result.charAt(0));
            result.substring(1).chars().forEach(ch -> assertEquals('b', ch));
            mocked.verify(() -> StringUtilities.getRandomChar(random, true), Mockito.times(1));
            mocked.verify(() -> StringUtilities.getRandomChar(random, false), Mockito.times(expectedLen - 1));
        }
    }

    @Test
    @DisplayName("Invalid range where minLen > maxLen – expect IllegalArgumentException")
    void invalidRangeMinGreaterThanMax() {
        // sequence irrelevant
        random = new FixedRandom();
        int min = 5;
        int max = 3;
        // The exception originates from Random.nextInt with a negative bound.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(random, min, max), "Random.nextInt should throw IllegalArgumentException for negative bound");
        assertTrue(ex.getMessage().contains("bound must be positive") || ex.getMessage().contains("bound must be non-negative"), "Exception message should indicate an invalid bound");
    }

    @Test
    @DisplayName("Negative minLen – leads to empty result per current implementation")
    void negativeMinLenProducesEmptyString() {
        // nextInt returns 0, length = -2 + 0 = -2 → loop never executes.
        random = new FixedRandom(0);
        int min = -2;
        int max = 3;
        // No need to mock getRandomChar because loop should not run.
        String result = StringUtilities.getRandomString(random, min, max);
        assertNotNull(result);
        assertEquals("", result, "Negative minLen results in a non‑positive length, producing an empty string");
    }

    @Test
    @DisplayName("Null Random argument – expect NullPointerException")
    void nullRandomArgument() {
        Random nullRandom = null;
        int min = 1;
        int max = 2;
        NullPointerException npe = assertThrows(NullPointerException.class, () -> StringUtilities.getRandomString(nullRandom, min, max), "Passing null Random should cause NPE when nextInt is invoked");
        assertNull(npe.getMessage(), "NPE message is not required");
    }

    @Test
    @DisplayName("Large range with max bound value")
    void largeRangeMaximumBound() {
        // nextInt returns 99 → length = 1 + 99 = 100
        random = new FixedRandom(99);
        int min = 1;
        int max = 100;
        int expectedLen = 100;
        try (MockedStatic<StringUtilities> mocked = Mockito.mockStatic(StringUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(true))).thenReturn("A");
            mocked.when(() -> StringUtilities.getRandomChar(any(Random.class), eq(false))).thenReturn("b");
            String result = StringUtilities.getRandomString(random, min, max);
            assertNotNull(result);
            assertEquals(expectedLen, result.length(), "Length should be min + Random value = 100");
            assertEquals('A', result.charAt(0));
            result.substring(1).chars().forEach(ch -> assertEquals('b', ch));
            mocked.verify(() -> StringUtilities.getRandomChar(random, true), Mockito.times(1));
            mocked.verify(() -> StringUtilities.getRandomChar(random, false), Mockito.times(expectedLen - 1));
        }
    }

    @Test
    @DisplayName("Overflow bound causing IllegalArgumentException")
    void overflowBoundThrowsException() {
        // min = Integer.MIN_VALUE, max = Integer.MAX_VALUE
        // sequence not used; bound calculation overflows to 0
        random = new FixedRandom();
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(random, min, max), "Overflowing bound should cause Random.nextInt(0) → IllegalArgumentException");
        assertTrue(ex.getMessage().contains("bound must be positive") || ex.getMessage().contains("bound must be non-negative"), "Exception message should indicate an invalid bound");
    }
}
