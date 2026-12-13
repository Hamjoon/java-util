package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code toString()} implementation of {@link LRUCache}.
 * The method should delegate to the underlying cache strategy's {@code toString()}.
 */
public class LRUCache_toString_13_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a cache instance – the concrete generic types are irrelevant for this test.
        LRUCache<Object, Object> cache = new LRUCache<>(5);

        // Mock a strategy and define its toString() result.
        LockingLRUCacheStrategy<Object, Object> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        Mockito.when(mockStrategy.toString()).thenReturn("MockStrategyString");

        // Inject the mock strategy into the cache via reflection.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Verify that LRUCache.toString() returns the strategy's string.
        String result = cache.toString();
        assertEquals("MockStrategyString", result);
    }
}
