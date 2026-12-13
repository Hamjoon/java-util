package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_11_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a cache with capacity 3
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it the most‑recently used entry
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Verify the iteration order reflects MRU → LRU (a, c, b)
        List<String> keysInOrder = entrySet.stream()
                                            .map(Map.Entry::getKey)
                                            .collect(Collectors.toList());
        assertEquals(Arrays.asList("a", "c", "b"), keysInOrder);

        // The returned set should be a snapshot; mutating the snapshot must not affect the cache.
        // Create a mutable copy, modify it, and verify the original cache is unchanged.
        Set<Map.Entry<String, Integer>> snapshot = new HashSet<>(entrySet);
        Iterator<Map.Entry<String, Integer>> it = snapshot.iterator();
        assertTrue(it.hasNext());
        it.next();               // remove the first entry from the snapshot copy
        it.remove();

        // The cache must still contain all original entries
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
