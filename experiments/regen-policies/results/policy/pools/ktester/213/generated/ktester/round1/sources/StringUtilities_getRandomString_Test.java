package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomString_Test {

    private static Stream<Arguments> validLengthGenerationProvider() {
        return Stream.of(// minLen == maxLen == 0  → empty string
        Arguments.of(new Random(0L), 0, 0, "empty"), // deterministic length 5
        Arguments.of(new Random(12345L), 5, 5, "exact"), // range 3‑7
        Arguments.of(new Random(98765L), 3, 7, "range"), // length 2‑4, also check first‑char upper flag (no direct assert here)
        Arguments.of(new Random(42L), 2, 4, "range"));
    }

    private static Stream<Arguments> invalidArgumentsProvider() {
        return Stream.of(// minLen > maxLen → IllegalArgumentException from Random.nextInt
        Arguments.of(new Random(), 10, 5, IllegalArgumentException.class), // null Random → NullPointerException
        Arguments.of(null, 1, 3, NullPointerException.class));
    }

    @Test
    void getRandomString_lengthIsWithinBounds() {
        Random rnd = new Random(12345L);
        int min = 5;
        int max = 15;
        for (int i = 0; i < 100; i++) {
            String s = StringUtilities.getRandomString(rnd, min, max);
            assertNotNull(s, "Returned string must not be null");
            assertTrue(s.length() >= min && s.length() <= max, () -> "Length " + s.length() + " not within [" + min + "," + max + "]");
        }
    }

    @Test
    void getRandomString_minEqualsMax_returnsExactLength() {
        Random rnd = new Random(9876L);
        int exact = 8;
        for (int i = 0; i < 20; i++) {
            String s = StringUtilities.getRandomString(rnd, exact, exact);
            assertEquals(exact, s.length(), () -> "Expected length " + exact + " but got " + s.length());
        }
    }

    @Test
    void getRandomString_nullRandom_throwsNPE() {
        assertThrows(NullPointerException.class, () -> StringUtilities.getRandomString(null, 1, 5));
    }

    @Test
    void getRandomString_firstCharIsUpperCaseWhenLetter() {
        // Use a deterministic Random so the test is repeatable.
        Random rnd = new Random(42L);
        // length 1 guarantees first char only
        String s = StringUtilities.getRandomString(rnd, 1, 1);
        assertFalse(s.isEmpty(), "String should contain one character");
        char first = s.charAt(0);
        // If the character is a letter, it must be upper‑case because the method calls
        // getRandomChar(random, true) for the first position.
        if (Character.isLetter(first)) {
            assertTrue(Character.isUpperCase(first), () -> "First character '" + first + "' should be upper‑case");
        }
    }

    @Test
    void getRandomString_multipleCallsProduceDifferentStrings() {
        // Run many iterations; the probability that all strings are identical is astronomically low.
        Random rnd1 = new Random();
        Random rnd2 = new Random();
        boolean atLeastOneDifference = false;
        for (int i = 0; i < 50; i++) {
            String s1 = StringUtilities.getRandomString(rnd1, 3, 10);
            String s2 = StringUtilities.getRandomString(rnd2, 3, 10);
            if (!s1.equals(s2)) {
                atLeastOneDifference = true;
                break;
            }
        }
        assertTrue(atLeastOneDifference, "Expected at least one pair of generated strings to differ");
    }

    @Test
    void getRandomString_allowsZeroLength() {
        Random rnd = new Random(123L);
        String s = StringUtilities.getRandomString(rnd, 0, 0);
        assertEquals("", s, "When minLen and maxLen are 0 the method should return an empty string");
    }

    /**
     * VALID LENGTH GENERATION **
     */
    @ParameterizedTest(name = "[{index}] min={0}, max={1}, seed={2}")
    @MethodSource("validLengthGenerationProvider")
    void getRandomString_validLengthGeneration(Random random, int minLen, int maxLen, String expectation) {
        String result = StringUtilities.getRandomString(random, minLen, maxLen);
        assertNotNull(result, "Result must not be null");
        switch(expectation) {
            case "empty":
                assertEquals("", result, "Expected empty string");
                break;
            case "exact":
                assertEquals(minLen, result.length(), () -> "Expected exact length " + minLen);
                break;
            case "range":
                assertTrue(result.length() >= minLen && result.length() <= maxLen, () -> "Length " + result.length() + " not within [" + minLen + "," + maxLen + "]");
                break;
            default:
                fail("Unknown expectation token: " + expectation);
        }
    }

    /**
     * INVALID ARGUMENTS **
     */
    @ParameterizedTest(name = "[{index}] min={0}, max={1}")
    @MethodSource("invalidArgumentsProvider")
    void getRandomString_invalidArguments(Random random, int minLen, int maxLen, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringUtilities.getRandomString(random, minLen, maxLen));
    }

    /**
     * ZERO LENGTH POSSIBLE **
     */
    @Test
    void getRandomString_zeroLengthPossible() {
        Random rnd = new Random(0L);
        // With seed 0L the first nextInt(6) returns 0 → length = 0
        String s = StringUtilities.getRandomString(rnd, 0, 5);
        assertEquals("", s, "Expected empty string when random length resolves to 0");
    }

    /**
     * SINGLE CHARACTER GENERATION **
     */
    @Test
    void getRandomString_singleCharacterGeneration() {
        Random rnd = new Random(123L);
        String s = StringUtilities.getRandomString(rnd, 1, 1);
        assertEquals(1, s.length(), "Expected exactly one character");
        // The first (and only) character is generated with upper=true
        char ch = s.charAt(0);
        if (Character.isLetter(ch)) {
            assertTrue(Character.isUpperCase(ch), () -> "Single character should be upper‑case when it is a letter");
        }
    }

    /**
     * NEGATIVE MIN LENGTH YIELDS EMPTY STRING **
     */
    @Test
    void getRandomString_negativeMinLengthYieldsEmptyString() {
        Random rnd = new Random(42L);
        String s = StringUtilities.getRandomString(rnd, -5, -5);
        assertEquals("", s, "When both bounds are negative and equal, result should be empty");
    }

    /**
     * NEGATIVE RANGE WITH POSITIVE MAX **
     */
    @Test
    void getRandomString_negativeRangeWithPositiveMax() {
        Random rnd = new Random(99L);
        int min = -3;
        int max = 2;
        for (int i = 0; i < 50; i++) {
            String s = StringUtilities.getRandomString(rnd, min, max);
            int len = s.length();
            // Length must never exceed max and must never be negative.
            assertTrue(len >= 0 && len <= max, () -> "Length " + len + " out of expected range [0," + max + "]");
        }
    }

    /**
     * LARGE DETERMINISTIC LENGTH **
     */
    @Test
    void getRandomString_largeDeterministicLength() {
        Random rnd = new Random(777L);
        int length = 100;
        String s = StringUtilities.getRandomString(rnd, length, length);
        assertEquals(length, s.length(), () -> "Expected length " + length + " but got " + s.length());
    }

    /**
     * NEGATIVE BOUND ILLEGAL ARGUMENT **
     */
    @Test
    void getRandomString_negativeBoundIllegalArgument() {
        Random rnd = new Random();
        // maxLen - minLen + 1 = -5 - (-2) + 1 = -2  → IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(rnd, -2, -5));
    }

    /**
     * OVERFLOW BOUND ILLEGAL ARGUMENT **
     */
    @Test
    void getRandomString_overflowBoundIllegalArgument() {
        Random rnd = new Random();
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        // (max - min) + 1 overflows to a negative number, causing IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(rnd, min, max));
    }
}