package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ArrayUtilitiesTest {

    /* ---------- isEmpty ---------- */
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
    public void testIsEmptyWithNonEmptyArray() {
        String[] data = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(data));
    }

    @Test
    public void testIsEmptyWithPrimitiveArray() {
        int[] ints = new int[0];
        assertTrue(ArrayUtilities.isEmpty(ints));
        int[] nonEmpty = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(nonEmpty));
    }

    /* ---------- size ---------- */
    @Test
    public void testSizeWithNull() {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSizeWithObjectArray() {
        String[] arr = {"x", "y", "z"};
        assertEquals(3, ArrayUtilities.size(arr));
    }

    @Test
    public void testSizeWithPrimitiveArray() {
        double[] d = {1.0, 2.0};
        assertEquals(2, ArrayUtilities.size(d));
    }

    /* ---------- shallowCopy ---------- */
    @Test
    public void testShallowCopyNull() {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopyCreatesNewArray() {
        Integer[] original = {1, 2, 3};
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // verify shallow nature (same element references)
        assertSame(original[0], copy[0]);
    }

    @Test
    public void testShallowCopyWithMutableElements() {
        StringBuilder sb = new StringBuilder("test");
        StringBuilder[] arr = {sb};
        StringBuilder[] copy = ArrayUtilities.shallowCopy(arr);
        assertNotSame(arr, copy);
        // both arrays contain the same mutable object
        copy[0].append("-modified");
        assertEquals("test-modified", arr[0].toString());
    }

    /* ---------- createArray ---------- */
    @Test
    public void testCreateArrayWithElements() {
        String[] result = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    public void testCreateArrayEmpty() {
        Integer[] empty = ArrayUtilities.createArray();
        assertNotNull(empty);
        assertEquals(0, empty.length);
    }

    @Test
    public void testCreateArrayWithNullElement() {
        String[] withNull = ArrayUtilities.createArray("first", null, "last");
        assertArrayEquals(new String[]{"first", null, "last"}, withNull);
    }

    /* ---------- addAll ---------- */
    @Test
    public void testAddAllBothNull() {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAllFirstNullSecondNonNull() {
        Integer[] second = {4, 5};
        Integer[] result = ArrayUtilities.addAll(null, second);
        assertNotSame(second, result);
        assertArrayEquals(second, result);
    }

    @Test
    public void testAddAllFirstNonNullSecondNull() {
        String[] first = {"x", "y"};
        String[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    public void testAddAllBothNonNull() {
        String[] a = {"a", "b"};
        String[] b = {"c", "d"};
        String[] combined = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, combined);
        // ensure new array is independent
        a[0] = "changed";
        assertEquals("a", combined[0]);
    }

    @Test
    public void testAddAllWithEmptyArrays() {
        Integer[] empty1 = new Integer[0];
        Integer[] empty2 = new Integer[0];
        Integer[] result = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    /* ---------- removeItem ---------- */
    @Test
    public void testRemoveItemMiddle() {
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expected = {1, 2, 4, 5};
        Integer[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(expected, result);
        // original unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, source);
    }

    @Test
    public void testRemoveItemFirst() {
        String[] src = {"first", "second", "third"};
        String[] expected = {"second", "third"};
        assertArrayEquals(expected, ArrayUtilities.removeItem(src, 0));
    }

    @Test
    public void testRemoveItemLast() {
        Character[] src = {'a', 'b', 'c'};
        Character[] expected = {'a', 'b'};
        assertArrayEquals(expected, ArrayUtilities.removeItem(src, 2));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemNegativeIndex() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, -1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItemIndexEqualToLength() {
        Integer[] src = {1, 2, 3};
        ArrayUtilities.removeItem(src, 3);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveItemNullArray() {
        ArrayUtilities.removeItem(null, 0);
    }

    /* ---------- getArraySubset ---------- */
    @Test
    public void testGetArraySubsetNormalRange() {
        String[] src = {"a", "b", "c", "d", "e"};
        String[] subset = ArrayUtilities.getArraySubset(src, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, subset);
    }

    @Test
    public void testGetArraySubsetFullRange() {
        Integer[] src = {10, 20, 30};
        Integer[] subset = ArrayUtilities.getArraySubset(src, 0, src.length);
        assertArrayEquals(src, subset);
        assertNotSame(src, subset);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetStartNegative() {
        String[] src = {"x", "y"};
        ArrayUtilities.getArraySubset(src, -1, 1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetEndBeyondLength() {
        String[] src = {"x", "y"};
        ArrayUtilities.getArraySubset(src, 0, 3);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubsetStartGreaterThanEnd() {
        String[] src = {"x", "y", "z"};
        ArrayUtilities.getArraySubset(src, 2, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetArraySubsetNullArray() {
        ArrayUtilities.getArraySubset(null, 0, 1);
    }

    /* ---------- toArray ---------- */
    @Test
    public void testToArrayWithStringCollection() {
        List<String> list = Arrays.asList("alpha", "beta", "gamma");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, arr);
        // verify runtime type
        assertThat(arr.getClass().getComponentType(), equalTo((Class<?>)String.class));
    }

    @Test
    public void testToArrayEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        Integer[] arr = ArrayUtilities.toArray(Integer.class, empty);
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayWithCustomClass() {
        class Person {
            final String name;
            Person(String n) { this.name = n; }
            @Override public boolean equals(Object o) {
                return (o instanceof Person) && ((Person)o).name.equals(this.name);
            }
        }
        List<Person> people = Arrays.asList(new Person("John"), new Person("Jane"));
        Person[] arr = ArrayUtilities.toArray(Person.class, people);
        assertArrayEquals(people.toArray(new Person[0]), arr);
        assertThat(arr.getClass().getComponentType(), equalTo((Class<?>)Person.class));
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayNullCollection() {
        ArrayUtilities.toArray(Object.class, null);
    }

    /* ---------- Immutable EMPTY_* constants ---------- */
    @Test
    public void testEmptyObjectArrayIsImmutable() {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        // Attempt to modify should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.EMPTY_OBJECT_ARRAY[0] = new Object();
            fail("Should have thrown ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void testEmptyByteArrayLength() {
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
    }

    @Test
    public void testEmptyCharArrayLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
    }

    @Test
    public void testEmptyCharacterArrayLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
    }

    @Test
    public void testEmptyClassArrayLength() {
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
