package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_lowerKey_16_STest {

    @Test
    public void testLowerKey() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        // lowerKey should return the greatest key that is strictly less than the supplied key.
        assertEquals(Integer.valueOf(20), map.lowerKey(30));   // 20 < 30 and is the greatest such key
        assertEquals(Integer.valueOf(10), map.lowerKey(20));   // 10 < 20 and is the greatest such key

        // When there is no lower key, lowerKey must return null.
        assertNull(map.lowerKey(10));                         // 10 is the smallest key
        assertNull(map.lowerKey(5));                          // 5 is less than any key in the map

        // lowerKey works even if the exact key is not present.
        assertEquals(Integer.valueOf(20), map.lowerKey(25)); // 20 is the greatest key < 25
    }
}
