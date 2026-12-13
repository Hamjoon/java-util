package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSetTest {

    // ----------------------------------------------------------------------
    // List of public methods (including constructors) in ConcurrentSet<T>
    // ----------------------------------------------------------------------
    // 1. ConcurrentSet()
    // 2. ConcurrentSet(Collection<T> col)
    // 3. ConcurrentSet(Set<T> set)
    // 4. boolean equals(Object o)
    // 5. int hashCode()
    // 6. String toString()
    // 7. int size()
    // 8. boolean isEmpty()
    // 9. boolean contains(Object o)
    // 10. Iterator<T> iterator()
    // 11. Object[] toArray()
    // 12. <T1> T1[] toArray(T1[] a)
    // 13. boolean containsAll(Collection<?> col)
    // 14. boolean add(T e)
    // 15. boolean remove(Object o)
    // 16. boolean addAll(Collection<? extends T> col)
    // 17. boolean removeAll(Collection<?> col)
    // 18. boolean retainAll(Collection<?> col)
    // 19. void clear()

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testAddAndContains() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.add(1));
        assertTrue(set.contains(1));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());

        // duplicate add should return false
        assertFalse(set.add(1));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddNullElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // duplicate null
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertEquals(1, set.size());

        // removing non‑existing element
        assertFalse(set.remove("c"));
    }

    @Test
    public void testRemoveNullElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIterator() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        set.add(null);
        set.add("y");

        Set<String> seen = new HashSet<>();
        for (String s : set) {
            seen.add(s);
        }
        assertThat(seen, containsInAnyOrder("x", "y", null));
    }

    @Test
    public void testToArrayObject() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(10);
        set.add(null);
        set.add(20);

        Object[] arr = set.toArray();
        assertEquals(3, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder(10, 20, null));
    }

    @Test
    public void testToArrayGeneric_SmallerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("b");

        String[] target = new String[2]; // smaller than needed
        String[] result = set.toArray(target);
        assertEquals(3, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder("a", "b", null));
    }

    @Test
    public void testToArrayGeneric_LargerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        set.add(null);

        String[] target = new String[5]; // larger than needed
        String[] result = set.toArray(target);
        assertSame(target, result);
        // first two slots contain elements (order not defined)
        List<String> firstTwo = Arrays.asList(result[0], result[1]);
        assertThat(firstTwo, containsInAnyOrder("x", null));
        // the element after the last should be null per contract
        assertNull(result[2]);
    }

    @Test
    public void testContainsAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, null));

        assertTrue(set.containsAll(Arrays.asList(1, null)));
        assertFalse(set.containsAll(Arrays.asList(1, 3)));
    }

    @Test
    public void testAddAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> list = Arrays.asList("a", "b", null);
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));

        // adding the same collection again should not modify the set
        assertFalse(set.addAll(list));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c", null));

        assertTrue(set.removeAll(Arrays.asList("b", null)));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertFalse(set.contains(null));

        // removing non‑existing elements should return false
        assertFalse(set.removeAll(Arrays.asList("x", "y")));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, null));

        // retain only 2 and null
        assertTrue(set.retainAll(Arrays.asList(2, null)));
        assertEquals(2, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(null));
        assertFalse(set.contains(1));
        assertFalse(set.contains(3));
    }

    @Test
    public void testClear() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", "y"));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentSet<String> set1 = new ConcurrentSet<>();
        set1.addAll(Arrays.asList("a", null, "b"));

        Set<String> javaSet = new HashSet<>();
        javaSet.add("b");
        javaSet.add(null);
        javaSet.add("a");

        assertTrue(set1.equals(javaSet));
        assertTrue(javaSet.equals(set1));
        assertEquals(set1.hashCode(), javaSet.hashCode());
    }

    @Test
    public void testEqualsDifferentTypeOrNull() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        assertFalse(set.equals("not a set"));
        assertFalse(set.equals(null));
    }

    @Test
    public void testToStringEmptyAndNonEmpty() {
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        String s = set.toString();
        // order not guaranteed, but must contain both elements and proper braces
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, anyOf(containsString("alpha, null"), containsString("null, alpha")));
    }

    // ----------------------------------------------------------------------
    // Constructor edge‑case tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorFromCollectionWithNulls() {
        List<String> src = Arrays.asList("one", null, "two");
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(src));
    }

    @Test
    public void testConstructorFromSetWithNulls() {
        Set<String> src = new HashSet<>(Arrays.asList(null, "x"));
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(src));
    }

    // ----------------------------------------------------------------------
    // Edge cases for retainAll with nulls and missing elements
    // ----------------------------------------------------------------------
    @Test
    public void testRetainAllWithAllMissingElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b"));
        // retain collection does not contain any current elements
        assertTrue(set.retainAll(Collections.singleton("c")));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRetainAllWithMixedNullAndNonNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", null, "b"));

        // retain only "a" and a non‑existing element "z"
        assertTrue(set.retainAll(Arrays.asList("a", "z")));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        assertFalse(set.contains(null));
    }

    // ----------------------------------------------------------------------
    // Edge case: iterator remove during iteration
    // ----------------------------------------------------------------------
    @Test
    public void testIteratorRemove() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));

        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val == 2) {
                it.remove();
            }
        }
        assertEquals(2, set.size());
        assertFalse(set.contains(2));
    }

    // ----------------------------------------------------------------------
    // Edge case: equals with set containing this reference (self‑reference)
    // ----------------------------------------------------------------------
    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(set); // add the set itself
        String s = set.toString();
        assertTrue(s.contains("(this Set)"));
    }
}
