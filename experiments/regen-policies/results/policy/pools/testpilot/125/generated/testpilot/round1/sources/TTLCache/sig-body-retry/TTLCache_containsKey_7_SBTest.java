package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (100 ms) and a modest max size.
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 100L);

        // 1. A key that has never been added must return false.
        assertFalse("Cache should not contain a never‑added key", cache.containsKey("missing"));

        // 2. After putting a key/value pair, containsKey should return true.
        cache.put("alive", "value");
        assertTrue("Cache should contain the freshly added key", cache.containsKey("alive"));

        // 3. Wait until the entry expires, then containsKey must return false.
        Thread.sleep(150L); // longer than the 100 ms TTL
        assertFalse("Cache should not contain the key after its TTL has elapsed", cache.containsKey("alive"));
    }
}
