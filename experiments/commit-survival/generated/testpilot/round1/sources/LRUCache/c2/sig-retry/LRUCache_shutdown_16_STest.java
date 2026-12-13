package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code shutdown()} method of {@link LRUCache}.
 * The test injects a Mockito mock of {@link ThreadedLRUCacheStrategy}
 * into the cache instance and verifies that the cache delegates the
 * shutdown call to the strategy exactly once.
 */
public class LRUCache_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance – the concrete type parameters are irrelevant for this test.
        // Explicitly specify the generic types to avoid diamond‑operator inference issues.
        LRUCache<String, String> cache = new LRUCache<String, String>(5, 1000L);

        // Create a mock of the strategy that the cache will use.
        ThreadedLRUCacheStrategy mockStrategy = Mockito.mock(ThreadedLRUCacheStrategy.class);

        // Locate the private field that holds the strategy (the field name may differ across versions).
        Field strategyField = null;
        for (Field f : LRUCache.class.getDeclaredFields()) {
            if (ThreadedLRUCacheStrategy.class.isAssignableFrom(f.getType())) {
                strategyField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the strategy field inside LRUCache", strategyField);
        strategyField.setAccessible(true);

        // Replace the real strategy with our mock.
        strategyField.set(cache, mockStrategy);

        // Invoke the method under test.
        cache.shutdown();

        // Verify that the cache delegated the shutdown to the strategy exactly once.
        Mockito.verify(mockStrategy, Mockito.times(1)).shutdown();
    }
}
