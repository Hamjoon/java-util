package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_equals_16_SUTest {

    @Test
    public void testEquals() {
        // Create two caches with the same max size and same entries
        LRUCache<String, Integer> cache1 = new LRUCache<>(5);
        LRUCache<String, Integer> cache2 = new LRUCache<>(5);

        cache1.put("one", 1);
        cache1.put("two", 2);
        cache2.put("one", 1);
        cache2.put("two", 2);

        // Reflexive
        assertTrue(cache1.equals(cache1));

        // Symmetric and content equality
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // Equality with a different instance that has the same content but a different max size
        LRUCache<String, Integer> cache3 = new LRUCache<>(10);
        cache3.put("one", 1);
        cache3.put("two", 2);
        // The implementation of equals in LRUCache does NOT consider max size, only entries
        assertTrue(cache1.equals(cache3));

        // Inequality when an extra entry is present
        cache3.put("three", 3);
        assertFalse(cache1.equals(cache3));

        // Inequality when a value differs
        LRUCache<String, Integer> cache4 = new LRUCache<>(5);
        cache4.put("one", 99);
        cache4.put("two", 2);
        assertFalse(cache1.equals(cache4));

        // Inequality with null
        assertFalse(cache1.equals(null));

        // Inequality with an object of a different type
        assertFalse(cache1.equals("not a cache"));
    }
}
