package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollFirst()}.
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_SBTest {

    @Test
    public void testPollFirst() {
        // Create a real concurrent navigable set to be wrapped.
        NavigableSet<String> internal = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal);

        // 1. Empty set – pollFirst should return null.
        assertNull("pollFirst on an empty set must return null", set.pollFirst());

        // 2. Single non‑null element – pollFirst should return that element.
        assertTrue("add should succeed for non‑null element", set.add("alpha"));
        assertEquals("pollFirst should return the only element present", "alpha", set.pollFirst());

        // After removal the set is empty again.
        assertNull("set should be empty after polling the only element", set.pollFirst());

        // 3. Null element mixed with non‑null elements.
        // The wrapper masks null values, treating them as the lowest element.
        assertTrue("add should succeed for null element", set.add(null));
        assertTrue("add should succeed for another element", set.add("beta"));

        // Null is considered the smallest, so pollFirst must return null first.
        assertNull("pollFirst must return the masked null element first", set.pollFirst());

        // The next pollFirst should return the remaining non‑null element.
        assertEquals("pollFirst must now return the remaining element", "beta", set.pollFirst());

        // Finally the set is empty again.
        assertNull("set should be empty after polling all elements", set.pollFirst());
    }
}
