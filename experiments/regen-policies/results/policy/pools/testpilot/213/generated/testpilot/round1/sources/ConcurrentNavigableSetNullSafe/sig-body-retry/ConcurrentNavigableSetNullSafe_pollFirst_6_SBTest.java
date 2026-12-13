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
 *
 * NOTE: In {@code ConcurrentNavigableSetNullSafe} a {@code null} element is treated as
 * the greatest element (i.e., it appears after all non‑null elements when polling
 * from the beginning). Therefore the expected order is:
 *   1. the smallest non‑null element,
 *   2. the next smallest non‑null element,
 *   3. the masked {@code null} element.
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

        // pollFirst should return the smallest non‑null element first
        String first = set.pollFirst();
        assertEquals("First poll should return the smallest non‑null element", "a", first);

        // Next poll should return the next smallest non‑null element
        String second = set.pollFirst();
        assertEquals("Second poll should return the next smallest non‑null element", "b", second);

        // The masked null element should be returned last
        String third = set.pollFirst();
        assertNull("Third poll should return the masked null element", third);

        // The set is now empty – further polls return null
        assertNull("Polling an empty set should return null", set.pollFirst());
    }
}
