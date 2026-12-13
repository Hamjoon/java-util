package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests that {@link LRUCache#hashCode()} delegates to the underlying cache strategy.
 */
public class LRUCache_hashCode_15_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange – create a cache instance (raw type is fine for the test)
        LRUCache<?, ?> cache = new LRUCache<>(10);

        // Create a mock strategy and program its hashCode()
        LockingLRUCacheStrategy<?, ?> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        int expectedHash = 0xDEADBEEF;
        Mockito.when(mockStrategy.hashCode()).thenReturn(expectedHash);

        // Inject the mock strategy into the cache via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act – call hashCode on the cache
        int actualHash = cache.hashCode();

        // Assert – the result must be the value supplied by the mock strategy
        assertEquals("LRUCache.hashCode() should return the strategy's hashCode()", expectedHash, actualHash);

        // Verify that the strategy's hashCode() was indeed invoked
        Mockito.verify(mockStrategy).hashCode();
    }
}
