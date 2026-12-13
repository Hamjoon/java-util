package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.IntStream;
import java.util.stream.Stream;
// <-- added import for enum used in tests
import java.time.DayOfWeek;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_shallowCopy_Test {

    // Simple mutable class used in the test above.
    static class Point {

        int x;

        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

//     static Stream<Arguments> primitiveWrapperArrayProvider() {
//         return Stream.of(new Integer[] { 1, 2, 3 });
//     }

//     static Stream<Arguments> distinctObjectArrayProvider() {
//         return Stream.of(new String[] { "a", "b", "c" });
//     }

    @Test
    void shallowCopy_NullArray_ReturnsNull() {
        // GIVEN
        String[] input = null;
        // WHEN
        String[] result = ArrayUtilities.shallowCopy(input);
        // THEN
        assertNull(result, "shallowCopy should return null when the input array is null");
    }

    @Test
    void shallowCopy_EmptyArray_ReturnsNewEmptyArray() {
        // GIVEN
        Integer[] input = new Integer[0];
        // WHEN
        Integer[] result = ArrayUtilities.shallowCopy(input);
        // THEN
        assertNotNull(result, "Result must not be null for an empty (non‑null) array");
        assertEquals(0, result.length, "Result array should have length 0");
        assertNotSame(input, result, "Result should be a different instance (clone) even for empty arrays");
    }

    @Test
    void shallowCopy_NonEmptyArray_ReturnsCopyWithSameContent() {
        // GIVEN
        String[] input = { "a", "b", "c" };
        // WHEN
        String[] result = ArrayUtilities.shallowCopy(input);
        // THEN
        assertNotNull(result, "Result must not be null for a non‑null input");
        assertEquals(input.length, result.length, "Result array should have the same length as the input");
        assertArrayEquals(input, result, "Result array should contain the same elements as the input");
        assertNotSame(input, result, "Result should be a different instance (shallow copy)");
    }

    @Test
    void shallowCopy_ArrayWithMutableElements_IsShallowCopy() {
        // GIVEN
        StringBuilder[] input = { new StringBuilder("x"), new StringBuilder("y") };
        // WHEN
        StringBuilder[] result = ArrayUtilities.shallowCopy(input);
        // THEN
        assertNotSame(input, result, "Result array should be a different instance");
        // Elements themselves are not cloned – they should be the same references.
        assertSame(input[0], result[0], "Elements should be the same reference (shallow copy)");
        assertSame(input[1], result[1], "Elements should be the same reference (shallow copy)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] primitive wrapper array")
    @MethodSource("primitiveWrapperArrayProvider")
    void shallowCopy_PrimitiveWrapperArray(Integer[] input) {
        Integer[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result must be a different instance");
        assertArrayEquals(input, result, "Result must contain the same element values");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] distinct object array")
    @MethodSource("distinctObjectArrayProvider")
    void shallowCopy_DistinctObjectArray(String[] input) {
        String[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result must be a different instance");
        assertArrayEquals(input, result, "Result must contain the same element references");
        // Verify shallow nature – each element reference is identical.
        for (int i = 0; i < input.length; i++) {
            assertSame(input[i], result[i], "Element reference should be shared (shallow copy)");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_ArrayContainingNullElements() {
        Object[] input = new Object[] { null, "x", null };
        Object[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result must be a different instance");
        assertArrayEquals(input, result, "Result must preserve nulls and values");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_VerifyShallowCopyBehavior() {
        StringBuilder sb1 = new StringBuilder("one");
        StringBuilder sb2 = new StringBuilder("two");
        StringBuilder[] input = { sb1, sb2 };
        StringBuilder[] result = ArrayUtilities.shallowCopy(input);
        // Changing the original array reference must not affect the clone.
        input[0] = new StringBuilder("changed");
        assertEquals("one", result[0].toString(), "Clone should retain original element reference");
        // Modifying the mutable element through one reference is visible via the other.
        sb1.append("-modified");
        assertEquals("one-modified", result[0].toString(), "Elements are shared; modifications are reflected in the clone");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_SingleElementArray() {
        Double[] input = new Double[] { 3.14 };
        Double[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result must be a different instance");
        assertEquals(1, result.length);
        assertSame(input[0], result[0], "Single element reference must be identical (shallow copy)");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_MultiDimensionalArray() {
        Integer[][] input = { { 1, 2 }, { 3, 4 } };
        Integer[][] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Outer array must be a new instance");
        assertEquals(2, result.length);
        // Inner arrays are shared (shallow copy)
        assertSame(input[0], result[0], "First inner array reference must be shared");
        assertSame(input[1], result[1], "Second inner array reference must be shared");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_ArrayOfCustomMutableObjects() {
        Point p1 = new Point(1, 2);
        Point p2 = new Point(3, 4);
        Point[] input = { p1, p2 };
        Point[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result array must be a new instance");
        assertSame(p1, result[0], "First Point reference must be shared");
        assertSame(p2, result[1], "Second Point reference must be shared");
        // Mutate via original reference and verify visibility through clone.
        p1.x = 10;
        assertEquals(10, result[0].x, "Mutation of Point should be visible via cloned array");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_ArrayOfEnumValues() {
        DayOfWeek[] input = { DayOfWeek.MONDAY, DayOfWeek.FRIDAY };
        DayOfWeek[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result array must be a new instance");
        assertArrayEquals(input, result, "Enum constants must be identical");
        assertSame(input[0], result[0], "Enum reference must be shared");
        assertSame(input[1], result[1], "Enum reference must be shared");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_ArrayOfClassObjects() {
        Class<?>[] input = { String.class, Integer.class };
        Class<?>[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result array must be a new instance");
        assertArrayEquals(input, result, "Class objects must be identical");
        assertSame(input[0], result[0], "Class reference must be shared");
        assertSame(input[1], result[1], "Class reference must be shared");
        // Verify runtime component type is preserved (should be Class.class).
        assertEquals(Class.class, result.getClass().getComponentType(), "Component type should be Class");
    }

    // -----------------------------------------------------------------
    @Test
    void shallowCopy_LargeArray() {
        Integer[] input = IntStream.range(0, 1000).boxed().toArray(Integer[]::new);
        Integer[] result = ArrayUtilities.shallowCopy(input);
        assertNotNull(result);
        assertNotSame(input, result, "Result must be a different instance");
        assertEquals(1000, result.length, "Result length must match input length");
        assertArrayEquals(input, result, "All element values must be identical");
    }
}