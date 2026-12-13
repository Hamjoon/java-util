// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.LRUCache
// public boolean containsKey(Object key)
// @Override
//     public boolean containsKey(Object key) {
//         return strategy.containsKey(key);
//     }
public class LRUCache_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with capacity 2
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that existing keys are reported as present
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(2));

        // Verify that a non‑existent key is reported as absent
        assertFalse(cache.containsKey(3));

        // Access key 2 to make it the most‑recently used entry
        cache.get(2);

        // Insert a third entry, causing the least‑recently used (key 1) to be evicted
        cache.put(3, "three");

        // Verify eviction behavior via containsKey
        assertFalse(cache.containsKey(1)); // should have been evicted
        assertTrue(cache.containsKey(2));  // still present
        assertTrue(cache.containsKey(3));  // newly added
    }
}
