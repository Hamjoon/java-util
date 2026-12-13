package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConcurrentSetTest {

    // ---------- Basic functionality tests ----------
    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("a", "b", null);
        ConcurrentSet<String> set = new ConcurrentSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testConstructorFromSet() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2, 3));
        ConcurrentSet<Integer> set = new ConcurrentSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(src));
    }

    @Test
    public void testAddAndContains() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        assertFalse(set.add(10)); // duplicate
    }

    @Test
    public void testAddNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("x");
        assertTrue(set.remove("x"));
        assertFalse(set.contains("x"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        List<Integer> list = Arrays.asList(1, 2, 3, 3);
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(set.removeAll(Arrays.asList("a", "c", "x")));
        assertEquals(1, set.size());
        assertTrue(set.contains("b"));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertTrue(set.retainAll(Arrays.asList(2, 4, 5)));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 4)));
        assertFalse(set.contains(1));
        assertFalse(set.contains(3));
    }

    @Test
    public void testClear() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b"));
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIterator() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", null, "y"));
        Set<String> collected = new HashSet<>();
        for (String s : set) {
            collected.add(s);
        }
        assertEquals(3, collected.size());
        assertTrue(collected.containsAll(Arrays.asList("x", "y", null)));
    }

    @Test
    public void testToArray() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, null, 3));
        Object[] arr = set.toArray();
        assertEquals(3, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.containsAll(Arrays.asList(1, 3, null)));
    }

    @Test
    public void testToArrayWithSuppliedArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b"));
        String[] a = new String[5];
        a[2] = "keep";
        String[] result = set.toArray(a);
        assertEquals(5, result.length);
        assertEquals("a", result[0]);
        assertEquals("b", result[1]);
        assertNull(result[2]);               // per contract, first extra slot null
        assertEquals("keep", result[3]);      // untouched tail element
        assertNull(result[4]);               // default for new slots
    }

    @Test
    public void testContainsAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertTrue(set.containsAll(Arrays.asList(1, 3)));
        assertFalse(set.containsAll(Arrays.asList(1, 4)));
    }

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentSet<String> s1 = new ConcurrentSet<>();
        ConcurrentSet<String> s2 = new ConcurrentSet<>();
        s1.addAll(Arrays.asList("a", null, "b"));
        s2.addAll(Arrays.asList(null, "b", "a"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        Set<String> javaSet = new HashSet<>(Arrays.asList("a", "b", null));
        assertEquals(s1, javaSet);
        assertEquals(javaSet, s1);
    }

    @Test
    public void testToString() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertEquals("{}", set.toString());

        set.addAll(Arrays.asList(1, null, 3));
        String s = set.toString();
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("1"));
        assertTrue(s.contains("3"));
        assertTrue(s.contains("null"));
    }

    // ---------- Edge‑case / Exception tests ----------
    @Test(expected = ClassCastException.class)
    public void testContainsWithIncompatibleType() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("hello");
        set.contains(123); // Integer cannot be cast to String
    }

    @Test(expected = ClassCastException.class)
    public void testRemoveWithIncompatibleType() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("world");
        set.remove(456); // Integer cannot be cast to String
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllWithNullArgument() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.retainAll(null);
    }

    @Test
    public void testAddNullDuplicateDoesNotGrow() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertFalse(set.add(null)); // duplicate null
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
    }

    @Test
    public void testToArrayWithZeroLengthArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] empty = new String[0];
        String[] result = set.toArray(empty);
        assertEquals(2, result.length);
        List<String> list = Arrays.asList(result);
        assertTrue(list.containsAll(Arrays.asList("x", "y")));
    }
}
