package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_remove_8_SBUTest {

    @Test
    public void testRemove() {
        // -----------------------------------------------------------------
        // 1. Removing from an empty CompactMap should return null
        // -----------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());
        assertNull("Removing a non‑existent key from an empty map must return null", map.remove("nope"));

        // -----------------------------------------------------------------
        // 2. Single‑entry representation
        // -----------------------------------------------------------------
        map.put("one", 1);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        Integer removed = map.remove("one");
        assertEquals("Removed value must be the one that was stored", Integer.valueOf(1), removed);
        assertTrue("Map must be empty after removing the sole entry", map.isEmpty());

        // -----------------------------------------------------------------
        // 3. Compact array representation (size 2 … compactSize)
        // -----------------------------------------------------------------
        map.clear();
        map.put("first", 10);
        map.put("second", 20);               // now size == 2 → internal Object[] representation
        assertEquals(2, map.size());

        // remove the first key
        removed = map.remove("first");
        assertEquals(Integer.valueOf(10), removed);
        assertFalse("Key 'first' must no longer be present", map.containsKey("first"));
        assertTrue("Key 'second' must still be present", map.containsKey("second"));
        assertEquals("Size must shrink to 1 after removal", 1, map.size());

        // -----------------------------------------------------------------
        // 4. Full Map representation (size > compactSize)
        // -----------------------------------------------------------------
        map.clear();
        final int COMPACT_SIZE = 8; // the threshold used by CompactMap (known from source)
        for (int i = 0; i <= COMPACT_SIZE; i++) { // insert COMPACT_SIZE+1 entries → regular Map
            map.put("k" + i, i);
        }
        assertEquals("Map should contain COMPACT_SIZE+1 entries", COMPACT_SIZE + 1, map.size());

        // remove a middle entry
        removed = map.remove("k4");
        assertEquals(Integer.valueOf(4), removed);
        assertFalse("Key 'k4' must be gone after removal", map.containsKey("k4"));
        assertEquals("Size must decrease by one", COMPACT_SIZE, map.size());

        // remove a non‑existent key – should return null and not affect size
        assertNull("Removing a missing key must return null", map.remove("doesNotExist"));
        assertEquals("Size must stay unchanged after trying to remove a missing key", COMPACT_SIZE, map.size());

        // -----------------------------------------------------------------
        // 5. Verify that the map still behaves like a normal Map after removals
        // -----------------------------------------------------------------
        for (int i = 0; i <= COMPACT_SIZE; i++) {
            String key = "k" + i;
            if (key.equals("k4")) {
                assertFalse(map.containsKey(key));
            } else {
                assertTrue("Key '" + key + "' must still be present", map.containsKey(key));
                assertEquals("Value must match the original", Integer.valueOf(i), map.get(key));
            }
        }
    }
}
