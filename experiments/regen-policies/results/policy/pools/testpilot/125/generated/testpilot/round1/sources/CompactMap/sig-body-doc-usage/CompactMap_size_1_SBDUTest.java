package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CompactMap_size_1_SBDUTest {

    @Test
    public void testSize() {
        // 1. Empty map – should report size 0
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have size 0", 0, empty.size());

        // 2. Single entry – triggers the “size == 1” branch
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("CompactMap with one entry should have size 1", 1, single.size());

        // 3. Multiple entries – forces the internal array or Map representation
        CompactMap<String, Integer> many = new CompactMap<>();
        int expectedSize = 25;
        for (int i = 0; i < expectedSize; i++) {
            many.put("key" + i, i);
        }
        assertEquals("CompactMap with many entries should report correct size", expectedSize, many.size());

        // Additional sanity: after clearing, size returns to 0
        many.clear();
        assertEquals("CompactMap after clear should have size 0", 0, many.size());
    }
}
