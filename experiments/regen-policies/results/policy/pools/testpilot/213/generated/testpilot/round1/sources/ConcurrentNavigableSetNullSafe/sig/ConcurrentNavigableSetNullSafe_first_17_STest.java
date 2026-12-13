package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirst() {
        // Verify that an empty ConcurrentNavigableSetNullSafe returns null for first()
        ConcurrentNavigableSetNullSafe<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertNull("first() should return null when the set is empty", emptySet.first());

        // Verify that a non‑empty set returns the smallest element according to natural ordering
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(3);
        set.add(7);
        assertEquals("first() should return the smallest element", Integer.valueOf(3), set.first());
    }
}
