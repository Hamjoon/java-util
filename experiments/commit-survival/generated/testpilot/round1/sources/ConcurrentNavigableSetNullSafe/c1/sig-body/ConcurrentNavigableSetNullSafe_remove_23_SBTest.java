package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_SBTest {

    @Test
    public void testRemove() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a regular element and a null element
        assertTrue("add regular element", set.add("alpha"));
        assertTrue("add null element", set.add(null));

        // Removing an existing regular element should succeed and return true
        assertTrue("remove existing element", set.remove("alpha"));
        assertFalse("element should no longer be present", set.contains("alpha"));

        // Removing the null element should also succeed and return true
        assertTrue("remove null element", set.remove(null));
        assertFalse("null element should no longer be present", set.contains(null));

        // Attempting to remove a non‑existent element must return false
        assertFalse("remove non‑existent element", set.remove("beta"));
    }
}
