package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_ceiling_4_SBUTest {

    @Test
    public void testCeiling() {
        // Set with a null element and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // Basic ceiling behavior with existing and non‑existing keys
        assertEquals(Integer.valueOf(3), set.ceiling(2));   // 2 < 3, next higher is 3
        assertEquals(Integer.valueOf(1), set.ceiling(0));   // 0 < 1, next higher is 1
        assertEquals(Integer.valueOf(3), set.ceiling(3));   // exact match returns itself
        assertEquals(Integer.valueOf(5), set.ceiling(4));   // 4 < 5, next higher is 5
        assertNull(set.ceiling(6));                        // greater than max returns null

        // Null handling – the set contains a null element, so ceiling(null) should return that null
        assertNull(set.ceiling(null));

        // Verify that when the set does NOT contain null, ceiling(null) returns null
        // (the current implementation returns null for a null argument when the set has no null element)
        ConcurrentNavigableSetNullSafe<Integer> setNoNull = new ConcurrentNavigableSetNullSafe<>();
        setNoNull.add(10);
        setNoNull.add(20);
        assertNull(setNoNull.ceiling(null));
    }
}
