package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code containsKey(Object)} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that the method correctly delegates to the underlying cache
 * and returns the expected boolean value for present, absent and {@code null}
 * keys.
 */
public class LockingLRUCacheStrategy_containsKey_9_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a mock cache and program its behaviour
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        Mockito.when(mockCache.containsKey("present")).thenReturn(true);
        Mockito.when(mockCache.containsKey("missing")).thenReturn(false);
        Mockito.when(mockCache.containsKey(null)).thenReturn(false);

        // Create the strategy instance with a dummy capacity and inject the mock
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Object, Object> strategy =
                new LockingLRUCacheStrategy<>(16); // any positive int works

        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Act & Assert – present key
        assertTrue("containsKey should return true for a key that the cache reports as present",
                strategy.containsKey("present"));
        Mockito.verify(mockCache).containsKey("present");

        // Act & Assert – missing key
        assertFalse("containsKey should return false for a key that the cache reports as missing",
                strategy.containsKey("missing"));
        Mockito.verify(mockCache).containsKey("missing");

        // Act & Assert – null key (delegation should still occur)
        assertFalse("containsKey should return false for a null key when the underlying cache does",
                strategy.containsKey(null));
        Mockito.verify(mockCache).containsKey(null);
    }
}
