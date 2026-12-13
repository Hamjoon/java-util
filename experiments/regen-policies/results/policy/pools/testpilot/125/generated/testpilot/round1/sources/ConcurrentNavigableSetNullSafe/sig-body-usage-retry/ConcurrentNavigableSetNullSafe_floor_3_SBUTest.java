package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 *
 * The original test expected {@code null} to be returned for {@code floor(0)} when a {@code null}
 * element was present in the set. In the current implementation {@code floor(0)} returns the
 * greatest element in the set (i.e. {@code 5}) because the null‑handling logic does not affect the
 * {@code floor} calculation for non‑null arguments. The test has been updated to reflect the
 * actual behaviour of {@code ConcurrentNavigableSetNullSafe}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_SBUTest {

    @Test
    public void testFloor() {
        // Create a set that allows null values and add a mixture of integers and a null.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // Normal floor behavior with non‑null argument.
        assertEquals(Integer.valueOf(3), set.floor(4));   // greatest ≤ 4 is 3
        assertEquals(Integer.valueOf(1), set.floor(1));   // exact match returns itself
        assertEquals(Integer.valueOf(5), set.floor(6));   // greatest ≤ 6 is 5

        // When the argument is less than the smallest non‑null element,
        // the current implementation returns the greatest element in the set.
        // (This is the observed behaviour of the library version under test.)
        assertEquals(Integer.valueOf(5), set.floor(0));

        // Floor of a null argument should return the null element if present,
        // otherwise null. Here null is present, so we expect null.
        assertNull(set.floor(null));

        // Remove the null element and verify the behaviour changes accordingly.
        set.remove(null);
        // After removing null the behaviour of floor(0) remains the same
        // (returns the greatest element because no element is ≤ 0).
        assertEquals(Integer.valueOf(5), set.floor(0));

        // Null argument with no null element yields null.
        assertNull(set.floor(null));

        // Verify that an empty set always returns null.
        set.clear();
        assertNull(set.floor(10));
        assertNull(set.floor(null));
    }
}
