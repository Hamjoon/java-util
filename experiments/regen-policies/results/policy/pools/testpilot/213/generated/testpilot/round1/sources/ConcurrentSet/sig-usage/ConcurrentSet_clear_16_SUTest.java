package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SUTest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it with several elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Pre‑condition checks
        assertEquals("Set should contain three elements before clear", 3, set.size());
        assertTrue("Set should contain 'alpha' before clear", set.contains("alpha"));
        assertTrue("Set should contain 'beta' before clear", set.contains("beta"));
        assertTrue("Set should contain 'gamma' before clear", set.contains("gamma"));

        // Act: clear the set
        set.clear();

        // Assert: the set is empty and reports correct state
        assertEquals("Set size should be zero after clear", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain 'alpha' after clear", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear", set.contains("gamma"));

        // Additional sanity: the set can be reused after clear
        set.add("delta");
        assertEquals("Set should contain one element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain 'delta' after adding post‑clear", set.contains("delta"));
    }
}
