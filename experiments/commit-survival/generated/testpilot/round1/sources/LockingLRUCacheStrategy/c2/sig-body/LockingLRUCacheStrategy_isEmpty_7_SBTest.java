package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a cache with a small capacity.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // Use reflection to obtain the internal map and insert a dummy entry.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> internalMap =
                (ConcurrentHashMapNullSafe<String, String>) mapField.get(cache);
        internalMap.put("key", "value");

        // After inserting an element the cache must no longer be empty.
        assertFalse("Cache should report non‑empty after a put", cache.isEmpty());
    }
}
