package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

/**
 * Tests the {@code remove(Object)} method of {@link TTLCache}.
 */
public class TTLCache_remove_3_SDUTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so that expiration does not interfere with the test.
        // The constructor that accepts a long (milliseconds) is present in the library.
        TTLCache<String, Integer> cache = new TTLCache<>(TimeUnit.MINUTES.toMillis(5));

        // Populate the cache with two entries.
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify initial state.
        assertEquals(Integer.valueOf(10), cache.get("first"));
        assertEquals(Integer.valueOf(20), cache.get("second"));
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removedValue = cache.remove("first");
        assertEquals(Integer.valueOf(10), removedValue);

        // The key should no longer be present.
        assertNull(cache.get("first"));
        assertEquals(1, cache.size());

        // Removing a non‑existent key should return null and leave the cache unchanged.
        Integer missingRemoval = cache.remove("nonexistent");
        assertNull(missingRemoval);
        assertEquals(1, cache.size());

        // Finally, remove the remaining entry and ensure the cache becomes empty.
        Integer lastRemoved = cache.remove("second");
        assertEquals(Integer.valueOf(20), lastRemoved);
        assertTrue(cache.isEmpty());
    }
}
