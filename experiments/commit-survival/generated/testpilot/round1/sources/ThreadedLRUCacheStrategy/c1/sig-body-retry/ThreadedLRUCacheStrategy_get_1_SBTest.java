package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 0) Create a cache‑strategy instance.
        // -----------------------------------------------------------------
        // ThreadedLRUCacheStrategy is a *raw* class (it does not declare its own
        // generic type parameters).  Therefore we must instantiate it without
        // type arguments and work with raw types inside the test.
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy();

        // -----------------------------------------------------------------
        // 1) Verify behaviour when the key is NOT present
        // -----------------------------------------------------------------
        assertNull("Cache should return null for a missing key", strategy.get("missing"));

        // -----------------------------------------------------------------
        // 2) Insert a node manually (using reflection) and verify get()
        // -----------------------------------------------------------------
        // Access the private 'cache' field
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe cache =
                (ConcurrentHashMapNullSafe) cacheField.get(strategy);

        // Load the inner Node class
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy$Node");

        // Find a suitable constructor (most likely Node(K key, V value))
        Constructor<?> ctor = null;
        for (Constructor<?> c : nodeClass.getDeclaredConstructors()) {
            if (c.getParameterCount() == 2) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a 2‑arg constructor for Node", ctor);
        ctor.setAccessible(true);

        // Create a node for key \"present\" with value 42
        Object node = ctor.newInstance("present", 42);

        // Insert the node into the internal cache map
        cache.put("present", node);

        // Capture the timestamp before the get() call
        Field tsField = nodeClass.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long tsBefore = (long) tsField.get(node);

        // Perform the get()
        @SuppressWarnings("unchecked")
        Integer result = (Integer) strategy.get("present");
        assertEquals("Cache should return the stored value", Integer.valueOf(42), result);

        // Verify that the node's timestamp was updated (greater than before)
        long tsAfter = (long) tsField.get(node);
        assertTrue("Timestamp should be updated after a successful get()", tsAfter > tsBefore);
    }
}
