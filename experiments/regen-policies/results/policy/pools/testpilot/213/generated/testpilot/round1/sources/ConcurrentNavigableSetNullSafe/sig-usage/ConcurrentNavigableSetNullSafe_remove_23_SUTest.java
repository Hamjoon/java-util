package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_remove_23_SUTest {

    @Test
    public void testRemove() {
        // Create a new null‑safe concurrent navigable set
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a few elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify that removing an existing element returns true and the element disappears
        assertTrue("Existing element should be removed", set.remove("beta"));
        assertFalse("Removed element must no longer be present", set.contains("beta"));

        // Removing an element that is not present should return false and leave the set unchanged
        assertFalse("Non‑existent element removal should return false", set.remove("delta"));
        assertEquals("Set size should remain unchanged after failed removal", 2, set.size());

        // The implementation is null‑safe: removing null must not throw and must return false
        try {
            boolean result = set.remove(null);
            assertFalse("Removing null should return false", result);
        } catch (Exception e) {
            fail("remove(null) should not throw an exception, but threw: " + e);
        }

        // After all removals, the remaining elements should be exactly the ones we added initially (except "beta")
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
        assertEquals("Final set size should be 2", 2, set.size());
    }
}
