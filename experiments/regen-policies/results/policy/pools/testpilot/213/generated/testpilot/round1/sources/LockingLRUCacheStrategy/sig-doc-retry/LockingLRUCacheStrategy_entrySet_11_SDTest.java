package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_11_SDTest {

    @Test
    public void testEntrySet() {
        // Create a cache with an arbitrary capacity (capacity is not relevant for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with two entries
        cache.put("alpha", 1);
        cache.put("beta", 2);

        // Obtain a snapshot of the entry set
        Set<Map.Entry<String, Integer>> snapshot = cache.entrySet();

        // Verify that the snapshot contains exactly the two entries we added
        assertEquals("Snapshot size should match number of inserted entries", 2, snapshot.size());

        // Helper to collect keys and values for easier assertions
        Set<String> keys = snapshot.stream()
                                   .map(Map.Entry::getKey)
                                   .collect(Collectors.toSet());
        Set<Integer> values = snapshot.stream()
                                      .map(Map.Entry::getValue)
                                      .collect(Collectors.toSet());

        assertTrue("Snapshot should contain key 'alpha'", keys.contains("alpha"));
        assertTrue("Snapshot should contain key 'beta'", keys.contains("beta"));
        assertTrue("Snapshot should contain value 1", values.contains(1));
        assertTrue("Snapshot should contain value 2", values.contains(2));

        // Add a new entry to the cache after the snapshot was taken
        cache.put("gamma", 3);

        // The previously obtained snapshot must remain unchanged (it is a copy, not a live view)
        assertEquals("Snapshot must remain unchanged after cache mutation", 2, snapshot.size());
        assertFalse("Snapshot must not contain the newly added key 'gamma'",
                snapshot.stream().anyMatch(e -> "gamma".equals(e.getKey())));

        // Verify that the live entrySet now reflects the new state of the cache
        Set<Map.Entry<String, Integer>> liveSet = cache.entrySet();
        assertEquals("Live entry set should now contain three entries", 3, liveSet.size());
        assertTrue("Live entry set should contain the newly added key 'gamma'",
                liveSet.stream().anyMatch(e -> "gamma".equals(e.getKey()) && e.getValue().equals(3)));
    }
}
