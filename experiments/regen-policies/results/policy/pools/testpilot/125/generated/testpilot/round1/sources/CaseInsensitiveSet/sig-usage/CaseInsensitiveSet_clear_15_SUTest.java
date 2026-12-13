package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SUTest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it with a few values (case‑insensitive)
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Alpha");
        set.add("Beta");
        set.add("Gamma");

        // Pre‑condition checks
        assertEquals("Set should contain three elements before clear", 3, set.size());
        assertTrue("Set should contain 'alpha' (case‑insensitive)", set.contains("alpha"));
        assertTrue("Set should contain 'BETA' (case‑insensitive)", set.contains("BETA"));
        assertFalse("Set should not be empty before clear", set.isEmpty());

        // Act: clear the set
        set.clear();

        // Assert: the set is now empty
        assertEquals("Set size should be zero after clear", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain any former element after clear", set.contains("alpha"));
        assertFalse("Set should not contain any former element after clear", set.contains("beta"));
        assertFalse("Set should not contain any former element after clear", set.contains("gamma"));

        // Additional sanity: adding after clear works as expected
        set.add("Delta");
        assertEquals("Set size should be one after adding a new element", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("delta"));
    }
}
