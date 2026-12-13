package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.*;

public class ArrayUtilitiesTest {

    /* -------------------------------------------------------
     *  isEmpty() and size()
     * ------------------------------------------------------- */
    @Test
    public void testIsEmptyAndSizeWithObjectArrays() {
        String[] nullArray = null;
        String[] empty = new String[0];
        String[] three = new String[]{"a", "b", "c"};

        assertTrue(ArrayUtilities.isEmpty(nullArray));
        assertTrue(ArrayUtilities.isEmpty(empty));
        assertFalse(ArrayUtilities.isEmpty(three));

        assertEquals(0, ArrayUtilities.size(nullArray));
        assertEquals(0, ArrayUtilities.size(empty));
        assertEquals(3, ArrayUtilities.size(three));
    }

    @Test
    public void testIsEmptyAndSizeWithPrimitiveArrays() {
        int[] nullInt = null;
        int[] emptyInt = new int[0];
        int[] numbers = new int[]{1, 2, 3, 4};

        assertTrue(ArrayUtilities.isEmpty(nullInt));
        assertTrue(ArrayUtilities.isEmpty(emptyInt));
        assertFalse(ArrayUtilities.isEmpty(numbers));

        assertEquals(0, ArrayUtilities.size(nullInt));
        assertEquals(0, ArrayUtilities.size(emptyInt));
        assertEquals(4, ArrayUtilities.size(numbers));
    }

    /* -------------------------------------------------------
     *  shallowCopy()
     * ------------------------------------------------------- */
    @Test
    public void testShallowCopyNull() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopyCreatesNewArray() {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        // Different instance but same content
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);

        // Modifying copy does not affect original (shallow copy of references)
        copy[0] = "changed";
        assertEquals("changed", copy[0]);
        assertEquals("x", original[0]); // original unchanged
    }

    /* -------------------------------------------------------
     *  createArray()
     * ------------------------------------------------------- */
    @Test
    public void testCreateArrayWithElements() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
    }

    @Test
    public void testCreateArrayEmpty() {
        String[] empty = ArrayUtilities.createArray();
        assertNotNull(empty);
        assertEquals(0, empty.length);
    }

    @Test
    public void testCreateArrayWithNullElements() {
        String[] withNull = ArrayUtilities.createArray("a", null, "c");
        assertArrayEquals(new String[]{"a", null, "c"}, withNull);
    }

    /* -------------------------------------------------------
     *  addAll()
     * ------------------------------------------------------- */
    @Test
    public void testAddAllBothNullReturnsNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAllFirstNullReturnsCopyOfSecond() {
        String[] second = {"only"};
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
    public void testAddAllBothEmpty() {
        String[] a = new String[0];
        String[] b = new String[0];
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[0], result);
    }

    @Test
    public void testAddAllWithNullElements() {
        String[] a = {null};
        String[] b = {null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, null}, result);
    }

    @Test
    public void testAddAllPreservesOrderAndCreatesNewInstance() {
        String[] first = {"a", "b", "c"};
        String[] second = {"1", "2", "3"};
        String[] combined = ArrayUtilities.addAll(first, second);

        assertArrayEquals(new String[]{"a", "b", "c", "1", "2", "3"}, combined);
        // Ensure a new array was allocated (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);
    }

    /* -------------------------------------------------------
     *  removeItem()
     * ------------------------------------------------------- */
    @Test
    public void testRemoveItemMiddle() {
        String[] src = {"zero", "one", "two", "three"};
        String[] result = ArrayUtilities.removeItem(src, 2); // remove "two"
        assertArrayEquals(new String[]{"zero", "one", "three"}, result);
    }

    @Test
    public void testRemoveItemFirst() {
        Integer[] src = {10, 20, 30};
        Integer[] result = ArrayUtilities.removeItem(src, 0);
        assertArrayEquals(new Integer[]{20, 30}, result);
    }

    @Test
    public void testRemoveItemLast() {
        Character[] src = {'a', 'b', 'c'};
        Character[] result = ArrayUtilities.removeItem(src, 2);
        assertArrayEquals(new Character[]{'a', 'b'}, result);
    }

    /* -------------------------------------------------------
     *  getArraySubset()
     * ------------------------------------------------------- */
    @Test
    public void testGetArraySubsetFullRange() {
        Long[] src = {1L, 2L, 3L, 4L};
        Long[] subset = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, subset);
        // Should be a new array instance
        assertNotSame(src, subset);
    }

    @Test
    public void testGetArraySubsetPartial() {
        String[] src = {"alpha", "beta", "gamma", "delta"};
        String[] sub = ArrayUtilities.getArraySubset(src, 1, 3);
        assertArrayEquals(new String[]{"beta", "gamma"}, sub);
    }

    @Test
    public void testGetArraySubsetEmpty() {
        String[] src = {"only"};
        String[] sub = ArrayUtilities.getArraySubset(src, 0, 0);
        assertEquals(0, sub.length);
    }

    /* -------------------------------------------------------
     *  toArray()
     * ------------------------------------------------------- */
    @Test
    public void testToArrayWithStringCollection() {
        List<String> list = Arrays.asList("x", "y", "z");
        String[] array = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"x", "y", "z"}, array);
        // Verify the returned array is of the requested component type
        assertEquals(String.class, array.getClass().getComponentType());
    }

    @Test
    public void testToArrayWithCustomClass() {
        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override public boolean equals(Object o) {
                return (o instanceof Person) && ((Person) o).name.equals(this.name);
            }
        }

        List<Person> people = new ArrayList<>();
        people.add(new Person("Alice"));
        people.add(new Person("Bob"));

        Person[] array = ArrayUtilities.toArray(Person.class, people);
        assertEquals(2, array.length);
        assertThat(Arrays.asList(array), contains(new Person("Alice"), new Person("Bob")));
    }

    @Test
    public void testToArrayEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] array = ArrayUtilities.toArray(Integer.class, empty);
        assertNotNull(array);
        assertEquals(0, array.length);
    }

    /* -------------------------------------------------------
     *  Constants sanity checks (optional)
     * ------------------------------------------------------- */
    @Test
    public void testEmptyConstantArraysAreImmutableLengthZero() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
