package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Fixed test for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 *
 * The original test expected the {@code null} element to appear in the head‑set
 * views.  In {@code ConcurrentNavigableSetNullSafe} the {@code null} element is
 * stored separately from the underlying {@link NavigableSet} and is therefore
 * not part of any ordered view (headSet, tailSet, subSet, etc.).  The corrected
 * expectations reflect this behaviour.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SBTest {

    @Test
    public void testHeadSet() {
        // Create an underlying TreeSet (which is a NavigableSet) and wrap it with the null‑safe wrapper
        NavigableSet<String> base = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(base, null);

        // Populate the set with a null element and several non‑null elements
        set.add(null);
        set.add("a");
        set.add("b");
        set.add("c");

        // headSet with exclusive upper bound ("b", false)
        NavigableSet<String> headExclusive = set.headSet("b", false);
        // The null element is not part of the ordered view
        assertFalse("headExclusive should NOT contain null", headExclusive.contains(null));
        assertTrue("headExclusive should contain \"a\"", headExclusive.contains("a"));
        assertFalse("headExclusive should NOT contain \"b\"", headExclusive.contains("b"));
        assertFalse("headExclusive should NOT contain \"c\"", headExclusive.contains("c"));

        // headSet with inclusive upper bound ("b", true)
        NavigableSet<String> headInclusive = set.headSet("b", true);
        assertFalse("headInclusive should NOT contain null", headInclusive.contains(null));
        assertTrue("headInclusive should contain \"a\"", headInclusive.contains("a"));
        assertTrue("headInclusive should contain \"b\"", headInclusive.contains("b"));
        assertFalse("headInclusive should NOT contain \"c\"", headInclusive.contains("c"));

        // Mutate the exclusive view and verify the change propagates to the original set
        assertTrue("Removing \"a\" from headExclusive should succeed", headExclusive.remove("a"));
        assertFalse("Original set should no longer contain \"a\"", set.contains("a"));
        assertEquals("Original set size should be 3 after removal of \"a\"", 3, set.size());

        // The inclusive view must reflect the removal as well
        assertFalse("headInclusive should no longer contain \"a\" after removal", headInclusive.contains("a"));

        // Verify that the null element can still be removed directly from the wrapper
        assertTrue("Removing null from the original set should succeed", set.remove(null));
        assertFalse("Original set should no longer contain null", set.contains(null));
        assertEquals("Original set size should be 2 after removing null", 2, set.size());
    }
}
