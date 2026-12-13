package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollLast()}.
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_STest {

    @Test
    public void testPollLast() {
        // Create a backing ConcurrentNavigableSet (skip‑list based) and wrap it.
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Initially the set is empty – pollLast should return null.
        assertNull("pollLast on empty set should return null", set.pollLast());

        // Add a few elements.
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // The natural ordering of strings makes "gamma" the last element.
        String last = set.pollLast();
        assertEquals("pollLast should return the highest (last) element", "gamma", last);
        // After removal, the set should contain the remaining two elements.
        assertEquals("Set size should be reduced after pollLast", 2, set.size());
        assertFalse("Removed element should no longer be present", set.contains("gamma"));
        assertTrue("Remaining elements should still be present", set.contains("alpha"));
        assertTrue("Remaining elements should still be present", set.contains("beta"));

        // Poll again – now "beta" is the last element.
        assertEquals("Second pollLast should return the new last element", "beta", set.pollLast());
        assertEquals("Set size should be 1 after second pollLast", 1, set.size());

        // Final poll – should return the only remaining element.
        assertEquals("Final pollLast should return the last remaining element", "alpha", set.pollLast());
        assertTrue("Set should be empty after removing all elements", set.isEmpty());

        // Subsequent poll on an empty set must again return null.
        assertNull("pollLast on now‑empty set should return null", set.pollLast());
    }
}
