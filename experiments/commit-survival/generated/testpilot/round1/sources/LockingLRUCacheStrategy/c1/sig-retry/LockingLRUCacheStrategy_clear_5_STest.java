package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#clear()}.
 */
public class LockingLRUCacheStrategy_clear_5_STest {

    @Test
    public void testClear() throws Exception {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5);

        // Populate the cache with a couple of entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present.
        assertEquals("Cache size should be 2 after two puts", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke clear().
        cache.clear();

        // After clear the cache should be empty.
        assertEquals("Cache size should be 0 after clear", 0, cache.size());
        assertNull("key1 should no longer be present after clear", cache.get("key1"));
        assertNull("key2 should no longer be present after clear", cache.get("key2"));

        // Verify that the internal map used by the strategy is also empty.
        // The field name may vary across versions, so locate it by type.
        Field mapField = null;
        for (Field f : LockingLRUCacheStrategy.class.getDeclaredFields()) {
            if (ConcurrentHashMapNullSafe.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Internal map field of type ConcurrentHashMapNullSafe not found", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(cache);
        assertTrue("Internal map should be empty after clear", internalMap.isEmpty());

        // Ensure the cache can be reused after a clear.
        cache.put("key3", "value3");
        assertEquals("Cache size should be 1 after adding a new entry post‑clear", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
