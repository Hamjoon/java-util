package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_remove_13_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("first", 10);
        map.put("second", 20);

        // Verify normal removal works when the map is not sealed
        Integer removedValue = map.remove("first");
        assertEquals(Integer.valueOf(10), removedValue);
        assertFalse("Key 'first' should have been removed", map.containsKey("first"));
        assertEquals("Map should contain only one entry after removal", 1, map.size());

        // Seal the map and verify that removal now throws an exception
        map.seal(); // assuming SealableMap provides a seal() method

        try {
            map.remove("second");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException expected) {
            // Expected path – the map is sealed, so removal is prohibited
        }
    }
}
