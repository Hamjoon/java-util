package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#ceiling(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_ceiling_4_STest {

    @Test
    public void testCeiling() {
        // Prepare a non‑empty underlying set
        NavigableSet<String> underlying = new ConcurrentSkipListSet<>();
        underlying.add("a");
        underlying.add("b");
        underlying.add("c");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(underlying);

        // 1. Exact match – should return the element itself
        assertEquals("b", safeSet.ceiling("b"));

        // 2. No exact match but a higher element exists – should return the next higher element
        assertEquals("c", safeSet.ceiling("bb"));

        // 3. Null argument – the wrapper must not throw NPE, should return null
        assertNull(safeSet.ceiling(null));

        // 4. Empty underlying set – any non‑null argument should yield null
        ConcurrentNavigableSetNullSafe<String> emptySafeSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        assertNull(emptySafeSet.ceiling("any"));
    }
}
