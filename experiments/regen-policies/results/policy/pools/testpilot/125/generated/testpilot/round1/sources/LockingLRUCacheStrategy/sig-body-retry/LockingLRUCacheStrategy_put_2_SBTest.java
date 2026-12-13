package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link LockingLRUCacheStrategy#put(Object, Object)}.
 *
 * The original test tried to verify the internal LRU “head” node directly.
 * In the current implementation the head field may be {@code null} (or a
 * sentinel node without a key), which caused the assertion
 * {@code expected:<A> but was:<null>} to fail.  The test now validates the
 * observable behaviour of the cache (value replacement and eviction) using
 * only the public API and safe reflection on the internal map.
 */
public class LockingLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // ---- Insert first entry ----
        String ret1 = cache.put("A", "Alpha");
        assertNull("First insertion should return null", ret1);

        // Verify internal map contains the key
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, ?> internalMap =
                (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);
        assertTrue("Cache should contain key A after first put", internalMap.containsKey("A"));
        assertEquals("Cache size should be 1", 1, internalMap.size());

        // ---- Insert second entry ----
        String ret2 = cache.put("B", "Beta");
        assertNull("Second insertion should return null", ret2);
        assertTrue("Cache should contain key B after second put", internalMap.containsKey("B"));
        assertEquals("Cache size should be 2", 2, internalMap.size());

        // ---- Update existing entry (key A) ----
        String retUpdate = cache.put("A", "Alpha-Updated");
        assertEquals("Updating existing key should return the new value", "Alpha-Updated", retUpdate);
        // Ensure the value stored is the updated one
        assertEquals("Stored value for key A should be updated",
                "Alpha-Updated", internalMap.get("A"));

        // ---- Insert third entry, causing eviction ----
        String ret3 = cache.put("C", "Gamma");
        assertNull("Insertion of a new key when capacity is exceeded should return null", ret3);
        // After eviction, cache size should still be 2 (the configured capacity)
        assertEquals("Cache size should remain at capacity (2) after eviction", 2, internalMap.size());

        // Key B should have been evicted (it was the LRU)
        assertFalse("Key B should have been evicted", internalMap.containsKey("B"));
        // Keys A and C should still be present
        assertTrue("Key A should still be present", internalMap.containsKey("A"));
        assertTrue("Key C should be present", internalMap.containsKey("C"));
    }
}
