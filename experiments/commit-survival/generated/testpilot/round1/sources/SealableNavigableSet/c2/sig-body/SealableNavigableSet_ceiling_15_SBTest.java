package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#ceiling(Object)}.
 */
public class SealableNavigableSet_ceiling_15_SBTest {

    @Test
    public void testCeiling() {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // The least element >= 2 is 3
        assertEquals(Integer.valueOf(3), set.ceiling(2));

        // The least element >= 3 is 3 itself
        assertEquals(Integer.valueOf(3), set.ceiling(3));

        // No element >= 6, should return null
        assertNull(set.ceiling(6));

        // The least element >= 0 is 1
        assertEquals(Integer.valueOf(1), set.ceiling(0));
    }
}
