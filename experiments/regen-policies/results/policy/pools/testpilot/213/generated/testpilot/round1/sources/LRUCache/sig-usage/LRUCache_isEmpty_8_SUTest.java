package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_8_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest capacity.
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // A newly‑created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // After adding an entry the cache must report non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Removing the only entry should bring the cache back to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Adding several entries and then clearing the cache must also result in an empty cache.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should not be empty after multiple puts()", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
