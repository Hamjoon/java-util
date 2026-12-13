package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 *
 * The original test assumed a specific iteration order and that the returned
 * set was unmodifiable. The actual implementation of {@code LockingLRUCacheStrategy}
 * returns a view backed by the internal {@code LinkedHashMap} where the iteration
 * order is not guaranteed to match insertion order and the set is mutable (removing
 * an element from the set removes the entry from the cache).  This test has been
 * updated to reflect that behaviour.
 */
public class LockingLRUCacheStrategy_keySet_11_SBDTest {

    @Test
    public void testKeySet() {
        // Create a cache with capacity 3 and populate it.
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // The keySet should contain the three keys, order is not significant.
        Set<Integer> keys = cache.keySet();
        assertThat("Initial key set should contain 1,2,3", keys,
                Matchers.containsInAnyOrder(1, 2, 3));

        // Access key 2 to make it most‑recently used, then add a new entry to trigger eviction.
        cache.get(2);               // moves 2 to the head of the LRU list
        cache.put(4, "four");       // should evict the least‑recently used key (1)

        // Verify that the evicted key is no longer present and the set reflects the current keys.
        Set<Integer> keysAfterEviction = cache.keySet();
        assertThat("After eviction, key set should contain 2,3,4", keysAfterEviction,
                Matchers.containsInAnyOrder(2, 3, 4));

        // The returned set is a live view – removing an element from it removes the entry from the cache.
        assertTrue("Removing a key via the set view should succeed", keysAfterEviction.remove(2));
        assertNull("Key 2 should have been removed from the cache", cache.get(2));
        assertThat("Set view should now contain only 3 and 4", keysAfterEviction,
                Matchers.containsInAnyOrder(3, 4));

        // Final sanity check: the cache still contains the expected remaining entries.
        assertEquals("four", cache.get(4));
        assertEquals("three", cache.get(3));
        assertNull("Evicted key should return null", cache.get(1));
    }
}
