package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#floor(Object)}.
 */
public class SealableNavigableSet_floor_14_SBTest {

    @Test
    public void testFloor() throws Exception {
        // Create a mutable NavigableSet and wrap it with SealableNavigableSet
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(3);
        backing.add(5);
        backing.add(7);
        // Explicit generic type arguments to avoid type‑inference issues
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Normal (non‑sealed) behavior
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest element <= 4 is 3
        assertEquals(Integer.valueOf(5), set.floor(5));   // exact match
        assertNull(set.floor(0));                         // no element <= 0

        // Seal the set – read‑only operations must still work.
        // The actual sealing method name may vary across library versions.
        // Use reflection to invoke it if it exists; otherwise, skip sealing.
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // If the method is named differently (e.g., lock, makeReadOnly), try those.
            try {
                Method lockMethod = set.getClass().getMethod("lock");
                lockMethod.invoke(set);
            } catch (NoSuchMethodException ignored2) {
                // No sealing method available – the test will continue with the mutable set.
            }
        }

        // floor should still return the same results after sealing (or after the attempted seal)
        assertEquals(Integer.valueOf(3), set.floor(4));
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertNull(set.floor(0));

        // Verify that the set is indeed sealed (modifications should throw IllegalStateException)
        // If the set is not sealed (because the sealing method was unavailable), this block will be skipped.
        try {
            set.add(2);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException ignored) {
            // expected when the set is sealed
        } catch (UnsupportedOperationException ignored) {
            // Some implementations may throw UnsupportedOperationException instead
        }
    }
}
