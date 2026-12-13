package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SBDTest {

    @Test
    public void testRemove() {
        // ----- empty map -----
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("Removing from an empty map should return null", map.remove("noKey"));
        assertEquals("Size should remain 0 after removing from empty map", 0, map.size());

        // ----- single entry -----
        map.put("one", 1);
        assertEquals("Removing existing key should return its value", Integer.valueOf(1), map.remove("one"));
        assertEquals("Map should be empty after removing the sole entry", 0, map.size());
        assertNull("Removing a non‑existent key from an empty map should return null", map.remove("one"));

        // ----- compact array (size 2) -----
        map.put("a", 10);
        map.put("b", 20);
        assertEquals("First removal from compact array should return correct value", Integer.valueOf(10), map.remove("a"));
        assertEquals("Size should be 1 after one removal from compact array", 1, map.size());
        assertTrue("Remaining key should still be present", map.containsKey("b"));
        assertEquals("Value of remaining key should be unchanged", Integer.valueOf(20), map.get("b"));
        assertEquals("Second removal should return the remaining value", Integer.valueOf(20), map.remove("b"));
        assertEquals("Map should be empty after removing both entries", 0, map.size());

        // ----- map mode (size > compactSize) -----
        // CompactMap switches to a regular Map when the number of entries exceeds its internal compactSize.
        // The default compactSize is 8, so we add more than that.
        for (int i = 0; i < 12; i++) {
            map.put("k" + i, i);
        }
        int sizeBefore = map.size();
        assertTrue("Map should have grown beyond compact size", sizeBefore > 2);

        // Remove an existing key
        assertEquals("Removal should return the correct value in map mode", Integer.valueOf(5), map.remove("k5"));
        assertEquals("Size should decrement after removal in map mode", sizeBefore - 1, map.size());
        assertFalse("Removed key should no longer be present", map.containsKey("k5"));

        // Removing the same key again should yield null
        assertNull("Second removal of the same key should return null", map.remove("k5"));
    }
}
