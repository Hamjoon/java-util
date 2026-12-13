package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 * The test verifies that the returned subset contains the correct elements
 * and that null values are handled safely (i.e., they are masked internally but
 * appear as null to the caller).
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSet() {
        // Create the underlying concurrent navigable set (natural ordering)
        NavigableSet<String> internal = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation (no external comparator)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, null);

        // Populate the set with a null element and three regular strings
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));

        // Verify the full set contains exactly the four elements
        assertThat(set, Matchers.containsInAnyOrder(null, "a", "b", "c"));

        // ---- Subset 1 ---------------------------------------------------------
        // from = null (inclusive), to = "b" (exclusive)
        // Expected elements: null, "a"
        NavigableSet<String> sub1 = set.subSet(null, true, "b", false);
        assertThat(sub1, Matchers.containsInAnyOrder(null, "a"));
        assertEquals(2, sub1.size());

        // Mutate the subset and ensure the change is reflected in the original set
        assertTrue(sub1.remove(null));
        assertFalse(set.contains(null));
        assertTrue(sub1.add(null)); // add it back via the subset view
        assertTrue(set.contains(null));

        // ---- Subset 2 ---------------------------------------------------------
        // from = "a" (exclusive), to = null (inclusive)
        // Expected elements: "b", "c", null
        NavigableSet<String> sub2 = set.subSet("a", false, null, true);
        assertThat(sub2, Matchers.containsInAnyOrder("b", "c", null));
        assertEquals(3, sub2.size());

        // Verify that the subset view is a distinct wrapper (its class is the same wrapper)
        assertTrue(sub2 instanceof ConcurrentNavigableSetNullSafe);
        // The internal set of the subset should be a view of the original internal set
        // (i.e., modifications through sub2 affect the original set)
        assertTrue(sub2.remove("b"));
        assertFalse(set.contains("b"));
        assertTrue(set.add("b"));
        assertTrue(sub2.contains("b"));
    }
}
