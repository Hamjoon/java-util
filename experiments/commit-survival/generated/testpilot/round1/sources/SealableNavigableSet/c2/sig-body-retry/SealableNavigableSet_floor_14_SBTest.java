package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 */
public class SealableNavigableSet_floor_14_SBTest {

    @Test
    public void testFloor() {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal (mutable) behavior
        assertEquals(Integer.valueOf(1), set.floor(1));   // exact match
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest element <= 4
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match
        assertNull(set.floor(0));                         // no element <= 0

        // The current version of SealableNavigableSet does not expose a public
        // seal() method, so we simply skip sealing. If a seal operation becomes
        // available in the future, the following line can be uncommented:
        // ((com.cedarsoftware.util.Sealable) set).seal();

        // After (potential) sealing, floor should still return the same results
        assertEquals(Integer.valueOf(1), set.floor(1));
        assertEquals(Integer.valueOf(3), set.floor(4));
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertNull(set.floor(0));
    }
}
