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
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with a few entries (unsorted insertion order).
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(5,  "five");

        // Retrieve the last (highest key) entry.
        Map.Entry<Integer, String> last = map.lastEntry();

        // Verify that the entry is present and corresponds to the highest key.
        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the highest key (20)",
                     Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value",
                     "twenty", last.getValue());

        // ----- empty map -----------------------------------------------------
        // Create an empty null‑safe map.
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // For an empty map, lastEntry() must return null.
        assertNull("lastEntry() should return null when the map is empty", emptyMap.lastEntry());
    }
}
