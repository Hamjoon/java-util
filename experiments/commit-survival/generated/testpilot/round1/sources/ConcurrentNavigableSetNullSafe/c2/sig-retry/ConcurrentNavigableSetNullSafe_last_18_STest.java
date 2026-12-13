package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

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
        // An empty set should throw NoSuchElementException (the behaviour of the
        // underlying ConcurrentSkipListSet). The wrapper does not convert this to null.
        ConcurrentNavigableSetNullSafe<String> emptySet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        assertThrows("Calling last() on an empty set should throw NoSuchElementException.",
                java.util.NoSuchElementException.class,
                emptySet::last);
    }
}
