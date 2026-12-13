package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_builder_26_SBUTest {

    @Test
    public void testBuilder() {
        // --------------------------------------------------------------------
        // 1) Build a case‑insensitive, sorted CompactMap with a custom size and
        //    a single‑value optimisation key, initialised from an existing map.
        // --------------------------------------------------------------------
        Map<String, Object> source = new HashMap<>();
        source.put("id", "12345");
        source.put("Name", "Alice");
        source.put("age", 28);

        CompactMap<String, Object> sortedMap = CompactMap.<String, Object>builder()
                .caseSensitive(false)          // keys ignore case
                .sortedOrder()                  // alphabetical order
                .compactSize(65)                // custom transition threshold
                .singleValueKey("id")           // optimise single‑value storage
                .sourceMap(source)              // pre‑populate
                .build();

        // map should contain all source entries
        assertEquals("Map should contain three entries", 3, sortedMap.size());

        // case‑insensitive look‑ups
        assertEquals("12345", sortedMap.get("ID"));
        assertEquals("Alice", sortedMap.get("name"));
        assertEquals(28, sortedMap.get("AGE"));

        // iteration order must be alphabetical (case‑insensitive)
        List<String> actualKeyOrder = new ArrayList<>(sortedMap.keySet());
        List<String> expectedKeyOrder = Arrays.asList("age", "id", "Name"); // a, i, n
        assertEquals("Keys should be sorted alphabetically (case‑insensitive)",
                expectedKeyOrder, actualKeyOrder);

        // --------------------------------------------------------------------
        // 2) Build an insertion‑ordered CompactMap backed by a LinkedHashMap.
        // --------------------------------------------------------------------
        CompactMap<String, Integer> insertionMap = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .mapType(LinkedHashMap.class)
                .build();

        insertionMap.put("first", 1);
        insertionMap.put("second", 2);
        insertionMap.put("third", 3);

        List<String> insertionOrder = new ArrayList<>(insertionMap.keySet());
        List<String> expectedInsertionOrder = Arrays.asList("first", "second", "third");
        assertEquals("Insertion order should be preserved", expectedInsertionOrder, insertionOrder);
    }
}
