package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class SealableNavigableMap_ceilingKey_20_STest {

    @Test
    public void testCeilingKey() {
        // SealableNavigableMap does not have a no‑arg constructor – it requires a Comparator.
        // Using the natural order comparator for Integer keys.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(Comparator.naturalOrder());

        // Populate the map with a few entries.
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Normal cases
        assertEquals("Ceiling of 0 should be the smallest key 1",
                Integer.valueOf(1), map.ceilingKey(0));
        assertEquals("Ceiling of 2 should be 3",
                Integer.valueOf(3), map.ceilingKey(2));
        assertEquals("Ceiling of 3 should be 3 (exact match)",
                Integer.valueOf(3), map.ceilingKey(3));
        assertEquals("Ceiling of 4 should be 5",
                Integer.valueOf(5), map.ceilingKey(4));
        assertEquals("Ceiling of 5 should be 5 (exact match)",
                Integer.valueOf(5), map.ceilingKey(5));

        // Edge case: no key greater than or equal to the argument
        assertNull("Ceiling of 6 should be null (no such key)", map.ceilingKey(6));

        // After sealing the map, the navigation operation should still work.
        map.seal(); // seal makes the map immutable but does not affect read‑only operations
        assertEquals("After sealing, ceiling of 2 should still be 3",
                Integer.valueOf(3), map.ceilingKey(2));
        assertNull("After sealing, ceiling of 6 should still be null",
                map.ceilingKey(6));
    }
}
