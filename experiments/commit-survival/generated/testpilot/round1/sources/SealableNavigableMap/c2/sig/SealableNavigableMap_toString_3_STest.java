package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableNavigableMap and populate it with out‑of‑order keys
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);

        // The toString() of a NavigableMap should present entries in natural key order
        String expected = "{a=1, b=2, c=3}";
        assertEquals("toString should reflect natural ordering of keys", expected, map.toString());

        // Seal the map and verify that toString() is unchanged
        map.seal();
        assertEquals("toString must remain the same after sealing", expected, map.toString());
    }
}
