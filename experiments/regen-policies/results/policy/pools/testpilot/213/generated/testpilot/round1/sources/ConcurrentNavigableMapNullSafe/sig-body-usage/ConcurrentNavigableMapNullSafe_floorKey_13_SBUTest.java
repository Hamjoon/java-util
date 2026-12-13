package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorKey_13_SBUTest {

    @Test
    public void testFloorKey() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");
        map.put(null, "nullValue");

        // 1. Exact match – the floor of an existing key is the key itself
        assertEquals(Integer.valueOf(20), map.floorKey(20));

        // 2. Between two keys – the greatest key less than the supplied key is returned
        assertEquals(Integer.valueOf(10), map.floorKey(15));

        // 3. Greater than the greatest key – the highest key is returned
        assertEquals(Integer.valueOf(30), map.floorKey(100));

        // 4. Less than the smallest non‑null key – the null key (if present) is considered the floor
        //    Since the null key is represented as a real null when returned, we assert null.
        assertNull(map.floorKey(5));

        // 5. Direct request for the null key – should return null (the key itself)
        assertNull(map.floorKey(null));
    }
}
