package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Map;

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

        // Compute the expected hash code using the contract that Map implementations
        // (and therefore this cache) follow: the hash code is the sum of the hash
        // codes of the entries in the map.  Each entry's hash code is defined as
        // (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode()).
        int expected = 0;
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            expected += e.hashCode();
        }

        // Verify that the cache's hashCode matches the expected value.
        assertEquals("LockingLRUCacheStrategy.hashCode() should reflect the Map entry set contract",
                     expected, cache.hashCode());
    }
}
