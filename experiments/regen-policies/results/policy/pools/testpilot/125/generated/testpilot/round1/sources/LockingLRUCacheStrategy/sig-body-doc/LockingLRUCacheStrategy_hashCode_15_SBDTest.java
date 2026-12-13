package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBDTest {

    @Test
    public void testHashCode() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache. The order of insertion is the order that the hashCode
        // implementation will iterate over (head.next … tail) because no accesses
        // have been performed that would change the LRU ordering.
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put("gamma", null);   // test handling of a null value
        cache.put("delta", 40);

        // Manually compute the expected hash code using the same algorithm that
        // LockingLRUCacheStrategy.hashCode() uses.
        int expected = 1;
        expected = 31 * expected + "alpha".hashCode();
        expected = 31 * expected + Integer.valueOf(10).hashCode();

        expected = 31 * expected + "beta".hashCode();
        expected = 31 * expected + Integer.valueOf(20).hashCode();

        expected = 31 * expected + "gamma".hashCode();
        expected = 31 * expected + 0;                     // null value contributes 0

        expected = 31 * expected + "delta".hashCode();
        expected = 31 * expected + Integer.valueOf(40).hashCode();

        // Verify that the cache's hashCode matches the manually‑computed value.
        assertEquals("LockingLRUCacheStrategy.hashCode() should reflect LRU order and null handling",
                     expected, cache.hashCode());
    }
}
