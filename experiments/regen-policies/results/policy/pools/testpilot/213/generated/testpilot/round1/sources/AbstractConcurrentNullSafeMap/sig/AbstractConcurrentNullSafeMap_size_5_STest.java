package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_size_5_STest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Initially the map should be empty.
        assertEquals("Map should be empty initially", 0, map.size());

        // Add a single entry and verify size increments.
        map.put("one", 1);
        assertEquals("Map should contain one entry after first put", 1, map.size());

        // Add two more entries.
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain three entries after three puts", 3, map.size());

        // Remove one entry and verify size decrements.
        map.remove("two");
        assertEquals("Map should contain two entries after removal", 2, map.size());

        // Adding a duplicate key should not change the size (value is replaced).
        map.put("one", 10);
        assertEquals("Replacing an existing key should not change size", 2, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
