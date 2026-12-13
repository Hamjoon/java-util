package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_STest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy with a reasonable max size (the constructor accepts an int)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present before clearing
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Clear the cache
        cache.clear();

        // After clear, the public API should return null for any previously stored key
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Additionally, verify that the internal map is empty using reflection.
        // LockingLRUCacheStrategy stores its data in a field named "map" of type ConcurrentHashMapNullSafe.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(cache);
        assertTrue("Internal map should be empty after clear()", internalMap.isEmpty());
    }
}
