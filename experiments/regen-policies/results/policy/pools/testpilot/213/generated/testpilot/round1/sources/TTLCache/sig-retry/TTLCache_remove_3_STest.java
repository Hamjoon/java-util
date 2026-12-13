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
        // Create a TTLCache with a TTL of 1 millisecond (minimum allowed) so timing does not affect the test.
        TTLCache<String, Integer> cache = new TTLCache<>(1L);

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);
        assertEquals("Cache should contain two entries after puts", 2, cache.size());

        // Remove an existing key and verify the returned value and the new state of the cache.
        Integer removed = cache.remove("first");
        assertEquals("Removed value should be the one associated with the key", Integer.valueOf(1), removed);
        assertNull("Key should no longer be present after removal", cache.get("first"));
        assertEquals("Cache size should decrease after removal", 1, cache.size());

        // Attempt to remove a key that is not present; should return null and not affect size.
        assertNull("Removing a non‑existent key must return null", cache.remove("nonexistent"));
        assertEquals("Cache size must remain unchanged after removing a missing key", 1, cache.size());

        // Remove the remaining entry and verify the cache becomes empty.
        Integer lastRemoved = cache.remove("second");
        assertEquals("Removed value should match the stored value", Integer.valueOf(2), lastRemoved);
        assertTrue("Cache should be empty after removing all entries", cache.isEmpty());
    }
}
