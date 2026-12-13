package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableMap and verify its initial size
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        assertEquals("New map should be empty", 0, map.size());

        // Add a few entries and verify the size updates accordingly
        map.put("one", 1);
        assertEquals("Map should contain one entry", 1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain three entries", 3, map.size());

        // Remove an entry and verify the size decreases
        map.remove("two");
        assertEquals("Map should contain two entries after removal", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
