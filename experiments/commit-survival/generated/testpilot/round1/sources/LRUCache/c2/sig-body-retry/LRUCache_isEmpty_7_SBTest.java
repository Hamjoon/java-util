package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LRUCache#isEmpty()}.
 */
public class LRUCache_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // ----- 1. Verify a freshly created cache reports empty -----
        LRUCache<Integer, String> freshCache = new LRUCache<>(2);
        assertTrue("A newly created cache should be empty", freshCache.isEmpty());

        // ----- 2. Verify that adding an entry makes it non‑empty -----
        freshCache.put(1, "one");
        assertFalse("Cache should not be empty after a put()", freshCache.isEmpty());

        // ----- 3. Verify that clearing the cache returns it to empty -----
        freshCache.clear();
        assertTrue("Cache should be empty after clear()", freshCache.isEmpty());

        // ----- 4. Verify delegation to the underlying strategy using a mock -----
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        // Simulate the strategy reporting non‑empty
        Mockito.when(mockStrategy.isEmpty()).thenReturn(false);

        // Explicitly specify generic types to avoid diamond inference issues
        LRUCache<Integer, String> cacheWithMock = new LRUCache<Integer, String>(2, mockStrategy);
        // The LRUCache should forward the call to the mock strategy
        assertFalse("Cache should reflect the mock strategy's isEmpty() result", cacheWithMock.isEmpty());
        // Verify that the strategy's isEmpty() method was indeed invoked
        Mockito.verify(mockStrategy).isEmpty();
    }
}
