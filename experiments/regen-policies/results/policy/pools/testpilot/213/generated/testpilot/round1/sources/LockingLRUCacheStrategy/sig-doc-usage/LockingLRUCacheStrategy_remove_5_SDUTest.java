package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SDUTest {

    @Test
    public void testRemove() throws Exception {
        // Create an instance of the cache strategy via reflection.
        // The concrete class may have a constructor that takes a max size or a no‑arg constructor.
        Class<?> clazz = LockingLRUCacheStrategy.class;
        Object cacheInstance;
        try {
            // Try the constructor that accepts an int (capacity) first.
            cacheInstance = clazz.getDeclaredConstructor(int.class).newInstance(10);
        } catch (NoSuchMethodException e) {
            // Fallback to a no‑arg constructor if the above does not exist.
            cacheInstance = clazz.getDeclaredConstructor().newInstance();
        }

        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<String, Integer> cache =
                (LockingLRUCacheStrategy<String, Integer>) cacheInstance;

        // Populate the cache with a couple of entries.
        cache.put("one", 1);
        cache.put("two", 2);

        // Remove an existing key and verify the returned value and that the key is gone.
        Integer removed = cache.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertNull("Key should have been removed from the cache", cache.get("one"));

        // Removing a non‑existent key should return null and leave the cache unchanged.
        assertNull("Removing a missing key must return null", cache.remove("missing"));
        // Ensure the other entry is still present.
        assertEquals(Integer.valueOf(2), cache.get("two"));
    }
}
