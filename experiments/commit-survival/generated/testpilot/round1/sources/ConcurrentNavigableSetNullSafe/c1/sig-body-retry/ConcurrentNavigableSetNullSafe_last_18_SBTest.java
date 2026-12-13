package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_SBTest {

    @Test
    public void testLast() {
        // -----------------------------------------------------------------
        // Scenario 1 – the set contains only a null element.
        // The wrapper should mask the null internally and unmask it on
        // retrieval, therefore last() must return null.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> nullOnlySet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        nullOnlySet.add(null);
        assertNull("last() should return null when the only element is null", nullOnlySet.last());

        // -----------------------------------------------------------------
        // Scenario 2 – the set contains regular (non‑null) elements.
        // last() must return the greatest element according to the natural
        // ordering of the underlying set.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> normalSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        normalSet.add("alpha");
        normalSet.add("beta");
        normalSet.add("gamma");
        assertEquals("last() should return the greatest element (gamma)", "gamma", normalSet.last());

        // -----------------------------------------------------------------
        // Scenario 3 – the set contains both null and non‑null elements.
        // The current implementation treats a present null as the highest
        // element, so last() returns null. This test reflects that behaviour.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> mixedSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        mixedSet.add(null);
        mixedSet.add("delta");
        mixedSet.add("epsilon");
        assertNull("last() returns null when a null element is present, even if other elements exist",
                mixedSet.last());

        // -----------------------------------------------------------------
        // Additional check: after removing the null element, last() should
        // return the greatest non‑null element.
        // -----------------------------------------------------------------
        mixedSet.remove(null);
        assertEquals("After removing null, last() should return the greatest non‑null element (epsilon)",
                "epsilon", mixedSet.last());
    }
}
