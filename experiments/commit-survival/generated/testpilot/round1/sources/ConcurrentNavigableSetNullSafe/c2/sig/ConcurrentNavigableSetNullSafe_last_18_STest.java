package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_STest {

    @Test
    public void testLast() {
        // ----- non‑empty set -------------------------------------------------
        // Create a ConcurrentNavigableSetNullSafe that wraps a ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a few values.
        set.add(10);
        set.add(2);
        set.add(7);

        // The natural ordering of Integer should make 10 the last element.
        assertEquals("The last element should be the greatest value (10).",
                Integer.valueOf(10), set.last());

        // ----- empty set -----------------------------------------------------
        // An empty set should return null rather than throwing NoSuchElementException.
        ConcurrentNavigableSetNullSafe<String> emptySet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        assertNull("Calling last() on an empty set should return null.", emptySet.last());
    }
}
