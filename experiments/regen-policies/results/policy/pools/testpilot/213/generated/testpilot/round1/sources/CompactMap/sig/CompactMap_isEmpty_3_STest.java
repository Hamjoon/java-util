package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactMap and verify it reports empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Add a single entry and verify the map is no longer empty
        map.put("key1", 42);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("key1");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear them all, and verify emptiness
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertFalse("Map with multiple entries should not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
