package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;   // <-- concrete implementation that actually exists
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_size_5_SBUTest {

    @Test
    public void testSize() {
        // Use the concrete implementation provided by the library
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Initially the map should be empty
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry
        map.put("one", 1);
        assertEquals("Size should be 1 after one put", 1, map.size());

        // Add a second entry
        map.put("two", 2);
        assertEquals("Size should be 2 after two puts", 2, map.size());

        // Adding a null key or null value should not increase the size
        // (the map is null‑safe and simply ignores such operations)
        map.put(null, 3);
        map.put("three", null);
        assertEquals("Size should remain 2 after attempting to add null key/value", 2, map.size());

        // Remove an existing key
        map.remove("one");
        assertEquals("Size should be 1 after removing one entry", 1, map.size());

        // Remove a non‑existent key – size should stay unchanged
        map.remove("nonexistent");
        assertEquals("Size should remain 1 after removing a missing key", 1, map.size());

        // Clear the map
        map.clear();
        assertEquals("Size should be 0 after clear", 0, map.size());
    }
}
