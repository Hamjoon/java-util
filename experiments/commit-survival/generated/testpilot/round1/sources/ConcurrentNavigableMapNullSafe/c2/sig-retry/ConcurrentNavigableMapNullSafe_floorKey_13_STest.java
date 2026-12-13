package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

public class ConcurrentNavigableMapNullSafe_floorKey_13_STest {

    @Test
    public void testFloorKey() {
        // Set up a concurrent navigable map with a few keys
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<>(base);

        // Exact match – should return the same key
        assertEquals(Integer.valueOf(3), safeMap.floorKey(3));

        // Key between existing entries – should return the greatest key less than the argument
        assertEquals(Integer.valueOf(3), safeMap.floorKey(4));

        // Key greater than the greatest entry – should return the greatest key
        assertEquals(Integer.valueOf(5), safeMap.floorKey(10));

        // Key smaller than the smallest entry – should return null
        assertNull(safeMap.floorKey(0));

        // Null key – the null‑safe wrapper should return null rather than throwing NPE
        assertNull(safeMap.floorKey(null));

        // After removing the highest key, floorKey should adapt accordingly
        base.remove(5);
        assertEquals(Integer.valueOf(3), safeMap.floorKey(10));
    }
}
