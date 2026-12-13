package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map.Entry;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBTest {

    @Test
    public void testPollLastEntry() {
        // Create a null‑safe concurrent navigable map and populate it with a few entries.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");

        // The natural ordering of Integer keys means the last entry should be key 3.
        Entry<Integer, String> last = map.pollLastEntry();
        assertNotNull("pollLastEntry should return the last entry when map is non‑empty", last);
        assertEquals(Integer.valueOf(3), last.getKey());
        assertEquals("three", last.getValue());

        // After removal, the map should no longer contain key 3 and its size should be 2.
        assertFalse("Map should no longer contain the polled key", map.containsKey(3));
        assertEquals("Map size should be reduced after pollLastEntry", 2, map.size());

        // Poll again – now the last entry should be key 2.
        Entry<Integer, String> secondLast = map.pollLastEntry();
        assertNotNull(secondLast);
        assertEquals(Integer.valueOf(2), secondLast.getKey());
        assertEquals("two", secondLast.getValue());

        // Remove the remaining entry.
        map.pollLastEntry(); // removes key 1

        // The map is now empty; pollLastEntry must return null.
        assertNull("pollLastEntry should return null when the map is empty", map.pollLastEntry());
    }
}
