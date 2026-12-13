package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_floor_3_SBUTest {

    @Test
    public void testFloor() {
        // Create an empty set and verify floor on an empty set returns null
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull("floor on empty set should be null", set.floor(10));

        // Populate the set with a few non‑null values
        set.add(1);
        set.add(3);
        set.add(5);

        // Standard floor behavior
        assertEquals("floor(4) should be 3", Integer.valueOf(3), set.floor(4));
        assertEquals("floor(3) should be 3 (exact match)", Integer.valueOf(3), set.floor(3));
        assertNull("floor(0) should be null (no element <= 0)", set.floor(0));

        // Add a null element – the implementation treats null as the lowest possible value
        set.add(null);

        // floor(null) should return the null element itself
        assertNull("floor(null) should return null when null is present", set.floor(null));

        // With null present, floor of a negative number should resolve to the null element
        assertNull("floor(-1) should resolve to the null element", set.floor(-1));

        // floor of a positive number that is greater than the smallest non‑null element
        // should still return the greatest non‑null element <= the argument, not null
        assertEquals("floor(2) should be 1, not null", Integer.valueOf(1), set.floor(2));
        assertEquals("floor(5) should be 5 (exact match)", Integer.valueOf(5), set.floor(5));
    }
}
