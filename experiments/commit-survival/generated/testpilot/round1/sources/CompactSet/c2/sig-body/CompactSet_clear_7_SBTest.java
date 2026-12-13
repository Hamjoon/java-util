package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_7_SBTest {

    @Test
    public void testClear() {
        // Create a new CompactSet and verify it starts empty
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // Populate the set with a few elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Invoke clear() and verify the set is empty again
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains("beta"));
        assertFalse(set.contains("gamma"));

        // Calling clear() on an already‑empty set should be a no‑op
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // After clearing, the set should still be usable
        set.add("delta");
        assertEquals(1, set.size());
        assertTrue(set.contains("delta"));
    }
}
