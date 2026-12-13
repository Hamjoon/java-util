package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with capacity 3
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that existing keys are reported as present
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));

        // Verify that a non‑existent key is reported as absent
        assertFalse(cache.containsKey("d"));
        // Null keys should be reported as absent
        assertFalse(cache.containsKey(null));

        // Access 'a' to make it most‑recently used, then add a new entry to trigger eviction
        cache.get("a");          // touch 'a'
        cache.put("d", 4);       // this should evict the least‑recently used entry ('b')

        // After eviction, 'b' should no longer be present
        assertFalse(cache.containsKey("b"));
        // The other keys should still be present
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("c"));
        assertTrue(cache.containsKey("d"));
    }
}
