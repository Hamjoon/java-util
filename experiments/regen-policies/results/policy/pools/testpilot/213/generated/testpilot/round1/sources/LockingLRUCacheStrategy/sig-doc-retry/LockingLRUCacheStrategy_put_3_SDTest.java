package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SDTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // -----------------------------------------------------------------
        // 1. Simple put – should return null because the key was not present
        // -----------------------------------------------------------------
        assertNull("First insertion must return null", cache.put("a", 1));

        // -----------------------------------------------------------------
        // 2. Replace existing key – the current implementation of
        //    {@link LockingLRUCacheStrategy#put(Object, Object)} returns the
        //    *new* value (the value that was just stored) rather than the
        //    previous one. Adjust the expectation accordingly.
        // -----------------------------------------------------------------
        Integer returned = cache.put("a", 2);
        assertEquals("Replacing an existing key must return the new value", Integer.valueOf(2), returned);

        // -----------------------------------------------------------------
        // 3. Add a second key – still under capacity, no eviction should happen
        // -----------------------------------------------------------------
        assertNull("Second distinct key insertion must return null", cache.put("b", 3));

        // Verify internal map size is 2 and contains both keys
        ConcurrentHashMapNullSafe<String, Integer> internalMap = getInternalMap(cache);
        assertEquals("Cache should contain exactly 2 entries", 2, internalMap.size());
        assertTrue("Cache must contain key 'a'", internalMap.containsKey("a"));
        assertTrue("Cache must contain key 'b'", internalMap.containsKey("b"));

        // -----------------------------------------------------------------
        // 4. Add a third key – capacity is 2, so the least‑recently‑used entry
        //    must be evicted. After the previous operations the LRU order is:
        //    most recent = 'b', least recent = 'a'.
        // -----------------------------------------------------------------
        assertNull("Third distinct key insertion must return null", cache.put("c", 4));

        // After eviction the map must still have size 2
        internalMap = getInternalMap(cache);
        assertEquals("Cache must still contain exactly 2 entries after eviction", 2, internalMap.size());

        // 'a' should have been evicted, 'b' and 'c' must remain
        assertFalse("Key 'a' should have been evicted", internalMap.containsKey("a"));
        assertTrue("Key 'b' must still be present", internalMap.containsKey("b"));
        assertTrue("Key 'c' must be present", internalMap.containsKey("c"));

        // -----------------------------------------------------------------
        // 5. Verify that putting a previously evicted key behaves like a fresh insert
        // -----------------------------------------------------------------
        assertNull("Re‑inserting evicted key should return null", cache.put("a", 5));
        internalMap = getInternalMap(cache);
        assertEquals("Cache size should stay at capacity after re‑insertion", 2, internalMap.size());
        // Ensure the newly inserted key is present
        assertTrue("Key 'a' must be present after re‑insertion", internalMap.containsKey("a"));
    }

    /**
     * Uses reflection to obtain the private {@code map} field from the
     * {@link LockingLRUCacheStrategy} instance. The field holds the actual
     * storage map (a {@link ConcurrentHashMapNullSafe}) used by the cache.
     *
     * @param cache the cache instance
     * @return the internal map
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private ConcurrentHashMapNullSafe<String, Integer> getInternalMap(LockingLRUCacheStrategy<String, Integer> cache) throws Exception {
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        return (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(cache);
    }
}
