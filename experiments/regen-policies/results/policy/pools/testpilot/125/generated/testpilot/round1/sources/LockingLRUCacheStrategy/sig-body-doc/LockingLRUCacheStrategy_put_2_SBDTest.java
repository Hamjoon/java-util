package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link LockingLRUCacheStrategy#put(Object, Object)} method.
 */
public class LockingLRUCacheStrategy_put_2_SBDTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect null (no previous mapping)
        Integer ret1 = cache.put("a", 1);
        assertNull("First insertion should return null", ret1);

        // 2. Insert second entry – expect null
        Integer ret2 = cache.put("b", 2);
        assertNull("Second insertion should return null", ret2);

        // 3. Replace value for existing key "a"
        //    According to the implementation, the new value is returned.
        Integer ret3 = cache.put("a", 3);
        assertEquals("Replacing an existing key should return the new value", Integer.valueOf(3), ret3);

        // 4. Insert third entry, causing eviction because capacity is 2.
        //    The least‑recently‑used entry should be "b" (since "a" was just accessed).
        Integer ret4 = cache.put("c", 4);
        assertNull("Insertion that triggers eviction should return null", ret4);

        // Use reflection to inspect the internal map (ConcurrentHashMapNullSafe)
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, ?> internalMap = (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);

        // Verify that the cache now contains exactly two entries: "a" and "c"
        assertEquals("Cache should contain exactly 2 entries after eviction", 2, internalMap.size());
        assertTrue("Cache should still contain key 'a'", internalMap.containsKey("a"));
        assertTrue("Cache should contain newly added key 'c'", internalMap.containsKey("c"));
        assertFalse("Least recently used key 'b' should have been evicted", internalMap.containsKey("b"));
    }
}
