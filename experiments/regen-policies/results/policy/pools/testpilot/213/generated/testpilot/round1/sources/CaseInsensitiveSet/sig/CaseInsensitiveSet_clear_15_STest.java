package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_STest {

    @Test
    public void testClear() {
        // Create a set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Alpha");
        set.add("Beta");
        set.add("Gamma");

        // Verify the set contains the expected number of elements (case‑insensitive)
        assertEquals("Set should contain three elements before clear", 3, set.size());
        assertTrue("Set should contain 'alpha' (case‑insensitive)", set.contains("alpha"));
        assertTrue("Set should contain 'BETA' (case‑insensitive)", set.contains("BETA"));
        assertTrue("Set should contain 'GaMmA' (case‑insensitive)", set.contains("GaMmA"));

        // Clear the set
        set.clear();

        // After clear the set must be empty and contain no elements
        assertEquals("Set should be empty after clear", 0, set.size());
        assertFalse("Set should not contain 'alpha' after clear", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear", set.contains("gamma"));

        // The set should still be usable after being cleared
        set.add("Delta");
        assertEquals("Set should contain one element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'delta' after re‑adding", set.contains("delta"));
    }
}
