package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Objects;

/**
 * Tests for {@link CompactMap#hashCode()}.
 */
public class CompactMap_hashCode_11_SBDUTest {

    @Test
    public void testHashCode() {
        // ---- empty map case -------------------------------------------------
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty CompactMap should have hash code 0", 0, emptyMap.hashCode());

        // ---- populated map case ---------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, 30);          // test null key handling
        map.put("gamma", null);     // test null value handling

        // Compute the expected hash code using the same algorithm that CompactMap uses:
        // sum of (keyHash ^ valueHash) for each entry.
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            int keyHash  = Objects.hashCode(e.getKey());   // null -> 0
            int valueHash = Objects.hashCode(e.getValue()); // null -> 0
            expected += keyHash ^ valueHash;
        }

        assertEquals("CompactMap hashCode should equal sum of entry hash codes",
                     expected, map.hashCode());

        // ---- order‑independence check ----------------------------------------
        // Create another map with the same entries inserted in a different order.
        CompactMap<String, Integer> mapReordered = new CompactMap<>();
        mapReordered.put("gamma", null);
        mapReordered.put(null, 30);
        mapReordered.put("beta", 20);
        mapReordered.put("alpha", 10);

        assertEquals("Hash code must be independent of insertion order",
                     map.hashCode(), mapReordered.hashCode());
    }
}
