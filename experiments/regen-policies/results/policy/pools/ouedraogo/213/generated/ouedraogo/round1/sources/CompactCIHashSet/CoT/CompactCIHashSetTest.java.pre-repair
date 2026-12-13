package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

/**
 * JUnit 4 test suite for {@link CompactCIHashSet}.
 *
 * The tests cover:
 * 1. Public constructors and inherited Set operations.
 * 2. Case‑insensitive behavior for add, contains, remove, and collection operations.
 * 3. Edge‑case handling such as null collections, duplicate values with different case,
 *    and null elements.
 */
public class CompactCIHashSetTest {

    /*** 1. Constructor Tests ***/

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("Newly created set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        Collection<String> source = new ArrayList<>();
        Collections.addAll(source, "One", "Two", "Three");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);

        assertEquals("Set should contain the same number of elements as source", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element '" + s + "'", set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        // The constructor is documented to throw NPE when the argument is null.
        new CompactCIHashSet<String>(null);
    }

    /*** 2. Basic Set Operations – Case Insensitivity ***/

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("Adding 'Apple' should succeed", set.add("Apple"));
        assertTrue("Set should contain 'apple' (different case)", set.contains("apple"));
        assertTrue("Set should contain 'APPLE' (different case)", set.contains("APPLE"));
    }

    @Test
    public void testAddDuplicateDifferentCaseDoesNotIncreaseSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Banana"));
        // Adding same logical value with different case should return false (no change)
        assertFalse("Adding duplicate with different case should return false", set.add("BANANA"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("Cherry");
        assertTrue("Set should contain 'CHERRY' before removal", set.contains("CHERRY"));
        assertTrue("Removing 'cherry' (different case) should succeed", set.remove("cherry"));
        assertFalse("Set should no longer contain 'Cherry' after removal", set.contains("Cherry"));
        assertEquals("Set should be empty after removal", 0, set.size());
    }

    @Test
    public void testContainsAllCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Dog", "Elephant", "Frog"));

        Collection<String> query = java.util.Arrays.asList("dog", "ELEPHANT");
        assertTrue("Set should contain all elements of query irrespective of case", set.containsAll(query));

        Collection<String> queryWithMissing = java.util.Arrays.asList("dog", "giraffe");
        assertFalse("Set should not contain all elements when one is missing", set.containsAll(queryWithMissing));
    }

    @Test
    public void testRetainAllCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Hat", "Igloo", "Jacket"));

        Collection<String> retain = java.util.Arrays.asList("hat", "JACKET", "kite");
        assertTrue("retainAll should modify the set and return true when changes occur", set.retainAll(retain));
        assertEquals("Set should contain only the retained elements (case‑insensitive)", 2, set.size());
        assertTrue(set.contains("Hat"));
        assertTrue(set.contains("Jacket"));
        assertFalse(set.contains("Igloo"));
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Lemon", "Mango", "Nectarine"));
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
    }

    /*** 3. Edge Cases – Null Elements ***/

    @Test
    public void testAddNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // CompactSet (the superclass) permits null values; we verify the same behavior here.
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertEquals("Size should be 1 after adding null", 1, set.size());

        // Adding another null should be considered a duplicate.
        assertFalse("Adding a second null should return false", set.add(null));
        assertEquals("Size should remain 1 after duplicate null addition", 1, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add(null);
        assertTrue("Set should contain null before removal", set.contains(null));
        assertTrue("Removing null should succeed", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));
        assertEquals("Size should be 0 after removing null", 0, set.size());
    }

    /*** 4. Iterator Behaviour (basic sanity) ***/

    @Test
    public void testIteratorTraversesAllElementsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Orange", "Papaya", "Quince"));

        // Use iterator to collect elements
        Iterator<String> it = set.iterator();
        java.util.Set<String> collected = new java.util.HashSet<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        assertEquals("Iterator should have visited all elements", set.size(), collected.size());
        assertTrue(collected.contains("Orange"));
        assertTrue(collected.contains("Papaya"));
        assertTrue(collected.contains("Quince"));
    }

    /*** 5. toArray Tests ***/

    @Test
    public void testToArrayReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Raspberry", "Strawberry", "Tomato"));

        Object[] array = set.toArray();
        assertEquals("Array length should match set size", set.size(), array.length);
        // Verify each element is present (case‑insensitive check)
        for (Object o : array) {
            assertTrue("Array element should be contained in set (case‑insensitive)",
                       set.contains(o.toString()));
        }
    }

    @Test
    public void testToArrayTypedReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Ugli", "Vanilla", "Watermelon"));

        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertEquals("Typed array length should match set size", set.size(), result.length);
        for (String s : result) {
            assertTrue(set.contains(s));
        }
    }

    /*** 6. Equality and HashCode ***/

    @Test
    public void testEqualsAndHashCodeRespectCaseInsensitivity() {
        CompactCIHashSet<String> set1 = new CompactCIHashSet<>();
        CompactCIHashSet<String> set2 = new CompactCIHashSet<>();

        set1.addAll(java.util.Arrays.asList("Xylophone", "Yam"));
        set2.addAll(java.util.Arrays.asList("xylophone", "YAM"));

        assertEquals("Sets with same logical elements (different case) should be equal", set1, set2);
        assertEquals("Hash codes of equal sets should match", set1.hashCode(), set2.hashCode());
    }

    /*** 7. toString Provides Meaningful Representation ***/

    @Test
    public void testToStringContainsElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("Zebra", "Ant"));
        String s = set.toString();

        assertThat("toString should contain element 'Zebra'", s, containsString("Zebra"));
        assertThat("toString should contain element 'Ant'", s, containsString("Ant"));
    }
}
