package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#floorKey(Object)}.
 */
public class SealableNavigableMap_floorKey_18_SBTest {

    @Test
    public void testFloorKey() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Basic floorKey behavior when the exact key exists.
        assertEquals(Integer.valueOf(3), map.floorKey(3));

        // floorKey when the key is not present but a lower key exists.
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // floorKey when the key is lower than any entry – should return null.
        assertNull(map.floorKey(0));

        // floorKey when the key is higher than the highest entry.
        assertEquals(Integer.valueOf(5), map.floorKey(6));

        // Verify that sealing the map does not affect floorKey semantics.
        map.seal(); // assuming seal() makes the map read‑only but still functional
        assertEquals(Integer.valueOf(3), map.floorKey(3));
        assertEquals(Integer.valueOf(3), map.floorKey(4));
        assertNull(map.floorKey(0));
        assertEquals(Integer.valueOf(5), map.floorKey(6));

        // Ensure the underlying NavigableMap view behaves the same.
        NavigableMap<Integer, String> nav = map;
        assertEquals(Integer.valueOf(3), nav.floorKey(3));
        assertEquals(Integer.valueOf(3), nav.floorKey(4));
        assertNull(nav.floorKey(0));
        assertEquals(Integer.valueOf(5), nav.floorKey(6));
    }
}
