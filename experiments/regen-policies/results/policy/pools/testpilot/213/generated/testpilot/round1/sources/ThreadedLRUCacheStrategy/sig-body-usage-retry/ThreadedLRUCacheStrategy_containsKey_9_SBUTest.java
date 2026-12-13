package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_9_SBUTest {

    @Test
    public void testContainsKey() {
        // The ThreadedLRUCacheStrategy constructor expects three arguments:
        //   maxSize – the maximum number of entries the cache may hold
        //   ttl      – time‑to‑live for entries (0 = no expiration)
        //   maxIdle  – maximum idle time for entries (0 = no idle expiration)
        // Supplying 0 for ttl and maxIdle disables expiration, which is suitable for this test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 0L, 0L);

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Verify that the keys we just added are reported as present.
        assertTrue("Cache should contain key 'first'", cache.containsKey("first"));
        assertTrue("Cache should contain key 'second'", cache.containsKey("second"));
        assertTrue("Cache should contain key 'third'", cache.containsKey("third"));
        assertFalse("Cache should not contain unknown key 'fourth'", cache.containsKey("fourth"));

        // Access 'second' to make it most‑recently used.
        cache.get("second");

        // Add two more entries, causing the cache to exceed its max size.
        cache.put("fourth", 4);
        cache.put("fifth", 5);

        // At this point the cache can hold only three entries.
        // The LRU order should now be: second (most recent), fifth, fourth.
        // 'first' and 'third' should have been evicted.
        assertFalse("Key 'first' should have been evicted", cache.containsKey("first"));
        assertFalse("Key 'third' should have been evicted", cache.containsKey("third"));
        assertTrue("Key 'second' should still be present", cache.containsKey("second"));
        assertTrue("Key 'fourth' should still be present", cache.containsKey("fourth"));
        assertTrue("Key 'fifth' should still be present", cache.containsKey("fifth"));
    }
}
