package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_remove_7_SBUTest {

    @Test
    public void testRemove() {
        // 1. Removing from an empty map should return null
        CompactMap<String, String> emptyMap = new CompactMap<>();
        assertNull("Removing from an empty map must return null", emptyMap.remove("anyKey"));
        assertTrue("Map should still be empty", emptyMap.isEmpty());

        // 2. Single‑entry map: remove should return the value and leave the map empty
        CompactMap<String, String> singleMap = new CompactMap<>();
        singleMap.put("one", "first");
        assertEquals("first", singleMap.remove("one"));
        assertTrue("Map should be empty after removing the only entry", singleMap.isEmpty());

        // 3. Compact array representation (typically size 2‑4). Add two entries,
        //    remove one and verify the remaining entry is still present.
        CompactMap<String, String> compactMap = new CompactMap<>();
        compactMap.put("alpha", "A");
        compactMap.put("beta", "B");
        assertEquals("A", compactMap.remove("alpha"));
        assertFalse("Removed key must no longer be present", compactMap.containsKey("alpha"));
        assertTrue("Other key must still be present", compactMap.containsKey("beta"));
        assertEquals("Map size should be 1 after one removal", 1, compactMap.size());

        // 4. Larger map that forces the internal representation to a regular Map.
        //    Add many entries, remove one, and verify correct behavior.
        CompactMap<Integer, String> largeMap = new CompactMap<>();
        for (int i = 0; i < 10; i++) {
            largeMap.put(i, "val" + i);
        }
        assertEquals("val5", largeMap.remove(5));
        assertFalse("Key 5 must have been removed", largeMap.containsKey(5));
        assertEquals("Map size should be 9 after removal", 9, largeMap.size());

        // Additional sanity: ensure the map still behaves like a normal map after removals
        for (int i = 0; i < 10; i++) {
            if (i == 5) {
                assertNull("Removed key should return null on get()", largeMap.get(i));
            } else {
                assertEquals("val" + i, largeMap.get(i));
            }
        }

        // Verify that removing a non‑existent key returns null and does not affect size
        int sizeBefore = largeMap.size();
        assertNull("Removing a missing key must return null", largeMap.remove(999));
        assertEquals("Size must stay unchanged after removing a missing key", sizeBefore, largeMap.size());
    }
}
