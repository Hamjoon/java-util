package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getOrdering_24_SDTest {

    @Test
    public void testGetOrdering() {
        // Default constructor – should be UNORDERED
        CompactMap<String, Integer> defaultMap = new CompactMap<>();
        assertEquals("Default map should be UNORDERED", CompactMap.UNORDERED, defaultMap.getOrdering());

        // Explicit INSERTION ordering
        CompactMap<String, Integer> insertionMap = new CompactMap<String, Integer>(16, 0.75f, CompactMap.INSERTION);
        assertEquals("Map constructed with INSERTION ordering should report INSERTION",
                CompactMap.INSERTION, insertionMap.getOrdering());

        // Explicit SORTED ordering
        CompactMap<String, Integer> sortedMap = new CompactMap<String, Integer>(16, 0.75f, CompactMap.SORTED);
        assertEquals("Map constructed with SORTED ordering should report SORTED",
                CompactMap.SORTED, sortedMap.getOrdering());

        // Explicit REVERSE ordering
        CompactMap<String, Integer> reverseMap = new CompactMap<String, Integer>(16, 0.75f, CompactMap.REVERSE);
        assertEquals("Map constructed with REVERSE ordering should report REVERSE",
                CompactMap.REVERSE, reverseMap.getOrdering());
    }
}
