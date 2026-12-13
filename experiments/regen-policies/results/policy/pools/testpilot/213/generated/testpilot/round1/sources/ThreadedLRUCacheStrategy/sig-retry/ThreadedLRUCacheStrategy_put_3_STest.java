package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_3_STest {

    @Test
    public void testPut() throws Exception {
        // ThreadedLRUCacheStrategy does not have a single‑int constructor.
        // Use the constructor that also specifies the concurrency level (the
        // second argument is not important for the behaviour we are testing).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 16);

        // 1. Adding a new key should return null (no previous value).
        assertNull("First insertion of key 'a' should return null", cache.put("a", 1));
        assertNull("First insertion of key 'b' should return null", cache.put("b", 2));

        // 2. Adding a third key should cause the least‑recently‑used entry ('a') to be evicted.
        assertNull("Insertion of key 'c' (causing eviction) should return null", cache.put("c", 3));

        // Access the internal map via reflection to verify eviction.
        Field mapField = ThreadedLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(cache);

        assertFalse("Key 'a' should have been evicted", internalMap.containsKey("a"));
        assertTrue("Key 'b' should still be present", internalMap.containsKey("b"));
        assertTrue("Key 'c' should be present", internalMap.containsKey("c"));

        // 3. Re‑inserting an existing key should return the previous value and update the entry.
        Integer previous = cache.put("b", 20);
        assertEquals("Replacing value for key 'b' should return the old value",
                     Integer.valueOf(2), previous);
        assertEquals("The new value for key 'b' should be stored",
                     Integer.valueOf(20), internalMap.get("b"));
    }
}
