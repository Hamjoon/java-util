package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SBTest {

    @Test
    public void testRemove() {
        // ----- empty map -------------------------------------------------
        CompactMap<Integer, String> map = new CompactMap<>();
        assertNull("Removing from an empty map should return null", map.remove(1));
        assertEquals("Size should remain 0 after remove on empty map", 0, map.size());

        // ----- single entry map -----------------------------------------
        map.put(1, "one");
        assertEquals("Removing the sole entry should return its value", "one", map.remove(1));
        assertEquals("Map should be empty after removing the only entry", 0, map.size());
        assertNull("Key should no longer be present", map.get(1));

        // ----- compact array representation (size 2) --------------------
        map.put(2, "two");
        map.put(3, "three");
        assertEquals("Map should contain 2 entries", 2, map.size());

        assertEquals("Removing key 2 should return its value", "two", map.remove(2));
        assertEquals("Map should shrink to 1 entry after removal", 1, map.size());
        assertNull("Key 2 should be gone", map.get(2));
        assertEquals("Remaining entry should still be accessible", "three", map.get(3));

        // ----- larger map (> compactSize) -------------------------------
        // add enough entries to force the internal representation to switch to a regular Map
        for (int i = 4; i < 15; i++) {
            map.put(i, "val" + i);
        }
        int expectedSize = 1 + (15 - 4); // entry 3 plus 4..14
        assertEquals("Map should contain expected number of entries", expectedSize, map.size());

        assertEquals("Removing key 10 should return its value", "val10", map.remove(10));
        assertEquals("Size should decrement after removal", expectedSize - 1, map.size());
        assertNull("Key 10 should be absent after removal", map.get(10));

        // verify other entries are untouched
        assertEquals("Entry 3 should still be present", "three", map.get(3));
        assertEquals("Entry 14 should still be present", "val14", map.get(14));
    }
}
