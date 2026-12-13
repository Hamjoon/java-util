package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.contains;

/**
 * Tests for {@link LockingLRUCacheStrategy#entrySet()}.
 */
public class LockingLRUCacheStrategy_entrySet_10_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // -----------------------------------------------------------------
        // 1. Verify that the set contains exactly the entries we added.
        // -----------------------------------------------------------------
        assertEquals("Entry set size should match number of cached items", 3, entrySet.size());

        // Build a map from the entry set to make lookup easy.
        Map<String, Integer> fromSet = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            fromSet.put(e.getKey(), e.getValue());
        }

        assertEquals(Integer.valueOf(1), fromSet.get("a"));
        assertEquals(Integer.valueOf(2), fromSet.get("b"));
        assertEquals(Integer.valueOf(3), fromSet.get("c"));

        // -----------------------------------------------------------------
        // 2. Verify that the iteration order of the set reflects the LRU order.
        //    For a freshly filled cache (no accesses after puts) the order is
        //    the same as insertion order because each put moves the node to
        //    the head of the LRU list.
        // -----------------------------------------------------------------
        List<String> iterationOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            iterationOrder.add(e.getKey());
        }
        // Expected order: most‑recently used first. After three puts the
        // most recent is the last put ("c"), then "b", then "a".
        assertThat(iterationOrder, contains("c", "b", "a"));

        // -----------------------------------------------------------------
        // 3. Verify that the returned set is a snapshot – mutating it does not
        //    affect the underlying cache.
        // -----------------------------------------------------------------
        // Remove one element from the snapshot using the iterator correctly.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        if (it.hasNext()) {
            it.next();          // advance to the first element (key "c")
            it.remove();        // remove it from the snapshot
        }

        // The cache should still contain all three entries.
        assertEquals("Cache size must remain unchanged after mutating the snapshot", 3, cache.size());

        // The entry set obtained again should still contain all entries.
        Set<Map.Entry<String, Integer>> entrySetAfterMutation = cache.entrySet();
        assertEquals("Entry set after external mutation should still contain three entries", 3, entrySetAfterMutation.size());

        // Ensure the cache still returns the correct values.
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
