package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_floor_3_SUTest {

    @Test
    public void testFloor() {
        // Arrange: create a null‑safe navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);   // null is allowed

        // Act & Assert

        // Exact match – floor should return the element itself
        assertEquals(Integer.valueOf(3), set.floor(3));

        // Non‑existent element – greatest element less than 4 is 3
        assertEquals(Integer.valueOf(3), set.floor(4));

        // Value greater than the highest element – should return the highest (5)
        assertEquals(Integer.valueOf(5), set.floor(10));

        // Value lower than any non‑null element – null is the only candidate
        assertNull(set.floor(0));

        // floor(null) – the set contains a null element, so the result is null
        assertNull(set.floor(null));
    }
}
