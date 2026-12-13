package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SUTest {

    @Test
    public void testPollFirstEntry() {
        // create a backing concurrent navigable map and populate it
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(2, "two");
        backing.put(1, "one");
        backing.put(3, "three");

        // wrap it with the null‑safe implementation
        // Explicit type arguments are required for the constructor to avoid inference errors
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // first poll – should return the entry with the smallest key (1)
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertNotNull("First entry must not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be \"one\"", "one", first.getValue());

        // map size must have decreased
        assertEquals("Map size after first poll", 2, map.size());

        // second poll – should return key 2
        Map.Entry<Integer, String> second = map.pollFirstEntry();
        assertNotNull("Second entry must not be null", second);
        assertEquals("Key of second entry should be 2", Integer.valueOf(2), second.getKey());
        assertEquals("Value of second entry should be \"two\"", "two", second.getValue());

        // third poll – should return key 3
        Map.Entry<Integer, String> third = map.pollFirstEntry();
        assertNotNull("Third entry must not be null", third);
        assertEquals("Key of third entry should be 3", Integer.valueOf(3), third.getKey());
        assertEquals("Value of third entry should be \"three\"", "three", third.getValue());

        // map should now be empty; further poll must return null
        assertNull("Polling an empty map should return null", map.pollFirstEntry());

        // verify the backing map is also empty (pollFirstEntry removes from the delegate)
        assertTrue("Backing map must be empty after all polls", backing.isEmpty());
    }
}
