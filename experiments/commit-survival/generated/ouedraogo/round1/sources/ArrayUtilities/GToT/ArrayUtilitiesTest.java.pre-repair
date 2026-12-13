package com.cedarsoftware.util;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import static org.junit.Assert.*;

public class ArrayUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  isEmpty(Object)                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty_NullArray() {
        assertTrue(ArrayUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyObjectArray() {
        Object[] empty = new Object[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyObjectArray() {
        String[] arr = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    @Test
    public void testIsEmpty_EmptyPrimitiveArray() {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyPrimitiveArray() {
        int[] arr = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  size(Object)                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSize_NullArray() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_EmptyObjectArray() {
        String[] empty = new String[0];
        assertEquals(0, ArrayUtilities.size(empty));
    }

    @Test
    public void testSize_NonEmptyObjectArray() {
        Integer[] arr = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(arr));
    }

    @Test
    public void testSize_PrimitiveArray() {
        double[] arr = {0.1, 0.2};
        assertEquals(2, ArrayUtilities.size(arr));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  shallowCopy(T[])                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testShallowCopy_Null() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_EmptyArray() {
        String[] empty = new String[0];
        String[] copy = ArrayUtilities.shallowCopy(empty);
        assertNotSame(empty, copy);
        assertArrayEquals(empty, copy);
    }

    @Test
    public void testShallowCopy_NonEmptyArray() {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // verify shallow (same object references inside)
        assertSame(original[0], copy[0]);
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  createArray(T...)                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateArray_NoElements() {
        Integer[] arr = ArrayUtilities.createArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testCreateArray_SingleNullElement() {
        String[] arr = ArrayUtilities.createArray((String) null);
        assertEquals(1, arr.length);
        assertNull(arr[0]);
    }

    @Test
    public void testCreateArray_MultipleElements() {
        String[] arr = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, arr);
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  addAll(T[], T[])                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAll_BothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNull() {
        Integer[] second = {1, 2};
        Integer[] result = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, result);
        assertNotSame(second, result); // shallowCopy creates a new array
    }

    @Test
    public void testAddAll_SecondNull() {
        String[] first = {"x"};
        String[] result = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, result);
        assertNotSame(first, result);
    }

    @Test
    public void testAddAll_BothEmpty() {
        Integer[] a = new Integer[0];
        Integer[] b = new Integer[0];
        Integer[] result = ArrayUtilities.addAll(a, b);
        assertEquals(0, result.length);
    }

    @Test
    public void testAddAll_WithNullElements() {
        String[] a = {null};
        String[] b = {null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, null}, result);
    }

    @Test
    public void testAddAll_Typical() {
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "1", "2", "3"}, result);
        // ensure new instance
        assertNotSame(a, result);
        assertNotSame(b, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  removeItem(T[], int)                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveItem_RemoveMiddle() {
        Integer[] src = {1, 2, 3, 4};
        Integer[] result = ArrayUtilities.removeItem(src, 2); // remove element '3'
        assertArrayEquals(new Integer[]{1, 2, 4}, result);
    }

    @Test
    public void testRemoveItem_RemoveFirst() {
        String[] src = {"a", "b", "c"};
        String[] result = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new String[]{"b", "c"}, result);
    }

    @Test
    public void testRemoveItem_RemoveLast() {
        String[] src = {"a", "b", "c"};
        String[] result = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_InvalidNegativePos() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_PosEqualToLength() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, 3);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  getArraySubset(T[], int, int)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetArraySubset_WholeArray() {
        String[] src = {"a", "b", "c"};
        String[] sub = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, sub);
        assertNotSame(src, sub);
    }

    @Test
    public void testGetArraySubset_Partial() {
        Integer[] src = {10, 20, 30, 40};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 1, 3);
        assertArrayEquals(new Integer[]{20, 30}, sub);
    }

    @Test
    public void testGetArraySubset_EmptyResult() {
        String[] src = {"x", "y"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 1);
        assertEquals(0, sub.length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartOutOfBounds() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, -1, 2);
    }

    /* ---------------------------------------------------------------------- */
    /* 8.  toArray(Class<T>, Collection<?>)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToArray_EmptyCollection() {
        Collection<String> c = Collections.emptyList();
        String[] arr = ArrayUtilities.toArray(String.class, c);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArray_SimpleStrings() {
        Collection<String> c = new ArrayList<>();
        c.add("one");
        c.add("two");
        String[] arr = ArrayUtilities.toArray(String.class, c);
        assertArrayEquals(new String[]{"one", "two"}, arr);
    }

    @Test
    public void testToArray_WithNullElements() {
        Collection<Integer> c = new ArrayList<>();
        c.add(null);
        c.add(5);
        Integer[] arr = ArrayUtilities.toArray(Integer.class, c);
        assertArrayEquals(new Integer[]{null, 5}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToArray_TypeMismatch() {
        // Collection contains a String but we request Integer[]
        Collection<String> c = new ArrayList<>();
        c.add("not-an-integer");
        ArrayUtilities.toArray(Integer.class, c);
    }

    @Test
    public void testToArray_ImmutableCollection() {
        Collection<Double> c = Collections.unmodifiableList(
                java.util.Arrays.asList(1.1, 2.2, 3.3));
        Double[] arr = ArrayUtilities.toArray(Double.class, c);
        assertArrayEquals(new Double[]{1.1, 2.2, 3.3}, arr);
    }

    /* ---------------------------------------------------------------------- */
    /* 9.  Verify public constants are correctly instantiated (sanity check)   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstants_EmptyArrays() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
