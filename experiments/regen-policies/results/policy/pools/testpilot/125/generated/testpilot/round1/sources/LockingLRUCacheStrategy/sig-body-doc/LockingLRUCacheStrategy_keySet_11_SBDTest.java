package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 */
public class LockingLRUCacheStrategy_keySet_11_SBDTest {

    @Test
    public void testKeySet() {
        // Create a cache with capacity 3 and populate it.
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // The keySet should reflect the insertion order (LRU order at this point).
        Set<Integer> keys = cache.keySet();
        assertThat("Initial key set order should be 1,2,3", keys, Matchers.contains(1, 2, 3));

        // Access key 2 to make it most-recently used, then add a new entry to trigger eviction.
        cache.get(2);               // moves 2 to the head of the LRU list
        cache.put(4, "four");       // should evict the least‑recently used key (1)

        // Verify that the evicted key is no longer present and the order reflects LRU.
        Set<Integer> keysAfterEviction = cache.keySet();
        assertThat("After eviction, key set should contain 2,3,4 in LRU order",
                keysAfterEviction, Matchers.contains(2, 3, 4));

        // Ensure the returned set is a view of the current cache state (modifying it does not affect the cache).
        try {
            keysAfterEviction.clear();
            fail("Returned key set should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected – the set returned by keySet() is backed by a LinkedHashMap and is unmodifiable.
        }

        // Final sanity check: the cache still contains the expected entries.
        assertEquals("four", cache.get(4));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertNull("Evicted key should return null", cache.get(1));
    }
}
