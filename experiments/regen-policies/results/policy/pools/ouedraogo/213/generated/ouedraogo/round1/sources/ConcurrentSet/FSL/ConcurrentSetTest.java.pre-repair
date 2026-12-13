package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSetTest {

    @Test
    public void testEmptyConstructorAndBasicOperations() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add non‑null
        assertTrue(set.add("a"));
        assertTrue(set.contains("a"));
        assertEquals(1, set.size());

        // add duplicate
        assertFalse(set.add("a"));
        assertEquals(1, set.size());

        // remove existing
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertTrue(set.isEmpty());

        // remove non‑existing
        assertFalse(set.remove("b"));
    }

    @Test
    public void testNullHandling() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // duplicate null does not increase size
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // remove null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testCollectionConstructorWithNulls() {
        List<String> list = Arrays.asList("x", null, "y", null);
        ConcurrentSet<String> set = new ConcurrentSet<>(list);
        assertEquals(3, set.size()); // "x", "y", null
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testSetConstructorWithNulls() {
        Set<String> src = new HashSet<>();
        src.add("alpha");
        src.add(null);
        src.add("beta");
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta", null)));
    }

    @Test
    public void testIteratorAndRemoveViaIterator() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        it.remove(); // remove 1
        assertFalse(set.contains(1));
        assertEquals(2, set.size());

        // continue iteration
        List<Integer> remaining = new ArrayList<>();
        while (it.hasNext()) {
            remaining.add(it.next());
        }
        assertThat(remaining, containsInAnyOrder(2, 3));
    }

    @Test
    public void testToArrayWithoutProvidedArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("one");
        set.add(null);
        set.add("three");

        Object[] arr = set.toArray();
        assertEquals(3, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("one", null, "three"));
    }

    @Test
    public void testToArrayWithExactSizedArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("c");

        String[] a = new String[3];
        String[] result = set.toArray(a);
        assertSame(a, result);
        assertThat(Arrays.asList(result), containsInAnyOrder("a", null, "c"));
    }

    @Test
    public void testToArrayWithLargerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        set.add(null);

        String[] a = new String[5];
        String[] result = set.toArray(a);
        assertSame(a, result);
        assertEquals(5, result.length);
        // first two entries are the set elements (order not guaranteed)
        List<String> firstTwo = Arrays.asList(result[0], result[1]);
        assertThat(firstTwo, containsInAnyOrder("x", null));
        // the element after the last should be null per spec
        assertNull(result[2]);
    }

    @Test
    public void testContainsAllAndAddAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("p");
        set.add("q");

        List<String> toAdd = Arrays.asList("q", "r", null);
        assertTrue(set.addAll(toAdd)); // "r" and null are new
        assertEquals(4, set.size());
        assertTrue(set.containsAll(Arrays.asList("p", "q", "r", null)));

        // containsAll with missing element
        assertFalse(set.containsAll(Arrays.asList("p", "missing")));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c", null));

        List<String> toRemove = Arrays.asList("b", null, "x");
        assertTrue(set.removeAll(toRemove)); // b and null removed
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "c")));
        assertFalse(set.contains(null));
        assertFalse(set.contains("b"));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("keep1", "keep2", "discard", null));

        List<String> retain = Arrays.asList("keep1", null, "nonexistent");
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("keep1", null)));
        assertFalse(set.contains("keep2"));
        assertFalse(set.contains("discard"));
    }

    @Test
    public void testClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testEqualsAndHashCodeWithOtherSetImplementations() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", "b", null));

        Set<String> hs = new HashSet<>();
        hs.add("b");
        hs.add(null);
        hs.add("a");

        assertTrue(cs.equals(hs));
        assertTrue(hs.equals(cs));
        assertEquals(cs.hashCode(), hs.hashCode());

        // Different content
        hs.add("c");
        assertFalse(cs.equals(hs));
    }

    @Test
    public void testEqualsWithNonSetObject() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("x");
        assertFalse(cs.equals("not a set"));
    }

    @Test
    public void testToStringEmptyAndNonEmpty() {
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");
        String s = set.toString();
        // Order is unspecified, but should contain all elements separated by ", "
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, containsString("alpha"));
        assertThat(s, containsString("beta"));
        assertThat(s, containsString("null"));
    }

    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add("elem");
        // insert the set itself as an element
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> raw = (ConcurrentSet<Object>) (Object) set;
        set.add((Object) raw);
        String s = set.toString();
        // Must contain "(this Set)" for the self reference
        assertThat(s, containsString("(this Set)"));
        // Also contains the other element
        assertThat(s, containsString("elem"));
    }

    @Test
    public void testHashCodeWithNulls() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        set.add("x");
        int expected = 0 + "x".hashCode(); // null contributes 0
        assertEquals(expected, set.hashCode());
    }
}
