package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NavigableSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_floor_3_SUTest {

    @Test
    public void testFloor() {
        // Arrange: create a null‑safe navigable set and populate it
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);   // the class is expected to tolerate null entries

        // Act & Assert: typical floor semantics
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest ≤ 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match returns itself
        assertEquals(Integer.valueOf(1), set.floor(2));   // greatest ≤ 2 is 1
        assertNull(set.floor(0));                         // no element ≤ 0 (null is ignored)
        assertNull(set.floor(null));                      // null argument should safely return null
    }
}
