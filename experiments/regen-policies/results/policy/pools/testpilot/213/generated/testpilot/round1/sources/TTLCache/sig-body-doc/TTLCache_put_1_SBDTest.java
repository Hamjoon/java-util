package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBDTest {

    @Test
    public void testPut() throws Exception {
        // ---------- Test LRU eviction when maxSize is reached ----------
        // ttl large enough to avoid expiration during this part of the test
        TTLCache<String, String> evictionCache = new TTLCache<>(1_000L, 2);

        // first insert, no previous value
        assertNull(evictionCache.put("a", "A"));
        // second insert, still no previous value
        assertNull(evictionCache.put("b", "B"));

        // inserting a third entry should evict the least‑recently‑used entry ("a")
        assertNull(evictionCache.put("c", "C"));

        // verify eviction
        assertNull("Entry 'a' should have been evicted", evictionCache.get("a"));
        assertEquals("Entry 'b' should still be present", "B", evictionCache.get("b"));
        assertEquals("Entry 'c' should be present", "C", evictionCache.get("c"));

        // putting a value for an existing key returns the old value
        assertEquals("B", evictionCache.put("b", "B2"));
        assertEquals("B2", evictionCache.get("b"));

        // ---------- Test TTL expiration ----------
        // ttl short enough to expire quickly; maxSize disabled (-1)
        TTLCache<String, String> ttlCache = new TTLCache<>(50L, -1);

        // first insert, no previous value
        assertNull(ttlCache.put("x", "X"));
        assertEquals("X", ttlCache.get("x"));

        // wait longer than the TTL
        Thread.sleep(80L);

        // entry should have expired
        assertNull("Entry 'x' should have expired", ttlCache.get("x"));
    }
}
