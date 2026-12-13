package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_addAll_Test {

    private static Stream<Arguments> nullArrayHandlingProvider() {
        return Stream.of(arguments(null, new String[] { "x", "y" }, new String[] { "x", "y" }), arguments(new String[] { "a", "b", "c" }, null, new String[] { "a", "b", "c" }));
    }

    private static Stream<Arguments> normalConcatProvider() {
        return Stream.of(arguments(new Integer[] { 1, 2 }, new Integer[] { 3, 4 }, new Integer[] { 1, 2, 3, 4 }), arguments(new Object[0], new String[] { "only" }, new String[] { "only" }), arguments(new String[] { "first" }, new Object[0], new String[] { "first" }), arguments(new Object[0], new Object[0], new Object[0]));
    }

    private static Stream<Arguments> componentTypePreservationProvider() {
        return Stream.of(arguments(new String[] { "alpha", "beta" }, new String[] { "gamma" }, new String[] { "alpha", "beta", "gamma" }), arguments(new BigInteger[] { new BigInteger("1"), new BigInteger("2") }, new BigInteger[] { new BigInteger("3") }, new BigInteger[] { new BigInteger("1"), new BigInteger("2"), new BigInteger("3") }));
    }

    private static Stream<Arguments> incompatibleTypesProvider() {
        return Stream.of(arguments(new String[] { "a", "b" }, new Integer[] { 1, 2 }), arguments(new java.util.Date[] { new java.util.Date() }, new String[] { "not a date" }));
    }

    /* -------------------------------------------------------------
     *  Test: both arrays are non‑null and of the same component type.
     *  Verify that the result contains all elements in order,
     *  that a new array instance is created, and that the original
     *  arrays are left untouched.
     *  ------------------------------------------------------------- */
    @Test
    void testAddAllBothNonNull() {
        String[] first = new String[] { "a", "b" };
        String[] second = new String[] { "c", "d", "e" };
        String[] combined = ArrayUtilities.addAll(first, second);
        // The combined array must be a new instance
        assertNotSame(first, combined, "Result should not be the same instance as first array");
        assertNotSame(second, combined, "Result should not be the same instance as second array");
        // Verify content and order
        String[] expected = new String[] { "a", "b", "c", "d", "e" };
        assertArrayEquals(expected, combined);
    }

    /* -------------------------------------------------------------
     *  Test: first array is null – the method should return a shallow
     *  copy of the second array.
     *  ------------------------------------------------------------- */
    @Test
    void testAddAllFirstNull() {
        Integer[] second = new Integer[] { 10, 20, 30 };
        Integer[] result = ArrayUtilities.addAll(null, second);
        // Result must be a new array, not the original reference
        assertNotSame(second, result);
        // Content must be identical (shallow copy)
        assertArrayEquals(second, result);
    }

    /* -------------------------------------------------------------
     *  Test: second array is null – the method should return a shallow
     *  copy of the first array.
     *  ------------------------------------------------------------- */
    @Test
    void testAddAllSecondNull() {
        Long[] first = new Long[] { 1L, 2L };
        Long[] result = ArrayUtilities.addAll(first, null);
        // Result must be a new array, not the original reference
        assertNotSame(first, result);
        // Content must be identical (shallow copy)
        assertArrayEquals(first, result);
    }

    /* -------------------------------------------------------------
     *  Test: arrays of incompatible component types – an
     *  ArrayStoreException is expected because the runtime component
     *  type of the resulting array cannot hold elements of both
     *  source arrays.
     *  ------------------------------------------------------------- */
    @Test
    void testAddAllIncompatibleTypes() {
        Long[] longs = new Long[] { 1L, 2L };
        String[] strings = new String[] { "x", "y" };
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.addAll(longs, strings));
    }

    /* -------------------------------------------------------------
     *  Additional sanity check: adding two empty arrays should
     *  return a new empty array (not null and not the same instance).
     *  ------------------------------------------------------------- */
    @Test
    void testAddAllBothEmpty() {
        Object[] empty1 = new Object[0];
        Object[] empty2 = new Object[0];
        Object[] result = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull(result);
        assertEquals(0, result.length);
        // Even though both inputs are empty, a new array instance must be created
        assertNotSame(empty1, result);
        assertNotSame(empty2, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => array1={0}, array2={1}")
    @MethodSource("nullArrayHandlingProvider")
    void testNullArrayHandling(Object[] array1, Object[] array2, Object[] expected) {
        Object[] result = ArrayUtilities.addAll(array1, array2);
        assertArrayEquals(expected, result);
        // verify that a new array instance is returned
        if (array1 != null)
            assertNotSame(array1, result);
        if (array2 != null)
            assertNotSame(array2, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("normalConcatProvider")
    void testNormalConcatenation(Object[] array1, Object[] array2, Object[] expected) {
        Object[] result = ArrayUtilities.addAll(array1, array2);
        assertArrayEquals(expected, result);
        assertNotSame(array1, result);
        assertNotSame(array2, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("componentTypePreservationProvider")
    void testComponentTypePreservation(Object[] array1, Object[] array2, Object[] expected) {
        Object[] result = ArrayUtilities.addAll(array1, array2);
        assertArrayEquals(expected, result);
        // Verify that the runtime component type matches the first array's component type
        assertEquals(array1.getClass().getComponentType(), result.getClass().getComponentType(), "Result component type should match the first array's component type");
    }

    // -----------------------------------------------------------------
    @Test
    void testNullElementsPreserved() {
        String[] a = new String[] { null, "a" };
        String[] b = new String[] { "b", null };
        String[] result = ArrayUtilities.addAll(a, b);
        String[] expected = new String[] { null, "a", "b", null };
        assertArrayEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @Test
    void testReferenceIndependence_ModifyResultDoesNotAffectInputs() {
        Integer[] first = new Integer[] { 1, 2 };
        Integer[] second = new Integer[] { 3, 4 };
        Integer[] result = ArrayUtilities.addAll(first, second);
        // modify result
        result[0] = 99;
        result[3] = 88;
        // originals must stay unchanged
        assertArrayEquals(new Integer[] { 1, 2 }, first);
        assertArrayEquals(new Integer[] { 3, 4 }, second);
    }

    @Test
    void testReferenceIndependence_NullFirstArgument() {
        String[] second = new String[] { "x", "y" };
        String[] result = ArrayUtilities.addAll(null, second);
        result[0] = "changed";
        // original must stay unchanged
        assertArrayEquals(new String[] { "x", "y" }, second);
    }

    // -----------------------------------------------------------------
    @Test
    void testSuperclassComponentPreservation() {
        Number[] first = new Number[] { 1, 2.5 };
        Number[] second = new Number[] { 3L };
        Number[] result = ArrayUtilities.addAll(first, second);
        Number[] expected = new Number[] { 1, 2.5, 3L };
        assertArrayEquals(expected, result);
        assertEquals(Number.class, result.getClass().getComponentType(), "Result component type should be Number (the superclass of the inputs)");
    }

    // -----------------------------------------------------------------
    @Test
    void testSelfConcatenation() {
        String[] original = new String[] { "x", "y" };
        String[] result = ArrayUtilities.addAll(original, original);
        assertArrayEquals(new String[] { "x", "y", "x", "y" }, result);
        // ensure a new array was allocated
        assertNotSame(original, result);
    }

    // -----------------------------------------------------------------
    @Test
    void testLargeArrayConcatenation() {
        Integer[] first = new Integer[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        Integer[] second = new Integer[] { 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 };
        Integer[] result = ArrayUtilities.addAll(first, second);
        Integer[] expected = new Integer[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 };
        assertArrayEquals(expected, result);
        assertNotSame(first, result);
        assertNotSame(second, result);
    }

    // -----------------------------------------------------------------
    @Test
    void testMixedWrapperTypes() {
        Number[] first = new Number[] { new Integer(1), new Long(2L) };
        Number[] second = new Number[] { new Short((short) 3), new Byte((byte) 4) };
        Number[] result = ArrayUtilities.addAll(first, second);
        Number[] expected = new Number[] { 1, 2L, (short) 3, (byte) 4 };
        assertArrayEquals(expected, result);
        assertEquals(Number.class, result.getClass().getComponentType(), "Result component type should be Number");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("incompatibleTypesProvider")
    void testComponentTypeIncompatibility(Object[] array1, Object[] array2) {
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.addAll(array1, array2));
    }

    // -----------------------------------------------------------------
    @Test
    void testBothNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ArrayUtilities.addAll(null, null));
    }
}
