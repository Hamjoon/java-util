package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SealableNavigableMap_higherEntry_21_SBTest {

    @Test
    public void testHigherEntry() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1. Normal higherEntry look‑ups before sealing.
        Map.Entry<Integer, String> e1 = map.higherEntry(1);
        assertNotNull("higherEntry(1) should return the entry with key 3", e1);
        assertEquals(Integer.valueOf(3), e1.getKey());
        assertEquals("three", e1.getValue());

        Map.Entry<Integer, String> e2 = map.higherEntry(3);
        assertNotNull("higherEntry(3) should return the entry with key 5", e2);
        assertEquals(Integer.valueOf(5), e2.getKey());
        assertEquals("five", e2.getValue());

        Map.Entry<Integer, String> e3 = map.higherEntry(4);
        assertNotNull("higherEntry(4) should also return the entry with key 5", e3);
        assertEquals(Integer.valueOf(5), e3.getKey());

        Map.Entry<Integer, String> e4 = map.higherEntry(5);
        assertNull("higherEntry(5) should return null because there is no higher key", e4);

        // 2. Seal the map and verify that higherEntry still works (read‑only operation).
        ((Sealable) map).seal();   // Seal via the Sealable interface

        Map.Entry<Integer, String> e5 = map.higherEntry(1);
        assertNotNull("After sealing, higherEntry(1) should still return the entry with key 3", e5);
        assertEquals(Integer.valueOf(3), e5.getKey());

        // 3. Verify that passing a null key throws NullPointerException (as per NavigableMap contract).
        try {
            map.higherEntry(null);
            fail("higherEntry(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
