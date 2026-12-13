package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_remove_23_SUTest {

    @Test
    public void testRemove() {
        // Create a fresh set and populate it with known values
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify initial state
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Remove an existing element – should return true and actually remove it
        boolean removedAlpha = set.remove("alpha");
        assertTrue("Removing an existing element must return true", removedAlpha);
        assertFalse("Element 'alpha' must no longer be present", set.contains("alpha"));
        assertEquals(2, set.size());

        // Attempt to remove a non‑existent element – should return false and leave the set unchanged
        boolean removedDelta = set.remove("delta");
        assertFalse("Removing a non‑existent element must return false", removedDelta);
        assertEquals(2, set.size());

        // Remove another existing element to ensure subsequent removals still work
        boolean removedBeta = set.remove("beta");
        assertTrue(removedBeta);
        assertFalse(set.contains("beta"));
        assertEquals(1, set.size());

        // Removing null should be safe (no NPE) and return false
        boolean removedNull = set.remove(null);
        assertFalse("Removing null should return false", removedNull);
        // The remaining element should still be present
        assertTrue(set.contains("gamma"));
        assertEquals(1, set.size());
    }
}
