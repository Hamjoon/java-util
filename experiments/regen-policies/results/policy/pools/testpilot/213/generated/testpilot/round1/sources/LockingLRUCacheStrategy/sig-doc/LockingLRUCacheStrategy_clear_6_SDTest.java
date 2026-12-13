package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_SDTest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5);

        // Populate the cache with a few entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present and the size reflects them.
        assertEquals(3, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // Invoke the method under test.
        cache.clear();

        // After clearing, the cache should be empty.
        assertEquals(0, cache.size());
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertNull(cache.get("key3"));

        // The cache should still be usable after a clear.
        cache.put("key4", "value4");
        assertEquals(1, cache.size());
        assertEquals("value4", cache.get("key4"));
    }
}
