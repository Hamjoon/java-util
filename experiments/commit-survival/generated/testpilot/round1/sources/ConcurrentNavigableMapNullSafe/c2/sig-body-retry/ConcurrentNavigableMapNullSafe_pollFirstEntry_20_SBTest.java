package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Set up an underlying ConcurrentSkipListMap and wrap it with the null‑safe wrapper
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<String, Integer> wrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal);

        // Populate the map with two entries; natural ordering will make "a" the first key
        wrapper.put("b", 2);
        wrapper.put("a", 1);

        // First poll – should return the entry with key "a"
        Map.Entry<String, Integer> first = wrapper.pollFirstEntry();
        assertNotNull("First poll should return a non‑null entry", first);
        assertEquals("Key of first polled entry should be 'a'", "a", first.getKey());
        assertEquals("Value of first polled entry should be 1", Integer.valueOf(1), first.getValue());

        // The wrapper should no longer contain the polled key and its size must be reduced
        assertFalse("Wrapper should no longer contain key 'a' after poll", wrapper.containsKey("a"));
        assertEquals("Wrapper size should be 1 after first poll", 1, wrapper.size());

        // Second poll – should return the remaining entry with key "b"
        Map.Entry<String, Integer> second = wrapper.pollFirstEntry();
        assertNotNull("Second poll should return a non‑null entry", second);
        assertEquals("Key of second polled entry should be 'b'", "b", second.getKey());
        assertEquals("Value of second polled entry should be 2", Integer.valueOf(2), second.getValue());

        // After removing the last entry the map is empty; further polls must return null
        assertNull("Polling an empty map should return null", wrapper.pollFirstEntry());
        assertEquals("Wrapper size should be 0 after all entries are polled", 0, wrapper.size());
    }
}
