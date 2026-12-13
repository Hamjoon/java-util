package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_7_STest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it with a few elements
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals(3, set.size());
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));

        // Clear the set and verify it is empty
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(10));
        assertFalse(set.contains(20));
        assertFalse(set.contains(30));

        // Verify that the set can be reused after clear
        set.add(40);
        assertEquals(1, set.size());
        assertTrue(set.contains(40));
        assertFalse(set.isEmpty());

        // Clear again on a single‑element set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }
}
