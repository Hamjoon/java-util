package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#isEmpty()} method.
 */
public class ThreadedLRUCacheStrategy_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a mock that calls real methods (so the actual isEmpty() implementation is used)
        ThreadedLRUCacheStrategy<?, ?> strategy = Mockito.mock(ThreadedLRUCacheStrategy.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the private 'cache' field and make it accessible
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);

        // Initialise the backing cache with an empty ConcurrentHashMapNullSafe
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> backingCache = new ConcurrentHashMapNullSafe<>();
        cacheField.set(strategy, backingCache);

        // The cache should be empty right after construction
        assertTrue("Cache should be empty initially", strategy.isEmpty());

        // Add an entry directly to the backing cache
        backingCache.put("key", "value");

        // Now the cache must report non‑empty
        assertFalse("Cache should report non‑empty after adding an entry", strategy.isEmpty());
    }
}
