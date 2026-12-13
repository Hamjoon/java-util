package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_STest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with a few entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));
        assertEquals(3, cache.size());

        // Clear the cache
        cache.clear();

        // After clearing, the cache should be empty and all look‑ups should return null
        assertEquals(0, cache.size());
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertNull(cache.get("key3"));

        // The cache should still be usable after a clear – add a new entry and verify it works
        cache.put("newKey", "newValue");
        assertEquals(1, cache.size());
        assertEquals("newValue", cache.get("newKey"));
    }
}
