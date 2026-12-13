package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_7_SUTest {

    @Test
    public void testClear() {
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor.
        // The public constructor requires the maximum cache size and the
        // concurrency level (number of segments).  Use reasonable defaults.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 4);

        // populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // sanity checks before clear
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // invoke the method under test
        cache.clear();

        // after clear the public API must report an empty cache
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Getting a previously stored key must return null after clear", cache.get("key1"));
        assertNull("Getting a previously stored key must return null after clear", cache.get("key2"));
        assertNull("Getting a previously stored key must return null after clear", cache.get("key3"));

        // the cache must still be usable after being cleared
        cache.put("newKey", "newValue");
        assertEquals("Cache should accept new entries after clear", 1, cache.size());
        assertEquals("newValue", cache.get("newKey"));

        // verify that the internal map used by the strategy is also empty
        try {
            java.lang.reflect.Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Object mapObj = mapField.get(cache);
            assertTrue("Internal map field should be a ConcurrentHashMapNullSafe", mapObj instanceof ConcurrentHashMapNullSafe);
            ConcurrentHashMapNullSafe internalMap = (ConcurrentHashMapNullSafe) mapObj;
            assertEquals("Internal map must be empty after clear", 0, internalMap.size());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on internal map failed: " + e);
        }
    }
}
