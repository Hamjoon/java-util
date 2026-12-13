package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArrayUtilities}.
 *
 * The suite covers:
 * <ul>
 *   <li>Null‑safety and empty‑array handling for {@code isEmpty} and {@code size}.</li>
 *   <li>Correct cloning behaviour of {@code shallowCopy} (including {@code null} input).</li>
 *   <li>Var‑args array creation via {@code createArray} (including {@code null} elements).</li>
 *   <li>All edge‑cases of {@code addAll} – null arguments, empty arrays, type preservation, and immutability of the result.</li>
 *   <li>Element removal with {@code removeItem} (first, middle, last positions).</li>
 *   <li>Sub‑setting with {@code getArraySubset} (full, partial, empty ranges).</li>
 *   <li>Conversion from {@link Collection} to typed arrays with {@code toArray} (including empty collections).</li>
 * </ul>
 *
 * No external libraries are used apart from JUnit‑4 and Hamcrest (both already imported).
 */
public class ArrayUtilitiesTest
{
    /* --------------------------------------------------------------
     *  isEmpty(Object)  &  size(Object)
     * -------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndSizeWithNull() {
        assertTrue(ArrayUtilities.isEmpty(null));
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testIsEmptyAndSizeWithEmptyObjectArray() {
        Object[] empty = new Object[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
        assertEquals(0, ArrayUtilities.size(empty));
    }

    @Test
    public void testIsEmptyAndSizeWithNonEmptyObjectArray() {
        String[] arr = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(arr));
        assertEquals(2, ArrayUtilities.size(arr));
    }

    @Test
    public void testIsEmptyAndSizeWithPrimitiveArrays() {
        int[] ints = {1, 2, 3};
        byte[] bytes = new byte[0];
        char[] chars = {'x'};

        // isEmpty
        assertFalse(ArrayUtilities.isEmpty(ints));
        assertTrue(ArrayUtilities.isEmpty(bytes));
        assertFalse(ArrayUtilities.isEmpty(chars));

        // size
        assertEquals(3, ArrayUtilities.size(ints));
        assertEquals(0, ArrayUtilities.size(bytes));
        assertEquals(1, ArrayUtilities.size(chars));
    }

    /* --------------------------------------------------------------
     *  shallowCopy(T[])
     * -------------------------------------------------------------- */

    @Test
    public void testShallowCopyNullReturnsNull() {
        String[] result = ArrayUtilities.shallowCopy(null);
        assertNull(result);
    }

    @Test
    public void testShallowCopyCreatesNewArray() {
        Integer[] original = {1, 2, 3};
        Integer[] copy = ArrayUtilities.shallowCopy(original);

        // Different object reference
        assertNotSame(original, copy);
        // Same content
        assertArrayEquals(original, copy);
        // Verify shallow (same element references)
        assertSame(original[0], copy[0]);
    }

    /* --------------------------------------------------------------
     *  createArray(T...)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateArrayWithElements() {
        String[] a = ArrayUtilities.createArray("one", "two", "three");
        assertArrayEquals(new String[]{"one", "two", "three"}, a);
    }

    @Test
    public void testCreateArrayWithNoElementsReturnsEmptyArray() {
        Integer[] a = ArrayUtilities.createArray();
        assertNotNull(a);
        assertEquals(0, a.length);
    }

    @Test
    public void testCreateArrayWithNullElements() {
        String[] a = ArrayUtilities.createArray("a", null, "c");
        assertArrayEquals(new String[]{"a", null, "c"}, a);
    }

    /* --------------------------------------------------------------
     *  addAll(T[], T[])
     * -------------------------------------------------------------- */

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
        Integer[] first = {1, 2};
        Integer[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    public void testAddAllBothNonNullConcatenatesInOrder() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d", "e"};
        String[] result = ArrayUtilities.addAll(a, b);

        // Result must be a new array, not the same as either input
        assertNotSame(a, result);
        assertNotSame(b, result);
        // Verify order and length
        assertArrayEquals(new String[]{"a", "b", "c", "d", "e"}, result);
    }

    @Test
    public void testAddAllPreservesComponentTypeOfFirstArray() {
        Number[] numbers = {1, 2.5};
        Integer[] ints = {3, 4};
        Number[] result = ArrayUtilities.addAll(numbers, ints);
        // The runtime component type should be Number (same as first array)
        assertEquals(Number.class, result.getClass().getComponentType());
    }

    @Test
    public void testAddAllWithEmptyArrays() {
        String[] empty = new String[0];
        String[] nonEmpty = {"x"};
        String[] result1 = ArrayUtilities.addAll(empty, nonEmpty);
        String[] result2 = ArrayUtilities.addAll(nonEmpty, empty);

        assertArrayEquals(new String[]{"x"}, result1);
        assertArrayEquals(new String[]{"x"}, result2);
    }

    /* --------------------------------------------------------------
     *  removeItem(T[], int)
     * -------------------------------------------------------------- */

    @Test
    public void testRemoveItemFromMiddle() {
        String[] src = {"a", "b", "c", "d"};
        String[] result = ArrayUtilities.removeItem(src, 2); // remove "c"
        assertArrayEquals(new String[]{"a", "b", "d"}, result);
    }

    @Test
    public void testRemoveItemFromFirst() {
        Integer[] src = {10, 20, 30};
        Integer[] result = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new Integer[]{20, 30}, result);
    }

    @Test
    public void testRemoveItemFromLast() {
        Character[] src = {'x', 'y', 'z'};
        Character[] result = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new Character[]{'x', 'y'}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemWithInvalidIndexThrows() {
        String[] src = {"a", "b"};
        // Position 5 is out of range, should throw
        ArrayUtilities.removeItem(src, 5);
    }

    /* --------------------------------------------------------------
     *  getArraySubset(T[], int, int)
     * -------------------------------------------------------------- */

    @Test
    public void testGetArraySubsetTypicalRange() {
        String[] src = {"zero", "one", "two", "three"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 3);
        assertArrayEquals(new String[]{"one", "two"}, sub);
    }

    @Test
    public void testGetArraySubsetFullRange() {
        Integer[] src = {1, 2, 3};
        Integer[] sub = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, sub);
        // Ensure a new array is returned (different reference)
        assertNotSame(src, sub);
    }

    @Test
    public void testGetArraySubsetEmptyResult() {
        Double[] src = {1.1, 2.2};
        Double[] sub = ArrayUtilities.getArraySubset(src, 1, 1);
        assertEquals(0, sub.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetInvalidIndicesThrows() {
        String[] src = {"a", "b"};
        // start > end should cause the underlying Arrays.copyOfRange to throw
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    /* --------------------------------------------------------------
     *  toArray(Class<T>, Collection<?>)
     * -------------------------------------------------------------- */

    @Test
    public void testToArrayWithSimpleType() {
        Collection<String> coll = new ArrayList<>();
        Collections.addAll(coll, "alpha", "beta");

        String[] result = ArrayUtilities.toArray(String.class, coll);
        assertArrayEquals(new String[]{"alpha", "beta"}, result);
    }

    @Test
    public void testToArrayWithCustomObject() {
        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override public boolean equals(Object o) {
                return (o instanceof Person) && ((Person) o).name.equals(this.name);
            }
        }

        Collection<Person> coll = new ArrayList<>();
        coll.add(new Person("Alice"));
        coll.add(new Person("Bob"));

        Person[] result = ArrayUtilities.toArray(Person.class, coll);
        assertThat(result, arrayContaining(new Person("Alice"), new Person("Bob")));
    }

    @Test
    public void testToArrayWithEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToArrayPreservesComponentType() {
        Collection<Long> coll = new ArrayList<>();
        coll.add(10L);
        Long[] arr = ArrayUtilities.toArray(Long.class, coll);
        assertEquals(Long.class, arr.getClass().getComponentType());
    }

    /* --------------------------------------------------------------
     *  Constants immutability sanity check (not exhaustive)
     * -------------------------------------------------------------- */

    @Test
    public void testEmptyObjectArrayIsImmutableReference() {
        // The constant should be a zero‑length array; attempts to modify should not affect other callers.
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        // Trying to assign a value would throw ArrayIndexOutOfBoundsException – we just verify length remains 0.
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = new Object();
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }
    }
}
