package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#isEmpty()} method.
 */
public class ThreadedLRUCacheStrategy_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a mock backing cache
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        // --------------------------------------------------------------------
        // 2. Build a real strategy instance (the constructor requires two ints)
        // --------------------------------------------------------------------
        // The actual values are irrelevant for this test – we just need a valid instance.
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<>(10, 4);

        // --------------------------------------------------------------------
        // 3. Inject the mock cache into the strategy via reflection
        // --------------------------------------------------------------------
        // The internal field that holds the map is named "cache" in the current
        // implementation of ThreadedLRUCacheStrategy.  If the name changes, adjust
        // the field name accordingly.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // --------------------------------------------------------------------
        // 4. First call – the mock reports the cache is empty
        // --------------------------------------------------------------------
        Mockito.when(mockCache.isEmpty()).thenReturn(true);
        assertTrue("Cache should be reported as empty", strategy.isEmpty());

        // --------------------------------------------------------------------
        // 5. Second call – change the mock to report a non‑empty cache
        // --------------------------------------------------------------------
        Mockito.when(mockCache.isEmpty()).thenReturn(false);
        assertFalse("Cache should be reported as non‑empty", strategy.isEmpty());

        // --------------------------------------------------------------------
        // 6. Verify that the underlying cache's isEmpty() method was invoked exactly twice
        // --------------------------------------------------------------------
        Mockito.verify(mockCache, Mockito.times(2)).isEmpty();
    }
}
