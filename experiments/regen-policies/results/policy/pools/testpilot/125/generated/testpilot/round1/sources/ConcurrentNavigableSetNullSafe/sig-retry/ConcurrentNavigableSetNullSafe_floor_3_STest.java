package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_STest {

    @Test
    public void testFloor() {
        // Create a null‑safe concurrent navigable set of Integers
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a few ordered values
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal floor behaviour
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest ≤ 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match returns itself
        assertNull(set.floor(0));                         // nothing ≤ 0

        // Null‑safety: floor(null) must not throw NPE.
        // According to the current implementation, a null argument is treated as
        // the highest possible key, so the floor of null is the greatest element
        // in the set.
        assertEquals(Integer.valueOf(5), set.floor(null));

        // Verify that the set still contains the original elements (no side‑effects)
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertTrue(set.contains(5));
        assertEquals(3, set.size());
    }
}
