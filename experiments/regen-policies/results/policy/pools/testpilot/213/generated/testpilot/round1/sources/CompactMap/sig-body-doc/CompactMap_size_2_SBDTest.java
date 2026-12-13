package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_2_SBDTest {

    @Test
    public void testSize() {
        // empty map
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("size should be 0 for a newly created map", 0, map.size());

        // single entry (internal representation should be a single key/value pair)
        map.put("one", 1);
        assertEquals("size should be 1 after adding one entry", 1, map.size());

        // add enough entries to force the internal representation to switch to a Map
        // (the exact threshold is implementation‑specific; adding many entries guarantees the switch)
        int additional = 20;
        for (int i = 0; i < additional; i++) {
            map.put("key" + i, i);
        }
        int expectedSize = 1 + additional; // the original entry plus the new ones
        assertEquals("size should reflect the total number of entries after bulk insertion", expectedSize, map.size());

        // clear the map and verify size returns to zero
        map.clear();
        assertEquals("size should be 0 after clearing the map", 0, map.size());
    }
}
