package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBUTest {

    @Test
    public void testHashCode() {
        // Create a TTLCache with a modest size and TTL (time‑to‑live) – the TTL is irrelevant for this test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 1_000L);

        // Populate the cache with two entries.
        cache.put("key1", 10);
        cache.put("key2", 20);

        // Manually compute the expected hash code using the algorithm from TTLCache#hashCode().
        int expected = 1;
        expected = 31 * expected + "key1".hashCode();
        expected = 31 * expected + Integer.valueOf(10).hashCode();
        expected = 31 * expected + "key2".hashCode();
        expected = 31 * expected + Integer.valueOf(20).hashCode();

        // Verify that the cache's hashCode matches the expected value.
        assertEquals("Hash code should match the manual calculation after inserts", expected, cache.hashCode());

        // Capture the hash code, modify the cache, and ensure the hash code changes.
        int hashBefore = cache.hashCode();
        cache.put("key3", 30);
        int hashAfter = cache.hashCode();
        assertNotEquals("Hash code should change after adding a new entry", hashBefore, hashAfter);
    }
}
