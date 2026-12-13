package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NavigableSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_ceiling_4_SBUTest {

    @Test
    public void testCeiling() {
        // Create a null‑safe concurrent navigable set and populate it.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // 1. Normal case – element not present but a higher element exists.
        assertEquals(Integer.valueOf(3), set.ceiling(2));

        // 2. Exact match – the element itself should be returned.
        assertEquals(Integer.valueOf(3), set.ceiling(3));

        // 3. Value greater than any element – should return null.
        assertNull(set.ceiling(6));

        // 4. Ceiling of null when null is present – should return null (the stored null value).
        assertNull(set.ceiling(null));

        // 5. Remove the stored null and verify that ceiling(null) now returns null,
        //    because the implementation does not treat a missing null as the smallest element.
        set.remove(null);
        assertNull(set.ceiling(null));

        // 6. Verify that the smallest non‑null element can still be obtained via first().
        assertEquals(Integer.valueOf(1), set.first());
    }
}
