package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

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
        assertTrue("headExclusive should contain null", headExclusive.contains(null));
        assertTrue("headExclusive should contain \"a\"", headExclusive.contains("a"));
        assertFalse("headExclusive should NOT contain \"b\"", headExclusive.contains("b"));
        assertFalse("headExclusive should NOT contain \"c\"", headExclusive.contains("c"));

        // headSet with inclusive upper bound ("b", true)
        NavigableSet<String> headInclusive = set.headSet("b", true);
        assertTrue("headInclusive should contain null", headInclusive.contains(null));
        assertTrue("headInclusive should contain \"a\"", headInclusive.contains("a"));
        assertTrue("headInclusive should contain \"b\"", headInclusive.contains("b"));
        assertFalse("headInclusive should NOT contain \"c\"", headInclusive.contains("c"));

        // Mutate the exclusive view and verify the change propagates to the original set
        assertTrue("Removing null from headExclusive should succeed", headExclusive.remove(null));
        assertFalse("Original set should no longer contain null", set.contains(null));
        assertEquals("Original set size should be 3 after removal", 3, set.size());

        // The inclusive view must reflect the removal as well
        assertFalse("headInclusive should no longer contain null after removal", headInclusive.contains(null));
    }
}
