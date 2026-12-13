package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests for the {@code CompactMap.builder()} method.
 */
public class CompactMap_builder_29_SDTest {

    @Test
    public void testBuilder() {
        // Obtain a builder with a type witness and request a sorted map
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                                                     .sortedOrder()
                                                     .build();

        // Verify that the map instance is not null and is a CompactMap
        assertNotNull("Builder should produce a non‑null map", map);
        assertTrue("Returned instance should be a CompactMap", map instanceof CompactMap);

        // Populate the map with out‑of‑order keys
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);

        // Verify that values are stored correctly
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Because we asked for sortedOrder, iteration over the keys should be natural order
        List<String> iterationOrder = new ArrayList<>();
        for (String key : map.keySet()) {
            iterationOrder.add(key);
        }

        assertEquals("Keys should be iterated in sorted (natural) order",
                     Arrays.asList("a", "b", "c"),
                     iterationOrder);
    }
}
