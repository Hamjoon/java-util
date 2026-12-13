package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LRUCache_shutdown_16_SBUTest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance (capacity 10 – the exact value is not important for this test)
        LRUCache<String, String> cache = new LRUCache<>(10);

        // Replace the private 'strategy' field with a mock ThreadedLRUCacheStrategy
        ThreadedLRUCacheStrategy mockedStrategy = Mockito.mock(ThreadedLRUCacheStrategy.class);
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockedStrategy);

        // Mock the static shutdown method of ThreadedLRUCacheStrategy and verify it is invoked
        try (MockedStatic<ThreadedLRUCacheStrategy> staticMock = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            cache.shutdown();                     // should trigger ThreadedLRUCacheStrategy.shutdown()
            staticMock.verify(() -> ThreadedLRUCacheStrategy.shutdown());
        }

        // Also verify that calling shutdown again does not throw an exception
        // (e.g., when the strategy has already been cleared or is non‑threaded)
        try (MockedStatic<ThreadedLRUCacheStrategy> staticMock = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            cache.shutdown();                     // second call – still should be safe
            staticMock.verify(() -> ThreadedLRUCacheStrategy.shutdown());
        }
    }
}
