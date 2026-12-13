package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_SDUTest {

    @Test
    public void testRemove() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("nullValue", null); // a key with a null value

        // Verify initial size
        assertEquals(4, map.size());

        // Remove an existing key and check the returned value
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        // The key should no longer be present
        assertFalse(map.containsKey("two"));
        // Size should have decreased by one
        assertEquals(3, map.size());

        // Remove a key that maps to null and verify that null is returned
        Integer removedNullVal = map.remove("nullValue");
        assertNull(removedNullVal);
        assertFalse(map.containsKey("nullValue"));
        assertEquals(2, map.size());

        // Attempt to remove a non‑existent key; should return null and not affect size
        Integer notPresent = map.remove("absent");
        assertNull(notPresent);
        assertEquals(2, map.size());

        // Finally, clear the map and ensure remove on an empty map returns null
        map.clear();
        assertTrue(map.isEmpty());
        assertNull(map.remove("one"));
    }
}
