package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableMap
        SealableMap<String, Integer> map = new SealableMap<>();

        // Initially the map should be empty
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Add an entry and verify the map is no longer empty
        map.put("key", 42);
        assertFalse("Map with one entry must not be empty", map.isEmpty());

        // Seal the map (should not affect isEmpty) and verify again
        map.seal();
        assertFalse("Sealed map with entries must still report not empty", map.isEmpty());

        // Clear the map and verify it becomes empty again
        map.clear();
        assertTrue("Cleared map must be empty", map.isEmpty());
    }
}
