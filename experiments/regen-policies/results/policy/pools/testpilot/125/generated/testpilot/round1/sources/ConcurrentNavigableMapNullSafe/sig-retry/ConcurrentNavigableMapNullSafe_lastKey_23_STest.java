package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastKey()}.
 */
public class ConcurrentNavigableMapNullSafe_lastKey_23_STest {

    @Test
    public void testLastKey() {
        // Create an underlying concurrent navigable map (empty)
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();

        // Wrap it with the null‑safe implementation (explicit generic arguments required)
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // When the map is empty, lastKey() should return null (null‑safe behaviour)
        assertNull("lastKey() should return null for an empty map", safeMap.lastKey());

        // Populate the map with several entries
        underlying.put(10, "ten");
        underlying.put(5,  "five");
        underlying.put(20, "twenty");

        // The greatest key is 20
        Integer expected = 20;
        Integer actual = safeMap.lastKey();

        assertEquals("lastKey() should return the greatest key present in the map", expected, actual);
    }
}
