package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract map using an anonymous subclass.
        // This avoids the need for a specific concrete implementation class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // Initially empty
        assertEquals(0, map.size());

        // Add entries and verify size increments
        map.put("one", 1);
        assertEquals(1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals(3, map.size());

        // Re‑putting an existing key does not change the size
        map.put("two", 22);
        assertEquals(3, map.size());

        // Remove a key and verify size decrements
        map.remove("one");
        assertEquals(2, map.size());

        // Null keys or values are ignored by the null‑safe map; size stays the same
        map.put(null, 99);
        map.put("four", null);
        assertEquals(2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals(0, map.size());
    }
}
