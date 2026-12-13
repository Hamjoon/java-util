package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_STest {

    @Test
    public void testSize() {
        // Create a real concurrent navigable set and populate it with two elements.
        NavigableSet<String> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add("alpha");
        backingSet.add("beta");

        // Wrap the backing set with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // The size should reflect the two elements added.
        assertEquals("Initial size should be 2", 2, nullSafeSet.size());

        // Adding a null element via the null‑safe wrapper must not affect the size.
        nullSafeSet.add(null);
        assertEquals("Size should remain 2 after adding null", 2, nullSafeSet.size());

        // Adding a non‑null element should increase the size.
        nullSafeSet.add("gamma");
        assertEquals("Size should be 3 after adding a third element", 3, nullSafeSet.size());
    }
}
