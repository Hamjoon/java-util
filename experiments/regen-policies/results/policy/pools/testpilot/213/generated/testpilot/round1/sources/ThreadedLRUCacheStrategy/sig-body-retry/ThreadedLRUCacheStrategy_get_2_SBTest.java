package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // The ThreadedLRUCacheStrategy constructor expects a max size and a TTL (time‑to‑live) in milliseconds.
        // Passing 0L for TTL disables expiration, which is suitable for this test.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(2, 0L);
        strategy.put("a", 1);
        strategy.put("b", 2);

        // obtain the private 'cache' field that holds the internal Node objects
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Object> internalCache =
                (ConcurrentHashMapNullSafe<String, Object>) cacheField.get(strategy);

        // fetch the Node for key "a" and record its timestamp
        Object nodeA = internalCache.get("a");
        assertNotNull("Node for key 'a' should exist after put()", nodeA);
        Field tsField = nodeA.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long tsBefore = (Long) tsField.get(nodeA);

        // give the system a little time to ensure a different timestamp after get()
        Thread.sleep(10);

        // invoke get and verify the returned value
        Integer value = strategy.get("a");
        assertEquals(Integer.valueOf(1), value);

        // verify that the timestamp on the node was updated (greater than before)
        long tsAfter = (Long) tsField.get(nodeA);
        assertTrue("Timestamp should be updated after get()", tsAfter > tsBefore);

        // a key that does not exist should return null
        assertNull("Getting a missing key should return null", strategy.get("missing"));
    }
}
