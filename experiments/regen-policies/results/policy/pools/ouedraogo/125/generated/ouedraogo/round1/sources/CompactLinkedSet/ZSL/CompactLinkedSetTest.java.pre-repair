package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactLinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (empty and from a collection)</li>
 *   <li>Basic Set operations (add, remove, clear, contains, size, isEmpty)</li>
 *   <li>Case‑insensitive behaviour (the core feature of this subclass)</li>
 *   <li>Insertion‑order preservation via the iterator</li>
 *   <li>Bulk operations (addAll, retainAll, removeAll, containsAll)</li>
 *   <li>Object contract methods (equals, hashCode, toString, toArray)</li>
 *   <li>The deprecated {@code getNewSet()} method (should return {@code null})</li>
 * </ul>
 *
 * The test class uses only the public API of {@code CompactLinkedSet},
 * {@code CompactSet}, and {@code CompactMap} as described in the supplied
 * source snippets.
 */
public class CompactLinkedSetTest {

    /** Helper to create a collection with mixed‑case strings. */
    private static Collection<String> mixedCaseCollection() {
        return Arrays.asList("Apple", "Banana", "apple", "BANANA", "Cherry");
    }

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of a new set must be 0", 0, set.size());
    }

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();

        assertTrue(set.add("Apple"));
        assertTrue(set.contains("Apple"));
        // Because the set is case‑insensitive, the upper‑case variant must be reported as present
        assertTrue("Case‑insensitive contains failed", set.contains("APPLE"));
        // Adding a different case should NOT increase the size
        assertFalse("Adding a duplicate (different case) should return false", set.add("APPLE"));
        assertEquals("Size must remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testAddDuplicateCaseInsensitiveDoesNotGrowSet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Banana"));
        assertFalse(set.add("BANANA"));
        assertFalse(set.add("banana"));
        assertEquals("Set should contain only one element", 1, set.size());
    }

    @Test
    public void testIteratorPreservesInsertionOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> insertionOrder = Arrays.asList("first", "second", "third");
        for (String s : insertionOrder) {
            set.add(s);
        }

        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        assertEquals("Iterator must reflect insertion order", insertionOrder, iterated);
    }

    @Test
    public void testConstructorWithCollectionDeduplicatesCaseInsensitive() {
        Collection<String> source = mixedCaseCollection(); // contains duplicates differing only by case
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);

        // Expected distinct elements: "Apple"/"apple" -> 1, "Banana"/"BANANA" -> 1, "Cherry" -> 1
        assertEquals("Set constructed from collection should deduplicate case‑insensitively", 3, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertTrue(set.contains("cherry"));
    }

    @Test
    public void testRemoveAndClear() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");

        assertTrue(set.remove("TWO")); // case‑insensitive removal
        assertFalse(set.contains("two"));
        assertEquals(2, set.size());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testBulkOperations() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("A", "B", "C"));

        // containsAll with mixed case
        assertTrue(set.containsAll(Arrays.asList("a", "b")));

        // retainAll should keep only specified elements (case‑insensitive)
        assertTrue(set.retainAll(Arrays.asList("b", "c", "d")));
        assertEquals(2, set.size());
        assertTrue(set.contains("B"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("A"));

        // removeAll with mixed case
        assertTrue(set.removeAll(Arrays.asList("C", "e")));
        assertEquals(1, set.size());
        assertFalse(set.contains("c"));
        assertTrue(set.contains("B"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();

        set1.addAll(Arrays.asList("X", "Y"));
        set2.addAll(Arrays.asList("x", "y")); // different case but should be equal

        assertEquals("Sets with same elements (case‑insensitive) must be equal", set1, set2);
        assertEquals("Hash codes of equal sets must match", set1.hashCode(), set2.hashCode());

        // Modify one set and verify inequality
        set2.add("Z");
        assertNotEquals("Sets should differ after adding a new element", set1, set2);
    }

    @Test
    public void testToArrayMethods() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));

        Object[] objArray = set.toArray();
        assertEquals("Array length must match set size", set.size(), objArray.length);
        assertThat("Array contents must contain all set elements", objArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Typed array version
        String[] typedArray = set.toArray(new String[0]);
        assertEquals("Typed array length must match set size", set.size(), typedArray.length);
        assertThat("Typed array must contain all set elements", typedArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));
    }

    @Test
    public void testDeprecatedGetNewSetReturnsNull() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // The method is protected; we can access it via reflection for test purposes.
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            Object result = m.invoke(set);
            assertNull("Deprecated getNewSet() should return null", result);
        } catch (Exception e) {
            fail("Reflection on getNewSet failed: " + e);
        }
    }

    @Test
    public void testToStringRepresentation() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        String str = set.toString();

        // The exact format is not specified, but it must contain the elements.
        assertThat("toString should contain all elements", str, allOf(containsString("1"), containsString("2"), containsString("3")));
    }
}
