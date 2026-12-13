package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link LRUCache#hashCode()}.
 */
public class LRUCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a cache instance and replace its internal strategy with a mock.
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Create a mock strategy. LockingLRUCacheStrategy is a concrete class used by LRUCache.
        LockingLRUCacheStrategy<Integer, String> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);

        // Define the hash code we expect the cache to return.
        final int expectedHash = 0xDEADBEEF;
        Mockito.when(mockStrategy.hashCode()).thenReturn(expectedHash);

        // Use reflection to inject the mock strategy into the cache instance.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: call hashCode on the cache.
        int actualHash = cache.hashCode();

        // Assert: the cache's hashCode should delegate to the strategy's hashCode.
        assertEquals("LRUCache.hashCode() should return the strategy's hashCode", expectedHash, actualHash);
    }
}
