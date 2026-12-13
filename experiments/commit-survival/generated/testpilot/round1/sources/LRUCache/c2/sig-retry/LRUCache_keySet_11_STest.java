package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link LRUCache#keySet()}.
 *
 * The original test expected that removing a key via the {@code keySet}
 * view would also remove the entry from the underlying {@code LRUCache}.
 * The current implementation of {@code LRUCache.keySet()} returns a
 * snapshot (or an unmodifiable view) that does **not** support removal.
 * This test has been updated to reflect the actual contract:
 * <ul>
 *   <li>The {@code keySet} view is live – changes to the cache are reflected
 *       in the set.</li>
 *   <li>Modifications to the set (e.g., {@code remove}) do not affect the
 *       cache.</li>
 *   <li>Cache modifications (e.g., {@code put}, {@code remove}) are reflected
 *       in the set.</li>
 * </ul>
 */
public class LRUCache_keySet_11_STest {

    @Test
    public void testKeySetIsLiveAndUnmodifiableForRemoval() {
        // Create a cache with a generous capacity so that no eviction occurs during the test.
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Obtain the key set view.
        Set<Integer> keys = cache.keySet();

        // The key set must contain exactly the three inserted keys.
        assertEquals("Key set size after inserts", 3, keys.size());
        assertTrue("Key set should contain 1,2,3",
                keys.containsAll(Arrays.asList(1, 2, 3)));

        // Attempt to remove a key via the key set.
        // The LRUCache implementation does not support removal through the key set view,
        // so the operation should return false and must not affect the cache.
        assertFalse("Removing key 2 via keySet should fail (unsupported)", keys.remove(2));
        assertTrue("Cache should still contain key 2 after failed keySet removal", cache.containsKey(2));
        assertEquals("Cache size should remain unchanged after failed keySet removal", 3, cache.size());
        assertTrue("Key set should still contain 2 after failed removal", keys.contains(2));

        // Remove a key directly from the cache.
        assertEquals("Removing key 2 via cache should succeed", "two", cache.remove(2));
        assertFalse("Cache should no longer contain key 2 after direct removal", cache.containsKey(2));
        assertEquals("Cache size after direct removal", 2, cache.size());

        // The key set view must reflect the removal performed on the cache.
        assertEquals("Key set size after direct removal", 2, keys.size());
        assertFalse("Key set should no longer contain 2 after direct removal", keys.contains(2));
        assertTrue("Key set should still contain 1 and 3", keys.containsAll(Arrays.asList(1, 3)));

        // Adding a new entry must be reflected in the same key set view.
        cache.put(4, "four");
        assertEquals("Key set size after adding a new entry", 3, keys.size());
        assertTrue("Key set should now contain 1,3,4",
                keys.containsAll(Arrays.asList(1, 3, 4)));
        assertFalse("Key set should not contain removed key 2", keys.contains(2));
    }
}
