package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class ArrayUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from ArrayUtilities
     * ---------------------------------------------------------------------- */
    // boolean isEmpty(Object array)
    // int size(Object array)
    // <T> T[] shallowCopy(T[] array)
    // <T> T[] createArray(T... elements)
    // <T> T[] addAll(T[] array1, T[] array2)
    // <T> T[] removeItem(T[] array, int pos)
    // <T> T[] getArraySubset(T[] array, int start, int end)
    // <T> T[] toArray(Class<T> classToCastTo, Collection<?> c)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(ArrayUtilities.isEmpty(null));
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));
        // primitive array
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
    }

    @Test
    public void testSize() {
        assertEquals(0, ArrayUtilities.size(null));
        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new String[]{"a", "b", "c"}));
        // primitive array
        assertEquals(4, ArrayUtilities.size(new double[]{1.0, 2.0, 3.0, 4.0}));
    }

    @Test
    public void testShallowCopy() {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertArrayEquals(original, copy);
        assertNotSame(original, copy); // ensure a new array instance

        // null input returns null
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testCreateArray() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);

        String[] strings = ArrayUtilities.createArray("a", "b", null, "c");
        assertArrayEquals(new String[]{"a", "b", null, "c"}, strings);
    }

    @Test
    public void testAddAll() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, result);

        // one side null -> shallow copy of the other
        assertArrayEquals(a, ArrayUtilities.addAll(a, null));
        assertArrayEquals(b, ArrayUtilities.addAll(null, b));

        // both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // empty arrays
        String[] empty = new String[0];
        assertArrayEquals(empty, ArrayUtilities.addAll(empty, empty));
    }

    @Test
    public void testRemoveItem() {
        Integer[] source = {1, 2, 3, 4, 5};

        // remove middle element
        Integer[] removed = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, removed);

        // remove first element
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, ArrayUtilities.removeItem(source, 0));

        // remove last element
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, ArrayUtilities.removeItem(source, 4));
    }

    @Test
    public void testGetArraySubset() {
        String[] src = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);

        // full range
        assertArrayEquals(src, ArrayUtilities.getArraySubset(src, 0, src.length));

        // empty range (start == end)
        assertArrayEquals(new String[0], ArrayUtilities.getArraySubset(src, 2, 2));
    }

    @Test
    public void testToArray() {
        List<String> list = Arrays.asList("x", "y", "z");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"x", "y", "z"}, arr);
        assertThat(arr.getClass().getComponentType(), equalTo((Class<?>)String.class));

        // collection with nulls
        List<Integer> intList = Arrays.asList(1, null, 3);
        Integer[] intArr = ArrayUtilities.toArray(Integer.class, intList);
        assertArrayEquals(new Integer[]{1, null, 3}, intArr);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testCreateArray_NullVarargs() {
        // Explicitly pass a null array as the varargs argument
        ArrayUtilities.createArray((Object[]) null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndex() {
        String[] data = {"a", "b"};
        ArrayUtilities.removeItem(data, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexTooLarge() {
        String[] data = {"a", "b"};
        ArrayUtilities.removeItem(data, 2); // length is 2, valid indices are 0 and 1
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_NegativeStart() {
        String[] data = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(data, -1, 2);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndGreaterThanLength() {
        String[] data = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(data, 0, 5);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        String[] data = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(data, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testToArray_NullCollection() {
        ArrayUtilities.toArray(String.class, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToArray_TypeMismatch() {
        // Collection contains Integer but we request a String[]; Array.set will throw
        List<Integer> ints = Arrays.asList(1, 2, 3);
        ArrayUtilities.toArray(String.class, ints);
    }

    @Test
    public void testAddAll_WithNullElements() {
        String[] a = {null, "a"};
        String[] b = {"b", null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "a", "b", null}, result);
    }

    @Test
    public void testIsEmpty_WithMultiDimensionalArray() {
        int[][] multi = new int[0][];
        assertTrue(ArrayUtilities.isEmpty(multi));

        int[][] nonEmpty = new int[2][];
        assertFalse(ArrayUtilities.isEmpty(nonEmpty));
    }

    @Test
    public void testSize_WithMultiDimensionalArray() {
        int[][] multi = new int[3][];
        assertEquals(3, ArrayUtilities.size(multi));
    }

    @Test
    public void testShallowCopy_ArrayWithObjects() {
        Object[] original = {new Object(), null, new Object()};
        Object[] copy = ArrayUtilities.shallowCopy(original);
        assertArrayEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    public void testToArray_EmptyCollection() {
        List<String> empty = Collections.emptyList();
        String[] arr = ArrayUtilities.toArray(String.class, empty);
        assertEquals(0, arr.length);
        assertThat(arr.getClass().getComponentType(), equalTo((Class<?>)String.class));
    }
}
