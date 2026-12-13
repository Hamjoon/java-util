package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy with a modest max size.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5);

        // Populate the cache.
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that values are present before clear.
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Invoke the method under test.
        cache.clear();

        // After clear, previously stored keys must return null.
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Verify that the underlying map is indeed empty using reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> internalMap =
                (ConcurrentHashMapNullSafe<String, String>) cacheField.get(cache);
        assertEquals("Internal cache should be empty after clear()", 0, internalMap.size());

        // Ensure the cache can be used again after being cleared.
        cache.put("four", "4");
        assertEquals("4", cache.get("four"));
    }
}
