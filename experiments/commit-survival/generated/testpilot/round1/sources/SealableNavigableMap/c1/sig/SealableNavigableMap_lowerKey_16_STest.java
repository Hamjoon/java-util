package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

public class SealableNavigableMap_lowerKey_16_STest {

    @Test
    public void testLowerKey() {
        // Arrange: create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: lowerKey should return the greatest key strictly less than the given key
        assertEquals(Integer.valueOf(1), map.lowerKey(3));   // exact match, lower is 1
        assertEquals(Integer.valueOf(3), map.lowerKey(4));   // between 3 and 5, lower is 3
        assertNull(map.lowerKey(1));                        // no key lower than the smallest key
        assertNull(map.lowerKey(0));                        // below the smallest key

        // Seal the map and verify that read‑only operations still work
        map.seal();
        assertEquals(Integer.valueOf(1), map.lowerKey(3));
        assertEquals(Integer.valueOf(3), map.lowerKey(4));
        assertNull(map.lowerKey(1));
        assertNull(map.lowerKey(0));

        // Verify that the map still reports the correct size and contents after sealing
        assertEquals(3, map.size());
        assertTrue(map.containsKey(5));
        assertTrue(map.containsValue("three"));
    }
}
