package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // The ThreadedLRUCacheStrategy does not have a zero‑argument constructor.
        // Use the constructor that accepts an initial capacity (the exact signature
        // may vary between library versions – 10 is a safe, small size for the test).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache with a variety of keys/values, including nulls
        cache.put("one", 1);
        cache.put("two", null);
        cache.put(null, 2);
        cache.put("three", 3);

        // ---- Compute expected hashCode by mimicking the implementation via reflection ----
        // Access the private 'cache' field inside ThreadedLRUCacheStrategy
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object internalMap = cacheField.get(cache); // should be a ConcurrentHashMapNullSafe

        // Obtain the collection of Node objects stored in the map
        Method valuesMethod = internalMap.getClass().getMethod("values");
        @SuppressWarnings("unchecked")
        Collection<Object> nodes = (Collection<Object>) valuesMethod.invoke(internalMap);

        // Compute the hash code exactly as the strategy does
        int expectedHash = 1;
        for (Object node : nodes) {
            // Node has fields 'key' and 'value'
            Field keyField = node.getClass().getDeclaredField("key");
            keyField.setAccessible(true);
            Object key = keyField.get(node);

            Field valueField = node.getClass().getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(node);

            expectedHash = 31 * expectedHash + (key == null ? 0 : key.hashCode());
            expectedHash = 31 * expectedHash + (value == null ? 0 : value.hashCode());
        }

        // Verify that the public hashCode() matches the expected value
        assertEquals("hashCode should match the computed value based on cache contents",
                     expectedHash, cache.hashCode());

        // ---- Modify the cache and ensure hashCode changes accordingly ----
        int previousHash = cache.hashCode();

        // Add a new entry
        cache.put("four", 4);

        // Re‑compute expected hash after mutation
        Method valuesMethod2 = internalMap.getClass().getMethod("values");
        @SuppressWarnings("unchecked")
        Collection<Object> nodesAfter = (Collection<Object>) valuesMethod2.invoke(internalMap);

        int expectedHashAfter = 1;
        for (Object node : nodesAfter) {
            Field keyField = node.getClass().getDeclaredField("key");
            keyField.setAccessible(true);
            Object key = keyField.get(node);

            Field valueField = node.getClass().getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(node);

            expectedHashAfter = 31 * expectedHashAfter + (key == null ? 0 : key.hashCode());
            expectedHashAfter = 31 * expectedHashAfter + (value == null ? 0 : value.hashCode());
        }

        int newHash = cache.hashCode();

        // The new hash should match the freshly computed one
        assertEquals("hashCode after mutation should match recomputed value",
                     expectedHashAfter, newHash);
        // And it must be different from the previous hash (since we added a distinct entry)
        assertNotEquals("hashCode should change after adding a new entry",
                        previousHash, newHash);
    }
}
