package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBUTest {

    @Test
    public void testPollLastEntry() {
        // Create a null‑safe navigable map and populate it with three entries.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3); // this should be the last entry according to natural ordering

        // Verify initial size.
        assertEquals(3, map.size());

        // Poll the last entry.
        Map.Entry<String, Integer> last = map.pollLastEntry();

        // The returned entry must be the one with key "c" and value 3.
        assertNotNull("pollLastEntry should return the last entry", last);
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());

        // The map must have removed that entry.
        assertEquals(2, map.size());
        assertFalse("Map should no longer contain the polled key", map.containsKey("c"));

        // Poll the remaining entries to empty the map.
        Map.Entry<String, Integer> second = map.pollLastEntry();
        assertNotNull(second);
        assertEquals("b", second.getKey());
        assertEquals(Integer.valueOf(2), second.getValue());

        Map.Entry<String, Integer> first = map.pollLastEntry();
        assertNotNull(first);
        assertEquals("a", first.getKey());
        assertEquals(Integer.valueOf(1), first.getValue());

        // The map is now empty; further polling must return null.
        assertNull("Polling an empty map should return null", map.pollLastEntry());
        assertEquals(0, map.size());
    }
}
