package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBUTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Entry 'one' should be removed after clear", cache.get("one"));
        assertNull("Entry 'two' should be removed after clear", cache.get("two"));
        assertNull("Entry 'three' should be removed after clear", cache.get("three"));

        // The cache should still be usable after a clear
        cache.put("four", 4);
        assertEquals("Cache should contain the newly added entry after clear", 1, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
