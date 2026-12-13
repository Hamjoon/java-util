package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache strategy with a small capacity.
        // Explicit type arguments are required because the diamond operator cannot infer them here.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<String, Integer>(2);

        // Put a value in the cache.
        strategy.put("one", 1);
        strategy.put("two", 2);

        // Verify that a present key returns the correct value.
        Integer v = strategy.get("one");
        assertEquals(Integer.valueOf(1), v);

        // Verify that a missing key returns null.
        assertNull(strategy.get("missing"));

        // -----------------------------------------------------------------
        // Verify that the timestamp of the node is updated on each successful get.
        // The internal cache map is a private field named "cache" that maps keys to Node objects.
        // -----------------------------------------------------------------
        // Access the private "cache" field.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(strategy);

        // The cache is a ConcurrentHashMapNullSafe<K, Node<K,V>>.
        // Retrieve the Node for key "one" via reflection.
        // The map's get method is public, so we can invoke it directly.
        java.lang.reflect.Method mapGet = cacheObj.getClass().getMethod("get", Object.class);
        Object node = mapGet.invoke(cacheObj, "one");
        assertNotNull("Node should exist after put", node);

        // Access the private "timestamp" field of the Node.
        Field tsField = node.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long tsBefore = (Long) tsField.get(node);

        // Ensure a measurable time difference.
        TimeUnit.MILLISECONDS.sleep(5);

        // Call get again – this should update the timestamp.
        strategy.get("one");

        long tsAfter = (Long) tsField.get(node);
        assertTrue("Timestamp should be updated to a later value after get()", tsAfter > tsBefore);
    }
}
