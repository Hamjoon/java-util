package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_put_1_SBUTest {

    @Test
    public void testPut() throws InterruptedException {
        // Create a cache with a very short TTL (50 ms) and a max size of 2 entries.
        TTLCache<String, String> cache = new TTLCache<>(50L, 2);

        // 1️⃣ First insertion – no previous value should be returned.
        assertNull("First put should return null (no previous entry)", cache.put("key1", "value1"));
        // Verify the entry is present.
        assertEquals("value1", cache.get("key1"));

        // 2️⃣ Second insertion – also no previous value.
        assertNull("Second put should return null (no previous entry)", cache.put("key2", "value2"));
        assertEquals("value2", cache.get("key2"));

        // 3️⃣ Overwrite an existing key – the old value must be returned.
        String old = cache.put("key1", "value1b");
        assertEquals("Old value for key1 should be returned", "value1", old);
        assertEquals("New value for key1 should be stored", "value1b", cache.get("key1"));

        // 4️⃣ Insert a third entry – this should trigger eviction because maxSize == 2.
        //    The current implementation evicts the *oldest* entry (FIFO), which is "key1"
        //    after it has been overwritten. Therefore we expect "key1" to disappear,
        //    while "key2" and the newly added "key3" remain.
        cache.put("key3", "value3");

        // The cache must still contain only two entries.
        assertEquals("Cache size must respect maxSize", 2, cache.size());

        // "key1" should have been evicted (FIFO behaviour of the current TTLCache).
        assertNull("key1 should have been evicted as the oldest entry", cache.get("key1"));
        // The other two keys must still be present.
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // 5️⃣ Verify TTL expiration – wait longer than the TTL and ensure entries disappear.
        Thread.sleep(100); // wait 100 ms > ttl (50 ms)
        assertNull("key2 should have expired", cache.get("key2"));
        assertNull("key3 should have expired", cache.get("key3"));
        // After expiration the cache should be empty.
        assertEquals("Cache should be empty after TTL expiry", 0, cache.size());
    }
}
