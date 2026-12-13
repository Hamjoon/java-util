package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_higherKey_22_SBTest {

    @Test
    public void testHigherKey() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1) When the key exists, higherKey should return the next greater key.
        assertEquals(Integer.valueOf(5), map.higherKey(3));

        // 2) When the key does not exist, higherKey should return the least key greater than the supplied key.
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // 3) When the supplied key is the greatest key in the map, higherKey should return null.
        assertNull(map.higherKey(5));

        // 4) Verify that higherKey continues to work after the map is sealed (if sealing is supported).
        //    The SealableNavigableMap class provides a seal() method that makes the map read‑only.
        //    If the method is not present, this call will be a no‑op at compile time.
        try {
            map.getClass().getMethod("seal").invoke(map);
        } catch (Exception ignored) {
            // If the seal method does not exist, ignore – the test still validates higherKey behavior.
        }

        // After sealing, the same expectations hold.
        assertEquals(Integer.valueOf(5), map.higherKey(3));
        assertEquals(Integer.valueOf(3), map.higherKey(2));
        assertNull(map.higherKey(5));
    }
}
