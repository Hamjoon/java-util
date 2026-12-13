package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArrayUtilities}.
 *
 * The tests are organized in three sections:
 * 1. **Public method signatures** – listed for reference.
 * 2. **Basic functionality tests** – verify the normal, documented behaviour.
 * 3. **Edge‑case / exception tests** – cover null handling, bounds checks,
 *    empty inputs and other special situations.
 *
 * All tests use only the API exposed by {@code ArrayUtilities} and the
 * standard JDK classes required for the test data.
 */
public class ArrayUtilitiesTest {

    /* -------------------------------------------------------------
     * 1. Public methods (signatures) of ArrayUtilities
     * -------------------------------------------------------------
     *
     * public static final Object[]   EMPTY_OBJECT_ARRAY
     * public static final byte[]     EMPTY_BYTE_ARRAY
     * public static final char[]     EMPTY_CHAR_ARRAY
     * public static final Character[] EMPTY_CHARACTER_ARRAY
     * public static final Class<?>[] EMPTY_CLASS_ARRAY
     *
     * public static boolean isEmpty(final Object array)
     * public static int size(final Object array)
     * public static <T> T[] shallowCopy(final T[] array)
     * public static <T> T[] createArray(T... elements)               // throws NullPointerException if elements == null
     * public static <T> T[] addAll(final T[] array1, final T[] array2)
     * public static <T> T[] removeItem(T[] array, int pos)           // throws NullPointerException, ArrayIndexOutOfBoundsException
     * public static <T> T[] getArraySubset(T[] array, int start, int end) // throws NullPointerException, ArrayIndexOutOfBoundsException
     * public static <T> T[] toArray(Class<T> classToCastTo, Collection<?> c)
     */

    /* -------------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(ArrayUtilities.isEmpty(null));

        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertTrue(ArrayUtilities.isEmpty(new String[]{}));

        assertFalse(ArrayUtilities.isEmpty(new Object[]{new Object()}));
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));
    }

    @Test
    public void testSize() {
        assertEquals(0, ArrayUtilities.size(null));

        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(0, ArrayUtilities.size(new int[0]));

        assertEquals(3, ArrayUtilities.size(new String[]{"x", "y", "z"}));
        assertEquals(5, ArrayUtilities.size(new int[]{1, 2, 3, 4, 5}));
    }

    @Test
    public void testShallowCopy() {
        String[] original = {"one", "two", "three"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        // The copy must be a different object but contain equal elements
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);

        // Changing the original reference does not affect the copy (shallow)
        original[0] = "changed";
        assertEquals("one", copy[0]);

        // Null input returns null
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testCreateArrayBasic() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);

        String[] strings = ArrayUtilities.createArray("a", "b");
        assertArrayEquals(new String[]{"a", "b"}, strings);

        // Zero‑argument call returns an empty array (same reference as the varargs array)
        Object[] empty = ArrayUtilities.createArray();
        assertEquals(0, empty.length);
    }

    @Test
    public void testAddAllBasic() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, result);

        // Adding with one side null returns a shallow copy of the non‑null side
        String[] copyA = ArrayUtilities.addAll(a, null);
        assertNotSame(a, copyA);
        assertArrayEquals(a, copyA);

        String[] copyB = ArrayUtilities.addAll(null, b);
        assertNotSame(b, copyB);
        assertArrayEquals(b, copyB);

        // Both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // Empty arrays
        Integer[] empty1 = new Integer[0];
        Integer[] empty2 = new Integer[0];
        Integer[] bothEmpty = ArrayUtilities.addAll(empty1, empty2);
        assertEquals(0, bothEmpty.length);
    }

    @Test
    public void testRemoveItemBasic() {
        Integer[] source = {10, 20, 30, 40, 50};

        // Remove middle element (index 2)
        Integer[] removedMid = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Integer[]{10, 20, 40, 50}, removedMid);

        // Remove first element
        Integer[] removedFirst = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new Integer[]{20, 30, 40, 50}, removedFirst);

        // Remove last element
        Integer[] removedLast = ArrayUtilities.removeItem(source, source.length - 1);
        assertArrayEquals(new Integer[]{10, 20, 30, 40}, removedLast);

        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{10, 20, 30, 40, 50}, source);
    }

    @Test
    public void testGetArraySubsetBasic() {
        String[] words = {"apple", "banana", "cherry", "date", "elderberry"};

        // Normal subset
        String[] sub = ArrayUtilities.getArraySubset(words, 1, 4);
        assertArrayEquals(new String[]{"banana", "cherry", "date"}, sub);

        // Full range
        String[] full = ArrayUtilities.getArraySubset(words, 0, words.length);
        assertArrayEquals(words, full);

        // Empty range (start == end)
        String[] empty = ArrayUtilities.getArraySubset(words, 2, 2);
        assertEquals(0, empty.length);
    }

    @Test
    public void testToArrayBasic() {
        List<String> list = List.of("x", "y", "z");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"x", "y", "z"}, result);
        assertEquals(String.class, result.getClass().getComponentType());

        // Empty collection
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertEquals(0, emptyArray.length);
        assertEquals(Integer.class, emptyArray.getClass().getComponentType());

        // Collection containing null values
        List<String> withNulls = new ArrayList<>();
        withNulls.add(null);
        withNulls.add("nonNull");
        String[] withNullArray = ArrayUtilities.toArray(String.class, withNulls);
        assertArrayEquals(new String[]{null, "nonNull"}, withNullArray);
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testCreateArrayNullArgumentThrowsNPE() {
        // Explicitly passing a null varargs array triggers the documented NPE
        ArrayUtilities.createArray((Object[]) null);
    }

    @Test
    public void testAddAllWithEmptyAndNullElements() {
        // Arrays containing null elements should be concatenated correctly
        String[] a = {null, "a"};
        String[] b = {"b", null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "a", "b", null}, result);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItemNullArrayThrowsNPE() {
        ArrayUtilities.removeItem(null, 0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemNegativeIndexThrows() {
        Integer[] data = {1, 2, 3};
        ArrayUtilities.removeItem(data, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemIndexEqualLengthThrows() {
        Integer[] data = {1, 2, 3};
        ArrayUtilities.removeItem(data, data.length);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubsetNullArrayThrowsNPE() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetStartNegativeThrows() {
        String[] src = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(src, -1, 2);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetEndBeyondLengthThrows() {
        String[] src = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(src, 0, 5);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetStartGreaterThanEndThrows() {
        String[] src = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test
    public void testToArrayWithDifferentComponentTypes() {
        // Verify that the returned array's component type matches the supplied class
        List<Double> doubles = List.of(1.1, 2.2);
        Double[] doubleArray = ArrayUtilities.toArray(Double.class, doubles);
        assertArrayEquals(new Double[]{1.1, 2.2}, doubleArray);
        assertEquals(Double.class, doubleArray.getClass().getComponentType());
    }

    @Test
    public void testEmptyImmutableArraysAreSingletons() {
        // The constants should be the same instance each time they are accessed
        assertSame(ArrayUtilities.EMPTY_OBJECT_ARRAY, ArrayUtilities.EMPTY_OBJECT_ARRAY);
        assertSame(ArrayUtilities.EMPTY_BYTE_ARRAY, ArrayUtilities.EMPTY_BYTE_ARRAY);
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, ArrayUtilities.EMPTY_CHAR_ARRAY);
        assertSame(ArrayUtilities.EMPTY_CHARACTER_ARRAY, ArrayUtilities.EMPTY_CHARACTER_ARRAY);
        assertSame(ArrayUtilities.EMPTY_CLASS_ARRAY, ArrayUtilities.EMPTY_CLASS_ARRAY);
    }
}
