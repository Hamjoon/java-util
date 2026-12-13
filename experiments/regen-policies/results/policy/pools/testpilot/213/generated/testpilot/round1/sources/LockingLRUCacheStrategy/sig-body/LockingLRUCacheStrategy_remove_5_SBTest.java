package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SBTest {

    @Test
    public void testRemove() {
        // create a cache with a modest capacity
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // sanity‑check that the values are present
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // remove an existing entry and verify the returned value
        Integer removed = cache.remove("one");
        assertEquals(Integer.valueOf(1), removed);

        // the entry must no longer be reachable via get()
        assertNull(cache.get("one"));

        // verify that the internal map no longer contains the removed key
        try {
            java.lang.reflect.Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentHashMapNullSafe<String, ?> internalMap =
                    (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);

            assertFalse("Internal map should not contain the removed key", internalMap.containsKey("one"));
            assertTrue("Internal map should still contain the other key", internalMap.containsKey("two"));
        } catch (Exception e) {
            fail("Reflection on internal cache map failed: " + e);
        }

        // removing a non‑existent key must return null and leave the cache unchanged
        assertNull(cache.remove("missing"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
    }
}
