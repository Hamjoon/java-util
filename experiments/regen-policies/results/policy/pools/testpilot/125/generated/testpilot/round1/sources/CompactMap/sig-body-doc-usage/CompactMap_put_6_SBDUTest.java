package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SBDUTest {

    @Test
    public void testPut() {
        // ---- 1. Empty map, first insertion ----
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("First put should return null", map.put("a", 1));
        assertEquals("Value should be stored", Integer.valueOf(1), map.get("a"));
        assertEquals("Map size should be 1", 1, map.size());

        // ---- 2. Overwrite existing key ----
        Integer previous = map.put("a", 2);
        assertEquals("Previous value should be returned on overwrite", Integer.valueOf(1), previous);
        assertEquals("New value should replace old one", Integer.valueOf(2), map.get("a"));
        assertEquals("Map size should stay 1 after overwrite", 1, map.size());

        // ---- 3. Insert many entries to force internal transition (compact array → backing map) ----
        for (int i = 0; i < 20; i++) {
            map.put("k" + i, i);
        }
        // After adding 20 more entries we expect total size 21 (original "a" + 20 new keys)
        assertEquals("Map should contain 21 entries after bulk insertion", 21, map.size());

        // Verify a few values to ensure the transition kept data intact
        assertEquals("Existing entry should still be correct after transition", Integer.valueOf(2), map.get("a"));
        assertEquals("Newly added entry should be correct", Integer.valueOf(5), map.get("k5"));

        // ---- 4. Replace a value after transition ----
        Integer prevAfterTransition = map.put("k5", 55);
        assertEquals("Previous value should be returned even after internal transition", Integer.valueOf(5), prevAfterTransition);
        assertEquals("Value should be updated after replacement", Integer.valueOf(55), map.get("k5"));
        assertEquals("Map size should remain unchanged after replacement", 21, map.size());
    }
}
