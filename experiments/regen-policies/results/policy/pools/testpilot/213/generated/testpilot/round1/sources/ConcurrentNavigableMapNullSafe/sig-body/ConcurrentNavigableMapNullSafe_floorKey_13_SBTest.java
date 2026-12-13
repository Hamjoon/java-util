package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorKey_13_SBTest {

    @Test
    public void testFloorKey() {
        // ----- basic non‑null key behavior -----
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // exact match
        assertEquals(Integer.valueOf(2), map.floorKey(2));

        // key greater than any entry → highest entry
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // key smaller than the smallest entry → null
        assertNull(map.floorKey(0));

        // ----- null‑key handling -----
        ConcurrentNavigableMapNullSafe<Integer, String> nullKeyMap = new ConcurrentNavigableMapNullSafe<>();
        nullKeyMap.put(null, "nullValue");
        nullKeyMap.put(5, "five");

        // floorKey(null) should return the null key itself (unmasked to null)
        assertNull(nullKeyMap.floorKey(null));

        // For a key greater than the null key but smaller than any other key,
        // floorKey should return the null key (i.e., null)
        assertNull(nullKeyMap.floorKey(1));

        // For a key that exists, floorKey returns that key
        assertEquals(Integer.valueOf(5), nullKeyMap.floorKey(5));
    }
}
