package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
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
        int expected = 1;
        // "a" entry
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + Integer.valueOf(1).hashCode();
        // "c" entry
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + Integer.valueOf(3).hashCode();
        // "b" entry (most recent)
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + Integer.valueOf(2).hashCode();

        // Verify that the cache's hashCode matches the manually computed value.
        assertEquals("Hash code should reflect the LRU order of entries", expected, cache.hashCode());
    }
}
