package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_SBTest {

    @Test
    public void testRemove() {
        // 1. Removing from an empty CompactMap should return null
        CompactMap<Integer, String> map = new CompactMap<>();
        assertNull("Removing from empty map must return null", map.remove(42));

        // 2. Single‑entry map: remove returns the value and leaves the map empty
        map.put(1, "one");
        assertEquals("Removing existing key should return its value", "one", map.remove(1));
        assertTrue("Map should be empty after removing its sole entry", map.isEmpty());
        assertNull("Removing a non‑existent key should still return null", map.remove(1));

        // 3. Compact array representation (size 2 … compactSize)
        // Insert two entries to stay inside the compact array zone
        map.put(2, "two");
        map.put(3, "three");
        assertEquals("two", map.remove(2));
        assertEquals("Map should now contain exactly one entry", 1, map.size());
        assertEquals("Remaining entry must be intact", "three", map.get(3));
        assertNull("Removed key should no longer be present", map.remove(2));

        // 4. Larger map (> compactSize).  CompactMap uses a regular Map internally after this size.
        // The default compactSize in CompactMap is 8, so we add 9 entries total.
        for (int i = 0; i < 9; i++) {
            map.put(100 + i, "v" + i);
        }
        int expectedSize = 1 /* from previous entry */ + 9;
        assertEquals("Map should have grown beyond compact array size", expectedSize, map.size());

        // Remove a key from the large map and verify behaviour
        String removed = map.remove(104); // corresponds to "v4"
        assertEquals("Removed value must match the stored one", "v4", removed);
        assertEquals("Size must decrease by one after removal", expectedSize - 1, map.size());
        assertNull("Removed key must no longer be present", map.get(104));

        // Ensure other keys are still accessible
        for (int i = 0; i < 9; i++) {
            int key = 100 + i;
            if (key == 104) continue; // already removed
            assertEquals("v" + i, map.get(key));
        }
    }
}
