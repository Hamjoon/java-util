package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_lastEntry_19_SBTest {

    @Test
    public void testLastEntry() {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        internal.put("a", 1);
        internal.put("b", 2);
        internal.put("c", 3);

        // Wrap the map with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal);

        // Retrieve the last entry
        Map.Entry<String, Integer> last = safeMap.lastEntry();

        // Verify that the entry is the expected one
        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());

        // Verify that the returned entry is a live view of the underlying map
        last.setValue(30);
        assertEquals(Integer.valueOf(30), safeMap.get("c"));
        assertEquals(Integer.valueOf(30), internal.get("c"));

        // ----- empty map -----------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> emptySafeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<>());

        // For an empty map the contract is to return null
        assertNull("lastEntry() should return null when the map is empty", emptySafeMap.lastEntry());
    }
}
