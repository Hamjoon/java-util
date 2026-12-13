package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ArrayUtilities}.
 * Covers every public static method, including edge‑cases such as
 * <ul>
 *   <li>null inputs</li>
 *   <li>empty arrays</li>
 *   <li>primitive array handling for {@code isEmpty} and {@code size}</li>
 *   <li>type preservation for {@code addAll}</li>
 *   <li>correct copying semantics for {@code shallowCopy}</li>
 *   <li>behaviour of {@code createArray}, {@code removeItem}, {@code getArraySubset}
 *       and {@code toArray}</li>
 * </ul>
 */
public class ArrayUtilitiesTest
{
    /* --------------------------------------------------------------------- */
    /*  isEmpty()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmpty_NullArray_ReturnsTrue()
    {
        assertTrue(ArrayUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyObjectArray_ReturnsTrue()
    {
        Object[] empty = new Object[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyObjectArray_ReturnsFalse()
    {
        String[] arr = {"a", "b"};
        assertFalse(ArrayUtilities.isEmpty(arr));
    }

    @Test
    public void testIsEmpty_EmptyPrimitiveArray_ReturnsTrue()
    {
        int[] empty = new int[0];
        assertTrue(ArrayUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyPrimitiveArray_ReturnsFalse()
    {
        byte[] bytes = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(bytes));
    }

    /* --------------------------------------------------------------------- */
    /*  size()                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSize_NullArray_ReturnsZero()
    {
        assertEquals(0, ArrayUtilities.size(null));
    }

    @Test
    public void testSize_EmptyArray_ReturnsZero()
    {
        String[] empty = new String[0];
        assertEquals(0, ArrayUtilities.size(empty));
    }

    @Test
    public void testSize_NonEmptyArray_ReturnsLength()
    {
        Integer[] ints = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(ints));
    }

    @Test
    public void testSize_PrimitiveArray_ReturnsLength()
    {
        char[] chars = {'a', 'b', 'c'};
        assertEquals(3, ArrayUtilities.size(chars));
    }

    /* --------------------------------------------------------------------- */
    /*  shallowCopy()                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testShallowCopy_NullInput_ReturnsNull()
    {
        assertNull(ArrayUtilities.shallowCopy(null));
    }

    @Test
    public void testShallowCopy_ValidArray_ReturnsClone()
    {
        String[] original = {"x", "y", "z"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        // Different instance but same content
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);

        // Modifying the copy does not affect the original (shallow, not deep)
        copy[0] = "changed";
        assertEquals("changed", copy[0]);
        assertEquals("x", original[0]);
    }

    /* --------------------------------------------------------------------- */
    /*  createArray()                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateArray_WithElements_ReturnsArray()
    {
        String[] result = ArrayUtilities.createArray("one", "two", "three");
        assertArrayEquals(new String[] {"one", "two", "three"}, result);
    }

    @Test
    public void testCreateArray_WithNullElements_HandlesNulls()
    {
        Integer[] result = ArrayUtilities.createArray(1, null, 3);
        assertArrayEquals(new Integer[] {1, null, 3}, result);
    }

    @Test
    public void testCreateArray_EmptyVarargs_ReturnsEmptyArray()
    {
        Double[] result = ArrayUtilities.createArray();
        assertEquals(0, result.length);
    }

    /* --------------------------------------------------------------------- */
    /*  addAll()                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAll_BothNull_ReturnsNull()
    {
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    public void testAddAll_FirstNull_ReturnsCopyOfSecond()
    {
        String[] second = {"a", "b"};
        String[] result = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, result);
        assertNotSame(second, result); // must be a new array (clone)
    }

    @Test
    public void testAddAll_SecondNull_ReturnsCopyOfFirst()
    {
        Integer[] first = {1, 2, 3};
        Integer[] result = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, result);
        assertNotSame(first, result);
    }

    @Test
    public void testAddAll_BothNonNull_ConcatenatesInOrder()
    {
        String[] a = {"a", "b"};
        String[] b = {"c", "d", "e"};
        String[] result = ArrayUtilities.addAll(a, b);

        assertArrayEquals(new String[] {"a", "b", "c", "d", "e"}, result);
        // Ensure a new array instance is created
        assertNotSame(a, result);
        assertNotSame(b, result);
        // Verify component type is the same as the first array's component type
        assertEquals(a.getClass().getComponentType(), result.getClass().getComponentType());
    }

    @Test
    public void testAddAll_WithNullElements_InResult()
    {
        String[] a = {null};
        String[] b = {null};
        String[] result = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[] {null, null}, result);
    }

    @Test
    public void testAddAll_EmptyArrays_ReturnsEmptyArray()
    {
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result = ArrayUtilities.addAll(empty1, empty2);
        assertArrayEquals(new String[0], result);
        // New array, not the same instance as either input
        assertNotSame(empty1, result);
        assertNotSame(empty2, result);
    }

    /* --------------------------------------------------------------------- */
    /*  removeItem()                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveItem_RemoveMiddleElement()
    {
        String[] source = {"first", "removeMe", "last"};
        String[] result = ArrayUtilities.removeItem(source, 1);
        assertArrayEquals(new String[] {"first", "last"}, result);
    }

    @Test
    public void testRemoveItem_RemoveFirstElement()
    {
        Integer[] source = {10, 20, 30};
        Integer[] result = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new Integer[] {20, 30}, result);
    }

    @Test
    public void testRemoveItem_RemoveLastElement()
    {
        Character[] source = {'a', 'b', 'c'};
        Character[] result = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Character[] {'a', 'b'}, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testRemoveItem_InvalidPosition_Throws()
    {
        String[] source = {"only"};
        // Position 5 is out of bounds – should throw
        ArrayUtilities.removeItem(source, 5);
    }

    /* --------------------------------------------------------------------- */
    /*  getArraySubset()                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetArraySubset_FullRange()
    {
        Integer[] source = {1, 2, 3, 4};
        Integer[] result = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, result);
        assertNotSame(source, result); // copy, not same reference
    }

    @Test
    public void testGetArraySubset_SubRange()
    {
        String[] source = {"zero", "one", "two", "three", "four"};
        String[] expected = {"one", "two", "three"};
        String[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(expected, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetArraySubset_InvalidRange_Throws()
    {
        String[] source = {"a", "b"};
        // end index beyond length
        ArrayUtilities.getArraySubset(source, 0, 5);
    }

    /* --------------------------------------------------------------------- */
    /*  toArray()                                                             */
    /* --------------------------------------------------------------------- */

    /** Simple POJO used for collection‑to‑array conversion tests. */
    private static final class Person
    {
        private final String name;

        Person(String name) { this.name = name; }

        @Override
        public boolean equals(Object o)
        {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person other = (Person) o;
            return name.equals(other.name);
        }

        @Override
        public int hashCode() { return name.hashCode(); }

        @Override
        public String toString() { return "Person{" + name + '}'; }
    }

    @Test
    public void testToArray_ConvertsCollectionToTypedArray()
    {
        List<Person> people = new ArrayList<>();
        people.add(new Person("Alice"));
        people.add(new Person("Bob"));

        Person[] array = ArrayUtilities.toArray(Person.class, people);

        assertThat(array, arrayWithSize(2));
        assertArrayEquals(people.toArray(new Person[0]), array);
        // Verify that the array elements are the same instances as in the collection
        assertSame(people.get(0), array[0]);
        assertSame(people.get(1), array[1]);
    }

    @Test
    public void testToArray_EmptyCollection_ReturnsEmptyArray()
    {
        Collection<String> empty = new ArrayList<>();
        String[] result = ArrayUtilities.toArray(String.class, empty);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToArray_WithNullElements_HandlesCorrectly()
    {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("value");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertArrayEquals(new String[] {null, "value"}, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks for constant empty arrays                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyConstantArrays_AreImmutableAndZeroLength()
    {
        assertEquals(0, ArrayUtilities.EMPTY_OBJECT_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_BYTE_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHAR_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CHARACTER_ARRAY.length);
        assertEquals(0, ArrayUtilities.EMPTY_CLASS_ARRAY.length);
    }
}
