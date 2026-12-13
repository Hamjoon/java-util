package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_clear_7_SUTest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));

        // Clear the set and verify it is empty
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(1));
        assertFalse(set.contains(2));
        assertFalse(set.contains(3));

        // Clearing an already‑empty set should remain a no‑op
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // After clearing, the set should behave like a fresh instance
        set.add(42);
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
    }
}
