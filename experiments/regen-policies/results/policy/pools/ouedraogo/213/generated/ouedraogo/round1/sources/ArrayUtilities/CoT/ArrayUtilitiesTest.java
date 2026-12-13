package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArrayUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from ArrayUtilities
     * ---------------------------------------------------------------------- */
    // public static boolean isEmpty(final Object array)
    // public static int size(final Object array)
    // public static <T> T[] shallowCopy(final T[] array)
    // public static <T> T[] createArray(T... elements)
    // public static <T> T[] addAll(final T[] array1, final T[] array2)
    // public static <T> T[] removeItem(T[] array, int pos)
    // public static <T> T[] getArraySubset(T[] array, int start, int end)
    // public static <T> T[] toArray(Class<T> classToCastTo, Collection<?> c)

    /* ----------------------------------------------------------------------
     *  Basic test cases – one happy‑path test per method
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(ArrayUtilities.isEmpty(null));
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
        assertTrue(ArrayUtilities.isEmpty(new int[0]));          // primitive array
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));
    }

    @Test
    public void testSize() {
        assertEquals(0, ArrayUtilities.size(null));
        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new double[]{1.0, 2.0, 3.0}));
    }

    @Test
    public void testShallowCopy() {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertArrayEquals(original, copy);
        assertNotSame(original, copy); // different array instances

        // null input
        assertNull(ArrayUtilities.shallowCopy(null));

        // empty array
        Integer[] empty = new Integer[0];
        Integer[] emptyCopy = ArrayUtilities.shallowCopy(empty);
        assertArrayEquals(empty, emptyCopy);
    }

    @Test
    public void testCreateArray() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);

        String[] empty = ArrayUtilities.createArray();
        assertEquals(0, empty.length);

        // null element is allowed
        Object[] withNull = ArrayUtilities.createArray("a", null, "b");
        assertArrayEquals(new Object[]{"a", null, "b"}, withNull);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArray_NullVarargs() {
        // Passing a null reference as the var‑args array triggers NPE
        ArrayUtilities.createArray((Object[]) null);
    }

    @Test
    public void testAddAll() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, result);
    }

    @Test
    public void testAddAll_FirstNull() {
        Integer[] b = {1, 2, 3};
        Integer[] result = ArrayUtilities.addAll(null, b);
        assertArrayEquals(b, result);
        assertNotSame(b, result); // should be a shallow copy
    }

    @Test
    public void testAddAll_SecondNull() {
        String[] a = {"x"};
        String[] result = ArrayUtilities.addAll(a, null);
        assertArrayEquals(a, result);
        assertNotSame(a, result);
    }

    @Test
    public void testAddAll_BothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_EmptyArrays() {
        Integer[] result = ArrayUtilities.addAll(new Integer[0], new Integer[0]);
        assertEquals(0, result.length);
    }

    @Test
    public void testRemoveItem() {
        Integer[] source = {10, 20, 30, 40};
        Integer[] result = ArrayUtilities.removeItem(source, 2); // remove 30
        assertArrayEquals(new Integer[]{10, 20, 40}, result);
    }

    @Test
    public void testRemoveItem_FirstElement() {
        String[] src = {"first", "second", "third"};
        String[] res = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new String[]{"second", "third"}, res);
    }

    @Test
    public void testRemoveItem_LastElement() {
        String[] src = {"a", "b", "c"};
        String[] res = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new String[]{"a", "b"}, res);
    }

    @Test
    public void testRemoveItem_SingleElement() {
        Double[] src = {3.14};
        Double[] res = ArrayUtilities.removeItem(src, 0);
        assertEquals(0, res.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndex() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexTooLarge() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, 3);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    @Test
    public void testGetArraySubset() {
        String[] src = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
    }

    @Test
    public void testGetArraySubset_EmptyResult() {
        Integer[] src = {1, 2, 3};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 2, 2);
        assertEquals(0, sub.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartNegative() {
        String[] src = {"x", "y"};
        ArrayUtilities.getArraySubset(src, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndTooLarge() {
        String[] src = {"x", "y"};
        ArrayUtilities.getArraySubset(src, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        String[] src = {"x", "y"};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    @Test
    public void testToArray_Typical() {
        List<String> list = Arrays.asList("one", "two", "three");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"one", "two", "three"}, arr);
    }

    @Test
    public void testToArray_EmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArray_WithNullElements() {
        List<String> list = Arrays.asList("a", null, "c");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"a", null, "c"}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToArray_IncompatibleTypes() {
        List<Integer> ints = Arrays.asList(1, 2, 3);
        // Trying to cast Integer elements into a String[] should fail inside Array.set
        ArrayUtilities.toArray(String.class, ints);
    }

    @Test(expected = NullPointerException.class)
    public void testToArray_NullCollection() {
        ArrayUtilities.toArray(Object.class, null);
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests that are not covered by the simple happy‑path
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty_PrimitiveArrayWithElements() {
        // Primitive arrays are also handled by Array.getLength
        assertFalse(ArrayUtilities.isEmpty(new byte[]{0, 1}));
        assertFalse(ArrayUtilities.isEmpty(new char[]{'a'}));
    }

    @Test
    public void testSize_PrimitiveArray() {
        assertEquals(4, ArrayUtilities.size(new long[]{1L, 2L, 3L, 4L}));
    }

    @Test
    public void testAddAll_ArrayWithNullElements() {
        String[] a = {null, "a"};
        String[] b = {"b", null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "a", "b", null}, result);
    }

    @Test
    public void testCreateArray_ContainsMixedNullAndNonNull() {
        Object[] result = ArrayUtilities.createArray(null, "test", null);
        assertArrayEquals(new Object[]{null, "test", null}, result);
    }
}
