package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_SBDTest {

    @Test
    public void testContainsKey() {
        // ----- empty map -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any key", empty.containsKey("any"));

        // ----- single‑entry map -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertTrue("Map should contain the inserted key", single.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key", single.containsKey("two"));

        // ----- array‑backed map (size <= compactSize) -----
        CompactMap<String, Integer> arrayBacked = new CompactMap<>();
        arrayBacked.put("a", 10);
        arrayBacked.put("b", 20);
        arrayBacked.put("c", 30);   // still below the internal threshold
        assertTrue("Array‑backed map should contain an existing key", arrayBacked.containsKey("b"));
        assertFalse("Array‑backed map should not contain a missing key", arrayBacked.containsKey("z"));

        // ----- map‑backed representation (size > compactSize) -----
        CompactMap<Integer, String> large = new CompactMap<>();
        for (int i = 0; i < 12; i++) {          // 12 is safely above the default compactSize
            large.put(i, "value" + i);
        }
        assertTrue("Large map should contain an inserted key", large.containsKey(5));
        assertFalse("Large map should not contain a key that was never added", large.containsKey(100));

        // ----- null key handling -----
        CompactMap<String, Integer> nullKeyMap = new CompactMap<>();
        nullKeyMap.put(null, 0);
        assertTrue("Map should recognise a null key that was added", nullKeyMap.containsKey(null));
        nullKeyMap.remove(null);
        assertFalse("Map should no longer contain the null key after removal", nullKeyMap.containsKey(null));
    }
}
