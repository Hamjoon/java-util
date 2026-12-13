package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_SBDTest {

    @Test
    public void testRemove() {
        // ----- 1. Removing from an empty map -----
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("Removing from empty map should return null", map.remove("anyKey"));
        assertEquals("Size should remain 0 after removal from empty map", 0, map.size());

        // ----- 2. Single‑entry map removal -----
        map.put("single", 1);
        assertEquals("Removing existing key should return its value", Integer.valueOf(1), map.remove("single"));
        assertEquals("Map should be empty after removing the sole entry", 0, map.size());
        assertNull("Removing a non‑existent key should return null", map.remove("missing"));

        // ----- 3. Compact array representation (size 2 … compactSize) -----
        // CompactMap uses an Object[] for a small number of entries (default compactSize is 8)
        map.put("first", 10);
        map.put("second", 20);
        assertEquals("Removing first key should return its value", Integer.valueOf(10), map.remove("first"));
        assertEquals("Size should be 1 after one removal", 1, map.size());
        assertTrue("Remaining key should still be present", map.containsKey("second"));
        assertEquals("Remaining key should map to correct value", Integer.valueOf(20), map.get("second"));

        // ----- 4. Transition to full Map representation (> compactSize) -----
        // Add enough entries to exceed the compact threshold (default is 8)
        for (int i = 0; i < 9; i++) {
            map.put("k" + i, i);
        }
        int sizeBeforeRemoval = map.size(); // expected 9 (or 10 if previous entry still present)
        assertTrue("Map should have grown beyond compact size", sizeBeforeRemoval > 2);

        // Remove a key that is known to exist
        assertEquals("Removing an existing key in the large map should return its value",
                Integer.valueOf(0), map.remove("k0"));
        assertEquals("Size should decrement after removal", sizeBeforeRemoval - 1, map.size());
        assertFalse("Removed key should no longer be present", map.containsKey("k0"));
        // Verify other entries are untouched
        assertEquals("Other entries must stay intact", Integer.valueOf(5), map.get("k5"));
    }
}
