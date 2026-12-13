package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_SBTest {

    @Test
    public void testLast() {
        // Create a real ConcurrentNavigableSet and wrap it with the null‑safe wrapper.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // ---- Scenario 1: the set contains only a null element (masked internally) ----
        // The wrapper should allow adding null, which it masks internally.
        assertTrue("Adding null should succeed", set.add(null));

        // The last() method must unmask the stored sentinel and return a genuine null.
        assertThat("last() should return null when the only element is a null",
                set.last(), Matchers.nullValue());

        // Clean the set for the next scenario.
        set.clear();

        // ---- Scenario 2: the set contains a regular (non‑null) element ----
        String element = "zeta";
        assertTrue("Adding a non‑null element should succeed", set.add(element));

        // The last() method should return the element itself.
        assertThat("last() should return the highest (and only) element",
                set.last(), Matchers.is(element));
    }
}
