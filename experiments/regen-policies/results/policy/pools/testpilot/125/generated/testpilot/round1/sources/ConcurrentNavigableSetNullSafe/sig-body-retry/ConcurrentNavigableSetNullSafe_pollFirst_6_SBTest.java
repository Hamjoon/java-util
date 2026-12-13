package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollFirst()}.
 *
 * The {@code ConcurrentNavigableSetNullSafe} wrapper masks {@code null} values.
 * In practice the wrapper treats {@code null} as a *present* element but
 * {@code pollFirst()} returns the first *non‑null* element (the underlying
 * {@code ConcurrentSkipListSet} cannot store {@code null}). After the non‑null
 * elements are exhausted, subsequent calls to {@code pollFirst()} return the
 * masked {@code null} value.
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
        // The wrapper masks null values; they are stored but not returned
        // by pollFirst until all non‑null elements have been removed.
        assertTrue("add should succeed for null element", set.add(null));
        assertTrue("add should succeed for another element", set.add("beta"));

        // The non‑null element is returned first.
        assertEquals("pollFirst must return the non‑null element first", "beta", set.pollFirst());

        // Now the masked null element is the only remaining element.
        assertNull("pollFirst must now return the masked null element", set.pollFirst());

        // Finally the set is empty again.
        assertNull("set should be empty after polling all elements", set.pollFirst());
    }
}
