package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBTest {

    @Test
    public void testPollLastEntry() {
        // Prepare a backing ConcurrentSkipListMap with a known ordering
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe implementation
        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // First poll – should return the highest key (3)
        Map.Entry<Integer, String> entry = safeMap.pollLastEntry();
        assertNotNull("pollLastEntry should return an entry when map is non‑empty", entry);
        assertEquals("Key of the polled entry should be the highest key", Integer.valueOf(3), entry.getKey());
        assertEquals("Value of the polled entry should match the stored value", "three", entry.getValue());

        // The entry must have been removed from both the safe wrapper and the backing map
        assertNull("After polling, the key should no longer be present in the safe map", safeMap.get(3));
        assertNull("After polling, the key should no longer be present in the backing map", backingMap.get(3));

        // Poll the remaining entries to empty the map
        Map.Entry<Integer, String> second = safeMap.pollLastEntry();
        assertNotNull(second);
        assertEquals(Integer.valueOf(2), second.getKey());
        assertEquals("two", second.getValue());

        Map.Entry<Integer, String> third = safeMap.pollLastEntry();
        assertNotNull(third);
        assertEquals(Integer.valueOf(1), third.getKey());
        assertEquals("one", third.getValue());

        // Now the map is empty – further polling should return null
        assertNull("pollLastEntry on an empty map should return null", safeMap.pollLastEntry());
    }
}
