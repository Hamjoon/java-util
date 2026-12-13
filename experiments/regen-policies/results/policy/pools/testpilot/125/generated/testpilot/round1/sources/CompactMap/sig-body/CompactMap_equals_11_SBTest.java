package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_equals_11_SBTest {

    @Test
    public void testEquals() {
        // 1. Same instance
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        assertTrue("Map should be equal to itself", map.equals(map));

        // 2. Equality with another CompactMap of size 1
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        assertTrue("Maps with identical single entry should be equal", map.equals(map2));
        assertTrue("Symmetric equality for single‑entry maps", map2.equals(map));

        // 3. Inequality when values differ
        CompactMap<String, Integer> mapDiffValue = new CompactMap<>();
        mapDiffValue.put("a", 2);
        assertFalse("Maps with different values for the same key must not be equal", map.equals(mapDiffValue));

        // 4. Equality with null values (compact representation path)
        CompactMap<String, String> mapNull1 = new CompactMap<>();
        mapNull1.put("k", null);
        CompactMap<String, String> mapNull2 = new CompactMap<>();
        mapNull2.put("k", null);
        assertTrue("Maps containing the same null value should be equal", mapNull1.equals(mapNull2));

        // 5. Inequality when other map is missing a key (size 2 compact representation)
        CompactMap<String, Integer> mapTwo = new CompactMap<>();
        mapTwo.put("a", 1);
        mapTwo.put("b", 2);
        CompactMap<String, Integer> mapOne = new CompactMap<>();
        mapOne.put("a", 1);
        assertFalse("Maps with different key sets must not be equal", mapTwo.equals(mapOne));

        // 6. Equality when internal representation switches to a regular Map (> compactSize)
        Map<String, Integer> bigHash = new HashMap<>();
        CompactMap<String, Integer> bigCompact = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            String key = "k" + i;
            bigHash.put(key, i);
            bigCompact.put(key, i);
        }
        assertTrue("Large CompactMap should equal a regular HashMap with same entries", bigCompact.equals(bigHash));
        assertTrue("Regular HashMap should equal a large CompactMap with same entries", bigHash.equals(bigCompact));

        // 7. Equality for empty maps
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue("Empty CompactMap should equal empty HashMap", emptyCompact.equals(emptyHash));
        assertTrue("Empty HashMap should equal empty CompactMap", emptyHash.equals(emptyCompact));

        // 8. Inequality with a non‑Map object
        assertFalse("CompactMap must return false when compared with a non‑Map object", map.equals("not a map"));
    }
}
