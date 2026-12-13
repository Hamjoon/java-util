package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SDUTest {

    @Test
    public void testEquals() {
        // The cache requires an initial capacity (int) in its constructor.
        // Use a modest capacity that is sufficient for the test data.
        LockingLRUCacheStrategy<String, Object> cache1 = new LockingLRUCacheStrategy<>(10);
        LockingLRUCacheStrategy<String, Object> cache2 = new LockingLRUCacheStrategy<>(10);

        // -----------------------------------------------------------------
        // 1. Reflexivity, symmetry and empty‑cache equality
        // -----------------------------------------------------------------
        assertTrue("Cache must be equal to itself", cache1.equals(cache1));
        assertTrue("Two empty caches must be equal", cache1.equals(cache2));
        assertTrue("Equality must be symmetric", cache2.equals(cache1));

        // Equality with a plain Map that has the same (empty) content
        assertTrue("Empty cache must equal an empty HashMap", cache1.equals(new HashMap<>()));

        // -----------------------------------------------------------------
        // 2. Equality with identical content
        // -----------------------------------------------------------------
        // Populate both caches with the same key/value pairs
        cache1.put("key1", 42);
        cache1.put("key2", "value");
        cache2.put("key1", 42);
        cache2.put("key2", "value");

        assertTrue("Caches with identical mappings must be equal", cache1.equals(cache2));
        assertTrue("Symmetric equality with identical content", cache2.equals(cache1));

        // Also equal to a plain Map with the same entries
        Map<String, Object> plainMap = new HashMap<>();
        plainMap.put("key1", 42);
        plainMap.put("key2", "value");
        assertTrue("Cache must equal a plain Map with the same entries", cache1.equals(plainMap));

        // -----------------------------------------------------------------
        // 3. Inequality when content differs
        // -----------------------------------------------------------------
        // Change a value in the second cache
        cache2.put("key2", "different");
        assertFalse("Caches with different values must not be equal", cache1.equals(cache2));
        assertFalse("Symmetric inequality when values differ", cache2.equals(cache1));

        // Remove a key from the first cache
        cache1.remove("key1");
        assertFalse("Caches with different key sets must not be equal", cache1.equals(cache2));

        // -----------------------------------------------------------------
        // 4. Non‑Map and null handling
        // -----------------------------------------------------------------
        assertFalse("Cache must not be equal to a non‑Map object", cache1.equals("not a map"));
        assertFalse("Cache must not be equal to null", cache1.equals(null));
    }
}
