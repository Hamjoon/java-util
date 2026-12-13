package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_16_SBDTest {

    @Test
    public void testHashCode() {
        // Create a small LRU cache with capacity larger than the number of entries we will add.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache. Insertion order is the initial LRU order (oldest -> newest).
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "b" to move it to the most‑recent position.
        // After this access the LRU order should be: "a", "c", "b".
        cache.get("b");

        // Compute the expected hash code using the same algorithm that the
        // LockingLRUCacheStrategy.hashCode() method uses.
        // The algorithm iterates over the entries in the cache in LRU order,
        // multiplying the running total by 31 and adding the hash codes of the
        // key and value for each entry.
        int expected = 1;
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            expected = 31 * expected + (e.getKey() == null ? 0 : e.getKey().hashCode());
            expected = 31 * expected + (e.getValue() == null ? 0 : e.getValue().hashCode());
        }

        // Verify that the cache's hashCode matches the manually computed value.
        assertEquals("Hash code should reflect the LRU order of entries", expected, cache.hashCode());
    }
}
