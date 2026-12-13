package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // 1. A newly created cache must be empty
        TTLCache<String, String> cache = new TTLCache<>(1000); // TTL = 1 second
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After putting an entry the cache is no longer empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // 3. Removing the entry makes the cache empty again
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Entries that expire are not counted as present
        TTLCache<String, String> expiringCache = new TTLCache<>(50); // TTL = 50 ms
        expiringCache.put("key2", "value2");
        assertFalse("Cache should not be empty right after adding an entry", expiringCache.isEmpty());

        // Wait long enough for the entry to expire
        Thread.sleep(120);

        // Access the key (or any key) to force the cache to purge expired entries.
        // The get() call will return null for an expired entry and clean it up internally.
        expiringCache.get("key2");

        // Now the cache should be empty because the only entry has expired.
        assertTrue("Cache should be empty after the entry has expired", expiringCache.isEmpty());
    }
}
