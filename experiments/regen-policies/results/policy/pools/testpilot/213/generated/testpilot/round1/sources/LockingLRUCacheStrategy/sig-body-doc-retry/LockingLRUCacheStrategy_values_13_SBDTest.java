package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_values_13_SBDTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity larger than the number of test entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it the most‑recently used entry.
        // In this implementation the iteration order of values() is **most‑recently used first**.
        cache.get("a");

        // Retrieve the values collection
        Collection<Integer> values = cache.values();

        // Verify the size matches the number of entries
        assertEquals("Collection size should match cache size", 3, values.size());

        // Verify the order is MRU (most‑recently used first)
        List<Integer> expectedOrder = new ArrayList<>();
        expectedOrder.add(1); // a (most recent after get)
        expectedOrder.add(3); // c
        expectedOrder.add(2); // b (least recent)

        List<Integer> actualOrder = new ArrayList<>(values);
        assertEquals("Values should be returned in MRU order", expectedOrder, actualOrder);

        // Ensure the returned collection is a snapshot – further modifications to the cache
        // must not affect the previously obtained collection.
        cache.put("d", 4);          // add a new entry (most recent)
        cache.get("b");            // access another entry to change internal order (most recent)

        // The original collection must stay unchanged
        List<Integer> afterModification = new ArrayList<>(values);
        assertEquals("Snapshot collection must remain unchanged after cache mutation",
                expectedOrder, afterModification);

        // The new values collection should reflect the updated state
        Collection<Integer> newValues = cache.values();
        List<Integer> expectedNewOrder = new ArrayList<>();
        // After the above operations the MRU order should be: b, d, a, c
        expectedNewOrder.add(2); // b (most recent after get)
        expectedNewOrder.add(4); // d
        expectedNewOrder.add(1); // a
        expectedNewOrder.add(3); // c (least recent)

        assertEquals("New values collection should reflect updated MRU order",
                expectedNewOrder, new ArrayList<>(newValues));
    }
}
