package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_SBTest {

    @Test
    public void testContains() {
        // Create a backing concurrent navigable set
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a regular element and a null element
        assertTrue("Adding a regular element should succeed", set.add("alpha"));
        assertTrue("Adding a null element should succeed", set.add(null));

        // Positive checks
        assertTrue("Set should contain the regular element", set.contains("alpha"));
        assertTrue("Set should contain null after it was added", set.contains(null));

        // Negative checks
        assertFalse("Set should not contain an element that was never added", set.contains("beta"));
        // The underlying ConcurrentSkipListSet cannot compare different types,
        // so we avoid calling contains with an incompatible type to prevent ClassCastException.
    }
}
