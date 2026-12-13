package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_isEmpty_Test {

    /**
     * Provides a stream of arguments where the expected result is a boolean
     * (true = empty, false = not empty).
     */
//     private static Stream<Arguments> booleanResultProvider() {
//         return Stream.of(// null reference
//         Arguments.of(null, true, "null reference should be empty"), // empty arrays
//         Arguments.of(new Object[0], true, "empty Object[]"), Arguments.of(new int[0], true, "empty int[]"), Arguments.of(ArrayUtilities.EMPTY_BYTE_ARRAY, true, "EMPTY_BYTE_ARRAY constant"), Arguments.of(new String[0], true, "empty String[]"), Arguments.of(new boolean[0], true, "empty boolean[]"), Arguments.of(new double[0], true, "empty double[]"), Arguments.of(new char[0], true, "empty char[]"), Arguments.of(ArrayUtilities.EMPTY_CHARACTER_ARRAY, true, "EMPTY_CHARACTER_ARRAY constant"), Arguments.of(ArrayUtilities.EMPTY_CLASS_ARRAY, true, "EMPTY_CLASS_ARRAY constant"), Arguments.of(new int[0][5], true, "multi‑dimensional int[0][5] (first dimension 0)"), Arguments.of(new String[0][0], true, "String[0][0] (first dimension 0)"), Arguments.of(new MyEnum[0], true, "empty MyEnum[]"), // non‑empty arrays
//         Arguments.of(new Object[] { "a", "b" }, false, "Object[] length 2"), Arguments.of(new int[] { 1, 2, 3 }, false, "int[] length 3"), Arguments.of(new int[2][0], false, "int[2][0] (first dimension 2)"), Arguments.of(new int[2][3], false, "int[2][3] (first dimension 2)"), Arguments.of(new String[1][0], false, "String[1][0] (first dimension 1)"), Arguments.of(new MyEnum[] { MyEnum.A, MyEnum.B }, false, "MyEnum[] length 2"), Arguments.of(new Object[] { null, null }, false, "Object[] containing only nulls"));
//     }

    /**
     * Provides a stream of arguments where the method is expected to throw
     * {@link IllegalArgumentException} because the supplied argument is not an array.
     */
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("not an array", "String literal"), Arguments.of(new ArrayList<>(), "ArrayList instance"), Arguments.of(Integer.valueOf(5), "Integer instance"));
    }

    @Test
    @DisplayName("isEmpty returns true for a null reference")
    void testIsEmptyWhenArrayIsNull() {
        // given
        Object nullArray = null;
        // when
        boolean result = ArrayUtilities.isEmpty(nullArray);
        // then
        assertTrue(result, "null should be considered empty");
    }

    @Test
    @DisplayName("isEmpty returns true for empty arrays of different component types")
    void testIsEmptyWhenArrayIsEmpty() {
        // given
        byte[] emptyByteArray = new byte[0];
        int[] emptyIntArray = new int[0];
        String[] emptyStringArray = new String[0];
        Object[] emptyObjectArray = new Object[0];
        // when / then
        assertTrue(ArrayUtilities.isEmpty(emptyByteArray), "empty byte[] should be empty");
        assertTrue(ArrayUtilities.isEmpty(emptyIntArray), "empty int[] should be empty");
        assertTrue(ArrayUtilities.isEmpty(emptyStringArray), "empty String[] should be empty");
        assertTrue(ArrayUtilities.isEmpty(emptyObjectArray), "empty Object[] should be empty");
    }

    @Test
    @DisplayName("isEmpty returns false for non‑empty arrays of different component types")
    void testIsEmptyWhenArrayHasElements() {
        // given
        byte[] oneByte = new byte[] { 5 };
        int[] twoInts = new int[] { 1, 2 };
        String[] threeStrings = new String[] { "a", "b", "c" };
        Object[] mixed = new Object[] { new Object(), "text", 42 };
        // when / then
        assertFalse(ArrayUtilities.isEmpty(oneByte), "byte[] with one element should not be empty");
        assertFalse(ArrayUtilities.isEmpty(twoInts), "int[] with two elements should not be empty");
        assertFalse(ArrayUtilities.isEmpty(threeStrings), "String[] with three elements should not be empty");
        assertFalse(ArrayUtilities.isEmpty(mixed), "Object[] with elements should not be empty");
    }

    @Test
    @DisplayName("isEmpty throws IllegalArgumentException when a non‑array object is supplied")
    void testIsEmptyWithNonArrayObject() {
        // given
        Object notAnArray = new Object();
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.isEmpty(notAnArray), "Passing a non‑array should result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("booleanResultProvider")
    @DisplayName("isEmpty returns expected boolean for various array inputs")
    void testIsEmptyBooleanResults(Object array, boolean expected, String description) {
        // when
        boolean actual = ArrayUtilities.isEmpty(array);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] Non‑array input: {1}")
    @MethodSource("illegalArgumentProvider")
    @DisplayName("isEmpty throws IllegalArgumentException for non‑array inputs")
    void testIsEmptyThrowsForNonArray(Object nonArray, String description) {
        // then
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.isEmpty(nonArray), "Expected IllegalArgumentException for " + description);
    }
}