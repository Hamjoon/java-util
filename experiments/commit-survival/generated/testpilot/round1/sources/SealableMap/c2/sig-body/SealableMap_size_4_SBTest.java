package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableMap and verify its initial size
        SealableMap<String, Integer> map = new SealableMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add two entries and verify the size reflects the additions
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size after adding two entries should be 2", 2, map.size());

        // Remove one entry and verify the size updates accordingly
        map.remove("one");
        assertEquals("Size after removing one entry should be 1", 1, map.size());

        // Seal the map and ensure the size remains unchanged
        map.seal();
        assertEquals("Size after sealing should remain unchanged", 1, map.size());
    }
}
