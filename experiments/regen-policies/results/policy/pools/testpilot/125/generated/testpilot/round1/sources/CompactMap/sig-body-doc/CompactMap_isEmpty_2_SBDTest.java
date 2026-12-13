package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactMap – it should be empty.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("A newly created CompactMap must be empty", map.isEmpty());

        // Add a single entry – now it must report non‑empty.
        map.put("key", 42);
        assertFalse("CompactMap with an entry must not be empty", map.isEmpty());

        // Remove the entry – it should be empty again.
        map.remove("key");
        assertTrue("CompactMap should be empty after removing its only entry", map.isEmpty());
    }
}
