package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class LockingLRUCacheStrategy_keySet_12_SBDTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity of 3 entries
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");

        // Access key 2 to make it the most‑recently used entry
        assertEquals("b", cache.get(2));

        // Retrieve the key set – it should reflect LRU order (most recent first)
        Set<Integer> keySet = cache.keySet();

        // Verify size
        assertEquals(3, keySet.size());

        // Verify ordering: after the get(2) call the order should be 2 (MRU), 3, 1 (LRU)
        assertThat(keySet, contains(2, 3, 1));
    }
}
