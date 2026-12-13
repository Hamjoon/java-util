package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorKey_13_SBUTest {

    @Test
    public void testFloorKey() {
        // Create a null‑safe concurrent navigable map and populate it with a mix of
        // null and non‑null keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);   // null key is allowed via the null‑safe wrapper
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Exact match – the floor of an existing key is the key itself.
        assertEquals("a", map.floorKey("a"));
        assertEquals("c", map.floorKey("c"));
        assertEquals("e", map.floorKey("e"));

        // 2. Non‑existing key that falls between two existing keys.
        //    The greatest key less than or equal to the argument should be returned.
        assertEquals("a", map.floorKey("b")); // between "a" and "c"
        assertEquals("c", map.floorKey("d")); // between "c" and "e"

        // 3. Key greater than any present key – the highest key should be returned.
        assertEquals("e", map.floorKey("z"));

        // 4. Key smaller than the smallest non‑null key.
        //    Because we inserted a null key, the floor of any key that is less than
        //    the smallest non‑null key should be the null key, which the wrapper
        //    unmasks back to a real null.
        assertNull(map.floorKey("0"));

        // 5. Explicit null argument – should return the null key we stored.
        assertNull(map.floorKey(null));
    }
}
