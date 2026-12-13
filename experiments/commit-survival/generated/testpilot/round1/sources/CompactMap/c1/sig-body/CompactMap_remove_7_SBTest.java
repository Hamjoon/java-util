package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_7_SBTest {

    @Test
    public void testRemove() {
        // -----------------------------------------------------------------
        // 1. Removing from an empty map should return null
        // -----------------------------------------------------------------
        CompactMap<Integer, String> map = new CompactMap<>();
        assertNull("Removing from an empty map must return null", map.remove(1));

        // -----------------------------------------------------------------
        // 2. Remove a key when the map contains exactly two entries.
        //    After removal the map should contain the remaining entry.
        // -----------------------------------------------------------------
        map.put(1, "one");
        map.put(2, "two");
        assertEquals("Map should contain two entries", 2, map.size());

        String removed = map.remove(1);
        assertEquals("Removed value must be the original one", "one", removed);
        assertFalse("Key 1 must no longer be present", map.containsKey(1));
        assertTrue("Key 2 must still be present", map.containsKey(2));
        assertEquals("Map size must shrink to 1", 1, map.size());

        // -----------------------------------------------------------------
        // 3. Remove a key when the map is larger than the compact size.
        //    The implementation switches to a backing Map; removal must still work.
        // -----------------------------------------------------------------
        // Fill the map with enough entries to exceed the internal compact threshold.
        // The exact threshold is implementation‑specific; adding 12 entries is safe.
        for (int i = 3; i < 15; i++) {
            map.put(i, "value" + i);
        }
        int sizeBefore = map.size();
        assertTrue("Map should now be larger than the compact size", sizeBefore > 2);

        String removedLarge = map.remove(5);
        assertEquals("Removed value must match the stored one", "value5", removedLarge);
        assertFalse("Key 5 must no longer be present", map.containsKey(5));
        assertEquals("Map size must decrease by one", sizeBefore - 1, map.size());

        // -----------------------------------------------------------------
        // 4. Remove the sole remaining entry – the map should become empty.
        // -----------------------------------------------------------------
        map.clear();
        map.put(100, "hundred");
        assertEquals("Map should contain exactly one entry", 1, map.size());

        String removedLast = map.remove(100);
        assertEquals("Removed value must be the only stored value", "hundred", removedLast);
        assertTrue("Map must be empty after removing the last entry", map.isEmpty());

        // -----------------------------------------------------------------
        // 5. Attempt to remove a non‑existent key from a non‑empty map.
        // -----------------------------------------------------------------
        map.put(200, "two hundred");
        assertNull("Removing a missing key must return null", map.remove(999));
        assertEquals("Map size must stay unchanged after failed removal", 1, map.size());
        assertTrue("Existing key must still be present", map.containsKey(200));
    }
}
