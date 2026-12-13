package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code shutdown()} method of {@link LRUCache}.
 * The test replaces the internal cache strategy with a Mockito mock of
 * {@link ThreadedLRUCacheStrategy} and verifies that the strategy's
 * {@code shutdown()} method is invoked exactly once when the cache is shut down.
 */
public class LRUCache_shutdown_16_SUTest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance (any constructor is fine – we will replace its strategy)
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Create a mock of the threaded strategy
        ThreadedLRUCacheStrategy<Integer, String> mockStrategy =
                Mockito.mock(ThreadedLRUCacheStrategy.class);

        // Inject the mock into the private 'strategy' field of LRUCache
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Invoke shutdown on the cache
        cache.shutdown();

        // Verify that the strategy's shutdown method was called exactly once
        Mockito.verify(mockStrategy, Mockito.times(1)).shutdown();
    }
}
