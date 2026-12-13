package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_7_STest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy instance (uses default constructor)
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy();

        // Populate the cache with a few entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present before clear
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // The cache should report a non‑zero size (if size() is available)
        try {
            assertTrue("Cache size should be > 0 before clear", cache.size() > 0);
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // size() may not be part of the public API; ignore if unavailable
        }

        // Invoke clear()
        cache.clear();

        // After clear, all look‑ups must return null
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertNull(cache.get("key3"));

        // The public size() method (if present) must report zero
        try {
            assertEquals("Cache size should be 0 after clear", 0, cache.size());
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // size() may not be part of the public API; ignore if unavailable
        }

        // Use reflection to verify that the internal map is empty
        Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(cache);
        assertTrue("Internal cache map should be empty after clear", internalMap.isEmpty());

        // Verify that the internal access‑order linked list (if any) is also cleared.
        // The field name used by the implementation is "accessOrder".
        // If the field does not exist, the test simply passes.
        try {
            Field orderField = ThreadedLRUCacheStrategy.class.getDeclaredField("accessOrder");
            orderField.setAccessible(true);
            Object order = orderField.get(cache);
            // The accessOrder is expected to be a java.util.Deque or similar that supports isEmpty()
            assertTrue("Access order structure should be empty after clear", 
                       order instanceof java.util.Collection && ((java.util.Collection<?>) order).isEmpty());
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose an accessOrder field; this is acceptable.
        }
    }
}
