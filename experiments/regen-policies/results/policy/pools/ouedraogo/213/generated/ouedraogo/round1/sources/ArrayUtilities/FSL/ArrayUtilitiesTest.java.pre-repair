package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ArrayUtilitiesTest {

    /* ----------------------------------------------------------------------
     * isEmpty()
     * ---------------------------------------------------------------------- */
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
        String[] arr = {"a"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    @Test
    public void testIsEmptyWithPrimitiveArray() {
        int[] ints = new int[0];
        assertTrue(ArrayUtilities.isEmpty(ints));
        int[] nonEmpty = new int[]{1, 2};
        assertFalse(ArrayUtilities.isEmpty(nonEmpty));
    }

    @Test
    public void testIsEmptyWithEmptyByteArrayConstant() {
        assertTrue(ArrayUtilities.isEmpty(ArrayUtilities.EMPTY_BYTE_ARRAY));
    }

    /* ----------------------------------------------------------------------
     * size()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeWithNull() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSizeWithVariousArrays() {
        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new String[]{"x", "y", "z"}));
        assertEquals(5, ArrayUtilities.size(new int[]{1, 2, 3, 4, 5}));
    }

    /* ----------------------------------------------------------------------
     * shallowCopy()
     * ---------------------------------------------------------------------- */
    @Test
    public void testShallowCopyNull() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopyCreatesNewArray() {
        String[] original = {"one", "two"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // modify copy does not affect original
        copy[0] = "changed";
        assertEquals("one", original[0]);
    }

    /* ----------------------------------------------------------------------
     * createArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateArrayWithElements() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
    }

    @Test
    public void testCreateArrayWithNullElements() {
        String[] arr = ArrayUtilities.createArray("a", null, "c");
        assertEquals(3, arr.length);
        assertEquals("a", arr[0]);
        assertNull(arr[1]);
        assertEquals("c", arr[2]);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArrayWithNullVarargsArray() {
        // This is not directly possible from Java code because the compiler
        // never passes a null varargs array; however we can simulate the
        // situation via reflection (not required by the spec). The Javadoc
        // states it throws NPE if elements is null, so we verify that contract.
        ArrayUtilities.createArray((Object[]) null);
    }

    /* ----------------------------------------------------------------------
     * addAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddAllBothNullReturnsNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAllFirstNullReturnsCopyOfSecond() {
        String[] second = {"x", "y"};
        String[] result = ArrayUtilities.addAll(null, second);
        assertNotSame(second, result);
        assertArrayEquals(second, result);
    }

    @Test
    public void testAddAllSecondNullReturnsCopyOfFirst() {
        Integer[] first = {1, 2, 3};
        Integer[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    public void testAddAllBothNonNull() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] combined = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, combined);
        // ensure new array is not the same reference as inputs
        assertNotSame(a, combined);
        assertNotSame(b, combined);
    }

    @Test
    public void testAddAllWithEmptyArrays() {
        String[] empty = new String[0];
        String[] result = ArrayUtilities.addAll(empty, empty);
        assertArrayEquals(new String[0], result);
    }

    @Test
    public void testAddAllWithNullElementsInsideArrays() {
        String[] a = {null};
        String[] b = {null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, null}, result);
    }

    /* ----------------------------------------------------------------------
     * removeItem()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveItemMiddle() {
        String[] source = {"a", "b", "c", "d"};
        String[] result = ArrayUtilities.removeItem(source, 2); // remove "c"
        assertArrayEquals(new String[]{"a", "b", "d"}, result);
        // source remains unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, source);
    }

    @Test
    public void testRemoveItemFirst() {
        Integer[] source = {1, 2, 3};
        Integer[] result = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new Integer[]{2, 3}, result);
    }

    @Test
    public void testRemoveItemLast() {
        Double[] source = {0.1, 0.2, 0.3};
        Double[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Double[]{0.1, 0.2}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemNegativeIndex() {
        String[] src = {"x", "y"};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemIndexEqualsLength() {
        String[] src = {"x", "y"};
        ArrayUtilities.removeItem(src, 2);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItemNullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* ----------------------------------------------------------------------
     * getArraySubset()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetArraySubsetNormalRange() {
        String[] src = {"zero", "one", "two", "three", "four"};
        String[] subset = ArrayUtilities.getArraySubset(src, 1, 4);
        assertArrayEquals(new String[]{"one", "two", "three"}, subset);
    }

    @Test
    public void testGetArraySubsetFullRange() {
        Integer[] src = {10, 20, 30};
        Integer[] subset = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, subset);
        assertNotSame(src, subset); // should be a new array
    }

    @Test
    public void testGetArraySubsetEmptyResult() {
        String[] src = {"a", "b"};
        String[] subset = ArrayUtilities.getArraySubset(src, 1, 1);
        assertEquals(0, subset.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetStartNegative() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetEndBeyondLength() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, 0, 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetArraySubsetStartGreaterThanEnd() {
        String[] src = {"a", "b", "c"};
        // Arrays.copyOfRange throws IllegalArgumentException when start > end
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubsetNullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* ----------------------------------------------------------------------
     * toArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToArrayWithStringCollection() {
        List<String> list = new ArrayList<>();
        list.add("alpha");
        list.add("beta");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"alpha", "beta"}, arr);
        // verify component type
        assertEquals(String.class, arr.getClass().getComponentType());
    }

    @Test
    public void testToArrayWithEmptyCollection() {
        Collection<Integer> empty = new ArrayList<>();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, arr.length);
        assertEquals(Integer.class, arr.getClass().getComponentType());
    }

    @Test
    public void testToArrayWithNullElementsInCollection() {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("nonNull");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertNull(arr[0]);
        assertEquals("nonNull", arr[1]);
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayWithNullCollection() {
        ArrayUtilities.toArray(Object.class, null);
    }

    /* ----------------------------------------------------------------------
     * Immutable EMPTY_* arrays
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyObjectArrayIsZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
    }

    @Test
    public void testEmptyByteArrayIsZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
    }

    @Test
    public void testEmptyCharArrayIsZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
    }

    @Test
    public void testEmptyCharacterArrayIsZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
    }

    @Test
    public void testEmptyClassArrayIsZeroLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
