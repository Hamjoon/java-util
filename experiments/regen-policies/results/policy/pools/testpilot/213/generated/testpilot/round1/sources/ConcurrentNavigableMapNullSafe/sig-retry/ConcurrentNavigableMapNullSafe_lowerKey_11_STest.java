package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_STest {

    @Test
    public void testLowerKey() {
        // Prepare a simple NavigableMap with a known ordering.
        NavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit generic type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // 1. Exact match – the greatest key less than 2 is 1.
        assertEquals(Integer.valueOf(1), safeMap.lowerKey(2));

        // 2. No lower key – for the smallest key the result must be null.
        assertNull(safeMap.lowerKey(1));

        // 3. Key not present – for 4 the greatest key less than 4 is 3.
        assertEquals(Integer.valueOf(3), safeMap.lowerKey(4));

        // 4. Key greater than any entry – for 10 the result should be the highest key (5).
        assertEquals(Integer.valueOf(5), safeMap.lowerKey(10));

        // 5. Null key – the implementation is defined to be null‑safe, so it should return null.
        assertNull(safeMap.lowerKey(null));
    }
}
