package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_size_Test {

    static class DummyPojo {

        int id;

        DummyPojo(int id) {
            this.id = id;
        }
    }

    static Stream<Arguments> nullInputProvider() {
        // Only one case: null → 0
        return Stream.of(Arguments.of(null, 0));
    }

    static Stream<Arguments> primitiveArraysProvider() {
        // int[] {1,2,3}
        int[] intArray = new int[] { 1, 2, 3 };
        // empty byte[]
        byte[] emptyByte = new byte[0];
        // char[] {'a','b','c','d','e'}
        char[] charArray = new char[] { 'a', 'b', 'c', 'd', 'e' };
        return Stream.of(Arguments.of("An int[] with three elements should return size 3.", intArray, 3), Arguments.of("An empty byte[] should return size 0.", emptyByte, 0), Arguments.of("A char[] of length 5 should return size 5.", charArray, 5));
    }

    static Stream<Arguments> objectArraysProvider() {
        // String[] {"foo","bar"}
        String[] strings = new String[] { "foo", "bar" };
        // DummyPojo[] of length 4
        DummyPojo[] pojos = new DummyPojo[] { new DummyPojo(1), new DummyPojo(2), new DummyPojo(3), new DummyPojo(4) };
        return Stream.of(Arguments.of("A String[] with two elements should return size 2.", strings, 2), Arguments.of("An array of a custom POJO (4 instances) should return size 4.", pojos, 4));
    }

    static Stream<Arguments> multiDimensionalArraysProvider() {
        // int[][] {{1,2,3},{4,5,6}} -> outer length 2
        int[][] twoRows = new int[][] { { 1, 2, 3 }, { 4, 5, 6 } };
        // Object[][] empty outer array
        Object[][] emptyOuter = new Object[0][];
        return Stream.of(Arguments.of("A two‑dimensional int[][] with two rows should return size 2.", twoRows, 2), Arguments.of("An empty Object[][] (outer array length 0) should return size 0.", emptyOuter, 0));
    }

    static Stream<Arguments> nonArrayInputProvider() {
        // Plain String
        String notArray1 = "not an array";
        // List<Integer> (not an array)
        java.util.List<Integer> notArray2 = java.util.List.of(1, 2, 3);
        return Stream.of(Arguments.of("Passing a plain String should cause IllegalArgumentException because the argument is not an array.", notArray1), Arguments.of("Passing a List<Integer> (not an array) should throw IllegalArgumentException.", notArray2));
    }

    @Test
    void sizeReturnsZeroForNullArray() {
        assertEquals(0, ArrayUtilities.size(null), "size(null) should return 0");
    }

    @Test
    void sizeReturnsZeroForEmptyPrimitiveArray() {
        byte[] emptyByteArray = new byte[0];
        assertEquals(0, ArrayUtilities.size(emptyByteArray), "size(empty byte[]) should return 0");
        int[] emptyIntArray = new int[0];
        assertEquals(0, ArrayUtilities.size(emptyIntArray), "size(empty int[]) should return 0");
    }

    @Test
    void sizeReturnsCorrectLengthForNonEmptyPrimitiveArray() {
        char[] chars = new char[] { 'a', 'b', 'c' };
        assertEquals(3, ArrayUtilities.size(chars), "size(char[3]) should return 3");
        double[] doubles = new double[] { 1.0, 2.0 };
        assertEquals(2, ArrayUtilities.size(doubles), "size(double[2]) should return 2");
    }

    @Test
    void sizeReturnsZeroForEmptyObjectArray() {
        String[] empty = new String[0];
        assertEquals(0, ArrayUtilities.size(empty), "size(empty Object[]) should return 0");
    }

    @Test
    void sizeReturnsCorrectLengthForObjectArray() {
        String[] strings = new String[] { "foo", "bar", "baz", "qux" };
        assertEquals(4, ArrayUtilities.size(strings), "size(Object[4]) should return 4");
    }

    @Test
    void sizeWorksForMultidimensionalArrays() {
        int[][] matrix = new int[5][10];
        // The size of a multidimensional array is the length of the first dimension.
        assertEquals(5, ArrayUtilities.size(matrix), "size(int[5][10]) should return 5");
        String[][][] cube = new String[2][3][4];
        assertEquals(2, ArrayUtilities.size(cube), "size(String[2][3][4]) should return 2");
    }

    @Test
    void sizeDoesNotModifyInputArray() {
        // Verify that calling size does not change the array reference or its contents.
        Integer[] original = new Integer[] { 1, 2, 3 };
        int length = ArrayUtilities.size(original);
        assertEquals(3, length);
        assertArrayEquals(new Integer[] { 1, 2, 3 }, original, "Array contents must remain unchanged after size() call");
    }

    /**
     * -------------------- Null Input --------------------
     */
    @ParameterizedTest(name = "{index}: size(null) → {1}")
    @MethodSource("nullInputProvider")
    void size_NullInput(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array));
    }

    /**
     * -------------------- Primitive Arrays --------------------
     */
    @ParameterizedTest(name = "{index}: size({0}) → {2}")
    @MethodSource("primitiveArraysProvider")
    void size_PrimitiveArrays(String description, Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), description);
    }

    /**
     * -------------------- Object Arrays --------------------
     */
    @ParameterizedTest(name = "{index}: size({0}) → {2}")
    @MethodSource("objectArraysProvider")
    void size_ObjectArrays(String description, Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), description);
    }

    /**
     * -------------------- Multi‑Dimensional Arrays --------------------
     */
    @ParameterizedTest(name = "{index}: size({0}) → {2}")
    @MethodSource("multiDimensionalArraysProvider")
    void size_MultiDimensionalArrays(String description, Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), description);
    }

    /**
     * -------------------- Non‑Array Input (exception) --------------------
     */
    @ParameterizedTest(name = "{index}: size({0}) throws IllegalArgumentException")
    @MethodSource("nonArrayInputProvider")
    void size_NonArrayInput_Throws(String description, Object notArray) {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.size(notArray), description);
    }

    /**
     * -------------------- Large Array --------------------
     */
    @Test
    void size_LargeArray() {
        // Build an int[100] containing 0..99
        int[] large = new int[100];
        for (int i = 0; i < large.length; i++) {
            large[i] = i;
        }
        assertEquals(100, ArrayUtilities.size(large), "An int[] with 100 elements should correctly return size 100, testing performance on a larger array.");
    }
}
