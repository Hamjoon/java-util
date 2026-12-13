package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link ArrayUtilities}.
 */
public class ArrayUtilitiesTest {

    /* -------------------------------------------------------
     * isEmpty() tests
     * ------------------------------------------------------- */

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
    public void testIsEmpty_EmptyPrimitiveArray() {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyArray() {
        String[] arr = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    /* -------------------------------------------------------
     * size() tests
     * ------------------------------------------------------- */

    @Test
    public void testSize_NullArray() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_EmptyArray() {
        double[] empty = new double[0];
        assertEquals(0, ArrayUtilities.size(empty));
    }

    @Test
    public void testSize_NonEmptyArray() {
        Integer[] ints = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(ints));
    }

    /* -------------------------------------------------------
     * shallowCopy() tests
     * ------------------------------------------------------- */

    @Test
    public void testShallowCopy_NullArray() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_CloneIntegrity() {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("shallowCopy must return a new array instance", original, copy);
        assertArrayEquals(original, copy);
        // Mutate original reference values – should not affect copy
        original[0] = "changed";
        assertEquals("changed", original[0]);
        assertEquals("x", copy[0]);
    }

    /* -------------------------------------------------------
     * createArray() tests
     * ------------------------------------------------------- */

    @Test
    public void testCreateArray_VariousElements() {
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
        String[] strings = ArrayUtilities.createArray("a", "b");
        assertArrayEquals(new String[]{"a", "b"}, strings);
    }

    @Test
    public void testCreateArray_WithNullElements() {
        String[] arr = ArrayUtilities.createArray("first", null, "third");
        assertEquals(3, arr.length);
        assertNull(arr[1]);
        assertArrayEquals(new String[]{"first", null, "third"}, arr);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateArray_NullArrayArgument() {
        // Explicitly pass a null array to trigger NPE
        ArrayUtilities.createArray((Object[]) null);
    }

    /* -------------------------------------------------------
     * addAll() tests
     * ------------------------------------------------------- */

    @Test
    public void testAddAll_BothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNull() {
        String[] second = {"only"};
        String[] result = ArrayUtilities.addAll(null, second);
        assertNotSame(second, result);
        assertArrayEquals(second, result);
    }

    @Test
    public void testAddAll_SecondNull() {
        Integer[] first = {1, 2};
        Integer[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    public void testAddAll_BothEmpty() {
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result = ArrayUtilities.addAll(empty1, empty2);
        assertEquals(0, result.length);
        assertArrayEquals(new String[0], result);
    }

    @Test
    public void testAddAll_WithNullElements() {
        Integer[] a = {null};
        Integer[] b = {null};
        Integer[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new Integer[]{null, null}, result);
    }

    @Test
    public void testAddAll_NormalCase() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d", "e"};
        String[] result = ArrayUtilities.addAll(a, b);
        assertEquals(5, result.length);
        assertArrayEquals(new String[]{"a", "b", "c", "d", "e"}, result);
        // Ensure result is a new instance
        assertNotSame(a, result);
        assertNotSame(b, result);
    }

    @Test
    public void testAddAll_IndependenceFromOriginals() {
        String[] a = {"x"};
        String[] b = {"y"};
        String[] result = ArrayUtilities.addAll(a, b);
        // modify original arrays
        a[0] = "changedA";
        b[0] = "changedB";
        // result must stay unchanged
        assertArrayEquals(new String[]{"x", "y"}, result);
    }

    /* -------------------------------------------------------
     * removeItem() tests
     * ------------------------------------------------------- */

    @Test
    public void testRemoveItem_MiddleElement() {
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] result = ArrayUtilities.removeItem(source, 2); // remove '3'
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, result);
    }

    @Test
    public void testRemoveItem_FirstElement() {
        String[] source = {"first", "second", "third"};
        String[] result = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new String[]{"second", "third"}, result);
    }

    @Test
    public void testRemoveItem_LastElement() {
        Double[] source = {1.1, 2.2, 3.3};
        Double[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Double[]{1.1, 2.2}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_NegativeIndex() {
        String[] source = {"a", "b"};
        ArrayUtilities.removeItem(source, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_IndexEqualLength() {
        String[] source = {"a", "b"};
        ArrayUtilities.removeItem(source, 2);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItem_NullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* -------------------------------------------------------
     * getArraySubset() tests
     * ------------------------------------------------------- */

    @Test
    public void testGetArraySubset_NormalRange() {
        String[] source = {"a", "b", "c", "d", "e"};
        String[] subset = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, subset);
    }

    @Test
    public void testGetArraySubset_WholeArray() {
        Integer[] source = {10, 20, 30};
        Integer[] subset = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, subset);
        assertNotSame(source, subset);
    }

    @Test
    public void testGetArraySubset_EmptyResult() {
        String[] source = {"x", "y"};
        String[] subset = ArrayUtilities.getArraySubset(source, 1, 1);
        assertEquals(0, subset.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartNegative() {
        String[] source = {"a", "b"};
        ArrayUtilities.getArraySubset(source, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_EndTooLarge() {
        String[] source = {"a", "b"};
        ArrayUtilities.getArraySubset(source, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_StartGreaterThanEnd() {
        String[] source = {"a", "b", "c"};
        ArrayUtilities.getArraySubset(source, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubset_NullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* -------------------------------------------------------
     * toArray() tests
     * ------------------------------------------------------- */

    @Test
    public void testToArray_StringCollection() {
        List<String> list = new ArrayList<>();
        list.add("alpha");
        list.add("beta");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"alpha", "beta"}, result);
        // Verify component type
        assertEquals(String.class, result.getClass().getComponentType());
    }

    @Test
    public void testToArray_EmptyCollection() {
        List<Integer> empty = new ArrayList<>();
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals(0, result.length);
        assertEquals(Integer.class, result.getClass().getComponentType());
    }

    @Test
    public void testToArray_WithNullElements() {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("nonNull");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertEquals(2, result.length);
        assertNull(result[0]);
        assertEquals("nonNull", result[1]);
    }

    @Test(expected = NullPointerException.class)
    public void testToArray_NullCollection() {
        ArrayUtilities.toArray(Object.class, null);
    }

    @Test
    public void testToArray_DifferentTypes() {
        // Use a custom type to ensure generic handling works
        class Person {
            final String name;
            Person(String n) { this.name = n; }
            @Override
            public boolean equals(Object o) {
                return (o instanceof Person) && ((Person) o).name.equals(this.name);
            }
        }
        List<Person> people = new ArrayList<>();
        people.add(new Person("John"));
        people.add(new Person("Jane"));
        Person[] result = ArrayUtilities.toArray(Person.class, people);
        assertArrayEquals(new Person[]{new Person("John"), new Person("Jane")}, result);
        assertEquals(Person.class, result.getClass().getComponentType());
    }

    /* -------------------------------------------------------
     * Constant immutability checks (basic sanity)
     * ------------------------------------------------------- */

    @Test
    public void testEmptyObjectArray_IsImmutable() {
        // Attempt to modify should throw ArrayStoreException because length is zero
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = new Object();
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException | ArrayStoreException ignored) {
            // Expected
        }
    }

    @Test
    public void testEmptyByteArray_LengthZero() {
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
    }
}
