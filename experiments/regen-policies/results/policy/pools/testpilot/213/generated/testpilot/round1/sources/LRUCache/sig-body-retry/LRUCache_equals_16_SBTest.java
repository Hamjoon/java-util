package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class LRUCache_equals_16_SBTest {

    @Test
    public void testEquals() {
        // Create an LRUCache with a small max size (capacity) and populate it
        LRUCache<String, Integer> cache = new LRUCache<String, Integer>(2);
        cache.put("one", 1);
        cache.put("two", 2);

        // Same instance should be equal
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // Null should not be equal
        assertFalse("Cache should not be equal to null", cache.equals(null));

        // Non‑Map object should not be equal
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals("not a map"));

        // A Map with the same entries should be equal
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("one", 1);
        sameEntries.put("two", 2);
        assertTrue("Cache should be equal to a Map with the same entries", cache.equals(sameEntries));

        // A Map with different entries should not be equal
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("one", 1); // missing "two"
        assertFalse("Cache should not be equal to a Map with different entries", cache.equals(differentEntries));
    }
}
