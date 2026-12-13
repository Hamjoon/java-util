package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSetTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including inherited from Set) in ConcurrentSet
     * ---------------------------------------------------------------------- */
    // boolean add(T e)
    // boolean remove(Object o)
    // boolean addAll(Collection<? extends T> c)
    // boolean removeAll(Collection<?> c)
    // boolean retainAll(Collection<?> c)
    // void clear()
    // int size()
    // boolean isEmpty()
    // boolean contains(Object o)
    // boolean containsAll(Collection<?> c)
    // Iterator<T> iterator()
    // Object[] toArray()
    // <T1> T1[] toArray(T1[] a)
    // boolean equals(Object o)
    // int hashCode()
    // String toString()

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAndSize() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("a"));
        assertEquals(1, set.size());
        // adding duplicate should return false and size unchanged
        assertFalse(set.add("a"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testContainsAndIsEmpty() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        set.add(10);
        assertFalse(set.isEmpty());
        assertTrue(set.contains(10));
        assertFalse(set.contains(99));
    }

    @Test
    public void testContainsNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.contains(null));
    }

    @Test
    public void testRemove() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        assertTrue(set.remove("x"));
        assertFalse(set.contains("x"));
        assertEquals(0, set.size());
        // removing non‑existent element returns false
        assertFalse(set.remove("y"));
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
        List<String> list = Arrays.asList("a", "b", "c");
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        // adding the same collection again should return false (no modification)
        assertFalse(set.addAll(list));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b", "c"));
        List<String> toRemove = Arrays.asList("b", "c", "x");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        // removing again should return false
        assertFalse(set.removeAll(toRemove));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b", "c"));
        List<String> retain = Arrays.asList("b", "c", null);
        // null is not present – should be ignored
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));
        // retaining the same collection again -> no modification
        assertFalse(set.retainAll(retain));
    }

    @Test
    public void testContainsAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertTrue(set.containsAll(Arrays.asList(1, 2)));
        assertFalse(set.containsAll(Arrays.asList(1, 4)));
        // containsAll with null element
        set.add(null);
        assertTrue(set.containsAll(Arrays.asList(null, 2)));
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorAndRemoveViaIterator() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x", "y"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        assertNotNull(first);
        it.remove(); // remove the element just returned
        assertEquals(1, set.size());
        assertFalse(set.contains(first));
    }

    @Test
    public void testToArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        Object[] arr = set.toArray();
        List<Object> asList = Arrays.asList(arr);
        assertThat(asList, containsInAnyOrder("a", "b", null));
        assertEquals(3, arr.length);
    }

    @Test
    public void testToArrayWithSuppliedArray() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2));
        Integer[] target = new Integer[5]; // larger than needed
        Integer[] result = set.toArray(target);
        // first two positions hold the elements (order not guaranteed)
        List<Integer> collected = Arrays.asList(result[0], result[1]);
        assertThat(collected, containsInAnyOrder(1, 2));
        // the element after the last should be null
        assertNull(result[2]);
        // result should be the same array instance that was passed in
        assertSame(target, result);
    }

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentSet<String> s1 = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        ConcurrentSet<String> s2 = new ConcurrentSet<>(Arrays.asList(null, "b", "a"));
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        // hashCode is defined as sum of element hashCodes (null contributes 0)
        int expectedHash = ("a".hashCode()) + ("b".hashCode()) + 0;
        assertEquals(expectedHash, s1.hashCode());
        assertEquals(expectedHash, s2.hashCode());

        // different size
        ConcurrentSet<String> s3 = new ConcurrentSet<>(Arrays.asList("a"));
        assertFalse(s1.equals(s3));

        // compare with non‑Set
        assertFalse(s1.equals("not a set"));
    }

    @Test
    public void testToStringEmpty() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("{}", set.toString());
    }

    @Test
    public void testToStringWithElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x", null));
        String str = set.toString();
        // order is unspecified; we only verify that representation contains both elements
        assertTrue(str.startsWith("{"));
        assertTrue(str.endsWith("}"));
        assertThat(str, anyOf(containsString("x, null"),
                             containsString("null, x")));
    }

    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(set); // add the set itself
        String str = set.toString();
        assertEquals("{(this Set)}", str);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case & exception‑related tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithIncompatibleElementTypes() {
        // Create a set that contains an Integer, but declare it as ConcurrentSet<String>
        @SuppressWarnings("unchecked")
        ConcurrentSet<String> set = new ConcurrentSet();
        set.add((String) (Object) 42); // raw insertion of an Integer via raw type
        Set<Integer> other = new HashSet<>(Arrays.asList(42));
        // equals should catch ClassCastException and return false rather than throw
        assertFalse(set.equals(other));
    }

    @Test
    public void testAddAllWithNullCollection() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testRemoveAllWithNullCollection() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a"));
        try {
            set.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testRetainAllWithNullCollection() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a"));
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testIteratorRemoveWithoutNext() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2));
        Iterator<Integer> it = set.iterator();
        try {
            it.remove();
            fail("Calling remove() before next() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // Expected behaviour of the underlying iterator
        }
    }
}
