package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SDUTest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a cache whose entries live for 50 ms
        TTLCache<String, String> cache = new TTLCache<>(50);

        // Put two entries into the cache
        cache.put("alive", "value1");
        cache.put("expireSoon", "value2");

        // Both keys must be reported as present immediately
        assertTrue("Key that was put should be present", cache.containsKey("alive"));
        assertTrue("Key that was put should be present", cache.containsKey("expireSoon"));

        // A key that was never added must not be present
        assertFalse("Never‑added key must not be present", cache.containsKey("missing"));

        // Wait longer than the TTL so the earlier entries become expired
        Thread.sleep(70);

        // The entry inserted before the sleep is now expired
        assertFalse("Key whose entry has expired must not be present", cache.containsKey("expireSoon"));

        // Re‑insert a fresh entry and verify that it is reported as present
        cache.put("alive", "value1");
        assertTrue("Re‑inserted key must be present", cache.containsKey("alive"));
    }
}
