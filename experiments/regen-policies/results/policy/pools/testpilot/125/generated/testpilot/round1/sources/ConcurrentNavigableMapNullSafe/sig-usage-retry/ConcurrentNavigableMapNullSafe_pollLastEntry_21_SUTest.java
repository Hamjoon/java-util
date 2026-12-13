package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SUTest {

    @Test
    public void testPollLastEntry() {
        // Arrange: create a backing ConcurrentSkipListMap with a known ordering
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert: first poll should return the highest key (3)
        Map.Entry<Integer, String> entry = map.pollLastEntry();
        assertNotNull("First pollLastEntry should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());
        assertFalse("Key 3 should have been removed", map.containsKey(3));

        // Act & Assert: second poll should return key 2
        entry = map.pollLastEntry();
        assertNotNull("Second pollLastEntry should not be null", entry);
        assertEquals(Integer.valueOf(2), entry.getKey());
        assertEquals("two", entry.getValue());
        assertFalse("Key 2 should have been removed", map.containsKey(2));

        // Act & Assert: third poll should return key 1
        entry = map.pollLastEntry();
        assertNotNull("Third pollLastEntry should not be null", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());
        assertFalse("Key 1 should have been removed", map.containsKey(1));

        // Act & Assert: map is now empty, further poll returns null
        assertNull("Polling an empty map should return null", map.pollLastEntry());
    }
}
