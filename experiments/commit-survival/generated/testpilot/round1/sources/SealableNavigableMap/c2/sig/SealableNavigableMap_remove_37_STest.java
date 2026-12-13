package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_remove_37_STest {

    @Test
    public void testRemove() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Normal removal – should return the previous value and shrink the map
        Integer removed = map.remove("beta");
        assertEquals(Integer.valueOf(20), removed);
        assertFalse("Key 'beta' should no longer be present", map.containsKey("beta"));
        assertEquals("Map size should be 2 after removal", 2, map.size());

        // Removing a non‑existent key – should return null and leave the map unchanged
        assertNull("Removing a missing key must return null", map.remove("delta"));
        assertEquals("Map size must remain unchanged after removing missing key", 2, map.size());

        // Seal the map – further modifications must be prohibited
        map.seal();

        // After sealing, any attempt to remove must throw UnsupportedOperationException
        try {
            map.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
