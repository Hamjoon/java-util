package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a fresh instance – the default constructor is present in the library.
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>();

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", strategy.isEmpty());

        // Use reflection to inject a non‑empty backing map.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> nonEmptyMap = new ConcurrentHashMapNullSafe<>();
        nonEmptyMap.put("testKey", "testValue");

        // Replace the internal map with the one that already contains an entry.
        mapField.set(strategy, nonEmptyMap);

        // Now the cache must report that it is not empty.
        assertFalse("Cache should report non‑empty after a entry is injected", strategy.isEmpty());

        // Clear the injected map and verify that the cache becomes empty again.
        nonEmptyMap.clear();
        assertTrue("Cache should be empty after clearing the internal map", strategy.isEmpty());
    }
}
