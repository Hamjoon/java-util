package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableMap and verify its size is 0
        SealableMap<String, Integer> map = new SealableMap<>();
        assertEquals("New map should be empty", 0, map.size());

        // Add two entries and verify the size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries", 2, map.size());

        // Remove one entry and verify the size decreases
        map.remove("one");
        assertEquals("Map should contain one entry after removal", 1, map.size());

        // Clear the map and verify the size returns to 0
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());

        // Re‑populate, seal the map and verify size is unchanged after sealing
        map.put("alpha", 10);
        map.put("beta", 20);
        assertEquals("Map should contain two entries before sealing", 2, map.size());

        map.seal(); // make the map immutable
        assertEquals("Size should remain the same after sealing", 2, map.size());

        // Attempting to modify a sealed map should not change its size.
        // The exact exception type is implementation‑specific; we only care that size stays constant.
        try {
            map.put("gamma", 30);
        } catch (Exception ignored) {
            // Expected – modification is not allowed after sealing
        }
        assertEquals("Size must stay unchanged after a failed put on a sealed map", 2, map.size());
    }
}
