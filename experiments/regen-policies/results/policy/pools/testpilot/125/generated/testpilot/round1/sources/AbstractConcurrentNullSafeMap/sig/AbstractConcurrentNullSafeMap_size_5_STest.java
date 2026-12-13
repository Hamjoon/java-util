package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

// Concrete implementation of AbstractConcurrentNullSafeMap
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;

public class AbstractConcurrentNullSafeMap_size_5_STest {

    @Test
    public void testSize() {
        // Create an empty map and verify initial size
        ConcurrentNullSafeHashMap<String, String> map = new ConcurrentNullSafeHashMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("a", "1");
        assertEquals("Size should be 1 after one put", 1, map.size());

        // Add a second distinct entry
        map.put("b", "2");
        assertEquals("Size should be 2 after two distinct puts", 2, map.size());

        // Adding a duplicate key must not change the size
        map.put("a", "3");
        assertEquals("Size should remain 2 when overwriting an existing key", 2, map.size());

        // Null keys are ignored – size must stay unchanged
        map.put(null, "nullKey");
        assertEquals("Size should remain 2 when a null key is supplied", 2, map.size());

        // Null values are ignored – size must stay unchanged
        map.put("c", null);
        assertEquals("Size should remain 2 when a null value is supplied", 2, map.size());

        // Remove an existing key and verify size decrements
        map.remove("b");
        assertEquals("Size should be 1 after removing an existing key", 1, map.size());

        // Removing a non‑existent key must not affect size
        map.remove("nonexistent");
        assertEquals("Size should stay 1 when removing a non‑existent key", 1, map.size());
    }
}
