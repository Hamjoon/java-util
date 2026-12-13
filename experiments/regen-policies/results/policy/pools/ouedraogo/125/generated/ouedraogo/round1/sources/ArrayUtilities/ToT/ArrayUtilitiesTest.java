package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ArrayUtilitiesTest {

    /* ------------------------------------------------------------
     *  isEmpty()
     * ------------------------------------------------------------ */
    @Test
    public void testIsEmpty_NullAndEmptyAndNonEmpty() {
        // null
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty arrays of different component types
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertTrue(ArrayUtilities.isEmpty(new String[0]));

        // non‑empty arrays
        assertFalse(ArrayUtilities.isEmpty(new Object[]{new Object()}));
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));
    }

    /* ------------------------------------------------------------
     *  size()
     * ------------------------------------------------------------ */
    @Test
    public void testSize_NullAndVariousArrays() {
        assertEquals(0, ArrayUtilities.size(null));

        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new int[]{1, 2, 3}));
        assertEquals(2, ArrayUtilities.size(new String[]{"x", "y"}));
    }

    /* ------------------------------------------------------------
     *  shallowCopy()
     * ------------------------------------------------------------ */
    @Test
    public void testShallowCopy_NullAndCopyBehaviour() {
        // null input returns null
        assertNull(ArrayUtilities.shallowCopy(null));

        // regular copy
        String[] original = {"a", "b", "c"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);

        // verify shallow semantics (same element references)
        original[0] = "z";
        assertEquals("z", copy[0]); // because strings are immutable, but reference is same
    }

    /* ------------------------------------------------------------
     *  createArray()
     * ------------------------------------------------------------ */
    @Test
    public void testCreateArray_VarargsIncludingNulls() {
        // normal usage
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);

        // zero arguments -> empty array
        String[] empty = ArrayUtilities.createArray();
        assertEquals(0, empty.length);

        // null elements are preserved
        String[] withNull = ArrayUtilities.createArray("x", null, "y");
        assertArrayEquals(new String[]{"x", null, "y"}, withNull);
    }

    /* ------------------------------------------------------------
     *  addAll()
     * ------------------------------------------------------------ */
    @Test
    public void testAddAll_BothNullReturnsNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_OneNullReturnsCopy() {
        String[] src = {"a", "b"};
        String[] result1 = ArrayUtilities.addAll(src, null);
        assertNotSame(src, result1);
        assertArrayEquals(src, result1);

        String[] result2 = ArrayUtilities.addAll(null, src);
        assertNotSame(src, result2);
        assertArrayEquals(src, result2);
    }

    @Test
    public void testAddAll_ConcatTwoNonNullArrays() {
        Integer[] a1 = {1, 2};
        Integer[] a2 = {3, 4, 5};
        Integer[] combined = ArrayUtilities.addAll(a1, a2);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
    }

    @Test
    public void testAddAll_EmptyArrays() {
        String[] empty1 = {};
        String[] empty2 = {};
        String[] result = ArrayUtilities.addAll(empty1, empty2);
        assertEquals(0, result.length);
    }

    /* ------------------------------------------------------------
     *  removeItem()
     * ------------------------------------------------------------ */
    @Test
    public void testRemoveItem_RemoveMiddleElement() {
        String[] src = {"a", "b", "c", "d"};
        String[] result = ArrayUtilities.removeItem(src, 2); // remove "c"
        assertArrayEquals(new String[]{"a", "b", "d"}, result);
    }

    @Test
    public void testRemoveItem_RemoveFirstAndLast() {
        Integer[] src = {10, 20, 30};
        Integer[] afterFirst = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new Integer[]{20, 30}, afterFirst);

        Integer[] afterLast = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new Integer[]{10, 20}, afterLast);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndexThrows() {
        String[] src = {"x", "y"};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexEqualToLengthThrows() {
        String[] src = {"x", "y"};
        ArrayUtilities.removeItem(src, 2);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArrayThrows() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* ------------------------------------------------------------
     *  getArraySubset()
     * ------------------------------------------------------------ */
    @Test
    public void testGetArraySubset_NormalRange() {
        String[] src = {"apple", "banana", "cherry", "date"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 3);
        assertArrayEquals(new String[]{"banana", "cherry"}, sub);
    }

    @Test
    public void testGetArraySubset_FullRange() {
        Integer[] src = {1, 2, 3, 4};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, sub);
        // ensure a new array instance
        assertNotSame(src, sub);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartNegativeThrows() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndBeyondLengthThrows() {
        String[] src = {"a", "b"};
        ArrayUtilities.getArraySubset(src, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEndThrows() {
        String[] src = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArrayThrows() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* ------------------------------------------------------------
     *  toArray()
     * ------------------------------------------------------------ */
    @Test
    public void testToArray_TypicalCollection() {
        List<String> list = Arrays.asList("one", "two", "three");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"one", "two", "three"}, arr);
        // verify runtime component type
        assertEquals(String.class, arr.getClass().getComponentType());
    }

    @Test
    public void testToArray_EmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, arr.length);
        assertEquals(Integer.class, arr.getClass().getComponentType());
    }

    @Test
    public void testToArray_WithNullElements() {
        List<String> list = new ArrayList<>();
        list.add("first");
        list.add(null);
        list.add("last");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"first", null, "last"}, arr);
    }

    @Test
    public void testToArray_CollectionOfDifferentRuntimeTypes() {
        // The collection contains subclasses; ensure they are cast correctly.
        List<Number> numbers = Arrays.asList(Integer.valueOf(5), Double.valueOf(3.14));
        Number[] arr = ArrayUtilities.toArray(Number.class, numbers);
        assertEquals(2, arr.length);
        assertTrue(arr[0] instanceof Integer);
        assertTrue(arr[1] instanceof Double);
    }
}
