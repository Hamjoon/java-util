package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a maximum of 2 entries and no TTL (0 means entries never expire)
        // The second argument must be an int, not a long, to match the constructor signature.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(2, 0);

        // Initially the cache is empty – containsKey must return false for any key
        assertFalse("Cache should not contain any key initially", cache.containsKey("A"));
        assertFalse("Cache should not contain any key initially", cache.containsKey(null));

        // Add two entries
        cache.put("A", "valueA");
        cache.put("B", "valueB");

        // Both keys must now be present
        assertTrue("Cache should contain key 'A' after insertion", cache.containsKey("A"));
        assertTrue("Cache should contain key 'B' after insertion", cache.containsKey("B"));

        // Access 'A' to make it most‑recently used
        cache.get("A");

        // Insert a third entry – this should evict the least‑recently used entry ('B')
        cache.put("C", "valueC");

        // Verify eviction behaviour
        assertTrue("Cache should still contain the most‑recently used key 'A'", cache.containsKey("A"));
        assertTrue("Cache should contain the newly added key 'C'", cache.containsKey("C"));
        assertFalse("Cache should have evicted the least‑recently used key 'B'", cache.containsKey("B"));

        // Verify that a null key is never reported as present (the implementation treats null as absent)
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
