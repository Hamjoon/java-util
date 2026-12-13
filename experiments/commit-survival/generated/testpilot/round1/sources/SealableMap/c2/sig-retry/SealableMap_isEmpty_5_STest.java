package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // a newly created SealableMap must be empty
        SealableMap<String, Integer> map = new SealableMap();   // raw construction works with generic reference
        assertTrue("New map should be empty", map.isEmpty());

        // after adding an entry it must report non‑empty
        map.put("one", 1);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // clearing the map returns it to the empty state
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());

        // put another entry and verify isEmpty still reflects the content
        map.put("two", 2);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // No sealing functionality is available in this version of SealableMap,
        // so we simply verify that the map continues to report the correct state.
        map.put("three", 3);
        assertFalse("Map should still report non‑empty after additional entry", map.isEmpty());
    }
}
