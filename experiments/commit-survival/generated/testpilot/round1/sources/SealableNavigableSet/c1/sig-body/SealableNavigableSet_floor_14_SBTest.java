package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 */
public class SealableNavigableSet_floor_14_SBTest {

    @Test
    public void testFloor() {
        // Create a mutable NavigableSet and wrap it with SealableNavigableSet
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(3);
        backing.add(5);
        backing.add(7);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // Normal (non‑sealed) behavior
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest element <= 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match
        assertNull(set.floor(0));                         // no element <= 0

        // Seal the set – read‑only operations must still work
        set.seal();

        // floor should still return the same results after sealing
        assertEquals(Integer.valueOf(3), set.floor(4));
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertNull(set.floor(0));

        // Verify that the set is indeed sealed (modifications throw)
        try {
            set.add(2);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }
}
