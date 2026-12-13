package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_SUTest {

    @Test
    public void testFloorKey() {
        // Set up a simple ordered map with a few keys.
        ConcurrentNavigableMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("a", 1);
        base.put("c", 3);
        base.put("e", 5);

        // Wrap it with the null‑safe implementation.
        // Explicitly specify the generic type arguments on the constructor to avoid type inference issues.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(base);

        // Exact match – should return the key itself.
        assertEquals("a", map.floorKey("a"));
        assertEquals("c", map.floorKey("c"));
        assertEquals("e", map.floorKey("e"));

        // Non‑existent keys that fall between existing keys.
        assertEquals("a", map.floorKey("b")); // between "a" and "c"
        assertEquals("c", map.floorKey("d")); // between "c" and "e"

        // Key lower than the smallest entry – no floor key exists.
        assertNull(map.floorKey("0"));

        // Null key – the wrapper is defined to be null‑safe, so it should return null rather than throw.
        assertNull(map.floorKey(null));
    }
}
