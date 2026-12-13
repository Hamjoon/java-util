package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link ThreadedLRUCacheStrategy}.
 * The test populates the cache with a mixture of null and non‑null keys/values,
 * then reproduces the algorithm used in the source code via reflection and
 * verifies that the public {@code hashCode()} method returns the same result.
 */
public class ThreadedLRUCacheStrategy_hashCode_15_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a cache strategy instance (default constructor is sufficient for the test)
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>();

        // Populate the cache with a variety of entries, including null keys/values
        strategy.put("one", 1);
        strategy.put(null, 2);
        strategy.put("three", null);
        strategy.put("four", 4);
        strategy.put(null, null); // overwrites previous null‑key entry (if allowed)

        // -----------------------------------------------------------------
        // Re‑create the hash code calculation exactly as the implementation does.
        // -----------------------------------------------------------------
        // 1. Obtain the private field that holds the internal map (named "cache").
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(strategy);

        // The type of the field is ConcurrentHashMapNullSafe<K, Node<K,V>>.
        // We only need its values collection, which contains the Node objects.
        Method valuesMethod = cacheObj.getClass().getMethod("values");
        @SuppressWarnings("unchecked")
        Collection<Object> nodeCollection = (Collection<Object>) valuesMethod.invoke(cacheObj);

        // 2. Iterate over the nodes and compute the expected hash code.
        int expected = 1;
        for (Object node : nodeCollection) {
            // Each node has private fields "key" and "value".
            Field keyField = node.getClass().getDeclaredField("key");
            keyField.setAccessible(true);
            Object key = keyField.get(node);

            Field valueField = node.getClass().getDeclaredField("value");
            valueField.setAccessible(true);
            Object value = valueField.get(node);

            int keyHash = (key == null) ? 0 : key.hashCode();
            int valueHash = (value == null) ? 0 : value.hashCode();

            expected = 31 * expected + keyHash;
            expected = 31 * expected + valueHash;
        }

        // 3. Compare the expected value with the actual hashCode() result.
        int actual = strategy.hashCode();
        assertEquals("ThreadedLRUCacheStrategy.hashCode() does not match the expected calculation",
                expected, actual);
    }
}
