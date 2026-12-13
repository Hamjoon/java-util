package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_size_Test {

    /**
     * Simple user‑defined class for the “Custom Object Array” group.
     */
    private static final class MyClass {

        final int id;

        MyClass(int id) {
            this.id = id;
        }
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, 0));
    }

    static Stream<Arguments> emptyArraysProvider() {
        return Stream.of(Arguments.of(new Object[0], 0), Arguments.of(new int[0], 0), Arguments.of(new char[0], 0), Arguments.of(new byte[0], 0), Arguments.of(new short[0], 0), Arguments.of(new long[0], 0), Arguments.of(new float[0], 0), Arguments.of(new double[0], 0), Arguments.of(new boolean[0], 0));
    }

    static Stream<Arguments> nonEmptyArraysProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b", "c" }, 3), Arguments.of(new int[] { 5, 6, 7, 8 }, 4), Arguments.of(new byte[] { 1, 2, 3 }, 3), Arguments.of(new short[] { 5 }, 1), Arguments.of(new long[] { 10L, 20L, 30L, 40L }, 4), Arguments.of(new float[] { 1.0f, 2.5f }, 2), Arguments.of(new double[] { 0.0, -1.1, 3.14 }, 3), Arguments.of(new boolean[] { true, false, true }, 3));
    }

    static Stream<Arguments> multiDimensionalArraysProvider() {
        return Stream.of(Arguments.of(new int[2][3], 2), Arguments.of(new String[][] { { "x" }, { "y", "z" } }, 2), Arguments.of(new int[5][10], 5), Arguments.of(new int[2][3][4], 2), Arguments.of(new String[][][] { { { "a" } }, { { "b", "c" } } }, 2), // zero‑length first dimension
        Arguments.of(new int[0][5], 0));
    }

    static Stream<Arguments> wrapperArrayTypesProvider() {
        return Stream.of(Arguments.of(new Integer[] { 1, 2, 3, 4 }, 4), Arguments.of(new Boolean[] { true, false }, 2), Arguments.of(new Character[] { 'a', 'b', 'c' }, 3));
    }

    static Stream<Arguments> reflectionCreatedArraysProvider() {
        return Stream.of(Arguments.of(Array.newInstance(String.class, 7), 7), Arguments.of(Array.newInstance(int.class, 4), 4));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("not an array"), Arguments.of(new Object()));
    }

    @Test
    void size_nullArray_returnsZero() {
        assertEquals(0, ArrayUtilities.size(null), "size(null) should return 0");
    }

    @Test
    void size_emptyObjectArray_returnsZero() {
        Object[] empty = new Object[0];
        assertEquals(0, ArrayUtilities.size(empty), "size of an empty Object[] should be 0");
    }

    @Test
    void size_nonEmptyObjectArray_returnsLength() {
        String[] strings = new String[] { "a", "b", "c" };
        assertEquals(3, ArrayUtilities.size(strings), "size should match the actual length of the array");
    }

    @Test
    void size_primitiveByteArray_returnsLength() {
        byte[] bytes = new byte[] { 1, 2, 3, 4 };
        assertEquals(4, ArrayUtilities.size(bytes), "size should correctly handle primitive byte[]");
    }

    @Test
    void size_primitiveIntArray_returnsLength() {
        int[] ints = new int[] { 10, 20 };
        assertEquals(2, ArrayUtilities.size(ints), "size should correctly handle primitive int[]");
    }

    @Test
    void size_multiDimensionalArray_returnsFirstDimensionLength() {
        int[][] matrix = new int[5][10];
        assertEquals(5, ArrayUtilities.size(matrix), "size on a multi‑dimensional array returns the length of the first dimension");
    }

    @Test
    void size_arrayOfPrimitivesWrappedInObject_returnsLength() {
        // Array.getLength works on any array object, even if the reference type is Object
        Object objArray = new double[] { 0.1, 0.2, 0.3 };
        assertEquals(3, ArrayUtilities.size(objArray), "size should work when the array is referenced as Object");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size(null) => {1}")
    @MethodSource("nullInputProvider")
    void size_nullInput_returnsZero(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "size(null) should return 0");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size({0}) => {1}")
    @MethodSource("emptyArraysProvider")
    void size_emptyArrays_returnsZero(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "Empty arrays should have size 0");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size({0}) => {1}")
    @MethodSource("nonEmptyArraysProvider")
    void size_nonEmptyArrays_returnsLength(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "Non‑empty arrays should report their length");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size({0}) => {1}")
    @MethodSource("multiDimensionalArraysProvider")
    void size_multiDimensionalArrays_returnsFirstDimensionLength(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "size on a multi‑dimensional array returns the length of the first dimension");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size({0}) => {1}")
    @MethodSource("wrapperArrayTypesProvider")
    void size_wrapperArrayTypes_returnsLength(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "Wrapper array types should report correct length");
    }

    // -----------------------------------------------------------------
    @Test
    void size_customObjectArray_returnsLength() {
        MyClass[] array = new MyClass[] { new MyClass(1), new MyClass(2), new MyClass(3) };
        assertEquals(3, ArrayUtilities.size(array), "Array of user‑defined objects should return the correct size");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size(reflection array) => {1}")
    @MethodSource("reflectionCreatedArraysProvider")
    void size_reflectionCreatedArrays_returnsLength(Object array, int expected) {
        assertEquals(expected, ArrayUtilities.size(array), "Arrays created via reflection should report correct length");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] size({0}) throws IllegalArgumentException")
    @MethodSource("invalidInputProvider")
    void size_invalidInput_throwsIllegalArgumentException(Object nonArray) {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.size(nonArray), "Calling size() with a non‑array should throw IllegalArgumentException");
    }
}
