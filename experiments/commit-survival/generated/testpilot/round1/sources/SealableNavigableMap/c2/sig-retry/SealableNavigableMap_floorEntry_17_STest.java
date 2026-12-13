package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_floorEntry_17_STest {

    @Test
    public void testFloorEntry() {
        // Create a mutable SealableNavigableMap and populate it.
        // The concrete implementation requires an underlying NavigableMap (e.g., TreeMap) to be supplied.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());

        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");

        // Normal (non‑sealed) behaviour
        Map.Entry<Integer, String> e1 = map.floorEntry(4);
        assertNotNull("floorEntry(4) should return an entry", e1);
        assertEquals(Integer.valueOf(3), e1.getKey());
        assertEquals("b", e1.getValue());

        Map.Entry<Integer, String> e2 = map.floorEntry(5);
        assertNotNull("floorEntry(5) should return the exact match", e2);
        assertEquals(Integer.valueOf(5), e2.getKey());
        assertEquals("c", e2.getValue());

        assertNull("floorEntry(0) should return null when no key is <= 0", map.floorEntry(0));

        // Seal the map – modifications are now prohibited, but read‑only operations must still work
        map.seal();

        Map.Entry<Integer, String> e3 = map.floorEntry(2);
        assertNotNull("After sealing, floorEntry(2) should still work", e3);
        assertEquals(Integer.valueOf(1), e3.getKey());
        assertEquals("a", e3.getValue());

        // Verify that the map is still immutable for writes (optional sanity check)
        try {
            map.put(7, "d");
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }
}
