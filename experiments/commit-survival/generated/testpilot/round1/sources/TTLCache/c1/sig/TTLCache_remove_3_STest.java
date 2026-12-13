package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code remove(Object)} method of {@link TTLCache}.
 */
public class TTLCache_remove_3_STest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so that entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify initial size.
        assertEquals("Cache should contain two entries after puts", 2, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("first");
        assertEquals("Removed value should be the one associated with the key", Integer.valueOf(1), removed);

        // The key should no longer be present.
        assertNull("Removed key should no longer be in the cache", cache.get("first"));

        // Size should have decreased by one.
        assertEquals("Cache size should decrement after removal", 1, cache.size());

        // Removing a non‑existent key should return null and leave the cache unchanged.
        Integer nonExistent = cache.remove("nonexistent");
        assertNull("Removing a missing key should return null", nonExistent);
        assertEquals("Cache size should remain unchanged after removing a missing key", 1, cache.size());

        // Finally, remove the remaining entry and verify the cache is empty.
        assertEquals(Integer.valueOf(2), cache.remove("second"));
        assertTrue("Cache should be empty after removing all entries", cache.isEmpty());
    }
}
