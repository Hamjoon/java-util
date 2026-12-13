package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_SBUTest {

    @Test
    public void testContainsKey() {
        // ----- empty map -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any key", empty.containsKey("any"));

        // ----- single entry (size == 1) -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertTrue("Map should contain the inserted key", single.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key", single.containsKey("two"));

        // ----- array representation (2 <= size < compactSize) -----
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        arrayMap.put("c", 30);
        assertTrue("Array‑backed map should contain an existing key", arrayMap.containsKey("b"));
        assertFalse("Array‑backed map should not contain a missing key", arrayMap.containsKey("z"));

        // ----- underlying Map representation (size >= compactSize) -----
        CompactMap<String, Integer> bigMap = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            bigMap.put("k" + i, i);
        }
        assertTrue("Large map should contain a key that was added", bigMap.containsKey("k15"));
        assertFalse("Large map should not contain a key that was never added", bigMap.containsKey("not_present"));
    }
}
