package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class CaseInsensitiveSetTest {

    /* --------------------------------------------------------------
     * Basic add / contains / size / case‑insensitivity behavior
     * -------------------------------------------------------------- */
    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains("hello"));
        assertEquals(1, set.size());

        // Adding a duplicate differing only by case must return false and not change size
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testOriginalCaseIsPreserved() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        Iterator<String> it = set.iterator();
        assertEquals("Hello", it.next());
        assertEquals("World", it.next());

        // toString must show the original case
        assertEquals("[Hello, World]", set.toString());
    }

    @Test
    public void testMixedTypesHandling() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add(123));
        // Adding the same string with different case must not create a new entry
        assertFalse(set.add("apple"));
        assertTrue(set.contains(123));
        assertTrue(set.contains("APPLE"));
        assertEquals(2, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("World"));
        assertEquals(0, set.size());

        // Removing a non‑present element returns false
        assertFalse(set.remove("world"));
    }

    /* --------------------------------------------------------------
     * Collection based constructors and addAll
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorFromArrayList() {
        List<String> list = Arrays.asList("One", "Two", "ONE");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        // "One" and "ONE" are considered the same
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
    }

    @Test
    public void testConstructorFromSortedSet() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("b", "A", "a"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        // "A" and "a" collapse to one entry
        assertEquals(2, set.size());
        assertTrue(set.contains("A"));
        assertTrue(set.contains("b"));
    }

    @Test
    public void testConstructorFromConcurrentSkipListSet() {
        ConcurrentSkipListSet<String> concurrentSet = new ConcurrentSkipListSet<>(Arrays.asList("c", "C", "d"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(concurrentSet);
        // "c" and "C" collapse
        assertEquals(2, set.size());
        assertTrue(set.contains("c"));
        assertTrue(set.contains("d"));
    }

    @Test
    public void testInitialCapacityConstructor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        set.add("alpha");
        set.add("beta");
        assertEquals(2, set.size());
    }

    @Test
    public void testInitialCapacityAndLoadFactorConstructor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(5, 0.75f);
        set.addAll(Arrays.asList("x", "y", "z"));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("X", "Y", "Z")));
    }

    /* --------------------------------------------------------------
     * Bulk operations: retainAll, removeAll, clear
     * -------------------------------------------------------------- */
    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        boolean changed = set.retainAll(Arrays.asList("A", "B"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b")));
        assertFalse(set.contains("c"));
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        boolean changed = set.removeAll(Arrays.asList("Y", "Z"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
        assertFalse(set.contains("z"));
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------
     * Array conversion methods
     * -------------------------------------------------------------- */
    @Test
    public void testToArrayReturnsCorrectElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("foo", "Bar"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        assertTrue(Arrays.asList(arr).containsAll(Arrays.asList("foo", "Bar")));
    }

    @Test
    public void testToArrayTypedPreservesOrderAndType() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String[] a = new String[5];
        a[2] = "placeholder";
        String[] result = set.toArray(a);
        // result should be the same array instance because it was large enough
        assertSame(a, result);
        assertEquals(2, result.length);
        assertEquals("one", result[0]);
        assertEquals("two", result[1]);
    }

    /* --------------------------------------------------------------
     * Equality and hash code
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeWithDifferentCases() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("Hello", "World"));

        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.addAll(Arrays.asList("hello", "world"));

        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithStandardJavaSet() {
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.addAll(Arrays.asList("Apple", "Banana"));

        Set<String> hashSet = new HashSet<>(Arrays.asList("apple", "BANANA"));
        assertEquals(ciSet, hashSet);
        assertTrue(hashSet.equals(ciSet)); // symmetry
    }

    /* --------------------------------------------------------------
     * Iterator remove support
     * -------------------------------------------------------------- */
    @Test
    public void testIteratorRemove() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("b".equalsIgnoreCase(val)) {
                it.remove();
            }
        }
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.containsAll(Arrays.asList("a", "c")));
    }

    /* --------------------------------------------------------------
     * Deprecated plus / minus convenience methods
     * -------------------------------------------------------------- */
    @Test
    public void testDeprecatedPlusAndMinusMethods() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("Alpha");               // add single element via deprecated plus
        assertTrue(set.contains("alpha"));
        set.plus(Arrays.asList("Beta", "Gamma"));
        assertTrue(set.containsAll(Arrays.asList("beta", "gamma")));

        // Remove via deprecated minus(Object)
        set.minus("ALPHA");
        assertFalse(set.contains("alpha"));
        // Remove via deprecated minus(Iterable)
        set.minus(Arrays.asList("beta", "delta")); // delta not present
        assertFalse(set.contains("beta"));
        assertTrue(set.contains("gamma"));
    }

    /* --------------------------------------------------------------
     * toString format verification
     * -------------------------------------------------------------- */
    @Test
    public void testToStringFormatting() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "Second"));
        // Expected format: [First, Second]
        assertEquals("[First, Second]", set.toString());
    }
}
