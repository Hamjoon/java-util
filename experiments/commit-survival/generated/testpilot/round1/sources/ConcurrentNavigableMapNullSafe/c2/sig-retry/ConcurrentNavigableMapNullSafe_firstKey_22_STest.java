package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstKey()}.
 */
public class ConcurrentNavigableMapNullSafe_firstKey_22_STest {

    @Test
    public void testFirstKey() {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic types to avoid inference problems
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // Insert keys out of order to verify natural ordering is respected
        safeMap.put(10, "ten");
        safeMap.put(3,  "three");
        safeMap.put(7,  "seven");

        // The smallest key (according to natural ordering) should be returned
        assertEquals(Integer.valueOf(3), safeMap.firstKey());

        // ----- empty map -----------------------------------------------------
        // Explicit generic types again for the empty map case
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<>());

        // When the map is empty the implementation is expected to return null
        assertNull(emptySafe.firstKey());
    }
}
