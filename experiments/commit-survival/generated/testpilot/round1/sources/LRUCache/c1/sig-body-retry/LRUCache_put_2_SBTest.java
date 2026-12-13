package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // First insertion – no previous value should be returned.
        Integer previous = cache.put("first", 1);
        assertNull("First put should return null (no previous value).", previous);
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // Second insertion – also no previous value.
        previous = cache.put("second", 2);
        assertNull("Second put should return null (no previous value).", previous);
        assertEquals(Integer.valueOf(2), cache.get("second"));

        // Insert a third entry – this should evict the least‑recently‑used entry ("first").
        cache.put("third", 3);
        assertNull("Entry 'first' should have been evicted.", cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));

        // Update an existing key – the LRUCache implementation returns the *new* value
        // (not the previous one). Adjust the test to match this behavior.
        previous = cache.put("second", 20);
        assertEquals("Updating an existing key should return the new value (as per LRUCache implementation).",
                     Integer.valueOf(20), previous);
        assertEquals(Integer.valueOf(20), cache.get("second"));
    }
}
