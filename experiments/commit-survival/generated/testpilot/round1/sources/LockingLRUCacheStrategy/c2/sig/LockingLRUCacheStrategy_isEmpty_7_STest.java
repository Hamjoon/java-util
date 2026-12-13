package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a cache with a small max‑size (the exact value is not important for this test)
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(2);

        // Initially the cache must be empty
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // Use reflection to obtain the internal map that actually stores the entries.
        // The field name is "map" in the current implementation of LockingLRUCacheStrategy.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(cache);

        // Add a single entry directly into the internal map.
        internalMap.put("key", "value");

        // Now the cache must report that it is not empty.
        assertFalse("Cache should report non‑empty after an entry is added", cache.isEmpty());

        // Remove the entry.
        internalMap.remove("key");

        // After removal the cache should be empty again.
        assertTrue("Cache should be empty after the last entry is removed", cache.isEmpty());
    }
}
