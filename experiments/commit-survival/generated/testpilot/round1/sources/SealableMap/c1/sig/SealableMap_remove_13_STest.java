package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_remove_13_STest {

    @Test
    public void testRemove() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("Initial size should be 2", 2, map.size());

        // Remove an existing key before the map is sealed
        Integer removed = map.remove("a");
        assertEquals("Removed value should be the one associated with key 'a'", Integer.valueOf(1), removed);
        assertNull("Key 'a' should no longer be present", map.get("a"));
        assertEquals("Size should decrease after removal", 1, map.size());

        // Seal the map to make it immutable
        map.seal();

        // Attempt to remove another key after sealing – should throw IllegalStateException
        try {
            map.remove("b");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the map state is unchanged after the failed removal
        assertEquals("Key 'b' should still be present after failed removal", Integer.valueOf(2), map.get("b"));
        assertEquals("Size should remain unchanged after failed removal", 1, map.size());
    }
}
