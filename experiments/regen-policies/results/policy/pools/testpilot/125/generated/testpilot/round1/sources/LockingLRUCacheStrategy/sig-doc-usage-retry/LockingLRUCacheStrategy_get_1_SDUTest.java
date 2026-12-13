package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_SDUTest {

    @Test
    public void testGet() {
        // Create a cache strategy with a small capacity so we can observe eviction.
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(3);

        // Populate the cache with three entries.
        strategy.put("A", "Alpha");
        strategy.put("B", "Bravo");
        strategy.put("C", "Charlie");

        // At this point the LRU order (from most‑recent to least‑recent) is: C, B, A
        // because each put moves the entry to the front.

        // Access "A" – this should move "A" to the front of the LRU list.
        String valueA = strategy.get("A");
        assertEquals("Alpha", valueA);

        // Now the order should be: A, C, B (B is the least‑recently used).

        // Insert a new entry, causing the cache to exceed its capacity.
        // The least‑recently used entry ("B") should be evicted.
        strategy.put("D", "Delta");

        // Verify that "B" has been evicted.
        assertNull("Entry B should have been evicted", strategy.get("B"));

        // Verify that the other entries are still present.
        assertEquals("Alpha", strategy.get("A"));
        assertEquals("Charlie", strategy.get("C"));
        assertEquals("Delta", strategy.get("D"));

        // Finally, ensure that a second get on an existing key does not disturb the cache.
        // Access "C" (now most‑recent), then add another entry to trigger eviction.
        assertEquals("Charlie", strategy.get("C"));
        strategy.put("E", "Echo");

        // After accessing "C", the LRU order was: C, A, D (A is now the least‑recently used).
        // Adding "E" should evict "A".
        assertNull("Entry A should have been evicted after adding E", strategy.get("A"));
        assertEquals("Echo", strategy.get("E"));
        assertEquals("Charlie", strategy.get("C"));
        assertEquals("Delta", strategy.get("D"));
    }
}
