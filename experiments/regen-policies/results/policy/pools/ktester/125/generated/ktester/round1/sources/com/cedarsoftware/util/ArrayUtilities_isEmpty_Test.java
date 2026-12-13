package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_isEmpty_Test {

    /**
     * Dummy user‑defined class to test empty arrays of custom types.
     */
    private static class MyClass {
        // No fields required – existence of the class is enough.
    }

    /**
     * Provides array instances together with the expected boolean result.
     */
    static Stream<Arguments> booleanCases() {
        return Stream.of(// null (already covered, but kept for completeness)
        Arguments.of(null, true), // Empty arrays of various primitive and object types
        Arguments.of(new Object[0], true), Arguments.of(new byte[0], true), Arguments.of(new char[0], true), Arguments.of(new int[0], true), // Empty multidimensional array (first dimension length = 0)
        Arguments.of(new int[0][5], true), // Empty user‑defined type array
        Arguments.of(new MyClass[0], true), // Non‑empty primitive arrays
        Arguments.of(new int[] { 1, 2, 3 }, false), Arguments.of(new double[] { 0.0 }, false), // Non‑empty multidimensional array (first dimension > 0)
        Arguments.of(new int[2][3], false), // Non‑empty object array containing null elements (length matters)
        Arguments.of(new String[] { null, null }, false));
    }

    /**
     * Provides non‑array arguments that must cause {@link IllegalArgumentException}
     * when passed to {@code isEmpty}.
     */
    static Stream<Arguments> exceptionCases() {
        return Stream.of(// plain String
        Arguments.of("not an array"), // Integer wrapper
        Arguments.of(Integer.valueOf(5)), // Collection
        Arguments.of(new ArrayList<>()), // Class object
        Arguments.of(String.class), // Plain Object
        Arguments.of(new Object()));
    }

    /**
     * Generates a readable description of the supplied argument for
     * assertion messages. Handles {@code null} and arrays of primitive/object types.
     */
    private static String describe(Object obj) {
        if (obj == null) {
            return "null";
        }
        Class<?> clazz = obj.getClass();
        if (clazz.isArray()) {
            int length = java.lang.reflect.Array.getLength(obj);
            return clazz.getComponentType().getSimpleName() + "[" + length + "]";
        }
        return obj.toString();
    }

    @Test
    void isEmptyShouldReturnTrueForNull() {
        assertTrue(ArrayUtilities.isEmpty(null), "isEmpty(null) must be true");
    }

    @Test
    void isEmptyShouldReturnTrueForEmptyPrimitiveArray() {
        byte[] emptyByteArray = new byte[0];
        assertTrue(ArrayUtilities.isEmpty(emptyByteArray), "Empty byte[] should be reported as empty");
        int[] emptyIntArray = new int[0];
        assertTrue(ArrayUtilities.isEmpty(emptyIntArray), "Empty int[] should be reported as empty");
    }

    @Test
    void isEmptyShouldReturnTrueForEmptyObjectArray() {
        String[] emptyStringArray = new String[0];
        assertTrue(ArrayUtilities.isEmpty(emptyStringArray), "Empty Object[] should be reported as empty");
    }

    @Test
    void isEmptyShouldReturnFalseForNonEmptyPrimitiveArray() {
        byte[] byteArray = new byte[] { 1, 2, 3 };
        assertFalse(ArrayUtilities.isEmpty(byteArray), "Non‑empty byte[] should be reported as not empty");
        int[] intArray = new int[] { 42 };
        assertFalse(ArrayUtilities.isEmpty(intArray), "Non‑empty int[] should be reported as not empty");
    }

    @Test
    void isEmptyShouldReturnFalseForNonEmptyObjectArray() {
        String[] strings = new String[] { "foo", "bar" };
        assertFalse(ArrayUtilities.isEmpty(strings), "Non‑empty Object[] should be reported as not empty");
    }

    @Test
    void isEmptyShouldThrowIllegalArgumentExceptionWhenArgumentIsNotArray() {
        Object notAnArray = new Object();
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.isEmpty(notAnArray), "Calling isEmpty with a non‑array argument must throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] isEmpty({0}) => {1}")
    @MethodSource("booleanCases")
    void isEmptyShouldReturnExpectedBoolean(Object array, boolean expected) {
        if (expected) {
            assertTrue(ArrayUtilities.isEmpty(array), () -> "Expected isEmpty to return true for: " + describe(array));
        } else {
            assertFalse(ArrayUtilities.isEmpty(array), () -> "Expected isEmpty to return false for: " + describe(array));
        }
    }
}