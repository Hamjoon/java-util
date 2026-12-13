package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ArrayUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  isEmpty()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsEmpty_Null() {
        assertTrue(ArrayUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyObjectArray() {
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
    }

    @Test
    public void testIsEmpty_NonEmptyObjectArray() {
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));
    }

    @Test
    public void testIsEmpty_EmptyPrimitiveArray() {
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
    }

    @Test
    public void testIsEmpty_NonEmptyPrimitiveArray() {
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
    }

    @Test
    public void testIsEmpty_MultiDimensionalArray() {
        Object[][] md = new Object[2][3];
        assertFalse(ArrayUtilities.isEmpty(md));
        assertTrue(ArrayUtilities.isEmpty(new Object[0][0]));
    }

    /* ----------------------------------------------------------------------
     *  size()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSize_Null() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_ObjectArray() {
        String[] a = {"a", "b", "c"};
        assertEquals(3, ArrayUtilities.size(a));
    }

    @Test
    public void testSize_PrimitiveArray() {
        int[] a = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(a));
    }

    /* ----------------------------------------------------------------------
     *  shallowCopy()
     * ---------------------------------------------------------------------- */
    @Test
    public void testShallowCopy_Null() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_Normal() {
        String[] src = {"x", "y", null};
        String[] copy = ArrayUtilities.shallowCopy(src);
        assertNotSame(src, copy);
        assertArrayEquals(src, copy);
        // verify shallow – the same element references are kept
        assertSame(src[0], copy[0]);
        assertSame(src[2], copy[2]); // null is also the same reference
    }

    /* ----------------------------------------------------------------------
     *  createArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateArray_Typical() {
        Integer[] arr = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, arr);
    }

    @Test
    public void testCreateArray_Empty() {
        String[] empty = ArrayUtilities.createArray();
        assertEquals(0, empty.length);
    }

    @Test
    public void testCreateArray_WithNullElement() {
        String[] arr = ArrayUtilities.createArray("a", null, "c");
        assertArrayEquals(new String[]{"a", null, "c"}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArray_NullVarargsReference() {
        // Explicit cast forces a null var‑args array
        ArrayUtilities.createArray((Object[]) null);
    }

    /* ----------------------------------------------------------------------
     *  addAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddAll_BothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNull() {
        Integer[] second = {4, 5};
        Integer[] result = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, result);
        assertNotSame(second, result); // shallowCopy creates a new array
    }

    @Test
    public void testAddAll_SecondNull() {
        String[] first = {"a", "b"};
        String[] result = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, result);
        assertNotSame(first, result);
    }

    @Test
    public void testAddAll_BothEmpty() {
        Integer[] result = ArrayUtilities.addAll(new Integer[0], new Integer[0]);
        assertEquals(0, result.length);
    }

    @Test
    public void testAddAll_WithNullElements() {
        String[] a = {null, "x"};
        String[] b = {"y", null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "x", "y", null}, result);
        // verify component type is the same as the first array
        assertEquals(String.class, result.getClass().getComponentType());
    }

    @Test
    public void testAddAll_Normal() {
        Integer[] a = {1, 2};
        Integer[] b = {3, 4, 5};
        Integer[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, result);
    }

    /* ----------------------------------------------------------------------
     *  removeItem()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveItem_Middle() {
        Integer[] src = {10, 20, 30, 40};
        Integer[] dest = ArrayUtilities.removeItem(src, 2); // remove 30
        assertArrayEquals(new Integer[]{10, 20, 40}, dest);
    }

    @Test
    public void testRemoveItem_First() {
        String[] src = {"a", "b", "c"};
        String[] dest = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new String[]{"b", "c"}, dest);
    }

    @Test
    public void testRemoveItem_Last() {
        String[] src = {"a", "b", "c"};
        String[] dest = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new String[]{"a", "b"}, dest);
    }

    @Test
    public void testRemoveItem_SingleElement() {
        Integer[] src = {99};
        Integer[] dest = ArrayUtilities.removeItem(src, 0);
        assertEquals(0, dest.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndex() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexEqualLength() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, 3);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* ----------------------------------------------------------------------
     *  getArraySubset()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetArraySubset_Normal() {
        String[] src = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
    }

    @Test
    public void testGetArraySubset_FullRange() {
        Integer[] src = {1, 2, 3};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, sub);
        assertNotSame(src, sub);
    }

    @Test
    public void testGetArraySubset_EmptyRange() {
        Integer[] src = {1, 2, 3};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 2, 2);
        assertEquals(0, sub.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartNegative() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.getArraySubset(src, -1, 2);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndTooLarge() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.getArraySubset(src, 0, 5);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* ----------------------------------------------------------------------
     *  toArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToArray_Typical() {
        List<String> list = Arrays.asList("x", "y", "z");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"x", "y", "z"}, arr);
    }

    @Test
    public void testToArray_EmptyCollection() {
        List<Integer> empty = Collections.emptyList();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArray_WithNullElement() {
        List<String> list = Arrays.asList("a", null, "c");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"a", null, "c"}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void testToArray_NullCollection() {
        ArrayUtilities.toArray(String.class, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToArray_TypeMismatch() {
        // Collection holds Strings but we request an Integer[].
        // The call to Array.set will throw IllegalArgumentException because
        // the element cannot be stored in an Integer[].
        List<String> list = Arrays.asList("bad");
        ArrayUtilities.toArray(Integer.class, list);
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks for constant arrays (not methods but useful)
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyConstantArraysAreImmutable() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
