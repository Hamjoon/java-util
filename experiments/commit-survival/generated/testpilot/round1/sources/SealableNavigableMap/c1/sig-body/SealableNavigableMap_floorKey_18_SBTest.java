package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_floorKey_18_SBTest {

    @Test
    public void testFloorKey() {
        // Arrange: create a mutable map and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: floorKey before sealing
        assertEquals(Integer.valueOf(3), map.floorKey(4));   // greatest key <= 4 is 3
        assertEquals(Integer.valueOf(5), map.floorKey(5));   // exact match
        assertNull(map.floorKey(0));                         // no key <= 0

        // Seal the map – it becomes read‑only but navigation operations must still work
        map.seal();

        // Act & Assert: floorKey after sealing behaves identically
        assertEquals(Integer.valueOf(3), map.floorKey(4));
        assertEquals(Integer.valueOf(5), map.floorKey(5));
        assertNull(map.floorKey(0));

        // Verify that a null argument still throws NPE (consistent with NavigableMap contract)
        try {
            map.floorKey(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
