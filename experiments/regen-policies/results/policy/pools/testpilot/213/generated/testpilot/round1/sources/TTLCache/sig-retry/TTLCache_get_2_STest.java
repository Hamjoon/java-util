package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TTLCache#get(Object)}.
 */
public class TTLCache_get_2_STest {

    @Test
    public void testGet() throws InterruptedException {
        // Create a cache with a small TTL (200 ms) and a modest max size.
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 200L);

        // Put a value into the cache.
        cache.put("key1", "value1");

        // 1) The value should be returned immediately.
        assertThat(cache.get("key1"), Matchers.equalTo("value1"));

        // 2) A non‑existent key should return null.
        assertNull(cache.get("missingKey"));

        // Wait longer than the TTL so the entry expires.
        Thread.sleep(250L);

        // 3) After expiration the entry should be gone and get should return null.
        assertNull(cache.get("key1"));
    }
}
