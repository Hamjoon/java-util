package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorKey_13_SBTest {

    @Test
    public void testFloorKey() {
        // Create an empty map and verify floorKey returns null for any key
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("floorKey on empty map should be null", map.floorKey("any"));

        // Populate the map with a null key and several regular keys
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Exact matches
        assertEquals("floorKey should return the key itself when it exists (a)", "a", map.floorKey("a"));
        assertEquals("floorKey should return the key itself when it exists (b)", "b", map.floorKey("b"));
        assertEquals("floorKey should return the key itself when it exists (c)", "c", map.floorKey("c"));

        // Non‑existent key that falls between existing keys
        assertEquals("floorKey should return the greatest key less than the given key (bb -> b)", "b", map.floorKey("bb"));
        assertEquals("floorKey should return the greatest key less than the given key (z -> c)", "c", map.floorKey("z"));

        // Key that is less than the smallest non‑null key – should return the original null key (unmasked as null)
        assertNull("floorKey for a key smaller than any non‑null key should be null", map.floorKey("0"));

        // Explicit null key – should also return null (the original null key)
        assertNull("floorKey(null) should return null", map.floorKey(null));
    }
}
