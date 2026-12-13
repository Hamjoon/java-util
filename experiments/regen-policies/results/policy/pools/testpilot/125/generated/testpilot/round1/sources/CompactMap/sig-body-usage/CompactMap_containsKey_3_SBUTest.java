package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CompactMap#containsKey(Object)} covering the different internal
 * representations (empty, single entry, compact array, and full map).
 */
public class CompactMap_containsKey_3_SBUTest {

    @Test
    public void testContainsKey() {
        // ---- empty map -------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        assertFalse("Empty map should not contain any key", map.containsKey("anyKey"));

        // ---- single entry ----------------------------------------------------
        map.put("one", 1);
        assertTrue("Map should contain the key that was added", map.containsKey("one"));
        assertFalse("Map should not contain a key that was never added", map.containsKey("two"));

        // ---- compact array representation (still below threshold) ----------
        // Add a few more entries; CompactMap stays in its compact (Object[]) form
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        assertTrue("Compact representation should contain existing key", map.containsKey("three"));
        assertFalse("Compact representation should not contain missing key", map.containsKey("five"));

        // ---- full map representation (exceeds compact threshold) ------------
        // Add many entries to force CompactMap to switch to a regular Map internally
        for (int i = 5; i < 30; i++) {
            map.put("k" + i, i);
        }
        assertTrue("After switching to full map, existing key should be found", map.containsKey("k10"));
        assertFalse("After switching to full map, missing key should still be absent", map.containsKey("nonexistent"));
    }
}
