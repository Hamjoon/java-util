package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.Set;

/**
 * Tests for {@link LRUCache#keySet()}.
 */
public class LRUCache_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a max size of 3 using the locking strategy.
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that keySet reflects the inserted keys.
        Set<Integer> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, keys.size());

        // Remove a key via the iterator of the keySet and verify the cache updates.
        Iterator<Integer> it = keys.iterator();
        assertTrue(it.hasNext());
        Integer removedKey = it.next();
        it.remove(); // should remove the entry from the cache as well
        assertFalse(cache.containsKey(removedKey));
        assertEquals(2, cache.size());
        assertThat(keys, Matchers.not(Matchers.hasItem(removedKey)));

        // Add new entries that exceed the cache capacity to trigger LRU eviction.
        // The cache currently holds two entries; we add two more.
        cache.put(4, "four");
        cache.put(5, "five"); // this should evict the least‑recently‑used entry.

        // Determine which key was evicted (it will be the one that was not accessed after insertion).
        // The remaining keys should be exactly three.
        Set<Integer> expectedKeys = Set.of(3, 4, 5); // key 2 was the LRU after the earlier removal.
        assertThat(cache.keySet(), Matchers.containsInAnyOrder(expectedKeys.toArray()));

        // Verify that the keySet view stays in sync after a direct removal from the cache.
        cache.remove(4);
        assertFalse(cache.keySet().contains(4));
        assertEquals(2, cache.keySet().size());
    }
}
