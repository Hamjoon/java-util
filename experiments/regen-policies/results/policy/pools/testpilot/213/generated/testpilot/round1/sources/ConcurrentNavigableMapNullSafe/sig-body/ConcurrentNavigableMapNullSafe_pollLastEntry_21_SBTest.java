package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBTest {

    @Test
    public void testPollLastEntry() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // The last entry (according to natural ordering of keys) should be ("c",3)
        Map.Entry<String, Integer> last = map.pollLastEntry();
        assertNotNull("pollLastEntry should return the last entry when map is non‑empty", last);
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());

        // After polling, the map must no longer contain the removed entry
        assertFalse("Map should no longer contain the polled key", map.containsKey("c"));
        assertEquals("b", map.lastKey()); // now "b" is the greatest key

        // Remove remaining entries to make the map empty
        map.pollLastEntry(); // removes "b"
        map.pollLastEntry(); // removes "a"

        // When the map is empty, pollLastEntry must return null
        assertNull("pollLastEntry should return null when the map is empty", map.pollLastEntry());
    }
}
