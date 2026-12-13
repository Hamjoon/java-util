package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * JUnit‑4 test suite for {@link ConcurrentSet}.
 *
 * The tests are grouped by the public API they exercise:
 *
 * <ul>
 *   <li>Construction & basic queries (size, isEmpty, iterator, toArray)</li>
 *   <li>Mutating operations (add, remove, addAll, removeAll, retainAll, clear)</li>
 *   <li>Null handling – the class stores a sentinel for {@code null}</li>
 *   <li>Object contract methods (equals, hashCode, toString)</li>
 *   <li>Edge‑case / exceptional scenarios (self‑reference, incompatible types, array sizing)</li>
 * </ul>
 *
 * All tests use only the public constructors and methods defined in {@code ConcurrentSet}
 * and the Java standard library – no mocking or subclassing is performed.
 */
public class ConcurrentSetTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Construction & basic read‑only API                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsIncludingNull() {
        List<String> src = Arrays.asList("a", null, "b");
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testSetConstructorCopiesElementsIncludingNull() {
        Set<String> src = java.util.Collections.singleton(null);
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
    }

    @Test
    public void testIteratorAndRemove() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        it.remove();                       // remove element 1 via iterator
        assertFalse(set.contains(1));
        assertEquals(1, set.size());
    }

    @Test
    public void testToArrayWithoutNulls() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        set.add("y");
        Object[] arr = set.toArray();
        assertThat(arr, arrayContainingInAnyOrder("x", "y"));
    }

    @Test
    public void testToArrayWithNulls() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        set.add("z");
        Object[] arr = set.toArray();
        assertThat(arr, arrayContainingInAnyOrder(null, "z"));
    }

    @Test
    public void testToArrayTypedExactSize() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        String[] dest = new String[2];
        String[] result = set.toArray(dest);
        assertSame("Returned array should be the supplied one when size matches", dest, result);
        assertThat(result, arrayContainingInAnyOrder("a", "b"));
    }

    @Test
    public void testToArrayTypedLargerDestination() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("c");
        String[] dest = new String[5];
        String[] result = set.toArray(dest);
        assertSame("Returned array should be the supplied one when it is larger", dest, result);
        assertEquals("c", result[0]);
        assertNull("Element after the last one must be null", result[1]);
    }

    @Test
    public void testToArrayTypedSmallerDestination() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("d");
        set.add("e");
        String[] dest = new String[1];
        String[] result = set.toArray(dest);
        assertNotSame("Returned array must be a new array when supplied one is too small", dest, result);
        assertEquals(2, result.length);
        assertThat(result, arrayContainingInAnyOrder("d", "e"));
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Mutating operations                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContains() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("hello"));
        assertTrue(set.contains("hello"));
        // Adding duplicate must return false
        assertFalse(set.add("hello"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        // Duplicate null should not be added again
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveExistingAndNonExisting() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(10);
        set.add(20);
        assertTrue(set.remove(10));
        assertFalse(set.contains(10));
        assertFalse(set.remove(30)); // not present
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    @Test
    public void testAddAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> list = Arrays.asList("a", "b", null, "a");
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", null)));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", "y", null));
        assertTrue(set.removeAll(Arrays.asList("y", null)));
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("p", "q", "r", null));
        // retain only "q" and null
        assertTrue(set.retainAll(Arrays.asList("q", null)));
        assertEquals(2, set.size());
        assertTrue(set.contains("q"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("p"));
        assertFalse(set.contains("r"));
    }

    @Test
    public void testClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Contract methods (equals, hashCode, toString)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameContents() {
        ConcurrentSet<String> a = new ConcurrentSet<>(Arrays.asList("1", null, "2"));
        ConcurrentSet<String> b = new ConcurrentSet<>();
        b.addAll(Arrays.asList("2", "1", null));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentSizes() {
        ConcurrentSet<String> a = new ConcurrentSet<>(Arrays.asList("a", "b"));
        ConcurrentSet<String> b = new ConcurrentSet<>(Arrays.asList("a"));
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithNonSetObject() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testEqualsHandlesClassCastExceptionGracefully() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x"));
        // The other collection contains an Integer; iteration will cause a ClassCastException
        Set<Integer> other = java.util.Collections.singleton(1);
        assertFalse(set.equals(other));
    }

    @Test
    public void testHashCodeWithNulls() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        set.add("abc");
        int expected = 0 + "abc".hashCode(); // null contributes 0
        assertEquals(expected, set.hashCode());
    }

    @Test
    public void testToStringEmpty() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("{}", set.toString());
    }

    @Test
    public void testToStringNonEmpty() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("foo");
        set.add(null);
        String s = set.toString();
        // Order is not guaranteed, so check both possible orders
        assertTrue(s.equals("{foo, null}") || s.equals("{null, foo}"));
    }

    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(set); // add the set itself
        assertEquals("{(this Set)}", set.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Edge cases / exceptional scenarios                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testContainsIncompatibleTypeThrows() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("hello");
        // The cast (T) o inside contains will fail for an Integer
        set.contains(123);
    }

    @Test(expected = ClassCastException.class)
    public void testRemoveIncompatibleTypeThrows() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("world");
        // The cast (T) o inside remove will fail for a Double
        set.remove(3.14);
    }

    @Test
    public void testRetainAllWithNullAndSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(null);
        set.add(set);
        // Retain only null – self reference should be removed
        assertTrue(set.retainAll(Arrays.asList((Object) null)));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
        assertFalse(set.contains(set));
    }

    @Test
    public void testAddAllWithEmptyCollectionReturnsFalse() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertFalse(set.addAll(new ArrayList<>()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithEmptyCollectionReturnsFalse() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        assertFalse(set.removeAll(new ArrayList<>()));
        assertEquals(1, set.size());
    }

    @Test
    public void testRetainAllWithEmptyCollectionClearsSet() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertTrue(set.retainAll(new ArrayList<>()));
        assertTrue(set.isEmpty());
    }
}
