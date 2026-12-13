package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class CompactMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // 1. Empty map – should return false for any key
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse("Empty map must not contain any key", emptyMap.containsKey("any"));

        // 2. Single‑element map – should recognise the sole key only
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertTrue("Map should contain the key that was added", singleMap.containsKey("one"));
        assertFalse("Map should not contain a key that was never added", singleMap.containsKey("two"));

        // 3. Compact array representation (size > 1 but still below the internal threshold)
        // Add a few more entries; the exact threshold is internal, but adding a handful keeps us
        // in the array‑based representation for typical implementations.
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        arrayMap.put("c", 30);
        arrayMap.put("d", 40);
        arrayMap.put("e", 50);

        // Verify that all inserted keys are reported as present
        assertTrue(arrayMap.containsKey("a"));
        assertTrue(arrayMap.containsKey("b"));
        assertTrue(arrayMap.containsKey("c"));
        assertTrue(arrayMap.containsKey("d"));
        assertTrue(arrayMap.containsKey("e"));
        // And a non‑existent key is not
        assertFalse(arrayMap.containsKey("z"));

        // 4. Large map – should switch to a backing java.util.Map (e.g., HashMap)
        CompactMap<String, Integer> largeMap = new CompactMap<>();
        // Insert enough entries to exceed the internal compact size (the exact number is
        // implementation‑specific; 20 is safely above typical thresholds).
        for (int i = 0; i < 20; i++) {
            largeMap.put("key" + i, i);
        }

        // Spot‑check a few keys that should be present
        assertTrue(largeMap.containsKey("key0"));
        assertTrue(largeMap.containsKey("key10"));
        assertTrue(largeMap.containsKey("key19"));

        // And a key that was never added
        assertFalse(largeMap.containsKey("missing"));
    }
}
