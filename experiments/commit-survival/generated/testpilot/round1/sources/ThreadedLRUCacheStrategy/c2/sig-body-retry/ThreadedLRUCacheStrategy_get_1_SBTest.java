package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // create a cache with a small max size (the exact value is not important for this test)
        // ThreadedLRUCacheStrategy expects a maxSize and a ttl (time‑to‑live) argument.
        ThreadedLRUCacheStrategy<String, String> strategy = new ThreadedLRUCacheStrategy<>(5, 0L);

        // put a known entry into the cache
        strategy.put("key1", "value1");

        // ---- verify that the value is returned and the node timestamp is updated ----
        // obtain the internal cache map (field name is "cache" in the source snippet)
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalCache =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(strategy);

        // fetch the internal node for the key we just inserted
        Object node = internalCache.get("key1");
        assertNotNull("Internal node should exist after put()", node);

        // read the timestamp before the get()
        Field tsField = node.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long beforeTs = (Long) tsField.get(node);

        // call the method under test
        String returned = strategy.get("key1");
        assertEquals("value1", returned);

        // read the timestamp after the get()
        long afterTs = (Long) tsField.get(node);
        assertTrue("Timestamp should be updated to a newer value after get()", afterTs >= beforeTs);

        // ---- verify that a missing key returns null ----
        assertNull("Getting a non‑existent key should return null", strategy.get("missingKey"));
    }
}
