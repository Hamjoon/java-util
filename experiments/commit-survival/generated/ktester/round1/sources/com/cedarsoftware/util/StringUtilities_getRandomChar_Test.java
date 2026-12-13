package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomChar_Test {

    @Mock
    Random // injected by MockitoExtension
    mockRandom;

    /**
     * Simple {@link Random} implementation that always returns a predefined
     * integer when {@code nextInt(int bound)} is called. All other methods
     * delegate to {@link Random}'s default implementations (they are never used
     * by {@code getRandomChar}).
     */
    private static final class FixedRandom extends Random {

        private static final long serialVersionUID = 1L;

        private final int fixedValue;

        FixedRandom(int fixedValue) {
            this.fixedValue = fixedValue;
        }

        @Override
        public int nextInt(int bound) {
            // The method under test only ever calls nextInt(26), so we ignore the bound.
            return fixedValue;
        }
    }

    /**
     * Provides deterministic inputs for uppercase generation.
     *
     * @return a stream of arguments: (fixedNextInt, expectedChar)
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> uppercaseProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0, "A"), org.junit.jupiter.params.provider.Arguments.of(13, "N"), org.junit.jupiter.params.provider.Arguments.of(25, "Z"));
    }

    @Test
    void getRandomChar_returnsUpperCaseLetterWhenUpperIsTrue() {
        // GIVEN
        // 0 -> 'A'
        when(mockRandom.nextInt(26)).thenReturn(0);
        // WHEN
        String result = StringUtilities.getRandomChar(mockRandom, true);
        // THEN
        assertEquals("A", result, "Expected the first upper‑case letter");
        verify(mockRandom, times(1)).nextInt(26);
    }

    @Test
    void getRandomChar_returnsLowerCaseLetterWhenUpperIsFalse() {
        // GIVEN
        // 25 -> 'z'
        when(mockRandom.nextInt(26)).thenReturn(25);
        // WHEN
        String result = StringUtilities.getRandomChar(mockRandom, false);
        // THEN
        assertEquals("z", result, "Expected the last lower‑case letter");
        verify(mockRandom, times(1)).nextInt(26);
    }

    @Test
    void getRandomChar_returnsLetterWithinAlphabetRange() {
        // Use a real Random with a fixed seed to get reproducible results
        Random realRandom = new Random(12345L);
        // Upper case
        String upper = StringUtilities.getRandomChar(realRandom, true);
        assertNotNull(upper);
        assertEquals(1, upper.length());
        char upperChar = upper.charAt(0);
        assertTrue(upperChar >= 'A' && upperChar <= 'Z', "Upper case character should be between 'A' and 'Z'");
        // Lower case
        String lower = StringUtilities.getRandomChar(realRandom, false);
        assertNotNull(lower);
        assertEquals(1, lower.length());
        char lowerChar = lower.charAt(0);
        assertTrue(lowerChar >= 'a' && lowerChar <= 'z', "Lower case character should be between 'a' and 'z'");
    }

    @ParameterizedTest(name = "nextInt={0} → expected ''{1}''")
    @MethodSource("uppercaseProvider")
    void getRandomChar_uppercaseGeneration_isDeterministic(int fixedNextInt, String expected) {
        // GIVEN – a simple Random that always returns the supplied value for nextInt(26)
        Random fixedRandom = new FixedRandom(fixedNextInt);
        // WHEN
        String result = StringUtilities.getRandomChar(fixedRandom, true);
        // THEN
        assertEquals(expected, result, () -> "When Random.nextInt(26) returns " + fixedNextInt + " the method should produce \"" + expected + "\"");
    }

    @Test
    void getRandomChar_nullRandom_throwsNPE_whenUpperTrue() {
        // GIVEN
        Random nullRandom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringUtilities.getRandomChar(nullRandom, true), "Calling getRandomChar with a null Random should throw NullPointerException");
    }

    @Test
    void getRandomChar_nullRandom_throwsNPE_whenUpperFalse() {
        // GIVEN
        Random nullRandom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringUtilities.getRandomChar(nullRandom, false), "Calling getRandomChar with a null Random should throw NullPointerException");
    }
}
