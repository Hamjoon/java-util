package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SBDUTest {

    @Test
    public void testContainsKey() throws Exception {
        // The strategy requires an initial capacity (or max size) – use a reasonable default.
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(16);

        // Mock the internal cache that the strategy delegates to.
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        // Inject the mock into the private 'cache' field of the strategy.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Define the behaviour of the mock for two different keys.
        Mockito.when(mockCache.containsKey("present")).thenReturn(true);
        Mockito.when(mockCache.containsKey("absent")).thenReturn(false);

        // Verify that the strategy forwards the call to the underlying cache.
        assertTrue("containsKey should return true for a key present in the cache",
                strategy.containsKey("present"));
        assertFalse("containsKey should return false for a key not present in the cache",
                strategy.containsKey("absent"));

        // Ensure the mock was invoked with the exact arguments.
        Mockito.verify(mockCache).containsKey("present");
        Mockito.verify(mockCache).containsKey("absent");
    }
}
