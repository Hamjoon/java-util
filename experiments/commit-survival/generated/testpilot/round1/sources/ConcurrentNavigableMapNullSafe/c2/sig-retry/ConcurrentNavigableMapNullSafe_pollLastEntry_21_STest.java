package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_STest {

    @Test
    public void testPollLastEntry() {
        // ----- set up a non‑empty map -----
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "a");
        backingMap.put(2, "b");
        backingMap.put(3, "c");

        // Explicitly specify the generic type arguments to avoid diamond‑operator inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // poll the last entry – should be key 3 / value "c"
        Map.Entry<Integer, String> last = safeMap.pollLastEntry();
        assertNotNull("pollLastEntry should return the last entry when map is non‑empty", last);
        assertEquals(Integer.valueOf(3), last.getKey());
        assertEquals("c", last.getValue());

        // the underlying map must now contain only the first two entries
        assertEquals(2, safeMap.size());
        Map.Entry<Integer, String> newLast = safeMap.lastEntry();
        assertNotNull(newLast);
        assertEquals(Integer.valueOf(2), newLast.getKey());
        assertEquals("b", newLast.getValue());

        // ----- set up an empty map -----
        ConcurrentSkipListMap<Integer, String> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(emptyBacking);

        // poll on an empty map – should return null and not throw
        Map.Entry<Integer, String> emptyResult = emptySafe.pollLastEntry();
        assertNull("pollLastEntry should return null when the map is empty", emptyResult);
        assertEquals(0, emptySafe.size());
    }
}
