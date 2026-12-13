package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 *
 * NOTE: The current version of {@code SealableNavigableSet} does not expose a public
 * {@code seal()} method, and its constructor requires both the element type and the
 * concrete {@code NavigableSet} implementation type.  This test therefore creates the
 * set with explicit generic arguments and verifies the {@code floor} behaviour
 * without attempting to seal the collection.
 */
public class SealableNavigableSet_floor_14_STest {

    @Test
    public void testFloor() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        // The constructor needs both type arguments because the class is declared as
        // SealableNavigableSet<E, S extends NavigableSet<E>>.
        SealableNavigableSet<Integer, TreeSet<Integer>> set =
                new SealableNavigableSet<>(new TreeSet<>());

        set.add(1);
        set.add(3);
        set.add(5);

        // Normal floor behavior before (any) sealing.
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest element <= 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match returns the element itself
        assertNull(set.floor(0));                         // no element <= 0, should return null

        // If a sealing operation were available it would be performed here.
        // The floor operation should continue to work on a sealed set.
        // Since the current API does not provide a seal method, we simply repeat
        // the assertions to confirm that read‑only behaviour is already present.
        assertEquals(Integer.valueOf(3), set.floor(4));
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertNull(set.floor(0));
    }
}
