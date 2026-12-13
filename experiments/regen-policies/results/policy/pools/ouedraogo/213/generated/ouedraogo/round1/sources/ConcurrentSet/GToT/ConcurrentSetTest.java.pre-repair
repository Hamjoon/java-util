package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSetTest {

    /* ----------  Public API extraction  ----------
     * Constructors:
     *   ConcurrentSet()
     *   ConcurrentSet(Collection<T> col)
     *   ConcurrentSet(Set<T> set)
     *
     * Set interface methods (public):
     *   boolean equals(Object o)
     *   int hashCode()
     *   String toString()
     *   int size()
     *   boolean isEmpty()
     *   boolean contains(Object o)
     *   Iterator<T> iterator()
     *   Object[] toArray()
     *   <T1> T1[] toArray(T1[] a)
     *   boolean containsAll(Collection<?> c)
     *   boolean add(T e)
     *   boolean remove(Object o)
     *   boolean addAll(Collection<? extends T> c)
     *   boolean removeAll(Collection<?> c)
     *   boolean retainAll(Collection<?> c)
     *   void clear()
     */

    /** Basic constructor – empty set */
    @Test
    public void testConstructorEmpty() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    /** Constructor from Collection with null elements */
    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("a", null, "b", null);
        ConcurrentSet<String> cs = new ConcurrentSet<>(list);
        assertEquals(3, cs.size()); // null is stored only once
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    /** Constructor from an existing Set with null elements */
    @Test
    public void testConstructorFromSet() {
        Set<String> src = new HashSet<>();
        src.add("x");
        src.add(null);
        src.add("y");
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertEquals(3, cs.size());
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("x"));
        assertTrue(cs.contains("y"));
    }

    /** add() and contains() basic functionality */
    @Test
    public void testAddAndContains() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertTrue(cs.add(10));
        assertTrue(cs.contains(10));
        // duplicate add should return false
        assertFalse(cs.add(10));
        assertEquals(1, cs.size());
    }

    /** Adding null values and checking containment */
    @Test
    public void testAddNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add(null));
        assertTrue(cs.contains(null));
        // second null add returns false (already present)
        assertFalse(cs.add(null));
        assertEquals(1, cs.size());
    }

    /** remove() basic and null removal */
    @Test
    public void testRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("hello");
        cs.add(null);
        assertTrue(cs.remove("hello"));
        assertFalse(cs.contains("hello"));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertEquals(0, cs.size());
    }

    /** containsAll() with a collection that includes null */
    @Test
    public void testContainsAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", "b", null));
        List<String> query = Arrays.asList("a", null);
        assertTrue(cs.containsAll(query));

        query = Arrays.asList("a", "c");
        assertFalse(cs.containsAll(query));
    }

    /** addAll() with duplicate and null elements */
    @Test
    public void testAddAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        List<String> toAdd = Arrays.asList("x", null, "y", "x");
        assertTrue(cs.addAll(toAdd));
        assertEquals(3, cs.size());
        assertTrue(cs.containsAll(Arrays.asList("x", "y", null));
    }

    /** removeAll() removing existing and non‑existing elements */
    @Test
    public void testRemoveAll() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, 2, 3, null));
        List<Integer> toRemove = Arrays.asList(2, null, 5);
        assertTrue(cs.removeAll(toRemove));
        assertFalse(cs.contains(2));
        assertFalse(cs.contains(null));
        assertTrue(cs.contains(1));
        assertTrue(cs.contains(3));
        assertEquals(2, cs.size());
    }

    /** retainAll() with a collection containing null and a non‑present element */
    @Test
    public void testRetainAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", "b", null, "c"));
        List<String> retain = Arrays.asList("b", null, "z");
        assertTrue(cs.retainAll(retain));
        assertEquals(2, cs.size());
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("a"));
        assertFalse(cs.contains("c"));
    }

    /** toArray() returns an Object[] with nulls restored */
    @Test
    public void testToArray() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("one", null, "two"));
        Object[] arr = cs.toArray();
        assertEquals(3, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("one"));
        assertTrue(list.contains("two"));
        assertTrue(list.contains(null));
    }

    /** toArray(T[] a) with array smaller, equal, and larger than the set */
    @Test
    public void testToArrayGeneric() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", null));

        // array smaller than set – new array should be allocated
        String[] small = new String[1];
        String[] result1 = cs.toArray(small);
        assertEquals(2, result1.length);
        List<String> list1 = Arrays.asList(result1);
        assertTrue(list1.contains("x"));
        assertTrue(list1.contains(null));

        // array equal size
        String[] exact = new String[2];
        String[] result2 = cs.toArray(exact);
        assertSame(exact, result2);
        assertTrue(Arrays.asList(result2).contains("x"));
        assertTrue(Arrays.asList(result2).contains(null));

        // array larger than set – extra slot must be null
        String[] large = new String[5];
        String[] result3 = cs.toArray(large);
        assertSame(large, result3);
        assertEquals(5, result3.length);
        assertTrue(Arrays.asList(result3).subList(0, 2).contains("x"));
        assertTrue(Arrays.asList(result3).subList(0, 2).contains(null));
        assertNull(result3[2]);
    }

    /** iterator() traversal and remove() via iterator */
    @Test
    public void testIteratorRemove() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = cs.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val == 2) {
                it.remove();
            }
        }
        assertFalse(cs.contains(2));
        assertEquals(2, cs.size());
    }

    /** equals() with another ConcurrentSet, with nulls, and with non‑Set objects */
    @Test
    public void testEquals() {
        ConcurrentSet<String> a = new ConcurrentSet<>();
        a.addAll(Arrays.asList("p", null));

        ConcurrentSet<String> b = new ConcurrentSet<>();
        b.addAll(Arrays.asList(null, "p"));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // different size
        b.add("extra");
        assertFalse(a.equals(b));

        // compare with a plain HashSet having same elements
        Set<String> plain = new HashSet<>(Arrays.asList("p", null));
        assertTrue(a.equals(plain));
        assertTrue(plain.equals(a)); // HashSet's equals works both ways

        // compare with unrelated type
        assertFalse(a.equals("not a set"));
    }

    /** hashCode() consistency with equals() and null handling */
    @Test
    public void testHashCode() {
        ConcurrentSet<String> set1 = new ConcurrentSet<>();
        set1.addAll(Arrays.asList("alpha", null, "beta"));
        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set2.addAll(Arrays.asList("beta", "alpha", null));
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        // hash code of empty set should be 0
        ConcurrentSet<Object> empty = new ConcurrentSet<>();
        assertEquals(0, empty.hashCode());
    }

    /** toString() for empty set, normal elements, and self‑reference */
    @Test
    public void testToString() {
        // empty
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // normal elements
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", "b"));
        String s = cs.toString();
        // order is nondeterministic because underlying set is unordered;
        // verify both possible orders
        assertTrue(s.equals("{a, b}") || s.equals("{b, a}"));

        // self‑reference element
        ConcurrentSet<Object> self = new ConcurrentSet<>();
        self.add(self);
        assertEquals("{(this Set)}", self.toString());
    }

    /** clear() removes all elements */
    @Test
    public void testClear() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", "y", null));
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
        assertFalse(cs.contains("x"));
        assertFalse(cs.contains(null));
    }
}
