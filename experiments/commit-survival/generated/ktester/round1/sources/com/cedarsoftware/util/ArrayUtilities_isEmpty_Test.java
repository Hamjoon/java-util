package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_isEmpty_Test {

    /**
     * Simple user‑defined class for the “non‑array object” test case.
     */
    private static class MyClass {
    }

    private static Stream<Arguments> provideArraysForIsEmpty() {
        return Stream.of(// empty primitive arrays
        Arguments.of(new byte[0], true), Arguments.of(new char[0], true), Arguments.of(new boolean[0], true), Arguments.of(new double[0], true), // empty object wrapper array
        Arguments.of(new Integer[0], true), // non‑empty primitive arrays
        Arguments.of(new int[5], false), Arguments.of(new int[] { 1, 2, 3 }, false), // object array with null elements (length > 0)
        Arguments.of(new Integer[] { null, null }, false), // multidimensional arrays
        // first dimension 0 → empty
        Arguments.of(new int[0][5], true), // first dimension 2 → non‑empty (inner arrays length 0)
        Arguments.of(new int[2][0], false), // first dimension 0 → empty
        Arguments.of(new String[0][3], true), // first dimension 1 → non‑empty
        Arguments.of(new Object[1][1], false), // reflection‑created arrays
        Arguments.of(Array.newInstance(int.class, 0), true), Arguments.of(Array.newInstance(String.class, 3), false));
    }

//     private static Stream<Arguments> provideNonArrayObjects() {
//         return Stream.of(// collection
//         Arguments.of(new ArrayList<>()), // map
//         Arguments.of(new HashMap<>()), // plain String
//         Arguments.of("just a string"), // boxed primitive
//         Arguments.of(Integer.valueOf(42)), // boxed primitive
//         Arguments.of(Double.valueOf(3.14)), // regular object
//         Arguments.of(new Date()), // user‑defined class
//         Arguments.of(new MyClass()), // enum constant
//         Arguments.of(MyEnum.VALUE));
//     }

    /**
     * Provides a readable description for debugging failures.
     */
    private static String describe(Object obj) {
        if (obj == null) {
            return "null";
        }
        Class<?> c = obj.getClass();
        if (c.isArray()) {
            int length = Array.getLength(obj);
            return c.getComponentType().getSimpleName() + "[" + length + (c.getComponentType().isArray() ? "][...]" : "]");
        }
        return obj.toString();
    }

    @Test
    @DisplayName("isEmpty(null) should return true")
    void testIsEmpty_Null_ReturnsTrue() {
        assertTrue(ArrayUtilities.isEmpty(null), "Calling isEmpty with a null reference must be considered empty");
    }

    @Test
    @DisplayName("isEmpty(empty Object[]) should return true")
    void testIsEmpty_EmptyObjectArray_ReturnsTrue() {
        Object[] empty = new Object[0];
        assertTrue(ArrayUtilities.isEmpty(empty), "An empty Object array must be reported as empty");
    }

    @Test
    @DisplayName("isEmpty(empty primitive int[]) should return true")
    void testIsEmpty_EmptyIntArray_ReturnsTrue() {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty), "An empty primitive int array must be reported as empty");
    }

    @Test
    @DisplayName("isEmpty(non‑empty Object[]) should return false")
    void testIsEmpty_NonEmptyObjectArray_ReturnsFalse() {
        String[] data = { "a", "b", "c" };
        assertFalse(ArrayUtilities.isEmpty(data), "A non‑empty Object array must not be reported as empty");
    }

    @Test
    @DisplayName("isEmpty(non‑empty primitive double[]) should return false")
    void testIsEmpty_NonEmptyPrimitiveArray_ReturnsFalse() {
        double[] data = { 0.0, 1.1, 2.2 };
        assertFalse(ArrayUtilities.isEmpty(data), "A non‑empty primitive double array must not be reported as empty");
    }

    @Test
    @DisplayName("isEmpty(array with length 1) should return false")
    void testIsEmpty_SingleElementArray_ReturnsFalse() {
        char[] single = { 'x' };
        assertFalse(ArrayUtilities.isEmpty(single), "An array containing a single element must not be reported as empty");
    }

    @ParameterizedTest(name = "{index}: isEmpty({0}) → {1}")
    @MethodSource("provideArraysForIsEmpty")
    void testIsEmpty_VariousArrays(Object array, boolean expected) {
        assertEquals(expected, ArrayUtilities.isEmpty(array), () -> "isEmpty should return " + expected + " for array: " + describe(array));
    }

    @ParameterizedTest(name = "{index}: isEmpty({0}) throws IllegalArgumentException")
    @MethodSource("provideNonArrayObjects")
    void testIsEmpty_NonArrayObjects_ThrowIllegalArgumentException(Object nonArray) {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.isEmpty(nonArray), () -> "Calling isEmpty with a non‑array object should throw IllegalArgumentException");
    }
}