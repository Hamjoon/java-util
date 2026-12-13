package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_SBUTest {

    @Test
    public void testSize() {
        // 1. Empty map – should report size 0
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have size 0", 0, empty.size());

        // 2. Single entry – should report size 1
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("CompactMap with one entry should have size 1", 1, single.size());

        // 3. Multiple entries that stay in the compact (array) representation.
        // The exact compact threshold is internal, but any small number (e.g., 5) will stay compact.
        CompactMap<String, Integer> compact = new CompactMap<>();
        for (int i = 0; i < 5; i++) {
            compact.put("k" + i, i);
        }
        assertEquals("CompactMap with 5 entries should have size 5", 5, compact.size());

        // 4. More entries than the compact threshold – should switch to a regular Map internally.
        // Adding 12 entries is safely above any typical compact threshold.
        CompactMap<String, Integer> large = new CompactMap<>();
        for (int i = 0; i < 12; i++) {
            large.put("k" + i, i);
        }
        assertEquals("CompactMap with 12 entries should have size 12", 12, large.size());
    }
}
