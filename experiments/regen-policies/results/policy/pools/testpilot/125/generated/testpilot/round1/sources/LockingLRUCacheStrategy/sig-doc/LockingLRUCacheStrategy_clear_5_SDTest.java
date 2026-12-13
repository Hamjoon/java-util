package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SDTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache with a small capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Populate the cache with a couple of entries
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the entries are present before clearing
        assertEquals(1, cache.get("first"));
        assertEquals(2, cache.get("second"));

        // Perform the clear operation
        cache.clear();

        // After clear, the entries must no longer be retrievable
        assertNull(cache.get("first"));
        assertNull(cache.get("second"));

        // Additionally, verify that the internal map is empty.
        // The internal map field is named either "cache" or "map" in the implementation.
        Field internalMapField;
        try {
            internalMapField = cache.getClass().getDeclaredField("cache");
        } catch (NoSuchFieldException e) {
            internalMapField = cache.getClass().getDeclaredField("map");
        }
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<?, ?> internalMap =
                (ConcurrentHashMapNullSafe<?, ?>) internalMapField.get(cache);

        assertEquals("Internal map should be empty after clear()", 0, internalMap.size());
    }
}
