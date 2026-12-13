package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code toString()} implementation of {@link LRUCache}.
 * The method simply delegates to the underlying cache strategy's {@code toString()}.
 */
public class LRUCache_toString_13_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a cache instance – the concrete constructor is not important for this test.
        LRUCache<Integer, String> cache = new LRUCache<>();

        // Mock the strategy that the cache delegates to.
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> mockStrategy =
                (LockingLRUCacheStrategy<Integer, String>) Mockito.mock(LockingLRUCacheStrategy.class);
        Mockito.when(mockStrategy.toString()).thenReturn("MockStrategyString");

        // Inject the mock strategy into the cache via reflection.
        java.lang.reflect.Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Verify that LRUCache.toString() returns the strategy's string.
        assertEquals("MockStrategyString", cache.toString());
    }
}
