package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_remove_13_STest {

    @Test
    public void testRemove() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Remove an existing key and verify the returned value
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        // The key should no longer be present
        assertFalse(map.containsKey("two"));
        // Size should have decreased
        assertEquals(2, map.size());

        // Attempt to remove a non‑existent key; should return null and not affect the map
        Integer notPresent = map.remove("four");
        assertNull(notPresent);
        assertEquals(2, map.size());

        // Seal the map and verify that further removals are prohibited
        map.seal();
        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Ensure the map remains unchanged after the failed removal attempt
        assertTrue(map.containsKey("one"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(2, map.size());
    }
}
