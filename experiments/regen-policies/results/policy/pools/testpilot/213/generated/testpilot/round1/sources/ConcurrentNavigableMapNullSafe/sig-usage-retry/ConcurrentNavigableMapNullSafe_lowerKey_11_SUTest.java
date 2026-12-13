package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_SUTest {

    @Test
    public void testLowerKey() {
        // ----- normal map behavior -----
        ConcurrentNavigableMap<Integer, String> baseMap = new ConcurrentSkipListMap<>();
        baseMap.put(1, "one");
        baseMap.put(2, "two");
        baseMap.put(3, "three");

        // Explicitly specify the generic type arguments for the wrapper
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(baseMap);

        // greatest key less than 2 is 1
        assertEquals(Integer.valueOf(1), map.lowerKey(2));

        // no key less than the smallest key (1) → null
        assertNull(map.lowerKey(1));

        // key greater than all entries (4) → greatest key (3)
        assertEquals(Integer.valueOf(3), map.lowerKey(4));

        // key exactly equal to an existing key returns the next lower key
        assertEquals(Integer.valueOf(2), map.lowerKey(3));

        // ----- null‑safety checks -----
        // Passing a null key should not throw NPE and should return null
        assertNull(map.lowerKey(null));

        // A map wrapper constructed with a null underlying map should also be null‑safe
        ConcurrentNavigableMapNullSafe<Integer, String> nullWrappedMap = new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        assertNull(nullWrappedMap.lowerKey(1));
        assertNull(nullWrappedMap.lowerKey(null));
    }
}
