package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_2_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache strategy with a small capacity.
        // The ThreadedLRUCacheStrategy constructor requires a capacity, a TTL and a TimeUnit.
        // For this test we use a TTL of 0 (no expiration) so the cache behaves like a plain LRU.
        ThreadedLRUCacheStrategy<String, String> strategy =
                new ThreadedLRUCacheStrategy<>(10, 0L, TimeUnit.MILLISECONDS);

        // -----------------------------------------------------------------
        // 1) Verify that a present key returns the correct value and updates
        //    the node's timestamp.
        // -----------------------------------------------------------------
        String key = "presentKey";
        String value = "presentValue";

        // put the entry – the concrete class provides a put method that creates a Node internally
        strategy.put(key, value);

        // Obtain the internal map that stores the Node objects
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(strategy);

        // Retrieve the Node instance for the key we just inserted
        Object node = internalMap.get(key);
        assertNotNull("Node should have been created by put()", node);

        // Access the timestamp field of the Node (named "timestamp" in the source)
        Field tsField = node.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long tsBefore = (Long) tsField.get(node);

        // Ensure a measurable time gap
        TimeUnit.MILLISECONDS.sleep(10);

        // Call get – this should return the stored value and update the timestamp
        String returned = strategy.get(key);
        assertEquals("Returned value must match the stored value", value, returned);

        // Verify that the timestamp has been updated (i.e., is later than before)
        long tsAfter = (Long) tsField.get(node);
        assertTrue("Timestamp should be updated after get()", tsAfter > tsBefore);

        // -----------------------------------------------------------------
        // 2) Verify that a missing key returns null and does not throw.
        // -----------------------------------------------------------------
        assertNull("Getting a non‑existent key must return null", strategy.get("missingKey"));
    }
}
