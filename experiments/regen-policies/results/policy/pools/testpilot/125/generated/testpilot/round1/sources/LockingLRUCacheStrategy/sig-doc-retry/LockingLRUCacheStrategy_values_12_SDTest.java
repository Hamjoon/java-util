package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_values_12_SDTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access key 2 to make it the most‑recently used entry
        assertEquals("two", cache.get(2));

        // The expected iteration order of values() is from most‑recently used to least‑recently used:
        // after the get(2) call the order is: 2 (most recent), 3, 1 (least recent)
        Collection<String> values = cache.values();
        assertNotNull(values);
        assertEquals(3, values.size());

        // Verify iteration order matches the actual LRU order (MRU → LRU)
        List<String> actualOrder = new ArrayList<>();
        for (String v : values) {
            actualOrder.add(v);
        }
        List<String> expectedOrder = List.of("two", "three", "one");
        assertEquals(expectedOrder, actualOrder);

        // Verify that the collection is a live view: removing an entry from the cache
        // should be reflected in the values collection.
        cache.remove(3);
        assertEquals(2, values.size());
        assertFalse(values.contains("three"));
        assertTrue(values.contains("one"));
        assertTrue(values.contains("two"));

        // Adding a new entry should also be reflected.
        cache.put(4, "four");
        // After the put, the most‑recently used entry is 4, followed by the previous MRU (2),
        // then the remaining entry (1). Expected order: 4, 2, 1.
        List<String> refreshedOrder = new ArrayList<>();
        for (String v : cache.values()) {
            refreshedOrder.add(v);
        }
        List<String> expectedRefreshed = List.of("four", "two", "one");
        assertEquals(expectedRefreshed, refreshedOrder);
    }
}
