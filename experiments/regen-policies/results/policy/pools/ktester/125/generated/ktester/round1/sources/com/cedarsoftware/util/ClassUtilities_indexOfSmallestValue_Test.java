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
class ClassUtilities_indexOfSmallestValue_Test {

    static Stream<Arguments> nullOrEmptyArrayProvider() {
        return Stream.of(Arguments.of(null, -1), Arguments.of(new int[0], -1));
    }

    static Stream<Arguments> allPositiveValuesProvider() {
        return Stream.of(Arguments.of(new int[] { 5, 3, 9, 1, 7 }, 3), Arguments.of(new int[] { 0, 2, 4, 6 }, 0));
    }

    static Stream<Arguments> mixedPositiveAndNegativeProvider() {
        return Stream.of(Arguments.of(new int[] { -5, -2, 3, -1, 2 }, 2), Arguments.of(new int[] { -10, -3, -1, -7 }, -1));
    }

    static Stream<Arguments> duplicateSmallestValuesProvider() {
        return Stream.of(Arguments.of(new int[] { 4, 2, 2, 5, 2 }, 1));
    }

    static Stream<Arguments> edgeIntegerValuesProvider() {
        return Stream.of(Arguments.of(new int[] { 2147483647, 100, 200 }, 1), Arguments.of(new int[] { 2147483646, 2147483647 }, 0));
    }

    static Stream<Arguments> singleElementArrayProvider() {
        return Stream.of(Arguments.of(new int[] { 5 }, 0), Arguments.of(new int[] { 0 }, 0), Arguments.of(new int[] { -5 }, -1), Arguments.of(new int[] { 2147483647 }, -1), Arguments.of(new int[] { -2147483648 }, -1));
    }

    static Stream<Arguments> boundaryValueMinusOneProvider() {
        return Stream.of(Arguments.of(new int[] { -1, 2, 3 }, 1), Arguments.of(new int[] { -1 }, -1));
    }

    static Stream<Arguments> allMaxValueElementsProvider() {
        return Stream.of(Arguments.of(new int[] { 2147483647, 2147483647 }, -1));
    }

    static Stream<Arguments> firstElementIsSmallestProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 5, 3, 7 }, 0));
    }

    static Stream<Arguments> smallestAtEndProvider() {
        return Stream.of(Arguments.of(new int[] { 10, 20, 30, 40, 5 }, 4));
    }

    static Stream<Arguments> zeroAndDuplicatesProvider() {
        return Stream.of(Arguments.of(new int[] { 0, 0, 5 }, 0), Arguments.of(new int[] { -2, 0, -3, 4 }, 1));
    }

    static Stream<Arguments> largeRandomArrayProvider() {
        return Stream.of(Arguments.of(new int[] { 15, 3, 27, 8, 3, 19, 2, 14, 2, 9 }, 6));
    }

    @Test
    @DisplayName("null array returns -1")
    void testNullArray() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null), "Method should return -1 for a null array");
    }

    @Test
    @DisplayName("empty array returns -1")
    void testEmptyArray() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]), "Method should return -1 for an empty array");
    }

    @Test
    @DisplayName("array with only negative values returns -1")
    void testAllNegativeValues() {
        int[] data = { -5, -10, -1, -100 };
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(data), "Method should ignore negative numbers and return -1 when none are non‑negative");
    }

    @Test
    @DisplayName("single positive element returns index 0")
    void testSinglePositiveElement() {
        int[] data = { 42 };
        assertEquals(0, ClassUtilities.indexOfSmallestValue(data), "Single positive element should be identified as the smallest");
    }

    @Test
    @DisplayName("array with mixed values returns index of smallest non‑negative")
    void testMixedValues() {
        int[] data = { 7, 3, 9, 2, 5 };
        assertEquals(3, ClassUtilities.indexOfSmallestValue(data), "Index 3 (value 2) is the smallest non‑negative value");
    }

    @Test
    @DisplayName("array containing zero returns its index as smallest")
    void testArrayContainingZero() {
        int[] data = { 10, 0, 5, 0, 3 };
        // The first zero is at index 1, which should be returned.
        assertEquals(1, ClassUtilities.indexOfSmallestValue(data), "Zero is the smallest non‑negative value; the first occurrence should be returned");
    }

    @Test
    @DisplayName("duplicate smallest values – first occurrence is returned")
    void testDuplicateSmallestValues() {
        int[] data = { 4, 2, 2, 7, 2 };
        assertEquals(1, ClassUtilities.indexOfSmallestValue(data), "When the smallest value appears multiple times, the first index should be returned");
    }

    @Test
    @DisplayName("array with large values does not overflow")
    void testLargeValues() {
        int[] data = { Integer.MAX_VALUE, 1000, 500, Integer.MAX_VALUE - 1 };
        assertEquals(2, ClassUtilities.indexOfSmallestValue(data), "Method should correctly identify the smallest value even with large integers");
    }

    @Test
    @DisplayName("method does not modify the original array")
    void testArrayIsUnchanged() {
        int[] original = { 8, 3, 6 };
        int[] copy = original.clone();
        ClassUtilities.indexOfSmallestValue(original);
        assertArrayEquals(copy, original, "The input array must remain unchanged after the call");
    }

    /**
     * Group: NullOrEmptyArray
     * Verifies that {@code null} and empty arrays return {@code -1}.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("nullOrEmptyArrayProvider")
    @DisplayName("Null or empty array returns -1")
    void testNullOrEmptyArray(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Method should return -1 for null or empty arrays");
    }

    /**
     * Group: AllPositiveValues
     * All elements are non‑negative; the smallest value's index is expected.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("allPositiveValuesProvider")
    @DisplayName("All positive values – smallest index")
    void testAllPositiveValues(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Should return index of the smallest non‑negative value");
    }

    /**
     * Group: MixedPositiveAndNegative
     * Mix of negative and non‑negative numbers; negatives are ignored.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("mixedPositiveAndNegativeProvider")
    @DisplayName("Mixed positive and negative values")
    void testMixedPositiveAndNegative(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Negatives must be ignored; smallest non‑negative index expected");
    }

    /**
     * Group: EdgeIntegerValues
     * Tests behaviour around {@code Integer.MAX_VALUE} and other large numbers.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("edgeIntegerValuesProvider")
    @DisplayName("Edge integer values")
    void testEdgeIntegerValues(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Method must correctly handle large integer values");
    }

    /**
     * Group: SingleElementArray
     * Various single‑element scenarios, including negative, zero, and MAX_VALUE.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("singleElementArrayProvider")
    @DisplayName("Single element arrays")
    void testSingleElementArray(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Single element handling must match specification");
    }

    /**
     * Group: BoundaryValueMinusOne
     * Values equal to {@code -1} are excluded; values greater than {@code -1} are considered.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("boundaryValueMinusOneProvider")
    @DisplayName("Boundary value -1 handling")
    void testBoundaryValueMinusOne(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Values equal to -1 must be ignored");
    }

    /**
     * Group: AllMaxValueElements
     * All elements equal {@code Integer.MAX_VALUE} – none are < initial {@code minValue}.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("allMaxValueElementsProvider")
    @DisplayName("All elements are Integer.MAX_VALUE")
    void testAllMaxValueElements(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "When every element equals Integer.MAX_VALUE, result should be -1");
    }

    /**
     * Group: FirstElementIsSmallest
     * Smallest value is at the first position.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("firstElementIsSmallestProvider")
    @DisplayName("First element is the smallest")
    void testFirstElementIsSmallest(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Method should return 0 when the first element is the smallest");
    }

    /**
     * Group: SmallestAtEnd
     * Smallest value appears at the last index.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("smallestAtEndProvider")
    @DisplayName("Smallest value at the end of the array")
    void testSmallestAtEnd(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Method must correctly locate the smallest element at the last position");
    }

    /**
     * Group: ZeroAndDuplicates
     * Zero is the smallest non‑negative value; verify first occurrence is returned.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("zeroAndDuplicatesProvider")
    @DisplayName("Zero values and duplicates")
    void testZeroAndDuplicates(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "Zero should be treated as the smallest non‑negative value");
    }

    /**
     * Group: LargeRandomArray
     * Larger array with duplicate smallest values – first occurrence expected.
     */
    @ParameterizedTest(name = "{index} ⇒ array={0}, expected={1}")
    @MethodSource("largeRandomArrayProvider")
    @DisplayName("Large random array with duplicates")
    void testLargeRandomArray(int[] array, int expected) {
        assertEquals(expected, ClassUtilities.indexOfSmallestValue(array), "First index of the smallest value must be returned even in larger arrays");
    }
}
