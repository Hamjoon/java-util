package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 */
public class SealableNavigableSet_floor_14_STest {

    @Test
    public void testFloor() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal floor behavior before sealing.
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest element <= 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match returns the element itself
        assertNull(set.floor(0));                         // no element <= 0, should return null

        // Seal the set – it becomes read‑only but should still support read operations.
        set.seal();

        // Floor should still work after sealing.
        assertEquals(Integer.valueOf(3), set.floor(4));
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertNull(set.floor(0));
    }
}
