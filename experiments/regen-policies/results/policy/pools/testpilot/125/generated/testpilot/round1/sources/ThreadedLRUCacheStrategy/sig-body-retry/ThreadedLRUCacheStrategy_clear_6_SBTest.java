package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a cache strategy with a reasonable size and concurrency level,
        // then put a couple of entries
        ThreadedLRUCacheStrategy<String, String> cacheStrategy = new ThreadedLRUCacheStrategy<>(10, 2);
        cacheStrategy.put("key1", "value1");
        cacheStrategy.put("key2", "value2");

        // Verify that the entries are present before clearing
        assertEquals("value1", cacheStrategy.get("key1"));
        assertEquals("value2", cacheStrategy.get("key2"));

        // Act: clear the cache
        cacheStrategy.clear();

        // Assert: the public API should now return null for the previously stored keys
        assertNull("Cache should return null after clear for key1", cacheStrategy.get("key1"));
        assertNull("Cache should return null after clear for key2", cacheStrategy.get("key2"));

        // Additionally, verify that the internal map is empty via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalCache =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(cacheStrategy);
        assertTrue("Internal cache map should be empty after clear()", internalCache.isEmpty());
    }
}
