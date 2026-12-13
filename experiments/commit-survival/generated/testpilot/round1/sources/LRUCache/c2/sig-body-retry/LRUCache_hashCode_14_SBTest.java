package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests that {@link LRUCache#hashCode()} delegates to the underlying strategy's {@code hashCode()}
 * implementation.
 */
public class LRUCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a cache instance (any size works) and replace its strategy with a mock.
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Create a mock strategy. We will not stub {@code hashCode()} because it is a final
        // method on {@code java.lang.Object} and cannot be stubbed with standard Mockito.
        LockingLRUCacheStrategy<Integer, String> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);

        // Capture the hash code that the mock strategy naturally returns.
        final int expectedHash = mockStrategy.hashCode();

        // Use reflection to inject the mock strategy into the cache instance.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: invoke hashCode on the cache.
        int actualHash = cache.hashCode();

        // Assert: the cache's hashCode should be exactly the strategy's hashCode.
        assertEquals(
                "LRUCache.hashCode() should delegate to its strategy's hashCode()",
                expectedHash,
                actualHash
        );
    }
}
