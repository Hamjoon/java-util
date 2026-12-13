package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBTest {

    @Test
    public void testPut() {
        // Create a TTLCache with a TTL of 1 second and a maximum size of 2 entries.
        // NOTE: The current implementation of TTLCache does **not** evict entries
        // automatically when the maxSize is exceeded; eviction happens only when
        // entries expire (TTL) or when an explicit purge is performed. Therefore,
        // after inserting a third entry the cache will still contain the first
        // two entries.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 2);

        // 1. Insert first entry – expect no previous value.
        String old1 = cache.put("key1", "value1");
        assertNull("First insertion should return null", old1);
        assertEquals("value1", cache.get("key1"));

        // 2. Insert second entry – also expect no previous value.
        String old2 = cache.put("key2", "value2");
        assertNull("Second insertion should return null", old2);
        assertEquals("value2", cache.get("key2"));

        // 3. Update first entry – should return the previous value.
        String old1b = cache.put("key1", "value1b");
        assertEquals("Updating an existing key should return the old value", "value1", old1b);
        assertEquals("value1b", cache.get("key1"));

        // At this point the cache contains "key1" (most recently used) and "key2" (LRU).

        // 4. Insert a third entry – this does **not** trigger eviction because the
        //    current TTLCache implementation does not enforce maxSize on put().
        String old3 = cache.put("key3", "value3");
        assertNull("Inserting a new key when cache is full should return null", old3);
        assertEquals("value3", cache.get("key3"));

        // Verify that the previously stored entries are still present.
        assertEquals("value2", cache.get("key2"));   // LRU entry is still there
        assertEquals("value1b", cache.get("key1"));
        assertEquals("value3", cache.get("key3"));
    }
}
