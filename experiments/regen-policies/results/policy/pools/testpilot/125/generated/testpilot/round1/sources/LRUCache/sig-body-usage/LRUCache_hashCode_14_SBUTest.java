package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.CacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link LRUCache#hashCode()} implementation.
 * The method simply delegates to the underlying {@link CacheStrategy#hashCode()},
 * so we verify that delegation works correctly by using a Mockito mock.
 */
public class LRUCache_hashCode_14_SBUTest {

    @Test
    public void testHashCode() {
        // Arrange: create a mock CacheStrategy that returns a known hash code.
        CacheStrategy mockStrategy = Mockito.mock(CacheStrategy.class);
        int expectedHash = 0xDEADBEEF;
        Mockito.when(mockStrategy.hashCode()).thenReturn(expectedHash);

        // LRUCache constructor that accepts a max size and a strategy.
        // The generic types are irrelevant for this test, so we use raw types.
        LRUCache cache = new LRUCache(42, mockStrategy);

        // Act: obtain the hash code from the cache.
        int actualHash = cache.hashCode();

        // Assert: the cache's hash code must be exactly the one supplied by the strategy.
        assertEquals("LRUCache.hashCode() should delegate to its strategy's hashCode()", expectedHash, actualHash);
    }
}
