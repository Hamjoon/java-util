package com.cedarsoftware.util;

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
        // LRUCache in this version does not provide a generic constructor that can be
        // instantiated with the diamond operator, so we create a raw instance and cast it.
        @SuppressWarnings("unchecked")
        LRUCache<Integer, String> cache = (LRUCache<Integer, String>) new LRUCache();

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
