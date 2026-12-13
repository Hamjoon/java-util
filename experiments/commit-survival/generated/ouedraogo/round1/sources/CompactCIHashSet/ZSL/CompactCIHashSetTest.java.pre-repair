package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashSet}.
 *
 * The tests focus on the public API inherited from {@link CompactSet}
 * and on the case‑insensitive behaviour that {@link CompactCIHashSet}
 * adds on top of it.  They also verify the automatic switch from the
 * compact internal representation to the delegated {@code HashSet}
 * when the number of stored elements exceeds {@code compactSize()}.
 *
 * All tests are written in the same package as the class under test,
 * allowing direct access to protected members such as {@code compactSize()}
 * and {@code isCaseInsensitive()}.
 */
public class CompactCIHashSetTest {

    /**
     * Verify that a newly created set is empty and reports the correct
     * compact size.
     */
    @Test
    public void testEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of empty set must be 0", 0, set.size());

        // compactSize is protected but visible inside the same package
        int compactSize = set.compactSize();
        assertThat("compactSize should be positive", compactSize, greaterThan(0));
    }

    /**
     * Test basic add / contains / remove behaviour with case‑insensitivity.
     */
    @Test
    public void testAddContainsRemoveCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // add a lower‑case value
        assertTrue("First add should succeed", set.add("hello"));
        assertEquals(1, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("HeLLo"));

        // adding the same value with different case must be rejected
        assertFalse("Duplicate (different case) add must be rejected", set.add("HELLO"));
        assertEquals("Size must remain unchanged after duplicate add", 1, set.size());

        // remove using a different case
        assertTrue("Remove should succeed regardless of case", set.remove("HeLLo"));
        assertEquals(0, set.size());
        assertFalse(set.contains("hello"));
    }

    /**
     * Verify that the set reports itself as case‑insensitive.
     */
    @Test
    public void testIsCaseInsensitiveFlag() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("CompactCIHashSet must be case‑insensitive", set.isCaseInsensitive());
    }

    /**
     * Ensure that the constructor which accepts a Collection correctly
     * eliminates duplicates and respects case‑insensitivity.
     */
    @Test
    public void testCollectionConstructor() {
        List<String> list = new ArrayList<>();
        list.add("Apple");
        list.add("Banana");
        list.add("apple");   // duplicate of "Apple" (different case)
        list.add("CHERRY");

        CompactCIHashSet<String> set = new CompactCIHashSet<>(list);
        assertEquals("Duplicates (case‑insensitive) must be removed", 3, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("cherry"));
    }

    /**
     * Test the automatic transition from the compact internal representation
     * to the delegated {@code HashSet} when the element count exceeds
     * {@code compactSize()}.
     *
     * The test does not rely on internal implementation details; it simply
     * adds {@code compactSize() + 1} distinct elements and verifies that
     * all of them are stored and that case‑insensitivity still works.
     */
    @Test
    public void testTransitionBeyondCompactSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        int compact = set.compactSize();

        // add exactly compact elements – still in compact mode
        for (int i = 0; i < compact; i++) {
            assertTrue(set.add("item" + i));
        }
        assertEquals("Size after adding compact elements", compact, set.size());

        // add one more element – this should trigger the switch
        assertTrue(set.add("trigger"));
        assertEquals("Size after crossing compact threshold", compact + 1, set.size());

        // Verify that all previously added elements are still present
        for (int i = 0; i < compact; i++) {
            assertTrue("Set must still contain previously added element", set.contains("ITEM" + i));
        }
        assertTrue(set.contains("TRIGGER"));

        // Verify that case‑insensitive duplicate is rejected after the switch
        assertFalse("Duplicate (different case) after switch must be rejected", set.add("TrIgGeR"));
        assertEquals("Size must remain unchanged after duplicate add", compact + 1, set.size());
    }

    /**
     * Test iterator behavior – it must iterate over each distinct element
     * exactly once and respect case‑insensitivity.
     */
    @Test
    public void testIterator() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("One");
        set.add("Two");
        set.add("three");

        // Adding a duplicate with different case must not increase size
        set.add("ONE");

        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }

        assertEquals("Iterator must return exactly three distinct elements", 3, iterated.size());
        assertThat(iterated, containsInAnyOrder("One", "Two", "three"));
    }

    /**
     * Verify that clear empties the set and that subsequent operations work
     * as expected.
     */
    @Test
    public void testClear() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("alpha");
        set.add("beta");
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());

        // After clearing, we should be able to add again
        assertTrue(set.add("gamma"));
        assertEquals(1, set.size());
        assertTrue(set.contains("GAMMA"));
    }

    /**
     * Test removal of a non‑existent element returns {@code false}
     * and does not affect the set.
     */
    @Test
    public void testRemoveNonExistent() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("exists");
        assertFalse("Removing a value that is not present must return false", set.remove("missing"));
        assertEquals("Set size must stay unchanged after failed remove", 1, set.size());
    }

    /**
     * Verify that adding {@code null} behaves consistently with {@link java.util.Set}
     * semantics (i.e., allowed if the implementation permits it).  The underlying
     * {@code CompactSet} permits a single {@code null} entry, so we test that.
     */
    @Test
    public void testNullHandling() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("First null add should succeed", set.add(null));
        assertEquals(1, set.size());
        assertTrue("Set must contain null after addition", set.contains(null));

        // Duplicate null must be rejected
        assertFalse("Adding null again must be rejected", set.add(null));
        assertEquals(1, set.size());

        // Removal of null should succeed
        assertTrue("Removing null must succeed", set.remove(null));
        assertFalse("Set must not contain null after removal", set.contains(null));
    }
}
