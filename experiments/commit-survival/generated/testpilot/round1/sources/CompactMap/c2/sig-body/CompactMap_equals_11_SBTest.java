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
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // 2. Non‑Map object
        assertFalse("Map should not be equal to a non‑Map object", map1.equals("not a map"));

        // 3. Different size
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        map2.put("b", 2);
        assertFalse("Maps of different sizes must not be equal", map1.equals(map2));

        // 4. Compact size (internal Object[] representation) – equal content
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("a", 1);
        map3.put("b", 2);
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("CompactMap with few entries should equal a regular Map with same entries", map3.equals(hashMap));

        // 4b. Compact size – mismatched value
        hashMap.put("b", 3);
        assertFalse("Maps with same keys but different values must not be equal", map3.equals(hashMap));

        // 5. Large map (internal Map representation) – equal content
        CompactMap<Integer, Integer> largeMap1 = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            largeMap1.put(i, i);
        }
        Map<Integer, Integer> largeHash = new HashMap<>();
        for (int i = 0; i < 20; i++) {
            largeHash.put(i, i);
        }
        assertTrue("Large CompactMap should equal a regular Map with same entries", largeMap1.equals(largeHash));

        // 5b. Large map – mismatched value
        largeHash.put(5, 99);
        assertFalse("Large maps with differing values must not be equal", largeMap1.equals(largeHash));

        // 6. Empty map
        CompactMap<String, String> emptyMap = new CompactMap<>();
        assertTrue("Empty CompactMap should equal an empty HashMap", emptyMap.equals(new HashMap<>()));
        assertTrue("Empty CompactMap should equal another empty CompactMap", emptyMap.equals(new CompactMap<>()));

        // 7. Size == 1 (fallback to entrySet comparison)
        CompactMap<String, String> singleEntryMap = new CompactMap<>();
        singleEntryMap.put("k", "v");
        Map<String, String> singleHash = new HashMap<>();
        singleHash.put("k", "v");
        assertTrue("Single‑entry CompactMap should equal a Map with the same entry", singleEntryMap.equals(singleHash));

        // 7b. Size == 1 – extra entry in other map
        singleHash.put("extra", "value");
        assertFalse("Maps with differing entry sets must not be equal", singleEntryMap.equals(singleHash));
    }
}
