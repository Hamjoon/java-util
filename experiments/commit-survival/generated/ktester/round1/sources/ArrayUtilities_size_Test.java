package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Array;
import java.util.stream.Stream;

class ArrayUtilities_size_Test {

    private static Stream<Arguments> provideArraysForSize() {
        return Stream.of(// primitive arrays
        Arguments.of(5, new byte[5]), Arguments.of(0, new char[0]), Arguments.of(4, new double[] { 1.0, 2.5, -3.3, 4.4 }), Arguments.of(3, new boolean[] { true, false, true }), Arguments.of(1, new long[1]), Arguments.of(2, new short[2]), Arguments.of(10, new float[10]), // object wrapper arrays
        Arguments.of(5, new Integer[] { 1, 2, 3, 4, 5 }), Arguments.of(2, new Object[] { null, null }), Arguments.of(0, new int[0]), Arguments.of(1, new int[1]), // multi‑dimensional primitive array
        Arguments.of(2, new int[][] { { 1, 2 }, { 3, 4, 5 } }), // single‑element object array
        Arguments.of(1, new String[] { "a" }), // predefined constants
        Arguments.of(0, ArrayUtilities.EMPTY_OBJECT_ARRAY), Arguments.of(0, ArrayUtilities.EMPTY_BYTE_ARRAY), // array of Class objects
        Arguments.of(2, new Class[] { String.class, Integer.class }), // Boolean wrapper array
        Arguments.of(4, new Boolean[] { true, false, true, false }), // large object array
        Arguments.of(1000, new Object[1000]));
    }

    private static Stream<Arguments> provideNonArrayObjects() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of(java.util.List.of("a", "b")), Arguments.of("not an array"));
    }

    @Test
    @DisplayName("size(null) should return 0")
    void size_nullArray_returnsZero() {
        // given
        Object array = null;
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(0, result, "size(null) must be 0");
    }

    @Test
    @DisplayName("size(empty Object[] ) should return 0")
    void size_emptyObjectArray_returnsZero() {
        // given
        Object[] array = new Object[0];
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("size(non‑empty Object[] ) should return correct length")
    void size_objectArray_returnsLength() {
        // given
        String[] array = { "a", "b", "c" };
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(3, result);
    }

    @Test
    @DisplayName("size(primitive int[] ) should return correct length")
    void size_primitiveIntArray_returnsLength() {
        // given
        int[] array = { 1, 2, 3, 4, 5 };
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(5, result);
    }

    @Test
    @DisplayName("size(primitive byte[] ) should return correct length")
    void size_primitiveByteArray_returnsLength() {
        // given
        // all zeros by default
        byte[] array = new byte[7];
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(7, result);
    }

    @Test
    @DisplayName("size(multi‑dimensional array) should return length of first dimension")
    void size_multiDimensionalArray_returnsFirstDimensionLength() {
        // given
        // 4 rows, each of length 10
        int[][] array = new int[4][10];
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(4, result);
    }

    @Test
    @DisplayName("size(array of primitives wrapped as Object) should return correct length")
    void size_objectWrappedPrimitiveArray_returnsLength() {
        // given
        Object array = new double[] { 0.1, 0.2, 0.3 };
        // when
        int result = ArrayUtilities.size(array);
        // then
        assertEquals(3, result);
    }

    @ParameterizedTest(name = "{index}: size({1}) = {0}")
    @MethodSource("provideArraysForSize")
    @DisplayName("size(array) returns expected length for many array types")
    void size_variousArrays_returnsExpectedLength(int expectedLength, Object array) {
        // when
        int actual = ArrayUtilities.size(array);
        // then
        assertEquals(expectedLength, actual, () -> "Expected size " + expectedLength + " but got " + actual + " for array of type " + (array == null ? "null" : array.getClass()));
    }

    @ParameterizedTest(name = "{index}: size({0}) throws IllegalArgumentException")
    @MethodSource("provideNonArrayObjects")
    @DisplayName("size(non‑array) throws IllegalArgumentException")
    void size_nonArrayInputs_throwsIllegalArgumentException(Object nonArray) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.size(nonArray), () -> "Expected IllegalArgumentException for input: " + nonArray);
    }

    @Test
    @DisplayName("size(null) returns 0 – double check via reflection path")
    void size_nullViaReflection_returnsZero() {
        // This test mirrors the first one but emphasizes that Array.getLength
        // is never invoked when the argument is null.
        assertEquals(0, ArrayUtilities.size(null));
    }
}
