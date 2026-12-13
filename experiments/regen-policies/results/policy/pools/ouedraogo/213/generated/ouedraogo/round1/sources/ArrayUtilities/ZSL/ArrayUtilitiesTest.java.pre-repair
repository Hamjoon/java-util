package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link ArrayUtilities}.
 */
public class ArrayUtilitiesTest {

    /* -------------------------------------------------------
     *  isEmpty() tests
     * ------------------------------------------------------- */

    @Test
    public void testIsEmpty_WithNullReturnsTrue() {
        assertTrue(ArrayUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_WithEmptyPrimitiveArrayReturnsTrue() {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_WithEmptyObjectArrayReturnsTrue() {
        String[] empty = new String[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_WithNonEmptyArrayReturnsFalse() {
        int[] numbers = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(numbers));

        String[] strings = {"a"};
        assertFalse(ArrayUtilities.isEmpty(strings));
    }

    /* -------------------------------------------------------
     *  size() tests
     * ------------------------------------------------------- */

    @Test
    public void testSize_WithNullReturnsZero() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_WithVariousArrays() {
        assertEquals(0, ArrayUtilities.size(new Object[0]));
        assertEquals(3, ArrayUtilities.size(new int[]{1, 2, 3}));
        assertEquals(2, ArrayUtilities.size(new String[]{"x", "y"}));
    }

    /* -------------------------------------------------------
     *  shallowCopy() tests
     * ------------------------------------------------------- */

    @Test
    public void testShallowCopy_NullReturnsNull() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_ValidArrayCreatesClone() {
        String[] original = {"a", "b", "c"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        // Different object reference
        assertNotSame(original, copy);
        // Same content
        assertArrayEquals(original, copy);
        // Verify shallow semantics (same element references)
        assertSame(original[0], copy[0]);
    }

    /* -------------------------------------------------------
     *  createArray() tests
     * ------------------------------------------------------- */

    @Test
    public void testCreateArray_WithElements() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
    }

    @Test
    public void testCreateArray_WithNullElements() {
        String[] array = ArrayUtilities.createArray("first", null, "third");
        assertEquals(3, array.length);
        assertEquals("first", array[0]);
        assertNull(array[1]);
        assertEquals("third", array[2]);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArray_NullArrayArgumentThrows() {
        // Directly pass null as the varargs array – this triggers NPE before method body.
        ArrayUtilities.<String>createArray((String[]) null);
    }

    /* -------------------------------------------------------
     *  addAll() tests
     * ------------------------------------------------------- */

    @Test
    public void testAddAll_BothNullReturnsNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNullReturnsCopyOfSecond() {
        String[] second = {"x", "y"};
        String[] result = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, result);
        assertNotSame(second, result);
    }

    @Test
    public void testAddAll_SecondNullReturnsCopyOfFirst() {
        Integer[] first = {1, 2, 3};
        Integer[] result = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, result);
        assertNotSame(first, result);
    }

    @Test
    public void testAddAll_BothEmptyReturnsEmpty() {
        Integer[] empty1 = new Integer[0];
        Integer[] empty2 = new Integer[0];
        Integer[] result = ArrayUtilities.addAll(empty1, empty2);
        assertArrayEquals(new Integer[0], result);
    }

    @Test
    public void testAddAll_WithNullElementsPreserved() {
        String[] a = {null, "a"};
        String[] b = {"b", null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, "a", "b", null}, result);
    }

    @Test
    public void testAddAll_OrderIsPreserved() {
        String[] first = {"first1", "first2"};
        String[] second = {"second1", "second2"};
        String[] result = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new String[]{"first1", "first2", "second1", "second2"}, result);
    }

    /* -------------------------------------------------------
     *  removeItem() tests
     * ------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArrayThrowsNPE() {
        ArrayUtilities.removeItem(null, 0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndexThrows() {
        String[] data = {"a", "b"};
        ArrayUtilities.removeItem(data, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexEqualToLengthThrows() {
        String[] data = {"a", "b"};
        ArrayUtilities.removeItem(data, 2);
    }

    @Test
    public void testRemoveItem_RemoveMiddleElement() {
        Integer[] source = {1, 2, 3, 4};
        Integer[] expected = {1, 2, 4};
        Integer[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(expected, result);
    }

    @Test
    public void testRemoveItem_RemoveFirstElement() {
        String[] source = {"first", "second", "third"};
        String[] expected = {"second", "third"};
        String[] result = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(expected, result);
    }

    @Test
    public void testRemoveItem_RemoveLastElement() {
        String[] source = {"one", "two", "three"};
        String[] expected = {"one", "two"};
        String[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(expected, result);
    }

    /* -------------------------------------------------------
     *  getArraySubset() tests
     * ------------------------------------------------------- */

    @Test
    public void testGetArraySubset_NormalRange() {
        String[] source = {"a", "b", "c", "d", "e"};
        String[] expected = {"b", "c", "d"};
        String[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(expected, result);
    }

    @Test
    public void testGetArraySubset_EmptyResultWhenStartEqualsEnd() {
        Integer[] source = {10, 20, 30};
        Integer[] result = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals(0, result.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartNegativeThrows() {
        String[] source = {"x", "y"};
        ArrayUtilities.getArraySubset(source, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndBeyondLengthThrows() {
        String[] source = {"x", "y"};
        ArrayUtilities.getArraySubset(source, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEndThrows() {
        String[] source = {"x", "y", "z"};
        ArrayUtilities.getArraySubset(source, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArrayThrows() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* -------------------------------------------------------
     *  toArray() tests
     * ------------------------------------------------------- */

    @Test
    public void testToArray_WithNonEmptyCollection() {
        List<String> list = new ArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        String[] result = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, result);
        // Ensure the returned array is exactly of type String[]
        assertThat(result, instanceOf(String[].class));
    }

    @Test
    public void testToArray_WithEmptyCollectionReturnsEmptyArray() {
        Collection<Integer> empty = new ArrayList<>();
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, result.length);
        assertThat(result, instanceOf(Integer[].class));
    }

    @Test
    public void testToArray_ElementAssignmentViaArraySet() {
        // Use a collection containing different runtime types to ensure Array.set works.
        Collection<Number> numbers = new ArrayList<>();
        numbers.add(1);          // Integer
        numbers.add(2L);         // Long
        numbers.add(3.5f);       // Float

        Number[] result = ArrayUtilities.toArray(Number.class, numbers);
        assertEquals(3, result.length);
        assertThat(result[0], instanceOf(Integer.class));
        assertThat(result[1], instanceOf(Long.class));
        assertThat(result[2], instanceOf(Float.class));
    }

    /* -------------------------------------------------------
     *  Constant arrays tests (sanity checks)
     * ------------------------------------------------------- */

    @Test
    public void testEmptyObjectArray_IsImmutableAndEmpty() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        // Attempting to modify should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = new Object();
            fail("Expected ArrayIndexOutOfBoundsException when writing to EMPTY_OBJECT_ARRAY");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void testEmptyByteArray_IsEmpty() {
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
    }

    @Test
    public void testEmptyCharArray_IsEmpty() {
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
    }

    @Test
    public void testEmptyCharacterArray_IsEmpty() {
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
    }

    @Test
    public void testEmptyClassArray_IsEmpty() {
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
