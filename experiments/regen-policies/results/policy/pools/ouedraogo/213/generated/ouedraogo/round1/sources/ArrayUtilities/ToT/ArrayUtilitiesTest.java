package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.*;

public class ArrayUtilitiesTest {

    /* -------------------------------------------------
     *  isEmpty(...)
     * ------------------------------------------------- */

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
        String[] arr = {"a"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    @Test
    public void testIsEmpty_EmptyPrimitiveArray() {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyPrimitiveArray() {
        byte[] data = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(data));
    }

    /* -------------------------------------------------
     *  size(...)
     * ------------------------------------------------- */

    @Test
    public void testSize_NullArray() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_ObjectArray() {
        String[] arr = {"x", "y", "z"};
        assertEquals(3, ArrayUtilities.size(arr));
    }

    @Test
    public void testSize_PrimitiveArray() {
        double[] nums = {1.0, 2.0};
        assertEquals(2, ArrayUtilities.size(nums));
    }

    /* -------------------------------------------------
     *  shallowCopy(...)
     * ------------------------------------------------- */

    @Test
    public void testShallowCopy_Null() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_NonNull() {
        Integer[] original = {1, 2, 3};
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        // Different object, same contents
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
    }

    /* -------------------------------------------------
     *  createArray(...)
     * ------------------------------------------------- */

    @Test
    public void testCreateArray_Varargs() {
        String[] result = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    public void testCreateArray_WithNullElements() {
        String[] result = ArrayUtilities.createArray("a", null, "c");
        assertThat(result, arrayContaining("a", nullValue(), "c"));
    }

    /* -------------------------------------------------
     *  addAll(...)
     * ------------------------------------------------- */

    @Test
    public void testAddAll_BothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNullSecondNonNull() {
        Integer[] second = {4, 5};
        Integer[] result = ArrayUtilities.addAll(null, second);
        assertArrayEquals(new Integer[]{4, 5}, result);
        // Ensure it is a shallow copy (different reference)
        assertNotSame(second, result);
    }

    @Test
    public void testAddAll_FirstNonNullSecondNull() {
        String[] first = {"x", "y"};
        String[] result = ArrayUtilities.addAll(first, null);
        assertArrayEquals(new String[]{"x", "y"}, result);
        assertNotSame(first, result);
    }

    @Test
    public void testAddAll_BothEmpty() {
        Object[] result = ArrayUtilities.addAll(new Object[0], new Object[0]);
        assertArrayEquals(new Object[0], result);
    }

    @Test
    public void testAddAll_WithElementsIncludingNulls() {
        String[] a = {"a", null};
        String[] b = {"b", "c"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", null, "b", "c"}, result);
    }

    /* -------------------------------------------------
     *  removeItem(...)
     * ------------------------------------------------- */

    @Test
    public void testRemoveItem_MiddleElement() {
        Integer[] source = {1, 2, 3, 4};
        Integer[] result = ArrayUtilities.removeItem(source, 2); // remove '3'
        assertArrayEquals(new Integer[]{1, 2, 4}, result);
    }

    @Test
    public void testRemoveItem_FirstElement() {
        String[] source = {"first", "second"};
        String[] result = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new String[]{"second"}, result);
    }

    @Test
    public void testRemoveItem_LastElement() {
        String[] source = {"a", "b", "c"};
        String[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndex() {
        Integer[] source = {1, 2, 3};
        ArrayUtilities.removeItem(source, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexEqualsLength() {
        Integer[] source = {1, 2, 3};
        ArrayUtilities.removeItem(source, 3);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* -------------------------------------------------
     *  getArraySubset(...)
     * ------------------------------------------------- */

    @Test
    public void testGetArraySubset_NormalRange() {
        String[] source = {"a", "b", "c", "d"};
        String[] subset = ArrayUtilities.getArraySubset(source, 1, 3);
        assertArrayEquals(new String[]{"b", "c"}, subset);
    }

    @Test
    public void testGetArraySubset_FullRange() {
        Integer[] source = {10, 20, 30};
        Integer[] subset = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, subset);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_NegativeStart() {
        String[] source = {"x", "y"};
        ArrayUtilities.getArraySubset(source, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndTooLarge() {
        String[] source = {"x", "y"};
        ArrayUtilities.getArraySubset(source, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        String[] source = {"x", "y", "z"};
        ArrayUtilities.getArraySubset(source, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* -------------------------------------------------
     *  toArray(...)
     * ------------------------------------------------- */

    @Test
    public void testToArray_Basic() {
        List<String> list = Arrays.asList("one", "two", "three");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"one", "two", "three"}, result);
    }

    @Test
    public void testToArray_EmptyCollection() {
        List<Integer> empty = Collections.emptyList();
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, result.length);
    }

    @Test
    public void testToArray_WithNullElements() {
        List<String> list = Arrays.asList("a", null, "c");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertThat(result, arrayContaining("a", nullValue(), "c"));
    }

    @Test
    public void testToArray_DifferentComponentType() {
        // Using a subclass type to ensure casting works
        List<ArrayList<Integer>> list = new ArrayList<>();
        list.add(new ArrayList<>(Arrays.asList(1, 2)));
        list.add(new ArrayList<>(Arrays.asList(3)));
        ArrayList<Integer>[] result = ArrayUtilities.toArray(ArrayList.class, list);
        assertEquals(2, result.length);
        assertThat(result[0], instanceOf(ArrayList.class));
        assertThat(result[1], instanceOf(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testToArray_NullCollection() {
        // The method expects a non‑null collection; passing null will cause NPE when c.toArray is invoked
        ArrayUtilities.toArray(Object.class, null);
    }

    /* -------------------------------------------------
     *  Miscellaneous sanity checks for immutable constants
     * ------------------------------------------------- */

    @Test
    public void testImmutableEmptyArrays_AreZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }

    @Test
    public void testImmutableEmptyArrays_NotModifiable() {
        // Attempt to modify should throw ArrayStoreException or IllegalArgumentException
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = "test";
            fail("Should have thrown ArrayIndexOutOfBoundsException for zero‑length array");
        } catch (ArrayIndexOutOfBoundsException | ArrayStoreException ignored) {
            // Expected
        }
    }
}
