package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastKey()}.
 */
public class ConcurrentNavigableMapNullSafe_lastKey_23_SUTest {

    @Test
    public void testLastKey() {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // populate the map with unordered keys
        map.put(10, "ten");
        map.put(2,  "two");
        map.put(7,  "seven");

        // the largest key should be 10
        assertEquals("The lastKey() should return the greatest key present in the map.",
                     Integer.valueOf(10), map.lastKey());

        // ----- empty map -----------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // For an empty map the null‑safe wrapper is expected to return null
        // rather than throwing NoSuchElementException.
        assertNull("lastKey() on an empty map should return null.", emptyMap.lastKey());
    }
}
