package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableMap and verify its initial size
        SealableMap<String, Integer> map = new SealableMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a few entries and verify the size updates accordingly
        map.put("one", 1);
        assertEquals("Size should be 1 after one insertion", 1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size should be 3 after three insertions", 3, map.size());

        // Seal the map and ensure the size remains unchanged
        map.seal();
        assertEquals("Size should remain 3 after sealing", 3, map.size());

        // Verify that attempting to modify the sealed map does not affect size
        try {
            map.put("four", 4);
            fail("Expected an IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException | UnsupportedOperationException ignored) {
            // Expected exception – the map is sealed
        }
        assertEquals("Size should still be 3 after failed insertion on sealed map", 3, map.size());
    }
}
