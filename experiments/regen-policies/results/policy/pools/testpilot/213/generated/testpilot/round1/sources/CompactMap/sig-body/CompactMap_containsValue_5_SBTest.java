package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_5_SBTest {

    @Test
    public void testContainsValue() {
        // Empty map – should always return false
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map must not contain any value", empty.containsValue(1));

        // Single‑element map – internal representation is the “size == 1” case
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 100);
        assertTrue("Map with one entry should contain its value", single.containsValue(100));
        assertFalse("Map with one entry should not contain a different value", single.containsValue(200));

        // Two‑element map – triggers the Object[] (compact) representation
        CompactMap<String, Integer> two = new CompactMap<>();
        two.put("a", 10);
        two.put("b", 20);
        assertTrue("Compact map with two entries should contain an existing value", two.containsValue(20));
        assertFalse("Compact map with two entries should not contain a missing value", two.containsValue(30));

        // Larger map – forces the internal Map representation (> compactSize)
        CompactMap<String, Integer> large = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            large.put("key" + i, i);
        }
        assertTrue("Large map should contain a value that was added", large.containsValue(15));
        assertFalse("Large map should not contain a value that was never added", large.containsValue(100));
    }
}
