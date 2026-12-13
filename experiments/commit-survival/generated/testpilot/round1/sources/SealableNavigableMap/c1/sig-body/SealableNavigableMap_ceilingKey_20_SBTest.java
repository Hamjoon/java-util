package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_ceilingKey_20_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1) key lower than the smallest entry – should return the first key (1)
        assertEquals(Integer.valueOf(1), map.ceilingKey(0));

        // 2) key between existing keys – should return the next higher key (3)
        assertEquals(Integer.valueOf(3), map.ceilingKey(2));

        // 3) key exactly equal to an existing key – should return that key (5)
        assertEquals(Integer.valueOf(5), map.ceilingKey(5));

        // 4) key greater than the greatest entry – should return null
        assertNull(map.ceilingKey(6));

        // 5) after sealing the map the ceilingKey behaviour must stay unchanged
        map.seal();
        assertEquals(Integer.valueOf(3), map.ceilingKey(2));
    }
}
