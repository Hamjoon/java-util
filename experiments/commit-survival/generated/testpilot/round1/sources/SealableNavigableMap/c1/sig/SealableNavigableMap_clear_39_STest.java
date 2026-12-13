package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_clear_39_STest {

    @Test
    public void testClear() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));

        // Clear the map and verify it is empty
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // Re‑populate, seal the map and ensure clear() is prohibited
        map.put("alpha", 10);
        map.put("beta", 20);
        map.seal(); // make the map immutable

        try {
            map.clear();
            fail("Expected IllegalStateException when clearing a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – the map is sealed and cannot be modified
        }

        // The sealed map should still contain its entries
        assertEquals(2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
    }
}
