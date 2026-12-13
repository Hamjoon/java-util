package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code pollFirst()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The wrapper should correctly handle {@code null} values (which are masked internally)
 * and return them in the proper order.
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_SBTest {

    @Test
    public void testPollFirst() {
        // Backing concurrent navigable set (does not allow nulls itself)
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();

        // The null‑safe wrapper
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set – include a null element
        assertTrue(set.add("b"));
        assertTrue(set.add(null));
        assertTrue(set.add("a"));

        // pollFirst should return the masked null first
        String first = set.pollFirst();
        assertNull("First poll should return null (masked null element)", first);

        // Next element should be the smallest non‑null value
        String second = set.pollFirst();
        assertEquals("Second poll should return the smallest non‑null element", "a", second);

        // Then the remaining element
        String third = set.pollFirst();
        assertEquals("Third poll should return the remaining element", "b", third);

        // The set is now empty – further polls return null
        assertNull("Polling an empty set should return null", set.pollFirst());
    }
}
