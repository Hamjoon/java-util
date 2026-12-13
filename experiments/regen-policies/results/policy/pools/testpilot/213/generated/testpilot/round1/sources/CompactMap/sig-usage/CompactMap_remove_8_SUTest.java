package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_remove_8_SUTest {

    @Test
    public void testRemove() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Initial size should be 3", 3, map.size());

        // Remove an existing key and verify the returned value and map state
        Integer removedValue = map.remove("two");
        assertEquals("Removed value should be the previous mapping for 'two'", Integer.valueOf(2), removedValue);
        assertFalse("Map should no longer contain key 'two'", map.containsKey("two"));
        assertEquals("Size should decrease after removal", 2, map.size());
        assertNull("Getting a removed key should return null", map.get("two"));

        // Attempt to remove a key that is not present; should return null and not affect size
        Integer missingRemoval = map.remove("four");
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        assertEquals("Size should remain unchanged after removing a missing key", 2, map.size());

        // Remove another existing key and verify final state
        Integer removedOne = map.remove("one");
        assertEquals("Removed value should be the previous mapping for 'one'", Integer.valueOf(1), removedOne);
        assertFalse("Map should no longer contain key 'one'", map.containsKey("one"));
        assertEquals("Size should be 1 after second removal", 1, map.size());

        // Ensure the remaining entry is still intact
        assertEquals("Remaining entry should still be accessible", Integer.valueOf(3), map.get("three"));
    }
}
