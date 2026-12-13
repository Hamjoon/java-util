package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link LRUCache#toString()} implementation.
 * The method simply delegates to the underlying cache strategy's {@code toString()}.
 */
public class LRUCache_toString_14_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a cache instance – the concrete type arguments are irrelevant for this test.
        LRUCache<Object, Object> cache = new LRUCache<>(5);

        // Mock the strategy that the cache will delegate to.
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Object, Object> mockStrategy =
                (LockingLRUCacheStrategy<Object, Object>) Mockito.mock(LockingLRUCacheStrategy.class);

        // Define the string that the mock should return.
        final String expected = "mockedStrategyString";
        Mockito.when(mockStrategy.toString()).thenReturn(expected);

        // Inject the mock strategy into the cache via reflection.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Exercise the method under test.
        String actual = cache.toString();

        // Verify that the cache delegated to the strategy and returned the expected value.
        assertEquals("LRUCache.toString() should return the strategy's toString()", expected, actual);
        // NOTE: We deliberately do NOT verify mockStrategy.toString() because Mockito
        // cannot reliably verify calls to toString() (it may be invoked implicitly by
        // debugging tools, logging, etc.). Stubbing is sufficient for this test.
    }
}
