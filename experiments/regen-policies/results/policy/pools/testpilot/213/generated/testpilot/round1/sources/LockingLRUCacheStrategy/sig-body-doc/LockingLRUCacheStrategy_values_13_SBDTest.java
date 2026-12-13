package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Collection;
import java.util.Iterator;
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
        // In an LRU cache the internal order after this access should be: b, c, a
        cache.get("a");

        // Retrieve the values collection
        Collection<Integer> values = cache.values();

        // Verify the size matches the number of entries
        assertEquals("Collection size should match cache size", 3, values.size());

        // Verify the order is LRU (least‑recently used first)
        List<Integer> expectedOrder = new ArrayList<>();
        expectedOrder.add(2); // b
        expectedOrder.add(3); // c
        expectedOrder.add(1); // a (most recent)

        List<Integer> actualOrder = new ArrayList<>(values);
        assertEquals("Values should be returned in LRU order", expectedOrder, actualOrder);

        // Ensure the returned collection is a snapshot – further modifications to the cache
        // must not affect the previously obtained collection.
        cache.put("d", 4);          // add a new entry
        cache.get("b");            // access another entry to change internal order

        // The original collection must stay unchanged
        List<Integer> afterModification = new ArrayList<>(values);
        assertEquals("Snapshot collection must remain unchanged after cache mutation",
                expectedOrder, afterModification);

        // The new values collection should reflect the updated state
        Collection<Integer> newValues = cache.values();
        List<Integer> expectedNewOrder = new ArrayList<>();
        // After the above operations the LRU order should be: c, a, d, b
        expectedNewOrder.add(3); // c
        expectedNewOrder.add(1); // a
        expectedNewOrder.add(4); // d
        expectedNewOrder.add(2); // b
        assertEquals("New values collection should reflect updated LRU order",
                expectedNewOrder, new ArrayList<>(newValues));
    }
}
