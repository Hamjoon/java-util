package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#isEmpty()} method.
 */
public class ThreadedLRUCacheStrategy_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a real instance (any constructor will do – we will replace its internal cache)
        ThreadedLRUCacheStrategy<String, String> strategy = new ThreadedLRUCacheStrategy<>();

        // Mock the internal cache that ThreadedLRUCacheStrategy delegates to
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> mockCache = (ConcurrentHashMapNullSafe<String, String>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        // Inject the mock into the private 'cache' field
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // 1️⃣ When the underlying cache reports empty, isEmpty() must return true
        Mockito.when(mockCache.isEmpty()).thenReturn(true);
        assertTrue("Cache should be reported as empty", strategy.isEmpty());

        // 2️⃣ When the underlying cache reports non‑empty, isEmpty() must return false
        Mockito.when(mockCache.isEmpty()).thenReturn(false);
        assertFalse("Cache should be reported as non‑empty", strategy.isEmpty());

        // Verify that the delegate method was actually called
        Mockito.verify(mockCache, Mockito.atLeast(2)).isEmpty();
    }
}
