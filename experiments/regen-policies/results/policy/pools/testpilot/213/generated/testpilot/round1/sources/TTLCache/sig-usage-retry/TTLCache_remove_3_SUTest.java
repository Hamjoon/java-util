package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SUTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        // Explicitly specify the generic types in the constructor to avoid type‑inference issues.
        // The TTL value (e.g., 5 seconds) is large enough for the duration of this test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5_000L);

        // Populate the cache with two entries.
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify initial size.
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removedValue = cache.remove("first");
        assertEquals(Integer.valueOf(10), removedValue);

        // The key should no longer be present.
        assertNull(cache.get("first"));
        // Size should have decreased by one.
        assertEquals(1, cache.size());

        // Removing a non‑existent key should return null and leave the cache unchanged.
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        // Removing the same key again should also return null.
        assertNull(cache.remove("first"));
        assertEquals(1, cache.size());

        // Finally, remove the remaining entry and verify the cache becomes empty.
        assertEquals(Integer.valueOf(20), cache.remove("second"));
        assertTrue(cache.isEmpty());
    }
}
