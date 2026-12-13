package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_10_SDTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a small max size so we can test eviction.
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Take a snapshot of the entry set.
        Set<Map.Entry<Integer, String>> snapshotBefore = cache.entrySet();

        // Verify the snapshot contains exactly the three entries we added.
        assertEquals("Snapshot size should match number of inserted entries", 3, snapshotBefore.size());
        assertTrue(snapshotBefore.stream().anyMatch(e -> e.getKey().equals(1) && e.getValue().equals("one")));
        assertTrue(snapshotBefore.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("two")));
        assertTrue(snapshotBefore.stream().anyMatch(e -> e.getKey().equals(3) && e.getValue().equals("three")));

        // Access one of the entries to affect LRU ordering.
        cache.get(2); // makes key 2 most‑recently used

        // Insert a fourth entry, causing the least‑recently used entry (key 1) to be evicted.
        cache.put(4, "four");

        // Take a new snapshot after eviction.
        Set<Map.Entry<Integer, String>> snapshotAfter = cache.entrySet();

        // The new snapshot should reflect the current state of the cache.
        assertEquals("After eviction the cache should still contain 3 entries", 3, snapshotAfter.size());
        assertFalse("Key 1 should have been evicted", snapshotAfter.stream().anyMatch(e -> e.getKey().equals(1)));
        assertTrue("Key 2 should still be present", snapshotAfter.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("two")));
        assertTrue("Key 3 should still be present", snapshotAfter.stream().anyMatch(e -> e.getKey().equals(3) && e.getValue().equals("three")));
        assertTrue("Key 4 should be present", snapshotAfter.stream().anyMatch(e -> e.getKey().equals(4) && e.getValue().equals("four")));

        // The original snapshot must remain unchanged – entrySet returns a copy, not a live view.
        assertEquals("Original snapshot must remain unchanged after cache mutation", 3, snapshotBefore.size());
        assertTrue("Original snapshot must still contain evicted key 1", snapshotBefore.stream().anyMatch(e -> e.getKey().equals(1)));
    }
}
