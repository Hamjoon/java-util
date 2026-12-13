package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_STest {

    @Test
    public void testFloor() {
        // Create a backing ConcurrentSkipListSet (which is a NavigableSet) and wrap it.
        NavigableSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set with a few values.
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal cases
        assertEquals("Floor of 4 should be 3", Integer.valueOf(3), set.floor(4));
        assertEquals("Floor of 5 should be 5 (exact match)", Integer.valueOf(5), set.floor(5));
        assertEquals("Floor of 2 should be 1", Integer.valueOf(1), set.floor(2));

        // Edge cases
        assertNull("Floor of a value smaller than the smallest element should be null", set.floor(0));

        // The wrapper treats a null argument as “no upper bound”, returning the greatest element.
        assertEquals("Floor of null should be the greatest element (5)", Integer.valueOf(5), set.floor(null));

        // When the set is empty, floor should always return null.
        set.clear();
        assertNull("Floor on an empty set should be null", set.floor(10));
        assertNull("Floor on an empty set with null argument should be null", set.floor(null));
    }
}
