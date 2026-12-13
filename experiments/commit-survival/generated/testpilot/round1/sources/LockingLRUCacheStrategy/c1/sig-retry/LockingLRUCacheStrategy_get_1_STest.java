package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#get(Object)}.
 */
public class LockingLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() throws Exception {
        // Create a mock backing map
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> mockMap =
                (ConcurrentHashMapNullSafe<String, String>) Mockito.mock(ConcurrentHashMapNullSafe.class);

        // Define behavior for the mock map
        Mockito.when(mockMap.get("present")).thenReturn("value");
        Mockito.when(mockMap.get("absent")).thenReturn(null);

        // Instantiate the strategy.
        // The concrete constructor of LockingLRUCacheStrategy requires a capacity argument.
        // The exact value is irrelevant for this test because we replace the internal map with a mock.
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(16);

        // Inject the mock map into the private field named "map"
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(strategy, mockMap);

        // 1. Key is present – should return the associated value
        String resultPresent = strategy.get("present");
        assertEquals("value", resultPresent);
        Mockito.verify(mockMap).get("present");

        // 2. Key is absent – should return null
        String resultAbsent = strategy.get("absent");
        assertNull(resultAbsent);
        Mockito.verify(mockMap).get("absent");
    }
}
