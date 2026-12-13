package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a strategy and inject a known entry into its internal cache
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<>();

        // The cache field is private; obtain it via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalCache = (Map<Object, Object>) cacheField.get(strategy);

        // Verify the cache starts empty, then add a test entry
        assertTrue("Cache should start empty", internalCache.isEmpty());
        internalCache.put("testKey", "testValue");
        assertEquals("Cache should contain one entry before clear()", 1, internalCache.size());

        // Act: invoke the clear method under test
        strategy.clear();

        // Assert: the internal cache must be empty after clear()
        assertTrue("Cache should be empty after clear()", internalCache.isEmpty());
    }
}
