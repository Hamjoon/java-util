package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactMap and verify that isEmpty() reports true
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Add an entry and verify that isEmpty() reports false
        map.put("key1", 42);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Remove the entry and verify that the map becomes empty again
        map.remove("key1");
        assertTrue("Map should be empty after removing its only entry", map.isEmpty());

        // Add a null value (CompactMap allows null values) and verify non‑empty state
        map.put("nullValue", null);
        assertFalse("Map with a null value should not be empty", map.isEmpty());

        // Clear the map and verify emptiness
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
