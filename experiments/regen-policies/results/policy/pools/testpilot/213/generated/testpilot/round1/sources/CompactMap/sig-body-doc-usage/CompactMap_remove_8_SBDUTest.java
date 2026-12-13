package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_SBDUTest {

    @Test
    public void testRemove() {
        // ----- empty map -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Removing from an empty map should return null", empty.remove("anyKey"));

        // ----- single entry map -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Removing the only entry should return its value", Integer.valueOf(1), single.remove("one"));
        assertTrue("Map should be empty after removing its sole entry", single.isEmpty());

        // ----- compact array case (size 2) -----
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        assertEquals("Removing an existing key from compact array should return its value",
                Integer.valueOf(10), arrayMap.remove("a"));
        assertEquals("Map size should decrease after removal", 1, arrayMap.size());
        assertNull("Removed key should no longer be present", arrayMap.get("a"));
        assertEquals("Remaining entry should still be accessible", Integer.valueOf(20), arrayMap.get("b"));

        // ----- map case (size > compactSize, assumed >8) -----
        CompactMap<Integer, String> bigMap = new CompactMap<>();
        for (int i = 0; i < 9; i++) {
            bigMap.put(i, "v" + i);
        }
        assertEquals("Removing from large map should return the correct value",
                "v5", bigMap.remove(5));
        assertEquals("Map size should reflect removal", 8, bigMap.size());
        assertNull("Removed key should no longer be present", bigMap.get(5));

        // ----- non‑existent key -----
        assertNull("Removing a non‑existent key should return null", bigMap.remove(100));
    }
}
