package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_STest {

    @Test
    public void testLowerKey() {
        // Set up a real concurrent navigable map with a known ordering.
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Exact match – the greatest key less than 3 is 1.
        assertEquals(Integer.valueOf(1), safeMap.lowerKey(3));

        // No exact match – for 2 the greatest key less than 2 is also 1.
        assertEquals(Integer.valueOf(1), safeMap.lowerKey(2));

        // Smallest key – there is no key less than 1, should return null.
        assertNull(safeMap.lowerKey(1));

        // Key greater than any entry – should return the highest key (5) for 6.
        assertEquals(Integer.valueOf(5), safeMap.lowerKey(6));

        // Null key – the implementation is defined to return null rather than throw.
        assertNull(safeMap.lowerKey(null));
    }
}
