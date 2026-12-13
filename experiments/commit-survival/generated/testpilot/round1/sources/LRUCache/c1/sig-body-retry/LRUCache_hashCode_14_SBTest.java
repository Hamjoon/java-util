package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LRUCache#hashCode()}.
 */
public class LRUCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a cache instance and replace its internal strategy with a custom implementation.
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Define the hash code we expect the cache to return.
        final int expectedHash = 0xDEADBEEF;

        // Create a concrete strategy that overrides hashCode to return the expected value.
        LockingLRUCacheStrategy<Integer, String> customStrategy = new LockingLRUCacheStrategy<Integer, String>() {
            @Override
            public int hashCode() {
                return expectedHash;
            }
        };

        // Use reflection to inject the custom strategy into the cache instance.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, customStrategy);

        // Act: call hashCode on the cache.
        int actualHash = cache.hashCode();

        // Assert: the cache's hashCode should delegate to the strategy's hashCode.
        assertEquals("LRUCache.hashCode() should return the strategy's hashCode",
                     expectedHash, actualHash);
    }
}
