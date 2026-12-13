package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_floorKey_18_STest {

    @Test
    public void testFloorKey() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(10, "a");
        map.put(20, "b");
        map.put(30, "c");

        // 1. Exact match – should return the key itself
        assertEquals(Integer.valueOf(20), map.floorKey(20));

        // 2. Key between existing entries – should return the greatest key less than the argument
        assertEquals(Integer.valueOf(20), map.floorKey(25));

        // 3. Key smaller than the smallest entry – should return null
        assertNull(map.floorKey(5));

        // 4. Key larger than the largest entry – should return the greatest key in the map
        assertEquals(Integer.valueOf(30), map.floorKey(35));

        // Seal the map (makes it immutable) and verify floorKey still behaves identically
        ((Sealable) map).seal();

        assertEquals(Integer.valueOf(20), map.floorKey(20));
        assertEquals(Integer.valueOf(20), map.floorKey(25));
        assertNull(map.floorKey(5));
        assertEquals(Integer.valueOf(30), map.floorKey(35));
    }
}
