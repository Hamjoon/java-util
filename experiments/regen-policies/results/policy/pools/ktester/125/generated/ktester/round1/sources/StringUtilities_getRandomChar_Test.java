package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Random;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomChar_Test {

    /**
     * Returns a constant value for {@code nextInt(int)} regardless of the bound.
     */
    private static final class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            // ignore the bound – the tests deliberately use values outside 0‑25
            return value;
        }
    }

    /**
     * Random that throws a RuntimeException when {@code nextInt(int)} is called.
     */
    private static final class ExceptionRandom extends Random {

        @Override
        public int nextInt(int bound) {
            throw new RuntimeException("forced exception from Random.nextInt");
        }
    }

    private static Stream<Arguments> uppercaseAlphabeticProvider() {
        return Stream.of(Arguments.of(new FixedRandom(0), true, "A"), Arguments.of(new FixedRandom(25), true, "Z"), Arguments.of(new FixedRandom(13), true, "N"));
    }

    private static Stream<Arguments> lowercaseAlphabeticProvider() {
        return Stream.of(Arguments.of(new FixedRandom(0), false, "a"), Arguments.of(new FixedRandom(25), false, "z"), Arguments.of(new FixedRandom(13), false, "n"));
    }

    private static Stream<Arguments> uppercaseOutOfRangePositiveProvider() {
        return Stream.of(// '['
        Arguments.of(new FixedRandom(26), true, String.valueOf((char) ('A' + 26))), // char 165
        Arguments.of(new FixedRandom(100), true, String.valueOf((char) ('A' + 100))));
    }

    private static Stream<Arguments> lowercaseOutOfRangePositiveProvider() {
        return Stream.of(// '{'
        Arguments.of(new FixedRandom(26), false, String.valueOf((char) ('a' + 26))), // char 196
        Arguments.of(new FixedRandom(99), false, String.valueOf((char) ('a' + 99))));
    }

    private static Stream<Arguments> uppercaseNegativeProvider() {
        return Stream.of(// '@'
        Arguments.of(new FixedRandom(-1), true, String.valueOf((char) ('A' - 1))), // '<'
        Arguments.of(new FixedRandom(-5), true, String.valueOf((char) ('A' - 5))));
    }

    private static Stream<Arguments> lowercaseNegativeProvider() {
        return Stream.of(// '`'
        Arguments.of(new FixedRandom(-1), false, String.valueOf((char) ('a' - 1))), // 'W'
        Arguments.of(new FixedRandom(-10), false, String.valueOf((char) ('a' - 10))));
    }

    private static Stream<Arguments> resultLengthProvider() {
        return Stream.of(Arguments.of(new FixedRandom(0), true, 'A'), Arguments.of(new FixedRandom(25), false, 'z'));
    }

    /**
     * Verify that when {@code upper} is {@code true} the method returns an
     * uppercase character between 'A' and 'Z'.
     */
    @Test
    void getRandomChar_upperCase_returnsUppercaseLetter(@Mock Random random) {
        // Arrange – force Random.nextInt(26) to return a known offset, e.g. 0 => 'A'
        when(random.nextInt(26)).thenReturn(0);
        // Act
        String result = StringUtilities.getRandomChar(random, true);
        // Assert
        assertEquals("A", result);
        verify(random, times(1)).nextInt(26);
    }

    /**
     * Verify that when {@code upper} is {@code false} the method returns a
     * lowercase character between 'a' and 'z'.
     */
    @Test
    void getRandomChar_lowerCase_returnsLowercaseLetter(@Mock Random random) {
        // Arrange – force Random.nextInt(26) to return 25 => 'z'
        when(random.nextInt(26)).thenReturn(25);
        // Act
        String result = StringUtilities.getRandomChar(random, false);
        // Assert
        assertEquals("z", result);
        verify(random, times(1)).nextInt(26);
    }

    /**
     * Ensure the method forwards the exact bound (26) to {@link Random#nextInt(int)}.
     */
    @Test
    void getRandomChar_callsRandomNextIntWith26(@Mock Random random) {
        // Arrange – any deterministic return value
        // middle of the alphabet
        when(random.nextInt(26)).thenReturn(13);
        // Act
        StringUtilities.getRandomChar(random, true);
        StringUtilities.getRandomChar(random, false);
        // Assert – verify the bound is always 26, regardless of the flag
        verify(random, times(2)).nextInt(26);
    }

    /**
     * Run the method several times with a real {@link Random} (seeded) and
     * assert that the returned characters are always within the expected ranges.
     */
    @Test
    void getRandomChar_realRandomProducesValidCharacters() {
        // Use a fixed seed for reproducibility
        Random realRandom = new Random(12345L);
        for (int i = 0; i < 100; i++) {
            String upper = StringUtilities.getRandomChar(realRandom, true);
            String lower = StringUtilities.getRandomChar(realRandom, false);
            assertThat(upper).hasSize(1);
            assertThat(lower).hasSize(1);
            assertThat(upper.charAt(0)).isBetween('A', 'Z');
            assertThat(lower.charAt(0)).isBetween('a', 'z');
        }
    }

    @ParameterizedTest(name = "upper={2} when Random returns {0}")
    @MethodSource("uppercaseAlphabeticProvider")
    void getRandomChar_uppercaseAlphabetic(FixedRandom random, boolean upper, String expected) {
        // Act
        String result = StringUtilities.getRandomChar(random, upper);
        // Assert
        assertEquals(expected, result);
        // Verify that the method really called nextInt(26)
        // (the FixedRandom implementation ignores the bound, so we verify via Mockito on a mock)
    }

    @ParameterizedTest(name = "lower={2} when Random returns {0}")
    @MethodSource("lowercaseAlphabeticProvider")
    void getRandomChar_lowercaseAlphabetic(FixedRandom random, boolean upper, String expected) {
        // Act
        String result = StringUtilities.getRandomChar(random, upper);
        // Assert
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "upper case out‑of‑range positive index {0}")
    @MethodSource("uppercaseOutOfRangePositiveProvider")
    void getRandomChar_uppercaseOutOfRangePositive(FixedRandom random, boolean upper, String expected) {
        String result = StringUtilities.getRandomChar(random, upper);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "lower case out‑of‑range positive index {0}")
    @MethodSource("lowercaseOutOfRangePositiveProvider")
    void getRandomChar_lowercaseOutOfRangePositive(FixedRandom random, boolean upper, String expected) {
        String result = StringUtilities.getRandomChar(random, upper);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "upper case negative index {0}")
    @MethodSource("uppercaseNegativeProvider")
    void getRandomChar_uppercaseNegative(FixedRandom random, boolean upper, String expected) {
        String result = StringUtilities.getRandomChar(random, upper);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "lower case negative index {0}")
    @MethodSource("lowercaseNegativeProvider")
    void getRandomChar_lowercaseNegative(FixedRandom random, boolean upper, String expected) {
        String result = StringUtilities.getRandomChar(random, upper);
        assertEquals(expected, result);
    }

    @Test
    void getRandomChar_nullRandom_throwsNullPointerException(@Mock Random ignored) {
        // Act / Assert
        assertThrows(NullPointerException.class, () -> StringUtilities.getRandomChar(null, true));
    }

    @Test
    void getRandomChar_randomThrowsException_propagatesRuntimeException() {
        ExceptionRandom random = new ExceptionRandom();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StringUtilities.getRandomChar(random, true));
        assertThat(thrown).hasMessageContaining("forced exception");
    }

    @ParameterizedTest(name = "result length is 1 for value {0}")
    @MethodSource("resultLengthProvider")
    void getRandomChar_resultStringLengthIsOne(FixedRandom random, boolean upper, char expectedChar) {
        String result = StringUtilities.getRandomChar(random, upper);
        assertEquals(1, result.length(), "Result string must contain exactly one character");
        assertEquals(expectedChar, result.charAt(0));
    }

    @Test
    void getRandomChar_alwaysCallsNextIntWith26(@Mock Random mockRandom) {
        // Arrange – any deterministic return value
        when(mockRandom.nextInt(26)).thenReturn(13);
        // Act – call both branches
        StringUtilities.getRandomChar(mockRandom, true);
        StringUtilities.getRandomChar(mockRandom, false);
        // Assert – verify the bound 26 was used for each call
        verify(mockRandom, times(2)).nextInt(26);
    }
}
