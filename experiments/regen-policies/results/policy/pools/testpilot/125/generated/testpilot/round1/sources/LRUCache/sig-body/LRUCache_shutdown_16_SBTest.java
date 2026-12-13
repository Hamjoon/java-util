package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code shutdown()} method of {@link LRUCache}.
 * Verifies that the static {@code ThreadedLRUCacheStrategy.shutdown()} method is invoked
 * only when the cache's strategy is an instance of {@code ThreadedLRUCacheStrategy}.
 */
public class LRUCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Case 1: strategy is a ThreadedLRUCacheStrategy mock
        // -------------------------------------------------
        LRUCache cacheWithThreaded = new LRUCache(5);
        ThreadedLRUCacheStrategy threadedMock = Mockito.mock(ThreadedLRUCacheStrategy.class);
        injectStrategy(cacheWithThreaded, threadedMock);

        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            cacheWithThreaded.shutdown();
            // Verify that the static shutdown() method was called exactly once
            mockedStatic.verify(() -> ThreadedLRUCacheStrategy.shutdown(), Mockito.times(1));
        }

        // -------------------------------------------------
        // Case 2: strategy is a LockingLRUCacheStrategy mock
        // -------------------------------------------------
        LRUCache cacheWithLocking = new LRUCache(5);
        LockingLRUCacheStrategy lockingMock = Mockito.mock(LockingLRUCacheStrategy.class);
        injectStrategy(cacheWithLocking, lockingMock);

        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            cacheWithLocking.shutdown();
            // No interaction with the static shutdown() method should occur
            mockedStatic.verifyNoInteractions();
        }
    }

    /**
     * Uses reflection to replace the private {@code strategy} field inside {@link LRUCache}
     * with the supplied mock or stub.
     *
     * @param cache    the LRUCache instance whose strategy should be replaced
     * @param strategy the mock strategy to inject
     * @throws Exception if reflection fails
     */
    private void injectStrategy(LRUCache cache, Object strategy) throws Exception {
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, strategy);
    }
}
