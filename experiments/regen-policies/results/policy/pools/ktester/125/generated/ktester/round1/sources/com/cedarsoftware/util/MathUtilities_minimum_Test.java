package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_Test {

    /**
     * Supplies normal (non‑exception) test data.
     */
    private static Stream<Arguments> provideMinimumNormalCases() {
        return Stream.of(// Single element array
        Arguments.of(new long[] { 42L }, 42L, "Single element array"), // Minimum at first position
        Arguments.of(new long[] { 5L, 10L, 15L, 20L }, 5L, "Multiple elements – minimum at first position"), // Minimum in middle
        Arguments.of(new long[] { 10L, -3L, 7L, 12L }, -3L, "Multiple elements – minimum in middle"), // Minimum at last position
        Arguments.of(new long[] { 8L, 9L, 10L, -1L }, -1L, "Multiple elements – minimum at last position"), // All elements equal
        Arguments.of(new long[] { 4L, 4L, 4L, 4L }, 4L, "All elements equal"), // Extreme long values
        Arguments.of(new long[] { Long.MAX_VALUE, Long.MIN_VALUE, 0L }, Long.MIN_VALUE, "Extreme long values"), // Mixed negative and positive numbers
        Arguments.of(new long[] { -100L, 0L, 100L, 50L }, -100L, "Mixed negative and positive numbers"), // Duplicate minimum values
        Arguments.of(new long[] { 7L, -4L, 3L, -4L, 5L }, -4L, "Duplicate minimum values"), // All negative numbers
        Arguments.of(new long[] { -5L, -9L, -3L, -7L }, -9L, "All negative numbers"), // All positive numbers
        Arguments.of(new long[] { 8L, 3L, 6L, 2L, 9L }, 2L, "All positive numbers"), // Large descending sequence (size 20)
        Arguments.of(new long[] { 20L, 19L, 18L, 17L, 16L, 15L, 14L, 13L, 12L, 11L, 10L, 9L, 8L, 7L, 6L, 5L, 4L, 3L, 2L, 1L }, 1L, "Large descending sequence"), // Minimum near Long.MAX_VALUE
        Arguments.of(new long[] { Long.MAX_VALUE, Long.MAX_VALUE - 1, Long.MAX_VALUE - 2 }, Long.MAX_VALUE - 2, "Minimum near Long.MAX_VALUE"));
    }

    @Test
    void shouldReturnOnlyElementWhenSingleArgumentProvided() {
        assertEquals(42L, MathUtilities.minimum(42L));
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(Long.MIN_VALUE));
        assertEquals(Long.MAX_VALUE, MathUtilities.minimum(Long.MAX_VALUE));
    }

    @Test
    void shouldIdentifyMinimumInIncreasingSequence() {
        long result = MathUtilities.minimum(0L, 1L, 2L, 3L, 4L, 5L);
        assertEquals(0L, result);
    }

    @Test
    void shouldIdentifyMinimumInDecreasingSequence() {
        long result = MathUtilities.minimum(5L, 4L, 3L, 2L, 1L, 0L);
        assertEquals(0L, result);
    }

    @Test
    void shouldHandleMixedPositiveAndNegativeValues() {
        long result = MathUtilities.minimum(-10L, -5L, 0L, 5L, 10L);
        assertEquals(-10L, result);
    }

    @Test
    void shouldHandleLargeMagnitudeValues() {
        long result = MathUtilities.minimum(-100_000_000L, 0L, 100_000_000L);
        assertEquals(-100_000_000L, result);
    }

    @Test
    void shouldWorkWhenValuesAreProvidedAsArray() {
        long[] values = { 45L, -13L, 123_213_123L };
        assertEquals(-13L, MathUtilities.minimum(values));
    }

    @Test
    void shouldReturnLongMinWhenItIsTheSmallest() {
        long result = MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test
    void shouldReturnLongMaxWhenAllValuesAreEqual() {
        long result = MathUtilities.minimum(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void shouldThrowArrayIndexOutOfBoundsExceptionWhenNoArguments() {
        // The method accesses values[0] without a guard, so an empty var‑args call
        // results in an ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new long[0]));
    }

    /**
     * Parameterized test that verifies the correct minimum is returned for a
     * variety of normal (non‑exceptional) input arrays.
     *
     * @param values   the array passed to {@code MathUtilities.minimum}
     * @param expected the expected minimum value
     * @param description a short description used as the display name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideMinimumNormalCases")
    void shouldReturnCorrectMinimum(long[] values, long expected, String description) {
        long actual = MathUtilities.minimum(values);
        assertEquals(expected, actual, () -> "Failed for case: " + description + " with input " + java.util.Arrays.toString(values));
    }

    @Test
    @DisplayName("Empty array – should throw ArrayIndexOutOfBoundsException")
    void shouldThrowWhenNoArgumentsProvided() {
        // The method accesses values[0] without a guard, so an empty var‑args call
        // results in an ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new long[0]));
    }

    @Test
    @DisplayName("Null array – should throw NullPointerException")
    void shouldThrowWhenNullArrayProvided() {
        // Passing a null var‑args reference triggers a NPE when the method
        // evaluates values.length.
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((long[]) null));
    }

    @Test
    @DisplayName("Array unchanged after call – method must not mutate input")
    void shouldNotModifyInputArray() {
        long[] original = { 12L, 4L, 9L, 4L };
        long[] copy = original.clone();
        long min = MathUtilities.minimum(original);
        assertEquals(4L, min, "Returned minimum should be correct");
        assertArrayEquals(copy, original, "The original array must remain unchanged after the call");
    }
}
