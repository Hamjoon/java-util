package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArrayUtilities}.
 */
public class ArrayUtilitiesTest {

    /*** -----------------------------------------------------------------------
     *  List of public methods (signatures) extracted from ArrayUtilities
     *  ----------------------------------------------------------------------- */
    // public static boolean isEmpty(final Object array)
    // public static int size(final Object array)
    // public static <T> T[] shallowCopy(final T[] array)
    // public static <T> T[] createArray(T... elements)
    // public static <T> T[] addAll(final T[] array1, final T[] array2)
    // public static <T> T[] removeItem(T[] array, int pos)
    // public static <T> T[] getArraySubset(T[] array, int start, int end)
    // public static <T> T[] toArray(Class<T> classToCastTo, Collection<?> c)

    /*** -----------------------------------------------------------------------
     *  Basic functionality tests
     *  ----------------------------------------------------------------------- */

    @Test
    public void testIsEmptyWithNull() {
        assertTrue(ArrayUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyWithEmptyObjectArray() {
        Object[] empty = new Object[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmptyWithNonEmptyObjectArray() {
        String[] arr = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    @Test
    public void testIsEmptyWithPrimitiveArray() {
        int[] empty = new int[0];
        int[] nonEmpty = new int[]{1, 2, 3};
        assertTrue(ArrayUtilities.isEmpty(empty));
        assertFalse(ArrayUtilities.isEmpty(nonEmpty));
    }

    @Test
    public void testSizeWithNull() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSizeWithVariousArrays() {
        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new int[]{1, 2, 3}));
        assertEquals(2, ArrayUtilities.size(new String[]{"x", "y"}));
    }

    @Test
    public void testShallowCopyNull() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopyNonNull() {
        String[] original = {"one", "two"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
    }

    @Test
    public void testCreateArrayNormal() {
        Integer[] arr = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArrayNullVarargs() {
        // Explicitly pass a null varargs array – this should throw NPE as per javadoc.
        ArrayUtilities.createArray((String[]) null);
    }

    @Test
    public void testAddAllBothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAllFirstNullSecondNonNull() {
        Integer[] second = {4, 5};
        Integer[] result = ArrayUtilities.addAll(null, second);
        assertNotSame(second, result); // shallowCopy creates a new array
        assertArrayEquals(second, result);
    }

    @Test
    public void testAddAllFirstNonNullSecondNull() {
        String[] first = {"a", "b"};
        String[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    public void testAddAllBothNonNull() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] combined = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, combined);
        // verify new array is not the same instance as either source
        assertNotSame(a, combined);
        assertNotSame(b, combined);
    }

    @Test
    public void testAddAllWithNullElementsInsideArrays() {
        String[] a = {null, "x"};
        String[] b = {"y", null};
        String[] combined = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "x", "y", null}, combined);
    }

    @Test
    public void testRemoveItemMiddle() {
        Integer[] src = {1, 2, 3, 4};
        Integer[] result = ArrayUtilities.removeItem(src, 2); // remove element '3'
        assertArrayEquals(new Integer[]{1, 2, 4}, result);
    }

    @Test
    public void testRemoveItemFirst() {
        String[] src = {"a", "b", "c"};
        String[] result = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new String[]{"b", "c"}, result);
    }

    @Test
    public void testRemoveItemLast() {
        String[] src = {"a", "b", "c"};
        String[] result = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemInvalidPosition() {
        String[] src = {"a", "b"};
        // position 5 is out of bounds – should throw
        ArrayUtilities.removeItem(src, 5);
    }

    @Test
    public void testGetArraySubsetNormal() {
        String[] src = {"zero", "one", "two", "three"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 3);
        assertArrayEquals(new String[]{"one", "two"}, sub);
    }

    @Test
    public void testGetArraySubsetEmptyRange() {
        Integer[] src = {1, 2, 3};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 2, 2);
        assertArrayEquals(new Integer[]{}, sub);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetInvalidRange() {
        String[] src = {"a", "b"};
        // end index beyond array length
        ArrayUtilities.getArraySubset(src, 0, 5);
    }

    @Test
    public void testToArrayWithNonEmptyCollection() {
        Collection<String> coll = new ArrayList<>();
        Collections.addAll(coll, "x", "y", "z");
        String[] arr = ArrayUtilities.toArray(String.class, coll);
        assertArrayEquals(new String[]{"x", "y", "z"}, arr);
        // verify array type is exactly String[]
        assertEquals(String[].class, arr.getClass());
    }

    @Test
    public void testToArrayWithEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, arr.length);
        assertEquals(Integer[].class, arr.getClass());
    }

    @Test
    public void testToArrayWithNullElementsInCollection() {
        Collection<String> coll = new ArrayList<>();
        coll.add(null);
        coll.add("notnull");
        String[] arr = ArrayUtilities.toArray(String.class, coll);
        assertArrayEquals(new String[]{null, "notnull"}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayNullClassParameter() {
        Collection<String> coll = new ArrayList<>();
        coll.add("a");
        // classToCastTo is null – Array.newInstance will throw NPE
        ArrayUtilities.toArray(null, coll);
    }

    /*** -----------------------------------------------------------------------
     *  Additional edge‑case verification for primitive‑type handling
     *  ----------------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndSizeWithPrimitiveArrays() {
        byte[] emptyBytes = new byte[0];
        byte[] nonEmptyBytes = new byte[]{5, 6};

        assertTrue(ArrayUtilities.isEmpty(emptyBytes));
        assertFalse(ArrayUtilities.isEmpty(nonEmptyBytes));

        assertEquals(0, ArrayUtilities.size(emptyBytes));
        assertEquals(2, ArrayUtilities.size(nonEmptyBytes));
    }

    @Test
    public void testAddAllWithPrimitiveArrays() {
        // Although addAll is generic, we can use it with wrapper types.
        Integer[] intObjs1 = {1, 2};
        Integer[] intObjs2 = {3, 4};
        Integer[] combined = ArrayUtilities.addAll(intObjs1, intObjs2);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, combined);
    }

    @Test
    public void testShallowCopyEnsuresNewInstanceForPrimitiveWrapperArray() {
        Double[] orig = {1.1, 2.2};
        Double[] copy = ArrayUtilities.shallowCopy(orig);
        assertNotSame(orig, copy);
        assertArrayEquals(orig, copy);
    }

    /*** -----------------------------------------------------------------------
     *  Verify that constants are indeed immutable (simple sanity checks)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testEmptyArrayConstantsAreImmutable() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);

        // Attempting to modify should not affect the constant (array length cannot change)
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = "test";
            fail("Should have thrown ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException ignored) { }
    }
}
