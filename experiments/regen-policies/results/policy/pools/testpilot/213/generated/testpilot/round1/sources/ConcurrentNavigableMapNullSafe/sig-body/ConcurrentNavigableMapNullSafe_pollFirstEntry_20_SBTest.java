package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Create a null‑safe concurrent navigable map and populate it with out‑of‑order keys
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);

        // The first entry (according to natural ordering) should be "a"
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        assertNotNull("First poll should return a non‑null entry", first);
        assertEquals("Key of first entry should be 'a'", "a", first.getKey());
        assertEquals("Value of first entry should be 1", Integer.valueOf(1), first.getValue());

        // The entry for "a" must have been removed from the map
        assertNull("Map should no longer contain key 'a' after pollFirstEntry", map.get("a"));

        // Poll again – now the first entry should be "b"
        Map.Entry<String, Integer> second = map.pollFirstEntry();
        assertNotNull("Second poll should return a non‑null entry", second);
        assertEquals("Key of second entry should be 'b'", "b", second.getKey());
        assertEquals("Value of second entry should be 2", Integer.valueOf(2), second.getValue());

        // After removing "b", only "c" remains
        assertEquals("Only one entry should remain", 1, map.size());
        assertEquals("Remaining key should be 'c'", Integer.valueOf(3), map.get("c"));

        // Remove the last entry
        Map.Entry<String, Integer> third = map.pollFirstEntry();
        assertNotNull("Third poll should return the last entry", third);
        assertEquals("Key of third entry should be 'c'", "c", third.getKey());
        assertEquals("Value of third entry should be 3", Integer.valueOf(3), third.getValue());

        // The map is now empty; further polls must return null
        assertTrue("Map should be empty after removing all entries", map.isEmpty());
        assertNull("Polling an empty map should return null", map.pollFirstEntry());
    }
}
