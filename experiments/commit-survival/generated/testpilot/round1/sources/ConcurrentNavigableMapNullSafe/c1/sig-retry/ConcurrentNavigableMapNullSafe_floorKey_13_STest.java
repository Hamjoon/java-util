package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_STest {

    @Test
    public void testFloorKey() {
        // Set up a simple ConcurrentNavigableMap with a few keys.
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicitly specify the generic type arguments to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // 1. Exact match – should return the key itself.
        assertEquals(Integer.valueOf(3), map.floorKey(3));

        // 2. Non‑existent key that falls between existing keys – should return the greatest key less than the argument.
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // 3. Key smaller than the smallest entry – should return null.
        assertNull(map.floorKey(0));

        // 4. Null key – the null‑safe wrapper should not throw NPE and should return null.
        assertNull(map.floorKey(null));
    }
}
