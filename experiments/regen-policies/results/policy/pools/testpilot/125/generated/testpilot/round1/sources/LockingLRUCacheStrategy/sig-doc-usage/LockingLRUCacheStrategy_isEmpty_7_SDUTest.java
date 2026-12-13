package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SDUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache instance (default constructor uses default max size)
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>();

        // 1. Fresh cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After adding an entry it must report non‑empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry should bring it back to empty
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding again and then clearing should also result in empty
        cache.put("key2", "value2");
        assertFalse("Cache should not be empty after second put()", cache.isEmpty());
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
