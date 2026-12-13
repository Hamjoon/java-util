package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link LRUCache#hashCode()} correctly delegates to the underlying strategy's
 * {@code hashCode()} implementation.
 */
public class LRUCache_hashCode_14_SBTest {

    /**
     * A minimal {@link LockingLRUCacheStrategy} implementation that only overrides {@code hashCode()}
     * so we can control the value returned by the strategy.
     */
    private static class TestStrategy extends LockingLRUCacheStrategy {
        private final int hash;

        TestStrategy(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a strategy that returns a known hash code
        final int expectedHash = 0xDEADBEEF;
        LockingLRUCacheStrategy testStrategy = new TestStrategy(expectedHash);

        // Create an LRUCache instance (size 10 is arbitrary)
        LRUCache<Object, Object> cache = new LRUCache<>(10);

        // Inject the test strategy via reflection (the field is private)
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, testStrategy);

        // Act: call hashCode on the cache
        int actualHash = cache.hashCode();

        // Assert: the returned value matches the strategy's hash code
        assertEquals("LRUCache.hashCode() should delegate to strategy.hashCode()", expectedHash, actualHash);
    }
}
