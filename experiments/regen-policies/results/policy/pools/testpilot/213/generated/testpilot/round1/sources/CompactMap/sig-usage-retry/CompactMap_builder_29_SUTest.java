package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests the {@code CompactMap.builder()} fluent API.
 *
 * The test verifies that the builder correctly configures:
 * <ul>
 *   <li>Case‑insensitive key handling</li>
 *   <li>Sorted key ordering</li>
 *   <li>Insertion ordering when requested</li>
 *   <li>That the map behaves like the underlying {@code LinkedHashMap} when that type is supplied</li>
 * </ul>
 */
public class CompactMap_builder_29_SUTest {

    @Test
    public void testBuilder() {
        // ------------------------------------------------------------
        // 1. Build a case‑insensitive, sorted CompactMap
        // ------------------------------------------------------------
        CompactMap<String, Integer> ciSorted = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // keys are case‑insensitive
                .sortedOrder()          // natural (sorted) ordering of keys
                .compactSize(65)        // custom compact size (no behavioural impact for the test)
                .build();

        // Insert two keys that differ only by case – the second should replace the first
        ciSorted.put("a", 1);
        ciSorted.put("A", 2);
        assertEquals("Case‑insensitive map should contain a single entry", 1, ciSorted.size());
        assertEquals("Value should be the one from the last put", Integer.valueOf(2), ciSorted.get("a"));
        assertEquals("Lookup should be case‑insensitive", Integer.valueOf(2), ciSorted.get("A"));

        // Insert keys in unsorted order and verify iteration order is sorted
        ciSorted.clear();
        ciSorted.put("b", 10);
        ciSorted.put("c", 20);
        ciSorted.put("a", 30);

        List<String> sortedKeys = new ArrayList<>(ciSorted.keySet());
        assertThat("Keys must be returned in natural sorted order", sortedKeys,
                contains("a", "b", "c"));

        // ------------------------------------------------------------
        // 2. Build an insertion‑ordered CompactMap backed by LinkedHashMap
        // ------------------------------------------------------------
        CompactMap<String, Integer> insertionOrdered = CompactMap.<String, Integer>builder()
                .insertionOrder()               // preserve insertion order
                .mapType(LinkedHashMap.class)   // explicitly request LinkedHashMap backing
                .build();

        // Insert keys in a specific order
        insertionOrdered.put("b", 100);
        insertionOrdered.put("c", 200);
        insertionOrdered.put("a", 300);

        List<String> insertionKeys = new ArrayList<>(insertionOrdered.keySet());
        assertThat("Keys must be returned in insertion order", insertionKeys,
                contains("b", "c", "a"));

        // Verify that the map behaves like a LinkedHashMap with respect to ordering.
        // The only reliable way without accessing internal fields is the order test above.
        // Additionally, ensure that the map reports the expected size.
        assertEquals("Map should contain three entries", 3, insertionOrdered.size());

        // ------------------------------------------------------------
        // 3. Sanity check: a default builder (no options) yields a usable map
        // ------------------------------------------------------------
        CompactMap<String, String> defaultMap = CompactMap.<String, String>builder().build();
        defaultMap.put("x", "X");
        defaultMap.put("y", "Y");
        assertEquals("Default map should contain two entries", 2, defaultMap.size());
        assertEquals("Value for key 'x' must be correct", "X", defaultMap.get("x"));
        assertEquals("Value for key 'y' must be correct", "Y", defaultMap.get("y"));
    }
}
