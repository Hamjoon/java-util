package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_STest {

    @Test
    public void testPollLastEntry() {
        // ----- Scenario 1: non‑empty map -----
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        // Populate with a few entries; the natural ordering of Integer makes 3 the last key
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(2, "two");

        // Wrap the map with the null‑safe implementation (explicit generic arguments)
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Invoke pollLastEntry – should remove and return the entry with key 3
        Map.Entry<Integer, String> lastEntry = safeMap.pollLastEntry();

        // Verify the returned entry is correct
        assertNotNull("pollLastEntry should return the last entry when map is non‑empty", lastEntry);
        assertEquals(Integer.valueOf(3), lastEntry.getKey());
        assertEquals("three", lastEntry.getValue());

        // Verify the underlying map no longer contains the removed entry
        assertFalse("Underlying map should no longer contain the polled key", backingMap.containsKey(3));
        assertEquals("Underlying map should now contain two entries", 2, backingMap.size());

        // ----- Scenario 2: empty map -----
        ConcurrentNavigableMap<Integer, String> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(emptyBacking);

        // pollLastEntry on an empty map should return null and not throw
        assertNull("pollLastEntry should return null when the map is empty", emptySafeMap.pollLastEntry());
    }
}
