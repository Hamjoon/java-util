package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_SDTest {

    @Test
    public void testSize() {
        CompactMap<String, Integer> map = new CompactMap<>();

        // Empty map should have size 0
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add entries and verify size increments
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three puts", 3, map.size());

        // Overwrite an existing key – size must stay the same
        map.put("two", 22);
        assertEquals("Overwriting an existing key should not change size", 3, map.size());

        // Remove a key and verify size decrements
        map.remove("one");
        assertEquals("Map should have size 2 after removal", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear", 0, map.size());
    }
}
