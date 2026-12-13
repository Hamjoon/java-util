package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBUTest {

    @Test
    public void testPollLastEntry() {
        // Create an empty ConcurrentNavigableMapNullSafe instance
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // Polling an empty map should return null
        assertNull("pollLastEntry on empty map must return null", map.pollLastEntry());

        // Populate the map with several entries
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // First poll – should retrieve the highest key (3)
        Map.Entry<Integer, String> entry = map.pollLastEntry();
        assertNotNull("First pollLastEntry should not be null", entry);
        assertEquals("Key of first polled entry should be 3", Integer.valueOf(3), entry.getKey());
        assertEquals("Value of first polled entry should be \"c\"", "c", entry.getValue());

        // Verify the map now contains only two entries and the new highest key is 2
        assertEquals("Map size after first poll should be 2", 2, map.size());
        assertEquals("New last key should be 2", Integer.valueOf(2), map.lastKey());

        // Second poll – should retrieve key 2
        entry = map.pollLastEntry();
        assertNotNull("Second pollLastEntry should not be null", entry);
        assertEquals("Key of second polled entry should be 2", Integer.valueOf(2), entry.getKey());
        assertEquals("Value of second polled entry should be \"b\"", "b", entry.getValue());

        // Third poll – should retrieve key 1
        entry = map.pollLastEntry();
        assertNotNull("Third pollLastEntry should not be null", entry);
        assertEquals("Key of third polled entry should be 1", Integer.valueOf(1), entry.getKey());
        assertEquals("Value of third polled entry should be \"a\"", "a", entry.getValue());

        // After removing all entries, poll should again return null
        assertNull("pollLastEntry on now‑empty map must return null", map.pollLastEntry());
    }
}
