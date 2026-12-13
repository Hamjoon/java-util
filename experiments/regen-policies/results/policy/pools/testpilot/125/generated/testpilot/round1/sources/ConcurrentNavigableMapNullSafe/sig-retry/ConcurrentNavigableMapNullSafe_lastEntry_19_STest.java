package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_lastEntry_19_STest {

    @Test
    public void testLastEntry() {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        safeMap.put(10, "ten");
        safeMap.put(20, "twenty");
        safeMap.put(30, "thirty");

        Map.Entry<Integer, String> last = safeMap.lastEntry();

        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the highest key", Integer.valueOf(30), last.getKey());
        assertEquals("The value of the last entry should match the inserted value", "thirty", last.getValue());

        // ----- empty map -----------------------------------------------------
        ConcurrentSkipListMap<Integer, String> emptyUnderlying = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(emptyUnderlying);

        assertNull("lastEntry() should return null for an empty map", emptySafe.lastEntry());
    }
}
