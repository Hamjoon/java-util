package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.Assert.*;

public class CompactMap_builder_26_SBDUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Verify a case‑insensitive, sorted CompactMap built via the
        //    builder has the expected behaviour.
        // -----------------------------------------------------------------
        CompactMap<String, Integer> sortedMap = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // keys are compared ignoring case
                .sortedOrder()          // natural ordering of keys
                .compactSize(65)        // custom transition threshold (no behavioural impact for the test)
                .build();

        assertNotNull("Builder should produce a non‑null CompactMap", sortedMap);

        // put a key using mixed case and retrieve it with a different case
        sortedMap.put("Key", 1);
        assertEquals("Map should be case‑insensitive", Integer.valueOf(1), sortedMap.get("key"));

        // add another key that sorts before "Key" (ignoring case)
        sortedMap.put("Apple", 2);

        // iteration order of a sorted map must be natural order of the keys
        Iterator<String> it = sortedMap.keySet().iterator();
        assertTrue("Sorted map should contain at least two entries", it.hasNext());
        assertEquals("Apple", it.next());
        assertEquals("Key", it.next());

        // -----------------------------------------------------------------
        // 2. Verify an insertion‑ordered CompactMap with a custom backing map
        //    type (LinkedHashMap) preserves insertion order.
        // -----------------------------------------------------------------
        CompactMap<String, String> insertionMap = CompactMap.<String, String>builder()
                .insertionOrder()                     // preserve insertion order
                .mapType(LinkedHashMap.class)         // explicit backing map type
                .build();

        assertNotNull("Builder should produce a non‑null CompactMap for insertion order", insertionMap);

        insertionMap.put("first", "1");
        insertionMap.put("second", "2");
        insertionMap.put("third", "3");

        List<String> observedOrder = new ArrayList<>(insertionMap.keySet());
        List<String> expectedOrder = Arrays.asList("first", "second", "third");
        assertEquals("Insertion‑ordered map must preserve the order of puts", expectedOrder, observedOrder);
    }
}
