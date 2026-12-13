package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_Test {

    /**
     * Supplies successful test cases extracted from the JSON specification.
     */
    private static Stream<Arguments> provideMaximumLongSuccessCases() {
        return Stream.of(// --- Maximum Long Array - Single Element ---
        Arguments.of(new long[] { 5L }, 5L, "Array contains a single positive long; method should return that element."), Arguments.of(new long[] { -42L }, -42L, "Array contains a single negative long; method should return that element."), // --- Maximum Long Array - Multiple Elements ---
        Arguments.of(new long[] { 3L, 9L, -2L, 7L }, 9L, "Mixed positive and negative numbers; the maximum (9) is in the middle of the array."), Arguments.of(new long[] { -10L, -5L, -20L }, -5L, "All values are negative; the least negative (-5) should be returned."), Arguments.of(new long[] { 0L, Long.MAX_VALUE, 12345L }, Long.MAX_VALUE, "Array contains Long.MAX_VALUE; it must be identified as the maximum."), Arguments.of(new long[] { Long.MIN_VALUE, -1L, 0L }, 0L, "Array includes Long.MIN_VALUE together with larger values; method should ignore the minimum and return 0."), Arguments.of(new long[] { 4L, 4L, 2L }, 4L, "Duplicate maximum values; method should still return the correct maximum (4)."), // --- Maximum Long Array - Max at First Position ---
        Arguments.of(new long[] { Long.MAX_VALUE, 123L, -456L, 0L, -999L }, Long.MAX_VALUE, "Maximum value (Long.MAX_VALUE) is at the first index; method should correctly return it."), // --- Maximum Long Array - Max at Last Position ---
        Arguments.of(new long[] { -1000L, -500L, -200L, -1L, Long.MAX_VALUE }, Long.MAX_VALUE, "Maximum value (Long.MAX_VALUE) is at the last index; method should correctly return it."), // --- Maximum Long Array - All Same Values ---
        Arguments.of(new long[] { 42L, 42L, 42L, 42L }, 42L, "All elements are identical; method should return that common value."), Arguments.of(new long[] { -7L, -7L, -7L }, -7L, "All elements are identical negative numbers; method should return that common value."), // --- Maximum Long Array - Single Element Long.MIN_VALUE ---
        Arguments.of(new long[] { Long.MIN_VALUE }, Long.MIN_VALUE, "Array contains only Long.MIN_VALUE; method should return that element."), // --- Maximum Long Array - Single Element Long.MAX_VALUE ---
        Arguments.of(new long[] { Long.MAX_VALUE }, Long.MAX_VALUE, "Array contains only Long.MAX_VALUE; method should return that element."), // --- Maximum Long Array - Large Random Array ---
        Arguments.of(new long[] { 12L, -34L, 56L, 78L, -90L, 1_234_567_890_123L, -9_876_543_210L, 0L, 999_999_999_999_999_999L, -999_999_999_999_999_999L, 42L, 7L, 13L, 21L, 34L, 55L, 89L, 144L, 233L, 377L, 610L, 987L, 1_597L, 2_584L, 4_181L, 6_765L, 10_946L, 17_711L, 28_657L, 46_368L, 75_025L, 121_393L, 196_418L, 317_811L, 514_229L, 832_040L, 1_346_269L, 2_178_309L, 3_524_578L, 5_702_887L, Long.MAX_VALUE, Long.MIN_VALUE, 12_345L, -67_890L }, Long.MAX_VALUE, "A large array with a mixture of positive, negative, and extreme values; the expected maximum is Long.MAX_VALUE."));
    }

    /**
     * Supplies exceptional test cases extracted from the JSON specification.
     */
    private static Stream<Arguments> provideMaximumLongExceptionCases() {
        return Stream.of(// --- Maximum Long Array - Edge Cases / Exceptions (empty array) ---
        Arguments.of(new long[] {}, ArrayIndexOutOfBoundsException.class, "Empty array; method attempts to read values[0] and must throw ArrayIndexOutOfBoundsException."), // --- Maximum Long Array - Null Input ---
        Arguments.of(null, NullPointerException.class, "Passing a null array reference should result in a NullPointerException."));
    }

    @Test
    void maximum_WithIncreasingSequence_ReturnsLast() {
        long result = MathUtilities.maximum(1L, 2L, 3L, 4L, 5L);
        assertEquals(5L, result, "Maximum of an increasing sequence should be the last element");
    }

    @Test
    void maximum_WithDecreasingSequence_ReturnsFirst() {
        long result = MathUtilities.maximum(5L, 4L, 3L, 2L, 1L);
        assertEquals(5L, result, "Maximum of a decreasing sequence should be the first element");
    }

    @Test
    void maximum_WithMixedPositiveAndNegative_ReturnsLargestPositive() {
        long result = MathUtilities.maximum(-10L, 0L, 7L, -3L, 4L);
        assertEquals(7L, result, "Maximum should be the greatest positive value");
    }

    @Test
    void maximum_WithAllNegativeValues_ReturnsLeastNegative() {
        long result = MathUtilities.maximum(-20L, -5L, -100L, -1L);
        assertEquals(-1L, result, "Maximum of all‑negative numbers should be the one closest to zero");
    }

    @Test
    void maximum_WithSingleElement_ReturnsThatElement() {
        long result = MathUtilities.maximum(42L);
        assertEquals(42L, result, "Maximum of a single‑element array should be that element");
    }

    @Test
    void maximum_WithIdenticalValues_ReturnsThatValue() {
        long result = MathUtilities.maximum(7L, 7L, 7L, 7L);
        assertEquals(7L, result, "Maximum of identical values should be the value itself");
    }

    @Test
    void maximum_WithArrayArgument_ReturnsCorrectMaximum() {
        long[] values = { 45L, -13L, 123_213_123L, 0L, Long.MAX_VALUE, Long.MIN_VALUE };
        long result = MathUtilities.maximum(values);
        assertEquals(Long.MAX_VALUE, result, "Maximum should correctly handle a mixed array including extremes");
    }

    @Test
    void maximum_WithZeroAndNegativeValues_ReturnsZero() {
        long result = MathUtilities.maximum(0L, -1L, -2L, -3L);
        assertEquals(0L, result, "Zero should be returned when it is the greatest value");
    }

    @Test
    void maximum_WithLongMinAndMax_ReturnsLongMax() {
        long result = MathUtilities.maximum(Long.MIN_VALUE, Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, result, "Maximum should correctly return Long.MAX_VALUE when paired with Long.MIN_VALUE");
    }

    /**
     * Covers all groups that expect a concrete {@code long} result.
     * The test data is supplied by {@link #provideMaximumLongSuccessCases()}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMaximumLongSuccessCases")
    void maximum_ReturnsExpectedValue(long[] values, long expected, String description) {
        // Act
        long actual = MathUtilities.maximum(values);
        // Assert
        assertEquals(expected, actual, () -> String.format("Failed case: %s – expected %d but got %d", description, expected, actual));
    }

    /**
     * Verifies that the method throws the expected exception for invalid inputs.
     * Data supplied by {@link #provideMaximumLongExceptionCases()}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMaximumLongExceptionCases")
    void maximum_ThrowsExpectedException(long[] values, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert
        assertThrows(expectedException, () -> MathUtilities.maximum(values), () -> String.format("Failed case: %s – expected exception %s", description, expectedException.getSimpleName()));
    }
}
