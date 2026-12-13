package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link LRUCache#hashCode()} delegates to the underlying cache strategy.
 */
public class LRUCache_hashCode_15_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange – create a cache instance (raw type is fine for the test)
        LRUCache<?, ?> cache = new LRUCache<>(10);

        // Use a real strategy instance; its hashCode() will be the expected value
        LockingLRUCacheStrategy<?, ?> realStrategy = new LockingLRUCacheStrategy<>();

        int expectedHash = realStrategy.hashCode();

        // Inject the real strategy into the cache via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, realStrategy);

        // Act – call hashCode on the cache
        int actualHash = cache.hashCode();

        // Assert – the result must be the value supplied by the strategy's hashCode()
        assertEquals("LRUCache.hashCode() should return the strategy's hashCode()", expectedHash, actualHash);
    }
}
