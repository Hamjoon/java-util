package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link SealableMap#clear()} method.
 */
public class SealableMap_clear_15_SBTest {

    @Test
    public void testClear() {
        // ----- Normal (un‑sealed) behavior -----
        SealableMap map = new SealableMap();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries before clear()", 2, map.size());

        // clear should empty the map without throwing
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
