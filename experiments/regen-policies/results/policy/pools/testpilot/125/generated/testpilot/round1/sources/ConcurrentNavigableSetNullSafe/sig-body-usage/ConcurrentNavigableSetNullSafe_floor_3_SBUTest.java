package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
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
        // the method should return the null element if it is present.
        assertNull(set.floor(0)); // null is considered less than any non‑null, so floor(0) is null

        // Floor of a null argument should return the null element if present,
        // otherwise null. Here null is present, so we expect null.
        assertNull(set.floor(null));

        // Remove the null element and verify the behaviour changes accordingly.
        set.remove(null);
        assertNull(set.floor(0)); // now no null, still null result
        assertNull(set.floor(null)); // null argument with no null element yields null

        // Verify that an empty set always returns null.
        set.clear();
        assertNull(set.floor(10));
        assertNull(set.floor(null));
    }
}
