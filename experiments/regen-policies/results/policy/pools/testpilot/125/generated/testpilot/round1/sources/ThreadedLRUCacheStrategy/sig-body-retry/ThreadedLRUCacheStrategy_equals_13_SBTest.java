package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a ThreadedLRUCacheStrategy with a reasonable capacity (e.g., 100 entries)
        ThreadedLRUCacheStrategy<Object, Object> cache = new ThreadedLRUCacheStrategy<>(100);
        cache.put("key1", "value1");
        cache.put("key2", 42);
        cache.put(null, "nullKey");   // test handling of null key (if allowed)

        // 1. Equality with itself (identity)
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with a regular Map having the same entries
        Map<Object, Object> hashMap = new HashMap<>();
        hashMap.put("key1", "value1");
        hashMap.put("key2", 42);
        hashMap.put(null, "nullKey");
        assertTrue("Cache should be equal to a Map with identical entry set", cache.equals(hashMap));

        // 3. Equality with another Map implementation (ConcurrentHashMapNullSafe) with same entries
        ConcurrentHashMapNullSafe<Object, Object> concurrentMap = new ConcurrentHashMapNullSafe<>();
        concurrentMap.put("key1", "value1");
        concurrentMap.put("key2", 42);
        concurrentMap.put(null, "nullKey");
        assertTrue("Cache should be equal to a ConcurrentHashMapNullSafe with identical entry set",
                cache.equals(concurrentMap));

        // 4. Inequality when the other Map differs in content
        Map<Object, Object> differentMap = new HashMap<>();
        differentMap.put("key1", "value1"); // missing other entries
        assertFalse("Cache should not be equal to a Map with a different entry set", cache.equals(differentMap));

        // 5. Inequality when the other object is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals("I am not a map"));
    }
}
