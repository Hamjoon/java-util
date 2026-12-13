package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SDUTest {

    @Test
    public void testClear() {
        // Create a TTLCache instance (using the no‑arg constructor which uses a default TTL)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache with a few entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present before clearing
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Adding new entries after a clear should work normally
        cache.put("four", 4);
        assertEquals(1, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
