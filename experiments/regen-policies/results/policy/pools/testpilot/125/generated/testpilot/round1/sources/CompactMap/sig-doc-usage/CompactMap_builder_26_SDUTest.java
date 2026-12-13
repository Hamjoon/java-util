package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CompactMap_builder_26_SDUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Verify case‑insensitive, sorted map produced by the builder
        // -----------------------------------------------------------------
        CompactMap<String, Integer> sortedMap = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // keys should be case‑insensitive
                .sortedOrder()          // iteration order must be sorted
                .compactSize(65)        // custom compact size (no behavioural check needed)
                .build();

        // Insert keys in a non‑sorted order
        sortedMap.put("b", 1);
        sortedMap.put("A", 2);
        sortedMap.put("c", 3);

        // Case‑insensitivity: "a" and "A" refer to the same entry
        assertEquals(Integer.valueOf(2), sortedMap.get("a"));
        assertEquals(Integer.valueOf(2), sortedMap.get("A"));

        // Sorted iteration order (case‑insensitive alphabetical)
        List<String> sortedKeys = new ArrayList<>(sortedMap.keySet());
        assertEquals(Arrays.asList("A", "b", "c"), sortedKeys);

        // -----------------------------------------------------------------
        // 2. Verify insertion‑ordered map produced by the builder
        // -----------------------------------------------------------------
        CompactMap<String, Integer> insertionMap = CompactMap.<String, Integer>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        insertionMap.put("b", 10);
        insertionMap.put("A", 20);
        insertionMap.put("c", 30);

        // Keys must appear in the exact order they were inserted
        List<String> insertionKeys = new ArrayList<>(insertionMap.keySet());
        assertEquals(Arrays.asList("b", "A", "c"), insertionKeys);

        // The map should still be case‑sensitive by default
        assertNull(insertionMap.get("a")); // "a" (lowercase) was never added
        assertEquals(Integer.valueOf(20), insertionMap.get("A"));
    }
}
