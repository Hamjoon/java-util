package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Tests the {@code hashCode()} implementation of {@link ThreadedLRUCacheStrategy}.
 * The test populates the cache with a mixture of keys/values (including {@code null}),
 * extracts the internal cache map via reflection, reproduces the hash‑code algorithm
 * using the exact iteration order of the internal collection, and verifies that the
 * public {@code hashCode()} method returns the same result. It also verifies that
 * mutating the cache changes the hash code.
 */
public class ThreadedLRUCacheStrategy_hashCode_15_SBUTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a cache strategy and populate it with diverse entries.
        // ThreadedLRUCacheStrategy is not generic in the current library version,
        // so we use the raw type.
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy();
        strategy.put("alpha", 10);
        strategy.put("beta", 20);
        strategy.put(null, 30);          // null key
        strategy.put("gamma", null);    // null value

        // ---- Compute expected hash code using the same algorithm and iteration order ----
        // Access the private 'cache' field (type ConcurrentHashMapNullSafe) via reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(strategy);

        // Obtain the collection of Node objects stored in the map.
        Method valuesMethod = cacheObj.getClass().getMethod("values");
        @SuppressWarnings("unchecked")
        Collection<Object> nodes = (Collection<Object>) valuesMethod.invoke(cacheObj);

        // Re‑create the hash‑code calculation exactly as in ThreadedLRUCacheStrategy#hashCode().
        int expected = 1;
        for (Object node : nodes) {
            // Each node is an inner class with 'key' and 'value' fields.
            Field keyField = node.getClass().getDeclaredField("key");
            keyField.setAccessible(true);
            Object key = keyField.get(node);

            Field valueField = node.getClass().getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(node);

            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }

        // Verify that the public hashCode() returns the same value.
        assertEquals("hashCode() should match the manually computed value", expected, strategy.hashCode());

        // ---- Mutate the cache and ensure the hash code changes ----
        strategy.remove("beta"); // remove one entry
        int afterRemoval = strategy.hashCode();
        assertNotEquals("hashCode() should change after cache mutation", expected, afterRemoval);
    }
}
