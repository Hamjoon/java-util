package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_Test {

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(new long[] { 5L }, 5L), Arguments.of(new long[] { 9223372036854775807L }, 9223372036854775807L));
    }

    static Stream<Arguments> multiplePositiveProvider() {
        return Stream.of(Arguments.of(new long[] { 10L, 20L, 5L, 15L }, 5L), Arguments.of(new long[] { 345L, -12L, 0L, 999999999L, -2147483648L, 123456789L, -9223372036854775807L, 42L, 17L, -999L, 500L, -500L, 2147483647L, -1L, 1L, 2L, -2L, 3L, -3L, 4L, -4L, 5L, -5L, 6L, -6L, 7L, -7L, 8L, -8L, 9L, -9L, 10L, -10L }, -9223372036854775807L));
    }

    static Stream<Arguments> allNegativeProvider() {
        return Stream.of(Arguments.of(new long[] { -10L, -20L, -5L, -15L }, -20L), Arguments.of(new long[] { -3L, -10L, -1L, -7L }, -10L));
    }

    static Stream<Arguments> mixedExtremeProvider() {
        return Stream.of(Arguments.of(new long[] { 0L, -1L, 1L, 9223372036854775807L, -9223372036854775808L }, -9223372036854775808L), Arguments.of(new long[] { 12345L, -6789L, 9223372036854775807L, 0L, 42L }, -6789L));
    }

    static Stream<Arguments> duplicateValuesProvider() {
        return Stream.of(Arguments.of(new long[] { 7L, 7L, 7L }, 7L));
    }

    /**
     * Generates a long array of the requested size filled with a deterministic
     * pattern and inserts {@link Long#MIN_VALUE} at a known position.
     *
     * @param size the desired array length (must be ≥ 1)
     * @return a long[] containing {@code size} elements
     */
    private static long[] generateLargeArray(int size) {
        long[] arr = new long[size];
        // Fill with a simple increasing pattern; ensure we stay within long range.
        for (int i = 0; i < size; i++) {
            // 0, 1000, 2000, ...
            arr[i] = i * 1000L;
        }
        // Insert the extreme minimum at a deterministic index.
        arr[size / 2] = Long.MIN_VALUE;
        return arr;
    }

    @Test
    @DisplayName("minimum with a single element returns that element")
    void minimum_SingleElement() {
        long[] values = new long[] { 5L };
        long expected = 5L;
        long result = MathUtilities.minimum(values);
        assertEquals(expected, result, "The minimum of a single‑element array should be the element itself");
    }

    @Test
    @DisplayName("minimum with multiple positive numbers")
    void minimum_MultiplePositive() {
        long result = MathUtilities.minimum(10L, 5L, 20L, 7L);
        assertEquals(5L, result, "Should return the smallest positive value");
    }

    @Test
    @DisplayName("minimum with negative numbers")
    void minimum_NegativeNumbers() {
        long result = MathUtilities.minimum(-3L, -10L, -1L, -7L);
        assertEquals(-10L, result, "Should return the most negative (smallest) value");
    }

    @Test
    @DisplayName("minimum when the smallest value is at the first position")
    void minimum_SmallestAtStart() {
        long result = MathUtilities.minimum(-100L, 0L, 50L, 200L);
        assertEquals(-100L, result, "Should correctly identify the first element as the minimum");
    }

    @Test
    @DisplayName("minimum when the smallest value is at the last position")
    void minimum_SmallestAtEnd() {
        long result = MathUtilities.minimum(100L, 50L, 75L, -5L);
        assertEquals(-5L, result, "Should correctly identify the last element as the minimum");
    }

    @Test
    @DisplayName("minimum with Long.MIN_VALUE and Long.MAX_VALUE")
    void minimum_EdgeLongValues() {
        long result = MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MIN_VALUE, result, "Long.MIN_VALUE should be recognised as the minimum");
    }

    @Test
    @DisplayName("minimum with an empty array throws ArrayIndexOutOfBoundsException")
    void minimum_EmptyArray() {
        // Calling the var‑args version with no arguments is ambiguous (BigInteger/BigDecimal overloads).
        // Instead, pass an explicitly empty long array.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new long[0]), "Calling minimum with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    /**
     * All negative values – the most negative (smallest) value should be returned.
     */
    @ParameterizedTest(name = "[{index}] values={0} ⇒ expected={1}")
    @MethodSource("allNegativeProvider")
    void minimum_AllNegative(long[] values, long expected) {
        long result = MathUtilities.minimum(values);
        assertEquals(expected, result, "Should return the most negative (smallest) value");
    }

    /**
     * Mixed positive, zero and extreme values – Long.MIN_VALUE must be identified.
     */
    @ParameterizedTest(name = "[{index}] values={0} ⇒ expected={1}")
    @MethodSource("mixedExtremeProvider")
    void minimum_MixedExtreme(long[] values, long expected) {
        long result = MathUtilities.minimum(values);
        assertEquals(expected, result, "Array mixes zero, positive, negative and extreme bounds; Long.MIN_VALUE should be returned");
    }

    /**
     * Duplicate values – when all elements are identical the same value is returned.
     */
    @ParameterizedTest(name = "[{index}] values={0} ⇒ expected={1}")
    @MethodSource("duplicateValuesProvider")
    void minimum_DuplicateValues(long[] values, long expected) {
        long result = MathUtilities.minimum(values);
        assertEquals(expected, result, "All elements are identical; the method should return that common value");
    }

    /**
     * Large array (size 1000) – includes {@code Long.MIN_VALUE} to guarantee the
     * expected minimum.
     */
    @Test
    @DisplayName("minimum with a large (1000‑element) array")
    void minimum_LargeArray() {
        long[] large = generateLargeArray(1000);
        long result = MathUtilities.minimum(large);
        assertEquals(Long.MIN_VALUE, result, "The method must correctly identify Long.MIN_VALUE as the minimum in a large dataset");
    }

    /**
     * Two‑element array where the first element is the minimum.
     */
    @Test
    @DisplayName("minimum with two elements – first is minimum")
    void minimum_TwoElements_FirstIsMin() {
        long result = MathUtilities.minimum(-42L, 100L);
        assertEquals(-42L, result, "Array of two elements where the first element is the smallest");
    }

    /**
     * Two‑element array where the second element is the minimum.
     */
    @Test
    @DisplayName("minimum with two elements – second is minimum")
    void minimum_TwoElements_SecondIsMin() {
        long result = MathUtilities.minimum(999L, -999L);
        assertEquals(-999L, result, "Array of two elements where the second element is the smallest");
    }

    /**
     * All zeros – the result should be zero.
     */
    @Test
    @DisplayName("minimum with all zero values")
    void minimum_AllZeros() {
        long result = MathUtilities.minimum(0L, 0L, 0L, 0L, 0L);
        assertEquals(0L, result, "Array containing only zero values; the minimum should be zero");
    }

    /**
     * Integer range values represented as longs.
     */
    @Test
    @DisplayName("minimum with int‑range values as longs")
    void minimum_IntRangeAsLongs() {
        long result = MathUtilities.minimum(2147483647L, -2147483648L, 0L);
        assertEquals(-2147483648L, result, "Array uses typical int limits represented as longs");
    }

    /**
     * Multiple occurrences of the minimum value.
     */
    @Test
    @DisplayName("minimum with multiple occurrences of the smallest value")
    void minimum_MultipleOccurrences() {
        long result = MathUtilities.minimum(5L, -3L, 10L, -3L, 7L);
        assertEquals(-3L, result, "Array where the smallest value appears more than once");
    }

    /**
     * Null array – should throw {@link NullPointerException}.
     */
    @Test
    @DisplayName("minimum with a null array throws NullPointerException")
    void minimum_NullArray() {
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((long[]) null), "Calling minimum with a null argument should throw NullPointerException");
    }
}
