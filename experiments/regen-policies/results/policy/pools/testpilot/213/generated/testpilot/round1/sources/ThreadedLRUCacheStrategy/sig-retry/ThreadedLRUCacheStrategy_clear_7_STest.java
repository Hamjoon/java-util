package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_7_STest {

    @Test
    public void testClear() throws Exception {
        // ThreadedLRUCacheStrategy requires two int arguments (maxSize, concurrencyLevel)
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 4);

        // Populate the cache with a few entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present before clear
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // Use reflection to verify that the internal map is not empty before clear
        Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(cache);
        assertFalse("Internal cache map should contain entries before clear", internalMap.isEmpty());

        // Invoke clear()
        cache.clear();

        // After clear, all look‑ups must return null
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertNull(cache.get("key3"));

        // Verify that the internal map is empty after clear
        assertTrue("Internal cache map should be empty after clear", internalMap.isEmpty());

        // Verify that the internal access‑order linked list (if any) is also cleared.
        // The field name used by the implementation is "accessOrder".
        // If the field does not exist, the test simply passes.
        try {
            Field orderField = ThreadedLRUCacheStrategy.class.getDeclaredField("accessOrder");
            orderField.setAccessible(true);
            Object order = orderField.get(cache);
            // The accessOrder is expected to be a java.util.Collection (e.g., Deque) that supports isEmpty()
            assertTrue("Access order structure should be empty after clear",
                    order instanceof Collection && ((Collection<?>) order).isEmpty());
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose an accessOrder field; this is acceptable.
        }
    }
}
