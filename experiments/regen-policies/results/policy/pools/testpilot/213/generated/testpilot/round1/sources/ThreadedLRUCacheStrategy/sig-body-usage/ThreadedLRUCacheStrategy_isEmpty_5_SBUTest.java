package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#isEmpty()} method.
 */
public class ThreadedLRUCacheStrategy_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a mock backing cache
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        // First call – the mock reports the cache is empty
        Mockito.when(mockCache.isEmpty()).thenReturn(true);
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(mockCache);
        assertTrue("Cache should be reported as empty", strategy.isEmpty());

        // Second call – change the mock to report a non‑empty cache
        Mockito.when(mockCache.isEmpty()).thenReturn(false);
        assertFalse("Cache should be reported as non‑empty", strategy.isEmpty());

        // Verify that the underlying cache's isEmpty() method was invoked exactly twice
        Mockito.verify(mockCache, Mockito.times(2)).isEmpty();
    }
}
