package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_6_SUTest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("Set should contain three elements", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Invoke clear()
        set.clear();

        // Verify the set is empty after clear
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be zero after clear()", 0, set.size());
        assertFalse("Set should not contain 'alpha' after clear()", set.contains("alpha"));
        assertFalse("Set should not contain 'beta' after clear()", set.contains("beta"));
        assertFalse("Set should not contain 'gamma' after clear()", set.contains("gamma"));
        assertFalse("Iterator should have no elements after clear()", set.iterator().hasNext());

        // Verify the set can be reused after clear
        set.add("delta");
        assertEquals("Set should contain one element after re‑adding", 1, set.size());
        assertTrue("Set should contain 'delta' after re‑adding", set.contains("delta"));
    }
}
