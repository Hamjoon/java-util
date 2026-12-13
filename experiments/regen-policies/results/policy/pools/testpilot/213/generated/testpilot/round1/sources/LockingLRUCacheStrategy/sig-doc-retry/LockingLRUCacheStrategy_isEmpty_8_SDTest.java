package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SDTest {

    @Test
    public void testIsEmpty() {
        // The LockingLRUCacheStrategy does not provide a no‑arg constructor.
        // Supply a reasonable max‑size (e.g., 10) to the constructor.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // 1. A newly created cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After adding an entry the cache must report non‑empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. After clearing the cache it must be empty again
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
