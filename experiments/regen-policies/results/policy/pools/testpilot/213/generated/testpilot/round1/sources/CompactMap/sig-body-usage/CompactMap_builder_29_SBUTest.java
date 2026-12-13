package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_builder_29_SBUTest {

    @Test
    public void testBuilder() {
        // ------------------------------------------------------------
        // 1. Build a case‑insensitive, sorted CompactMap and verify its
        //    behaviour (case‑insensitive look‑ups and sorted iteration).
        // ------------------------------------------------------------
        CompactMap<String, Integer> ciSortedMap = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // keys are compared without regard to case
                .sortedOrder()          // natural (alphabetical) ordering of keys
                .compactSize(5)          // arbitrary compact size – just to hit the builder
                .build();

        // Populate the map with keys that differ only by case.
        ciSortedMap.put("Apple", 1);
        ciSortedMap.put("banana", 2);
        ciSortedMap.put("Cherry", 3);

        // Retrieval must be case‑insensitive.
        assertEquals(Integer.valueOf(1), ciSortedMap.get("apple"));
        assertEquals(Integer.valueOf(2), ciSortedMap.get("BANANA"));
        assertEquals(Integer.valueOf(3), ciSortedMap.get("cHeRrY"));

        // The iteration order of a sorted map must be alphabetical (ignoring case).
        Iterator<String> sortedIter = ciSortedMap.keySet().iterator();
        assertTrue(sortedIter.hasNext());
        assertEquals("Apple", sortedIter.next());   // A…
        assertEquals("banana", sortedIter.next());  // B…
        assertEquals("Cherry", sortedIter.next());  // C…
        assertFalse(sortedIter.hasNext());

        // ------------------------------------------------------------
        // 2. Build an insertion‑ordered CompactMap with an explicit backing
        //    map type (LinkedHashMap) and verify that iteration follows the
        //    insertion order.
        // ------------------------------------------------------------
        CompactMap<String, String> insertionMap = CompactMap.<String, String>builder()
                .insertionOrder()                     // preserve insertion order
                .mapType(java.util.LinkedHashMap.class) // explicit backing map
                .build();

        insertionMap.put("first", "1");
        insertionMap.put("second", "2");
        insertionMap.put("third", "3");

        List<String> insertionOrder = new ArrayList<>(insertionMap.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), insertionOrder);
    }
}
