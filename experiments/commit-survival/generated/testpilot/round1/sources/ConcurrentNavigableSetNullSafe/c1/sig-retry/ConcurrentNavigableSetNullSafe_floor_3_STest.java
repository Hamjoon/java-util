package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_STest {

    @Test
    public void testFloor() {
        // Arrange: create a thread‑safe, null‑safe navigable set with known ordering.
        NavigableSet<Integer> backingSet = new TreeSet<>();
        backingSet.add(1);
        backingSet.add(3);
        backingSet.add(5);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Act & Assert: exact matches
        assertEquals(Integer.valueOf(5), set.floor(5));
        assertEquals(Integer.valueOf(3), set.floor(3));
        assertEquals(Integer.valueOf(1), set.floor(1));

        // Act & Assert: values between existing elements
        assertEquals(Integer.valueOf(3), set.floor(4)); // greatest ≤ 4 is 3
        assertEquals(Integer.valueOf(1), set.floor(2)); // greatest ≤ 2 is 1

        // Act & Assert: values lower than the smallest element
        assertNull(set.floor(0));

        // Act & Assert: null argument – the implementation treats null as the highest possible value,
        // so the floor of null is the greatest element in the set.
        assertEquals(Integer.valueOf(5), set.floor(null));
    }
}
