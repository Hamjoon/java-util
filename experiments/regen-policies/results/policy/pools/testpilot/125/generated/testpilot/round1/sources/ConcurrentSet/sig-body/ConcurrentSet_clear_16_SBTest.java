package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");

        // Pre‑condition checks
        assertEquals("Set should contain two elements before clear", 2, set.size());
        assertTrue("Set should contain 'alpha' before clear", set.contains("alpha"));
        assertTrue("Set should contain 'beta' before clear", set.contains("beta"));

        // Act: clear the set
        set.clear();

        // Assert: the set is empty
        assertEquals("Set should be empty after clear", 0, set.size());
        assertTrue("Set should report empty after clear", set.isEmpty());

        // Additional sanity: we can add new elements after clearing
        set.add("gamma");
        assertEquals("Set should contain one element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("gamma"));
    }
}
