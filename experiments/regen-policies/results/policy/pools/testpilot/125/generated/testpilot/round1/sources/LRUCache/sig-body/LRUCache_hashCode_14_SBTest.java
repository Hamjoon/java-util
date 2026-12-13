package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests that {@link LRUCache#hashCode()} correctly delegates to the underlying strategy's
 * {@code hashCode()} implementation.
 */
public class LRUCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a mock strategy that returns a known hash code
        LockingLRUCacheStrategy mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        final int expectedHash = 0xDEADBEEF;
        Mockito.when(mockStrategy.hashCode()).thenReturn(expectedHash);

        // Create an LRUCache instance (size 10 is arbitrary)
        LRUCache<Object, Object> cache = new LRUCache<>(10);

        // Inject the mock strategy via reflection (the field is private)
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: call hashCode on the cache
        int actualHash = cache.hashCode();

        // Assert: the returned value matches the mock's hash code
        assertEquals("LRUCache.hashCode() should delegate to strategy.hashCode()", expectedHash, actualHash);

        // Verify that the strategy's hashCode() method was indeed invoked
        Mockito.verify(mockStrategy).hashCode();
    }
}
