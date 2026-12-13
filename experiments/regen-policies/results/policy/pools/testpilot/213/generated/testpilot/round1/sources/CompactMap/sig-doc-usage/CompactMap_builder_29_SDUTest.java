package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_builder_29_SDUTest {

    @Test
    public void testBuilder() {
        // Build a case‑insensitive, sorted CompactMap with a custom compact size
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // keys should be compared without regard to case
                .sortedOrder()          // iteration order must be sorted
                .compactSize(10)        // arbitrary compact size (not directly observable)
                .build();

        // Insert entries in a non‑alphabetical order and with mixed case
        map.put("B", 2);
        map.put("a", 1);
        map.put("C", 3);

        // ---- Case‑insensitivity checks ----
        // Different capitalisations of the same logical key should resolve to the same value
        assertEquals(Integer.valueOf(1), map.get("A"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // ---- Sorted order checks ----
        // The map should iterate over its entries in case‑insensitive alphabetical order
        List<String> iteratedKeys = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            iteratedKeys.add(entry.getKey());
        }

        // Expected order: "a", "B", "C" (sorted ignoring case)
        List<String> expectedOrder = Arrays.asList("a", "B", "C");
        assertEquals(expectedOrder, iteratedKeys);
    }
}
