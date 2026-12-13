package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_size_19_SBTest {

    @Test
    public void testSize() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a real concurrent set
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Initially the set should be empty
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a few elements and verify size increments correctly
        assertTrue(set.add("alpha"));
        assertEquals(1, set.size());

        assertTrue(set.add("beta"));
        assertEquals(2, set.size());

        // Adding a duplicate should not change the size
        assertFalse(set.add("alpha"));
        assertEquals(2, set.size());

        // Remove an element and verify size decrements
        assertTrue(set.remove("beta"));
        assertEquals(1, set.size());

        // Removing a non‑existent element should leave size unchanged
        assertFalse(set.remove("gamma"));
        assertEquals(1, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals(0, set.size());
    }
}
