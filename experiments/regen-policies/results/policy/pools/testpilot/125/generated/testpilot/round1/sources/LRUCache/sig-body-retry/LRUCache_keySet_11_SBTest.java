package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link LRUCache#keySet()}.
 */
public class LRUCache_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity larger than the number of entries we will add.
        // The LockingLRUCacheStrategy also requires the capacity to be supplied.
        LRUCache<Integer, String> cache = new LRUCache<>(10,
                new LockingLRUCacheStrategy<>(10));

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Retrieve the key set.
        Set<Integer> keys = cache.keySet();

        // The key set should contain exactly the keys we inserted, order is not guaranteed.
        assertThat(keys, Matchers.containsInAnyOrder(1, 2, 3));

        // Verify that the key set is a live view: removing a key from the set removes it from the cache.
        assertTrue(keys.remove(2));
        assertFalse(cache.containsKey(2));
        assertEquals(2, keys.size());
        assertThat(keys, Matchers.containsInAnyOrder(1, 3));

        // Adding a new entry should be reflected in the key set.
        cache.put(4, "four");
        assertThat(keys, Matchers.containsInAnyOrder(1, 3, 4));
    }
}
