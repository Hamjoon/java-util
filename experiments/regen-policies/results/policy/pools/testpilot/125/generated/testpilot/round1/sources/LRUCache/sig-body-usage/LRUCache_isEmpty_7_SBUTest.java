package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty after construction", cache.isEmpty());

        // 2. After adding an entry it must report non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put", cache.isEmpty());

        // 3. Removing the only entry returns it to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the sole entry", cache.isEmpty());

        // 4. Add several entries and verify non‑empty, then clear and verify empty again.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should not be empty after multiple puts", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
