package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code toString()} implementation of {@link LRUCache}.
 * The method simply delegates to the underlying strategy's {@code toString()},
 * so we replace the private {@code strategy} field with a Mockito mock and
 * verify that the cache returns the mock's string representation.
 */
public class LRUCache_toString_14_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Create a cache instance (any size works – we will replace its strategy)
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Mock the strategy that the cache delegates to
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> mockStrategy =
                (LockingLRUCacheStrategy<Integer, String>) Mockito.mock(LockingLRUCacheStrategy.class);

        // Define the mock's toString() result
        Mockito.when(mockStrategy.toString()).thenReturn("MockStrategyString");

        // Inject the mock into the private 'strategy' field of LRUCache
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Verify that LRUCache.toString() returns the mock's string
        assertEquals("MockStrategyString", cache.toString());
    }
}
