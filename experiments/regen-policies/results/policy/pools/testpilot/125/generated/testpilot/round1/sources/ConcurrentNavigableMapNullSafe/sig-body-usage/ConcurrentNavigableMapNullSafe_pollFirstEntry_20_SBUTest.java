package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBUTest {

    @Test
    public void testPollFirstEntry() {
        // Create an empty map and verify pollFirstEntry returns null
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("pollFirstEntry on empty map should return null", map.pollFirstEntry());

        // Populate the map with out‑of‑order keys to ensure natural ordering is used
        map.put(2, "two");
        map.put(1, "one");
        map.put(3, "three");

        // First poll should return the smallest key (1) and remove it from the map
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertNotNull("First poll should return a non‑null entry", first);
        assertEquals("First entry key should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("First entry value should be \"one\"", "one", first.getValue());
        assertFalse("Map should no longer contain key 1 after pollFirstEntry", map.containsKey(1));

        // Second poll should now return key 2
        Map.Entry<Integer, String> second = map.pollFirstEntry();
        assertNotNull("Second poll should return a non‑null entry", second);
        assertEquals("Second entry key should be 2", Integer.valueOf(2), second.getKey());
        assertEquals("Second entry value should be \"two\"", "two", second.getValue());

        // Third poll removes the last element (key 3)
        Map.Entry<Integer, String> third = map.pollFirstEntry();
        assertNotNull("Third poll should return a non‑null entry", third);
        assertEquals("Third entry key should be 3", Integer.valueOf(3), third.getKey());
        assertEquals("Third entry value should be \"three\"", "three", third.getValue());

        // After all entries are removed, pollFirstEntry should again return null
        assertNull("pollFirstEntry on now‑empty map should return null", map.pollFirstEntry());
    }
}
