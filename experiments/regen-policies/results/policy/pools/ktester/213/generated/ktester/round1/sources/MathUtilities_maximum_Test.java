package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_Test {

    /**
     * Supplies the arguments for {@link #maximum_long_normal_cases(long[], long, String)}.
     *
     * The data mirrors the JSON test case group {@code maximum_long_normal_cases}.
     */
    private static Stream<Arguments> provideMaximumLongNormalCases() {
        return Stream.of(// Single element array
        Arguments.of(new long[] { 5L }, 5L, "Single element array should return that element as the maximum."), // Increasing sequence
        Arguments.of(new long[] { 1L, 2L, 3L, 4L, 5L }, 5L, "Increasing sequence; the last element is the maximum."), // Decreasing sequence
        Arguments.of(new long[] { 5L, 4L, 3L, 2L, 1L }, 5L, "Decreasing sequence; the first element is the maximum."), // All negative numbers
        Arguments.of(new long[] { -10L, -20L, -30L, -5L, -15L }, -5L, "All negative numbers; the least negative (closest to zero) should be returned."), // Identical zeros
        Arguments.of(new long[] { 0L, 0L, 0L, 0L }, 0L, "Array of identical zeros should return zero."), // Mixed large positive and negative values
        Arguments.of(new long[] { 123456789012345L, -98765432109876L, 55555555555555L, 99999999999999L }, 123456789012345L, "Mixed large positive and negative values; the largest positive should be returned."), // Long.MAX_VALUE and Long.MIN_VALUE together
        Arguments.of(new long[] { Long.MAX_VALUE, Long.MIN_VALUE, 0L }, Long.MAX_VALUE, "Array containing Long.MAX_VALUE and Long.MIN_VALUE; should return Long.MAX_VALUE."), // All elements are Long.MIN_VALUE
        Arguments.of(new long[] { Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE }, Long.MIN_VALUE, "Array where every element is Long.MIN_VALUE; should return Long.MIN_VALUE."), // Identical positive numbers
        Arguments.of(new long[] { 100L, 100L, 100L, 100L }, 100L, "Array of identical positive numbers; should return that number."), // Duplicate maximum values
        Arguments.of(new long[] { 1L, 3L, 2L, 3L, 1L }, 3L, "Array with duplicate maximum values; should return the maximum value (3)."));
    }

    @Test
    void maximumWithMultiplePositiveValues() {
        long result = MathUtilities.maximum(1, 5, 3, 9, 2);
        assertEquals(9L, result);
    }

    @Test
    void maximumWithMixedSignValues() {
        long result = MathUtilities.maximum(-10, 0, 10, -5, 5);
        assertEquals(10L, result);
    }

    @Test
    void maximumWithAllNegativeValues() {
        long result = MathUtilities.maximum(-3, -7, -1, -9);
        assertEquals(-1L, result);
    }

    @Test
    void maximumWithSingleElementArray() {
        long result = MathUtilities.maximum(42L);
        assertEquals(42L, result);
    }

    @Test
    void maximumWithTwoElements() {
        assertEquals(8L, MathUtilities.maximum(8L, 3L));
        assertEquals(8L, MathUtilities.maximum(3L, 8L));
    }

    @Test
    void maximumWithLongBoundaryValues() {
        long result = MathUtilities.maximum(Long.MIN_VALUE, Long.MAX_VALUE, 0L);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void maximumUsingArrayVariable() {
        long[] values = { 45L, -13L, 123_213_123L, 0L, Long.MAX_VALUE - 1 };
        long result = MathUtilities.maximum(values);
        assertEquals(Long.MAX_VALUE - 1, result);
    }

    @Test
    void maximumWhenAllValuesAreEqual() {
        long result = MathUtilities.maximum(7L, 7L, 7L);
        assertEquals(7L, result);
    }

    @Test
    void maximumWithZeroAndNegativeNumbers() {
        long result = MathUtilities.maximum(0L, -1L, -2L);
        assertEquals(0L, result);
    }

    @Test
    void maximumThrowsExceptionForEmptyArray() {
        // The implementation accesses values[0] without a guard,
        // therefore an empty var‑args call should raise an
        // ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new long[0]));
    }

    /**
     * Executes the set of normal‑case scenarios described in the JSON input.
     *
     * @param values      the input array supplied to {@code maximum}
     * @param expected    the expected maximum value
     * @param description a short description of the scenario (used in the test name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideMaximumLongNormalCases")
    void maximum_long_normal_cases(long[] values, long expected, String description) {
        // Act
        long actual = MathUtilities.maximum(values);
        // Assert
        assertEquals(expected, actual, () -> "Failed for case: " + description + " – input: " + java.util.Arrays.toString(values));
    }
}
