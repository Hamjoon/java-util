package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBDUTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL and a small max size.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000, 5);

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Clear the cache.
        cache.clear();

        // After clear the cache must be empty and all previous keys must return null.
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Key 'one' should be absent after clear", cache.get("one"));
        assertNull("Key 'two' should be absent after clear", cache.get("two"));
        assertNull("Key 'three' should be absent after clear", cache.get("three"));

        // Adding new entries after a clear should work normally.
        cache.put("four", 4);
        assertEquals("Cache should contain one entry after adding post‑clear", 1, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
