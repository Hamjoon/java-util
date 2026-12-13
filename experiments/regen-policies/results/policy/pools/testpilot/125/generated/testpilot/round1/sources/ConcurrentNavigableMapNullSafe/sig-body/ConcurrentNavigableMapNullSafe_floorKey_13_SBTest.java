package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorKey_13_SBTest {

    @Test
    public void testFloorKey() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);          // special null key
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1. floorKey for the null key itself should return null (the null key)
        assertNull("floorKey(null) should return the null key", map.floorKey(null));

        // 2. Exact matches return the same key
        assertEquals("a", map.floorKey("a"));
        assertEquals("b", map.floorKey("b"));
        assertEquals("c", map.floorKey("c"));

        // 3. Non‑existent keys return the greatest key less than the argument
        assertEquals("a", map.floorKey("aa"));   // between "a" and "b"
        assertEquals("b", map.floorKey("bb"));   // between "b" and "c"
        assertEquals("c", map.floorKey("zz"));   // greater than any existing key

        // 4. Keys smaller than the smallest non‑null key should resolve to the null key
        assertNull("floorKey(\"0\") should resolve to the null key", map.floorKey("0"));

        // 5. When the map does NOT contain a null key, floorKey for a too‑small key returns null
        ConcurrentNavigableMapNullSafe<String, Integer> mapNoNull = new ConcurrentNavigableMapNullSafe<>();
        mapNoNull.put("m", 10);
        mapNoNull.put("z", 20);
        assertNull("floorKey on empty map should be null", mapNoNull.floorKey("a"));
        assertNull("floorKey for key smaller than the smallest entry should be null", mapNoNull.floorKey("a"));
        assertEquals("m", mapNoNull.floorKey("m"));
        assertEquals("m", mapNoNull.floorKey("n"));
    }
}
