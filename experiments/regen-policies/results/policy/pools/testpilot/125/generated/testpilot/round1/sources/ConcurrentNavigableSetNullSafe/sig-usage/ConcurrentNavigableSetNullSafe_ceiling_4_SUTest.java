package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NavigableSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_ceiling_4_SUTest {

    @Test
    public void testCeiling() {
        // Arrange: create a null‑safe navigable set and populate it
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);   // the set is allowed to contain a null element

        // Act & Assert: typical ceiling semantics
        assertEquals(Integer.valueOf(3), set.ceiling(2));   // 3 is the least element ≥ 2
        assertEquals(Integer.valueOf(3), set.ceiling(3));   // exact match returns the element itself
        assertEquals(Integer.valueOf(5), set.ceiling(4));   // 5 is the least element ≥ 4
        assertNull(set.ceiling(6));                         // no element ≥ 6, should return null

        // Act & Assert: null argument handling – the implementation is null‑safe,
        // so when the argument is null it should return the stored null element (if any)
        assertNull(set.ceiling(null));                      // null is present in the set, so ceiling(null) returns null

        // Verify that the set content has not been altered by the calls above
        assertEquals(4, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertTrue(set.contains(5));
        assertTrue(set.contains(null));
    }
}
