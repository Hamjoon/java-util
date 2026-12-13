package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_clear_24_SUTest {

    @Test
    public void testClear() {
        // Create the set (uses the default constructor)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Verify that the set starts empty
        assertTrue("Set should be empty initially", set.isEmpty());
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a few elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify that elements were added
        assertEquals("Size after adds should be 3", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Clear the set
        set.clear();

        // After clear, the set must be empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size after clear() should be 0", 0, set.size());

        // Calling clear again on an already empty set must not throw and must leave it empty
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Size should still be 0 after second clear()", 0, set.size());
    }
}
