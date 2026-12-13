package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomString_Test {

    /**
     * A deterministic Random used for repeatable tests.
     */
    private static Random deterministicRandom;

    @BeforeAll
    static void setupBeforeAll() {
        // Seed chosen arbitrarily – any fixed seed works as long as it is the same for all tests.
        deterministicRandom = new Random(12345L);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the seed before each test so that each test starts from a known state.
        deterministicRandom.setSeed(12345L);
    }

    @AfterAll
    static void teardownAfterAll() {
        deterministicRandom = null;
    }

    private static Stream<Arguments> provideLengthWithinBounds() {
        return Stream.of(// case 1 from JSON: new Random(12345L), min=1, max=5
        Arguments.of(new Random(12345L), 1, 5), // case 2 from JSON: new Random(98765L), min=0, max=10
        Arguments.of(new Random(98765L), 0, 10));
    }

    private static Stream<Arguments> provideExactLength() {
        return Stream.of(// case 1: new Random(42L), length 7
        Arguments.of(new Random(42L), 7), // case 2: new Random(0L), length 0
        Arguments.of(new Random(0L), 0));
    }

    private static Stream<Arguments> provideInvalidRanges() {
        return Stream.of(// maxLen < minLen
        Arguments.of(5, 3), // negative minLen leading to negative bound
        Arguments.of(-2, 4));
    }

    @Test
    void getRandomString_lengthWithinBounds() {
        int min = 5;
        int max = 10;
        String result = StringUtilities.getRandomString(deterministicRandom, min, max);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.length() >= min && result.length() <= max, () -> "Length " + result.length() + " not within [" + min + "," + max + "]");
    }

    @Test
    void getRandomString_fixedLengthWhenMinEqualsMax() {
        int fixed = 8;
        String result = StringUtilities.getRandomString(deterministicRandom, fixed, fixed);
        assertNotNull(result);
        assertEquals(fixed, result.length(), () -> "When minLen == maxLen the generated string must have exactly that length");
    }

    @Test
    void getRandomString_repeatableWithSameSeed() {
        int min = 3;
        int max = 7;
        // First call
        String first = StringUtilities.getRandomString(deterministicRandom, min, max);
        // Reset the seed to guarantee the same random sequence
        deterministicRandom.setSeed(12345L);
        // Second call with identical parameters
        String second = StringUtilities.getRandomString(deterministicRandom, min, max);
        assertEquals(first, second, "Two invocations with the same seed and parameters must produce identical strings");
    }

    @Test
    void getRandomString_throwsWhenMinGreaterThanMax() {
        int min = 10;
        int max = 5;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(deterministicRandom, min, max), "Expected IllegalArgumentException when minLen > maxLen");
        // The exact message is not part of the contract, but we check that it mentions the bound.
        assertTrue(thrown.getMessage().contains("bound") || thrown.getMessage().contains("negative"), "Exception message should indicate an invalid bound");
    }

    /**
     * Test that the generated string length is always within the supplied bounds.
     * Covers both normal ranges and the edge case where the lower bound is zero.
     */
    @ParameterizedTest(name = "[{index}] min={0}, max={1}, seed={2}")
    @MethodSource("provideLengthWithinBounds")
    void testLengthWithinBounds(Random random, int minLen, int maxLen) {
        String result = StringUtilities.getRandomString(random, minLen, maxLen);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.length() >= minLen && result.length() <= maxLen, () -> "Length " + result.length() + " not within [" + minLen + "," + maxLen + "]");
        // When length > 0 the first character must be uppercase (proper‑case requirement)
        if (result.length() > 0) {
            assertTrue(Character.isUpperCase(result.charAt(0)), "First character should be uppercase for non‑empty strings");
        }
    }

    /**
     * When {@code minLen == maxLen} the method must always return a string of that exact length.
     * Includes the special case where both bounds are zero (empty string).
     */
    @ParameterizedTest(name = "[{index}] seed={0}, length={1}")
    @MethodSource("provideExactLength")
    void testExactLengthWhenMinEqualsMax(Random random, int length) {
        String result = StringUtilities.getRandomString(random, length, length);
        assertNotNull(result, "Result must not be null");
        assertEquals(length, result.length(), () -> "Expected string length " + length + " but got " + result.length());
        // Verify proper case for non‑empty strings
        if (length > 0) {
            assertTrue(Character.isUpperCase(result.charAt(0)), "First character should be uppercase when length > 0");
        } else {
            assertEquals("", result, "Zero‑length range must produce an empty string");
        }
    }

    /**
     * Explicit verification that a zero‑length range always yields an empty string,
     * regardless of the Random instance.
     */
    @Test
    void testZeroLength() {
        Random random = new Random(999L);
        String result = StringUtilities.getRandomString(random, 0, 0);
        assertNotNull(result);
        assertEquals("", result, "Zero‑length range must produce an empty string");
    }

    /**
     * Verify that illegal argument combinations result in {@link IllegalArgumentException}.
     * The method does not perform explicit validation; the exception originates from
     * {@link Random#nextInt(int)} when the bound is non‑positive.
     */
    @ParameterizedTest(name = "[{index}] min={0}, max={1}")
    @MethodSource("provideInvalidRanges")
    void testInvalidRangeThrows(int minLen, int maxLen) {
        // seed is irrelevant for exception case
        Random random = new Random();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(random, minLen, maxLen), () -> "Expected IllegalArgumentException for minLen=" + minLen + ", maxLen=" + maxLen);
        // No further assertions on the message – we only care that the exception type is correct.
    }

    /**
     * Passing a {@code null} {@link Random} reference should cause a {@link NullPointerException}
     * when the method attempts to invoke {@code random.nextInt(...)}.
     */
    @Test
    void testNullRandomThrows() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> StringUtilities.getRandomString(null, 1, 3), "Expected NullPointerException when Random argument is null");
        // Message is not defined; we just verify the exception type.
    }

    /**
     * When the calculation {@code (maxLen - minLen) + 1} overflows the {@code int} range,
     * the bound passed to {@code Random.nextInt} becomes non‑positive.
     * This situation should also result in {@link IllegalArgumentException}.
     */
    @Test
    void testOverflowRangeThrows() {
        Random random = new Random(1L);
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomString(random, min, max), "Expected IllegalArgumentException due to overflow in bound calculation");
        // No need to inspect the message.
    }
}