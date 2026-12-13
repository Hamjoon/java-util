package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashSet}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>All public methods inherited from {@link CompactSet} that are relevant for a case‑insensitive set.</li>
 *   <li>Typical usage scenarios, edge‑case behaviour and expected exception handling.</li>
 * </ul>
 * </p>
 */
public class CompactCIHashSetTest {

    /* -------------------------------------------------------------
     *  PUBLIC CONSTRUCTORS
     * ----------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("Newly constructed set must be empty", set.isEmpty());
        assertEquals("Size of empty set must be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElementsCaseInsensitive() {
        List<String> source = Arrays.asList("Apple", "Banana", "apple");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        // "Apple" and "apple" are considered the same element
        assertEquals("Duplicate elements differing only by case should be collapsed", 2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    /* -------------------------------------------------------------
     *  BASIC SET OPERATIONS (add, remove, contains, size, isEmpty)
     * ----------------------------------------------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HELLO"));
        // adding same value with different case must return false (no change)
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("WORLD"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // Behaviour of adding null is defined by CompactSet – it should return false
        // and not throw an exception.
        assertFalse("Adding null should return false", set.add(null));
        assertFalse("Set must not contain null", set.contains(null));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("test");
        // Removing null should simply return false
        assertFalse(set.remove(null));
        assertEquals(1, set.size());
    }

    /* -------------------------------------------------------------
     *  COLLECTION‑LEVEL OPERATIONS
     * ----------------------------------------------------------- */

    @Test
    public void testAddAllCollapsesCaseDuplicates() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> toAdd = Arrays.asList("One", "Two", "ONE", "three");
        assertTrue(set.addAll(toAdd));
        assertEquals("Case‑insensitive duplicates must be collapsed", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "TWO", "THREE")));
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(null);
    }

    @Test
    public void testContainsAllMixedCase() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "BETA")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "delta")));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElementsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("A", "B", "C", "D"));
        List<String> retain = Arrays.asList("b", "d", "e");
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("B", "d")));
        assertFalse(set.contains("A"));
    }

    @Test
    public void testRemoveAllRemovesCaseInsensitiveMatches() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        List<String> toRemove = Arrays.asList("Y", "Z");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullCollectionThrowsNPE() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.removeAll(null);
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCIHashSet<Integer> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* -------------------------------------------------------------
     *  ITERATOR, TOARRAY AND TOSTRING
     * ----------------------------------------------------------- */

    @Test
    public void testIteratorTraversesAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        List<String> elems = Arrays.asList("first", "second", "third");
        set.addAll(elems);
        Iterator<String> it = set.iterator();
        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // Order is not guaranteed, but the collections must be equal as sets
        assertThat(visited, containsInAnyOrder(elems.toArray()));
    }

    @Test
    public void testToArrayReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("a", "b"));
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        assertThat(array, arrayContainingInAnyOrder("a", "b"));
    }

    @Test
    public void testToArrayTypedReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] array = set.toArray(new String[0]);
        assertEquals(2, array.length);
        assertThat(array, arrayContainingInAnyOrder("x", "y"));
    }

    /* -------------------------------------------------------------
     *  EQUALITY, HASHCODE & TOSTRING
     * ----------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeWithAnotherCompactCIHashSet() {
        CompactCIHashSet<String> a = new CompactCIHashSet<>();
        CompactCIHashSet<String> b = new CompactCIHashSet<>();
        a.addAll(Arrays.asList("One", "Two"));
        b.addAll(Arrays.asList("ONE", "two"));
        assertEquals("Sets with same elements (case‑insensitive) must be equal", a, b);
        assertEquals("Equal sets must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithStandardJavaSet() {
        CompactCIHashSet<String> ciSet = new CompactCIHashSet<>();
        ciSet.addAll(Arrays.asList("A", "B"));
        java.util.Set<String> hashSet = new java.util.HashSet<>(Arrays.asList("a", "b"));
        // HashSet is case‑sensitive, so they should NOT be equal
        assertNotEquals(ciSet, hashSet);
    }

    @Test
    public void testToStringContainsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        String str = set.toString();
        // The exact format is not specified; we just ensure both values appear.
        assertTrue(str.contains("alpha"));
        assertTrue(str.contains("beta"));
    }

    /* -------------------------------------------------------------
     *  EDGE CASES FOR SIZE & EMPTY STATE
     * ----------------------------------------------------------- */

    @Test
    public void testSizeAfterRepeatedAddsAndRemoves() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("A"));
        assertTrue(set.add("B"));
        assertFalse(set.add("a")); // duplicate (case‑insensitive)
        assertEquals(2, set.size());

        assertTrue(set.remove("b"));
        assertEquals(1, set.size());

        assertTrue(set.remove("A"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllWithEmptyCollectionReturnsFalseAndLeavesSetUnchanged() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("initial");
        assertFalse(set.addAll(Collections.emptyList()));
        assertEquals(1, set.size());
        assertTrue(set.contains("initial"));
    }

    @Test
    public void testRetainAllWithEmptyCollectionClearsSet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("x", "y"));
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithEmptyCollectionDoesNothing() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("p", "q"));
        assertFalse(set.removeAll(Collections.emptyList()));
        assertEquals(2, set.size());
    }

    /* -------------------------------------------------------------
     *  INTERNAL BEHAVIOUR (CASE‑INSENSITIVE FLAG)
     * ----------------------------------------------------------- */

    @Test
    public void testProtectedIsCaseInsensitiveReturnsTrue() throws Exception {
        // Use reflection to call the protected method defined in CompactCIHashSet
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        java.lang.reflect.Method m = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(set);
        assertTrue("CompactCIHashSet must report case‑insensitive", result);
    }

    @Test
    public void testDeprecatedGetNewSetReturnsNull() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        java.lang.reflect.Method m = CompactCIHashSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        Object result = m.invoke(set);
        assertNull("Deprecated getNewSet() should return null", result);
    }
}
