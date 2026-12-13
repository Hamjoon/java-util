package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link CompactCILinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (empty and collection‑based)</li>
 *   <li>Case‑insensitive add / contains / remove behavior</li>
 *   <li>Linked (insertion) iteration order</li>
 *   <li>Standard {@link Set} bulk operations (addAll, retainAll, removeAll, clear)</li>
 *   <li>Equality, hashCode and toString contracts</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real
 * {@code CompactCILinkedSet} objects and exercise the public API only.
 */
public class CompactCILinkedSetTest {

    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("First add should succeed", set.add("Hello"));
        assertFalse("Adding same value in different case should be ignored", set.add("hello"));
        assertTrue("Set should contain value irrespective of case", set.contains("HeLLo"));
        assertEquals("Size must be 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testCollectionConstructorAndCaseInsensitivity() {
        Collection<String> source = Arrays.asList("One", "TWO", "three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("Set size should match source size", 3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> elements = Arrays.asList("first", "second", "third");
        for (String e : elements) {
            set.add(e);
        }

        Iterator<String> it = set.iterator();
        for (String expected : elements) {
            assertTrue("Iterator should have next element", it.hasNext());
            assertEquals("Iteration order must follow insertion order", expected, it.next());
        }
        assertFalse("Iterator should be exhausted", it.hasNext());
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Alpha");
        assertTrue("Remove should succeed irrespective of case", set.remove("ALPHA"));
        assertFalse("Set should be empty after removal", set.contains("alpha"));
        assertEquals("Size should be 0 after removal", 0, set.size());
    }

    @Test
    public void testRetainAllKeepsOnlyMatchingElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Collection<String> retain = Arrays.asList("B", "d");
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report change", changed);
        assertEquals("Only one element should remain", 1, set.size());
        assertTrue("Remaining element must be 'b' (case‑insensitive)", set.contains("b"));
        assertFalse("Set must not contain 'a'", set.contains("a"));
        assertFalse("Set must not contain 'c'", set.contains("c"));
    }

    @Test
    public void testRemoveAllEliminatesSpecifiedElementsCaseInsensitively() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        Collection<String> toRemove = Arrays.asList("Y", "z");
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report change", changed);
        assertEquals("One element should remain", 1, set.size());
        assertTrue("Remaining element must be 'x'", set.contains("x"));
        assertFalse("Set must not contain 'y'", set.contains("y"));
        assertFalse("Set must not contain 'z'", set.contains("z"));
    }

    @Test
    public void testClearEmptiesTheSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        assertFalse("Set should not be empty before clear", set.isEmpty());
        set.clear();
        assertTrue("Set must be empty after clear", set.isEmpty());
        assertEquals("Size after clear must be 0", 0, set.size());
    }

    @Test
    public void testEqualsAndHashCodeRespectCaseInsensitivity() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();

        set1.addAll(Arrays.asList("Apple", "Banana"));
        set2.addAll(Arrays.asList("banana", "APPLE"));

        assertEquals("Sets with same elements (different case) must be equal", set1, set2);
        assertEquals("Hash codes must be equal for equal sets", set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testToStringContainsAllElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("red", "green", "blue"));
        String str = set.toString();
        // The exact format is implementation dependent, but we can assert that each element appears.
        assertThat("toString should contain all elements", str, allOf(
                containsString("red"),
                containsString("green"),
                containsString("blue")
        ));
    }

    @Test
    public void testAddAllFromCollectionConstructorHandlesDuplicatesCaseInsensitively() {
        Collection<String> source = Arrays.asList("dup", "DUP", "unique");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        // "dup" and "DUP" should collapse to a single entry.
        assertEquals("Duplicate values (case‑insensitive) should be collapsed", 2, set.size());
        assertTrue(set.contains("Dup"));
        assertTrue(set.contains("unique"));
    }

    @Test
    public void testContainsAllRespectsCaseInsensitivity() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        Collection<String> query = Arrays.asList("ALPHA", "Beta");
        assertTrue("containsAll should be true when all elements match case‑insensitively", set.containsAll(query));
        Collection<String> negative = Arrays.asList("alpha", "delta");
        assertFalse("containsAll should be false when any element does not match", set.containsAll(negative));
    }

    @Test
    public void testIsDefaultCompactSetIsTrueForLinkedImplementation() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("CompactCILinkedSet should report being a default compact set", set.isDefaultCompactSet());
    }
}
