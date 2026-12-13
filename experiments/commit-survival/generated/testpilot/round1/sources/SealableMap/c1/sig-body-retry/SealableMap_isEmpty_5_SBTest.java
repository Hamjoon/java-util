package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh SealableMap – it should start out empty.
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        assertTrue("A newly created SealableMap must be empty", map.isEmpty());

        // Add a single entry and verify that the map is no longer empty.
        map.put("firstKey", 1);
        assertFalse("SealableMap with one entry should not be empty", map.isEmpty());

        // Remove the entry and confirm the map becomes empty again.
        map.remove("firstKey");
        assertTrue("SealableMap should be empty after removing its only entry", map.isEmpty());

        // Add another entry to ensure the map reports non‑empty correctly.
        map.put("secondKey", 2);
        assertFalse("SealableMap with a new entry should not be empty", map.isEmpty());
    }
}
